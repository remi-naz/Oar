package dev.ridill.oar.core.data.reminders

import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.moneyPiles.domain.model.MoneyPileDetails
import dev.ridill.oar.moneyPiles.domain.model.PileReminderCadence
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals

class DuePileRemindersTest {

    private val now = LocalDateTime(2026, 7, 10, 12, 0)
    private fun pile(id: Long, next: LocalDateTime?, completed: LocalDateTime? = null) =
        MoneyPileDetails.new(Currency("USD"), colorCode = 0).copy(
            id = id,
            reminderCadence = PileReminderCadence.WEEKLY,
            nextReminderTimestamp = next,
            completionTimestamp = completed
        )

    @Test
    fun onlyOpenPilesWithAPastReminder_areDue() {
        val due = duePileReminders(
            piles = listOf(
                pile(1, next = LocalDateTime(2026, 7, 1, 9, 0)),
                pile(2, next = now),
                pile(3, next = LocalDateTime(2026, 7, 11, 9, 0)),
                pile(4, next = null),
                pile(5, next = LocalDateTime(2026, 7, 1, 9, 0), completed = now),
            ),
            now = now
        )

        assertEquals(listOf(1L, 2L), due.map { it.first.id })
    }

    @Test
    fun nextReminder_countsFromNow() {
        val (_, next) = duePileReminders(listOf(pile(1, next = LocalDateTime(2026, 6, 1, 9, 0))), now).single()

        assertEquals(LocalDateTime(2026, 7, 17, 12, 0), next)
    }
}
