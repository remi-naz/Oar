package dev.ridill.oar.di

import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.transactions.data.local.TransactionPagedQueryBuilder
import dev.ridill.oar.transactions.data.repository.AddEditTransactionRepositoryImpl
import dev.ridill.oar.transactions.data.repository.AllTransactionsRepositoryImpl
import dev.ridill.oar.transactions.data.repository.TransactionRepositoryImpl
import dev.ridill.oar.transactions.domain.repository.AddEditTransactionRepository
import dev.ridill.oar.transactions.domain.repository.AllTransactionsRepository
import dev.ridill.oar.transactions.domain.repository.TransactionRepository
import dev.ridill.oar.transactions.presentation.addEditTransaction.AddEditTransactionViewModel
import dev.ridill.oar.transactions.presentation.allTransactions.AllTransactionsViewModel
import dev.ridill.oar.transactions.presentation.amountTransformation.AmountTransformationViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val transactionModule = module {
    factory { get<OarDatabase>().transactionDao() }
    factoryOf(::TransactionPagedQueryBuilder)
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
    factoryOf(::AddEditTransactionRepositoryImpl) bind AddEditTransactionRepository::class
    factoryOf(::AllTransactionsRepositoryImpl) bind AllTransactionsRepository::class

    viewModelOf(::AddEditTransactionViewModel)
    viewModelOf(::AllTransactionsViewModel)
    viewModelOf(::AmountTransformationViewModel)
}
