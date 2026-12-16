package dev.ridill.oar.core.data.preferences.backupEncryption

import androidx.datastore.core.CorruptionException
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.preferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.ridill.oar.core.data.crypto.InMemoryPrivateKeyStore
import dev.ridill.oar.core.data.crypto.IosKeystoreCryptoManager
import dev.ridill.oar.core.data.preferences.preferencesDataStorePath
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okio.Buffer
import okio.FileSystem
import okio.Path.Companion.toPath
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUUID
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class IosBackupEncryptionDataStoreTest {

    private val directory = NSTemporaryDirectory() + NSUUID().UUIDString
    private val keys = InMemoryPrivateKeyStore()
    private val cryptoManager = IosKeystoreCryptoManager(keys)
    private val hashKey = stringPreferencesKey("BACKUP_ENCRYPTION_HASH")

    @AfterTest
    fun tearDown() {
        keys.clear()
        FileSystem.SYSTEM.deleteRecursively(directory.toPath())
    }

    @Test
    fun values_areStoredEncrypted() = runTest {
        val store = buildIosBackupEncryptionDataStore(cryptoManager, directory)
        store.edit { it[hashKey] = "secret-hash" }

        assertEquals("secret-hash", store.data.first()[hashKey])
        val path = preferencesDataStorePath(BackupEncryptionPreferencesManager.NAME, directory)
        val bytes = FileSystem.SYSTEM.read(path) { readByteArray() }
        assertFalse(bytes.decodeToString().contains("secret-hash"))
    }

    @Test
    fun undecryptableFile_isReportedAsCorrupt() = runTest {
        val serializer = KeystoreEncryptedPreferencesSerializer(cryptoManager)
        val file = Buffer()
        serializer.writeTo(preferencesOf(hashKey to "secret-hash"), file)
        // As after a restore to another device: the Keychain key is gone. The store's corruption
        // handler then resets it to empty preferences.
        cryptoManager.deleteKey(KeystoreEncryptedPreferencesSerializer.KEY_ALIAS)

        assertFailsWith<CorruptionException> { serializer.readFrom(file) }
    }

    @Test
    fun truncatedFile_isReportedAsCorrupt() = runTest {
        val file = Buffer().writeInt(64).write(ByteArray(3))

        assertFailsWith<CorruptionException> {
            KeystoreEncryptedPreferencesSerializer(cryptoManager).readFrom(file)
        }
    }

    @Test
    fun emptyFile_isEmptyPreferences() = runTest {
        val preferences = KeystoreEncryptedPreferencesSerializer(cryptoManager).readFrom(Buffer())

        assertTrue(preferences.asMap().isEmpty())
    }
}
