package dev.ridill.oar.core.data.service

import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.service.CurrencyInfoProvider
import dev.ridill.oar.core.domain.util.tryOrNull
import platform.Foundation.NSLocale
import platform.Foundation.NSLocaleCurrencyCode
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterCurrencyStyle
import platform.Foundation.ISOCurrencyCodes
import platform.Foundation.autoupdatingCurrentLocale
import platform.Foundation.availableLocaleIdentifiers
import platform.Foundation.currencyCode

/**
 * [CurrencyInfoProvider] backed by `NSLocale` and `NSNumberFormatter`, for iOS.
 *
 * Symbols and fraction digits come from ICU, as they do on Android devices, where
 * `java.util.Currency` wraps `android.icu.util.Currency`.
 * @param deviceLocale read on every call so a change to the device locale is picked up
 */
internal class IosCurrencyInfoProvider(
    private val deviceLocale: () -> NSLocale = { NSLocale.autoupdatingCurrentLocale }
) : CurrencyInfoProvider {

    override val deviceCurrency: Currency
        get() = currencyForLocale(deviceLocale()) ?: Currency.Fallback

    override fun isSupported(currencyCode: String): Boolean = currencyCode in isoCurrencyCodes

    override fun symbol(currency: Currency): String =
        currencyFormatter(currency).currencySymbol

    override fun displayName(currency: Currency): String =
        deviceLocale().displayNameForKey(NSLocaleCurrencyCode, currency.currencyCode)
            ?: currency.currencyCode

    override fun defaultFractionDigits(currency: Currency): Int =
        currencyFormatter(currency).maximumFractionDigits.toInt()

    override fun localeCurrencies(): List<Currency> = NSLocale.availableLocaleIdentifiers
        .filterIsInstance<String>()
        .mapNotNull { currencyForLocale(NSLocale(localeIdentifier = it)) }
        .distinct()

    // The currency style takes its symbol and fraction digits from the currency code
    private fun currencyFormatter(currency: Currency): NSNumberFormatter =
        NSNumberFormatter().apply {
            locale = deviceLocale()
            numberStyle = NSNumberFormatterCurrencyStyle
            currencyCode = currency.currencyCode
        }

    private fun currencyForLocale(locale: NSLocale): Currency? =
        locale.currencyCode?.let { code -> tryOrNull { Currency(code) } }

    private val isoCurrencyCodes: Set<String> by lazy {
        NSLocale.ISOCurrencyCodes.filterIsInstance<String>().toSet()
    }
}
