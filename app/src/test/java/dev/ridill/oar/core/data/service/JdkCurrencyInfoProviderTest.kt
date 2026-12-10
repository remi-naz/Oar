package dev.ridill.oar.core.data.service

import com.google.common.truth.Truth.assertThat
import dev.ridill.oar.core.domain.model.Currency
import org.junit.After
import org.junit.Test
import java.util.Locale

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
    fun defaultFractionDigits_followsCurrency() {
        assertThat(provider.defaultFractionDigits(Currency("JPY"))).isEqualTo(0)
        assertThat(provider.defaultFractionDigits(Currency("USD"))).isEqualTo(2)
        assertThat(provider.defaultFractionDigits(Currency("KWD"))).isEqualTo(3)
    }

    @Test
    fun isSupported_checksPlatformTables() {
        assertThat(provider.isSupported("INR")).isTrue()
        assertThat(provider.isSupported("ABC")).isFalse()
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

    @Test
    fun localeCurrencies_areDistinctAndIncludeCommonOnes() {
        val currencies = provider.localeCurrencies()
        assertThat(currencies).containsNoDuplicates()
        assertThat(currencies).containsAtLeast(Currency("USD"), Currency("EUR"), Currency("INR"))
    }
}
