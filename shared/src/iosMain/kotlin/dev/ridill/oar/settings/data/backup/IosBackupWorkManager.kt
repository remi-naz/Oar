package dev.ridill.oar.settings.data.backup

import dev.ridill.oar.core.data.preferences.PreferencesManager
import dev.ridill.oar.core.domain.crypto.LegacyEncryptionNotSupportedException
import dev.ridill.oar.core.domain.util.DateUtil
import dev.ridill.oar.core.domain.util.logI
import dev.ridill.oar.core.domain.util.logW
import dev.ridill.oar.core.domain.util.rethrowIfCoroutineCancellation
import dev.ridill.oar.settings.data.local.ConfigDao
import dev.ridill.oar.settings.data.remote.GoogleAuthorizationRequiredException
import dev.ridill.oar.settings.data.remote.dto.GDriveErrorDto
import dev.ridill.oar.settings.data.repository.BackupDownloadFailedThrowable
import dev.ridill.oar.settings.data.repository.InvalidEncryptionPasswordThrowable
import dev.ridill.oar.settings.domain.backup.BackupWorkManager
import dev.ridill.oar.settings.domain.backup.BackupWorkStatus
import dev.ridill.oar.settings.domain.modal.BackupDetails
import dev.ridill.oar.settings.domain.modal.BackupInterval
import dev.ridill.oar.settings.domain.repositoty.BackupRepository
import dev.ridill.oar.settings.domain.repositoty.FatalBackupError
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.backup_complete
import dev.ridill.oar.shared.resources.error_app_data_backup_failed
import dev.ridill.oar.shared.resources.error_app_data_restore_failed
import dev.ridill.oar.shared.resources.error_backup_from_newer_app_version
import dev.ridill.oar.shared.resources.error_backup_legacy_format_not_supported
import dev.ridill.oar.shared.resources.error_download_backup_failed
import dev.ridill.oar.shared.resources.error_google_auth_failed
import dev.ridill.oar.shared.resources.restore_finish_on_reopen
import io.ktor.client.plugins.ResponseException
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.getString

/**
 * Backup and restore on iOS, which has no WorkManager: each run is a coroutine on the application
 * scope, and its [BackupWorkStatus] lives in memory, as the screens read it from WorkManager on
 * Android. A backup or restore stops if the app is closed. DAILY and WEEKLY backups run from
 * [resumePeriodicBackup] when the app comes to the foreground and one is due.
 *
 * Each run handles errors as Android's workers do. A restore is staged ([IosStagedRestore]) and
 * applied at the next launch, and no backup runs while one waits, since it would upload the old
 * data over the restored backup.
 */
