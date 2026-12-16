package dev.ridill.oar.core.data.db

import dev.ridill.oar.util.TestTimeZone
import dev.ridill.oar.util.assertThat
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlinx.datetime.LocalDateTime

class SqliteDateTimeTest {

    @BeforeTest
    fun setUp() {
        TestTimeZone.set("Asia/Kolkata")
    }

    @AfterTest
    fun tearDown() {
        TestTimeZone.reset()
    }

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
