package dev.ridill.oar.schedules.data.local

import androidx.room.RoomRawQuery
import dev.ridill.oar.core.data.db.KeysetColumn
import dev.ridill.oar.core.data.db.KeysetPagedQuery
import dev.ridill.oar.core.data.db.PageLoadDirection
import dev.ridill.oar.core.data.db.SortDirection
import dev.ridill.oar.core.data.db.toSqliteUtcDateTimeString
import dev.ridill.oar.core.domain.util.withDayOfMonth
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.plus

/**
 * Mirrors the original paged list's CASE-based bucket order (this-month=0, past-due=1,
 * upcoming=2, no-next-payment=3), with next_payment_timestamp then id added as tie-breakers -
 * keyset pagination needs a deterministic total order, which the original query (bucket only)
 * didn't provide.
 *
 * Buckets are decided against the user's current local month, expressed as two boundaries:
 * the start of this month and the start of next month. The SQL side compares the stored UTC
 * timestamp against those boundaries converted to UTC, and [bucketFor] compares the entity's
 * local timestamp against the same boundaries in local time, so the keyset cursor and the query
 * always agree. (Comparing "MM-YYYY" strings put every schedule due next year in the past-due
 * bucket.)
 *
 * The boundaries are inlined into the bucket CASE as literals rather than bound as query
 * parameters, because the OR-chain keyset predicate repeats the bucket expression across multiple
 * branches - each occurrence would otherwise need its own duplicate bind. It's safe to inline
 * since they're app-computed timestamps, never user input.
 *
 * next_payment_timestamp is null for retired schedules (bucket 3), so it's wrapped in COALESCE:
 * SQL NULL never equals itself, which would otherwise break the keyset cursor's equality checks
 * for later columns within that bucket.
 */
object SchedulePagedQueryBuilder {

    const val NULL_TIMESTAMP_SENTINEL = "9999-99-99 99:99:99"

    private val MIDNIGHT = LocalTime(0, 0)

    /** Start of [dateNow]'s month and start of the following month, both in local time. */
    private fun monthBounds(dateNow: LocalDate): Pair<LocalDateTime, LocalDateTime> {
        val monthStart = dateNow.withDayOfMonth(1)
        val nextMonthStart = monthStart.plus(1, DateTimeUnit.MONTH)
        return LocalDateTime(monthStart, MIDNIGHT) to LocalDateTime(nextMonthStart, MIDNIGHT)
    }

    fun bucketFor(nextPayment: LocalDateTime?, dateNow: LocalDate): Long {
        if (nextPayment == null) return 3L
        val (monthStart, nextMonthStart) = monthBounds(dateNow)
        return when {
            nextPayment < monthStart -> 1L
            nextPayment < nextMonthStart -> 0L
            else -> 2L
        }
    }

    private fun bucketExprSql(dateNow: LocalDate): String {
        val (monthStart, nextMonthStart) = monthBounds(dateNow)
        val monthStartUtc = monthStart.toSqliteUtcDateTimeString()
        val nextMonthStartUtc = nextMonthStart.toSqliteUtcDateTimeString()
        return """
            CASE
                WHEN next_payment_timestamp IS NULL THEN 3
                WHEN DATETIME(next_payment_timestamp) < '$monthStartUtc' THEN 1
                WHEN DATETIME(next_payment_timestamp) < '$nextMonthStartUtc' THEN 0
                ELSE 2
            END
        """.trimIndent()
    }

    private fun columns(dateNow: LocalDate): List<KeysetColumn> = listOf(
        KeysetColumn(bucketExprSql(dateNow), SortDirection.ASC),
        KeysetColumn(
            "COALESCE(DATETIME(next_payment_timestamp), '$NULL_TIMESTAMP_SENTINEL')",
            SortDirection.ASC
        ),
        KeysetColumn("id", SortDirection.ASC)
    )

    fun build(
        dateNow: LocalDate,
        cursor: SchedulePageKey?,
        direction: PageLoadDirection,
        limit: Int
    ): RoomRawQuery {
        val builder = KeysetPagedQuery("schedules_table", columns(dateNow))
        return builder.build(cursor, direction, limit)
    }
}
