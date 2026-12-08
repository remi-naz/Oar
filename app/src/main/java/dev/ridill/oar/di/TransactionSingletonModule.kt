package dev.ridill.oar.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.ridill.oar.core.data.db.FtsQueryFormatter
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.transactions.data.local.TransactionDao
import dev.ridill.oar.transactions.data.local.TransactionPagedQueryBuilder
import dev.ridill.oar.transactions.data.repository.TransactionRepositoryImpl
import dev.ridill.oar.transactions.domain.repository.TransactionRepository
import kotlinx.coroutines.CoroutineScope
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import dev.ridill.oar.aggregations.data.local.AggregationsDao
import dev.ridill.oar.budgetCycles.domain.repository.BudgetCycleRepository
import dev.ridill.oar.core.data.preferences.PreferencesManager
import dev.ridill.oar.core.domain.util.EventBus
import dev.ridill.oar.folders.domain.repository.FolderDetailsRepository
import dev.ridill.oar.transactions.data.repository.AddEditTransactionRepositoryImpl
import dev.ridill.oar.transactions.data.repository.AllTransactionsRepositoryImpl
import dev.ridill.oar.transactions.domain.repository.AddEditTransactionRepository
import dev.ridill.oar.transactions.domain.repository.AllTransactionsRepository

@Module
@InstallIn(SingletonComponent::class)
object TransactionSingletonModule {
    @Provides
    fun provideTransactionDao(db: OarDatabase): TransactionDao = db.transactionDao()

    @Provides
    fun provideTransactionPagedQueryBuilder(
        formatter: FtsQueryFormatter
    ): TransactionPagedQueryBuilder = TransactionPagedQueryBuilder(formatter)

    @Provides
    fun provideTransactionRepository(
        transactionDao: TransactionDao,
        queryBuilder: TransactionPagedQueryBuilder,
        db: OarDatabase,
        @ApplicationScope applicationScope: CoroutineScope,
    ): TransactionRepository = TransactionRepositoryImpl(
        dao = transactionDao,
        queryBuilder = queryBuilder,
        db = db,
        applicationScope = applicationScope
    )
}

val transactionModule = module {
    factory { get<OarDatabase>().transactionDao() }
    factoryOf(::TransactionPagedQueryBuilder)
    factory<TransactionRepository> {
        TransactionRepositoryImpl(
            dao = get(),
            queryBuilder = get(),
            db = get(),
            applicationScope = get(OarQualifier.ApplicationScope)
        )
    }
    factoryOf(::AddEditTransactionRepositoryImpl) bind AddEditTransactionRepository::class
    factoryOf(::AllTransactionsRepositoryImpl) bind AllTransactionsRepository::class
}
