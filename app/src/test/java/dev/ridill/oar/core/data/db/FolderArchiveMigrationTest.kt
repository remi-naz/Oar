package dev.ridill.oar.core.data.db

import androidx.sqlite.execSQL
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FolderArchiveMigrationTest {

    @get:Rule
    val helper = driverMigrationTestHelper("folder-archive-migration-test")

    @Test
    fun migrate12To13_existingFoldersAreNotArchived() {
        helper.createDatabase(12).apply {
            execSQL(
                "INSERT INTO folder_table (id, name, created_timestamp, is_excluded) " +
                    "VALUES (1, 'Trip', '2024-01-01T00:00:00Z', 0)"
            )
            close()
        }

        val migrated = helper.runMigrationsAndValidate(13, emptyList())

        val rows = migrated.queryAll(
            "SELECT name, archived_timestamp FROM folder_table WHERE id = 1"
        ) { it.getText(0) to it.isNull(1) }
        assertThat(rows).containsExactly("Trip" to true)
    }
}
