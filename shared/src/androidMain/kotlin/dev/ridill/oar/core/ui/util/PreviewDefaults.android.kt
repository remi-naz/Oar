package dev.ridill.oar.core.ui.util

import dev.ridill.oar.core.data.service.JdkCurrencyInfoProvider
import dev.ridill.oar.core.data.service.JdkDateFormatter
import dev.ridill.oar.core.data.service.JdkNumberFormatter
import dev.ridill.oar.core.domain.service.CurrencyInfoProvider
import dev.ridill.oar.core.domain.service.DateFormatter
import dev.ridill.oar.core.domain.service.NumberFormatter

internal actual fun previewCurrencyInfoProvider(): CurrencyInfoProvider = JdkCurrencyInfoProvider()

internal actual fun previewNumberFormatter(): NumberFormatter =
    JdkNumberFormatter(JdkCurrencyInfoProvider())

internal actual fun previewDateFormatter(): DateFormatter = JdkDateFormatter()
