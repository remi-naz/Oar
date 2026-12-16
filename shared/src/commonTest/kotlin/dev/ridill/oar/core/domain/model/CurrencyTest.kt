package dev.ridill.oar.core.domain.model

import dev.ridill.oar.util.assertThat
import kotlin.test.Test
import kotlin.test.assertFailsWith

class CurrencyTest {

    @Test
    fun validCode_createsCurrency() {
        assertThat(Currency("INR").currencyCode).isEqualTo("INR")
    }

    @Test
    fun malformedCode_throws() {
        assertFailsWith<IllegalArgumentException> { Currency("XXZ9") }
        assertFailsWith<IllegalArgumentException> { Currency("inr") }
        assertFailsWith<IllegalArgumentException> { Currency("") }
    }

    @Test
    fun sameCode_isEqual() {
        assertThat(Currency("USD")).isEqualTo(Currency("USD"))
        assertThat(Currency("USD").hashCode()).isEqualTo(Currency("USD").hashCode())
    }

    @Test
    fun toString_isCode() {
        assertThat(Currency("EUR").toString()).isEqualTo("EUR")
        assertThat("${Currency("EUR")}").isEqualTo("EUR")
    }
}
