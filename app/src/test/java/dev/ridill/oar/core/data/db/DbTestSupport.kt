package dev.ridill.oar.core.data.db

import androidx.room.RoomDatabase
import androidx.room.migration.AutoMigrationSpec
import androidx.room.useReaderConnection
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.sqlite.SQLiteStatement
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking

/**
 * Migration helper on the same SQLiteDriver the app uses, so migrations and specs run through
 * their SQLiteConnection overrides exactly as in production. Deletes any leftover database file.
 */
fun driverMigrationTestHelper(
    dbName: String,
    autoMigrationSpecs: List<AutoMigrationSpec> = emptyList()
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
