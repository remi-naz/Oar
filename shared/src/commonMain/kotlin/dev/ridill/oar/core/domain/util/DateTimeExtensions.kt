package dev.ridill.oar.core.domain.util

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.Month
import kotlinx.datetime.YearMonth
import kotlinx.datetime.plus

/*
 * Calendar arithmetic that kotlinx-datetime only offers on LocalDate, lifted to LocalDateTime.
 * It moves the date part (clamping the day-of-month like java.time did) and keeps the time of day.
 */

internal fun LocalDateTime.plus(value: Int, unit: DateTimeUnit.DateBased): LocalDateTime =
    LocalDateTime(date.plus(value, unit), time)

internal fun LocalDateTime.plus(value: Long, unit: DateTimeUnit.DateBased): LocalDateTime =
    LocalDateTime(date.plus(value, unit), time)

internal fun LocalDateTime.minus(value: Int, unit: DateTimeUnit.DateBased): LocalDateTime =
    plus(-value, unit)

internal fun LocalDateTime.minus(value: Long, unit: DateTimeUnit.DateBased): LocalDateTime =
    plus(-value, unit)

/** The same moment on [dayOfMonth]; throws if that day does not exist in this month */
internal fun LocalDateTime.withDayOfMonth(dayOfMonth: Int): LocalDateTime = LocalDateTime(
    date = date.withDayOfMonth(dayOfMonth),
    time = time
)

internal fun LocalDate.withDayOfMonth(dayOfMonth: Int): LocalDate = LocalDate(
    year = year,
    month = month,
    day = dayOfMonth
)

/** Replaces the hour and minute, keeping the seconds and sub-seconds */
fun LocalDateTime.withHourAndMinute(hour: Int, minute: Int): LocalDateTime =
    LocalDateTime(date, LocalTime(hour, minute, second, nanosecond))

internal fun isLeapYear(year: Int): Boolean =
    (year % 4 == 0 && year % 100 != 0) || year % 400 == 0

internal fun Month.lengthIn(year: Int): Int = YearMonth(year, this).numberOfDays

fun LocalDateTime.isSameMonthAs(other: LocalDateTime?): Boolean =
    other != null && year == other.year && month == other.month

fun LocalDateTime.isSameMonthAs(other: LocalDate?): Boolean =
    other != null && year == other.year && month == other.month
