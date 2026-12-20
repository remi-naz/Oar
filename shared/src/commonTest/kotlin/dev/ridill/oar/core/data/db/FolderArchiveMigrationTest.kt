package dev.ridill.oar.core.data.db

import androidx.sqlite.execSQL
import dev.ridill.oar.util.PlatformTest
import dev.ridill.oar.util.assertThat
import kotlin.test.Test

class FolderArchiveMigrationTest : PlatformTest() {

    private val helper = driverMigrationTestHelper("folder-archive-migration-test")

    @Test
    fun migrate12To13_existingFoldersAreNotArchived() {
        helper.createDatabase(12).use {
            it.execSQL(
                "INSERT INTO folder_table (id, name, created_timestamp, is_excluded) " +
                    "VALUES (1, 'Trip', '2024-01-01T00:00:00Z', 0)"
            )
        }

        helper.runMigrationsAndValidate(13, emptyList()).use { migrated ->
            val rows = migrated.queryAll(
                "SELECT name, archived_timestamp FROM folder_table WHERE id = 1"
            ) { it.getText(0) to it.isNull(1) }
            assertThat(rows).containsExactly("Trip" to true)
        }
    }
}
