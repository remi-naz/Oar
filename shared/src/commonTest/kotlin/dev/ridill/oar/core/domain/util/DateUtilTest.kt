package dev.ridill.oar.core.domain.util

import dev.ridill.oar.util.TestTimeZone
import dev.ridill.oar.util.assertThat
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone

/**
 * Characterization of [DateUtil] (Asia/Kolkata) so the java.time to kotlinx-datetime migration
 * cannot silently change conversions.
 */
class DateUtilTest {

    @BeforeTest
    fun setUp() {
        TestTimeZone.set("Asia/Kolkata")
    }

    @AfterTest
    fun tearDown() {
        TestTimeZone.reset()
    }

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

    @Test
    fun isSameMonthAs_comparesYearAndMonth() {
        assertThat(dateTime.isSameMonthAs(LocalDateTime(2026, 6, 1, 0, 0))).isTrue()
        assertThat(dateTime.isSameMonthAs(LocalDateTime(2025, 6, 30, 0, 0))).isFalse()
        assertThat(dateTime.isSameMonthAs(LocalDate(2026, 7, 30))).isFalse()
        assertThat(dateTime.isSameMonthAs(null as LocalDate?)).isFalse()
    }
}
