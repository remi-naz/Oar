package dev.ridill.oar.di

import dev.ridill.oar.dashboard.data.repository.DashboardRepositoryImpl
import dev.ridill.oar.dashboard.domain.repository.DashboardRepository
import dev.ridill.oar.dashboard.presentation.DashboardViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val dashboardModule = module {
    factoryOf(::DashboardRepositoryImpl) bind DashboardRepository::class

    viewModelOf(::DashboardViewModel)
}
