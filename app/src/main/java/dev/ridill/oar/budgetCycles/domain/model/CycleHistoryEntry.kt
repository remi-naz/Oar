package dev.ridill.oar.budgetCycles.domain.model

import dev.ridill.oar.core.domain.model.Currency
import kotlinx.datetime.LocalDate
import kotlin.math.absoluteValue

data class CycleHistoryEntry(
    val id: Long,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val budget: Long,
    val currency: Currency,
    val active: Boolean,
    val aggregate: Double
) {

    val isWithinBudget: Boolean
        get() = aggregate <= budget.toDouble()
}