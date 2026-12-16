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

    // Characterization of accented and non-Latin names (#361). These run on the JVM
    // (java.text.Normalizer) and on iOS (NSString), so a platform that normalizes
    // differently fails here instead of changing tag search results.

    @Test
    fun normalize_stripsStackedAndUppercaseDiacritics() {
        assertThat(textNormalizer.normalize("Crème Brûlée")).isEqualTo("creme brulee")
        assertThat(textNormalizer.normalize("ÉCOLE")).isEqualTo("ecole")
        assertThat(textNormalizer.normalize("Jalapeño")).isEqualTo("jalapeno")
        assertThat(textNormalizer.normalize("Müller")).isEqualTo("muller")
        assertThat(textNormalizer.normalize("Phở")).isEqualTo("pho")
        assertThat(textNormalizer.normalize("Łódź")).isEqualTo("łodz")
    }

    @Test
    fun normalize_treatsPrecomposedAndDecomposedInputAlike() {
        assertThat(textNormalizer.normalize("cafe\u0301")).isEqualTo(textNormalizer.normalize("caf\u00e9"))
    }

    @Test
    fun normalize_keepsLettersWithoutCanonicalDecomposition() {
        assertThat(textNormalizer.normalize("Søren")).isEqualTo("søren")
        assertThat(textNormalizer.normalize("Straße")).isEqualTo("straße")
        assertThat(textNormalizer.normalize("Œuvre")).isEqualTo("œuvre")
    }

    @Test
    fun normalize_stripsDiacriticsFromNonLatinScripts() {
        assertThat(textNormalizer.normalize("Ελλάδα")).isEqualTo("ελλαδα")
        assertThat(textNormalizer.normalize("食費")).isEqualTo("食費")
    }

    @Test
    fun tokenize_splitsAccentedNamesOnPunctuation() {
        assertThat(textNormalizer.tokenize("Café-Crème")).containsExactly("cafe", "creme").inOrder()
    }

    @Test
    fun tokenize_splitsOnNonAsciiLettersLeftAfterNormalizing() {
        // \W is ASCII-only, so letters with no decomposition split a token. Recorded as is.
        assertThat(textNormalizer.tokenize("Søren")).containsExactly("s", "ren").inOrder()
        assertThat(textNormalizer.tokenize("食費")).isEmpty()
    }
}
