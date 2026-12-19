package dev.ridill.oar.settings.data.backup

import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.data.db.inMemoryOarDatabase
import dev.ridill.oar.core.domain.crypto.DecryptionFailedException
import dev.ridill.oar.core.domain.crypto.EncryptionScheme
import dev.ridill.oar.core.domain.crypto.LegacyEncryptionNotSupportedException
import dev.ridill.oar.settings.domain.appLock.AppAutoLockInterval
import dev.ridill.oar.core.domain.model.DataError
import dev.ridill.oar.core.domain.model.OarPreferences
import dev.ridill.oar.core.domain.model.Result
import dev.ridill.oar.fakes.FakePreferencesManager
import dev.ridill.oar.settings.data.local.ConfigKey
import dev.ridill.oar.settings.data.local.entity.ConfigEntity
import dev.ridill.oar.settings.data.repository.InvalidEncryptionPasswordThrowable
import dev.ridill.oar.settings.domain.backup.BackupWorkStatus
import dev.ridill.oar.settings.domain.modal.AppTheme
import dev.ridill.oar.settings.domain.modal.BackupDetails
import dev.ridill.oar.settings.domain.modal.BackupInterval
import dev.ridill.oar.settings.domain.repositoty.BackupRepository
import dev.ridill.oar.settings.domain.repositoty.FatalBackupError
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.backup_complete
import dev.ridill.oar.shared.resources.error_app_data_restore_failed
import dev.ridill.oar.shared.resources.error_backup_from_newer_app_version
import dev.ridill.oar.shared.resources.error_backup_legacy_format_not_supported
import dev.ridill.oar.shared.resources.restore_finish_on_reopen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.serialization.json.Json
import okio.FileSystem
import okio.Path.Companion.toPath
import org.jetbrains.compose.resources.getString
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUUID
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IosBackupWorkManagerTest {

    private val fileSystem = FileSystem.SYSTEM
    private val root = (NSTemporaryDirectory() + NSUUID().UUIDString).toPath()
        .also { fileSystem.createDirectories(it) }
    private val stagedRestore = IosStagedRestore(fileSystem, root / "Oar.db", root / "restore")
    private val repo = FakeBackupRepository()
    private val database: OarDatabase = inMemoryOarDatabase()
    private val now = LocalDateTime(2026, 12, 18, 21, 0)
    private val details = BackupDetails(
        name = "Oar_db.backup",
        id = "file-id",
        timestamp = "2026-12-17T08:30",
        hashSalt = "salt",
        scheme = EncryptionScheme.ARGON2_GCM
    )

    @AfterTest
    fun tearDown() {
        database.close()
        fileSystem.deleteRecursively(root)
    }

    @Test
    fun immediateBackup_succeedsWithTheCompleteMessage() = runTest {
        val manager = manager()

        manager.runImmediateBackupWork()
        advanceUntilIdle()

        val status = manager.getImmediateBackupWorkInfoFlow().first()!!
        assertEquals(BackupWorkStatus.State.SUCCEEDED, status.state)
        assertEquals(getString(Res.string.backup_complete), status.outputMessage)
        assertEquals(1, repo.backups)
        assertEquals(listOf<FatalBackupError?>(null), repo.errors)
        assertTrue(repo.cacheCleared > 0)
    }

    @Test
    fun backup_withoutAUsablePassword_recordsTheErrorAndStopsPeriodicBackups() = runTest {
        repo.backupFailure = InvalidEncryptionPasswordThrowable()
        val manager = manager()
        manager.schedulePeriodicBackupWork(BackupInterval.DAILY)
        advanceUntilIdle()

        assertEquals(listOf<FatalBackupError?>(FatalBackupError.PASSWORD_CORRUPTED), repo.errors)
        assertEquals(BackupWorkStatus.State.CANCELLED, manager.getPeriodicBackupWorkInfoFlow().first()?.state)
    }

    @Test
    fun backup_whileARestoreWaits_doesNotUpload() = runTest {
        stagedRestore.markReadyInEmptyStage()
        val manager = manager()

        manager.runImmediateBackupWork()
        advanceUntilIdle()

        val status = manager.getImmediateBackupWorkInfoFlow().first()!!
        assertEquals(BackupWorkStatus.State.FAILED, status.state)
        assertEquals(getString(Res.string.restore_finish_on_reopen), status.outputMessage)
        assertEquals(0, repo.backups)
    }

    @Test
    fun restore_downloadsThenStagesForTheNextLaunch() = runTest {
        val manager = manager()

        manager.runImmediateRestoreWork(details, "password")
        assertEquals(BackupWorkStatus.State.BLOCKED, manager.getImmediateDataRestoreWorkInfoFlow().first()?.state)
        advanceUntilIdle()

        assertEquals(BackupWorkStatus.State.SUCCEEDED, manager.getRestoreDataDownloadWorkInfoFlow().first()?.state)
        assertEquals(BackupWorkStatus.State.SUCCEEDED, manager.getImmediateDataRestoreWorkInfoFlow().first()?.state)
        assertEquals(listOf("file-id" to LocalDateTime(2026, 12, 17, 8, 30)), repo.downloads)
        assertEquals(listOf("password"), repo.restorePasswords)
        assertTrue(stagedRestore.isReady())
    }

    @Test
    fun restore_failedDownload_failsTheRestoreToo() = runTest {
        repo.downloadFailure = BackupDownloadFailedThrowableForTest()
        val manager = manager()

        manager.runImmediateRestoreWork(details, "password")
        advanceUntilIdle()

        assertEquals(BackupWorkStatus.State.FAILED, manager.getRestoreDataDownloadWorkInfoFlow().first()?.state)
        assertEquals(BackupWorkStatus.State.FAILED, manager.getImmediateDataRestoreWorkInfoFlow().first()?.state)
        assertTrue(repo.restorePasswords.isEmpty())
        assertFalse(stagedRestore.isReady())
    }

    @Test
    fun restore_failures_showTheirMessageAndStageNothing() = runTest {
        val cases = listOf(
            DecryptionFailedException(IllegalStateException()) to Res.string.error_app_data_restore_failed,
            BackupFromNewerAppVersionThrowable(15) to Res.string.error_backup_from_newer_app_version,
            LegacyEncryptionNotSupportedException() to Res.string.error_backup_legacy_format_not_supported,
        )
        cases.forEach { (failure, message) ->
            repo.restoreFailure = failure
            val manager = manager()

            manager.runImmediateRestoreWork(details, "password")
            advanceUntilIdle()

            val status = manager.getImmediateDataRestoreWorkInfoFlow().first()!!
            assertEquals(BackupWorkStatus.State.FAILED, status.state)
            assertEquals(getString(message), status.outputMessage)
            assertFalse(stagedRestore.isReady())
        }
    }

    @Test
    fun cancelAll_forgetsFinishedRuns() = runTest {
        val manager = manager()
        manager.runImmediateRestoreWork(details, "password")
        advanceUntilIdle()

        manager.cancelAllBackupAndRestoreWork()

        assertNull(manager.getImmediateDataRestoreWorkInfoFlow().first())
        assertNull(manager.getRestoreDataDownloadWorkInfoFlow().first())
    }

    @Test
    fun foreground_runsADueDailyBackup() = runTest {
        setInterval(BackupInterval.DAILY)
        val manager = manager(lastBackup = LocalDateTime(2026, 12, 17, 20, 0))

        manager.resumePeriodicBackup()
        advanceUntilIdle()

        assertEquals(1, repo.backups)
        val status = manager.getPeriodicBackupWorkInfoFlow().first()!!
        assertEquals(BackupWorkStatus.State.ENQUEUED, status.state)
        assertEquals(BackupInterval.DAILY, status.interval)
    }

    @Test
    fun foreground_skipsABackupThatIsNotDue() = runTest {
        setInterval(BackupInterval.WEEKLY)
        val manager = manager(lastBackup = LocalDateTime(2026, 12, 14, 9, 0))

        manager.resumePeriodicBackup()
        advanceUntilIdle()

        assertEquals(0, repo.backups)
        assertEquals(BackupInterval.WEEKLY, manager.getPeriodicBackupWorkInfoFlow().first()?.interval)
    }

    @Test
    fun foreground_withManualBackups_runsNothing() = runTest {
        setInterval(BackupInterval.MANUAL)
        val manager = manager(lastBackup = null)

        manager.resumePeriodicBackup()
        advanceUntilIdle()

        assertEquals(0, repo.backups)
        assertNull(manager.getPeriodicBackupWorkInfoFlow().first())
    }

    @Test
    fun foreground_whileARestoreWaits_runsNoBackup() = runTest {
        setInterval(BackupInterval.DAILY)
        stagedRestore.markReadyInEmptyStage()
        val manager = manager(lastBackup = null)

        manager.resumePeriodicBackup()
        advanceUntilIdle()

        assertEquals(0, repo.backups)
    }

    private suspend fun setInterval(interval: BackupInterval) {
        database.configDao().upsert(ConfigEntity(configKey = ConfigKey.BACKUP_INTERVAL, configValue = interval.name))
    }

    private fun TestScope.manager(lastBackup: LocalDateTime? = null) = IosBackupWorkManager(
        backupRepository = lazy { repo },
        stagedRestore = stagedRestore,
        preferencesManager = FakePreferencesManager(initial = preferences(lastBackup)),
        configDao = database.configDao(),
        json = Json { ignoreUnknownKeys = true },
        applicationScope = this,
        now = { now },
        timeZone = { TimeZone.UTC }
    )

    private fun IosStagedRestore.markReadyInEmptyStage() {
        fileSystem.createDirectories(root / "restore")
        markReady()
    }

    private fun preferences(lastBackup: LocalDateTime?) = OarPreferences(
        showOnboarding = false,
        appTheme = AppTheme.SYSTEM_DEFAULT,
        dynamicColorsEnabled = false,
        lastBackupDateTime = lastBackup,
        allTransactionsShowExcludedOption = false,
        appLockEnabled = false,
        appAutoLockInterval = AppAutoLockInterval.entries.first(),
        isAppLocked = false,
        screenSecurityEnabled = false,
        fatalBackupError = null,
        remoteConfigForceRefreshRequired = false
    )
}

