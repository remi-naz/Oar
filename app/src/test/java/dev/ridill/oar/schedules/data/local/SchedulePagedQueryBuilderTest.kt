package dev.ridill.oar.schedules.data.local

import com.google.common.truth.Truth.assertThat
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import org.junit.Test

/**
 * Pins the schedule list buckets (this month 0, past due 1, upcoming 2, none 3), in particular
 * across a year boundary, where the old "MM-YYYY" string comparison put next year's schedules in
 * the past-due bucket.
 */
class SchedulePagedQueryBuilderTest {

    private val today = LocalDate(2026, 12, 13)

    private fun bucket(nextPayment: LocalDateTime?) =
        SchedulePagedQueryBuilder.bucketFor(nextPayment, today)

    @Test
    fun noNextPayment_isBucket3() {
        assertThat(bucket(null)).isEqualTo(3L)
    }

    @Test
    fun earlierInThisMonth_isThisMonth() {
        assertThat(bucket(LocalDateTime(2026, 12, 1, 0, 0))).isEqualTo(0L)
    }

    @Test
    fun lastMinuteOfThisMonth_isThisMonth() {
        assertThat(bucket(LocalDateTime(2026, 12, 31, 23, 59))).isEqualTo(0L)
    }

    @Test
    fun previousMonth_isPastDue() {
        assertThat(bucket(LocalDateTime(2026, 11, 30, 23, 59))).isEqualTo(1L)
    }

    @Test
    fun previousYearLaterMonth_isPastDue() {
        assertThat(bucket(LocalDateTime(2025, 12, 31, 12, 0))).isEqualTo(1L)
    }

    @Test
    fun firstMomentOfNextMonth_isUpcoming() {
        assertThat(bucket(LocalDateTime(2027, 1, 1, 0, 0))).isEqualTo(2L)
    }

    @Test
    fun nextYearEarlierMonth_isUpcoming() {
        assertThat(bucket(LocalDateTime(2027, 3, 5, 9, 0))).isEqualTo(2L)
    }

    @Test
    fun nextYearLaterMonth_isUpcoming() {
        assertThat(bucket(LocalDateTime(2027, 11, 5, 9, 0))).isEqualTo(2L)
    }
}
