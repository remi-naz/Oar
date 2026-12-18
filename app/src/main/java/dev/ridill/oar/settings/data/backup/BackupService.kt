package dev.ridill.oar.settings.data.backup

import android.content.Context
import androidx.room.useWriterConnection
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.domain.crypto.DecryptionFailedException
import dev.ridill.oar.core.domain.crypto.EncryptionScheme
import dev.ridill.oar.core.domain.crypto.Hash
import dev.ridill.oar.core.domain.crypto.HashSalt
import dev.ridill.oar.core.domain.crypto.PasswordBasedCryptoManager
import dev.ridill.oar.core.domain.util.logI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDateTime
import okio.buffer
import okio.sink
import okio.source
import java.io.File
import java.io.InputStream

internal class BackupService(
    private val context: Context,
    private val database: OarDatabase,
    private val argon2CryptoManager: PasswordBasedCryptoManager,
    private val legacyCryptoManager: PasswordBasedCryptoManager,
    private val fileFormat: BackupFileFormat
) {

    @Throws(
        RestoreFailedThrowable::class,
        BackupCachingFailedThrowable::class,
        DecryptionFailedException::class
    )
    suspend fun restoreBackupFromCache(
        passwordHash: Hash,
        passwordSalt: HashSalt,
        scheme: EncryptionScheme,
        timestamp: LocalDateTime
    ) = withContext(Dispatchers.IO) {
        val dbFile = context.getDatabasePath(OarDatabase.NAME)
        val dbWalFile = File(dbFile.path + SQLITE_WAL_FILE_SUFFIX)
        val dbShmFile = File(dbFile.path + SQLITE_SHM_FILE_SUFFIX)

        val cachePath = context.externalCacheDir ?: throw BackupCachingFailedThrowable()
        logI { "Create decrypted cache" }
        val decryptedDataCache = File(cachePath, DB_TEMP_CACHE_FILENAME)
        val encryptedDataCache = File(cachePath, buildRestoreCacheFileName(timestamp))
        if (!encryptedDataCache.exists()) throw RestoreFailedThrowable()

        logI { "Read iv and encrypted data" }
        val encrypted = encryptedDataCache.source().buffer().use { fileFormat.readEncrypted(it) }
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

        logI { "Write decrypted data to decrypted cache" }
        decryptedDataCache.sink().buffer().use { it.write(decryptedBytes) }
        ensureActive()

        logI { "Write decrypted cache to DB files" }
        val files = decryptedDataCache.source().buffer().use { fileFormat.readPlaintext(it) }
        // A backup without a WAL or SHM section leaves that file empty, as before
        dbFile.writeBytes(files.db)
        dbWalFile.writeBytes(files.wal ?: ByteArray(0))
        dbShmFile.writeBytes(files.shm ?: ByteArray(0))
        // No checkpoint here: the live connections still hold the replaced files open. The app
        // restarts after a restore, and SQLite replays the restored WAL when it reopens the DB.
    }

    @Throws(BackupCachingFailedThrowable::class)
    suspend fun buildBackupFile(
        password: String,
        passwordSalt: HashSalt,
    ): File = withContext(Dispatchers.IO) {
        val dbFile = context.getDatabasePath(OarDatabase.NAME)
        val dbWalFile = File(dbFile.path + SQLITE_WAL_FILE_SUFFIX)
        val dbShmFile = File(dbFile.path + SQLITE_SHM_FILE_SUFFIX)

        val cachePath = context.externalCacheDir ?: throw BackupCachingFailedThrowable()
        logI { "Create temp backup cache file" }
        val dbCache = File(cachePath, DB_TEMP_CACHE_FILENAME)
        if (dbCache.exists()) dbCache.delete()

        logI { "Checkpoint DB" }
        checkpointDb()
        logI { "Read DB data into temp backup cache file" }
        val files = BackupDbFiles(
            db = dbFile.readBytes(),
            wal = dbWalFile.takeIf { it.exists() }?.readBytes(),
            shm = dbShmFile.takeIf { it.exists() }?.readBytes()
        )
        dbCache.sink().buffer().use { fileFormat.writePlaintext(files, it) }
        ensureActive()

        logI { "Create DB backup file" }
        val encryptedBackupFile = File(cachePath, BACKUP_FILE_NAME)
        if (encryptedBackupFile.exists()) encryptedBackupFile.delete()
        logI { "Encrypt temp backup cache data" }
        val encryptionResult = argon2CryptoManager.encrypt(
            rawData = dbCache.readBytes(),
            password = password,
            salt = passwordSalt
        )
        logI { "Write encrypted temp backup cache data to backup file" }
        encryptedBackupFile.sink().buffer().use { fileFormat.writeEncrypted(encryptionResult, it) }

        encryptedBackupFile
    }

    suspend fun clearCache() = withContext(Dispatchers.IO) {
        val cacheDir = context.externalCacheDir
        cacheDir?.deleteRecursively()
        logI { "Cleared local cacheDir" }
    }

    /** Folds the WAL into the main DB file, so the copied files hold every committed write. */
    private suspend fun checkpointDb() {
        database.useWriterConnection { transactor ->
            transactor.usePrepared("PRAGMA wal_checkpoint(TRUNCATE)") { it.step() }
        }
    }

    fun doesRestoreCacheExist(timestamp: LocalDateTime): Boolean {
        val cachePath = context.externalCacheDir ?: throw RestoreFailedThrowable()
        val restoreCacheFile = File(cachePath, buildRestoreCacheFileName(timestamp))
        return restoreCacheFile.exists()
    }

    @Throws(RestoreFailedThrowable::class)
    suspend fun cacheDownloadedRestoreData(
        dataStream: InputStream,
        dateTime: LocalDateTime,
        refreshCache: Boolean = false
    ) = withContext(Dispatchers.IO) {
        val cachePath = context.externalCacheDir ?: throw RestoreFailedThrowable()
        logI { "Create Restore Data Cache" }
        val restoreDataCache = File(cachePath, buildRestoreCacheFileName(dateTime))
        if (restoreDataCache.exists() && !refreshCache) return@withContext
        dataStream.use { inputStream ->
            restoreDataCache.outputStream().buffered().use { outputStream ->
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                while (true) {
                    ensureActive()
                    val bytesRead = inputStream.read(buffer)
                    if (bytesRead == -1) break
                    outputStream.write(buffer, 0, bytesRead)
                }
            }
        }
    }

    private fun buildRestoreCacheFileName(timestamp: LocalDateTime): String =
        "$timestamp-$RESTORE_CACHE_FILE"
}

private const val DB_TEMP_CACHE_FILENAME = "DBBackupCache.backup"
private const val SQLITE_WAL_FILE_SUFFIX = "-wal"
private const val SQLITE_SHM_FILE_SUFFIX = "-shm"
private const val RESTORE_CACHE_FILE = "RestoreCache.backup"

internal class BackupCachingFailedThrowable : Throwable("Failed to create backup cache")
internal class RestoreFailedThrowable : Throwable("Failed to restore data")