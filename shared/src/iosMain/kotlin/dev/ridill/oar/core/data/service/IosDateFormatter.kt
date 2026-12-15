package dev.ridill.oar.core.data.service

import dev.ridill.oar.core.domain.service.DateFormatter
import dev.ridill.oar.core.domain.util.DatePattern
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toInstant
import kotlinx.datetime.toNSDate
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSDateFormatterLongStyle
import platform.Foundation.NSDateFormatterMediumStyle
import platform.Foundation.NSDateFormatterNoStyle
import platform.Foundation.NSDateFormatterShortStyle
import platform.Foundation.NSDateFormatterStyle
import platform.Foundation.NSLocale
import platform.Foundation.NSTimeZone
import platform.Foundation.autoupdatingCurrentLocale
import platform.Foundation.timeZoneForSecondsFromGMT

/**
 * [DateFormatter] backed by `NSDateFormatter`, for iOS. Uses the Gregorian calendar whatever the
 * device's calendar setting, as the JDK's ISO chronology does on Android.
 * @param deviceLocale read on every call so a change to the device locale is picked up
 */
internal class IosDateFormatter(
    private val deviceLocale: () -> NSLocale = { NSLocale.autoupdatingCurrentLocale }
) : DateFormatter {

    override fun format(date: LocalDate, pattern: DatePattern): String {
        // As on the JDK, a pattern with time fields can't format a date alone
        require(pattern != DatePattern.MediumDateShortTime && pattern != DatePattern.IsoLocalDateTime) {
            "$pattern needs a time"
        }
        return format(LocalDateTime(date.year, date.month, date.day, 0, 0), pattern)
    }

    override fun format(dateTime: LocalDateTime, pattern: DatePattern): String = when (pattern) {
        DatePattern.MediumDate -> styled(dateTime, NSDateFormatterMediumStyle, NSDateFormatterNoStyle)
        DatePattern.LongDate -> styled(dateTime, NSDateFormatterLongStyle, NSDateFormatterNoStyle)
        DatePattern.MediumDateShortTime ->
            styled(dateTime, NSDateFormatterMediumStyle, NSDateFormatterShortStyle)

        DatePattern.DayOfWeekShort -> patterned(dateTime, "EEE")
        DatePattern.MonthShort -> patterned(dateTime, "MMM")
        DatePattern.DayOfMonthOrdinal -> ordinal(dateTime.day)
        DatePattern.MonthShortDayOrdinal -> "${patterned(dateTime, "MMM")} ${ordinal(dateTime.day)}"
        DatePattern.DayOrdinalMonthShortYear ->
            "${ordinal(dateTime.day)} ${patterned(dateTime, "MMM yyyy")}"

        DatePattern.IsoLocalDateTime -> isoLocalDateTime(dateTime)
    }

    override fun monthShortName(month: Month): String =
        formatter().shortStandaloneMonthSymbols[month.ordinal] as String

    override fun shortTime(dateTime: LocalDateTime, is24HourFormat: Boolean): String {
        var pattern = formatter().apply {
            dateStyle = NSDateFormatterNoStyle
            timeStyle = NSDateFormatterShortStyle
        }.dateFormat

        if (is24HourFormat) {
            pattern = pattern.replace("h", "H")
                .replace("a", "").trim()
        }

        return patterned(dateTime, pattern)
    }

    private fun styled(
        dateTime: LocalDateTime,
        dateStyle: NSDateFormatterStyle,
        timeStyle: NSDateFormatterStyle
    ): String = formatter().apply {
        this.dateStyle = dateStyle
        this.timeStyle = timeStyle
    }.stringFromDate(dateTime.toNSDate())

    private fun patterned(dateTime: LocalDateTime, pattern: String): String = formatter().apply {
        dateFormat = pattern
    }.stringFromDate(dateTime.toNSDate())

    // Local date-times are formatted as UTC on both ends, so no device time zone gap or DST
    // shift can move them
    private fun formatter(): NSDateFormatter = NSDateFormatter().apply {
        locale = deviceLocale()
        calendar = NSCalendar(calendarIdentifier = NSCalendarIdentifierGregorian)
        timeZone = utc
    }

    private fun LocalDateTime.toNSDate(): NSDate = toInstant(TimeZone.UTC).toNSDate()

    private fun ordinal(day: Int): String = when (day) {
        1, 21, 31 -> "${day}st"
        2, 22 -> "${day}nd"
        3, 23 -> "${day}rd"
        else -> "${day}th"
    }

    // Matches the JDK's ISO_LOCAL_DATE_TIME: seconds always, the fraction only when non-zero
    // and without trailing zeros
    private fun isoLocalDateTime(dateTime: LocalDateTime): String = buildString {
        append(dateTime.year.toString().padStart(4, '0'))
        append('-').append(dateTime.month.number.pad2())
        append('-').append(dateTime.day.pad2())
        append('T').append(dateTime.hour.pad2())
        append(':').append(dateTime.minute.pad2())
        append(':').append(dateTime.second.pad2())
        if (dateTime.nanosecond > 0) {
            append('.').append(dateTime.nanosecond.toString().padStart(9, '0').trimEnd('0'))
        }
    }

    private fun Int.pad2(): String = toString().padStart(2, '0')

    private companion object {
        val utc: NSTimeZone = NSTimeZone.timeZoneForSecondsFromGMT(0)
    }
}
