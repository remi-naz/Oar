package dev.ridill.oar.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.settings.data.local.CurrencyListDao
import dev.ridill.oar.settings.data.repository.CurrencyRepositoryImpl
import dev.ridill.oar.settings.domain.repositoty.CurrencyRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

@Module
@InstallIn(SingletonComponent::class)
object CurrencyModule {

    @Provides
    fun provideCurrencyDao(database: OarDatabase): CurrencyListDao =
        database.currencyListDao()

    @Provides
    fun provideCurrencyPreferenceRepository(
        currencyListDao: CurrencyListDao
    ): CurrencyRepository = CurrencyRepositoryImpl(
        currencyListDao = currencyListDao
    )
}

val currencyModule = module {
    factory { get<OarDatabase>().currencyListDao() }
    factoryOf(::CurrencyRepositoryImpl) bind CurrencyRepository::class
}
