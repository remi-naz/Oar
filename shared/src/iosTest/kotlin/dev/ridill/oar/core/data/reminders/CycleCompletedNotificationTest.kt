package dev.ridill.oar.core.data.reminders

import dev.ridill.oar.budgetCycles.domain.model.BudgetCycleSummary
import dev.ridill.oar.core.data.notification.FakeLocalNotificationCenter
import dev.ridill.oar.core.data.notification.LocalNotificationScheduler
import dev.ridill.oar.core.data.notification.NotificationText
import dev.ridill.oar.core.data.service.PlatformFormatting
import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.folders.domain.model.AggregateType
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class CycleCompletedNotificationTest {

    private val formatter = PlatformFormatting.numberFormatter("en-US")

    @Test
    fun text_matchesAndroidsCycleCompletedNotification() = runTest {
        val summary = BudgetCycleSummary(
            aggregateAmount = 1250.5,
            aggregateType = AggregateType.AGG_DEBIT,
            currency = Currency("USD")
        )

        assertEquals(
            NotificationText(
                title = "Cycle Completed",
                body = "Your cycle was completed with an aggregate Agg. Debit of $1,250.5"
            ),
            cycleCompletedNotificationText(summary, formatter)
        )
    }

    @Test
    fun showNow_showsInOrderWithOtherChanges() = runTest {
        val center = FakeLocalNotificationCenter()
        val scheduler = LocalNotificationScheduler(center, backgroundScope)

        scheduler.cancel("a")
        scheduler.showNow(CYCLE_COMPLETED_NOTIFICATION_ID) { NotificationText("Title", "Body") }
        runCurrent()

        assertEquals(listOf("remove a", "show cycle_completed"), center.log)
        assertEquals(NotificationText("Title", "Body"), center.shown[CYCLE_COMPLETED_NOTIFICATION_ID])
    }
}
