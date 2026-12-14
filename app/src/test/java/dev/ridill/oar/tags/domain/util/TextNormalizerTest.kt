package dev.ridill.oar.tags.domain.util

import com.google.common.truth.Truth.assertThat
import dev.ridill.oar.core.data.service.JdkUnicodeNormalizer
import org.junit.Before
import org.junit.Test

class TextNormalizerTest {

    private lateinit var textNormalizer: TextNormalizer

    @Before
    fun setUp() {
        textNormalizer = TextNormalizer(JdkUnicodeNormalizer())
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
