package dev.ridill.oar.core.ui.util

import com.google.common.truth.Truth.assertThat
import dev.ridill.oar.core.domain.util.LocaleUtil
import org.junit.Test
import java.util.Locale

/**
 * Characterization of currency output (JVM formatting) so the Currency abstraction cannot change what users see.
 */
class TextFormatCurrencyTest {

    private fun format(amount: Number, code: String, locale: Locale): String =
        TextFormat.currency(
            amount = amount,
            currency = LocaleUtil.currencyForCode(code),
            locale = locale
        )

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
    fun currencyMetadata_matchesJdk() {
        assertThat(LocaleUtil.currencyForCode("JPY").defaultFractionDigits).isEqualTo(0)
        assertThat(LocaleUtil.currencyForCode("USD").defaultFractionDigits).isEqualTo(2)
        assertThat(LocaleUtil.currencyForCode("KWD").defaultFractionDigits).isEqualTo(3)
        assertThat(LocaleUtil.currencyForCode("INR").currencyCode).isEqualTo("INR")
        assertThat(LocaleUtil.currencyForCode("INR").toString()).isEqualTo("INR")
    }
}
