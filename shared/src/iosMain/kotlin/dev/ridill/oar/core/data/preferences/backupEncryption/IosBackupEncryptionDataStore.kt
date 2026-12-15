package dev.ridill.oar.core.data.preferences.backupEncryption

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.core.okio.OkioSerializer
import androidx.datastore.core.okio.OkioStorage
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesSerializer
import androidx.datastore.preferences.core.emptyPreferences
import dev.ridill.oar.core.data.preferences.preferencesDataStorePath
import dev.ridill.oar.core.data.util.applicationSupportPath
import dev.ridill.oar.core.domain.crypto.DecryptionFailedException
import dev.ridill.oar.core.domain.crypto.KeystoreCryptoManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import okio.Buffer
import okio.BufferedSink
import okio.BufferedSource
import okio.FileSystem
import okio.IOException

/**
 * The backup encryption preferences store on iOS. Like Android's Tink-encrypted store, the whole
 * file is encrypted, here with a Keychain key ([KeystoreCryptoManager]); a file that can't be
 * decrypted (for example after a restore to another device) is reset to empty preferences.
 */
internal fun buildIosBackupEncryptionDataStore(
    keystoreCryptoManager: KeystoreCryptoManager,
    directory: String = applicationSupportPath()
): DataStore<Preferences> = DataStoreFactory.create(
    storage = OkioStorage(
        fileSystem = FileSystem.SYSTEM,
        serializer = KeystoreEncryptedPreferencesSerializer(keystoreCryptoManager),
        producePath = { preferencesDataStorePath(BackupEncryptionPreferencesManager.NAME, directory) }
    ),
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
    scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
)

/**
 * Writes the preferences encrypted under [KEY_ALIAS] as `[IV size: Int][IV][ciphertext]`.
 * Decryption failures surface as [CorruptionException], so the store's handler resets it.
 */
internal class KeystoreEncryptedPreferencesSerializer(
    private val keystoreCryptoManager: KeystoreCryptoManager
) : OkioSerializer<Preferences> {

    override val defaultValue: Preferences get() = emptyPreferences()

    override suspend fun readFrom(source: BufferedSource): Preferences {
        if (source.exhausted()) return defaultValue
        val plain = try {
            val ivSize = source.readInt()
            val iv = source.readByteArray(ivSize.toLong())
            keystoreCryptoManager.decrypt(source.readByteArray(), iv, KEY_ALIAS)
        } catch (e: DecryptionFailedException) {
            throw CorruptionException("Cannot decrypt the backup encryption preferences", e)
        } catch (e: IOException) {
            throw CorruptionException("Malformed backup encryption preferences", e)
        } catch (e: IllegalArgumentException) {
            throw CorruptionException("Malformed backup encryption preferences", e)
        }
        return PreferencesSerializer.readFrom(Buffer().write(plain))
    }

    override suspend fun writeTo(t: Preferences, sink: BufferedSink) {
        val plain = Buffer().also { PreferencesSerializer.writeTo(t, it) }.readByteArray()
        val sealed = keystoreCryptoManager.encrypt(plain, KEY_ALIAS)
        sink.writeInt(sealed.iv.size)
        sink.write(sealed.iv)
        sink.write(sealed.data)
    }

    companion object {
        const val KEY_ALIAS = "oar_backup_encryption_store"
    }
}
