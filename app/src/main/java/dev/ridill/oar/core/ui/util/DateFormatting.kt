package dev.ridill.oar.core.ui.util

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.days_past
import dev.ridill.oar.shared.resources.today
import dev.ridill.oar.core.data.service.JdkDateFormatter
import dev.ridill.oar.core.domain.model.UiText
import dev.ridill.oar.core.domain.service.DateFormatter
import dev.ridill.oar.core.domain.util.DatePattern
import dev.ridill.oar.core.domain.util.DateUtil
import dev.ridill.oar.core.domain.util.Empty
import dev.ridill.oar.core.domain.util.Zero
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.daysUntil

/**
 * Provided from Koin by OarActivity. The default only serves previews, which run without Koin.
 */
val LocalDateFormatter = staticCompositionLocalOf<DateFormatter> { JdkDateFormatter() }

/** [DateFormatter.format] in composition */
@Composable
@ReadOnlyComposable
fun LocalDate.format(pattern: DatePattern): String =
    LocalDateFormatter.current.format(this, pattern)

/** [DateFormatter.format] in composition */
@Composable
@ReadOnlyComposable
fun LocalDateTime.format(pattern: DatePattern): String =
    LocalDateFormatter.current.format(this, pattern)

/** [DateFormatter.dateRange] in composition */
@Composable
@ReadOnlyComposable
fun formatDateRange(start: LocalDate, end: LocalDate): String =
    LocalDateFormatter.current.dateRange(start, end)

/** Whether the device shows time in 24-hour format. */
@Composable
fun is24HourFormat(): Boolean = DateFormat.is24HourFormat(LocalContext.current)

/**
 * Eg. Today / 2 days ago / June 30, 2026. Empty for future dates.
 */
fun DateFormatter.prettyDateAgo(
    date: LocalDate,
    today: LocalDate = DateUtil.dateNow()
): UiText {
    if (date > today) return UiText.DynamicString(String.Empty)

    val daysDiff = date.daysUntil(today)
        .coerceAtLeast(Int.Zero)

    if (daysDiff < 1)
        return UiText.StringResource(Res.string.today)

    if (daysDiff <= 3)
        return UiText.PluralResource(Res.plurals.days_past, daysDiff, daysDiff.toString())

    return UiText.DynamicString(format(date, DatePattern.LongDate))
}
