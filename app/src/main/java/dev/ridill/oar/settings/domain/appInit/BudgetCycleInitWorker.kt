package dev.ridill.oar.settings.domain.appInit

import android.content.Context
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import dev.ridill.oar.R
import dev.ridill.oar.budgetCycles.data.cycleManager.postCycleCompleted
import dev.ridill.oar.budgetCycles.domain.model.BudgetCycleEntry
import dev.ridill.oar.budgetCycles.domain.repository.BudgetCycleRepository
import dev.ridill.oar.core.data.notification.NotificationHelper
import dev.ridill.oar.core.domain.service.NumberFormatter
import dev.ridill.oar.core.domain.util.logI
import dev.ridill.oar.core.domain.util.logW
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val TAG = "BudgetCycleInitWorker"

class BudgetCycleInitWorker internal constructor(
    private val appContext: Context,
    workerParams: WorkerParameters,
    private val repo: BudgetCycleRepository,
    private val notificationHelper: NotificationHelper<BudgetCycleEntry>,
    private val numberFormatter: NumberFormatter
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        startForeground()
        logI(TAG) { "$TAG started, attempt = $runAttemptCount" }
        // Close an overdue cycle first so the user still gets the completion summary
        val overdueCycleId = repo.getActiveCycle()?.id
        val overdueResult = repo.completeOverdueCycleIfAny()
        if (overdueResult is dev.ridill.oar.core.domain.model.Result.Success) {
            val summary = overdueResult.data
            if (summary != null && overdueCycleId != null)
                notificationHelper.postCycleCompleted(appContext, overdueCycleId, summary, numberFormatter)
        }
        if (overdueResult is dev.ridill.oar.core.domain.model.Result.Error) {
            logW(TAG) { "Completing overdue cycle failed: ${overdueResult.error}" }
        }
        val result = repo.scheduleLastCycleOrNew()
        return@withContext when (result) {
            is dev.ridill.oar.core.domain.model.Result.Error -> {
                logW(TAG) { "$TAG retrying, attempt = $runAttemptCount, error = ${result.error}" }
                Result.retry()
            }

            is dev.ridill.oar.core.domain.model.Result.Success -> {
                logI(TAG) { "$TAG succeeded" }
                Result.success()
            }
        }
    }

    private suspend fun startForeground() {
        val notification = notificationHelper.buildBaseNotification()
            .setContentTitle(appContext.getString(R.string.starting_cycle))
            .setProgress(100, 0, true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            setForeground(
                ForegroundInfo(
                    AppInitWorkManager.RESTORE_WORKER_NOTIFICATION_ID.hashCode(),
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )
            )
        } else {
            setForeground(
                ForegroundInfo(
                    AppInitWorkManager.APP_INIT_NOTIFICATION_ID.hashCode(),
                    notification
                )
            )
        }
    }
}