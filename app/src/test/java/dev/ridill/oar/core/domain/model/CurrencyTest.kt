package dev.ridill.oar.core.domain.model

import com.google.common.truth.Truth.assertThat
import dev.ridill.oar.core.domain.util.LocaleUtil
import org.junit.Assert.assertThrows
import org.junit.Test
import java.util.Locale

class CurrencyTest {

    @Test
    fun validCode_createsCurrency() {
        assertThat(Currency.getInstance("INR").currencyCode).isEqualTo("INR")
    }

    @Test
    fun invalidCode_throws() {
        assertThrows(IllegalArgumentException::class.java) { Currency.getInstance("XXZ9") }
        assertThrows(IllegalArgumentException::class.java) { Currency("inr") }
    }

    @Test
    fun sameCode_isEqual() {
        assertThat(Currency("USD")).isEqualTo(Currency.getInstance("USD"))
        assertThat(Currency("USD").hashCode()).isEqualTo(Currency("USD").hashCode())
    }

    @Test
    fun toString_isCode() {
        assertThat(Currency("EUR").toString()).isEqualTo("EUR")
        assertThat("${Currency("EUR")}").isEqualTo("EUR")
    }

    @Test
    fun metadata_matchesJdk() {
        val jdk = java.util.Currency.getInstance("EUR")
        val currency = Currency("EUR")
        assertThat(currency.symbol).isEqualTo(jdk.symbol)
        assertThat(currency.displayName).isEqualTo(jdk.displayName)
        assertThat(currency.defaultFractionDigits).isEqualTo(jdk.defaultFractionDigits)
    }

    @Test
    fun currencyForLocale_resolvesCountryCurrency() {
        assertThat(LocaleUtil.currencyForLocale(Locale.US)).isEqualTo(Currency("USD"))
        assertThat(LocaleUtil.currencyForLocale(Locale.JAPAN)).isEqualTo(Currency("JPY"))
    }

    @Test
    fun currencyForLocale_withoutCountry_isNull() {
        assertThat(LocaleUtil.currencyForLocale(Locale.ENGLISH)).isNull()
    }
}
