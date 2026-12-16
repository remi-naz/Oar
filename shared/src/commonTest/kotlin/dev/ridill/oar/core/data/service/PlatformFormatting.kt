package dev.ridill.oar.core.data.service

import dev.ridill.oar.core.domain.service.CurrencyInfoProvider
import dev.ridill.oar.core.domain.service.DateFormatter
import dev.ridill.oar.core.domain.service.NumberFormatter
import dev.ridill.oar.core.domain.service.UnicodeNormalizer

/**
 * The platform's formatting services, for the contract tests. Locales are BCP 47 tags such as
 * "en-US".
 */
expect object PlatformFormatting {
    val platform: FormattingPlatform
    fun currencyInfoProvider(): CurrencyInfoProvider
    fun numberFormatter(localeTag: String): NumberFormatter
    fun dateFormatter(localeTag: String): DateFormatter
    fun unicodeNormalizer(): UnicodeNormalizer
}

enum class FormattingPlatform { Jdk, Ios }

/**
 * Expected text where the platform's locale data legitimately differs. [jdk] is the desktop JDK
 * the host tests run on; [ios] is iOS ICU. Every use is listed in the Phase 14 section of
 * KMP_MIGRATION_PLAN.md.
 */
fun expectedText(jdk: String, ios: String): String = when (PlatformFormatting.platform) {
    FormattingPlatform.Jdk -> jdk
    FormattingPlatform.Ios -> ios
}
