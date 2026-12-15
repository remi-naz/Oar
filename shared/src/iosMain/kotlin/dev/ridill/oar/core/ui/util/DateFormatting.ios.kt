package dev.ridill.oar.core.ui.util

import androidx.compose.runtime.Composable
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.currentLocale

// The locale's hour pattern ("j") has an AM/PM marker ("a") only in 12-hour format
@Composable
internal actual fun is24HourFormat(): Boolean = NSDateFormatter.dateFormatFromTemplate(
    tmplate = "j",
    options = 0u,
    locale = NSLocale.currentLocale
)?.contains('a') != true
