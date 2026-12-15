package dev.ridill.oar.core.data.service

import dev.ridill.oar.core.domain.service.CurrencyInfoProvider
import dev.ridill.oar.core.domain.service.DateFormatter
import dev.ridill.oar.core.domain.service.NumberFormatter
import dev.ridill.oar.core.domain.service.UnicodeNormalizer
import java.util.Locale

actual object PlatformFormatting {
    actual val platform: FormattingPlatform = FormattingPlatform.Jdk

    actual fun currencyInfoProvider(): CurrencyInfoProvider = JdkCurrencyInfoProvider()

    actual fun numberFormatter(localeTag: String): NumberFormatter =
        JdkNumberFormatter(JdkCurrencyInfoProvider()) { Locale.forLanguageTag(localeTag) }

    actual fun dateFormatter(localeTag: String): DateFormatter =
        JdkDateFormatter { Locale.forLanguageTag(localeTag) }

    actual fun unicodeNormalizer(): UnicodeNormalizer = JdkUnicodeNormalizer()
}
