package dev.ridill.oar.core.data.service

import dev.ridill.oar.core.domain.model.Currency
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * Number and currency text every platform's [dev.ridill.oar.core.domain.service.NumberFormatter]
 * must produce, so the formatters cannot silently change what users see.
 */
class NumberFormatterContractTest {

    private fun formatter(localeTag: String) = PlatformFormatting.numberFormatter(localeTag)

    private fun format(amount: Number, code: String, localeTag: String): String =
        formatter(localeTag).currency(amount = amount, currency = Currency(code))

    @Test
    fun usd_inUsLocale() {
        assertEquals("$1,234.5", format(1234.5, "USD", "en-US"))
    }

    @Test
    fun inr_inIndianLocale() {
        // ICU groups by lakh and crore in en-IN; the desktop JDK groups by thousands
        assertEquals(
            expectedText(jdk = "₹1,234,567.89", ios = "₹12,34,567.89"),
            format(1234567.891, "INR", "en-IN")
        )
    }

    @Test
    fun eur_inGermanLocale() {
        assertEquals("1.234,5 €", format(1234.5, "EUR", "de-DE"))
    }

    @Test
    fun zeroFractionCurrency_hasNoDecimals() {
        assertEquals("¥1,234", format(1234, "JPY", "en-US"))
    }

    @Test
    fun threeFractionCurrency_formatsWithCodeAsSymbol() {
        // ICU puts a no-break space between a letter symbol and the digits
        assertEquals(
            expectedText(jdk = "KWD1.5", ios = "KWD\u00A01.5"),
            format(1.5, "KWD", "en-US")
        )
    }

    @Test
    fun currency_roundsHalfEven() {
        assertEquals("$0.12", format(0.125, "USD", "en-US"))
        assertEquals("$0.14", format(0.135, "USD", "en-US"))
    }

    @Test
    fun currency_minFractionDigits_padsZeros() {
        val text = formatter("en-US").currency(5, Currency("USD"), minFractionDigits = 2)
        assertEquals("$5.00", text)
    }

    @Test
    fun currency_maxFractionDigits_overridesCurrencyDefault() {
        val text = formatter("en-US").currency(1234.567, Currency("USD"), maxFractionDigits = 0)
        assertEquals("$1,235", text)
    }

    @Test
    fun formattedCurrency_parsesBack() {
        val formatter = formatter("en-IN")
        val text = formatter.currency(2000.0, Currency("INR"))
        assertEquals(2000.0, formatter.parseNumber(text))
    }

    @Test
    fun parseNumber_followsLocaleSeparators() {
        assertEquals(1234.5, formatter("en-US").parseNumber("1,234.5"))
        assertEquals(1234.5, formatter("de-DE").parseNumber("1.234,5"))
        assertNull(formatter("en-US").parseNumber("abc"))
        assertNull(formatter("en-US").parseNumber(""))
    }

    @Test
    fun parseNumber_stopsWhereTheNumberEnds() {
        assertEquals(12.5, formatter("en-US").parseNumber("12.5.3"))
        assertEquals(0.5, formatter("en-US").parseNumber(".5"))
        assertEquals(1234.0, formatter("en-US").parseNumber("$1,234"))
    }

    @Test
    fun number_andPercent_inUsLocale() {
        assertEquals("1,234.57", formatter("en-US").number(1234.567))
        assertEquals("1234.5", formatter("en-US").number(1234.5, isGroupingUsed = false))
        assertEquals("12.5%", formatter("en-US").percent(0.125))
    }

    @Test
    fun number_longValue_isExact() {
        assertEquals("9,007,199,254,740,993", formatter("en-US").number(9_007_199_254_740_993L))
    }
}
