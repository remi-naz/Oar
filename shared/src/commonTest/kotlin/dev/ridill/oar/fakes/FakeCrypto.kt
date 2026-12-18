package dev.ridill.oar.fakes

import dev.ridill.oar.core.domain.crypto.DecryptionFailedException
import dev.ridill.oar.core.domain.crypto.EncryptionResult
import dev.ridill.oar.core.domain.crypto.HashSalt
import dev.ridill.oar.core.domain.crypto.PasswordBasedCryptoManager
import dev.ridill.oar.core.domain.crypto.SaltedHash

/**
 * Leaves the data as it is and only checks the password, so backup tests can run where Argon2 is
 * not available. The real ciphers are pinned by the app's instrumented golden vector tests.
 */
class FakePasswordBasedCryptoManager(
    private val password: String = PASSWORD
) : PasswordBasedCryptoManager {
    override fun encrypt(rawData: ByteArray, password: String, salt: String): EncryptionResult =
        EncryptionResult(data = rawData.copyOf(), iv = IV.copyOf())

    override fun decrypt(encryptedData: ByteArray, iv: ByteArray, password: String, salt: String): ByteArray {
        if (password != this.password || !iv.contentEquals(IV)) throw DecryptionFailedException()
        return encryptedData.copyOf()
    }

    override fun generateSalt(): HashSalt = SALT
    override fun hash(message: String, salt: String): SaltedHash = "hash:$message" to salt
    override fun areHashesMatch(value: String?, hash2: String?): Boolean = hash2 == "hash:$value"

    companion object {
        const val PASSWORD = "password"
        const val SALT = "salt"
        val IV = ByteArray(12) { it.toByte() }
    }
}
