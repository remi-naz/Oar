package dev.ridill.oar.core.data.crypto

import dev.ridill.oar.core.data.util.toByteArray
import dev.ridill.oar.core.data.util.toNSData
import dev.ridill.oar.core.domain.crypto.DecryptionFailedException
import dev.ridill.oar.core.domain.crypto.EncryptionResult
import dev.ridill.oar.core.domain.crypto.KeystoreCryptoManager
import kotlinx.cinterop.CPointer
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import platform.CoreFoundation.CFDataRef
import platform.CoreFoundation.CFDictionaryAddValue
import platform.CoreFoundation.CFDictionaryCreateMutable
import platform.CoreFoundation.CFErrorRefVar
import platform.CoreFoundation.CFMutableDictionaryRef
import platform.CoreFoundation.CFRelease
import platform.CoreFoundation.CFTypeRef
import platform.CoreFoundation.CFTypeRefVar
import platform.CoreFoundation.kCFBooleanTrue
import platform.CoreFoundation.kCFTypeDictionaryKeyCallBacks
import platform.CoreFoundation.kCFTypeDictionaryValueCallBacks
import platform.Foundation.CFBridgingRelease
import platform.Foundation.CFBridgingRetain
import platform.Foundation.NSData
import platform.Foundation.NSNumber
import platform.Security.SecItemCopyMatching
import platform.Security.SecItemDelete
import platform.Security.SecKeyCopyPublicKey
import platform.Security.SecKeyCreateDecryptedData
import platform.Security.SecKeyCreateEncryptedData
import platform.Security.SecKeyCreateRandomKey
import platform.Security.SecKeyRef
import platform.Security.errSecSuccess
import platform.Security.kSecAttrAccessible
import platform.Security.kSecAttrAccessibleWhenUnlockedThisDeviceOnly
import platform.Security.kSecAttrApplicationTag
import platform.Security.kSecAttrIsPermanent
import platform.Security.kSecAttrKeyClass
import platform.Security.kSecAttrKeyClassPrivate
import platform.Security.kSecAttrKeySizeInBits
import platform.Security.kSecAttrKeyType
import platform.Security.kSecAttrKeyTypeECSECPrimeRandom
import platform.Security.kSecClass
import platform.Security.kSecClassKey
import platform.Security.kSecKeyAlgorithmECIESEncryptionCofactorVariableIVX963SHA256AESGCM
import platform.Security.kSecPrivateKeyAttrs
import platform.Security.kSecReturnRef

/**
 * [KeystoreCryptoManager] backed by the iOS Keychain. Each alias has a P-256 key pair whose private
 * key stays in the Keychain ([KeychainPrivateKeyStore]), readable only while the device is unlocked
 * and never moved to another device. Data is sealed with ECIES and AES-GCM
 * (`kSecKeyAlgorithmECIESEncryptionCofactorVariableIVX963SHA256AESGCM`), the Security framework's
 * authenticated encryption.
 *
 * The algorithm derives a fresh AES key and IV for every message and carries what it needs in the
 * ciphertext, so [EncryptionResult.iv] is empty and [decrypt] ignores its `iv`.
 */
@OptIn(ExperimentalForeignApi::class)
internal class IosKeystoreCryptoManager(
    private val keys: PrivateKeyStore
) : KeystoreCryptoManager {

    constructor() : this(KeychainPrivateKeyStore())

    override fun encrypt(rawData: ByteArray, alias: String): EncryptionResult {
        val privateKey = keys.find(alias) ?: keys.create(alias)
        val publicKey = SecKeyCopyPublicKey(privateKey)
        CFRelease(privateKey)
        checkNotNull(publicKey) { "No public key for $alias" }
        try {
            val sealed = transform(rawData) { input, error ->
                SecKeyCreateEncryptedData(publicKey, ALGORITHM, input, error)
            } ?: error("Encryption failed for $alias")
            return EncryptionResult(data = sealed, iv = ByteArray(0))
        } finally {
            CFRelease(publicKey)
        }
    }

    override fun decrypt(encryptedData: ByteArray, iv: ByteArray, alias: String): ByteArray {
        val privateKey = keys.find(alias) ?: throw DecryptionFailedException()
        try {
            return transform(encryptedData) { input, error ->
                SecKeyCreateDecryptedData(privateKey, ALGORITHM, input, error)
            } ?: throw DecryptionFailedException()
        } finally {
            CFRelease(privateKey)
        }
    }

    override fun deleteKey(alias: String) = keys.delete(alias)

    // Runs a SecKeyCreate*Data call on [input], returning null when it fails
    private inline fun transform(
        input: ByteArray,
        call: (CFDataRef?, CPointer<CFErrorRefVar>) -> CFDataRef?
    ): ByteArray? = withCFObjects(CFBridgingRetain(input.toNSData())) { (inputData) ->
        memScoped {
            val error = alloc<CFErrorRefVar>()
            @Suppress("UNCHECKED_CAST")
            val output = call(inputData as CFDataRef?, error.ptr)
            if (output == null) {
                error.value?.let(::CFRelease)
                null
            } else {
                (CFBridgingRelease(output) as NSData).toByteArray()
            }
        }
    }

    private companion object {
        val ALGORITHM = kSecKeyAlgorithmECIESEncryptionCofactorVariableIVX963SHA256AESGCM
    }
}

