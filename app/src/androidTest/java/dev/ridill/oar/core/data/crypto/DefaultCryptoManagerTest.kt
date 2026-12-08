package dev.ridill.oar.core.data.crypto

import com.google.common.truth.Truth.assertThat
import dev.ridill.oar.core.domain.crypto.DecryptionFailedException
import org.junit.Assert.assertThrows
import org.junit.Test
import kotlin.io.encoding.Base64

/**
 * Guards the legacy BCrypt -> PBKDF2 -> AES/CBC format, so backups made before the
 * Argon2id migration stay restorable. The vector was generated outside the app, with
 * Python's hashlib.pbkdf2_hmac (SHA-256, 65536 iterations, 16 byte key) and `openssl enc -aes-128-cbc`.
 *
 * Instrumented because the scheme uses "AES/CBC/PKCS7Padding", which only Android's crypto
 * provider supports; the host JDK has no provider for it.
 */
@Suppress("DEPRECATION")
class DefaultCryptoManagerTest {

    private val cryptoManager = DefaultCryptoManager()

    @Test
    fun decrypt_legacyVector_returnsPlaintext() {
        val decrypted = cryptoManager.decrypt(
            encryptedData = Base64.decode(LEGACY_CIPHERTEXT),
            iv = Base64.decode(LEGACY_IV),
            password = LEGACY_PASSWORD,
            salt = LEGACY_SALT
        )

        assertThat(decrypted.decodeToString()).isEqualTo(LEGACY_PLAINTEXT)
    }

    @Test
    fun decrypt_withWrongPassword_throwsDecryptionFailedException() {
        assertThrows(DecryptionFailedException::class.java) {
            cryptoManager.decrypt(
                encryptedData = Base64.decode(LEGACY_CIPHERTEXT),
                iv = Base64.decode(LEGACY_IV),
                password = "${LEGACY_PASSWORD}_Wrong",
                salt = LEGACY_SALT
            )
        }
    }

    @Test
    fun encrypt_isNotSupported() {
        assertThrows(RuntimeException::class.java) {
            cryptoManager.encrypt(LEGACY_PLAINTEXT.encodeToByteArray(), LEGACY_PASSWORD, LEGACY_SALT)
        }
    }

    @Test
    fun bcryptHash_verifiesOnlyTheSamePassword() {
        val salt = "\$2a\$04\$abcdefghijklmnopqrstuu" // Low cost keeps the test fast
        val (hash, _) = cryptoManager.hash(LEGACY_PASSWORD, salt)

        assertThat(cryptoManager.areHashesMatch(LEGACY_PASSWORD, hash)).isTrue()
        assertThat(cryptoManager.areHashesMatch("${LEGACY_PASSWORD}_Wrong", hash)).isFalse()
    }

    private companion object {
        const val LEGACY_PASSWORD = "Legacy_Password1"
        const val LEGACY_SALT = "\$2a\$15\$abcdefghijklmnopqrstuu"
        const val LEGACY_IV = "AAECAwQFBgcICQoLDA0ODw=="
        const val LEGACY_CIPHERTEXT = "xRGOBrCKHRoUpGC88W/PH0y4BJ7tJSBUauVwfkKitxY="
        const val LEGACY_PLAINTEXT = "Oar legacy plaintext"
    }
}
