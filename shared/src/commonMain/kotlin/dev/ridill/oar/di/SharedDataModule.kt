package dev.ridill.oar.di

import dev.ridill.oar.aggregations.data.repository.AggregationsRepositoryImpl
import dev.ridill.oar.aggregations.domain.repository.AggregationsRepository
import dev.ridill.oar.core.data.db.FtsQueryFormatter
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.dashboard.data.repository.DashboardRepositoryImpl
import dev.ridill.oar.dashboard.domain.repository.DashboardRepository
import dev.ridill.oar.folders.data.local.FolderPagedQueryBuilder
import dev.ridill.oar.folders.data.repository.AddEditFolderRepositoryImpl
import dev.ridill.oar.folders.data.repository.FolderDetailsRepositoryImpl
import dev.ridill.oar.folders.domain.repository.AddEditFolderRepository
import dev.ridill.oar.folders.domain.repository.FolderDetailsRepository
import dev.ridill.oar.moneyPiles.data.local.MoneyPilePagedQueryBuilder
import dev.ridill.oar.moneyPiles.data.repository.AddEditPileRepositoryImpl
import dev.ridill.oar.moneyPiles.data.repository.MoneyPileRepositoryImpl
import dev.ridill.oar.moneyPiles.data.repository.PileReminderRepositoryImpl
import dev.ridill.oar.moneyPiles.domain.repository.AddEditPileRepository
import dev.ridill.oar.moneyPiles.domain.repository.MoneyPileRepository
import dev.ridill.oar.moneyPiles.domain.repository.PileReminderRepository
import dev.ridill.oar.schedules.data.repository.AddEditScheduleRepositoryImpl
import dev.ridill.oar.schedules.data.repository.SchedulesRepositoryImpl
import dev.ridill.oar.schedules.domain.repository.AddEditScheduleRepository
import dev.ridill.oar.schedules.domain.repository.SchedulesRepository
import dev.ridill.oar.settings.data.repository.CurrencyRepositoryImpl
import dev.ridill.oar.settings.data.repository.SettingsRepositoryImpl
import dev.ridill.oar.settings.domain.repositoty.CurrencyRepository
import dev.ridill.oar.settings.domain.repositoty.SettingsRepository
import dev.ridill.oar.statistics.data.repository.StatisticsRepositoryImpl
import dev.ridill.oar.statistics.domain.repository.StatisticsRepository
import dev.ridill.oar.tags.data.local.TagPagedQueryBuilder
import dev.ridill.oar.tags.domain.util.TextNormalizer
import dev.ridill.oar.tags.domain.util.TrigramGenerator
import dev.ridill.oar.transactions.data.local.TransactionPagedQueryBuilder
import dev.ridill.oar.transactions.data.repository.AddEditTransactionRepositoryImpl
import dev.ridill.oar.transactions.data.repository.AllTransactionsRepositoryImpl
import dev.ridill.oar.transactions.domain.repository.AddEditTransactionRepository
import dev.ridill.oar.transactions.domain.repository.AllTransactionsRepository
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

/**
 * Definitions for the data layer in commonMain. The database, the DataStores and anything that
 * needs an app qualifier (application scope, DataStore, crypto) are defined in app.
 */
val sharedDataModule = module {
    // DAOs, from the OarDatabase that app builds
    factory { get<OarDatabase>().aggregationDao() }
    factory { get<OarDatabase>().budgetCycleDao() }
    factory { get<OarDatabase>().currencyListDao() }
    factory { get<OarDatabase>().configDao() }
    factory { get<OarDatabase>().folderDao() }
    factory { get<OarDatabase>().moneyPileDao() }
    factory { get<OarDatabase>().moneyPileTransactionsDao() }
    factory { get<OarDatabase>().schedulesDao() }
    factory { get<OarDatabase>().statisticsCardDao() }
    factory { get<OarDatabase>().tagsDao() }
    factory { get<OarDatabase>().tagTrigramDao() }
    factory { get<OarDatabase>().transactionDao() }

    // Queries and search
    singleOf(::FtsQueryFormatter)
    factoryOf(::FolderPagedQueryBuilder)
    factoryOf(::MoneyPilePagedQueryBuilder)
    factoryOf(::TagPagedQueryBuilder)
    factoryOf(::TransactionPagedQueryBuilder)
    factoryOf(::TextNormalizer)
    factoryOf(::TrigramGenerator)

    // Repositories
    factoryOf(::AggregationsRepositoryImpl) bind AggregationsRepository::class
    factoryOf(::CurrencyRepositoryImpl) bind CurrencyRepository::class
    factoryOf(::DashboardRepositoryImpl) bind DashboardRepository::class
    factoryOf(::FolderDetailsRepositoryImpl) bind FolderDetailsRepository::class
    factoryOf(::AddEditFolderRepositoryImpl) bind AddEditFolderRepository::class
    factoryOf(::MoneyPileRepositoryImpl) bind MoneyPileRepository::class
    factoryOf(::PileReminderRepositoryImpl) bind PileReminderRepository::class
    factoryOf(::AddEditPileRepositoryImpl) bind AddEditPileRepository::class
    factoryOf(::SchedulesRepositoryImpl) bind SchedulesRepository::class
    factoryOf(::AddEditScheduleRepositoryImpl) bind AddEditScheduleRepository::class
    factoryOf(::SettingsRepositoryImpl) bind SettingsRepository::class
    factoryOf(::StatisticsRepositoryImpl) bind StatisticsRepository::class
    factoryOf(::AddEditTransactionRepositoryImpl) bind AddEditTransactionRepository::class
    factoryOf(::AllTransactionsRepositoryImpl) bind AllTransactionsRepository::class
}
