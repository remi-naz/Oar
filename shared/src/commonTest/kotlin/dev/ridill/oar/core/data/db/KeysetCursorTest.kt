package dev.ridill.oar.core.data.db

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Pages through a real SQLite table with the seek predicate, to check that mixed-direction
 * columns visit every row once, in order, both forwards and backwards.
 */
class KeysetCursorTest {

    private lateinit var connection: SQLiteConnection

    // name ASC, then created DESC, then id ASC as the tie-breaker
    private val columns = listOf(
        KeysetColumn("name", SortDirection.ASC),
        KeysetColumn("created", SortDirection.DESC),
        KeysetColumn("id", SortDirection.ASC),
    )

    private data class Row(val id: Long, val name: String, val created: Long)

    private val rows = listOf(
        Row(1, "b", 10),
        Row(2, "a", 5),
        Row(3, "b", 20),
        Row(4, "a", 5),
        Row(5, "c", 1),
        Row(6, "b", 20),
        Row(7, "a", 7),
    )

    // What ORDER BY name ASC, created DESC, id ASC gives
    private val expectedOrder = listOf(7L, 2L, 4L, 3L, 6L, 1L, 5L)

    @BeforeTest
    fun setUp() {
        connection = BundledSQLiteDriver().open(":memory:")
        connection.execSQL("CREATE TABLE item (id INTEGER PRIMARY KEY, name TEXT NOT NULL, created INTEGER NOT NULL)")
        connection.prepare("INSERT INTO item (id, name, created) VALUES (?, ?, ?)").use { insert ->
            rows.forEach { row ->
                insert.bindLong(1, row.id)
                insert.bindText(2, row.name)
                insert.bindLong(3, row.created)
                insert.step()
                insert.reset()
            }
        }
    }

    @AfterTest
    fun tearDown() {
        connection.close()
    }

    @Test
    fun orderBySql_flipsEveryColumnWhenLoadingBackward() {
        assertEquals(
            "name ASC, created DESC, id ASC",
            KeysetCursor.orderBySql(columns, PageLoadDirection.FORWARD)
        )
        assertEquals(
            "name DESC, created ASC, id DESC",
            KeysetCursor.orderBySql(columns, PageLoadDirection.BACKWARD)
        )
    }

    @Test
    fun whereClauseSql_buildsTheSeekChain() {
        assertEquals(
            "(name > ? OR name = ? AND created < ? OR name = ? AND created = ? AND id > ?)",
            KeysetCursor.whereClauseSql(columns, PageLoadDirection.FORWARD)
        )
    }

    @Test
    fun pagingForward_visitsEveryRowOnceInOrder() {
        val visited = mutableListOf<Row>()
        var cursor: Row? = null
        do {
            val page = fetch(cursor, PageLoadDirection.FORWARD, limit = 2)
            visited += page
            cursor = page.lastOrNull()
        } while (page.isNotEmpty())

        assertEquals(expectedOrder, visited.map { it.id })
    }

    @Test
    fun pagingBackward_returnsTheRowsBeforeTheCursor() {
        // Cursor on id 6: the rows before it, nearest first
        val cursor = rows.first { it.id == 6L }
        val page = fetch(cursor, PageLoadDirection.BACKWARD, limit = 3)

        assertEquals(listOf(3L, 4L, 2L), page.map { it.id })
    }

    private fun fetch(cursor: Row?, direction: PageLoadDirection, limit: Int): List<Row> {
        val where = if (cursor == null) "1 = 1" else KeysetCursor.whereClauseSql(columns, direction)
        val sql = "SELECT id, name, created FROM item WHERE $where " +
            "ORDER BY ${KeysetCursor.orderBySql(columns, direction)} LIMIT ?"
        return connection.prepare(sql).use { statement ->
            var index = 1
            if (cursor != null) {
                index = KeysetCursor.bindWhereClause(
                    cursorValues = listOf(cursor.name, cursor.created, cursor.id),
                    statement = statement,
                    startIndex = index
                )
            }
            statement.bindLong(index, limit.toLong())
            buildList {
                while (statement.step()) {
                    add(Row(statement.getLong(0), statement.getText(1), statement.getLong(2)))
                }
            }
        }
    }
}
