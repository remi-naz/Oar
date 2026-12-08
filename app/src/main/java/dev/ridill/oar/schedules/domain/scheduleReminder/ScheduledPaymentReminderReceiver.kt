package dev.ridill.oar.schedules.domain.scheduleReminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dev.ridill.oar.core.domain.notification.NotificationHelper
import dev.ridill.oar.core.domain.util.DateUtil
import dev.ridill.oar.core.domain.util.logI
import dev.ridill.oar.schedules.domain.model.Schedule
import dev.ridill.oar.schedules.domain.repository.SchedulesRepository
import dev.ridill.oar.settings.domain.repositoty.CurrencyRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import dev.ridill.oar.di.OarQualifier

class ScheduledPaymentReminderReceiver : BroadcastReceiver(), KoinComponent {

    private val applicationScope: CoroutineScope by inject(OarQualifier.ApplicationScope)

    private val currencyPrefRepo: CurrencyRepository by inject()

    private val repo: SchedulesRepository by inject()

    private val notificationHelper: NotificationHelper<Schedule> by inject(OarQualifier.ScheduleReminderNotifications)

    private val scheduleReminder: ScheduleReminder by inject()

    override fun onReceive(context: Context?, intent: Intent?) {
        logI(ScheduledPaymentReminderReceiver::class.simpleName) { "onReceive() called" }
        if (intent?.action != ScheduleReminder.ACTION) return
        val id = intent.getLongExtra(ScheduleReminder.EXTRA_SCHEDULE_ID, -1L)
            .takeIf { it > -1L }
            ?: return

        val pendingResult = goAsync()
        applicationScope.launch {
            try {
                notifyAndSetNextNextReminder(id)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun notifyAndSetNextNextReminder(id: Long) {
        logI(ScheduledPaymentReminderReceiver::class.simpleName) { "notifyAndSetNextNextReminder() called with: id = $id" }
        val schedule = repo.getScheduleById(id)
            ?: return
        notificationHelper.postNotification(
            id = schedule.id.hashCode(),
            data = schedule
        )

        val newReminderDate = repo.calculateNextPaymentTimestampFromDate(
            anchor = DateUtil.now(),
            repetition = schedule.repetition,
            expectedTimestamp = schedule.nextPaymentTimestamp,
            originalDueDate = schedule.originalDueDate
        )
        scheduleReminder.setReminder(schedule.copy(nextPaymentTimestamp = newReminderDate))
    }
}