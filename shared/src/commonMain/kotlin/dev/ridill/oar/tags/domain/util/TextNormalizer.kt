package dev.ridill.oar.tags.domain.util

import dev.ridill.oar.core.domain.service.UnicodeNormalizer

class TextNormalizer(
    private val unicodeNormalizer: UnicodeNormalizer
) {
    private val combiningMarksRegex = Regex("\\p{Mn}+")
    private val tokenSplitRegex = Regex("\\W+")

    fun normalize(text: String): String = unicodeNormalizer.decompose(text)
        .replace(combiningMarksRegex, "")
        .lowercase()
        .trim()

    fun tokenize(text: String): List<String> = tokenizeNormalized(normalize(text))

    /** Splits text that's already been through [normalize] - skips re-normalizing it. */
    fun tokenizeNormalized(normalizedText: String): List<String> = normalizedText
        .split(tokenSplitRegex)
        .filter { it.isNotBlank() }
}
