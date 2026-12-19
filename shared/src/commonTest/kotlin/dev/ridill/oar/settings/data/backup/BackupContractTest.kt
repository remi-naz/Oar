package dev.ridill.oar.settings.data.backup

import dev.ridill.oar.settings.data.remote.APP_DATA_SPACE
import dev.ridill.oar.settings.data.remote.GDriveApi
import dev.ridill.oar.settings.data.repository.backupFolderName
import dev.ridill.oar.util.assertThat
import kotlin.test.Test

/**
 * Pins the names Drive backups are found by. Changing any of them hides every existing backup
 * from restore.
 */
class BackupContractTest {

    @Test
    fun backupFileName_isOarDbBackup() {
        assertThat(BACKUP_FILE_NAME).isEqualTo(BackupGoldenVectors.BACKUP_FILE_NAME)
    }

    @Test
    fun backupFolderName_isEmailAndBackup() {
        assertThat(backupFolderName(BackupGoldenVectors.EMAIL))
            .isEqualTo(BackupGoldenVectors.BACKUP_FOLDER_NAME_FOR_EMAIL)
    }

    @Test
    fun driveSpace_isAppDataFolder() {
        assertThat(APP_DATA_SPACE).isEqualTo("appDataFolder")
    }

    @Test
    fun appPropertiesKeys_areUnchanged() {
        assertThat(GDriveApi.APP_PROPERTIES_KEY_HASH_SALT)
            .isEqualTo(BackupGoldenVectors.APP_PROPERTIES_KEY_HASH_SALT)
        assertThat(GDriveApi.APP_PROPERTIES_KEY_ENCRYPTION_SCHEME)
            .isEqualTo(BackupGoldenVectors.APP_PROPERTIES_KEY_ENCRYPTION_SCHEME)
        assertThat(GDriveApi.APP_PROPERTIES_KEY_BACKUP_TIMESTAMP)
            .isEqualTo(BackupGoldenVectors.APP_PROPERTIES_KEY_BACKUP_TIMESTAMP)
    }
}
