package dev.ridill.oar.budgetCycles.data.cycleManager

import dev.ridill.oar.budgetCycles.domain.cycleManager.CycleManager
import dev.ridill.oar.budgetCycles.domain.model.BudgetCycleError
import dev.ridill.oar.core.domain.model.Result
import dev.ridill.oar.core.domain.util.logD
import kotlinx.datetime.LocalDateTime

/**
 * [CycleManager] for iOS, which can't run code at a set time in the background. Nothing is
 * scheduled: an overdue cycle is completed when the app starts or returns to the foreground
 * (`IosReminderCatchUp.completeOverdueCycle`), as Android's daily catch-up worker does for a
 * missed alarm.
 */
internal class IosCycleManager : CycleManager {

    override fun cancelCycleCompletion(cycleId: Long) = Unit

    override fun scheduleCycleCompletion(
        cycleId: Long,
        endDate: LocalDateTime
    ): Result<Unit, BudgetCycleError> {
        logD(CycleManager::class.simpleName) { "Cycle ID = $cycleId completes on the first launch after $endDate" }
        return Result.Success(Unit)
    }
}