/** Where [IosKeystoreCryptoManager] keeps its private keys. Returned keys are owned by the caller. */
internal interface PrivateKeyStore {
    @OptIn(ExperimentalForeignApi::class)
    fun find(alias: String): SecKeyRef?

    @OptIn(ExperimentalForeignApi::class)
    fun create(alias: String): SecKeyRef

    fun delete(alias: String)
}

/** P-256 private keys stored in the Keychain, tagged by alias, usable only on this device while unlocked. */
@OptIn(ExperimentalForeignApi::class)
internal class KeychainPrivateKeyStore : PrivateKeyStore {

    override fun find(alias: String): SecKeyRef? = memScoped {
        val result = alloc<CFTypeRefVar>()
        val status = withKeyQuery(alias) { query ->
            CFDictionaryAddValue(query, kSecReturnRef, kCFBooleanTrue)
            SecItemCopyMatching(query, result.ptr)
        }
        @Suppress("UNCHECKED_CAST")
        if (status == errSecSuccess) result.value as SecKeyRef? else null
    }

    override fun create(alias: String): SecKeyRef = createP256PrivateKey(
        alias = alias,
        privateKeyAttributes = listOf(
            kSecAttrIsPermanent to kCFBooleanTrue,
            kSecAttrAccessible to kSecAttrAccessibleWhenUnlockedThisDeviceOnly,
        )
    )

    override fun delete(alias: String) {
        withKeyQuery(alias) { query -> SecItemDelete(query) }
    }

    // The private key item of [alias]; the block may add attributes before using it
    private inline fun <T> withKeyQuery(alias: String, block: (CFMutableDictionaryRef?) -> T): T =
        withCFObjects(CFBridgingRetain(keyTag(alias).toNSData())) { (tag) ->
            val query = mutableDictionary(
                kSecClass to kSecClassKey,
                kSecAttrKeyClass to kSecAttrKeyClassPrivate,
                kSecAttrApplicationTag to tag,
            )
            try {
                block(query)
            } finally {
                CFRelease(query)
            }
        }
}

/** Creates a P-256 private key tagged with [alias], with [privateKeyAttributes] added. */
@OptIn(ExperimentalForeignApi::class)
internal fun createP256PrivateKey(
    alias: String,
    privateKeyAttributes: List<Pair<CFTypeRef?, CFTypeRef?>>
): SecKeyRef = withCFObjects(
    CFBridgingRetain(keyTag(alias).toNSData()),
    CFBridgingRetain(NSNumber(int = KEY_SIZE_BITS))
) { (tag, keySize) ->
    val privateAttributes = mutableDictionary(
        *(privateKeyAttributes + (kSecAttrApplicationTag to tag)).toTypedArray()
    )
    val attributes = mutableDictionary(
        kSecAttrKeyType to kSecAttrKeyTypeECSECPrimeRandom,
        kSecAttrKeySizeInBits to keySize,
        kSecPrivateKeyAttrs to privateAttributes,
    )
    try {
        memScoped {
            val error = alloc<CFErrorRefVar>()
            SecKeyCreateRandomKey(attributes, error.ptr) ?: run {
                val reason = error.value?.let { CFBridgingRelease(it)?.toString() }
                error("Could not create a key for $alias: $reason")
            }
        }
    } finally {
        CFRelease(attributes)
        CFRelease(privateAttributes)
    }
}

private fun keyTag(alias: String): ByteArray = "$KEY_TAG_PREFIX$alias".encodeToByteArray()

private const val KEY_TAG_PREFIX = "dev.ridill.oar.keystore."
private const val KEY_SIZE_BITS = 256

/** A dictionary that retains its keys and values, so the caller may release its own references. */
@OptIn(ExperimentalForeignApi::class)
private fun mutableDictionary(vararg entries: Pair<CFTypeRef?, CFTypeRef?>): CFMutableDictionaryRef? =
    CFDictionaryCreateMutable(
        null,
        entries.size.toLong(),
        kCFTypeDictionaryKeyCallBacks.ptr,
        kCFTypeDictionaryValueCallBacks.ptr
    ).also { dictionary ->
        entries.forEach { (key, value) -> CFDictionaryAddValue(dictionary, key, value) }
    }

/** Releases [objects], which the caller owns, once [block] is done with them. */
@OptIn(ExperimentalForeignApi::class)
private inline fun <T> withCFObjects(vararg objects: CFTypeRef?, block: (List<CFTypeRef?>) -> T): T =
    try {
        block(objects.toList())
    } finally {
        objects.forEach { it?.let(::CFRelease) }
    }
