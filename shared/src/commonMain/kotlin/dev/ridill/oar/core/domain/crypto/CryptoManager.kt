package dev.ridill.oar.core.domain.crypto

typealias Hash = String
typealias HashSalt = String
typealias SaltedHash = Pair<Hash, HashSalt>

/**
 * ARGON2_GCM is the current scheme, always written for new backups/hashes.
 * LEGACY_BCRYPT_PBKDF2_CBC is decrypt/verify-only, kept so pre-migration local hashes and
 * cloud backups remain readable; it is never written again.
 */
enum class EncryptionScheme {
    LEGACY_BCRYPT_PBKDF2_CBC,
    ARGON2_GCM;

    companion object {
        fun fromTag(tag: String?): EncryptionScheme =
            entries.firstOrNull { it.name == tag } ?: LEGACY_BCRYPT_PBKDF2_CBC
    }
}

/**
 * Platform-independent contract for password based encryption and hashing.
 * Platform implementations must keep key derivation and ciphertext formats stable,
 * so data written by one version (or platform) stays readable by another.
 */
interface PasswordBasedCryptoManager {
    fun encrypt(
        rawData: ByteArray,
        password: String,
        salt: String
    ): EncryptionResult

    /**
     * @throws DecryptionFailedException when the data can't be decrypted,
     * for example because of a wrong password or tampered data
     */
    @Throws(DecryptionFailedException::class)
    fun decrypt(
        encryptedData: ByteArray,
        iv: ByteArray,
        password: String,
        salt: String
    ): ByteArray

    fun generateSalt(): HashSalt
    fun hash(
        message: String,
        salt: String = generateSalt()
    ): SaltedHash

    fun areHashesMatch(value: String?, hash2: String?): Boolean
}

/**
 * Encrypts with keys held by the platform's secure key storage, identified by an alias.
 */
interface KeystoreCryptoManager {
    fun encrypt(rawData: ByteArray, alias: String): EncryptionResult

    @Throws(DecryptionFailedException::class)
    fun decrypt(encryptedData: ByteArray, iv: ByteArray, alias: String): ByteArray

    /** Deletes the key for [alias], if it exists */
    fun deleteKey(alias: String)
}

data class EncryptionResult(
    val data: ByteArray,
    val iv: ByteArray
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is EncryptionResult) return false

        if (!data.contentEquals(other.data)) return false
        return iv.contentEquals(other.iv)
    }

    override fun hashCode(): Int {
        var result = data.contentHashCode()
        result = 31 * result + iv.contentHashCode()
        return result
    }
}

/** Thrown when encrypted data can't be decrypted, eg. due to a wrong password or tampered data */
class DecryptionFailedException(cause: Throwable? = null) :
    Exception("Failed to decrypt data", cause)

/**
 * The legacy scheme ([EncryptionScheme.LEGACY_BCRYPT_PBKDF2_CBC]) is not available on this
 * platform. Only iOS throws it: such backups must be made again from Oar on Android.
 */
class LegacyEncryptionNotSupportedException :
    Exception("The legacy backup encryption scheme is not supported on this platform")
