package dev.ridill.oar.core.data.service

import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.service.CurrencyInfoProvider
import dev.ridill.oar.core.domain.service.NumberFormatter
import dev.ridill.oar.core.domain.util.Empty
import platform.Foundation.NSDecimalNumber
import platform.Foundation.NSLocale
import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterCurrencyStyle
import platform.Foundation.NSNumberFormatterDecimalStyle
import platform.Foundation.NSNumberFormatterPercentStyle
import platform.Foundation.NSNumberFormatterStyle
import platform.Foundation.autoupdatingCurrentLocale

/**
 * [NumberFormatter] backed by `NSNumberFormatter`, for iOS. Rounds half-even, as the JDK does.
 * @param deviceLocale read on every call so a change to the device locale is picked up
 */
internal class IosNumberFormatter(
    private val currencyInfo: CurrencyInfoProvider,
    private val deviceLocale: () -> NSLocale = { NSLocale.autoupdatingCurrentLocale }
) : NumberFormatter {

    override fun currency(
        amount: Number,
        currency: Currency,
        maxFractionDigits: Int?,
        minFractionDigits: Int
    ): String = formatter(
        style = NSNumberFormatterCurrencyStyle,
        maxFractionDigits = maxFractionDigits ?: currencyInfo.defaultFractionDigits(currency),
        minFractionDigits = minFractionDigits,
        isGroupingUsed = true,
        currencyCode = currency.currencyCode
    ).format(amount)

    override fun number(
        value: Number,
        maxFractionDigits: Int,
        minFractionDigits: Int,
        isGroupingUsed: Boolean
    ): String = formatter(
        style = NSNumberFormatterDecimalStyle,
        maxFractionDigits = maxFractionDigits,
        minFractionDigits = minFractionDigits,
        isGroupingUsed = isGroupingUsed
    ).format(value)

    override fun percent(
        value: Number,
        maxFractionDigits: Int,
        minFractionDigits: Int,
        isGroupingUsed: Boolean
    ): String = formatter(
        style = NSNumberFormatterPercentStyle,
        maxFractionDigits = maxFractionDigits,
        minFractionDigits = minFractionDigits,
        isGroupingUsed = isGroupingUsed
    ).format(value)

    /**
     * Reads digits and the locale's separators like the JDK's `DecimalFormat.parse`: grouping
     * separators are skipped before the decimal separator, and parsing stops at the first
     * character that can't continue the number.
     */
    override fun parseNumber(value: String): Double? {
        val symbols = NSNumberFormatter().apply {
            locale = deviceLocale()
            numberStyle = NSNumberFormatterDecimalStyle
        }
        return parseLocalizedNumber(
            text = value.filter { it in '0'..'9' || it == '.' || it == ',' },
            decimalSeparator = symbols.decimalSeparator.singleOrNull() ?: '.',
            groupingSeparator = symbols.groupingSeparator.singleOrNull()
        )
    }

    private fun formatter(
        style: NSNumberFormatterStyle,
        maxFractionDigits: Int,
        minFractionDigits: Int,
        isGroupingUsed: Boolean,
        currencyCode: String? = null
    ): NSNumberFormatter = NSNumberFormatter().apply {
        locale = deviceLocale()
        numberStyle = style
        // Set the code first: it resets the fraction digits to the currency's own
        currencyCode?.let { this.currencyCode = it }
        // Same outcome as the JDK's setMaximum- then setMinimumFractionDigits
        val min = minFractionDigits.coerceAtLeast(0)
        val max = maxFractionDigits.coerceAtLeast(0).coerceAtLeast(min)
        maximumFractionDigits = max.toULong()
        minimumFractionDigits = min.toULong()
        usesGroupingSeparator = isGroupingUsed
    }

    private fun NSNumberFormatter.format(value: Number): String =
        stringFromNumber(value.toNSNumber()) ?: String.Empty

    // Whole numbers go through NSDecimalNumber, which keeps every digit of a Long as the JDK does
    private fun Number.toNSNumber(): NSNumber = when (this) {
        is Byte, is Short, is Int, is Long -> NSDecimalNumber(string = toLong().toString())
        else -> NSNumber(double = toDouble())
    }
}

/** The parsing step of [IosNumberFormatter.parseNumber], apart so tests can call it. */
internal fun parseLocalizedNumber(
    text: String,
    decimalSeparator: Char,
    groupingSeparator: Char?
): Double? {
    val normalized = StringBuilder()
    var hasDigits = false
    var inFraction = false
    for (char in text) {
        when {
            char in '0'..'9' -> {
                normalized.append(char)
                hasDigits = true
            }

            char == decimalSeparator && !inFraction -> {
                normalized.append('.')
                inFraction = true
            }

            char == groupingSeparator && !inFraction -> Unit
            else -> break
        }
    }
    return if (hasDigits) normalized.toString().toDoubleOrNull() else null
}
