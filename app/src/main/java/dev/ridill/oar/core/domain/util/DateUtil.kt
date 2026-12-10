package dev.ridill.oar.core.domain.util

import androidx.annotation.StringRes
import dev.ridill.oar.R
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.Instant

object DateUtil {
    fun systemTimeZone(): TimeZone = TimeZone.currentSystemDefault()

    fun now(timeZone: TimeZone = systemTimeZone()): LocalDateTime =
        Clock.System.now().toLocalDateTime(timeZone)

    fun dateNow(timeZone: TimeZone = systemTimeZone()): LocalDate =
        Clock.System.todayIn(timeZone)

    fun timeNow(timeZone: TimeZone = systemTimeZone()): LocalTime = now(timeZone).time

    fun parseDateTime(value: String): LocalDateTime = LocalDateTime.parse(value)

    fun parseDateTimeOrNull(value: String): LocalDateTime? = tryOrNull { parseDateTime(value) }

    fun getPartOfDay(): PartOfDay = when (now().hour) {
        in (0..11) -> PartOfDay.MORNING
        12 -> PartOfDay.NOON
        in (13..15) -> PartOfDay.AFTERNOON
        else -> PartOfDay.EVENING
    }

    fun toMillis(
        dateTime: LocalDateTime,
        timeZone: TimeZone = systemTimeZone()
    ): Long = dateTime
        .toInstant(timeZone)
        .toEpochMilliseconds()

    fun toMillis(instant: Instant): Long = instant.toEpochMilliseconds()

    fun toMillis(
        date: LocalDate,
        timeZone: TimeZone = systemTimeZone()
    ): Long = date
        .atStartOfDayIn(timeZone)
        .toEpochMilliseconds()

    fun dateFromMillisWithTime(
        millis: Long,
        time: LocalTime = timeNow(),
        timeZone: TimeZone = systemTimeZone()
    ): LocalDateTime = LocalDateTime(
        date = Instant.fromEpochMilliseconds(millis).toLocalDateTime(timeZone).date,
        time = time
    )
}

enum class PartOfDay(
    @StringRes val labelRes: Int
) {
    MORNING(R.string.part_of_day_morning),
    NOON(R.string.part_of_day_noon),
    AFTERNOON(R.string.part_of_day_afternoon),
    EVENING(R.string.part_of_day_evening)
}