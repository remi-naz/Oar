package dev.ridill.oar.core.data.db

import com.google.common.truth.Truth.assertThat
import dev.ridill.oar.util.DefaultTimeZoneRule
import kotlinx.datetime.LocalDateTime
import org.junit.Rule
import org.junit.Test

class SqliteDateTimeTest {

    @get:Rule
    val timeZoneRule = DefaultTimeZoneRule("Asia/Kolkata")

    @Test
    fun matchesSqliteDatetimeOutput_utcWholeSeconds() {
        val result = LocalDateTime(2026, 6, 30, 10, 30, 15, 999_000_000).toSqliteUtcDateTimeString()
        assertThat(result).isEqualTo("2026-06-30 05:00:15")
    }

    @Test
    fun crossesDateBoundaryWhenZoneOffsetExceedsTimeOfDay() {
        val result = LocalDateTime(2026, 1, 1, 2, 0).toSqliteUtcDateTimeString()
        assertThat(result).isEqualTo("2025-12-31 20:30:00")
    }
}
