package dev.ridill.oar.core.data.crashlytics

import dev.ridill.oar.core.data.firebase.IosFirebase
import dev.ridill.oar.core.domain.crashlytics.CrashlyticsManager

/**
 * [CrashlyticsManager] backed by Firebase Crashlytics through the host app. Records a non-fatal
 * error, as `FirebaseCrashlyticsManager` does on Android.
 */
internal class IosFirebaseCrashlyticsManager(
    private val firebase: IosFirebase
) : CrashlyticsManager {
    override fun recordError(t: Throwable) {
        val report = crashReportOf(t)
        firebase.recordError(report.name, report.reason, report.stackTrace)
    }
}

internal data class CrashReport(
    val name: String,
    val reason: String,
    val stackTrace: List<String>
)

/**
 * The parts of [t] Crashlytics shows: its class, its message and its stack, with the stacks of
 * its causes after their "Caused by" lines, as Android's reports show them.
 */
internal fun crashReportOf(t: Throwable): CrashReport = CrashReport(
    name = t::class.qualifiedName ?: t::class.simpleName ?: "Throwable",
    reason = t.message.orEmpty(),
    stackTrace = t.stackTraceToString()
        .lines()
        .drop(1)
        .map { it.trim() }
        .filter { it.isNotEmpty() }
)
