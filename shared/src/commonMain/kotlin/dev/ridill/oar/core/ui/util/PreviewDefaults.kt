package dev.ridill.oar.core.ui.util

import dev.ridill.oar.core.domain.service.CurrencyInfoProvider
import dev.ridill.oar.core.domain.service.DateFormatter
import dev.ridill.oar.core.domain.service.NumberFormatter

// Defaults for the formatting CompositionLocals. The app provides the real ones from Koin, so
// these only serve previews, which run without Koin.

internal expect fun previewCurrencyInfoProvider(): CurrencyInfoProvider

internal expect fun previewNumberFormatter(): NumberFormatter

internal expect fun previewDateFormatter(): DateFormatter
