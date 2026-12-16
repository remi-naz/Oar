package dev.ridill.oar.core.data.service

import dev.ridill.oar.core.domain.service.UnicodeNormalizer
import platform.Foundation.NSString
import platform.Foundation.decomposedStringWithCanonicalMapping

/** [UnicodeNormalizer] backed by `NSString`, for iOS. */
internal class IosUnicodeNormalizer : UnicodeNormalizer {
    @Suppress("CAST_NEVER_SUCCEEDS")
    override fun decompose(text: String): String =
        (text as NSString).decomposedStringWithCanonicalMapping
}
