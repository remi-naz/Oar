package dev.ridill.oar.budgetCycles.domain.cycleManager

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dev.ridill.oar.budgetCycles.data.cycleManager.postCycleCompleted
import dev.ridill.oar.budgetCycles.domain.model.BudgetCycleEntry
import dev.ridill.oar.budgetCycles.domain.model.BudgetCycleError
import dev.ridill.oar.budgetCycles.domain.repository.BudgetCycleRepository
import dev.ridill.oar.core.data.notification.NotificationHelper
import dev.ridill.oar.core.domain.service.NumberFormatter
import dev.ridill.oar.core.domain.util.logD
import dev.ridill.oar.core.domain.util.logI
import dev.ridill.oar.core.domain.util.logW

private const val TAG = "CycleCatchUpWorker"

/**
 * Safety net for a lost cycle-completion alarm (force stop, OEM battery management, etc).
 * Completes the active cycle if it is overdue, otherwise re-schedules its alarm.
 */
class CycleCatchUpWorker internal constructor(
    private val appContext: Context,
    workerParams: WorkerParameters,
    private val repo: BudgetCycleRepository,
    private val notificationHelper: NotificationHelper<BudgetCycleEntry>,
    private val numberFormatter: NumberFormatter
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result {
        logI(TAG) { "$TAG started, attempt = $runAttemptCount" }
        val overdueCycleId = repo.getActiveCycle()?.id
        return when (val result = repo.completeOverdueCycleIfAny()) {
            is dev.ridill.oar.core.domain.model.Result.Success -> {
                val summary = result.data
                logI(TAG) { "$TAG succeeded, overdue cycle completed = ${summary != null}" }
                if (summary != null && overdueCycleId != null) {
                    notificationHelper.postCycleCompleted(appContext, overdueCycleId, summary, numberFormatter)
                }
                Result.success()
            }

            is dev.ridill.oar.core.domain.model.Result.Error -> when (result.error) {
                // Completed by the alarm or manually in the meantime
                BudgetCycleError.CYCLE_NOT_ACTIVE -> {
                    logD(TAG) { "$TAG: cycle already completed" }
                    Result.success()
                }

                else -> {
                    logW(TAG) { "$TAG retrying, attempt = $runAttemptCount, error = ${result.error}" }
                    Result.retry()
                }
            }
        }
    }
}
