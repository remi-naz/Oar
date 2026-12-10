package dev.ridill.oar.budgetCycles.domain.model

import kotlinx.datetime.LocalDate

data class CycleSelector(
    val id: Long,
    val startDate: LocalDate,
    val endDate: LocalDate,
) {
}