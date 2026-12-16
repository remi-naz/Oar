package dev.ridill.oar.core.data.db

import dev.ridill.oar.util.TestTimeZone
import dev.ridill.oar.util.assertThat
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

/**
 * Characterization of what Room stores. The persisted strings must stay byte-identical across
 * the date/time library migration or existing user data stops round-tripping.
 */
class DateTimeConverterTest {

    @BeforeTest
    fun setUp() {
        TestTimeZone.set("Asia/Kolkata")
    }

    @AfterTest
    fun tearDown() {
        TestTimeZone.reset()
    }

    private val converter = DateTimeConverter()

    @Test
    fun localDateTime_isStoredAsUtcInstant() {
        val stored = converter.toDateTimeString(LocalDateTime(2026, 6, 30, 10, 30))
        assertThat(stored).isEqualTo("2026-06-30T05:00:00Z")
    }

    @Test
    fun storedInstant_isReadBackInSystemZone() {
        val read = converter.fromDateTimeString("2026-06-30T05:00:00Z")
        assertThat(read).isEqualTo(LocalDateTime(2026, 6, 30, 10, 30))
    }

    @Test
    fun fractionalSeconds_areKeptInThreeDigitGroups() {
        assertThat(converter.toDateTimeString(LocalDateTime(2026, 6, 30, 10, 30, 15, 123_000_000)))
            .isEqualTo("2026-06-30T05:00:15.123Z")
        assertThat(converter.toDateTimeString(LocalDateTime(2026, 6, 30, 10, 30, 15, 123_456_000)))
            .isEqualTo("2026-06-30T05:00:15.123456Z")
        assertThat(converter.toDateTimeString(LocalDateTime(2026, 6, 30, 10, 30, 15, 123_456_789)))
            .isEqualTo("2026-06-30T05:00:15.123456789Z")
    }

    @Test
    fun roundTrip_preservesValue() {
        val original = LocalDateTime(2026, 12, 2, 23, 59, 59, 999_000_000)
        val roundTripped = converter.fromDateTimeString(converter.toDateTimeString(original))
        assertThat(roundTripped).isEqualTo(original)
    }

    @Test
    fun legacyPlainLocalString_isReadAsIs() {
        val read = converter.fromDateTimeString("2026-06-30T10:30:00")
        assertThat(read).isEqualTo(LocalDateTime(2026, 6, 30, 10, 30))
    }

    @Test
    fun garbageAndNull_readAsNull() {
        assertThat(converter.fromDateTimeString("not a date")).isNull()
        assertThat(converter.fromDateTimeString(null)).isNull()
        assertThat(converter.toDateTimeString(null)).isNull()
    }

    @Test
    fun date_isStoredAsIsoDate() {
        assertThat(converter.toDateString(LocalDate(2026, 2, 28))).isEqualTo("2026-02-28")
        assertThat(converter.fromDateString("2026-02-28")).isEqualTo(LocalDate(2026, 2, 28))
        assertThat(converter.fromDateString("2026-13-40")).isNull()
        assertThat(converter.fromDateString(null)).isNull()
        assertThat(converter.toDateString(null)).isNull()
    }

    @Test
    fun differentZone_shiftsStoredInstant() {
        TestTimeZone.set("America/New_York")
        assertThat(converter.toDateTimeString(LocalDateTime(2026, 6, 30, 10, 30)))
            .isEqualTo("2026-06-30T14:30:00Z")
        assertThat(converter.fromDateTimeString("2026-06-30T14:30:00Z"))
            .isEqualTo(LocalDateTime(2026, 6, 30, 10, 30))
    }

    @Test
    fun dstGap_localTimeShiftsForward() {
        TestTimeZone.set("America/New_York")
        // 02:30 does not exist on 2026-03-08 in New York; resolves to 03:30 EDT
        assertThat(converter.toDateTimeString(LocalDateTime(2026, 3, 8, 2, 30)))
            .isEqualTo("2026-03-08T07:30:00Z")
    }

    @Test
    fun dstOverlap_usesEarlierOffset() {
        TestTimeZone.set("America/New_York")
        // 01:30 happens twice on 2026-11-01 in New York; the earlier one is EDT (UTC-4)
        assertThat(converter.toDateTimeString(LocalDateTime(2026, 11, 1, 1, 30)))
            .isEqualTo("2026-11-01T05:30:00Z")
    }
}
