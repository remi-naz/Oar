package dev.ridill.oar.core.data.db

import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.AutoMigrationSpec
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry

// Robolectric runs tests on the main thread, and clearAllTables() blocks
actual fun inMemoryOarDatabaseBuilder(): RoomDatabase.Builder<OarDatabase> = Room
    .inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), OarDatabase::class.java)
    .allowMainThreadQueries()

actual fun platformDatabaseCleaner(database: OarDatabase): DatabaseCleaner =
    AndroidDatabaseCleaner(database)

// The schemas reach the host tests' assets through shared/build.gradle.kts, never the app
actual fun platformMigrationTestHelper(
    dbName: String,
    autoMigrationSpecs: List<AutoMigrationSpec>
): MigrationTestHelper {
    val instrumentation = InstrumentationRegistry.getInstrumentation()
    val file = instrumentation.targetContext.getDatabasePath(dbName)
    file.parentFile?.mkdirs()
    file.delete()
    return MigrationTestHelper(
        instrumentation = instrumentation,
        file = file,
        driver = AndroidSQLiteDriver(),
        databaseClass = OarDatabase::class,
        autoMigrationSpecs = autoMigrationSpecs
    )
}
