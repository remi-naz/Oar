package dev.ridill.oar.core.data.crypto

import dev.ridill.oar.core.data.crypto.argon2.ARGON2_OK
import dev.ridill.oar.core.data.crypto.argon2.Argon2_id
import dev.ridill.oar.core.data.crypto.argon2.argon2_encodedlen
import dev.ridill.oar.core.data.crypto.argon2.argon2id_hash_encoded
import dev.ridill.oar.core.data.crypto.argon2.argon2id_hash_raw
import dev.ridill.oar.core.data.crypto.argon2.argon2id_verify
import dev.ridill.oar.core.domain.crypto.DecryptionFailedException
import dev.ridill.oar.core.domain.crypto.EncryptionResult
import dev.ridill.oar.core.domain.crypto.HashSalt
import dev.ridill.oar.core.domain.crypto.PasswordBasedCryptoManager
import dev.ridill.oar.core.domain.crypto.SaltedHash
import dev.ridill.oar.core.domain.util.rethrowIfCoroutineCancellation
import dev.whyoleg.cryptography.BinarySize.Companion.bits
import dev.whyoleg.cryptography.CryptographyProvider
import dev.whyoleg.cryptography.DelicateCryptographyApi
import dev.whyoleg.cryptography.algorithms.AES
import dev.whyoleg.cryptography.providers.cryptokit.CryptoKit
import dev.whyoleg.cryptography.random.CryptographyRandom
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.toKString
import kotlinx.cinterop.usePinned
import kotlin.io.encoding.Base64

/**
 * iOS twin of Android's `Argon2CryptoManager`, with the same output byte for byte: Argon2id
 * (t=3, m=64 MiB, p=4, 32-byte hash, 16-byte salt in Base64 with padding) from the vendored
 * reference C code, and AES-256-GCM (12-byte random nonce, 128-bit tag) through CryptoKit.
 * [hash] returns the encoded Argon2 string; the AES key is the raw Argon2id hash of the password
 * given to [encrypt] and [decrypt], which for backups is that encoded string.
 */
@OptIn(ExperimentalForeignApi::class, DelicateCryptographyApi::class)
internal class IosArgon2CryptoManager : PasswordBasedCryptoManager {

    private val aesGcm = CryptographyProvider.CryptoKit.get(AES.GCM)

    override fun encrypt(rawData: ByteArray, password: String, salt: String): EncryptionResult {
        val nonce = CryptographyRandom.nextBytes(GCM_NONCE_LENGTH_BYTES)
        val data = cipher(password, salt).encryptWithIvBlocking(nonce, rawData)
        return EncryptionResult(data = data, iv = nonce)
    }

    override fun decrypt(encryptedData: ByteArray, iv: ByteArray, password: String, salt: String): ByteArray =
        try {
            cipher(password, salt).decryptWithIvBlocking(iv, encryptedData)
        } catch (t: Throwable) {
            t.rethrowIfCoroutineCancellation()
            throw DecryptionFailedException(t)
        }

    override fun generateSalt(): HashSalt =
        Base64.encode(CryptographyRandom.nextBytes(SALT_LENGTH_BYTES))

    override fun hash(message: String, salt: String): SaltedHash {
        val password = message.encodeToByteArray()
        val saltBytes = decodeSalt(salt)
        val encodedLength = argon2_encodedlen(
            TIME_COST.convert(), MEMORY_COST_KIB.convert(), PARALLELISM.convert(),
            saltBytes.size.convert(), KEY_LENGTH_BYTES.convert(), Argon2_id
        ).toInt()
        val encoded = ByteArray(encodedLength)
        val result = password.usePinnedOrNull { pwd ->
            saltBytes.usePinned { s ->
                encoded.usePinned { out ->
                    argon2id_hash_encoded(
                        TIME_COST.convert(), MEMORY_COST_KIB.convert(), PARALLELISM.convert(),
                        pwd, password.size.convert(),
                        s.addressOf(0), saltBytes.size.convert(),
                        KEY_LENGTH_BYTES.convert(),
                        out.addressOf(0), encodedLength.convert()
                    )
                }
            }
        }
        check(result == ARGON2_OK) { "Argon2 hashing failed with code $result" }
        return encoded.usePinned { it.addressOf(0).toKString() } to salt
    }

    override fun areHashesMatch(value: String?, hash2: String?): Boolean {
        if (value == null || hash2 == null) return false
        val password = value.encodeToByteArray()
        return password.usePinnedOrNull { pwd ->
            argon2id_verify(hash2, pwd, password.size.convert())
        } == ARGON2_OK
    }

    private fun cipher(password: String, salt: String) = aesGcm.keyDecoder()
        .decodeFromByteArrayBlocking(AES.Key.Format.RAW, rawKey(password, salt))
        .cipher(GCM_TAG_LENGTH_BITS.bits)

    private fun rawKey(password: String, salt: String): ByteArray {
        val passwordBytes = password.encodeToByteArray()
        val saltBytes = decodeSalt(salt)
        val key = ByteArray(KEY_LENGTH_BYTES)
        val result = passwordBytes.usePinnedOrNull { pwd ->
            saltBytes.usePinned { s ->
                key.usePinned { out ->
                    argon2id_hash_raw(
                        TIME_COST.convert(), MEMORY_COST_KIB.convert(), PARALLELISM.convert(),
                        pwd, passwordBytes.size.convert(),
                        s.addressOf(0), saltBytes.size.convert(),
                        out.addressOf(0), KEY_LENGTH_BYTES.convert()
                    )
                }
            }
        }
        check(result == ARGON2_OK) { "Argon2 key derivation failed with code $result" }
        return key
    }

    /** Android decodes with `Base64.NO_WRAP`, which takes the salt with or without padding */
    private fun decodeSalt(salt: String): ByteArray = SALT_BASE64.decode(salt)

    /** Argon2 accepts a null pointer for an empty password; Kotlin can't pin an empty array */
    private inline fun <R> ByteArray.usePinnedOrNull(block: (kotlinx.cinterop.CPointer<kotlinx.cinterop.ByteVar>?) -> R): R =
        if (isEmpty()) block(null) else usePinned { block(it.addressOf(0)) }

    private companion object {
        const val TIME_COST = 3
        const val MEMORY_COST_KIB = 65536
        const val PARALLELISM = 4
        const val KEY_LENGTH_BYTES = 32
        const val SALT_LENGTH_BYTES = 16
        const val GCM_NONCE_LENGTH_BYTES = 12
        const val GCM_TAG_LENGTH_BITS = 128
        val SALT_BASE64 = Base64.Default.withPadding(Base64.PaddingOption.PRESENT_OPTIONAL)
    }
}
