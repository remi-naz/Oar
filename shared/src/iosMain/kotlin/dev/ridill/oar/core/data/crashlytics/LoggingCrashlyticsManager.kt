package dev.ridill.oar.core.data.crashlytics

import dev.ridill.oar.core.domain.crashlytics.CrashlyticsManager
import dev.ridill.oar.core.domain.util.logE

/**
 * [CrashlyticsManager] that only logs, used when the host app gives no Firebase, such as in a build
 * without `GoogleService-Info.plist`.
 */
internal class LoggingCrashlyticsManager : CrashlyticsManager {
    override fun recordError(t: Throwable) = logE(t, TAG) { "Recorded error" }

    private companion object {
        const val TAG = "LoggingCrashlyticsManager"
    }
}
