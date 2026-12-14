package dev.ridill.oar.di

import dev.ridill.oar.core.data.db.AndroidDatabaseCleaner
import dev.ridill.oar.core.data.db.DatabaseCleaner
import dev.ridill.oar.core.data.service.JdkCurrencyInfoProvider
import dev.ridill.oar.core.data.service.JdkDateFormatter
import dev.ridill.oar.core.data.service.JdkNumberFormatter
import dev.ridill.oar.core.data.service.JdkUnicodeNormalizer
import dev.ridill.oar.core.domain.service.CurrencyInfoProvider
import dev.ridill.oar.core.domain.service.DateFormatter
import dev.ridill.oar.core.domain.service.NumberFormatter
import dev.ridill.oar.core.domain.service.UnicodeNormalizer
import org.koin.dsl.module

/** Android (JVM) implementations of the shared services. */
val sharedAndroidModule = module {
    // Lambdas, not singleOf: the formatters' locale parameters have defaults Koin can't supply
    single<CurrencyInfoProvider> { JdkCurrencyInfoProvider() }
    single<NumberFormatter> { JdkNumberFormatter(get()) }
    single<DateFormatter> { JdkDateFormatter() }
    factory<UnicodeNormalizer> { JdkUnicodeNormalizer() }
    factory<DatabaseCleaner> { AndroidDatabaseCleaner(get()) }
}
