package dev.ridill.oar.core.domain.util

import com.google.common.truth.Truth.assertThat
import dev.ridill.oar.R
import dev.ridill.oar.core.ui.util.UiText
import dev.ridill.oar.util.DefaultTimeZoneRule
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import org.junit.Rule
import org.junit.Test
import kotlin.time.Instant

/**
 * Characterization of [DateUtil] (Asia/Kolkata, US locale) so the java.time to kotlinx-datetime
 * migration cannot silently change conversions or user-visible date text.
 */
class DateUtilTest {

    @get:Rule
    val timeZoneRule = DefaultTimeZoneRule("Asia/Kolkata")

    private val date = LocalDate(2026, 6, 30)
    private val dateTime = LocalDateTime(2026, 6, 30, 10, 30)

    // region millis conversions
    @Test
    fun toMillis_localDateTime_usesSystemZone() {
        val expected = Instant.parse("2026-06-30T05:00:00Z").toEpochMilliseconds()
        assertThat(DateUtil.toMillis(dateTime)).isEqualTo(expected)
    }

    @Test
    fun toMillis_localDate_isStartOfDayInZone() {
        val expected = Instant.parse("2026-06-29T18:30:00Z").toEpochMilliseconds()
        assertThat(DateUtil.toMillis(date)).isEqualTo(expected)
    }

    @Test
    fun toMillis_instant_isEpochMillis() {
        val instant = Instant.parse("2026-06-30T10:30:00Z")
        assertThat(DateUtil.toMillis(instant)).isEqualTo(instant.toEpochMilliseconds())
    }

    @Test
    fun toMillis_localDateTime_withExplicitZone() {
        val expected = Instant.parse("2026-06-30T10:30:00Z").toEpochMilliseconds()
        assertThat(DateUtil.toMillis(dateTime, TimeZone.UTC)).isEqualTo(expected)
    }

    @Test
    fun dateFromMillisWithTime_keepsLocalDateAndReplacesTime() {
        val millis = DateUtil.toMillis(LocalDate(2026, 6, 30))
        val result = DateUtil.dateFromMillisWithTime(millis, LocalTime(14, 45, 10, 500_000_000))
        assertThat(result).isEqualTo(LocalDateTime(2026, 6, 30, 14, 45, 10, 500_000_000))
    }

    @Test
    fun dateFromMillisWithTime_midnightUtcPickerValueMapsToSameLocalDate() {
        // Material date pickers return UTC midnight millis; 2026-06-30T00:00Z is 05:30 IST same day
        val utcMidnight = Instant.parse("2026-06-30T00:00:00Z").toEpochMilliseconds()
        val result = DateUtil.dateFromMillisWithTime(utcMidnight, LocalTime(8, 0))
        assertThat(result).isEqualTo(LocalDateTime(2026, 6, 30, 8, 0))
    }
    // endregion

    // region parsing
    @Test
    fun parseDateTimeOrNull_acceptsIsoLocalDateTime() {
        assertThat(DateUtil.parseDateTimeOrNull("2026-06-30T10:30:00")).isEqualTo(dateTime)
    }

    @Test
    fun parseDateTimeOrNull_rejectsGarbage() {
        assertThat(DateUtil.parseDateTimeOrNull("30/06/2026")).isNull()
        assertThat(DateUtil.parseDateTimeOrNull("")).isNull()
    }
    // endregion

    // region formatters
    @Test
    fun dayOfMonthOrdinal_coversSpecialSuffixes() {
        fun ordinal(day: Int) = LocalDate(2026, 7, day).format(DatePattern.DayOfMonthOrdinal)
        assertThat((1..31).map(::ordinal)).containsExactly(
            "1st", "2nd", "3rd", "4th", "5th", "6th", "7th", "8th", "9th", "10th",
            "11th", "12th", "13th", "14th", "15th", "16th", "17th", "18th", "19th", "20th",
            "21st", "22nd", "23rd", "24th", "25th", "26th", "27th", "28th", "29th", "30th", "31st"
        ).inOrder()
    }

