package dev.ridill.oar.di

import dev.ridill.oar.budgetCycles.domain.util.CycleDateCalculator
import dev.ridill.oar.core.domain.logging.LogRedactor
import dev.ridill.oar.core.domain.service.ExpEvalService
import dev.ridill.oar.core.domain.util.EventBus
import dev.ridill.oar.schedules.domain.util.ScheduleDateCalculator
import dev.ridill.oar.tags.domain.util.EditDistance
import dev.ridill.oar.tags.domain.util.FuzzyTagScorer
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

/** Definitions for domain classes in commonMain. Platform implementations live in each target's module. */
val sharedModule = module {
    factoryOf(::ExpEvalService)
    factoryOf(::LogRedactor)

    // Koin keys definitions by class, so this one definition serves every EventBus<T>.
    // Each injection gets its own bus, as with Hilt's unscoped providers.
    factory { EventBus<Any?>() }

    factoryOf(::CycleDateCalculator)
    factoryOf(::ScheduleDateCalculator)
    factoryOf(::EditDistance)
    factoryOf(::FuzzyTagScorer)
}
