package dev.ridill.oar.core.data.crypto

import dev.ridill.oar.core.domain.crypto.DecryptionFailedException
import dev.ridill.oar.settings.data.backup.BackupFileFormat
import dev.ridill.oar.settings.data.backup.BackupGoldenVectors
import okio.Buffer
import kotlin.io.encoding.Base64
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** Holds iOS to the bytes Android's argon2kt and JCA produce, through the shared golden vectors. */
class IosArgon2CryptoManagerTest {

    private val crypto = IosArgon2CryptoManager()

    @Test
    fun hash_withGoldenSalt_returnsGoldenEncodedHash() {
        val (hash, salt) = crypto.hash(BackupGoldenVectors.PASSWORD, BackupGoldenVectors.SALT_BASE64)

        assertEquals(BackupGoldenVectors.ENCODED_HASH, hash)
        assertEquals(BackupGoldenVectors.SALT_BASE64, salt)
    }

    @Test
    fun decrypt_goldenBackupFile_withEncodedHashAsPassword_returnsGoldenPlaintext() {
        val file = Base64.decode(BackupGoldenVectors.BACKUP_FILE_BASE64)
        val encrypted = BackupFileFormat().readEncrypted(Buffer().write(file))

        val plaintext = crypto.decrypt(
            encryptedData = encrypted.data,
            iv = encrypted.iv,
            password = BackupGoldenVectors.ENCODED_HASH,
            salt = BackupGoldenVectors.SALT_BASE64
        )

        assertContentEquals(Base64.decode(BackupGoldenVectors.PLAINTEXT_BASE64), plaintext)
    }

    @Test
    fun decrypt_withWrongPassword_throwsDecryptionFailedException() {
        val file = Base64.decode(BackupGoldenVectors.BACKUP_FILE_BASE64)
        val encrypted = BackupFileFormat().readEncrypted(Buffer().write(file))

        assertFailsWith<DecryptionFailedException> {
            crypto.decrypt(encrypted.data, encrypted.iv, "${BackupGoldenVectors.ENCODED_HASH}x", BackupGoldenVectors.SALT_BASE64)
        }
    }

    @Test
    fun encrypt_thenDecrypt_returnsTheData_withA12ByteNonceAnd16ByteTag() {
        val salt = crypto.generateSalt()
        val data = "Oar round trip".encodeToByteArray()

        val encrypted = crypto.encrypt(data, "password", salt)

        assertEquals(12, encrypted.iv.size)
        assertEquals(data.size + 16, encrypted.data.size)
        assertContentEquals(data, crypto.decrypt(encrypted.data, encrypted.iv, "password", salt))
    }

    @Test
    fun encrypt_twice_usesDifferentNonces() {
        val salt = crypto.generateSalt()

        assertNotEquals(
            crypto.encrypt(byteArrayOf(1), "password", salt).iv.toList(),
            crypto.encrypt(byteArrayOf(1), "password", salt).iv.toList()
        )
    }

    @Test
    fun generateSalt_is16RandomBytesInBase64() {
        val salt = crypto.generateSalt()

        assertEquals(16, Base64.decode(salt).size)
        assertNotEquals(salt, crypto.generateSalt())
    }

    @Test
    fun areHashesMatch_onlyForTheSamePassword() {
        assertTrue(crypto.areHashesMatch(BackupGoldenVectors.PASSWORD, BackupGoldenVectors.ENCODED_HASH))
        assertFalse(crypto.areHashesMatch("${BackupGoldenVectors.PASSWORD}x", BackupGoldenVectors.ENCODED_HASH))
        assertFalse(crypto.areHashesMatch(null, BackupGoldenVectors.ENCODED_HASH))
    }

    @Test
    fun emptyPassword_hashesAndMatches() {
        val (hash, _) = crypto.hash("", BackupGoldenVectors.SALT_BASE64)

        assertTrue(crypto.areHashesMatch("", hash))
    }
}