internal class IosBackupWorkManager(
    private val backupRepository: Lazy<BackupRepository>,
    private val stagedRestore: IosStagedRestore,
    private val preferencesManager: PreferencesManager,
    private val configDao: ConfigDao,
    private val json: Json,
    private val applicationScope: CoroutineScope,
    private val now: () -> LocalDateTime = { DateUtil.now() },
    private val timeZone: () -> TimeZone = { DateUtil.systemTimeZone() }
) : BackupWorkManager {

    private val repo: BackupRepository get() = backupRepository.value

    private val periodicStatus = MutableStateFlow<BackupWorkStatus?>(null)
    private val immediateBackupStatus = MutableStateFlow<BackupWorkStatus?>(null)
    private val downloadStatus = MutableStateFlow<BackupWorkStatus?>(null)
    private val restoreStatus = MutableStateFlow<BackupWorkStatus?>(null)

    // One backup at a time, whether started by hand or because one was due
    private val backupMutex = Mutex()
    private var periodicInterval: BackupInterval? = null
    private var periodicJob: Job? = null
    private var immediateBackupJob: Job? = null
    private var restoreJob: Job? = null

    override fun schedulePeriodicBackupWork(interval: BackupInterval) {
        if (interval == BackupInterval.MANUAL) {
            cancelPeriodicBackupWork()
            return
        }
        periodicInterval = interval
        periodicStatus.update { BackupWorkStatus(BackupWorkStatus.State.ENQUEUED, null, interval) }
        startPeriodicBackupIfDue()
    }

    override fun getPeriodicBackupWorkInfoFlow(): Flow<BackupWorkStatus?> = periodicStatus.asStateFlow()

    override fun cancelPeriodicBackupWork() {
        periodicJob?.cancel()
        periodicInterval = null
        periodicStatus.update { it?.copy(state = BackupWorkStatus.State.CANCELLED) }
    }

    override fun cancelAllBackupAndRestoreWork() {
        immediateBackupJob?.cancel()
        restoreJob?.cancel()
        cancelPeriodicBackupWork()
        // As Android prunes finished work, so onboarding does not act on an old restore
        immediateBackupStatus.update { null }
        downloadStatus.update { null }
        restoreStatus.update { null }
        periodicStatus.update { null }
    }

    override fun runImmediateBackupWork() {
        immediateBackupJob?.cancel()
        val tag = BackupInterval.MANUAL
        immediateBackupStatus.update { BackupWorkStatus(BackupWorkStatus.State.ENQUEUED, null, tag) }
        immediateBackupJob = applicationScope.launch {
            val outcome = backupMutex.withLock {
                immediateBackupStatus.update { BackupWorkStatus(BackupWorkStatus.State.RUNNING, null, tag) }
                backUp()
            }
            // Built before update { }, which may run its block more than once
            val finalStatus = BackupWorkStatus(
                state = if (outcome.succeeded) BackupWorkStatus.State.SUCCEEDED
                else BackupWorkStatus.State.FAILED,
                outputMessage = outcome.message ?: getString(Res.string.error_app_data_backup_failed),
                interval = tag
            )
            immediateBackupStatus.update { finalStatus }
        }
    }

    override fun getImmediateBackupWorkInfoFlow(): Flow<BackupWorkStatus?> = immediateBackupStatus.asStateFlow()

    override fun runImmediateRestoreWork(backupDetails: BackupDetails, password: String) {
        restoreJob?.cancel()
        downloadStatus.update { BackupWorkStatus(BackupWorkStatus.State.ENQUEUED, null, null) }
        restoreStatus.update { BackupWorkStatus(BackupWorkStatus.State.BLOCKED, null, null) }
        restoreJob = applicationScope.launch {
            downloadStatus.update { BackupWorkStatus(BackupWorkStatus.State.RUNNING, null, null) }
            val timestamp = DateUtil.parseDateTimeOrNull(backupDetails.timestamp)
            val downloadError = if (timestamp == null) getString(Res.string.error_download_backup_failed)
            else download(backupDetails.id, timestamp)
            if (downloadError != null || timestamp == null) {
                downloadStatus.update { BackupWorkStatus(BackupWorkStatus.State.FAILED, downloadError, null) }
                // A failed prerequisite fails the work after it, as in a WorkManager chain
                restoreStatus.update { BackupWorkStatus(BackupWorkStatus.State.FAILED, null, null) }
                return@launch
            }
            downloadStatus.update { BackupWorkStatus(BackupWorkStatus.State.SUCCEEDED, null, null) }

            restoreStatus.update { BackupWorkStatus(BackupWorkStatus.State.RUNNING, null, null) }
            val restoreError = restore(backupDetails, password, timestamp)
            restoreStatus.update {
                BackupWorkStatus(
                    state = if (restoreError == null) BackupWorkStatus.State.SUCCEEDED
                    else BackupWorkStatus.State.FAILED,
                    outputMessage = restoreError,
                    interval = null
                )
            }
        }
    }

    override fun getRestoreDataDownloadWorkInfoFlow(): Flow<BackupWorkStatus?> = downloadStatus.asStateFlow()

    override fun getImmediateDataRestoreWorkInfoFlow(): Flow<BackupWorkStatus?> = restoreStatus.asStateFlow()

    /**
     * Picks up the backup interval the user chose, as Android's RestoreBackupJobsWorker does
     * after a reboot, and runs a backup if one is due. The iOS host app calls it, through
     * IosForegroundWork, each time the app comes to the foreground.
     */
    suspend fun resumePeriodicBackup() {
        val interval = configDao.getBackupInterval()
            ?.let { name -> BackupInterval.entries.find { it.name == name } }
            ?: BackupInterval.MANUAL
        if (interval == BackupInterval.MANUAL) return
        periodicInterval = interval
        periodicStatus.update { current ->
            if (current?.state == BackupWorkStatus.State.RUNNING) current
            else BackupWorkStatus(BackupWorkStatus.State.ENQUEUED, null, interval)
        }
        startPeriodicBackupIfDue()
    }

    private fun startPeriodicBackupIfDue() {
        if (periodicJob?.isActive == true) return
        periodicJob = applicationScope.launch {
            val interval = periodicInterval ?: return@launch
            if (stagedRestore.isReady()) {
                logI(TAG) { "Restore waits for the next launch, skipping periodic backup" }
                return@launch
            }
            val lastBackup = preferencesManager.preferences.first().lastBackupDateTime
            if (!isBackupDue(interval, lastBackup, now(), timeZone())) return@launch
            logI(TAG) { "Periodic backup due, interval = $interval" }
            backupMutex.withLock {
                periodicStatus.update { BackupWorkStatus(BackupWorkStatus.State.RUNNING, null, interval) }
                backUp()
            }
            // Periodic work goes back to waiting after each run, whatever the result
            if (periodicInterval == interval) {
                periodicStatus.update { BackupWorkStatus(BackupWorkStatus.State.ENQUEUED, null, interval) }
            }
        }
    }

    /** One backup, with GDriveDataBackupWorker's error handling. A retry waits for the next run. */
    private suspend fun backUp(): BackupOutcome {
        if (stagedRestore.isReady()) {
            return BackupOutcome(succeeded = false, message = getString(Res.string.restore_finish_on_reopen))
        }
        logI(TAG) { "Backup started" }
        return try {
            repo.performAppDataBackup()
            repo.setBackupError(null)
            logI(TAG) { "Backup completed" }
            BackupOutcome(succeeded = true, message = getString(Res.string.backup_complete))
        } catch (t: InvalidEncryptionPasswordThrowable) {
            logW(TAG) { "Backup failed: no usable encryption password" }
            repo.setBackupError(FatalBackupError.PASSWORD_CORRUPTED)
            cancelPeriodicBackupWork()
            BackupOutcome(succeeded = false, message = getString(Res.string.error_app_data_backup_failed))
        } catch (_: GoogleAuthorizationRequiredException) {
            logW(TAG) { "Backup failed: Google authorization required" }
            authFailure()
        } catch (e: ResponseException) {
            val reason = runCatching {
                json.decodeFromString<GDriveErrorDto>(e.response.bodyAsText())
            }.getOrNull()?.data?.reasons?.firstOrNull()?.reason
            val error = when (reason) {
                "authError" -> FatalBackupError.GOOGLE_AUTH_FAILURE
                "storageQuotaExceeded", "teamDriveFileLimitExceeded" -> FatalBackupError.STORAGE_QUOTA_EXCEEDED
                else -> null
            }
            val code = e.response.status.value
            logW(TAG) { "Backup failed, http = $code, reason = $reason" }
            if (code == HTTP_UNAUTHORIZED || error == FatalBackupError.GOOGLE_AUTH_FAILURE) {
                authFailure()
            } else {
                repo.setBackupError(error)
                BackupOutcome(succeeded = false, message = null)
            }
        } catch (t: Throwable) {
            t.rethrowIfCoroutineCancellation()
            logW(TAG) { "Backup failed, will retry: ${t::class.simpleName}" }
            repo.setBackupError(null)
            BackupOutcome(succeeded = false, message = null)
        } finally {
            repo.tryClearLocalCache()
        }
    }

    // The interval stays, so backups resume once the user authorizes again, as on Android
    private suspend fun authFailure(): BackupOutcome {
        repo.setBackupError(FatalBackupError.GOOGLE_AUTH_FAILURE)
        return BackupOutcome(succeeded = false, message = getString(Res.string.error_google_auth_failed))
    }

    /** Null when the backup was downloaded and cached, else the message to show. */
    private suspend fun download(fileId: String, timestamp: LocalDateTime): String? = try {
        repo.downloadAndCacheBackupData(fileId, timestamp)
        logI(TAG) { "Backup data downloaded and cached" }
        null
    } catch (_: BackupDownloadFailedThrowable) {
        getString(Res.string.error_download_backup_failed)
    } catch (_: GoogleAuthorizationRequiredException) {
        getString(Res.string.error_google_auth_failed)
    } catch (t: Throwable) {
        t.rethrowIfCoroutineCancellation()
        logW(TAG) { "Backup download failed: ${t::class.simpleName}" }
        getString(Res.string.error_app_data_restore_failed)
    }

    /** Null when the restore is staged for the next launch, else the message to show. */
    private suspend fun restore(details: BackupDetails, password: String, timestamp: LocalDateTime): String? {
        stagedRestore.discard()
        return try {
            repo.performAppDataRestoreFromCache(
                password = password.ifEmpty { throw InvalidEncryptionPasswordThrowable() },
                passwordSalt = details.hashSalt.orEmpty().ifEmpty { throw InvalidEncryptionPasswordThrowable() },
                scheme = details.scheme,
                timestamp = timestamp
            )
            stagedRestore.markReady()
            logI(TAG) { "Restore staged for the next launch" }
            null
        } catch (t: Throwable) {
            t.rethrowIfCoroutineCancellation()
            logW(TAG) { "Restore failed: ${t::class.simpleName}" }
            stagedRestore.discard()
            when (t) {
                is BackupFromNewerAppVersionThrowable -> getString(Res.string.error_backup_from_newer_app_version)
                is LegacyEncryptionNotSupportedException -> getString(Res.string.error_backup_legacy_format_not_supported)
                // A wrong password (DecryptionFailedException) included, as on Android
                else -> getString(Res.string.error_app_data_restore_failed)
            }
        } finally {
            repo.tryClearLocalCache()
        }
    }

    private class BackupOutcome(val succeeded: Boolean, val message: String?)

    private companion object {
        const val TAG = "IosBackupWorkManager"
        const val HTTP_UNAUTHORIZED = 401
    }
}

/**
 * Whether a DAILY or WEEKLY backup is due: never backed up, or the interval has passed since the
 * last backup. MANUAL is never due.
 */
internal fun isBackupDue(
    interval: BackupInterval,
    lastBackup: LocalDateTime?,
    now: LocalDateTime,
    timeZone: TimeZone
): Boolean {
    if (interval == BackupInterval.MANUAL) return false
    if (lastBackup == null) return true
    val nextBackup = lastBackup.toInstant(timeZone).plus(interval.daysInterval, DateTimeUnit.DAY, timeZone)
    return nextBackup <= now.toInstant(timeZone)
}
