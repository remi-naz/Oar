package dev.ridill.oar.core.data.crypto

import dev.ridill.oar.core.data.util.NotSupportedOnIosException
import dev.ridill.oar.core.domain.crypto.EncryptionResult
import dev.ridill.oar.core.domain.crypto.HashSalt
import dev.ridill.oar.core.domain.crypto.PasswordBasedCryptoManager
import dev.ridill.oar.core.domain.crypto.SaltedHash

/**
 * [PasswordBasedCryptoManager] for iOS until Drive backup is built there. Only backups use it, and
 * a restore on Android must read what iOS writes, so it waits for the backup phase rather than
 * using a different algorithm now. No hash ever matches, and everything else throws.
 */
internal class UnsupportedPasswordBasedCryptoManager : PasswordBasedCryptoManager {
    override fun encrypt(rawData: ByteArray, password: String, salt: String): EncryptionResult =
        throw NotSupportedOnIosException(FEATURE)

    override fun decrypt(encryptedData: ByteArray, iv: ByteArray, password: String, salt: String): ByteArray =
        throw NotSupportedOnIosException(FEATURE)

    override fun generateSalt(): HashSalt = throw NotSupportedOnIosException(FEATURE)

    override fun hash(message: String, salt: String): SaltedHash = throw NotSupportedOnIosException(FEATURE)

    override fun areHashesMatch(value: String?, hash2: String?): Boolean = false

    private companion object {
        const val FEATURE = "Backup password encryption"
    }
}
