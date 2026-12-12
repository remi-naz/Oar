package dev.ridill.oar.di

import org.koin.core.module.Module

/** Every Koin module in the app, in one place for [org.koin.core.context.startKoin] and the graph test. */
val oarModules: List<Module> = listOf(
    sharedModule,
    sharedAndroidModule,
    appModule,
    accountModule,
    aggregationsModule,
    currencyModule,
    budgetCycleModule,
    dashboardModule,
    folderModule,
    moneyPileModule,
    onboardingModule,
    schedulesModule,
    settingsModule,
    statisticsModule,
    tagModule,
    transactionModule,
    workerModule,
)
