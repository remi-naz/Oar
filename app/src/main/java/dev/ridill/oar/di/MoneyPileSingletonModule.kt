package dev.ridill.oar.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.domain.notification.NotificationHelper
import dev.ridill.oar.core.domain.service.ReceiverService
import dev.ridill.oar.moneyPiles.data.local.MoneyPileDao
import dev.ridill.oar.moneyPiles.data.local.view.MoneyPileTransactionDao
import dev.ridill.oar.moneyPiles.data.repository.MoneyPileRepositoryImpl
import dev.ridill.oar.moneyPiles.data.repository.PileReminderRepositoryImpl
import dev.ridill.oar.moneyPiles.domain.model.MoneyPileDetails
import dev.ridill.oar.moneyPiles.domain.notification.PileReminderNotificationHelper
import dev.ridill.oar.moneyPiles.domain.pileReminder.AlarmManagerPileReminder
import dev.ridill.oar.moneyPiles.domain.pileReminder.PileReminder
import dev.ridill.oar.moneyPiles.domain.repository.MoneyPileRepository
import dev.ridill.oar.moneyPiles.domain.repository.PileReminderRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module
import dev.ridill.oar.moneyPiles.data.local.MoneyPilePagedQueryBuilder
import dev.ridill.oar.moneyPiles.data.repository.AddEditPileRepositoryImpl
import dev.ridill.oar.moneyPiles.data.repository.AllPilesRepositoryImpl
import dev.ridill.oar.moneyPiles.data.repository.PileDetailRepositoryImpl
import dev.ridill.oar.moneyPiles.data.repository.PileFundMovementRepositoryImpl
import dev.ridill.oar.moneyPiles.domain.model.PileSweepOutRepositoryImpl
import dev.ridill.oar.moneyPiles.domain.repository.AddEditPileRepository
import dev.ridill.oar.moneyPiles.domain.repository.AllPilesRepository
import dev.ridill.oar.moneyPiles.domain.repository.PileDetailRepository
import dev.ridill.oar.moneyPiles.domain.repository.PileFundMovementRepository
import dev.ridill.oar.moneyPiles.domain.repository.PileSweepOutRepository
import dev.ridill.oar.moneyPiles.presentation.addEditPile.AddEditPileViewModel
import dev.ridill.oar.moneyPiles.presentation.allPiles.AllPilesViewModel
import dev.ridill.oar.moneyPiles.presentation.movePileFund.MovePileFundViewModel
import dev.ridill.oar.moneyPiles.presentation.pileDetails.PileDetailViewModel
import dev.ridill.oar.moneyPiles.presentation.sweepout.PileSweepOutViewModel
import org.koin.core.module.dsl.viewModelOf

@Module
@InstallIn(SingletonComponent::class)
object MoneyPileSingletonModule {

    @Provides
    fun provideMoneyPileDao(db: OarDatabase): MoneyPileDao = db.moneyPileDao()

    @Provides
    fun provideMoneyPileTransactionDao(db: OarDatabase): MoneyPileTransactionDao =
        db.moneyPileTransactionsDao()

    @Provides
    fun provideMoneyPileRepository(
        dao: MoneyPileDao,
        transactionDao: MoneyPileTransactionDao,
    ): MoneyPileRepository = MoneyPileRepositoryImpl(
        pileDao = dao,
        transactionDao = transactionDao,
    )

    @Provides
    fun providePileReminder(
        @ApplicationContext context: Context,
        receiverService: ReceiverService,
    ): PileReminder = AlarmManagerPileReminder(
        context = context,
        receiverService = receiverService
    )

    @Provides
    fun providePileReminderNotificationHelper(
        @ApplicationContext context: Context
    ): NotificationHelper<MoneyPileDetails> = PileReminderNotificationHelper(context)

    @Provides
    fun providePileReminderRepository(
        db: OarDatabase,
        pileDao: MoneyPileDao,
        pileTransactionDao: MoneyPileTransactionDao,
        pileRepo: MoneyPileRepository,
        reminder: PileReminder,
    ): PileReminderRepository = PileReminderRepositoryImpl(
        db = db,
        pileDao = pileDao,
        pileTransactionDao = pileTransactionDao,
        pileRepo = pileRepo,
        reminder = reminder,
    )
}

val moneyPileModule = module {
    factory { get<OarDatabase>().moneyPileDao() }
    factory { get<OarDatabase>().moneyPileTransactionsDao() }
    factoryOf(::MoneyPileRepositoryImpl) bind MoneyPileRepository::class
    factory<PileReminder> { AlarmManagerPileReminder(androidContext(), get()) }
    factory<NotificationHelper<MoneyPileDetails>>(OarQualifier.PileReminderNotifications) {
        PileReminderNotificationHelper(androidContext())
    }
    factoryOf(::PileReminderRepositoryImpl) bind PileReminderRepository::class

    factoryOf(::MoneyPilePagedQueryBuilder)
    factory<AllPilesRepository> {
        AllPilesRepositoryImpl(
            db = get(),
            applicationScope = get(OarQualifier.ApplicationScope),
            dao = get(),
            queryBuilder = get(),
        )
    }
    factoryOf(::AddEditPileRepositoryImpl) bind AddEditPileRepository::class
    factory<PileFundMovementRepository> {
        PileFundMovementRepositoryImpl(
            db = get(),
            pileRepo = get(),
            transactionRepo = get(),
            context = androidContext(),
        )
    }
    factory<PileDetailRepository> {
        PileDetailRepositoryImpl(
            db = get(),
            applicationScope = get(OarQualifier.ApplicationScope),
            dao = get(),
            pileDao = get(),
            pileRepo = get(),
            aggregationsRepo = get(),
            pileReminder = get(),
        )
    }
    factoryOf(::PileSweepOutRepositoryImpl) bind PileSweepOutRepository::class

    viewModelOf(::AddEditPileViewModel)
    viewModelOf(::AllPilesViewModel)
    viewModelOf(::MovePileFundViewModel)
    viewModelOf(::PileDetailViewModel)
    viewModelOf(::PileSweepOutViewModel)
}
