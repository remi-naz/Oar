package dev.ridill.oar.core.domain.model

import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test

class CurrencyTest {

    @Test
    fun validCode_createsCurrency() {
        assertThat(Currency("INR").currencyCode).isEqualTo("INR")
    }

    @Test
    fun malformedCode_throws() {
        assertThrows(IllegalArgumentException::class.java) { Currency("XXZ9") }
        assertThrows(IllegalArgumentException::class.java) { Currency("inr") }
        assertThrows(IllegalArgumentException::class.java) { Currency("") }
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
