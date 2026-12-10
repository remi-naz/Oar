package dev.ridill.oar.core.domain.model

/**
 * Platform-independent currency identified by its ISO 4217 [currencyCode].
 *
 * Symbols, names and fraction digits come from
 * [dev.ridill.oar.core.domain.service.CurrencyInfoProvider], which also checks whether the
 * platform supports a code.
 */
data class Currency(val currencyCode: String) {

    init {
        require(currencyCode.length == 3 && currencyCode.all { it in 'A'..'Z' }) {
            "Not an ISO 4217 currency code: $currencyCode"
        }
    }

    override fun toString(): String = currencyCode

    companion object {
        /** Used when the device region has no currency */
        val Fallback = Currency("USD")
    }
}
