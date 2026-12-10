package dev.ridill.oar.core.data.service

import dev.ridill.oar.core.domain.service.DateFormatter
import dev.ridill.oar.core.domain.util.DatePattern
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.Month
import kotlinx.datetime.toJavaLocalDate
import kotlinx.datetime.toJavaLocalDateTime
import kotlinx.datetime.toJavaMonth
import java.time.chrono.IsoChronology
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.time.temporal.ChronoField
import java.util.Locale

/**
 * [DateFormatter] backed by `java.time` formatters, for Android and the JVM.
 * @param locale read on every call so a change to the device locale is picked up
 */
class JdkDateFormatter(
    private val locale: () -> Locale = { Locale.getDefault() }
) : DateFormatter {

    override fun format(date: LocalDate, pattern: DatePattern): String =
        formatterFor(pattern).format(date.toJavaLocalDate())

    override fun format(dateTime: LocalDateTime, pattern: DatePattern): String =
        formatterFor(pattern).format(dateTime.toJavaLocalDateTime())

    override fun monthShortName(month: Month): String = month.toJavaMonth()
        .getDisplayName(TextStyle.SHORT_STANDALONE, locale())

    override fun shortTime(dateTime: LocalDateTime, is24HourFormat: Boolean): String {
        val locale = locale()
        var pattern = DateTimeFormatterBuilder.getLocalizedDateTimePattern(
            null,
            FormatStyle.SHORT,
            IsoChronology.INSTANCE,
            locale
        )

        if (is24HourFormat) {
            pattern = pattern.replace("h", "H")
                .replace("a", "").trim()
        }

        return DateTimeFormatter.ofPattern(pattern, locale).format(dateTime.toJavaLocalDateTime())
    }

    private fun formatterFor(pattern: DatePattern): DateTimeFormatter = when (pattern) {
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
    }.withLocale(locale())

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
