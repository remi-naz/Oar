package dev.ridill.oar.core.data.service

import com.google.common.truth.Truth.assertThat
import dev.ridill.oar.core.domain.util.DatePattern
import dev.ridill.oar.core.domain.util.withHourAndMinute
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.Month
import org.junit.Test
import java.util.Locale

/**
 * Characterization of date text in the US locale, so changes to the formatter cannot silently
 * change what users see.
 */
class JdkDateFormatterTest {

    private val formatter = JdkDateFormatter { Locale.US }

    private val date = LocalDate(2026, 6, 30)
    private val dateTime = LocalDateTime(2026, 6, 30, 10, 30)

    @Test
    fun dayOfMonthOrdinal_coversSpecialSuffixes() {
        fun ordinal(day: Int) = formatter.format(LocalDate(2026, 7, day), DatePattern.DayOfMonthOrdinal)
        assertThat((1..31).map(::ordinal)).containsExactly(
            "1st", "2nd", "3rd", "4th", "5th", "6th", "7th", "8th", "9th", "10th",
            "11th", "12th", "13th", "14th", "15th", "16th", "17th", "18th", "19th", "20th",
            "21st", "22nd", "23rd", "24th", "25th", "26th", "27th", "28th", "29th", "30th", "31st"
        ).inOrder()
    }

    @Test
    fun patternFormatters_produceExpectedText() {
        assertThat(formatter.format(date, DatePattern.DayOfMonthOrdinal)).isEqualTo("30th")
        assertThat(formatter.format(date, DatePattern.DayOfWeekShort)).isEqualTo("Tue")
        assertThat(formatter.format(date, DatePattern.MonthShort)).isEqualTo("Jun")
        assertThat(formatter.format(date, DatePattern.MonthShortDayOrdinal)).isEqualTo("Jun 30th")
        assertThat(formatter.format(date, DatePattern.DayOrdinalMonthShortYear)).isEqualTo("30th Jun 2026")
        assertThat(formatter.format(dateTime, DatePattern.IsoLocalDateTime)).isEqualTo("2026-06-30T10:30:00")
    }

    @Test
    fun localizedFormatters_useUsLocale() {
        assertThat(formatter.format(date, DatePattern.MediumDate)).isEqualTo("Jun 30, 2026")
        assertThat(formatter.format(date, DatePattern.LongDate)).isEqualTo("June 30, 2026")
        // Time separator whitespace varies by JDK/CLDR version, so only pin the meaningful parts
        val mediumWithTime = formatter.format(dateTime, DatePattern.MediumDateShortTime)
        assertThat(mediumWithTime).startsWith("Jun 30, 2026, 10:30")
        assertThat(mediumWithTime).endsWith("AM")
    }

    @Test
    fun shortTime_12Hour_keepsMeridiem() {
        val result = formatter.shortTime(dateTime.withHourAndMinute(14, 30), is24HourFormat = false)
        assertThat(result).startsWith("2:30")
        assertThat(result).endsWith("PM")
    }

    @Test
    fun shortTime_24Hour_dropsMeridiem() {
        assertThat(formatter.shortTime(dateTime.withHourAndMinute(14, 30), is24HourFormat = true)).isEqualTo("14:30")
    }

    @Test
    fun dateRange_singleDay_usesMediumDate() {
        assertThat(formatter.dateRange(date, date)).isEqualTo("Jun 30, 2026")
    }

    @Test
    fun dateRange_range_usesOrdinalDays() {
        assertThat(formatter.dateRange(LocalDate(2026, 6, 1), date))
            .isEqualTo("1st Jun 2026 - 30th Jun 2026")
    }

    @Test
    fun monthShortName_isStandaloneShortName() {
        assertThat(formatter.monthShortName(Month.JUNE)).isEqualTo("Jun")
    }
}
