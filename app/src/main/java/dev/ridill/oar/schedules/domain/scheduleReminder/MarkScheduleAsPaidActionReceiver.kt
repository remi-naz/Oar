package dev.ridill.oar.schedules.domain.scheduleReminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.schedule_marked_as_paid
import dev.ridill.oar.core.data.notification.NotificationHelper
import dev.ridill.oar.core.domain.util.logI
import dev.ridill.oar.core.domain.util.logW
import dev.ridill.oar.di.OarQualifier
import dev.ridill.oar.schedules.data.notification.ScheduleReminderNotificationHelper
import dev.ridill.oar.schedules.domain.model.Schedule
import dev.ridill.oar.schedules.domain.repository.SchedulesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.jetbrains.compose.resources.getString

private const val TAG = "SchedulePaidReceiver"

class MarkScheduleAsPaidActionReceiver : BroadcastReceiver(), KoinComponent {

    private val applicationScope: CoroutineScope by inject(OarQualifier.ApplicationScope)

    private val repo: SchedulesRepository by inject()

    private val notificationHelper: NotificationHelper<Schedule> by inject(OarQualifier.ScheduleReminderNotifications)

    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action != ScheduleReminderNotificationHelper.ACTION_MARK_SCHEDULED_AS_PAID)
            return

        val scheduleId = intent.getLongExtra(ScheduleReminder.EXTRA_SCHEDULE_ID, -1L)
            .takeIf { it > -1L }
            ?: return

        val pendingResult = goAsync()
        applicationScope.launch {
            try {
                val scheduleId = intent.getLongExtra(ScheduleReminder.EXTRA_SCHEDULE_ID, -1L)
                    .takeIf { it > -1L }
                    ?: run {
                        logW(TAG) { "Mark as paid action received without a valid schedule ID" }
                        return@launch
                    }
                val schedule = repo.getScheduleById(scheduleId)
                    ?: run {
                        logW(TAG) { "Mark as paid action, schedule $scheduleId not found" }
                        return@launch
                    }
                repo.addPaymentToSchedule(schedule)
                logI(TAG) { "Schedule $scheduleId marked as paid from notification" }

                notificationHelper.updateNotification(
                    id = scheduleId.hashCode(),
                    notification = notificationHelper
                        .buildBaseNotification()
                        .setContentTitle(getString(Res.string.schedule_marked_as_paid))
                        .setTimeoutAfter(NotificationHelper.Utils.TIMEOUT_MILLIS)
                        .build()
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}