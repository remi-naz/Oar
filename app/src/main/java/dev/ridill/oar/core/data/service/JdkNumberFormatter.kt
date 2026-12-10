package dev.ridill.oar.core.data.service

import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.service.CurrencyInfoProvider
import dev.ridill.oar.core.domain.service.NumberFormatter
import dev.ridill.oar.core.domain.util.Empty
import dev.ridill.oar.core.domain.util.tryOrNull
import java.text.NumberFormat
import java.util.Locale

/**
 * [NumberFormatter] backed by `java.text.NumberFormat`, for Android and the JVM.
 * @param locale read on every call so a change to the device locale is picked up
 */
class JdkNumberFormatter(
    private val currencyInfo: CurrencyInfoProvider,
    private val locale: () -> Locale = { Locale.getDefault() }
) : NumberFormatter {

    override fun currency(
        amount: Number,
        currency: Currency,
        maxFractionDigits: Int?,
        minFractionDigits: Int
    ): String = NumberFormat.getCurrencyInstance(locale())
        .apply {
            maximumFractionDigits = maxFractionDigits
                ?: currencyInfo.defaultFractionDigits(currency)
            minimumFractionDigits = minFractionDigits
            setCurrency(JdkCurrencyInfoProvider.jdkCurrency(currency))
        }
        .format(amount)

    override fun number(
        value: Number,
        maxFractionDigits: Int,
        minFractionDigits: Int,
        isGroupingUsed: Boolean
    ): String = NumberFormat.getNumberInstance(locale())
        .apply {
            maximumFractionDigits = maxFractionDigits
            minimumFractionDigits = minFractionDigits
            this.isGroupingUsed = isGroupingUsed
        }
        .format(value)

    override fun percent(
        value: Number,
        maxFractionDigits: Int,
        minFractionDigits: Int,
        isGroupingUsed: Boolean
    ): String = NumberFormat.getPercentInstance(locale())
        .apply {
            maximumFractionDigits = maxFractionDigits
            minimumFractionDigits = minFractionDigits
            this.isGroupingUsed = isGroupingUsed
        }
        .format(value)

    override fun parseNumber(value: String): Double? = tryOrNull {
        NumberFormat.getNumberInstance(locale())
            .parse(value.replace(NUMBER_PARSE_CLEANER_REGEX, String.Empty))
            ?.toDouble()
    }
}

private val NUMBER_PARSE_CLEANER_REGEX = "[^\\d.,]".toRegex()
