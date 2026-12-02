package dev.ridill.oar.core.domain.model

/**
 * Platform-independent currency identified by its ISO 4217 [currencyCode].
 *
 * Replaces `java.util.Currency` across the app. Anything that needs platform data
 * ([symbol], [displayName], [defaultFractionDigits]) goes through [PlatformCurrencies].
 */
data class Currency(val currencyCode: String) {

    init {
        require(PlatformCurrencies.isSupported(currencyCode)) { "Unsupported currency code: $currencyCode" }
    }

    val symbol: String
        get() = PlatformCurrencies.symbol(currencyCode)

    val displayName: String
        get() = PlatformCurrencies.displayName(currencyCode)

    val defaultFractionDigits: Int
        get() = PlatformCurrencies.defaultFractionDigits(currencyCode)

    override fun toString(): String = currencyCode

    companion object {
        /**
         * @throws IllegalArgumentException if [currencyCode] is not a supported ISO 4217 code
         */
        fun getInstance(currencyCode: String): Currency = Currency(currencyCode)
    }
}
