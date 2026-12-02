package dev.ridill.oar.core.domain.model

import java.util.Locale

/**
 * Platform seam for currency data. This is the only place that touches `java.util.Currency`;
 * it becomes an `expect`/`actual` pair (JVM/Android backed by the JDK, iOS by `NSLocale`)
 * once the project is converted to Kotlin Multiplatform.
 */
internal object PlatformCurrencies {

    fun isSupported(currencyCode: String): Boolean = try {
        java.util.Currency.getInstance(currencyCode)
        true
    } catch (_: IllegalArgumentException) {
        false
    }

    fun symbol(currencyCode: String): String = jdkCurrency(currencyCode).symbol

    fun displayName(currencyCode: String): String = jdkCurrency(currencyCode).displayName

    fun defaultFractionDigits(currencyCode: String): Int =
        jdkCurrency(currencyCode).defaultFractionDigits

    /** @return the currency code used in [locale]'s country, or null if it has none */
    fun currencyCodeForLocale(locale: Locale): String? = try {
        java.util.Currency.getInstance(locale)?.currencyCode
    } catch (_: IllegalArgumentException) {
        null
    }

    /** For platform formatters that need the JDK type, such as `NumberFormat` */
    fun jdkCurrency(currencyCode: String): java.util.Currency =
        java.util.Currency.getInstance(currencyCode)
}
