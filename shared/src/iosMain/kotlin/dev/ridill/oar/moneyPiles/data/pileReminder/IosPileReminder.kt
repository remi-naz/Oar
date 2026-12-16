package dev.ridill.oar.moneyPiles.data.pileReminder

import dev.ridill.oar.core.data.notification.LocalNotificationScheduler
import dev.ridill.oar.core.data.notification.NotificationText
import dev.ridill.oar.core.domain.service.NumberFormatter
import dev.ridill.oar.core.domain.util.orZero
import dev.ridill.oar.moneyPiles.domain.model.MoneyPileDetails
import dev.ridill.oar.moneyPiles.domain.model.PileReminderBehavior
import dev.ridill.oar.moneyPiles.domain.pileReminder.PileReminder
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.pile_reminder_amount_auto_added_to_pile
import dev.ridill.oar.shared.resources.pile_reminder_notification_title
import dev.ridill.oar.shared.resources.pile_reminder_time_to_add_amount_to_pile
import org.jetbrains.compose.resources.getString

/**
 * [PileReminder] as a local notification at the pile's next reminder time, with the text Android's
 * reminder shows. iOS runs no code when it fires: the auto-added amount and the next reminder are
 * recorded when the app next starts (`IosReminderCatchUp`).
 */
internal class IosPileReminder(
    private val notifications: LocalNotificationScheduler,
    private val numberFormatter: NumberFormatter
) : PileReminder {

    override fun setReminder(pile: MoneyPileDetails) {
        val at = pile.nextReminderTimestamp ?: return
        notifications.schedule(identifier(pile.id), at) {
            val amountText = numberFormatter.currency(
                amount = pile.reminderAmount.orZero(),
                currency = pile.currency
            )
            val body = if (pile.reminderBehavior == PileReminderBehavior.AUTO_ADD) {
                getString(Res.string.pile_reminder_amount_auto_added_to_pile, amountText, pile.name)
            } else {
                getString(Res.string.pile_reminder_time_to_add_amount_to_pile, amountText, pile.name)
            }
            NotificationText(title = getString(Res.string.pile_reminder_notification_title), body = body)
        }
    }

    override fun cancel(id: Long) = notifications.cancel(identifier(id))

    private fun identifier(id: Long) = "$IDENTIFIER_PREFIX$id"

    companion object {
        const val IDENTIFIER_PREFIX = "pile_reminder_"
    }
}
