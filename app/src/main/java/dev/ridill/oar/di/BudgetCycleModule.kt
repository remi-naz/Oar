package dev.ridill.oar.di

import dev.ridill.oar.budgetCycles.data.cycleManager.CycleAlarmManager
import dev.ridill.oar.budgetCycles.domain.cycleManager.CycleManager
import dev.ridill.oar.budgetCycles.domain.model.BudgetCycleEntry
import dev.ridill.oar.budgetCycles.presentation.budgetUpdate.UpdateBudgetViewModel
import dev.ridill.oar.budgetCycles.presentation.currencyUpdate.CurrencySelectionViewModel
import dev.ridill.oar.budgetCycles.presentation.cycleHistory.BudgetCyclesViewModel
import dev.ridill.oar.budgetCycles.presentation.cycleSelection.CycleSelectionViewModel
import dev.ridill.oar.budgetCycles.presentation.notification.CycleNotificationHelper
import dev.ridill.oar.core.data.notification.NotificationHelper
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val budgetCycleModule = module {
    factory<CycleManager> { CycleAlarmManager(androidContext(), get()) }
    factory<NotificationHelper<BudgetCycleEntry>>(OarQualifier.BudgetCycleNotifications) {
        CycleNotificationHelper(androidContext())
    }

    viewModelOf(::UpdateBudgetViewModel)
    viewModelOf(::CurrencySelectionViewModel)
    viewModelOf(::BudgetCyclesViewModel)
    viewModelOf(::CycleSelectionViewModel)
}
