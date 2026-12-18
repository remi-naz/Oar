package dev.ridill.oar.di

import dev.ridill.oar.account.data.repository.AuthRepositoryImpl
import dev.ridill.oar.account.domain.repository.AuthRepository
import dev.ridill.oar.aggregations.data.repository.AggregationsRepositoryImpl
import dev.ridill.oar.aggregations.domain.repository.AggregationsRepository
import dev.ridill.oar.budgetCycles.data.repository.BudgetCycleRepositoryImpl
import dev.ridill.oar.budgetCycles.domain.repository.BudgetCycleRepository
import dev.ridill.oar.core.data.db.FtsQueryFormatter
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.data.preferences.PreferencesManager
import dev.ridill.oar.core.data.preferences.PreferencesManagerImpl
import dev.ridill.oar.core.data.preferences.animPreferences.AnimPreferencesManager
import dev.ridill.oar.core.data.preferences.animPreferences.AnimPreferencesManagerImpl
import dev.ridill.oar.core.data.preferences.backupEncryption.BackupEncryptionPreferencesManager
import dev.ridill.oar.core.data.preferences.backupEncryption.BackupEncryptionPreferencesManagerImpl
import dev.ridill.oar.dashboard.data.repository.DashboardRepositoryImpl
import dev.ridill.oar.dashboard.domain.repository.DashboardRepository
import dev.ridill.oar.folders.data.local.FolderPagedQueryBuilder
import dev.ridill.oar.folders.data.repository.AddEditFolderRepositoryImpl
import dev.ridill.oar.folders.data.repository.FolderDetailsRepositoryImpl
import dev.ridill.oar.folders.data.repository.FolderListRepositoryImpl
import dev.ridill.oar.folders.domain.repository.AddEditFolderRepository
import dev.ridill.oar.folders.domain.repository.FolderDetailsRepository
import dev.ridill.oar.folders.domain.repository.FolderListRepository
import dev.ridill.oar.moneyPiles.data.local.MoneyPilePagedQueryBuilder
import dev.ridill.oar.moneyPiles.data.repository.AddEditPileRepositoryImpl
import dev.ridill.oar.moneyPiles.data.repository.AllPilesRepositoryImpl
import dev.ridill.oar.moneyPiles.data.repository.MoneyPileRepositoryImpl
import dev.ridill.oar.moneyPiles.data.repository.PileDetailRepositoryImpl
import dev.ridill.oar.moneyPiles.data.repository.PileFundMovementRepositoryImpl
import dev.ridill.oar.moneyPiles.data.repository.PileReminderRepositoryImpl
import dev.ridill.oar.moneyPiles.data.repository.PileSweepOutRepositoryImpl
import dev.ridill.oar.moneyPiles.domain.repository.AddEditPileRepository
import dev.ridill.oar.moneyPiles.domain.repository.AllPilesRepository
import dev.ridill.oar.moneyPiles.domain.repository.MoneyPileRepository
import dev.ridill.oar.moneyPiles.domain.repository.PileDetailRepository
import dev.ridill.oar.moneyPiles.domain.repository.PileFundMovementRepository
import dev.ridill.oar.moneyPiles.domain.repository.PileReminderRepository
import dev.ridill.oar.moneyPiles.domain.repository.PileSweepOutRepository
import dev.ridill.oar.schedules.data.repository.AddEditScheduleRepositoryImpl
import dev.ridill.oar.schedules.data.repository.AllSchedulesRepositoryImpl
import dev.ridill.oar.schedules.data.repository.SchedulesRepositoryImpl
import dev.ridill.oar.schedules.domain.repository.AddEditScheduleRepository
import dev.ridill.oar.schedules.domain.repository.AllSchedulesRepository
import dev.ridill.oar.schedules.domain.repository.SchedulesRepository
import dev.ridill.oar.settings.data.backup.BackupFileFormat
import dev.ridill.oar.settings.data.repository.BackupRepositoryImpl
import dev.ridill.oar.settings.data.repository.BackupSettingsRepositoryImpl
import dev.ridill.oar.settings.data.repository.CurrencyRepositoryImpl
import dev.ridill.oar.settings.data.repository.DataResetRepositoryImpl
import dev.ridill.oar.settings.data.repository.SettingsRepositoryImpl
import dev.ridill.oar.settings.domain.repositoty.BackupRepository
import dev.ridill.oar.settings.domain.repositoty.BackupSettingsRepository
import dev.ridill.oar.settings.domain.repositoty.CurrencyRepository
import dev.ridill.oar.settings.domain.repositoty.DataResetRepository
import dev.ridill.oar.settings.domain.repositoty.SettingsRepository
import dev.ridill.oar.statistics.data.repository.StatisticsRepositoryImpl
import dev.ridill.oar.statistics.domain.repository.StatisticsRepository
import dev.ridill.oar.tags.data.local.TagPagedQueryBuilder
import dev.ridill.oar.tags.data.repository.TagsRepositoryImpl
import dev.ridill.oar.tags.domain.repository.TagsRepository
import dev.ridill.oar.tags.domain.util.TextNormalizer
import dev.ridill.oar.tags.domain.util.TrigramGenerator
import dev.ridill.oar.transactions.data.local.TransactionPagedQueryBuilder
import dev.ridill.oar.transactions.data.repository.AddEditTransactionRepositoryImpl
import dev.ridill.oar.transactions.data.repository.AllTransactionsRepositoryImpl
import dev.ridill.oar.transactions.data.repository.TransactionRepositoryImpl
import dev.ridill.oar.transactions.domain.repository.AddEditTransactionRepository
import dev.ridill.oar.transactions.domain.repository.AllTransactionsRepository
import dev.ridill.oar.transactions.domain.repository.TransactionRepository
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

