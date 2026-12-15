package dev.ridill.oar.core.data.notification

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LocalNotificationSchedulerTest {

    private val at = LocalDateTime(2026, 7, 1, 9, 0)

    @Test
    fun cancel_neverOvertakesTheAddBeforeIt() = runTest {
        val center = FakeLocalNotificationCenter()
        val scheduler = LocalNotificationScheduler(center, backgroundScope)
        val textReady = CompletableDeferred<NotificationText>()

        scheduler.schedule("a", at) { textReady.await() }
        scheduler.cancel("a")
        runCurrent()
        assertTrue(center.log.isEmpty())

        textReady.complete(NotificationText("Title", "Body"))
        runCurrent()
        assertEquals(listOf("add a", "remove a"), center.log)
        assertTrue(center.pending.isEmpty())
    }

    @Test
    fun failingText_doesNotStopLaterChanges() = runTest {
        val center = FakeLocalNotificationCenter()
        val scheduler = LocalNotificationScheduler(center, backgroundScope)

        scheduler.schedule("a", at) { error("No text") }
        scheduler.schedule("b", at) { NotificationText("Title", "Body") }
        runCurrent()

        assertEquals(listOf("add b"), center.log)
    }
}
