package dev.ridill.oar.budgetCycles.domain.util

import dev.ridill.oar.budgetCycles.domain.model.CycleStartDay
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.minus
import kotlinx.datetime.onDay
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth

/**
 * Pure date arithmetic for budget cycle periods. Dependency-free (no clock access) so it can be
 * unit tested directly; callers pass in "today" where it matters.
 *
 * A cycle is identified by the [YearMonth] in which it *ends*. For example with
 * [CycleStartDay.SpecificDayOfMonth] = 5, the cycle for November runs Oct 5 - Nov 4.
 */
class CycleDateCalculator {

    data class Period(val start: LocalDate, val end: LocalDate)

    /**
     * The full period of the cycle that ends in [month], for the given [startDay].
     * Days that don't exist in a month (e.g. the 31st in April) are clamped to its last day.
     */
    fun periodForMonth(startDay: CycleStartDay, month: YearMonth): Period {
        val previousMonth = month.minus(1L, DateTimeUnit.MONTH)
        return when (startDay) {
            CycleStartDay.FirstDayOfMonth -> Period(
                start = month.firstDay,
                end = month.lastDay
            )

            CycleStartDay.LastDayOfMonth -> Period(
                start = previousMonth.lastDay,
                end = month.lastDay.minus(1, DateTimeUnit.DAY)
            )

            is CycleStartDay.SpecificDayOfMonth -> Period(
                start = previousMonth.atClampedDay(startDay.dayOfMonth),
                end = month.atClampedDay(startDay.dayOfMonth).minus(1L, DateTimeUnit.DAY)
            )
        }
    }

    /**
     * The month whose cycle should follow a cycle that was scheduled to end on
     * [completedCycleScheduledEnd], when the completion is happening on [today].
     *
     * Derived from the *scheduled* end (not the actual completion date) so that completing late
     * doesn't skip a period. If the resulting period already ended before [today] (e.g. the app
     * went unused for months), moves forward to the period that contains [today].
     */
    fun nextCycleMonth(
        startDay: CycleStartDay,
        completedCycleScheduledEnd: LocalDate,
        today: LocalDate
    ): YearMonth {
        var month = completedCycleScheduledEnd.plus(1, DateTimeUnit.MONTH).yearMonth
        while (periodForMonth(startDay, month).end < today) {
            month = month.plus(1L, DateTimeUnit.MONTH)
        }
        return month
    }

    private fun YearMonth.atClampedDay(day: Int): LocalDate =
        onDay(day.coerceIn(1, numberOfDays))
}
