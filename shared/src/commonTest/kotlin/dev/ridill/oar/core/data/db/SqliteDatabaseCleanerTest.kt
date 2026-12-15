package dev.ridill.oar.core.data.db

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Runs [clearTablesStatements] on a populated bundled SQLite database shaped like Oar's: a parent
 * listed before its child with a NO ACTION foreign key, a cascading child, an AUTOINCREMENT table,
 * an external-content FTS4 index kept in sync by Room's triggers, a plain FTS4 table, a view and
 * Room's master table. The real OarDatabase is cleared in `SqliteDatabaseCleanerIosTest`.
 */
class SqliteDatabaseCleanerTest {

    private lateinit var connection: SQLiteConnection

    @BeforeTest
    fun setUp() {
        connection = BundledSQLiteDriver().open(":memory:")
        connection.execSQL("PRAGMA foreign_keys = ON")
        SCHEMA.forEach(connection::execSQL)
        connection.execSQL("INSERT INTO room_master_table (id, identity_hash) VALUES (42, 'hash')")
        connection.execSQL("INSERT INTO budget_cycle_table (id, budget) VALUES (1, 100)")
        connection.execSQL("INSERT INTO tag_table (id, name) VALUES (1, 'Groceries'), (2, 'Rent')")
        connection.execSQL("INSERT INTO tag_trigram (trigram, tagId) VALUES ('gro', 1), ('ren', 2)")
        connection.execSQL(
            "INSERT INTO transaction_table (id, note, cycle_id, tag_id) " +
                    "VALUES (1, 'Weekly groceries', 1, 1), (2, 'March rent', 1, 2)"
        )
        connection.execSQL("INSERT INTO note_fts (body) VALUES ('standalone search text')")
    }

    @AfterTest
    fun tearDown() {
        connection.close()
    }

    @Test
    fun clear_emptiesEveryUserTable() {
        clear()

        listOf(
            "budget_cycle_table", "tag_table", "tag_trigram", "transaction_table",
            "transaction_fts", "note_fts"
        ).forEach { table ->
            assertEquals(0L, count("SELECT COUNT(*) FROM `$table`"), table)
        }
    }

    @Test
    fun clear_keepsRoomMasterTableAndSchema() {
        val schemaBefore = schema()

        clear()

        assertEquals(1L, count("SELECT COUNT(*) FROM room_master_table"))
        assertEquals(schemaBefore, schema())
    }

    @Test
    fun clear_leavesFtsIndexesConsistentAndUsable() {
        clear()

        assertEquals(0L, count("SELECT COUNT(*) FROM transaction_fts WHERE transaction_fts MATCH 'groceries'"))
        assertEquals(0L, count("SELECT COUNT(*) FROM note_fts WHERE note_fts MATCH 'standalone'"))
        // Throws if the index no longer matches its content table
        connection.execSQL("INSERT INTO transaction_fts(transaction_fts) VALUES('integrity-check')")

        connection.execSQL("INSERT INTO budget_cycle_table (id, budget) VALUES (1, 100)")
        connection.execSQL("INSERT INTO transaction_table (note, cycle_id) VALUES ('Fresh groceries', 1)")
        assertEquals(1L, count("SELECT COUNT(*) FROM transaction_fts WHERE transaction_fts MATCH 'groceries'"))
    }

    @Test
    fun clear_doesNotResetAutoIncrement() {
        clear()

        connection.execSQL("INSERT INTO tag_table (name) VALUES ('Fuel')")
        assertEquals(3L, count("SELECT id FROM tag_table"))
    }

    @Test
    fun statements_skipSqliteRoomAndShadowTables() {
        val statements = clearTablesStatements(tablesInDatabase())

        assertEquals("PRAGMA defer_foreign_keys = TRUE", statements.first())
        val touched = statements.drop(1).joinToString("\n")
        listOf("sqlite_sequence", "room_master_table", "_segments", "_segdir", "_docsize", "_stat")
            .forEach { assertFalse(touched.contains(it), "$it in\n$touched") }
        assertTrue(touched.contains("INSERT INTO `transaction_fts`(`transaction_fts`) VALUES('rebuild')"))
        assertTrue(touched.contains("DELETE FROM `note_fts`"))
        // Content tables are emptied before their FTS index is rebuilt
        assertTrue(touched.indexOf("DELETE FROM `transaction_table`") < touched.indexOf("`transaction_fts`"))
    }

