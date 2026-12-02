package dev.ridill.oar.core.domain.util

import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.model.PlatformCurrencies
import java.util.Locale

object LocaleUtil {
    val defaultLocale: Locale
        get() = Locale.getDefault()

    val defaultCurrency: Currency
        get() = currencyForLocale(defaultLocale) ?: Currency(FALLBACK_CURRENCY_CODE)

    val availableLocales: List<Locale>
        get() = Locale.getAvailableLocales()
            .toList()

    fun currencyForCode(code: String): Currency = Currency.getInstance(code)

    /**
     * @return the currency used in [locale]'s country, or null if it has none
     */
    fun currencyForLocale(locale: Locale): Currency? = PlatformCurrencies
        .currencyCodeForLocale(locale)
        ?.let(::Currency)

    private const val FALLBACK_CURRENCY_CODE = "USD"
}
