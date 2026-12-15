package dev.ridill.oar.di

import org.koin.core.module.Module

/** Every Koin module in the app, in one place for [org.koin.core.context.startKoin] and the graph test. */
internal val oarModules: List<Module> = listOf(
    sharedModule,
    sharedDataModule,
    sharedAndroidModule,
    sharedViewModelModule,
    appModule,
    accountModule,
    budgetCycleModule,
    moneyPileModule,
    schedulesModule,
    settingsModule,
    workerModule,
)
