package dev.ridill.oar.schedules.domain.util

import com.google.common.truth.Truth.assertThat
import dev.ridill.oar.schedules.domain.model.ScheduleRepetition
import org.junit.Test
import java.time.LocalDateTime

/**
 * Calendar boundary cases pinned before the java.time to kotlinx-datetime migration, where
 * month/year arithmetic and day clamping are the behaviours most likely to differ.
 */
class ScheduleDateCalculatorBoundaryTest {

    private val calculator = ScheduleDateCalculator()

    private fun next(due: LocalDateTime, repetition: ScheduleRepetition, original: LocalDateTime? = null) =
        calculator.calculateNextPaymentTimestamp(
            anchor = due,
            repetition = repetition,
            expectedTimestamp = due,
            originalDueDate = original
        )

    private fun last(due: LocalDateTime, repetition: ScheduleRepetition, original: LocalDateTime? = null) =
        calculator.calculateLastPaymentTimestamp(
            anchor = due,
            repetition = repetition,
            expectedTimestamp = due,
            originalDueDate = original
        )

    @Test
    fun monthly_fromDecember_rollsIntoNextYear() {
        assertThat(next(LocalDateTime.of(2026, 12, 15, 9, 0), ScheduleRepetition.MONTHLY))
            .isEqualTo(LocalDateTime.of(2027, 1, 15, 9, 0))
    }

    @Test
    fun monthly_fromJan31_clampsToFebruary28() {
        assertThat(next(LocalDateTime.of(2026, 1, 31, 10, 0), ScheduleRepetition.MONTHLY))
            .isEqualTo(LocalDateTime.of(2026, 2, 28, 10, 0))
    }

    @Test
    fun monthly_fromJan31_clampsToFebruary29InLeapYear() {
        assertThat(next(LocalDateTime.of(2028, 1, 31, 10, 0), ScheduleRepetition.MONTHLY))
            .isEqualTo(LocalDateTime.of(2028, 2, 29, 10, 0))
    }

    @Test
    fun biMonthly_fromDecember_wrapsYear() {
        assertThat(next(LocalDateTime.of(2026, 12, 31, 8, 30), ScheduleRepetition.BI_MONTHLY))
            .isEqualTo(LocalDateTime.of(2027, 2, 28, 8, 30))
    }

    @Test
    fun weekly_crossesYearBoundary() {
        assertThat(next(LocalDateTime.of(2026, 12, 28, 7, 0), ScheduleRepetition.WEEKLY))
            .isEqualTo(LocalDateTime.of(2027, 1, 4, 7, 0))
    }

    @Test
    fun yearly_fromLeapDay_clampsToFeb28() {
        assertThat(next(LocalDateTime.of(2028, 2, 29, 6, 15), ScheduleRepetition.YEARLY))
            .isEqualTo(LocalDateTime.of(2029, 2, 28, 6, 15))
    }

    @Test
    fun yearly_keepsSubSecondPrecision() {
        val due = LocalDateTime.of(2026, 6, 30, 10, 30, 15, 123_000_000)
        assertThat(next(due, ScheduleRepetition.YEARLY))
            .isEqualTo(LocalDateTime.of(2027, 6, 30, 10, 30, 15, 123_000_000))
    }

    @Test
    fun last_monthlyFromMarch31_clampsToFebruary28() {
        assertThat(last(LocalDateTime.of(2026, 3, 31, 10, 0), ScheduleRepetition.MONTHLY))
            .isEqualTo(LocalDateTime.of(2026, 2, 28, 10, 0))
    }

    @Test
    fun last_monthlyFromJanuary_wrapsToPreviousYear() {
        assertThat(last(LocalDateTime.of(2027, 1, 15, 10, 0), ScheduleRepetition.MONTHLY))
            .isEqualTo(LocalDateTime.of(2026, 12, 15, 10, 0))
    }

    @Test
    fun last_yearlyFromNonLeapFeb28_withLeapOriginal_restoresFeb29() {
        val original = LocalDateTime.of(2028, 2, 29, 6, 15)
        assertThat(last(LocalDateTime.of(2029, 2, 28, 6, 15), ScheduleRepetition.YEARLY, original))
            .isEqualTo(LocalDateTime.of(2028, 2, 29, 6, 15))
    }

    @Test
    fun monthly_withOriginalDay31_recoversAfterShortMonth() {
        val original = LocalDateTime.of(2026, 1, 31, 10, 0)
        assertThat(next(LocalDateTime.of(2026, 2, 28, 10, 0), ScheduleRepetition.MONTHLY, original))
            .isEqualTo(LocalDateTime.of(2026, 3, 31, 10, 0))
    }
}
