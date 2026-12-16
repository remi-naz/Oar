package dev.ridill.oar.core.data.service

import dev.ridill.oar.core.domain.model.Currency
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Currency data every platform's [dev.ridill.oar.core.domain.service.CurrencyInfoProvider] must give. */
class CurrencyInfoProviderContractTest {

    private val provider = PlatformFormatting.currencyInfoProvider()

    @Test
    fun defaultFractionDigits_followsCurrency() {
        assertEquals(0, provider.defaultFractionDigits(Currency("JPY")))
        assertEquals(2, provider.defaultFractionDigits(Currency("USD")))
        assertEquals(2, provider.defaultFractionDigits(Currency("EUR")))
        assertEquals(2, provider.defaultFractionDigits(Currency("INR")))
        assertEquals(3, provider.defaultFractionDigits(Currency("KWD")))
        assertEquals(3, provider.defaultFractionDigits(Currency("BHD")))
    }

    @Test
    fun isSupported_checksPlatformTables() {
        assertTrue(provider.isSupported("INR"))
        assertFalse(provider.isSupported("ABC"))
    }

    @Test
    fun localeCurrencies_areDistinctAndIncludeCommonOnes() {
        val currencies = provider.localeCurrencies()
        assertEquals(currencies.size, currencies.toSet().size)
        assertTrue(currencies.containsAll(listOf(Currency("USD"), Currency("EUR"), Currency("INR"))))
    }
}
