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
