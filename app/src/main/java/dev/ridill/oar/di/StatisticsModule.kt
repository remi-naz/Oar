package dev.ridill.oar.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.ridill.oar.aggregations.data.local.AggregationsDao
import dev.ridill.oar.budgetCycles.domain.repository.BudgetCycleRepository
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.statistics.data.local.StatisticsCardDao
import dev.ridill.oar.statistics.data.repository.StatisticsRepositoryImpl
import dev.ridill.oar.statistics.domain.repository.StatisticsRepository
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module
import dev.ridill.oar.statistics.presentation.StatisticsViewModel
import org.koin.core.module.dsl.viewModelOf

@Module
@InstallIn(SingletonComponent::class)
object StatisticsModule {

    @Provides
    fun provideStatisticsCardDao(db: OarDatabase): StatisticsCardDao = db.statisticsCardDao()

    @Provides
    fun provideStatisticsRepository(
        dao: AggregationsDao,
        cardDao: StatisticsCardDao,
        cycleRepo: BudgetCycleRepository
    ): StatisticsRepository = StatisticsRepositoryImpl(
        dao = dao,
        cardDao = cardDao,
        cycleRepo = cycleRepo
    )
}

val statisticsModule = module {
    factory { get<OarDatabase>().statisticsCardDao() }
    factoryOf(::StatisticsRepositoryImpl) bind StatisticsRepository::class

    viewModelOf(::StatisticsViewModel)
}