    @Test
    fun patternFormatters_produceExpectedText() {
        assertThat(date.format(DatePattern.DayOfMonthOrdinal)).isEqualTo("30th")
        assertThat(date.format(DatePattern.DayOfWeekShort)).isEqualTo("Tue")
        assertThat(date.format(DatePattern.MonthShort)).isEqualTo("Jun")
        assertThat(date.format(DatePattern.MonthShortDayOrdinal)).isEqualTo("Jun 30th")
        assertThat(date.format(DatePattern.DayOrdinalMonthShortYear)).isEqualTo("30th Jun 2026")
        assertThat(dateTime.format(DatePattern.IsoLocalDateTime)).isEqualTo("2026-06-30T10:30:00")
    }

    @Test
    fun localizedFormatters_useUsLocale() {
        assertThat(date.format(DatePattern.MediumDate)).isEqualTo("Jun 30, 2026")
        assertThat(date.format(DatePattern.LongDate)).isEqualTo("June 30, 2026")
        // Time separator whitespace varies by JDK/CLDR version, so only pin the meaningful parts
        val mediumWithTime = dateTime.format(DatePattern.MediumDateShortTime)
        assertThat(mediumWithTime).startsWith("Jun 30, 2026, 10:30")
        assertThat(mediumWithTime).endsWith("AM")
    }

    @Test
    fun formatShortTime_12Hour_keepsMeridiem() {
        val result = DateUtil.formatShortTime(dateTime.withHourAndMinute(14, 30), is24HourFormat = false)
        assertThat(result).startsWith("2:30")
        assertThat(result).endsWith("PM")
    }

    @Test
    fun formatShortTime_24Hour_dropsMeridiem() {
        assertThat(DateUtil.formatShortTime(dateTime.withHourAndMinute(14, 30), is24HourFormat = true)).isEqualTo("14:30")
    }

    @Test
    fun prettyDateRange_singleDay_usesMediumDate() {
        assertThat(DateUtil.prettyDateRange(date, date)).isEqualTo("Jun 30, 2026")
    }

    @Test
    fun prettyDateRange_range_usesOrdinalDays() {
        assertThat(DateUtil.prettyDateRange(LocalDate(2026, 6, 1), date))
            .isEqualTo("1st Jun 2026 - 30th Jun 2026")
    }
    // endregion

    // region prettyDateAgo
    @Test
    fun prettyDateAgo_today() {
        val result = DateUtil.prettyDateAgo(DateUtil.dateNow())
        assertThat(result).isInstanceOf(UiText.StringResource::class.java)
        assertThat((result as UiText.StringResource).resId).isEqualTo(R.string.today)
    }

    @Test
    fun prettyDateAgo_withinThreeDays_isPlural() {
        val result = DateUtil.prettyDateAgo(DateUtil.dateNow().minus(2, DateTimeUnit.DAY))
        assertThat(result).isInstanceOf(UiText.PluralResource::class.java)
        result as UiText.PluralResource
        assertThat(result.resId).isEqualTo(R.plurals.days_past)
        assertThat(result.count).isEqualTo(2)
        assertThat(result.args.toList()).containsExactly("2")
    }

    @Test
    fun prettyDateAgo_older_isLongDate() {
        val older = DateUtil.dateNow().minus(10, DateTimeUnit.DAY)
        val result = DateUtil.prettyDateAgo(older)
        assertThat(result).isEqualTo(UiText.DynamicString(older.format(DatePattern.LongDate)))
    }

    @Test
    fun prettyDateAgo_future_isEmpty() {
        val result = DateUtil.prettyDateAgo(DateUtil.dateNow().plus(1, DateTimeUnit.DAY))
        assertThat(result).isEqualTo(UiText.DynamicString(""))
    }
    // endregion

    @Test
    fun isSameMonthAs_comparesYearAndMonth() {
        assertThat(dateTime.isSameMonthAs(LocalDateTime(2026, 6, 1, 0, 0))).isTrue()
        assertThat(dateTime.isSameMonthAs(LocalDateTime(2025, 6, 30, 0, 0))).isFalse()
        assertThat(dateTime.isSameMonthAs(LocalDate(2026, 7, 30))).isFalse()
        assertThat(dateTime.isSameMonthAs(null as LocalDate?)).isFalse()
    }
}
