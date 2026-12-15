package dev.ridill.oar.di

import dev.ridill.oar.budgetCycles.data.cycleManager.CycleAlarmManager
import dev.ridill.oar.budgetCycles.domain.cycleManager.CycleManager
import dev.ridill.oar.budgetCycles.domain.model.BudgetCycleEntry
import dev.ridill.oar.budgetCycles.presentation.notification.CycleNotificationHelper
import dev.ridill.oar.core.data.notification.NotificationHelper
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val budgetCycleModule = module {
    factory<CycleManager> { CycleAlarmManager(androidContext(), get()) }
    factory<NotificationHelper<BudgetCycleEntry>>(OarQualifier.BudgetCycleNotifications) {
        CycleNotificationHelper(androidContext())
    }
}
