package dev.ridill.oar.core.data.service

import kotlin.test.Test
import kotlin.test.assertEquals

/** Canonical decomposition every platform's [dev.ridill.oar.core.domain.service.UnicodeNormalizer] must do. */
class UnicodeNormalizerContractTest {

    private val normalizer = PlatformFormatting.unicodeNormalizer()

    @Test
    fun decompose_splitsAccentsFromLetters() {
        assertEquals("Café", normalizer.decompose("Café"))
        assertEquals("ñ", normalizer.decompose("ñ"))
    }

    @Test
    fun decompose_keepsPlainText() {
        assertEquals("Groceries 2026", normalizer.decompose("Groceries 2026"))
    }

    @Test
    fun decompose_isCanonicalNotCompatibility() {
        // NFD leaves compatibility characters such as ligatures alone
        assertEquals("ﬁ", normalizer.decompose("ﬁ"))
    }
}
