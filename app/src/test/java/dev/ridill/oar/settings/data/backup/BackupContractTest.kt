package dev.ridill.oar.settings.data.backup

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.ridill.oar.settings.data.remote.GDriveApi
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Pins the names Drive backups are found by. Changing any of them hides every existing backup
 * from restore.
 */
@RunWith(RobolectricTestRunner::class)
class BackupContractTest {

    @Test
    fun backupFileName_isOarDbBackup() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        assertThat(BackupService.dbBackupFileName(context)).isEqualTo("Oar_db.backup")
    }

    @Test
    fun appPropertiesKeys_areUnchanged() {
        assertThat(GDriveApi.APP_PROPERTIES_KEY_HASH_SALT).isEqualTo("hashSalt")
        assertThat(GDriveApi.APP_PROPERTIES_KEY_ENCRYPTION_SCHEME).isEqualTo("encryptionScheme")
        assertThat(GDriveApi.APP_PROPERTIES_KEY_BACKUP_TIMESTAMP).isEqualTo("backupTimestamp")
    }
}
