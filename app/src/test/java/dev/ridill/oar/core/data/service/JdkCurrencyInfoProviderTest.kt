package dev.ridill.oar.core.data.service

import com.google.common.truth.Truth.assertThat
import dev.ridill.oar.core.domain.model.Currency
import org.junit.After
import org.junit.Test
import java.util.Locale

/**
 * The JVM-only parts of [JdkCurrencyInfoProvider]: agreement with `java.util.Currency` and the
 * default locale. What every platform must do is in `CurrencyInfoProviderContractTest` in shared.
 */
class JdkCurrencyInfoProviderTest {

    private val provider = JdkCurrencyInfoProvider()
    private val originalLocale = Locale.getDefault()

    @After
    fun restoreLocale() {
        Locale.setDefault(originalLocale)
    }

    @Test
    fun metadata_matchesJdk() {
        val jdk = java.util.Currency.getInstance("EUR")
        val currency = Currency("EUR")
        assertThat(provider.symbol(currency)).isEqualTo(jdk.symbol)
        assertThat(provider.displayName(currency)).isEqualTo(jdk.displayName)
        assertThat(provider.defaultFractionDigits(currency)).isEqualTo(jdk.defaultFractionDigits)
    }

    @Test
    fun deviceCurrency_followsDefaultLocale() {
        Locale.setDefault(Locale.JAPAN)
        assertThat(provider.deviceCurrency).isEqualTo(Currency("JPY"))

        Locale.setDefault(Locale.US)
        assertThat(provider.deviceCurrency).isEqualTo(Currency("USD"))
    }

    @Test
    fun deviceCurrency_withoutCountry_isFallback() {
        Locale.setDefault(Locale.ENGLISH)
        assertThat(provider.deviceCurrency).isEqualTo(Currency.Fallback)
    }
}
