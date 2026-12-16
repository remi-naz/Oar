package dev.ridill.oar.schedules.data.scheduleReminder

import dev.ridill.oar.core.data.notification.FakeLocalNotificationCenter
import dev.ridill.oar.core.data.notification.LocalNotificationScheduler
import dev.ridill.oar.core.data.notification.NotificationText
import dev.ridill.oar.core.domain.model.FundMovement
import dev.ridill.oar.schedules.domain.model.Schedule
import dev.ridill.oar.schedules.domain.model.ScheduleRepetition
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class IosScheduleReminderTest {

    private val due = LocalDateTime(2026, 7, 1, 9, 0)
    private val schedule = Schedule(
        id = 7,
        amount = 1250.5,
        note = "Rent",
        currencyCode = "USD",
        type = FundMovement.OUT,
        tagId = null,
        folderId = null,
        repetition = ScheduleRepetition.MONTHLY,
        nextPaymentTimestamp = due,
        lastPaymentTimestamp = null,
        originalDueDate = due
    )

    @Test
    fun setReminder_notifiesAtTheNextPaymentWithAndroidsText() = runTest {
        val center = FakeLocalNotificationCenter()
        IosScheduleReminder(LocalNotificationScheduler(center, backgroundScope)).setReminder(schedule)
        runCurrent()

        assertEquals(
            FakeLocalNotificationCenter.Pending(
                due,
                NotificationText("Schedule Reminder", "You have a payment of 1250.5 due today")
            ),
            center.pending["schedule_reminder_7"]
        )
    }

    @Test
    fun noNextPayment_setsNothing() = runTest {
        val center = FakeLocalNotificationCenter()
        IosScheduleReminder(LocalNotificationScheduler(center, backgroundScope))
            .setReminder(schedule.copy(nextPaymentTimestamp = null))
        runCurrent()

        assertTrue(center.log.isEmpty())
    }

    @Test
    fun cancel_removesTheNotification() = runTest {
        val center = FakeLocalNotificationCenter()
        val reminder = IosScheduleReminder(LocalNotificationScheduler(center, backgroundScope))
        reminder.setReminder(schedule)
        reminder.cancel(schedule.id)
        runCurrent()

        assertTrue(center.pending.isEmpty())
    }
}
