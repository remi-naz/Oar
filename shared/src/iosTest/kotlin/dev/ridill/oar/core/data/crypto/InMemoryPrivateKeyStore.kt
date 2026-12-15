package dev.ridill.oar.core.data.crypto

import kotlinx.cinterop.ExperimentalForeignApi
import platform.CoreFoundation.CFRelease
import platform.CoreFoundation.CFRetain
import platform.Security.SecKeyRef

/**
 * Keeps keys in memory: test binaries run without an app bundle, so the simulator gives them no
 * Keychain (errSecNotAvailable). The keys and the encryption are the real ones.
 */
@OptIn(ExperimentalForeignApi::class)
class InMemoryPrivateKeyStore : PrivateKeyStore {
    private val keys = mutableMapOf<String, SecKeyRef>()

    @Suppress("UNCHECKED_CAST")
    override fun find(alias: String): SecKeyRef? = keys[alias]?.let { CFRetain(it) as SecKeyRef }

    override fun create(alias: String): SecKeyRef {
        val key = createP256PrivateKey(alias, privateKeyAttributes = emptyList())
        keys[alias] = key
        @Suppress("UNCHECKED_CAST")
        return CFRetain(key) as SecKeyRef
    }

    override fun delete(alias: String) {
        keys.remove(alias)?.let(::CFRelease)
    }

    fun clear() = keys.keys.toList().forEach(::delete)
}
