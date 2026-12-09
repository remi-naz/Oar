package dev.ridill.oar.di

import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.statistics.data.repository.StatisticsRepositoryImpl
import dev.ridill.oar.statistics.domain.repository.StatisticsRepository
import dev.ridill.oar.statistics.presentation.StatisticsViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val statisticsModule = module {
    factory { get<OarDatabase>().statisticsCardDao() }
    factoryOf(::StatisticsRepositoryImpl) bind StatisticsRepository::class

    viewModelOf(::StatisticsViewModel)
}
