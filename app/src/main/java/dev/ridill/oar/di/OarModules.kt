package dev.ridill.oar.di

import org.koin.core.module.Module

/** Every Koin module in the app, in one place for [org.koin.core.context.startKoin] and the graph test. */
val oarModules: List<Module> = listOf(
    sharedModule,
    sharedDataModule,
    sharedAndroidModule,
    appModule,
    accountModule,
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
