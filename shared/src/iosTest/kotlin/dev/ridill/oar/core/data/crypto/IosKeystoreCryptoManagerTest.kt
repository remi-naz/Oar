package dev.ridill.oar.core.data.crypto

import dev.ridill.oar.core.domain.crypto.DecryptionFailedException
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

/**
 * Runs the real ECIES encryption with keys held in memory. Storing keys in the Keychain needs an
 * app bundle, so [KeychainPrivateKeyStore] is checked in the iOS host app, not here.
 */
class IosKeystoreCryptoManagerTest {

    private val keys = InMemoryPrivateKeyStore()
    private val manager = IosKeystoreCryptoManager(keys)
    private val aliases = listOf("test_alias_a", "test_alias_b")
    private val plain = "backup password hash".encodeToByteArray()

    @AfterTest
    fun tearDown() {
        keys.clear()
    }

    @Test
    fun encryptThenDecrypt_returnsTheData() {
        val sealed = manager.encrypt(plain, aliases[0])

        assertFalse(sealed.data.contentEquals(plain))
        assertContentEquals(plain, manager.decrypt(sealed.data, sealed.iv, aliases[0]))
    }

    @Test
    fun encrypt_twice_givesDifferentCiphertexts() {
        val first = manager.encrypt(plain, aliases[0])
        val second = manager.encrypt(plain, aliases[0])

        assertFalse(first.data.contentEquals(second.data))
    }

    @Test
    fun tamperedData_failsToDecrypt() {
        val sealed = manager.encrypt(plain, aliases[0]).data
        sealed[sealed.lastIndex] = (sealed.last() + 1).toByte()

        assertFailsWith<DecryptionFailedException> { manager.decrypt(sealed, ByteArray(0), aliases[0]) }
    }

    @Test
    fun otherAliasKey_failsToDecrypt() {
        val sealed = manager.encrypt(plain, aliases[0])
        manager.encrypt(plain, aliases[1])

        assertFailsWith<DecryptionFailedException> { manager.decrypt(sealed.data, sealed.iv, aliases[1]) }
    }

    @Test
    fun deletedKey_failsToDecrypt() {
        val sealed = manager.encrypt(plain, aliases[0])
        manager.deleteKey(aliases[0])

        assertFailsWith<DecryptionFailedException> { manager.decrypt(sealed.data, sealed.iv, aliases[0]) }
    }

    @Test
    fun deleteKey_withoutKey_doesNothing() {
        manager.deleteKey("never_created")
    }
}
