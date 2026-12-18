package dev.ridill.oar.settings.data.backup

import dev.ridill.oar.core.domain.crypto.EncryptionResult
import dev.ridill.oar.util.assertThat
import okio.Buffer
import kotlin.io.encoding.Base64
import kotlin.test.Test

class BackupFileFormatTest {

    private val format = BackupFileFormat()
    private val goldenPlaintext = Base64.decode(BackupGoldenVectors.PLAINTEXT_BASE64)
    private val goldenBackupFile = Base64.decode(BackupGoldenVectors.BACKUP_FILE_BASE64)

    @Test
    fun readPlaintext_goldenVector_givesDbWalAndShm() {
        val files = format.readPlaintext(Buffer().write(goldenPlaintext))

        assertThat(files.db.size).isEqualTo(BackupGoldenVectors.DB_SIZE)
        assertThat(files.wal?.size).isEqualTo(BackupGoldenVectors.WAL_SIZE)
        assertThat(files.shm?.size).isEqualTo(BackupGoldenVectors.SHM_SIZE)
    }

    @Test
    fun writePlaintext_filesReadFromGoldenVector_givesGoldenBytes() {
        val files = format.readPlaintext(Buffer().write(goldenPlaintext))
        val sink = Buffer()

        format.writePlaintext(files, sink)

        assertThat(sink.readByteArray().contentEquals(goldenPlaintext)).isTrue()
    }

    @Test
    fun readPlaintext_withoutWalAndShmSections_givesNull() {
        val sink = Buffer()
        format.writePlaintext(BackupDbFiles(db = byteArrayOf(1, 2, 3), wal = null, shm = null), sink)

        val files = format.readPlaintext(sink)

        assertThat(files.db.toList()).containsExactly(1.toByte(), 2.toByte(), 3.toByte()).inOrder()
        assertThat(files.wal).isNull()
        assertThat(files.shm).isNull()
    }

    @Test
    fun readPlaintext_withWalButNoShmSection_givesWalAndNullShm() {
        val sink = Buffer()
        format.writePlaintext(BackupDbFiles(db = byteArrayOf(1), wal = byteArrayOf(2, 3), shm = null), sink)

        val files = format.readPlaintext(sink)

        assertThat(files.wal?.toList()).isEqualTo(listOf<Byte>(2, 3))
        assertThat(files.shm).isNull()
    }

    @Test
    fun databaseUserVersion_goldenDb_is14() {
        val files = format.readPlaintext(Buffer().write(goldenPlaintext))

        assertThat(format.databaseUserVersion(files.db)).isEqualTo(BackupGoldenVectors.DB_USER_VERSION)
    }

    @Test
    fun databaseUserVersion_tooShortForAHeader_isNull() {
        assertThat(format.databaseUserVersion(ByteArray(63))).isNull()
    }

    @Test
    fun readEncrypted_goldenBackupFile_givesNonceAndCiphertext() {
        val encrypted = format.readEncrypted(Buffer().write(goldenBackupFile))

        assertThat(Base64.encode(encrypted.iv)).isEqualTo(BackupGoldenVectors.NONCE_BASE64)
        assertThat(encrypted.data.size).isEqualTo(goldenPlaintext.size + GCM_TAG_SIZE)
    }

    @Test
    fun writeEncrypted_readFromGoldenBackupFile_givesGoldenBytes() {
        val encrypted = format.readEncrypted(Buffer().write(goldenBackupFile))
        val sink = Buffer()

        format.writeEncrypted(EncryptionResult(data = encrypted.data, iv = encrypted.iv), sink)

        assertThat(sink.readByteArray().contentEquals(goldenBackupFile)).isTrue()
    }
}

private const val GCM_TAG_SIZE = 16
