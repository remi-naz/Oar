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
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module
import dev.ridill.oar.transactions.data.repository.AddEditTransactionRepositoryImpl
import dev.ridill.oar.transactions.data.repository.AllTransactionsRepositoryImpl
import dev.ridill.oar.transactions.domain.repository.AddEditTransactionRepository
import dev.ridill.oar.transactions.domain.repository.AllTransactionsRepository
import dev.ridill.oar.transactions.presentation.addEditTransaction.AddEditTransactionViewModel
import dev.ridill.oar.transactions.presentation.allTransactions.AllTransactionsViewModel
import dev.ridill.oar.transactions.presentation.amountTransformation.AmountTransformationViewModel
import org.koin.core.module.dsl.viewModelOf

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

    viewModelOf(::AddEditTransactionViewModel)
    viewModelOf(::AllTransactionsViewModel)
    viewModelOf(::AmountTransformationViewModel)
}
