package dev.ridill.oar.core.domain.util

import com.google.common.truth.Truth.assertThat
import dev.ridill.oar.R
import dev.ridill.oar.core.ui.util.UiText
import dev.ridill.oar.util.DefaultTimeZoneRule
import org.junit.Rule
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Characterization of [DateUtil] (Asia/Kolkata, US locale) so the java.time to kotlinx-datetime
 * migration cannot silently change conversions or user-visible date text.
 */
class DateUtilTest {

    @get:Rule
    val timeZoneRule = DefaultTimeZoneRule("Asia/Kolkata")

    private val date = LocalDate.of(2026, 6, 30)
    private val dateTime = LocalDateTime.of(2026, 6, 30, 10, 30)

    // region millis conversions
    @Test
    fun toMillis_localDateTime_usesSystemZone() {
        val expected = Instant.parse("2026-06-30T05:00:00Z").toEpochMilli()
        assertThat(DateUtil.toMillis(dateTime)).isEqualTo(expected)
    }

    @Test
    fun toMillis_localDate_isStartOfDayInZone() {
        val expected = Instant.parse("2026-06-29T18:30:00Z").toEpochMilli()
        assertThat(DateUtil.toMillis(date)).isEqualTo(expected)
    }

    @Test
    fun toMillis_zonedDateTime_usesItsOwnZone() {
        val zoned = ZonedDateTime.of(dateTime, ZoneId.of("UTC"))
        val expected = Instant.parse("2026-06-30T10:30:00Z").toEpochMilli()
        assertThat(DateUtil.toMillis(zoned)).isEqualTo(expected)
    }

    @Test
    fun dateFromMillisWithTime_keepsLocalDateAndReplacesTime() {
        val millis = DateUtil.toMillis(LocalDate.of(2026, 6, 30))
        val result = DateUtil.dateFromMillisWithTime(millis, LocalTime.of(14, 45, 10, 500_000_000))
        assertThat(result).isEqualTo(LocalDateTime.of(2026, 6, 30, 14, 45, 10, 500_000_000))
    }

