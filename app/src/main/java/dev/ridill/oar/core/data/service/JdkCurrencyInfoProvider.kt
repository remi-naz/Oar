package dev.ridill.oar.core.data.service

import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.service.CurrencyInfoProvider
import java.util.Locale

/** [CurrencyInfoProvider] backed by `java.util.Currency`, for Android and the JVM. */
class JdkCurrencyInfoProvider : CurrencyInfoProvider {

    // Read on every access so a change to the device locale is picked up
    override val deviceCurrency: Currency
        get() = currencyForLocale(Locale.getDefault()) ?: Currency.Fallback

    override fun isSupported(currencyCode: String): Boolean = try {
        java.util.Currency.getInstance(currencyCode)
        true
    } catch (_: IllegalArgumentException) {
        false
    }

    override fun symbol(currency: Currency): String = jdkCurrency(currency).symbol

    override fun displayName(currency: Currency): String = jdkCurrency(currency).displayName

    override fun defaultFractionDigits(currency: Currency): Int =
        jdkCurrency(currency).defaultFractionDigits

    override fun localeCurrencies(): List<Currency> = Locale.getAvailableLocales()
        .mapNotNull(::currencyForLocale)
        .distinct()

    private fun currencyForLocale(locale: Locale): Currency? = try {
        java.util.Currency.getInstance(locale)?.let { Currency(it.currencyCode) }
    } catch (_: IllegalArgumentException) {
        null
    }

    companion object {
        /** For JDK formatters that need the platform type, such as `NumberFormat` */
        fun jdkCurrency(currency: Currency): java.util.Currency =
            java.util.Currency.getInstance(currency.currencyCode)
    }
}
