package dev.ridill.oar.core.data.db

import androidx.room.Room
import androidx.room.execSQL
import androidx.room.useReaderConnection
import androidx.room.useWriterConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import dev.ridill.oar.core.data.service.IosUnicodeNormalizer
import dev.ridill.oar.tags.domain.util.TextNormalizer
import dev.ridill.oar.tags.domain.util.TrigramGenerator
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Clears the real OarDatabase schema on iOS, where Room has no clearAllTables(). */
class SqliteDatabaseCleanerIosTest {

    private lateinit var db: OarDatabase

    @BeforeTest
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder<OarDatabase>()
            .setDriver(BundledSQLiteDriver())
            .configureOarDatabase(
                TagTrigramBackfillSpec(TrigramGenerator(TextNormalizer(IosUnicodeNormalizer())))
            )
            .build()
    }

    @AfterTest
    fun tearDown() {
        db.close()
    }

    @Test
    fun clearAllTables_emptiesEveryUserTable() = runTest {
        populate()
        assertTrue(userTableCounts().values.any { it > 0 })

        SqliteDatabaseCleaner(db).clearAllTables()

        val counts = userTableCounts()
        assertTrue(counts.keys.containsAll(listOf("transaction_table", "tag_table", "transaction_fts", "tag_trigram")))
        assertEquals(emptyMap(), counts.filterValues { it != 0L })
    }

    @Test
    fun clearAllTables_leavesTheDatabaseUsable() = runTest {
        populate()

        SqliteDatabaseCleaner(db).clearAllTables()

        db.useWriterConnection { connection ->
            connection.execSQL("INSERT INTO transaction_fts(transaction_fts) VALUES('integrity-check')")
            connection.execSQL("INSERT INTO tag_fts(tag_fts) VALUES('integrity-check')")
        }
        populate()
        val matches = db.useReaderConnection { connection ->
            connection.usePrepared("SELECT COUNT(*) FROM tag_fts WHERE tag_fts MATCH 'groceries'") {
                it.step()
                it.getLong(0)
            }
        }
        assertEquals(1L, matches)
    }

    private suspend fun populate() = db.useWriterConnection { connection ->
        listOf(
            "INSERT INTO budget_cycle_table (start_date, end_date, budget, currency_code) " +
                    "VALUES ('2026-06-01T00:00:00Z', '2026-06-30T23:59:59Z', 5000, 'USD')",
            "INSERT INTO tag_table (name, color_code, created_timestamp, is_excluded) " +
                    "VALUES ('Groceries', 1, '2026-06-01T00:00:00Z', 0)",
            "INSERT INTO tag_trigram (trigram, tagId) VALUES ('gro', last_insert_rowid())",
            "INSERT INTO folder_table (name, created_timestamp, is_excluded) " +
                    "VALUES ('Trip', '2026-06-01T00:00:00Z', 0)",
            "INSERT INTO transaction_table (note, amount, currency_code, timestamp, type, is_excluded, cycle_id, tag_id, folder_id) " +
                    "SELECT 'Weekly groceries', 12.5, 'USD', '2026-06-02T10:00:00Z', 'DEBIT', 0, " +
                    "(SELECT MAX(id) FROM budget_cycle_table), (SELECT MAX(id) FROM tag_table), (SELECT MAX(id) FROM folder_table)",
            "INSERT OR REPLACE INTO config_table (config_key, config_value) VALUES ('ACTIVE_CYCLE', '1')",
        ).forEach { connection.execSQL(it) }
    }

    private suspend fun userTableCounts(): Map<String, Long> = db.useReaderConnection { connection ->
        val tables = connection.usePrepared(LIST_TABLES_SQL) {
            buildList { while (it.step()) add(SqliteTable(it.getText(0), if (it.isNull(1)) null else it.getText(1))) }
        }
        // The tables the cleaner deletes from or rebuilds
        val cleared = clearTablesStatements(tables).drop(1).map { it.substringAfter('`').substringBefore('`') }
        cleared.associateWith { table ->
            connection.usePrepared("SELECT COUNT(*) FROM `$table`") {
                it.step()
                it.getLong(0)
            }
        }
    }
}
