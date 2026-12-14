package dev.ridill.oar.di

import dev.ridill.oar.statistics.presentation.StatisticsViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val statisticsModule = module {
    viewModelOf(::StatisticsViewModel)
}
