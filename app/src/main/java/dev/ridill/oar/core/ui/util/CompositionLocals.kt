package dev.ridill.oar.core.ui.util

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import dev.ridill.oar.core.data.service.JdkCurrencyInfoProvider
import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.service.CurrencyInfoProvider

val LocalCurrencyPreference = compositionLocalOf { Currency.Fallback }

/**
 * Provided from Koin by OarActivity. The default only serves previews, which run without Koin.
 */
val LocalCurrencyInfoProvider = staticCompositionLocalOf<CurrencyInfoProvider> {
    JdkCurrencyInfoProvider()
}
