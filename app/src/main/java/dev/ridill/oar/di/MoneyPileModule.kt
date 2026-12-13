package dev.ridill.oar.di

import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.data.notification.NotificationHelper
import dev.ridill.oar.moneyPiles.data.local.MoneyPilePagedQueryBuilder
import dev.ridill.oar.moneyPiles.data.notification.PileReminderNotificationHelper
import dev.ridill.oar.moneyPiles.data.pileReminder.AlarmManagerPileReminder
import dev.ridill.oar.moneyPiles.data.repository.AddEditPileRepositoryImpl
import dev.ridill.oar.moneyPiles.data.repository.AllPilesRepositoryImpl
import dev.ridill.oar.moneyPiles.data.repository.MoneyPileRepositoryImpl
import dev.ridill.oar.moneyPiles.data.repository.PileDetailRepositoryImpl
import dev.ridill.oar.moneyPiles.data.repository.PileFundMovementRepositoryImpl
import dev.ridill.oar.moneyPiles.data.repository.PileReminderRepositoryImpl
import dev.ridill.oar.moneyPiles.domain.model.MoneyPileDetails
import dev.ridill.oar.moneyPiles.data.repository.PileSweepOutRepositoryImpl
import dev.ridill.oar.moneyPiles.domain.pileReminder.PileReminder
import dev.ridill.oar.moneyPiles.domain.repository.AddEditPileRepository
import dev.ridill.oar.moneyPiles.domain.repository.AllPilesRepository
import dev.ridill.oar.moneyPiles.domain.repository.MoneyPileRepository
import dev.ridill.oar.moneyPiles.domain.repository.PileDetailRepository
import dev.ridill.oar.moneyPiles.domain.repository.PileFundMovementRepository
import dev.ridill.oar.moneyPiles.domain.repository.PileReminderRepository
import dev.ridill.oar.moneyPiles.domain.repository.PileSweepOutRepository
import dev.ridill.oar.moneyPiles.presentation.addEditPile.AddEditPileViewModel
import dev.ridill.oar.moneyPiles.presentation.allPiles.AllPilesViewModel
import dev.ridill.oar.moneyPiles.presentation.movePileFund.MovePileFundViewModel
import dev.ridill.oar.moneyPiles.presentation.pileDetails.PileDetailViewModel
import dev.ridill.oar.moneyPiles.presentation.sweepout.PileSweepOutViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val moneyPileModule = module {
    factory { get<OarDatabase>().moneyPileDao() }
    factory { get<OarDatabase>().moneyPileTransactionsDao() }
    factoryOf(::MoneyPileRepositoryImpl) bind MoneyPileRepository::class
    factory<PileReminder> { AlarmManagerPileReminder(androidContext(), get()) }
    factory<NotificationHelper<MoneyPileDetails>>(OarQualifier.PileReminderNotifications) {
        PileReminderNotificationHelper(androidContext(), get())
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
