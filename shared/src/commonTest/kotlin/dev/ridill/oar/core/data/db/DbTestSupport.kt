package dev.ridill.oar.core.data.db

import androidx.room.RoomDatabase
import androidx.room.migration.AutoMigrationSpec
import androidx.room.testing.MigrationTestHelper
import androidx.room.useReaderConnection
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import dev.ridill.oar.core.data.service.PlatformFormatting
import dev.ridill.oar.tags.domain.util.TextNormalizer
import dev.ridill.oar.tags.domain.util.TrigramGenerator
import kotlinx.coroutines.runBlocking

/**
 * A Room builder for an in-memory [OarDatabase] on this platform. Android needs a `Context`, so
 * tests that use it extend `PlatformTest`.
 */
expect fun inMemoryOarDatabaseBuilder(): RoomDatabase.Builder<OarDatabase>

/** The [DatabaseCleaner] the platform binds: Room's clearAllTables on Android, SQL on iOS. */
expect fun platformDatabaseCleaner(database: OarDatabase): DatabaseCleaner

/** An in-memory [OarDatabase] on the bundled SQLite driver, with the provided auto-migration specs. */
fun inMemoryOarDatabase(): OarDatabase = inMemoryOarDatabaseBuilder()
    .setDriver(BundledSQLiteDriver())
    .addProvidedAutoMigrationSpecs()
    .build()

/**
 * Room's [MigrationTestHelper] for [OarDatabase] on the driver the app uses on this platform
 * (`AndroidSQLiteDriver` on Android, `BundledSQLiteDriver` on iOS), reading the exported schemas
 * in `shared/schemas`. Starts from a fresh database file named [dbName]. Android needs a
 * `Context`, so tests that use it extend `PlatformTest`.
 */
expect fun platformMigrationTestHelper(
    dbName: String,
    autoMigrationSpecs: List<AutoMigrationSpec>
): MigrationTestHelper

/**
 * A [platformMigrationTestHelper] with [autoMigrationSpecs] plus the [providedAutoMigrationSpecs]
 * they don't replace: Room requires every provided spec up front, even for migrations a test
 * doesn't run. Migrations and specs run through their SQLiteConnection overrides as in production.
 */
fun driverMigrationTestHelper(
    dbName: String,
    autoMigrationSpecs: List<AutoMigrationSpec> = emptyList()
): MigrationTestHelper {
    val specs = autoMigrationSpecs + providedAutoMigrationSpecs()
        .filter { provided -> autoMigrationSpecs.none { it::class == provided::class } }
    return platformMigrationTestHelper(dbName, specs)
}

/** The `@ProvidedAutoMigrationSpec`s the app's database builder adds, built as in production. */
fun providedAutoMigrationSpecs(): List<AutoMigrationSpec> = listOf(
    TagTrigramBackfillSpec(TrigramGenerator(TextNormalizer(PlatformFormatting.unicodeNormalizer())))
)

/** Adds [providedAutoMigrationSpecs], which Room checks for when it builds the database. */
fun <T : RoomDatabase> RoomDatabase.Builder<T>.addProvidedAutoMigrationSpecs(): RoomDatabase.Builder<T> =
    apply { providedAutoMigrationSpecs().forEach(::addAutoMigrationSpec) }

/** Runs [sql] and maps every row with [row]. */
fun <T> SQLiteConnection.queryAll(sql: String, row: (SQLiteStatement) -> T): List<T> =
    prepare(sql).use { statement ->
        buildList { while (statement.step()) add(row(statement)) }
    }

/**
 * Runs [sql] on [this] database through its reader connection and maps every row with [row].
 * `RoomDatabase.query` needs the SupportSQLiteOpenHelper, which doesn't exist with a driver.
 */
fun <T> RoomDatabase.queryAllBlocking(
    sql: String,
    vararg args: Any,
    row: (SQLiteStatement) -> T
): List<T> = runBlocking {
    useReaderConnection { connection ->
        connection.usePrepared(sql) { statement ->
            args.forEachIndexed { i, arg ->
                when (arg) {
                    is Long -> statement.bindLong(i + 1, arg)
                    is Int -> statement.bindLong(i + 1, arg.toLong())
                    else -> statement.bindText(i + 1, arg.toString())
                }
            }
            buildList { while (statement.step()) add(row(statement)) }
        }
    }
}
