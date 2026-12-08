package dev.ridill.oar.core.data.db

import androidx.sqlite.execSQL
import com.google.common.truth.Truth.assertThat
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Covers the hand-written 5->6 and 6->7 migrations and the 9->10 FTS rebuild spec. */
@RunWith(RobolectricTestRunner::class)
class LegacyMigrationsTest {

    @get:Rule
    val helper = driverMigrationTestHelper(
        dbName = "legacy-migrations-test",
        autoMigrationSpecs = listOf(FtsIndexRebuildSpec())
    )

    @Test
    fun migrate5To6_convertsLocalTimestampsToUtcInstants() {
        helper.createDatabase(5).apply {
            execSQL(
                "INSERT INTO tag_table (id, name, color_code, created_timestamp, is_excluded) VALUES " +
                    "(1, 'Local', 0, '2024-01-01T10:00:00', 0), " +
                    "(2, 'Utc', 0, '2024-01-02T00:00:00Z', 0), " +
                    "(3, 'Garbage', 0, 'not-a-date', 0)"
            )
            close()
        }

        val migrated = helper.runMigrationsAndValidate(6, listOf(MIGRATION_5_6))

        val timestamps = migrated
            .queryAll("SELECT id, created_timestamp FROM tag_table ORDER BY id") {
                it.getLong(0) to it.getText(1)
            }
            .toMap()
        val expectedLocal = LocalDateTime.parse("2024-01-01T10:00:00")
            .toInstant(TimeZone.currentSystemDefault())
            .toString()
        assertThat(timestamps).containsExactly(
            1L, expectedLocal,
            2L, "2024-01-02T00:00:00Z",
            3L, "not-a-date"
        )
    }

    @Test
    fun migrate6To7_renamesFundMovementsAndRecreatesViews() {
        helper.createDatabase(6).apply {
            execSQL(
                "INSERT INTO budget_cycle_table (id, start_date, end_date, budget, currency_code) " +
                    "VALUES (1, '2024-01-01', '2024-01-31', 1000, 'USD')"
            )
            execSQL(
                "INSERT INTO transaction_table " +
                    "(id, note, amount, currency_code, timestamp, type, is_excluded, cycle_id) VALUES " +
                    "(1, 'Salary', 500.0, 'USD', '2024-01-05T00:00:00Z', 'CREDIT', 0, 1), " +
                    "(2, 'Rent', 200.0, 'USD', '2024-01-06T00:00:00Z', 'DEBIT', 0, 1)"
            )
            execSQL(
                "INSERT INTO schedules_table (id, amount, currency_code, type, repetition) " +
                    "VALUES (1, 50.0, 'USD', 'DEBIT', 'NO_REPEAT')"
            )
            close()
        }

        val migrated = helper.runMigrationsAndValidate(7, listOf(MIGRATION_6_7))

        val viewRows = migrated.queryAll(
            "SELECT transactionId, fundMovement FROM transaction_details_view ORDER BY transactionId"
        ) { it.getLong(0) to it.getText(1) }
        assertThat(viewRows).containsExactly(1L to "IN", 2L to "OUT").inOrder()
        val scheduleTypes = migrated.queryAll("SELECT type FROM schedules_table") { it.getText(0) }
        assertThat(scheduleTypes).containsExactly("OUT")
    }

    @Test
    fun migrate9To10_rebuildsFtsIndexForExistingRows() {
        helper.createDatabase(9).apply {
            execSQL(
                "INSERT INTO tag_table (id, name, color_code, created_timestamp, is_excluded) " +
                    "VALUES (7, 'Groceries', 0, '2024-01-01T00:00:00Z', 0)"
            )
            close()
        }

        val migrated = helper.runMigrationsAndValidate(10, emptyList())

        val matches = migrated.queryAll(
            "SELECT rowid FROM tag_fts WHERE tag_fts MATCH 'Groceries'"
        ) { it.getLong(0) }
        assertThat(matches).containsExactly(7L)
    }
}
