package dev.ridill.oar.core.domain.service

import dev.ridill.oar.core.domain.model.Currency

/** Locale-aware number and currency text, in the device locale. */
interface NumberFormatter {

    /**
     * Eg. $1,234.5 for USD in en-US.
     * @param maxFractionDigits defaults to the currency's own, such as 0 for JPY
     */
    fun currency(
        amount: Number,
        currency: Currency,
        maxFractionDigits: Int? = null,
        minFractionDigits: Int = DEFAULT_MIN_FRACTION_DIGITS
    ): String

    /** Eg. 1,234.5 in en-US */
    fun number(
        value: Number,
        maxFractionDigits: Int = DEFAULT_MAX_FRACTION_DIGITS,
        minFractionDigits: Int = DEFAULT_MIN_FRACTION_DIGITS,
        isGroupingUsed: Boolean = true
    ): String

    /** Eg. 12.5% for 0.125 in en-US */
    fun percent(
        value: Number,
        maxFractionDigits: Int = DEFAULT_MAX_FRACTION_DIGITS,
        minFractionDigits: Int = DEFAULT_MIN_FRACTION_DIGITS,
        isGroupingUsed: Boolean = true
    ): String

    /** Reads a number typed in the device locale, ignoring anything but digits and separators */
    fun parseNumber(value: String): Double?

    companion object {
        const val DEFAULT_MAX_FRACTION_DIGITS = 2
        const val DEFAULT_MIN_FRACTION_DIGITS = 0
    }
}
