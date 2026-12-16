package dev.ridill.oar.schedules.data.scheduleReminder

import dev.ridill.oar.core.data.notification.LocalNotificationScheduler
import dev.ridill.oar.core.data.notification.NotificationText
import dev.ridill.oar.schedules.domain.model.Schedule
import dev.ridill.oar.schedules.domain.scheduleReminder.ScheduleReminder
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.schedule_reminder
import dev.ridill.oar.shared.resources.you_have_a_payment_of_amount_due_today
import org.jetbrains.compose.resources.getString

/**
 * [ScheduleReminder] as a local notification at the schedule's next payment time, with the text
 * Android's reminder shows. iOS runs no code when it fires, so the next reminder of a repeating
 * schedule is set when the app next starts (`IosReminderCatchUp`).
 */
internal class IosScheduleReminder(
    private val notifications: LocalNotificationScheduler
) : ScheduleReminder {

    override fun setReminder(schedule: Schedule) {
        val at = schedule.nextPaymentTimestamp ?: return
        notifications.schedule(identifier(schedule.id), at) {
            NotificationText(
                title = getString(Res.string.schedule_reminder),
                // Same as Android's notification, which shows the plain amount
                body = getString(Res.string.you_have_a_payment_of_amount_due_today, schedule.amount.toString())
            )
        }
    }

    override fun cancel(id: Long) = notifications.cancel(identifier(id))

    private fun identifier(id: Long) = "$IDENTIFIER_PREFIX$id"

    companion object {
        const val IDENTIFIER_PREFIX = "schedule_reminder_"
    }
}
