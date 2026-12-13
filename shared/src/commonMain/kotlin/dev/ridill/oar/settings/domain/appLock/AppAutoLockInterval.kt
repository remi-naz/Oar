package dev.ridill.oar.settings.domain.appLock

import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

enum class AppAutoLockInterval(val duration: Duration) {
    IMMEDIATELY(duration = Duration.ZERO),
    FIVE_SECONDS(duration = 5.seconds),
    THIRTY_SECONDS(duration = 30.seconds),
    ONE_MINUTE(duration = 1.minutes);

    companion object {
        val Default = ONE_MINUTE

        /**
         * Resolves a stored name, falling back to [Default] for names that no longer exist
         * (e.g. the removed 5 and 10 minute options).
         */
        fun fromName(name: String?): AppAutoLockInterval =
            entries.firstOrNull { it.name == name } ?: Default
    }
}
