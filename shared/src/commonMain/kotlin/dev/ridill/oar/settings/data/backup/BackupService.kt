package dev.ridill.oar.settings.data.backup

import androidx.room.useWriterConnection
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.domain.crypto.DecryptionFailedException
import dev.ridill.oar.core.domain.crypto.EncryptionScheme
import dev.ridill.oar.core.domain.crypto.Hash
import dev.ridill.oar.core.domain.crypto.HashSalt
import dev.ridill.oar.core.domain.crypto.PasswordBasedCryptoManager
import dev.ridill.oar.core.domain.util.logI
import dev.ridill.oar.core.domain.util.logW
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.readAvailable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDateTime
import okio.Buffer
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath
import okio.buffer
import okio.use

/**
 * Builds the encrypted backup file from the database files, and restores them from a downloaded
 * backup, on any platform. [fileStore] says where the files are; [fileFormat] holds the layout.
 */
class BackupService(
    private val fileStore: BackupFileStore,
    private val fileSystem: FileSystem,
    private val database: OarDatabase,
    private val argon2CryptoManager: PasswordBasedCryptoManager,
    private val legacyCryptoManager: PasswordBasedCryptoManager,
    private val fileFormat: BackupFileFormat
) {

    /**
     * Throws [RestoreFailedThrowable], [BackupCachingFailedThrowable], [DecryptionFailedException],
     * and [BackupFromNewerAppVersionThrowable] without touching the database files.
     */
    suspend fun restoreBackupFromCache(
        passwordHash: Hash,
        passwordSalt: HashSalt,
        scheme: EncryptionScheme,
        timestamp: LocalDateTime
    ) = withContext(Dispatchers.IO) {
        val dbPath = fileStore.restoreDatabasePath
        val cachePath = fileStore.cacheDirectory() ?: throw BackupCachingFailedThrowable()
        logI { "Create decrypted cache" }
        val decryptedDataCache = cachePath / DB_TEMP_CACHE_FILENAME
        val encryptedDataCache = cachePath / buildRestoreCacheFileName(timestamp)
        if (!fileSystem.exists(encryptedDataCache)) throw RestoreFailedThrowable()

        logI { "Read iv and encrypted data" }
        val encrypted = fileSystem.source(encryptedDataCache).buffer()
            .use { fileFormat.readEncrypted(it) }
        ensureActive()
        logI { "Decrypt data" }
        val decryptedBytes = when (scheme) {
            EncryptionScheme.ARGON2_GCM -> argon2CryptoManager.decrypt(
                encryptedData = encrypted.data,
                iv = encrypted.iv,
                password = passwordHash,
                salt = passwordSalt
            )

            EncryptionScheme.LEGACY_BCRYPT_PBKDF2_CBC -> legacyCryptoManager.decrypt(
                encryptedData = encrypted.data,
                iv = encrypted.iv,
                password = passwordHash,
                salt = passwordSalt
            )
        }

        // Room's fallbackToDestructiveMigration also covers downgrades, so opening a database
        // newer than this app would wipe it. Refuse before anything is written.
        val backupDb = fileFormat.readPlaintext(Buffer().write(decryptedBytes)).db
        val backupVersion = fileFormat.databaseUserVersion(backupDb)
        if (backupVersion != null && backupVersion > OarDatabase.VERSION) {
            logW { "Backup database version $backupVersion is newer than ${OarDatabase.VERSION}" }
            throw BackupFromNewerAppVersionThrowable(backupVersion)
        }

        logI { "Write decrypted data to decrypted cache" }
        fileSystem.write(decryptedDataCache) { write(decryptedBytes) }
        ensureActive()

        logI { "Write decrypted cache to DB files" }
        val files = fileSystem.source(decryptedDataCache).buffer()
            .use { fileFormat.readPlaintext(it) }
        // A backup without a WAL or SHM section leaves that file empty, as before
        fileSystem.write(dbPath) { write(files.db) }
        fileSystem.write(dbPath.withSuffix(SQLITE_WAL_FILE_SUFFIX)) { write(files.wal ?: ByteArray(0)) }
        fileSystem.write(dbPath.withSuffix(SQLITE_SHM_FILE_SUFFIX)) { write(files.shm ?: ByteArray(0)) }
        // No checkpoint here: the live connections still hold the replaced files open. The app
        // restarts after a restore, and SQLite replays the restored WAL when it reopens the DB.
    }

    /** Throws [BackupCachingFailedThrowable]. */
    suspend fun buildBackupFile(
        password: String,
        passwordSalt: HashSalt,
    ): Path = withContext(Dispatchers.IO) {
        val dbPath = fileStore.databasePath
        val walPath = dbPath.withSuffix(SQLITE_WAL_FILE_SUFFIX)
        val shmPath = dbPath.withSuffix(SQLITE_SHM_FILE_SUFFIX)

        val cachePath = fileStore.cacheDirectory() ?: throw BackupCachingFailedThrowable()
        logI { "Create temp backup cache file" }
        val dbCache = cachePath / DB_TEMP_CACHE_FILENAME
        fileSystem.delete(dbCache)

        logI { "Checkpoint DB" }
        checkpointDb()
        logI { "Read DB data into temp backup cache file" }
        val files = BackupDbFiles(
            db = fileSystem.read(dbPath) { readByteArray() },
            wal = walPath.takeIf { fileSystem.exists(it) }?.let { fileSystem.read(it) { readByteArray() } },
            shm = shmPath.takeIf { fileSystem.exists(it) }?.let { fileSystem.read(it) { readByteArray() } }
        )
        fileSystem.write(dbCache) { fileFormat.writePlaintext(files, this) }
        ensureActive()

        logI { "Create DB backup file" }
        val encryptedBackupFile = cachePath / BACKUP_FILE_NAME
        fileSystem.delete(encryptedBackupFile)
        logI { "Encrypt temp backup cache data" }
        val encryptionResult = argon2CryptoManager.encrypt(
            rawData = fileSystem.read(dbCache) { readByteArray() },
            password = password,
            salt = passwordSalt
        )
        logI { "Write encrypted temp backup cache data to backup file" }
        fileSystem.write(encryptedBackupFile) { fileFormat.writeEncrypted(encryptionResult, this) }

        encryptedBackupFile
    }

    suspend fun clearCache() = withContext(Dispatchers.IO) {
        fileStore.cacheDirectory()?.let { fileSystem.deleteRecursively(it) }
        logI { "Cleared local cacheDir" }
    }

    /** Folds the WAL into the main DB file, so the copied files hold every committed write. */
    private suspend fun checkpointDb() {
        database.useWriterConnection { transactor ->
            transactor.usePrepared("PRAGMA wal_checkpoint(TRUNCATE)") { it.step() }
        }
    }

    fun doesRestoreCacheExist(timestamp: LocalDateTime): Boolean {
        val cachePath = fileStore.cacheDirectory() ?: throw RestoreFailedThrowable()
        return fileSystem.exists(cachePath / buildRestoreCacheFileName(timestamp))
    }

    /** Throws [RestoreFailedThrowable]. */
    suspend fun cacheDownloadedRestoreData(
        data: ByteReadChannel,
        dateTime: LocalDateTime,
        refreshCache: Boolean = false
    ) = withContext(Dispatchers.IO) {
        val cachePath = fileStore.cacheDirectory() ?: throw RestoreFailedThrowable()
        logI { "Create Restore Data Cache" }
        val restoreDataCache = cachePath / buildRestoreCacheFileName(dateTime)
        if (fileSystem.exists(restoreDataCache) && !refreshCache) return@withContext
        fileSystem.write(restoreDataCache) {
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                ensureActive()
                val bytesRead = data.readAvailable(buffer)
                if (bytesRead == -1) break
                write(buffer, 0, bytesRead)
            }
        }
    }

    private fun buildRestoreCacheFileName(timestamp: LocalDateTime): String =
        "$timestamp-$RESTORE_CACHE_FILE"

    /** The WAL and SHM files: the database path with a suffix, as SQLite names them */
    private fun Path.withSuffix(suffix: String): Path = "$this$suffix".toPath()
}

private const val DEFAULT_BUFFER_SIZE = 8 * 1024
private const val DB_TEMP_CACHE_FILENAME = "DBBackupCache.backup"
private const val SQLITE_WAL_FILE_SUFFIX = "-wal"
private const val SQLITE_SHM_FILE_SUFFIX = "-shm"
private const val RESTORE_CACHE_FILE = "RestoreCache.backup"

class BackupCachingFailedThrowable : Throwable("Failed to create backup cache")
class RestoreFailedThrowable : Throwable("Failed to restore data")

/** The backup's database has a newer schema than this app can open; the user must update first. */
class BackupFromNewerAppVersionThrowable(val backupVersion: Int) :
    Throwable("Backup database version $backupVersion is newer than ${OarDatabase.VERSION}")
