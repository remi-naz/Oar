package dev.ridill.oar.core.data.crashlytics

import dev.ridill.oar.core.domain.crashlytics.CrashlyticsManager
import dev.ridill.oar.core.domain.util.logE

/**
 * [CrashlyticsManager] that only logs. Firebase Crashlytics on iOS needs the host app and its
 * Firebase setup, so errors are not reported anywhere yet.
 */
internal class LoggingCrashlyticsManager : CrashlyticsManager {
    override fun recordError(t: Throwable) = logE(t, TAG) { "Recorded error" }

    private companion object {
        const val TAG = "LoggingCrashlyticsManager"
    }
}
