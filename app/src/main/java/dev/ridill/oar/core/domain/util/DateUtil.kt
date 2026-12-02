package dev.ridill.oar.core.domain.util

import androidx.annotation.StringRes
import dev.ridill.oar.R
import dev.ridill.oar.core.ui.util.UiText
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.daysUntil
import kotlinx.datetime.toInstant
import kotlinx.datetime.toJavaLocalDate
import kotlinx.datetime.toJavaLocalDateTime
import kotlinx.datetime.toJavaMonth
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import java.time.chrono.IsoChronology
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.time.temporal.ChronoField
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

    fun prettyDateRange(
        start: LocalDate,
        end: LocalDate
    ): String = if (start == end) start.format(DatePattern.MediumDate)
    else buildString {
        append(start.format(DatePattern.DayOrdinalMonthShortYear))
        append(" - ")
        append(end.format(DatePattern.DayOrdinalMonthShortYear))
    }

    /**
     * Localized short month name, standalone form. Eg. Jun
     */
    fun monthShortName(month: Month): String = month.toJavaMonth()
        .getDisplayName(TextStyle.SHORT_STANDALONE, LocaleUtil.defaultLocale)

    fun format(date: LocalDate, pattern: DatePattern): String =
        JavaFormatters.of(pattern).format(date.toJavaLocalDate())

    fun format(dateTime: LocalDateTime, pattern: DatePattern): String =
        JavaFormatters.of(pattern).format(dateTime.toJavaLocalDateTime())

    /**
     * Localized short time, optionally forced to 24-hour style. Eg. 10:30 AM / 10:30
     */
    fun formatShortTime(dateTime: LocalDateTime, is24HourFormat: Boolean): String {
        var pattern = DateTimeFormatterBuilder.getLocalizedDateTimePattern(
            null,
            FormatStyle.SHORT,
            IsoChronology.INSTANCE,
            LocaleUtil.defaultLocale
        )

        if (is24HourFormat) {
            pattern = pattern.replace("h", "H")
                .replace("a", "").trim()
        }

        return DateTimeFormatter.ofPattern(pattern).format(dateTime.toJavaLocalDateTime())
    }

    /**
     * Eg. Today / 2 days ago / June 30, 2026. Empty for future dates.
     */
    fun prettyDateAgo(date: LocalDate): UiText {
        val currentDate = now()
        if (date > currentDate.date) return UiText.DynamicString(String.Empty)

        val daysDiff = date.daysUntil(currentDate.date)
            .coerceAtLeast(Int.Zero)

        if (daysDiff < 1)
            return UiText.StringResource(R.string.today)

        if (daysDiff <= 3)
            return UiText.PluralResource(R.plurals.days_past, daysDiff, daysDiff.toString())

        return UiText.DynamicString(date.format(DatePattern.LongDate))
    }

    /**
     * The only place `java.time` formatters live (the JVM seam for localized text). Replaced wholesale when the date/time library
     * changes; call sites only know [DatePattern].
     */
    private object JavaFormatters {
        fun of(pattern: DatePattern): DateTimeFormatter = when (pattern) {
            DatePattern.MediumDate -> DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
            DatePattern.LongDate -> DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)
            DatePattern.MediumDateShortTime ->
                DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)

            DatePattern.DayOfWeekShort -> DateTimeFormatter.ofPattern("EEE")
            DatePattern.MonthShort -> DateTimeFormatter.ofPattern("MMM")
            DatePattern.DayOfMonthOrdinal -> DateTimeFormatterBuilder()
                .appendText(ChronoField.DAY_OF_MONTH, ordinalsMap)
                .toFormatter()

            DatePattern.MonthShortDayOrdinal -> DateTimeFormatterBuilder()
                .appendPattern("MMM ")
                .appendText(ChronoField.DAY_OF_MONTH, ordinalsMap)
                .toFormatter()

            DatePattern.DayOrdinalMonthShortYear -> DateTimeFormatterBuilder()
                .appendText(ChronoField.DAY_OF_MONTH, ordinalsMap)
                .appendPattern(" MMM yyyy")
                .toFormatter()

            DatePattern.IsoLocalDateTime -> DateTimeFormatter.ISO_LOCAL_DATE_TIME
        }

        private val ordinalsMap: Map<Long, String> = buildMap {
            put(1L, "1st")
            put(2L, "2nd")
            put(3L, "3rd")
            put(21L, "21st")
            put(22L, "22nd")
            put(23L, "23rd")
            put(31L, "31st")
            (1L..31L).forEach { putIfAbsent(it, "${it}th") }
        }
    }
}

fun LocalDate.format(pattern: DatePattern): String = DateUtil.format(this, pattern)

fun LocalDateTime.format(pattern: DatePattern): String = DateUtil.format(this, pattern)

enum class PartOfDay(
    @StringRes val labelRes: Int
) {
    MORNING(R.string.part_of_day_morning),
    NOON(R.string.part_of_day_noon),
    AFTERNOON(R.string.part_of_day_afternoon),
    EVENING(R.string.part_of_day_evening)
}