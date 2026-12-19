package dev.ridill.oar.settings.data.backup

import dev.ridill.oar.core.domain.crypto.EncryptionResult
import okio.Buffer
import okio.BufferedSink
import okio.BufferedSource

/**
 * Name of the backup file in Drive. Restore finds backups by this name, so it never changes. It
 * was built from the Android `app_name` string ("Oar") until the backup code moved to `shared`.
 */
const val BACKUP_FILE_NAME = "Oar_db.backup"

/** The SQLite files a backup carries. [wal] and [shm] are null when the backup has no section for them. */
class BackupDbFiles(
    val db: ByteArray,
    val wal: ByteArray?,
    val shm: ByteArray?
)

/**
 * The byte layout of a Drive backup, the same on every platform. Integers are Int32 big-endian.
 *
 * - The uploaded file: `[ivSize][iv][ciphertext]`, the ciphertext being AES-256-GCM with the tag
 *   appended.
 * - The plaintext inside it: `[dbSize][db][walSize][wal][shmSize][shm]`. The WAL and SHM sections
 *   are optional: a backup may end after the DB or the WAL section.
 *
 * Changing either layout makes existing backups unrestorable.
 */
class BackupFileFormat {

    /** Writes the plaintext layout. A null WAL or SHM writes no section, as Android always has. */
    fun writePlaintext(files: BackupDbFiles, sink: BufferedSink) {
        sink.writeSection(files.db)
        files.wal?.let { sink.writeSection(it) }
        files.shm?.let { sink.writeSection(it) }
    }

    /** Reads the plaintext layout. A missing WAL or SHM section reads as null. */
    fun readPlaintext(source: BufferedSource): BackupDbFiles {
        val db = source.readSection()
        val wal = if (source.exhausted()) null else source.readSection()
        val shm = if (source.exhausted()) null else source.readSection()
        return BackupDbFiles(db = db, wal = wal, shm = shm)
    }

    /** Writes the uploaded file layout: the IV with its size, then the ciphertext. */
    fun writeEncrypted(encrypted: EncryptionResult, sink: BufferedSink) {
        sink.writeSection(encrypted.iv)
        sink.write(encrypted.data)
    }

    /** Reads the uploaded file layout. The ciphertext is everything after the IV. */
    fun readEncrypted(source: BufferedSource): EncryptionResult {
        val iv = source.readSection()
        val data = source.readByteArray()
        return EncryptionResult(data = data, iv = iv)
    }

    /**
     * The `user_version` in a SQLite database header, which Room sets to the schema version: the
     * 4 big-endian bytes at offset 60. Null when [db] is too short to hold a header.
     */
    fun databaseUserVersion(db: ByteArray): Int? {
        if (db.size < SQLITE_USER_VERSION_OFFSET + Int.SIZE_BYTES) return null
        return Buffer().write(db, SQLITE_USER_VERSION_OFFSET, Int.SIZE_BYTES).readInt()
    }

    private fun BufferedSink.writeSection(bytes: ByteArray) {
        writeInt(bytes.size)
        write(bytes)
    }

    private fun BufferedSource.readSection(): ByteArray = readByteArray(readInt().toLong())
}

private const val SQLITE_USER_VERSION_OFFSET = 60
