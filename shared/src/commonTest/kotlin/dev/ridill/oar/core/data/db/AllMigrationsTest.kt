package dev.ridill.oar.core.data.db

import dev.ridill.oar.util.PlatformTest
import kotlin.test.Test

/**
 * Walks an empty database from version 1 to [OarDatabase.VERSION] one step at a time, so every
 * migration runs and each version's schema is checked against its exported JSON. The other
 * migration tests check what the migrations do to existing rows.
 */
class AllMigrationsTest : PlatformTest() {

    private val helper = driverMigrationTestHelper(
        dbName = "all-migrations-test",
        autoMigrationSpecs = listOf(FtsIndexRebuildSpec())
    )

    @Test
    fun migrate1ToLatest_everyVersionMatchesItsSchema() {
        helper.createDatabase(1).close()

        for (version in 2..OarDatabase.VERSION) {
            helper.runMigrationsAndValidate(version, listOf(MIGRATION_5_6, MIGRATION_6_7)).close()
        }
    }
}
