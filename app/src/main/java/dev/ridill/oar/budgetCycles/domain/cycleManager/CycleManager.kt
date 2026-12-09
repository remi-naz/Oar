package dev.ridill.oar.budgetCycles.domain.cycleManager

import dev.ridill.oar.budgetCycles.domain.model.BudgetCycleError
import dev.ridill.oar.core.domain.model.Result
import kotlinx.datetime.LocalDateTime

interface CycleManager {
    companion object {
        const val EXTRA_CYCLE_ID = "EXTRA_CYCLE_ID"
    }

    fun cancelCycleCompletion(cycleId: Long)

    fun scheduleCycleCompletion(
        cycleId: Long,
        endDate: LocalDateTime
    ): Result<Unit, BudgetCycleError>
}