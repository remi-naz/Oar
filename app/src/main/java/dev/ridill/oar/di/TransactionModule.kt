package dev.ridill.oar.di

import dev.ridill.oar.transactions.presentation.addEditTransaction.AddEditTransactionViewModel
import dev.ridill.oar.transactions.presentation.allTransactions.AllTransactionsViewModel
import dev.ridill.oar.transactions.presentation.amountTransformation.AmountTransformationViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val transactionModule = module {
    viewModelOf(::AddEditTransactionViewModel)
    viewModelOf(::AllTransactionsViewModel)
    viewModelOf(::AmountTransformationViewModel)
}
