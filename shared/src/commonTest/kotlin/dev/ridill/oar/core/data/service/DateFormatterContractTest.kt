package dev.ridill.oar.core.data.service

import dev.ridill.oar.core.domain.util.DatePattern
import dev.ridill.oar.core.domain.util.withHourAndMinute
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.Month
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Date text in the US locale every platform's [dev.ridill.oar.core.domain.service.DateFormatter]
 * must produce, so the formatters cannot silently change what users see.
 */
class DateFormatterContractTest {

    private val formatter = PlatformFormatting.dateFormatter("en-US")

    private val date = LocalDate(2026, 6, 30)
    private val dateTime = LocalDateTime(2026, 6, 30, 10, 30)

    @Test
    fun dayOfMonthOrdinal_coversSpecialSuffixes() {
        fun ordinal(day: Int) = formatter.format(LocalDate(2026, 7, day), DatePattern.DayOfMonthOrdinal)
        assertEquals(
            listOf(
                "1st", "2nd", "3rd", "4th", "5th", "6th", "7th", "8th", "9th", "10th",
                "11th", "12th", "13th", "14th", "15th", "16th", "17th", "18th", "19th", "20th",
                "21st", "22nd", "23rd", "24th", "25th", "26th", "27th", "28th", "29th", "30th", "31st"
            ),
            (1..31).map(::ordinal)
        )
    }

    @Test
    fun patternFormatters_produceExpectedText() {
        assertEquals("30th", formatter.format(date, DatePattern.DayOfMonthOrdinal))
        assertEquals("Tue", formatter.format(date, DatePattern.DayOfWeekShort))
        assertEquals("Jun", formatter.format(date, DatePattern.MonthShort))
        assertEquals("Jun 30th", formatter.format(date, DatePattern.MonthShortDayOrdinal))
        assertEquals("30th Jun 2026", formatter.format(date, DatePattern.DayOrdinalMonthShortYear))
        assertEquals("2026-06-30T10:30:00", formatter.format(dateTime, DatePattern.IsoLocalDateTime))
    }

    @Test
    fun isoLocalDateTime_keepsSignificantFractionDigits() {
        val withNanos = LocalDateTime(2026, 6, 30, 10, 30, 5, 120_000_000)
        assertEquals("2026-06-30T10:30:05.12", formatter.format(withNanos, DatePattern.IsoLocalDateTime))
    }

    @Test
    fun localizedFormatters_useUsLocale() {
        assertEquals("Jun 30, 2026", formatter.format(date, DatePattern.MediumDate))
        assertEquals("June 30, 2026", formatter.format(date, DatePattern.LongDate))
        // Time separator whitespace varies by CLDR version, so only pin the meaningful parts.
        // iOS joins a medium date and a short time with "at"
        val mediumWithTime = formatter.format(dateTime, DatePattern.MediumDateShortTime)
        val datePart = expectedText(jdk = "Jun 30, 2026, 10:30", ios = "Jun 30, 2026 at 10:30")
        assertTrue(mediumWithTime.startsWith(datePart), mediumWithTime)
        assertTrue(mediumWithTime.endsWith("AM"), mediumWithTime)
    }

    @Test
    fun shortTime_12Hour_keepsMeridiem() {
        val result = formatter.shortTime(dateTime.withHourAndMinute(14, 30), is24HourFormat = false)
        assertTrue(result.startsWith("2:30"), result)
        assertTrue(result.endsWith("PM"), result)
    }

    @Test
    fun shortTime_24Hour_dropsMeridiem() {
        assertEquals("14:30", formatter.shortTime(dateTime.withHourAndMinute(14, 30), is24HourFormat = true))
    }

    @Test
    fun dateRange_singleDay_usesMediumDate() {
        assertEquals("Jun 30, 2026", formatter.dateRange(date, date))
    }

    @Test
    fun dateRange_range_usesOrdinalDays() {
        assertEquals("1st Jun 2026 - 30th Jun 2026", formatter.dateRange(LocalDate(2026, 6, 1), date))
    }

    @Test
    fun monthShortName_isStandaloneShortName() {
        assertEquals("Jun", formatter.monthShortName(Month.JUNE))
        assertEquals("Sep", formatter.monthShortName(Month.SEPTEMBER))
    }
}
