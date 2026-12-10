package dev.ridill.oar.core.data.service

import com.google.common.truth.Truth.assertThat
import dev.ridill.oar.core.domain.model.Currency
import org.junit.Test
import java.util.Locale

/**
 * Characterization of currency output (JVM formatting) so the Currency abstraction cannot change what users see.
 */
class JdkNumberFormatterTest {

    private fun formatter(locale: Locale) = JdkNumberFormatter(JdkCurrencyInfoProvider()) { locale }

    private fun format(amount: Number, code: String, locale: Locale): String =
        formatter(locale).currency(amount = amount, currency = Currency(code))

    @Test
    fun usd_inUsLocale() {
        assertThat(format(1234.5, "USD", Locale.US)).isEqualTo("$1,234.5")
    }

    @Test
    fun inr_inIndianLocale() {
        assertThat(format(1234567.891, "INR", Locale.forLanguageTag("en-IN")))
            .isEqualTo("₹1,234,567.89")
    }

    @Test
    fun eur_inGermanLocale() {
        assertThat(format(1234.5, "EUR", Locale.GERMANY)).isEqualTo("1.234,5\u00A0€")
    }

    @Test
    fun zeroFractionCurrency_hasNoDecimals() {
        assertThat(format(1234, "JPY", Locale.US)).isEqualTo("¥1,234")
    }

    @Test
    fun threeFractionCurrency_formatsWithCodeAsSymbol() {
        assertThat(format(1.5, "KWD", Locale.US)).isEqualTo("KWD1.5")
    }


    @Test
    fun formattedCurrency_parsesBack() {
        val formatter = formatter(Locale.forLanguageTag("en-IN"))
        val text = formatter.currency(2000.0, Currency("INR"))
        assertThat(formatter.parseNumber(text)).isEqualTo(2000.0)
    }

    @Test
    fun parseNumber_followsLocaleSeparators() {
        assertThat(formatter(Locale.US).parseNumber("1,234.5")).isEqualTo(1234.5)
        assertThat(formatter(Locale.GERMANY).parseNumber("1.234,5")).isEqualTo(1234.5)
        assertThat(formatter(Locale.US).parseNumber("abc")).isNull()
    }

    @Test
    fun number_andPercent_inUsLocale() {
        assertThat(formatter(Locale.US).number(1234.567)).isEqualTo("1,234.57")
        assertThat(formatter(Locale.US).number(1234.5, isGroupingUsed = false)).isEqualTo("1234.5")
        assertThat(formatter(Locale.US).percent(0.125)).isEqualTo("12.5%")
    }
}
