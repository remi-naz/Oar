package dev.ridill.oar.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.ridill.oar.aggregations.data.local.AggregationsDao
import dev.ridill.oar.aggregations.data.repository.AggregationsRepositoryImpl
import dev.ridill.oar.aggregations.domain.repository.AggregationsRepository
import dev.ridill.oar.core.data.db.OarDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

@Module
@InstallIn(SingletonComponent::class)
object AggregationsModule {

    @Provides
    fun provideAggregationsDao(database: OarDatabase): AggregationsDao = database.aggregationDao()

    @Provides
    fun provideAggregationsRepository(
        aggregationsDao: AggregationsDao
    ): AggregationsRepository = AggregationsRepositoryImpl(
        dao = aggregationsDao
    )
}

val aggregationsModule = module {
    factory { get<OarDatabase>().aggregationDao() }
    factoryOf(::AggregationsRepositoryImpl) bind AggregationsRepository::class
}
