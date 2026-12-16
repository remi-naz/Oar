package dev.ridill.oar.core.data.db

import androidx.room.immediateTransaction
import androidx.room.useWriterConnection

/**
 * [DatabaseCleaner] in plain SQL, for platforms where Room has no `clearAllTables()` (iOS).
 *
 * Empties every table listed in `sqlite_master` in one transaction, as Room's own
 * `clearAllTables()` does on Android: foreign keys are checked at commit, and Room's
 * bookkeeping tables and the FTS shadow tables are left alone.
 */
internal class SqliteDatabaseCleaner(
    private val database: OarDatabase
) : DatabaseCleaner {

    override suspend fun clearAllTables() {
        database.useWriterConnection { transactor ->
            transactor.immediateTransaction {
                val tables = usePrepared(LIST_TABLES_SQL) { statement ->
                    buildList {
                        while (statement.step()) {
                            add(
                                SqliteTable(
                                    name = statement.getText(0),
                                    sql = if (statement.isNull(1)) null else statement.getText(1)
                                )
                            )
                        }
                    }
                }
                clearTablesStatements(tables).forEach { sql ->
                    usePrepared(sql) { it.step() }
                }
            }
        }
        // Lets open queries, flows and paging sources see the empty tables
        database.invalidationTracker.refreshAsync()
    }
}

internal const val LIST_TABLES_SQL = "SELECT name, sql FROM sqlite_master WHERE type = 'table'"

/** A `type = 'table'` row of `sqlite_master`. */
internal data class SqliteTable(val name: String, val sql: String?)

/**
 * The statements, run in order inside one transaction, that delete every user row from [tables].
 *
 * Content tables go first, so the FTS sync triggers keep each external-content FTS index in step;
 * each such index is then rebuilt from its now empty content table. Writing to an FTS shadow table
 * directly would corrupt the index, so those are skipped.
 */
internal fun clearTablesStatements(tables: List<SqliteTable>): List<String> {
    val virtualTables = tables.filter { it.sql.orEmpty().startsWith(VIRTUAL_TABLE_PREFIX, ignoreCase = true) }
    val shadowTables = virtualTables.flatMapTo(mutableSetOf()) { virtual ->
        FTS_SHADOW_SUFFIXES.map { suffix -> virtual.name + suffix }
    }
    val userTables = tables.filterNot { table ->
        table.name.startsWith("sqlite_") ||
                table.name in KEPT_TABLES ||
                table.name in shadowTables
    }
    val (ftsTables, contentTables) = userTables.partition { it in virtualTables }

    return buildList {
        add("PRAGMA defer_foreign_keys = TRUE")
        contentTables.forEach { add("DELETE FROM `${it.name}`") }
        ftsTables.forEach { table ->
            if (table.sql.orEmpty().contains(EXTERNAL_CONTENT_OPTION, ignoreCase = true)) {
                add("INSERT INTO `${table.name}`(`${table.name}`) VALUES('rebuild')")
            } else {
                add("DELETE FROM `${table.name}`")
            }
        }
    }
}

private const val VIRTUAL_TABLE_PREFIX = "CREATE VIRTUAL TABLE"
private const val EXTERNAL_CONTENT_OPTION = "content="
private val KEPT_TABLES = setOf("room_master_table", "android_metadata")
private val FTS_SHADOW_SUFFIXES = listOf("_content", "_segments", "_segdir", "_docsize", "_stat")