private class BackupDownloadFailedThrowableForTest : Throwable()

private class FakeBackupRepository : BackupRepository {
    var backupFailure: Throwable? = null
    var downloadFailure: Throwable? = null
    var restoreFailure: Throwable? = null
    var backups = 0
    val errors = mutableListOf<FatalBackupError?>()
    val downloads = mutableListOf<Pair<String, LocalDateTime>>()
    val restorePasswords = mutableListOf<String>()
    var cacheCleared = 0

    override suspend fun checkForBackup(): Result<BackupDetails, DataError> = error("Not used")

    override suspend fun performAppDataBackup() {
        backupFailure?.let { throw it }
        backups++
    }

    override suspend fun downloadAndCacheBackupData(fileId: String, timestamp: LocalDateTime) {
        downloadFailure?.let { throw it }
        downloads += fileId to timestamp
    }

    override suspend fun performAppDataRestoreFromCache(
        password: String,
        passwordSalt: String,
        scheme: EncryptionScheme,
        timestamp: LocalDateTime
    ) {
        restoreFailure?.let { throw it }
        restorePasswords += password
    }

    override suspend fun tryClearLocalCache() {
        cacheCleared++
    }

    override suspend fun setBackupError(error: FatalBackupError?) {
        errors += error
    }

    override suspend fun restoreBackupJobs() = Unit
}
