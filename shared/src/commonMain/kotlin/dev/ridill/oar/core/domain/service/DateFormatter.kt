package dev.ridill.oar.core.domain.service

import dev.ridill.oar.core.domain.util.DatePattern
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.Month

/** Locale-aware date and time text, in the device locale. */
interface DateFormatter {

    fun format(date: LocalDate, pattern: DatePattern): String

    fun format(dateTime: LocalDateTime, pattern: DatePattern): String

    /** Standalone short month name. Eg. Jun */
    fun monthShortName(month: Month): String

    /** Localized short time, optionally forced to 24-hour style. Eg. 10:30 AM / 10:30 */
    fun shortTime(dateTime: LocalDateTime, is24HourFormat: Boolean): String

    /** Eg. 1st Jun 2026 - 30th Jun 2026, or Jun 30, 2026 when both ends are the same day */
    fun dateRange(start: LocalDate, end: LocalDate): String =
        if (start == end) format(start, DatePattern.MediumDate)
        else buildString {
            append(format(start, DatePattern.DayOrdinalMonthShortYear))
            append(" - ")
            append(format(end, DatePattern.DayOrdinalMonthShortYear))
        }
}
