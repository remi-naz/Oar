package dev.ridill.oar.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.ridill.oar.budgetCycles.domain.repository.BudgetCycleRepository
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.domain.notification.NotificationHelper
import dev.ridill.oar.core.domain.service.ReceiverService
import dev.ridill.oar.schedules.data.local.SchedulesDao
import dev.ridill.oar.schedules.data.repository.SchedulesRepositoryImpl
import dev.ridill.oar.schedules.domain.model.Schedule
import dev.ridill.oar.schedules.domain.notification.ScheduleReminderNotificationHelper
import dev.ridill.oar.schedules.domain.repository.SchedulesRepository
import dev.ridill.oar.schedules.domain.scheduleReminder.AlarmManagerScheduleReminder
import dev.ridill.oar.schedules.domain.scheduleReminder.ScheduleReminder
import dev.ridill.oar.schedules.domain.util.ScheduleDateCalculator
import dev.ridill.oar.transactions.data.local.TransactionDao
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module
import dev.ridill.oar.schedules.data.repository.AddEditScheduleRepositoryImpl
import dev.ridill.oar.schedules.data.repository.AllSchedulesRepositoryImpl
import dev.ridill.oar.schedules.domain.repository.AddEditScheduleRepository
import dev.ridill.oar.schedules.domain.repository.AllSchedulesRepository
import dev.ridill.oar.schedules.presentation.addEditSchedule.AddEditScheduleViewModel
import dev.ridill.oar.schedules.presentation.allSchedules.AllSchedulesViewModel
import org.koin.core.module.dsl.viewModelOf

@Module
@InstallIn(SingletonComponent::class)
object SchedulesSingletonModule {
    @Provides
    fun provideSchedulesDao(database: OarDatabase): SchedulesDao =
        database.schedulesDao()

    @Provides
    fun provideScheduleDateCalculator(): ScheduleDateCalculator = ScheduleDateCalculator()

    @Provides
    fun provideSchedulesRepository(
        db: OarDatabase,
        schedulesDao: SchedulesDao,
        transactionDao: TransactionDao,
        scheduler: ScheduleReminder,
        cycleRepo: BudgetCycleRepository,
        dateCalculator: ScheduleDateCalculator
    ): SchedulesRepository = SchedulesRepositoryImpl(
        db = db,
        schedulesDao = schedulesDao,
        transactionDao = transactionDao,
        scheduler = scheduler,
        cycleRepo = cycleRepo,
        dateCalculator = dateCalculator
    )

    @Provides
    fun provideScheduleReminder(
        @ApplicationContext context: Context,
        receiverService: ReceiverService,
    ): ScheduleReminder = AlarmManagerScheduleReminder(
        context = context,
        receiverService = receiverService
    )

    @Provides
    fun provideScheduleReminderNotificationHelper(
        @ApplicationContext context: Context
    ): NotificationHelper<Schedule> = ScheduleReminderNotificationHelper(context)
}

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
