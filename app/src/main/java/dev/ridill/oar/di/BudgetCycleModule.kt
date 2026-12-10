package dev.ridill.oar.di

import dev.ridill.oar.budgetCycles.data.cycleManager.CycleAlarmManager
import dev.ridill.oar.budgetCycles.data.repository.BudgetCycleRepositoryImpl
import dev.ridill.oar.budgetCycles.domain.cycleManager.CycleManager
import dev.ridill.oar.budgetCycles.domain.model.BudgetCycleEntry
import dev.ridill.oar.budgetCycles.domain.repository.BudgetCycleRepository
import dev.ridill.oar.budgetCycles.domain.util.CycleDateCalculator
import dev.ridill.oar.budgetCycles.presentation.budgetUpdate.UpdateBudgetViewModel
import dev.ridill.oar.budgetCycles.presentation.currencyUpdate.CurrencySelectionViewModel
import dev.ridill.oar.budgetCycles.presentation.cycleHistory.BudgetCyclesViewModel
import dev.ridill.oar.budgetCycles.presentation.cycleSelection.CycleSelectionViewModel
import dev.ridill.oar.budgetCycles.presentation.notification.CycleNotificationHelper
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.data.notification.NotificationHelper
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val budgetCycleModule = module {
    factory { get<OarDatabase>().budgetCycleDao() }
    factory<CycleManager> { CycleAlarmManager(androidContext(), get()) }
    factoryOf(::CycleDateCalculator)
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
    factory<NotificationHelper<BudgetCycleEntry>>(OarQualifier.BudgetCycleNotifications) {
        CycleNotificationHelper(androidContext())
    }

    viewModelOf(::UpdateBudgetViewModel)
    viewModelOf(::CurrencySelectionViewModel)
    viewModelOf(::BudgetCyclesViewModel)
    viewModelOf(::CycleSelectionViewModel)
}