    private fun clear() {
        connection.execSQL("BEGIN IMMEDIATE TRANSACTION")
        clearTablesStatements(tablesInDatabase()).forEach(connection::execSQL)
        connection.execSQL("COMMIT")
    }

    private fun tablesInDatabase(): List<SqliteTable> = connection.prepare(LIST_TABLES_SQL).use {
        buildList {
            while (it.step()) add(SqliteTable(it.getText(0), if (it.isNull(1)) null else it.getText(1)))
        }
    }

    private fun schema(): List<String> =
        connection.prepare("SELECT type || ':' || name FROM sqlite_master ORDER BY name").use {
            buildList { while (it.step()) add(it.getText(0)) }
        }

    private fun count(sql: String): Long = connection.prepare(sql).use {
        it.step()
        it.getLong(0)
    }

    private companion object {
        // Trimmed from shared/schemas version 14, with Room's FTS sync triggers
        val SCHEMA = listOf(
            "CREATE TABLE room_master_table (id INTEGER PRIMARY KEY, identity_hash TEXT)",
            "CREATE TABLE budget_cycle_table (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, budget INTEGER NOT NULL)",
            "CREATE TABLE tag_table (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL)",
            "CREATE TABLE transaction_table (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, note TEXT NOT NULL, " +
                    "cycle_id INTEGER NOT NULL, tag_id INTEGER, " +
                    "FOREIGN KEY(cycle_id) REFERENCES budget_cycle_table(id) ON UPDATE NO ACTION ON DELETE NO ACTION, " +
                    "FOREIGN KEY(tag_id) REFERENCES tag_table(id) ON UPDATE NO ACTION ON DELETE NO ACTION)",
            "CREATE TABLE tag_trigram (trigram TEXT NOT NULL, tagId INTEGER NOT NULL, PRIMARY KEY(trigram, tagId), " +
                    "FOREIGN KEY(tagId) REFERENCES tag_table(id) ON UPDATE NO ACTION ON DELETE CASCADE)",
            "CREATE VIRTUAL TABLE transaction_fts USING FTS4(`note` TEXT NOT NULL, " +
                    "tokenize=unicode61 `remove_diacritics=2`, content=`transaction_table`)",
            "CREATE TRIGGER room_fts_content_sync_transaction_fts_BEFORE_UPDATE BEFORE UPDATE ON `transaction_table` " +
                    "BEGIN DELETE FROM `transaction_fts` WHERE `docid`=OLD.`rowid`; END",
            "CREATE TRIGGER room_fts_content_sync_transaction_fts_BEFORE_DELETE BEFORE DELETE ON `transaction_table` " +
                    "BEGIN DELETE FROM `transaction_fts` WHERE `docid`=OLD.`rowid`; END",
            "CREATE TRIGGER room_fts_content_sync_transaction_fts_AFTER_UPDATE AFTER UPDATE ON `transaction_table` " +
                    "BEGIN INSERT INTO `transaction_fts`(`docid`, `note`) VALUES (NEW.`rowid`, NEW.`note`); END",
            "CREATE TRIGGER room_fts_content_sync_transaction_fts_AFTER_INSERT AFTER INSERT ON `transaction_table` " +
                    "BEGIN INSERT INTO `transaction_fts`(`docid`, `note`) VALUES (NEW.`rowid`, NEW.`note`); END",
            "CREATE VIRTUAL TABLE note_fts USING FTS4(body)",
            "CREATE VIEW transaction_details AS SELECT t.id, t.note, g.name FROM transaction_table t " +
                    "LEFT JOIN tag_table g ON g.id = t.tag_id",
        )
    }
}
