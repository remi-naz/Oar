package dev.ridill.oar.core.data.crashlytics

import com.google.firebase.Firebase
import com.google.firebase.crashlytics.crashlytics
import dev.ridill.oar.core.domain.crashlytics.CrashlyticsManager

internal class FirebaseCrashlyticsManager : CrashlyticsManager {
    private val crashlytics = Firebase.crashlytics

    override fun recordError(t: Throwable) {
        crashlytics.recordException(t)
    }
}