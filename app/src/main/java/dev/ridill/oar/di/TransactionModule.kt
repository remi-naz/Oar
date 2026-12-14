package dev.ridill.oar.di

import dev.ridill.oar.transactions.data.repository.TransactionRepositoryImpl
import dev.ridill.oar.transactions.domain.repository.TransactionRepository
import dev.ridill.oar.transactions.presentation.addEditTransaction.AddEditTransactionViewModel
import dev.ridill.oar.transactions.presentation.allTransactions.AllTransactionsViewModel
import dev.ridill.oar.transactions.presentation.amountTransformation.AmountTransformationViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val transactionModule = module {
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

    viewModelOf(::AddEditTransactionViewModel)
    viewModelOf(::AllTransactionsViewModel)
    viewModelOf(::AmountTransformationViewModel)
}
