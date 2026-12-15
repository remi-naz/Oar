package dev.ridill.oar.core.data.service

import dev.ridill.oar.core.domain.model.Currency
import kotlin.test.Test
import kotlin.test.assertEquals

/** The locale-dependent parts of [IosCurrencyInfoProvider], which the contract can't pin. */
class IosCurrencyInfoProviderTest {

    private fun provider(localeTag: String) =
        IosCurrencyInfoProvider { PlatformFormatting.nsLocale(localeTag) }

    @Test
    fun deviceCurrency_followsLocale() {
        assertEquals(Currency("JPY"), provider("ja-JP").deviceCurrency)
        assertEquals(Currency("USD"), provider("en-US").deviceCurrency)
        assertEquals(Currency("INR"), provider("en-IN").deviceCurrency)
    }

    @Test
    fun deviceCurrency_withoutRegion_isFallback() {
        assertEquals(Currency.Fallback, provider("en").deviceCurrency)
    }

    @Test
    fun symbolAndName_followLocale() {
        val usd = Currency("USD")
        assertEquals("$", provider("en-US").symbol(usd))
        assertEquals("US Dollar", provider("en-US").displayName(usd))
        assertEquals("€", provider("de-DE").symbol(Currency("EUR")))
    }
}
