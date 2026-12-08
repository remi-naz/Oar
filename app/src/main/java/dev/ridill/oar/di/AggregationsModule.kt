package dev.ridill.oar.di

import dev.ridill.oar.aggregations.data.repository.AggregationsRepositoryImpl
import dev.ridill.oar.aggregations.domain.repository.AggregationsRepository
import dev.ridill.oar.core.data.db.OarDatabase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module

val aggregationsModule = module {
    factory { get<OarDatabase>().aggregationDao() }
    factoryOf(::AggregationsRepositoryImpl) bind AggregationsRepository::class
}
