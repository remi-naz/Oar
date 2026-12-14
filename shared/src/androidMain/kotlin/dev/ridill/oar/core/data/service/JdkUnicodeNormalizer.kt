package dev.ridill.oar.core.data.service

import dev.ridill.oar.core.domain.service.UnicodeNormalizer
import java.text.Normalizer

/** [UnicodeNormalizer] backed by `java.text.Normalizer`, for Android and the JVM. */
class JdkUnicodeNormalizer : UnicodeNormalizer {
    override fun decompose(text: String): String = Normalizer.normalize(text, Normalizer.Form.NFD)
}
