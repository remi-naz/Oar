package dev.ridill.oar.budgetCycles.domain.repository

import androidx.paging.PagingData
import dev.ridill.oar.budgetCycles.domain.model.BudgetCycleConfig
import dev.ridill.oar.budgetCycles.domain.model.BudgetCycleEntry
import dev.ridill.oar.budgetCycles.domain.model.BudgetCycleError
import dev.ridill.oar.budgetCycles.domain.model.BudgetCycleSummary
import dev.ridill.oar.budgetCycles.domain.model.CycleDurationUnit
import dev.ridill.oar.budgetCycles.domain.model.CycleHistoryEntry
import dev.ridill.oar.budgetCycles.domain.model.CycleSelector
import dev.ridill.oar.budgetCycles.domain.model.CycleStartDay
import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.model.Result
import dev.ridill.oar.core.domain.util.Empty
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.YearMonth
import kotlin.coroutines.cancellation.CancellationException

interface BudgetCycleRepository {
    fun getActiveCycleFlow(): Flow<BudgetCycleEntry?>
    suspend fun getActiveCycle(): BudgetCycleEntry?

    @Throws(NoActiveCycleThrowable::class, CancellationException::class)
    suspend fun requireActiveCycle(): BudgetCycleEntry
    suspend fun getCycleConfig(): BudgetCycleConfig

    suspend fun updateCycleConfig(
        budget: Long,
        currency: Currency,
        startDay: CycleStartDay,
        duration: Long,
        durationUnit: CycleDurationUnit
    )

    suspend fun updateBudgetForActiveCycle(value: Long)
    suspend fun updateCurrencyForActiveCycle(currency: Currency)
    suspend fun getLastCycle(): BudgetCycleEntry?
    fun scheduleCycleCompletion(cycle: BudgetCycleEntry): Result<Unit, BudgetCycleError>
    suspend fun scheduleLastCycleOrNew(): Result<Unit, BudgetCycleError>

    /**
     * Completes the active cycle if its end date has already passed (e.g. its alarm was lost),
     * following the same rules as a late alarm or manual completion. Otherwise makes sure the
     * active cycle's alarm is scheduled.
     *
     * @return the summary of the completed cycle, or null when nothing needed completing.
     */
    suspend fun completeOverdueCycleIfAny(): Result<BudgetCycleSummary?, BudgetCycleError>

    suspend fun createNewCycleAndScheduleCompletion(
        month: YearMonth,
        startNow: Boolean = false
    ): Result<Unit, BudgetCycleError>

    suspend fun createCycleEntryFromConfigForMonth(
        month: YearMonth,
        startNow: Boolean = false
    ): BudgetCycleEntry

    suspend fun updateConfigAndCreateNewCycle(
        budget: Long,
        currency: Currency,
        startDay: CycleStartDay,
        month: YearMonth,
        duration: Long,
        durationUnit: CycleDurationUnit,
        startNow: Boolean = false
    ): Result<Unit, BudgetCycleError>

    suspend fun completeCycleNowAndStartNext(id: Long): Result<BudgetCycleSummary, BudgetCycleError>
    fun getCycleByIdFlow(id: Long): Flow<BudgetCycleEntry?>

    suspend fun getCyclesSelectorsPagingData(
        query: String = String.Empty
    ): Flow<PagingData<CycleSelector>>

    fun getActiveCycleDetails(): Flow<CycleHistoryEntry?>
    fun getCompletedCycleDetails(): Flow<PagingData<CycleHistoryEntry>>
}

internal class NoActiveCycleThrowable : IllegalStateException()

internal class CycleEntryCreationFailedThrowable(entity: BudgetCycleEntry) :
    IllegalStateException("Failed to create cycle entity $entity")

internal class CycleNotFoundThrowable(val id: Long) :
    IllegalStateException("Cycle not found for ID = $id")

internal class CycleNotActiveThrowable(val id: Long) :
    IllegalStateException("Cycle with ID = $id is not ACTIVE")

internal class IllegalCycleThrowable : IllegalStateException("Illegal cycle")
