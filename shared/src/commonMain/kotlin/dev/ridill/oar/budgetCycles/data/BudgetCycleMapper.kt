package dev.ridill.oar.budgetCycles.data

import dev.ridill.oar.budgetCycles.data.local.entity.BudgetCycleEntity
import dev.ridill.oar.budgetCycles.data.local.view.BudgetCycleDetailsView
import dev.ridill.oar.budgetCycles.domain.model.BudgetCycleEntry
import dev.ridill.oar.budgetCycles.domain.model.CycleHistoryEntry
import dev.ridill.oar.core.domain.model.Currency

internal fun BudgetCycleDetailsView.toEntry(): BudgetCycleEntry = BudgetCycleEntry(
    id = id,
    startDate = startDate,
    endDate = endDate,
    budget = budget,
    currency = Currency(currencyCode),
    active = active
)

internal fun BudgetCycleEntity.toEntry(active: Boolean): BudgetCycleEntry = BudgetCycleEntry(
    id = id,
    startDate = startDate,
    endDate = endDate,
    budget = budget,
    currency = Currency(currencyCode),
    active = active
)

internal fun BudgetCycleEntry.toEntity(): BudgetCycleEntity = BudgetCycleEntity(
    id = id,
    startDate = startDate,
    endDate = endDate,
    budget = budget,
    currencyCode = currency.currencyCode,
)

internal fun BudgetCycleDetailsView.toHistoryEntry(): CycleHistoryEntry = CycleHistoryEntry(
    id = id,
    startDate = startDate,
    endDate = endDate,
    budget = budget,
    currency = Currency(currencyCode),
    active = active,
    aggregate = aggregate
)