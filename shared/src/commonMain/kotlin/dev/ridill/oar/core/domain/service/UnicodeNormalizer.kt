package dev.ridill.oar.core.domain.service

/** Unicode normalization, which has no common Kotlin API. */
interface UnicodeNormalizer {
    /** Canonical decomposition (NFD): splits accented letters into base letter + combining mark. */
    fun decompose(text: String): String
}
