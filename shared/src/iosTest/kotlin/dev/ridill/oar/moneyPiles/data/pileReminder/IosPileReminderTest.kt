package dev.ridill.oar.moneyPiles.data.pileReminder

import dev.ridill.oar.core.data.notification.FakeLocalNotificationCenter
import dev.ridill.oar.core.data.notification.LocalNotificationScheduler
import dev.ridill.oar.core.data.notification.NotificationText
import dev.ridill.oar.core.data.service.PlatformFormatting
import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.moneyPiles.domain.model.MoneyPileDetails
import dev.ridill.oar.moneyPiles.domain.model.PileReminderBehavior
import dev.ridill.oar.moneyPiles.domain.model.PileReminderCadence
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals

class IosPileReminderTest {

    private val due = LocalDateTime(2026, 7, 1, 9, 0)
    private val pile = MoneyPileDetails.new(Currency("USD"), colorCode = 0).copy(
        id = 3,
        name = "Holiday",
        reminderCadence = PileReminderCadence.MONTHLY,
        reminderAmount = 50.0,
        nextReminderTimestamp = due
    )

    private fun TestScope.notificationFor(pile: MoneyPileDetails): FakeLocalNotificationCenter.Pending? {
        val center = FakeLocalNotificationCenter()
        IosPileReminder(
            notifications = LocalNotificationScheduler(center, backgroundScope),
            numberFormatter = PlatformFormatting.numberFormatter("en-US")
        ).setReminder(pile)
        runCurrent()
        return center.pending["pile_reminder_3"]
    }

    @Test
    fun remind_asksToAddTheAmount() = runTest {
        assertEquals(
            FakeLocalNotificationCenter.Pending(due, NotificationText("Pile Reminder", "Time to add $50 to \"Holiday\"")),
            notificationFor(pile)
        )
    }

    @Test
    fun autoAdd_saysTheAmountWasAdded() = runTest {
        assertEquals(
            NotificationText("Pile Reminder", "$50 was auto-added to \"Holiday\""),
            notificationFor(pile.copy(reminderBehavior = PileReminderBehavior.AUTO_ADD))?.text
        )
    }
}
