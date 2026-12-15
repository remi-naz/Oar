package dev.ridill.oar.settings.data.repository

import android.content.Context
import com.google.android.gms.auth.GoogleAuthException
import com.google.android.gms.auth.UserRecoverableAuthException
import dev.ridill.oar.account.domain.repository.AuthRepository
import dev.ridill.oar.core.data.preferences.PreferencesManager
import dev.ridill.oar.core.data.preferences.backupEncryption.BackupEncryptionPreferencesManager
import dev.ridill.oar.core.data.util.tryNetworkCall
import dev.ridill.oar.core.data.util.trySuspend
import dev.ridill.oar.core.domain.crypto.DecryptionFailedException
import dev.ridill.oar.core.domain.crypto.EncryptionScheme
import dev.ridill.oar.core.domain.crypto.PasswordBasedCryptoManager
import dev.ridill.oar.core.domain.model.DataError
import dev.ridill.oar.core.domain.model.Result
import dev.ridill.oar.core.domain.service.DateFormatter
import dev.ridill.oar.core.domain.util.DatePattern
import dev.ridill.oar.core.domain.util.DateUtil
import dev.ridill.oar.core.domain.util.logD
import dev.ridill.oar.core.domain.util.logI
import dev.ridill.oar.core.domain.util.logW
import dev.ridill.oar.settings.data.backup.BackupCachingFailedThrowable
import dev.ridill.oar.settings.data.backup.BackupService
import dev.ridill.oar.settings.data.backup.RestoreFailedThrowable
import dev.ridill.oar.settings.data.local.ConfigDao
import dev.ridill.oar.settings.data.remote.GDriveApi
import dev.ridill.oar.settings.data.remote.dto.CreateGDriveFolderRequestDto
import dev.ridill.oar.settings.data.remote.dto.GDriveFileMetadataDto
import dev.ridill.oar.settings.data.toBackupDetails
import dev.ridill.oar.settings.domain.backup.BackupWorkManager
import dev.ridill.oar.settings.domain.modal.BackupDetails
import dev.ridill.oar.settings.domain.modal.BackupInterval
import dev.ridill.oar.settings.domain.repositoty.BackupRepository
import dev.ridill.oar.settings.domain.repositoty.FatalBackupError
import io.ktor.utils.io.jvm.javaio.toInputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.json.Json
import java.io.IOException

