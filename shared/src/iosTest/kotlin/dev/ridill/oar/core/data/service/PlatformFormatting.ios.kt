package dev.ridill.oar.core.data.service

import dev.ridill.oar.core.domain.service.CurrencyInfoProvider
import dev.ridill.oar.core.domain.service.DateFormatter
import dev.ridill.oar.core.domain.service.NumberFormatter
import dev.ridill.oar.core.domain.service.UnicodeNormalizer
import platform.Foundation.NSLocale

actual object PlatformFormatting {
    actual val platform: FormattingPlatform = FormattingPlatform.Ios

    actual fun currencyInfoProvider(): CurrencyInfoProvider = IosCurrencyInfoProvider()

    actual fun numberFormatter(localeTag: String): NumberFormatter {
        val locale = nsLocale(localeTag)
        return IosNumberFormatter(IosCurrencyInfoProvider { locale }) { locale }
    }

    actual fun dateFormatter(localeTag: String): DateFormatter {
        val locale = nsLocale(localeTag)
        return IosDateFormatter { locale }
    }

    actual fun unicodeNormalizer(): UnicodeNormalizer = IosUnicodeNormalizer()

    fun nsLocale(localeTag: String): NSLocale =
        NSLocale(localeIdentifier = localeTag.replace('-', '_'))
}
