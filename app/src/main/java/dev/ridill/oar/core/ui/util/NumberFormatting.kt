package dev.ridill.oar.core.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import dev.ridill.oar.core.data.service.JdkCurrencyInfoProvider
import dev.ridill.oar.core.data.service.JdkNumberFormatter
import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.service.NumberFormatter

/**
 * Provided from Koin by OarActivity. The default only serves previews, which run without Koin.
 */
val LocalNumberFormatter = staticCompositionLocalOf<NumberFormatter> {
    JdkNumberFormatter(JdkCurrencyInfoProvider())
}

/** [NumberFormatter.currency], defaulting to the app's currency preference */
@Composable
@ReadOnlyComposable
fun formatCurrency(
    amount: Number,
    currency: Currency = LocalCurrencyPreference.current,
    maxFractionDigits: Int? = null,
    minFractionDigits: Int = NumberFormatter.DEFAULT_MIN_FRACTION_DIGITS
): String = LocalNumberFormatter.current.currency(
    amount = amount,
    currency = currency,
    maxFractionDigits = maxFractionDigits,
    minFractionDigits = minFractionDigits
)

@Composable
@ReadOnlyComposable
fun formatNumber(
    value: Number,
    maxFractionDigits: Int = NumberFormatter.DEFAULT_MAX_FRACTION_DIGITS,
    minFractionDigits: Int = NumberFormatter.DEFAULT_MIN_FRACTION_DIGITS,
    isGroupingUsed: Boolean = true
): String = LocalNumberFormatter.current.number(
    value = value,
    maxFractionDigits = maxFractionDigits,
    minFractionDigits = minFractionDigits,
    isGroupingUsed = isGroupingUsed
)

@Composable
@ReadOnlyComposable
fun formatPercent(
    value: Number,
    maxFractionDigits: Int = NumberFormatter.DEFAULT_MAX_FRACTION_DIGITS,
    minFractionDigits: Int = NumberFormatter.DEFAULT_MIN_FRACTION_DIGITS,
    isGroupingUsed: Boolean = true
): String = LocalNumberFormatter.current.percent(
    value = value,
    maxFractionDigits = maxFractionDigits,
    minFractionDigits = minFractionDigits,
    isGroupingUsed = isGroupingUsed
)
