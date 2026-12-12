package dev.ridill.oar.core.domain.service

import dev.ridill.oar.core.domain.model.Currency

/**
 * Platform currency data. [Currency] only holds an ISO 4217 code; everything that depends on the
 * platform's currency tables or the device locale comes from here.
 */
interface CurrencyInfoProvider {

    /** Currency of the device's region, or [Currency.Fallback] if the region has none */
    val deviceCurrency: Currency

    fun isSupported(currencyCode: String): Boolean

    /** Symbol in the device locale. Eg. $ for USD in en-US */
    fun symbol(currency: Currency): String

    /** Name in the device locale. Eg. US Dollar */
    fun displayName(currency: Currency): String

    /** Eg. 2 for USD, 0 for JPY, 3 for KWD */
    fun defaultFractionDigits(currency: Currency): Int

    /** Currencies used by the platform's known locales, without duplicates */
    fun localeCurrencies(): List<Currency>
}