    @Test
    fun dateFromMillisWithTime_midnightUtcPickerValueMapsToSameLocalDate() {
        // Material date pickers return UTC midnight millis; 2026-06-30T00:00Z is 05:30 IST same day
        val utcMidnight = Instant.parse("2026-06-30T00:00:00Z").toEpochMilli()
        val result = DateUtil.dateFromMillisWithTime(utcMidnight, LocalTime.of(8, 0))
        assertThat(result).isEqualTo(LocalDateTime.of(2026, 6, 30, 8, 0))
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

    @Test
    fun formatterWithDefault_fillsMissingFieldsFromReferenceDateTime() {
        val reference = LocalDateTime.of(2026, 1, 1, 10, 20, 30)
        val formatter = DateUtil.Formatters.formatterWithDefault(
            pattern = java.time.format.DateTimeFormatter.ofPattern("dd/MM"),
            dateTime = reference
        )
        assertThat(LocalDateTime.parse("05/07", formatter))
            .isEqualTo(LocalDateTime.of(2026, 7, 5, 10, 20, 30))
    }
    // endregion

    // region formatters
    @Test
    fun dayOfMonthOrdinal_coversSpecialSuffixes() {
        fun ordinal(day: Int) = LocalDate.of(2026, 7, day).format(DateUtil.Formatters.dayOfMonthOrdinal)
        assertThat((1..31).map(::ordinal)).containsExactly(
            "1st", "2nd", "3rd", "4th", "5th", "6th", "7th", "8th", "9th", "10th",
            "11th", "12th", "13th", "14th", "15th", "16th", "17th", "18th", "19th", "20th",
            "21st", "22nd", "23rd", "24th", "25th", "26th", "27th", "28th", "29th", "30th", "31st"
        ).inOrder()
    }

    @Test
    fun patternFormatters_produceExpectedText() {
        assertThat(date.format(DateUtil.Formatters.ddth)).isEqualTo("30th")
        assertThat(date.format(DateUtil.Formatters.EEE)).isEqualTo("Tue")
        assertThat(date.format(DateUtil.Formatters.MMM)).isEqualTo("Jun")
        assertThat(date.format(DateUtil.Formatters.MMM_yy_spaceSep)).isEqualTo("Jun 26")
        assertThat(date.format(DateUtil.Formatters.MMM_ddth_spaceSep)).isEqualTo("Jun 30th")
        assertThat(date.format(DateUtil.Formatters.ddth_MMM_yyyy_spaceSep)).isEqualTo("30th Jun 2026")
        assertThat(dateTime.format(DateUtil.Formatters.isoLocalDateTime)).isEqualTo("2026-06-30T10:30:00")
    }

    @Test
    fun localizedFormatters_useUsLocale() {
        assertThat(date.format(DateUtil.Formatters.localizedDateMedium)).isEqualTo("Jun 30, 2026")
        assertThat(date.format(DateUtil.Formatters.localizedDateLong)).isEqualTo("June 30, 2026")
        // Time separator whitespace varies by JDK/CLDR version, so only pin the meaningful parts
        val mediumWithTime = dateTime.format(DateUtil.Formatters.localizedDateMediumTimeShort)
        assertThat(mediumWithTime).startsWith("Jun 30, 2026, 10:30")
        assertThat(mediumWithTime).endsWith("AM")
    }

    @Test
    fun prettyDateRange_singleDay_usesMediumDate() {
        assertThat(DateUtil.prettyDateRange(date, date)).isEqualTo("Jun 30, 2026")
    }

    @Test
    fun prettyDateRange_range_usesOrdinalDays() {
        assertThat(DateUtil.prettyDateRange(LocalDate.of(2026, 6, 1), date))
            .isEqualTo("1st Jun 2026 - 30th Jun 2026")
    }
    // endregion

    // region prettyDateAgo
    @Test
    fun prettyDateAgo_today() {
        val result = DateUtil.Formatters.prettyDateAgo(DateUtil.dateNow())
        assertThat(result).isInstanceOf(UiText.StringResource::class.java)
        assertThat((result as UiText.StringResource).resId).isEqualTo(R.string.today)
    }

    @Test
    fun prettyDateAgo_withinThreeDays_isPlural() {
        val result = DateUtil.Formatters.prettyDateAgo(DateUtil.dateNow().minusDays(2))
        assertThat(result).isInstanceOf(UiText.PluralResource::class.java)
        result as UiText.PluralResource
        assertThat(result.resId).isEqualTo(R.plurals.days_past)
        assertThat(result.count).isEqualTo(2)
        assertThat(result.args.toList()).containsExactly("2")
    }

    @Test
    fun prettyDateAgo_older_isLongDate() {
        val older = DateUtil.dateNow().minusDays(10)
        val result = DateUtil.Formatters.prettyDateAgo(older)
        assertThat(result).isEqualTo(UiText.DynamicString(older.format(DateUtil.Formatters.localizedDateLong)))
    }

    @Test
    fun prettyDateAgo_future_isEmpty() {
        val result = DateUtil.Formatters.prettyDateAgo(DateUtil.dateNow().plusDays(1))
        assertThat(result).isEqualTo(UiText.DynamicString(""))
    }
    // endregion

    @Test
    fun isSameMonthAs_comparesYearAndMonth() {
        assertThat(dateTime.isSameMonthAs(LocalDateTime.of(2026, 6, 1, 0, 0))).isTrue()
        assertThat(dateTime.isSameMonthAs(LocalDateTime.of(2025, 6, 30, 0, 0))).isFalse()
        assertThat(dateTime.isSameMonthAs(LocalDate.of(2026, 7, 30))).isFalse()
        assertThat(dateTime.isSameMonthAs(null as LocalDate?)).isFalse()
    }
}
