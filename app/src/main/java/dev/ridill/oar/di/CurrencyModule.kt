package dev.ridill.oar.di

import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.data.service.JdkCurrencyInfoProvider
import dev.ridill.oar.core.data.service.JdkDateFormatter
import dev.ridill.oar.core.data.service.JdkNumberFormatter
import dev.ridill.oar.core.domain.service.CurrencyInfoProvider
import dev.ridill.oar.core.domain.service.DateFormatter
import dev.ridill.oar.core.domain.service.NumberFormatter
import dev.ridill.oar.settings.data.repository.CurrencyRepositoryImpl
import dev.ridill.oar.settings.domain.repositoty.CurrencyRepository
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module

val currencyModule = module {
    factory { get<OarDatabase>().currencyListDao() }
    factoryOf(::CurrencyRepositoryImpl) bind CurrencyRepository::class
    single<CurrencyInfoProvider> { JdkCurrencyInfoProvider() }
    single<NumberFormatter> { JdkNumberFormatter(get()) }
    single<DateFormatter> { JdkDateFormatter() }
}
