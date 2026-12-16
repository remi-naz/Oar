package dev.ridill.oar.tags.domain.util

import dev.ridill.oar.core.data.service.PlatformFormatting
import dev.ridill.oar.util.assertThat
import kotlin.test.BeforeTest
import kotlin.test.Test

class TextNormalizerTest {

    private lateinit var textNormalizer: TextNormalizer

    @BeforeTest
    fun setUp() {
        textNormalizer = TextNormalizer(PlatformFormatting.unicodeNormalizer())
    }

    @Test
    fun normalize_lowercasesAndTrims() {
        assertThat(textNormalizer.normalize("  Food Out  ")).isEqualTo("food out")
    }

    @Test
    fun normalize_stripsDiacritics() {
        assertThat(textNormalizer.normalize("café")).isEqualTo("cafe")
    }

    @Test
    fun tokenize_splitsOnNonWordChars() {
        assertThat(textNormalizer.tokenize("Food Put!")).containsExactly("food", "put").inOrder()
    }

    @Test
    fun tokenize_ofBlank_returnsEmptyList() {
        assertThat(textNormalizer.tokenize("   ")).isEmpty()
    }

    @Test
    fun tokenizeNormalized_splitsAlreadyNormalizedText_sameAsTokenize() {
        val normalized = textNormalizer.normalize("Food Put!")
        assertThat(textNormalizer.tokenizeNormalized(normalized))
            .isEqualTo(textNormalizer.tokenize("Food Put!"))
    }
}
