package dev.ridill.oar.budgetCycles.domain.model

import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.folders.domain.model.AggregateType

data class BudgetCycleSummary(
    val aggregateAmount: Double,
    val aggregateType: AggregateType,
    val currency: Currency
)