package dev.ridill.oar.core.data.preferences.backupEncryption

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesFileSerializer
import androidx.datastore.tink.AeadSerializer
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import java.io.InputStream
import java.io.OutputStream
import java.security.GeneralSecurityException

/*
 * Android-only encryption for the backup encryption preferences store (Tink AEAD with a
 * Keystore-wrapped keyset). The store itself is plain DataStore; only this serializer is
 * platform-specific, and becomes the `actual` side once the store moves to common code.
 *
 * The keyset name, master key URI and associated data must not change, otherwise the existing
 * store can no longer be decrypted and is reset.
 */

private const val KEYSET_NAME = "oar_backup_encryption_keyset"
private const val KEYSET_PREF_FILE_NAME = "oar_backup_encryption_keyset_prefs"
private const val MASTER_KEY_URI = "android-keystore://oar_backup_encryption_master_key"

/**
 * Serializer for the backup encryption preferences store that encrypts the whole file.
 * Decryption failures surface as [CorruptionException].
 */
internal fun Context.backupEncryptionPreferencesSerializer(): Serializer<Preferences> =
    DecryptionCorruptionSerializer(
        AeadSerializer(
            aead = buildBackupEncryptionAead(),
            wrappedSerializer = PreferencesFileSerializer,
            associatedData = BACKUP_ENCRYPTION_STORE_FILE_NAME.encodeToByteArray()
        )
    )

private fun Context.buildBackupEncryptionAead(): Aead {
    AeadConfig.register()
    val keysetHandle = AndroidKeysetManager.Builder()
        .withSharedPref(this, KEYSET_NAME, KEYSET_PREF_FILE_NAME)
        .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
        .withMasterKeyUri(MASTER_KEY_URI)
        .build()
        .keysetHandle
    return keysetHandle.getPrimitive(RegistryConfiguration.get(), Aead::class.java)
}

/**
 * Surfaces decryption failures (e.g. lost keyset) as [CorruptionException]
 * so that the store's corruption handler can reset it instead of crashing.
 */
internal class DecryptionCorruptionSerializer<T>(
    private val delegate: Serializer<T>
) : Serializer<T> {
    override val defaultValue: T get() = delegate.defaultValue

    override suspend fun readFrom(input: InputStream): T = try {
        delegate.readFrom(input)
    } catch (e: GeneralSecurityException) {
        throw CorruptionException("Unable to decrypt security preferences", e)
    }

    override suspend fun writeTo(t: T, output: OutputStream) = delegate.writeTo(t, output)
}
