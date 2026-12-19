package dev.ridill.oar.core.data.crypto

import dev.ridill.oar.core.domain.crypto.EncryptionResult
import dev.ridill.oar.core.domain.crypto.HashSalt
import dev.ridill.oar.core.domain.crypto.LegacyEncryptionNotSupportedException
import dev.ridill.oar.core.domain.crypto.PasswordBasedCryptoManager
import dev.ridill.oar.core.domain.crypto.SaltedHash

/**
 * The legacy scheme (bcrypt and PBKDF2 with AES-CBC) on iOS. Only backups made before Oar 1.4.1
 * use it, and Android never writes it again, so iOS does not implement it: every use throws
 * [LegacyEncryptionNotSupportedException], which the restore screens show as "back up again from
 * Android". No legacy hash ever matches.
 */
internal class UnsupportedLegacyCryptoManager : PasswordBasedCryptoManager {
    override fun encrypt(rawData: ByteArray, password: String, salt: String): EncryptionResult =
        throw LegacyEncryptionNotSupportedException()

    override fun decrypt(encryptedData: ByteArray, iv: ByteArray, password: String, salt: String): ByteArray =
        throw LegacyEncryptionNotSupportedException()

    override fun generateSalt(): HashSalt = throw LegacyEncryptionNotSupportedException()

    override fun hash(message: String, salt: String): SaltedHash =
        throw LegacyEncryptionNotSupportedException()

    override fun areHashesMatch(value: String?, hash2: String?): Boolean = false
}
