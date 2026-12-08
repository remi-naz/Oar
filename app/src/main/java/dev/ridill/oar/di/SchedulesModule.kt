package dev.ridill.oar.di

import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.domain.notification.NotificationHelper
import dev.ridill.oar.schedules.data.repository.AddEditScheduleRepositoryImpl
import dev.ridill.oar.schedules.data.repository.AllSchedulesRepositoryImpl
import dev.ridill.oar.schedules.data.repository.SchedulesRepositoryImpl
import dev.ridill.oar.schedules.domain.model.Schedule
import dev.ridill.oar.schedules.domain.notification.ScheduleReminderNotificationHelper
import dev.ridill.oar.schedules.domain.repository.AddEditScheduleRepository
import dev.ridill.oar.schedules.domain.repository.AllSchedulesRepository
import dev.ridill.oar.schedules.domain.repository.SchedulesRepository
import dev.ridill.oar.schedules.domain.scheduleReminder.AlarmManagerScheduleReminder
import dev.ridill.oar.schedules.domain.scheduleReminder.ScheduleReminder
import dev.ridill.oar.schedules.domain.util.ScheduleDateCalculator
import dev.ridill.oar.schedules.presentation.addEditSchedule.AddEditScheduleViewModel
import dev.ridill.oar.schedules.presentation.allSchedules.AllSchedulesViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val schedulesModule = module {
    factory { get<OarDatabase>().schedulesDao() }
    factoryOf(::ScheduleDateCalculator)
    factoryOf(::SchedulesRepositoryImpl) bind SchedulesRepository::class
    factory<ScheduleReminder> { AlarmManagerScheduleReminder(androidContext(), get()) }
    factory<NotificationHelper<Schedule>>(OarQualifier.ScheduleReminderNotifications) {
        ScheduleReminderNotificationHelper(androidContext())
    }

    factory<AllSchedulesRepository> {
        AllSchedulesRepositoryImpl(
            dao = get(),
            repo = get(),
            animPreferencesManager = get(),
            db = get(),
            applicationScope = get(OarQualifier.ApplicationScope)
        )
    }
    factoryOf(::AddEditScheduleRepositoryImpl) bind AddEditScheduleRepository::class

    viewModelOf(::AddEditScheduleViewModel)
    viewModelOf(::AllSchedulesViewModel)
}
