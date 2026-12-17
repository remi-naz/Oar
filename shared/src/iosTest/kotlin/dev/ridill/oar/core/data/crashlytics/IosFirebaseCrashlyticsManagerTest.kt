package dev.ridill.oar.core.data.crashlytics

import dev.ridill.oar.core.data.firebase.FakeIosFirebase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class IosFirebaseCrashlyticsManagerTest {

    @Test
    fun recordError_sendsClassMessageAndStack() {
        val firebase = FakeIosFirebase()

        IosFirebaseCrashlyticsManager(firebase).recordError(IllegalStateException("Cycle missing"))

        val (name, reason, stackTrace) = firebase.recordedErrors.single()
        assertEquals("kotlin.IllegalStateException", name)
        assertEquals("Cycle missing", reason)
        assertTrue(stackTrace.isNotEmpty())
        assertTrue(stackTrace.none { it.isBlank() })
    }

    @Test
    fun crashReport_keepsTheCauseAfterItsHeader() {
        val report = crashReportOf(
            RuntimeException("outer", IllegalArgumentException("inner"))
        )

        assertTrue(report.stackTrace.any { it.startsWith("Caused by: kotlin.IllegalArgumentException: inner") })
    }

    @Test
    fun crashReport_withoutMessage_hasEmptyReason() {
        assertEquals("", crashReportOf(RuntimeException()).reason)
    }
}
