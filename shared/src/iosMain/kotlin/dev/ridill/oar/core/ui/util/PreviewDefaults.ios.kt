package dev.ridill.oar.core.ui.util

import dev.ridill.oar.core.data.service.IosCurrencyInfoProvider
import dev.ridill.oar.core.data.service.IosDateFormatter
import dev.ridill.oar.core.data.service.IosNumberFormatter
import dev.ridill.oar.core.domain.service.CurrencyInfoProvider
import dev.ridill.oar.core.domain.service.DateFormatter
import dev.ridill.oar.core.domain.service.NumberFormatter

internal actual fun previewCurrencyInfoProvider(): CurrencyInfoProvider = IosCurrencyInfoProvider()

internal actual fun previewNumberFormatter(): NumberFormatter =
    IosNumberFormatter(IosCurrencyInfoProvider())

internal actual fun previewDateFormatter(): DateFormatter = IosDateFormatter()