internal class BackupRepositoryImpl(
    private val context: Context,
    private val backupService: BackupService,
    private val gDriveApi: GDriveApi,
    private val preferencesManager: PreferencesManager,
    private val argon2CryptoManager: PasswordBasedCryptoManager,
    private val defaultCryptoManager: PasswordBasedCryptoManager,
    private val backupEncryptionPreferencesManager: BackupEncryptionPreferencesManager,
    private val configDao: ConfigDao,
    private val backupWorkManager: BackupWorkManager,
    private val authRepo: AuthRepository,
    private val json: Json,
    private val dateFormatter: DateFormatter
) : BackupRepository {
    override suspend fun checkForBackup(): Result<BackupDetails, DataError> =
        tryNetworkCall {
            logI { "Checking For Backup" }
            val email = authRepo.getSignedInAccount()?.email
                ?: throw GoogleAuthException()
            val backupFolderName = backupFolderName(email)
            val backupFolder = gDriveApi.getFilesList(
                q = "trashed=false and name = '$backupFolderName'"
            ).files.firstOrNull() ?: throw NoBackupFoundThrowable()
            logD { "Backup folder found: ${backupFolder.id}" }
            logD { "Checking backup file in backup folder: ${backupFolder.id}" }
            val backupFiles = gDriveApi.getFilesList(
                q = "trashed=false and '${backupFolder.id}' in parents and name = '${
                    BackupService.dbBackupFileName(
                        context
                    )
                }'",
            ).files
            logD { "Files in backup folder ${backupFolder.id}: ${backupFiles.map { it.id }}" }
            val backupFile = backupFiles.firstOrNull() ?: throw NoBackupFoundThrowable()
            logI { "Backup found: ${backupFile.id}" }
            val backupDetails = backupFile.toBackupDetails()
            Result.Success(backupDetails)
        }

    @Throws(
        InvalidEncryptionPasswordThrowable::class,
        BackupCachingFailedThrowable::class,
        IOException::class,
        UserRecoverableAuthException::class,
        GoogleAuthException::class
    )
    override suspend fun performAppDataBackup() = withContext(Dispatchers.IO) {
        logI { "Performing Data Backup" }
        val backupEncryptionPreferences = backupEncryptionPreferencesManager.preferences.first()
        // Backups are always encrypted with Argon2, keyed from the stored hash and salt. A hash
        // still stored with the legacy scheme (set before v1.4.1 and never re-hashed) can't feed
        // Argon2, so ask the user to set the password again, which re-hashes it with Argon2.
        if (backupEncryptionPreferences.backupEncryptionScheme != EncryptionScheme.ARGON2_GCM) {
            logW { "Backup encryption hash uses a legacy scheme, a new password is required" }
            throw InvalidEncryptionPasswordThrowable()
        }
        val passwordHash = backupEncryptionPreferences
            .backupEncryptionHash.orEmpty()
            .ifEmpty { throw InvalidEncryptionPasswordThrowable() }
        val passwordHashSalt = backupEncryptionPreferences
            .backupEncryptionHashSalt.orEmpty()
            .ifEmpty { throw InvalidEncryptionPasswordThrowable() }
        val email = authRepo.getSignedInAccount()?.email
            ?: throw GoogleAuthException()
        val backupFolderName = backupFolderName(email)
        var backupFolder = gDriveApi.getFilesList(
            q = "name = '$backupFolderName' and trashed=false"
        ).files.firstOrNull()
        logD { "Backup folder exists: ${backupFolder != null}" }
        if (backupFolder == null) {
            val createBackupFolderRequest = CreateGDriveFolderRequestDto(backupFolderName(email))
            backupFolder = gDriveApi.createFolder(json.encodeToString(createBackupFolderRequest))
            logI { "Created backup folder: ${backupFolder.id}" }
        }
        val backupFile = backupService.buildBackupFile(
            password = passwordHash,
            passwordSalt = passwordHashSalt
        )
        val metadataDto = GDriveFileMetadataDto(
            name = backupFile.name,
            parents = listOf(backupFolder.id),
            appProperties = mapOf(
                GDriveApi.APP_PROPERTIES_KEY_HASH_SALT to passwordHashSalt,
                GDriveApi.APP_PROPERTIES_KEY_ENCRYPTION_SCHEME to EncryptionScheme.ARGON2_GCM.name,
                GDriveApi.APP_PROPERTIES_KEY_BACKUP_TIMESTAMP to dateFormatter.format(
                    DateUtil.now(),
                    DatePattern.IsoLocalDateTime
                )
            )
        )
        val metadataJson = json.encodeToString(metadataDto)

        logD { "Backup file generated, size = ${backupFile.length()} bytes" }
        val gDriveBackup = gDriveApi.uploadFile(
            metadataJson = metadataJson,
            file = backupFile,
            mimeType = BACKUP_MIME_TYPE
        )
        logI { "Backup file uploaded: ${gDriveBackup.id}" }

        preferencesManager.updateLastBackupTimestamp(DateUtil.now())
        val backupFolderFiles = gDriveApi.getFilesList(
            q = "trashed=false and '${backupFolder.id}' in parents and name = '${
                BackupService.dbBackupFileName(
                    context
                )
            }'"
        ).files
        val outdatedBackups = backupFolderFiles.filter { it.id != gDriveBackup.id }
        outdatedBackups
            .map { async { gDriveApi.deleteFile(it.id) } }
            .awaitAll()
        logI { "Cleaned up Drive, deleted ${outdatedBackups.size} outdated backup(s)" }
    }

    @Throws(
        RestoreFailedThrowable::class,
        BackupDownloadFailedThrowable::class,
        BackupCachingFailedThrowable::class
    )
    override suspend fun downloadAndCacheBackupData(
        fileId: String,
        timestamp: LocalDateTime
    ) = withContext(Dispatchers.IO) {
        if (backupService.doesRestoreCacheExist(timestamp)) {
            logI { "Cache already exists, hence skipping download" }
            return@withContext
        }

        logI { "Downloading data from GDrive" }
        gDriveApi.downloadFile(fileId) { channel ->
            backupService.cacheDownloadedRestoreData(channel.toInputStream(), timestamp)
        }
        logI { "Downloaded backup data" }
        logI { "Cached restore data" }
    }

    @Throws(
        RestoreFailedThrowable::class,
        BackupDownloadFailedThrowable::class,
        BackupCachingFailedThrowable::class,
        DecryptionFailedException::class
    )
    override suspend fun performAppDataRestoreFromCache(
        password: String,
        passwordSalt: String,
        scheme: EncryptionScheme,
        timestamp: LocalDateTime
    ) = withContext(Dispatchers.IO) {
        logI { "Restoring Backup from cache" }
        val effectivePasswordHash = when (scheme) {
            EncryptionScheme.ARGON2_GCM -> argon2CryptoManager
                .hash(password, passwordSalt)

            EncryptionScheme.LEGACY_BCRYPT_PBKDF2_CBC -> defaultCryptoManager
                .hash(password, passwordSalt)
        }
        backupService.restoreBackupFromCache(
            passwordHash = effectivePasswordHash.first,
            passwordSalt = passwordSalt,
            scheme = scheme,
            timestamp = timestamp
        )

        // Decrypt succeeding proves the password is correct — safe to (re)persist as the
        // current scheme regardless of which scheme was just used to restore. This lazily
        // migrates legacy-scheme local storage to Argon2 on every successful restore.
        val newSalt = argon2CryptoManager.generateSalt()
        val (newHash, _) = argon2CryptoManager.hash(password, newSalt)
        backupEncryptionPreferencesManager.updateBackupEncryptionHash(
            hash = newHash,
            salt = newSalt,
            scheme = EncryptionScheme.ARGON2_GCM
        )
        preferencesManager.updateLastBackupTimestamp(timestamp)
        logI { "Updated last backup timestamp" }
    }

    override suspend fun tryClearLocalCache() {
        trySuspend {
            backupService.clearCache()
        }
    }

    private fun backupFolderName(email: String): String = "$email backup"

    override suspend fun setBackupError(error: FatalBackupError?) =
        preferencesManager.updateFatalBackupError(error)

    override suspend fun restoreBackupJobs(): Unit = withContext(Dispatchers.IO) {
        val backupInterval = configDao.getBackupInterval()
            ?.let { BackupInterval.valueOf(it) }
            ?: return@withContext
        if (backupInterval == BackupInterval.MANUAL) backupWorkManager.cancelPeriodicBackupWork()
        backupWorkManager.schedulePeriodicBackupWork(backupInterval)
    }

}

internal const val BACKUP_MIME_TYPE = "application/octet-stream"
internal const val APP_DATA_SPACE = "appDataFolder"
internal const val G_DRIVE_FOLDER_MIME_TYPE = "application/vnd.google-apps.folder"
//const val G_DRIVE_SHORTCUT_MIME_TYPE = "application/vnd.google-apps.shortcut"

internal class NoBackupFoundThrowable : Throwable("No Backups Found")
internal class BackupDownloadFailedThrowable : Throwable("Failed to download backup data")
internal class InvalidEncryptionPasswordThrowable : Throwable("")