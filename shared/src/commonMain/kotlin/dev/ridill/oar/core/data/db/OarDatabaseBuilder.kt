package dev.ridill.oar.core.data.db

import androidx.room.RoomDatabase
import androidx.sqlite.SQLiteConnection
import dev.ridill.oar.core.domain.util.logI
import dev.ridill.oar.core.domain.util.logW

private const val DB_TAG = "OarDatabase"

/**
 * What every platform's [OarDatabase] builder shares: the manual migrations, the provided
 * auto-migration spec, the destructive fallback and the logging callback. Each platform adds its
 * own driver and file location.
 *
 * A migration missing here makes Room fall back to a destructive migration, which deletes the
 * user's data, so every platform must build through this.
 */
fun RoomDatabase.Builder<OarDatabase>.configureOarDatabase(
    tagTrigramBackfillSpec: TagTrigramBackfillSpec
): RoomDatabase.Builder<OarDatabase> = this
    .addMigrations(MIGRATION_5_6, MIGRATION_6_7)
    .addAutoMigrationSpec(tagTrigramBackfillSpec)
    .fallbackToDestructiveMigration(dropAllTables = false)
    .addCallback(object : RoomDatabase.Callback() {
        // SQLiteConnection overrides: with a driver, Room never calls the SupportSQLiteDatabase ones
        override fun onOpen(connection: SQLiteConnection) {
            logI(DB_TAG) { "Database opened, version = ${connection.userVersion()}" }
        }

        override fun onDestructiveMigration(connection: SQLiteConnection) {
            logW(DB_TAG) { "Destructive migration performed, version = ${connection.userVersion()}" }
        }
    })

private fun SQLiteConnection.userVersion(): Int =
    prepare("PRAGMA user_version").use { if (it.step()) it.getInt(0) else 0 }