/**
 * Definitions for the data layer in commonMain. App provides what they inject by [OarQualifier]:
 * the DataStores, the application scope and the Argon2 crypto manager, plus OarDatabase. The
 * platform services some repositories need (CycleManager, PileReminder) are bound in app.
 *
 * Sign-in and Drive backup: each platform binds AuthService, AuthorizationService,
 * CredentialStateCleaner, BackupService and GDriveApi. iOS binds them only when the app has Google
 * sign-in, and otherwise overrides AuthRepository and BackupRepository with stand-ins.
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

    // Preference managers, over the DataStores that app builds
    factory<PreferencesManager> { PreferencesManagerImpl(get(OarQualifier.AppPreferences)) }
    factory<AnimPreferencesManager> { AnimPreferencesManagerImpl(get(OarQualifier.AnimPreferences)) }
    factory<BackupEncryptionPreferencesManager> {
        BackupEncryptionPreferencesManagerImpl(get(OarQualifier.BackupEncryptionPreferences))
    }

    // Queries and search
    singleOf(::FtsQueryFormatter)
    factoryOf(::FolderPagedQueryBuilder)
    factoryOf(::MoneyPilePagedQueryBuilder)
    factoryOf(::TagPagedQueryBuilder)
    factoryOf(::TransactionPagedQueryBuilder)
    factoryOf(::TextNormalizer)
    factoryOf(::TrigramGenerator)

    // Repositories
    factory<FolderListRepository> {
        FolderListRepositoryImpl(
            folderDao = get(),
            queryBuilder = get(),
            db = get(),
            applicationScope = get(OarQualifier.ApplicationScope)
        )
    }
    factory<AllPilesRepository> {
        AllPilesRepositoryImpl(
            db = get(),
            applicationScope = get(OarQualifier.ApplicationScope),
            dao = get(),
            queryBuilder = get(),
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
    factory<TagsRepository> {
        TagsRepositoryImpl(
            dao = get(),
            trigramDao = get(),
            queryBuilder = get(),
            textNormalizer = get(),
            trigramGenerator = get(),
            fuzzyTagScorer = get(),
            db = get(),
            applicationScope = get(OarQualifier.ApplicationScope)
        )
    }
    factory<TransactionRepository> {
        TransactionRepositoryImpl(
            dao = get(),
            queryBuilder = get(),
            db = get(),
            applicationScope = get(OarQualifier.ApplicationScope),
            currencyInfo = get(),
            numberFormatter = get(),
            dateFormatter = get()
        )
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
    factory<BudgetCycleRepository> {
        BudgetCycleRepositoryImpl(
            db = get(),
            cycleDao = get(),
            aggDao = get(),
            manager = get(),
            configDao = get(),
            cycleDateCalculator = get(),
            currencyInfo = get(),
            dateFormatter = get()
        )
    }
    factory<PileFundMovementRepository> {
        PileFundMovementRepositoryImpl(
            db = get(),
            pileRepo = get(),
            transactionRepo = get(),
        )
    }
    factory<BackupSettingsRepository> {
        BackupSettingsRepositoryImpl(
            dao = get(),
            preferencesManager = get(),
            backupWorkManager = get(),
            backupEncryptionPreferencesManager = get(),
            argon2CryptoManager = get(OarQualifier.Argon2CryptoManager),
            legacyCryptoManager = get()
        )
    }
    factory<AuthRepository> {
        AuthRepositoryImpl(
            credentialStateCleaner = get(),
            authService = get(),
            authorizationService = get()
        )
    }
    factoryOf(::BackupFileFormat)
    factory<BackupRepository> {
        BackupRepositoryImpl(
            backupService = get(),
            gDriveApi = get(),
            preferencesManager = get(),
            backupEncryptionPreferencesManager = get(),
            configDao = get(),
            backupWorkManager = get(),
            authRepo = get(),
            argon2CryptoManager = get(OarQualifier.Argon2CryptoManager),
            defaultCryptoManager = get(),
            json = get(),
            dateFormatter = get(),
        )
    }
    factoryOf(::AggregationsRepositoryImpl) bind AggregationsRepository::class
    factoryOf(::CurrencyRepositoryImpl) bind CurrencyRepository::class
    factoryOf(::DashboardRepositoryImpl) bind DashboardRepository::class
    factoryOf(::FolderDetailsRepositoryImpl) bind FolderDetailsRepository::class
    factoryOf(::AddEditFolderRepositoryImpl) bind AddEditFolderRepository::class
    factoryOf(::MoneyPileRepositoryImpl) bind MoneyPileRepository::class
    factoryOf(::PileReminderRepositoryImpl) bind PileReminderRepository::class
    factoryOf(::AddEditPileRepositoryImpl) bind AddEditPileRepository::class
    factoryOf(::PileSweepOutRepositoryImpl) bind PileSweepOutRepository::class
    factoryOf(::SchedulesRepositoryImpl) bind SchedulesRepository::class
    factoryOf(::AddEditScheduleRepositoryImpl) bind AddEditScheduleRepository::class
    factoryOf(::SettingsRepositoryImpl) bind SettingsRepository::class
    factoryOf(::StatisticsRepositoryImpl) bind StatisticsRepository::class
    factoryOf(::AddEditTransactionRepositoryImpl) bind AddEditTransactionRepository::class
    factoryOf(::AllTransactionsRepositoryImpl) bind AllTransactionsRepository::class
    factoryOf(::DataResetRepositoryImpl) bind DataResetRepository::class
}
