package dev.ridill.oar.di

import dev.ridill.oar.core.data.notification.NotificationHelper
import dev.ridill.oar.schedules.data.notification.ScheduleReminderNotificationHelper
import dev.ridill.oar.schedules.data.scheduleReminder.AlarmManagerScheduleReminder
import dev.ridill.oar.schedules.domain.model.Schedule
import dev.ridill.oar.schedules.domain.scheduleReminder.ScheduleReminder
import dev.ridill.oar.schedules.presentation.addEditSchedule.AddEditScheduleViewModel
import dev.ridill.oar.schedules.presentation.allSchedules.AllSchedulesViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val schedulesModule = module {
    factory<ScheduleReminder> { AlarmManagerScheduleReminder(androidContext(), get()) }
    factory<NotificationHelper<Schedule>>(OarQualifier.ScheduleReminderNotifications) {
        ScheduleReminderNotificationHelper(androidContext())
    }

    viewModelOf(::AddEditScheduleViewModel)
    viewModelOf(::AllSchedulesViewModel)
}
