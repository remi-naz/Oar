package dev.ridill.oar.settings.data.backup

import dev.ridill.oar.util.assertThat
import kotlin.io.encoding.Base64
import kotlin.test.Test

/**
 * Checks that the golden vectors have the shape of the backup contract, read by hand here so the
 * check does not depend on the code it pins. Decryption itself needs Argon2 and is checked by the
 * app's instrumented `BackupGoldenVectorTest`.
 */
class BackupGoldenVectorsTest {

    private val plaintext = Base64.decode(BackupGoldenVectors.PLAINTEXT_BASE64)
    private val backupFile = Base64.decode(BackupGoldenVectors.BACKUP_FILE_BASE64)

    @Test
    fun plaintext_holdsDbWalAndShmSectionsWithBigEndianSizes() {
        var offset = 0
        val dbSize = plaintext.readIntBe(offset)
        offset += Int.SIZE_BYTES + dbSize
        val walSize = plaintext.readIntBe(offset)
        offset += Int.SIZE_BYTES + walSize
        val shmSize = plaintext.readIntBe(offset)
        offset += Int.SIZE_BYTES + shmSize

        assertThat(dbSize).isEqualTo(BackupGoldenVectors.DB_SIZE)
        assertThat(walSize).isEqualTo(BackupGoldenVectors.WAL_SIZE)
        assertThat(shmSize).isEqualTo(BackupGoldenVectors.SHM_SIZE)
        assertThat(offset).isEqualTo(plaintext.size)
    }

    @Test
    fun plaintextDb_isSqliteFileWithUserVersion14() {
        val db = plaintext.copyOfRange(Int.SIZE_BYTES, Int.SIZE_BYTES + BackupGoldenVectors.DB_SIZE)

        assertThat(db.copyOfRange(0, SQLITE_MAGIC.size).decodeToString())
            .isEqualTo(SQLITE_MAGIC.decodeToString())
        assertThat(db.readIntBe(SQLITE_USER_VERSION_OFFSET))
            .isEqualTo(BackupGoldenVectors.DB_USER_VERSION)
    }

    @Test
    fun backupFile_startsWithIvSizeAndIv_thenCiphertextWithTag() {
        val ivSize = backupFile.readIntBe(0)
        val iv = backupFile.copyOfRange(Int.SIZE_BYTES, Int.SIZE_BYTES + ivSize)
        val ciphertextSize = backupFile.size - Int.SIZE_BYTES - ivSize

        assertThat(ivSize).isEqualTo(GCM_NONCE_SIZE)
        assertThat(Base64.encode(iv)).isEqualTo(BackupGoldenVectors.NONCE_BASE64)
        assertThat(ciphertextSize).isEqualTo(plaintext.size + GCM_TAG_SIZE)
    }

    private fun ByteArray.readIntBe(offset: Int): Int =
        (this[offset].toInt() and 0xFF shl 24) or
                (this[offset + 1].toInt() and 0xFF shl 16) or
                (this[offset + 2].toInt() and 0xFF shl 8) or
                (this[offset + 3].toInt() and 0xFF)
}

private val SQLITE_MAGIC = "SQLite format 3\u0000".encodeToByteArray()
private const val SQLITE_USER_VERSION_OFFSET = 60
private const val GCM_NONCE_SIZE = 12
private const val GCM_TAG_SIZE = 16
