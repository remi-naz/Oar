package dev.ridill.oar.core.ui.util

import dev.ridill.oar.core.domain.service.CurrencyInfoProvider
import dev.ridill.oar.core.domain.service.DateFormatter
import dev.ridill.oar.core.domain.service.NumberFormatter

// There are no iOS implementations of the formatting services yet

internal actual fun previewCurrencyInfoProvider(): CurrencyInfoProvider =
    error("Provide LocalCurrencyInfoProvider")

internal actual fun previewNumberFormatter(): NumberFormatter = error("Provide LocalNumberFormatter")

internal actual fun previewDateFormatter(): DateFormatter = error("Provide LocalDateFormatter")
