package dev.ridill.oar.core.data.crypto

import dev.ridill.oar.core.domain.crypto.PasswordBasedCryptoManager

import android.util.Base64
import com.google.common.truth.Truth.assertThat
import dev.ridill.oar.core.domain.crypto.DecryptionFailedException
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test

/**
 * Instrumented because Argon2Kt loads a native library that only exists for Android ABIs, so
 * it cannot run as a host JVM unit test.
 */
class Argon2CryptoManagerTest {

    private lateinit var cryptoManager: PasswordBasedCryptoManager
    private val password = "Test_Password"

    @Before
    fun setUp() {
        cryptoManager = Argon2CryptoManager()
    }

    @Test
    fun hashingSamePasswordTwice_producesDifferentHashes() {
        val (hash1, _) = cryptoManager.hash(password)
        val (hash2, _) = cryptoManager.hash(password)

        assertThat(hash1).isNotEqualTo(hash2)
    }

    @Test
    fun areHashesMatch_withSamePassword_returnsTrue() {
        val (hash, _) = cryptoManager.hash(password, cryptoManager.generateSalt())

        assertThat(cryptoManager.areHashesMatch(password, hash)).isTrue()
    }

    @Test
    fun areHashesMatch_withDifferentPassword_returnsFalse() {
        val (hash, _) = cryptoManager.hash(password, cryptoManager.generateSalt())

        assertThat(cryptoManager.areHashesMatch("${password}_Diff", hash)).isFalse()
    }

    // Golden vectors captured from the Argon2id -> AES-256/GCM implementation before it moved
    // behind the common interface. They fail if key derivation or the ciphertext format changes,
    // which would make existing backups unrestorable.

    @Test
    fun decrypt_goldenVector_returnsPlaintext() {
        val decrypted = cryptoManager.decrypt(
            encryptedData = Base64.decode(GOLDEN_CIPHERTEXT, Base64.NO_WRAP),
            iv = Base64.decode(GOLDEN_IV, Base64.NO_WRAP),
            password = GOLDEN_PASSWORD,
            salt = GOLDEN_SALT
        )

        assertThat(String(decrypted)).isEqualTo(GOLDEN_PLAINTEXT)
    }

    @Test
    fun decrypt_withWrongPassword_throwsDecryptionFailedException() {
        assertThrows(DecryptionFailedException::class.java) {
            cryptoManager.decrypt(
                encryptedData = Base64.decode(GOLDEN_CIPHERTEXT, Base64.NO_WRAP),
                iv = Base64.decode(GOLDEN_IV, Base64.NO_WRAP),
                password = "${GOLDEN_PASSWORD}_Wrong",
                salt = GOLDEN_SALT
            )
        }
    }

    @Test
    fun hash_withGoldenSalt_matchesGoldenHash() {
        val (hash, salt) = cryptoManager.hash(GOLDEN_PASSWORD, GOLDEN_SALT)

        assertThat(hash).isEqualTo(GOLDEN_HASH)
        assertThat(salt).isEqualTo(GOLDEN_SALT)
        assertThat(cryptoManager.areHashesMatch(GOLDEN_PASSWORD, GOLDEN_HASH)).isTrue()
    }

    private companion object {
        const val GOLDEN_PASSWORD = "Golden_Password1"
        const val GOLDEN_SALT = "AAECAwQFBgcICQoLDA0ODw=="
        const val GOLDEN_IV = "jHWptZQvOXxfvVWU"
        const val GOLDEN_CIPHERTEXT = "9SMWGOWxH1DsUmkjD97ENH+1hlIaKI/71fUqFrwdnzKEIfYa"
        const val GOLDEN_PLAINTEXT = "Oar golden plaintext"
        const val GOLDEN_HASH =
            "\$argon2id\$v=19\$m=65536,t=3,p=4\$AAECAwQFBgcICQoLDA0ODw\$i0eRCGfPPUtp1NHAerBbYNv9FFu1mC5EIP9+14CZSuQ"
    }
}
