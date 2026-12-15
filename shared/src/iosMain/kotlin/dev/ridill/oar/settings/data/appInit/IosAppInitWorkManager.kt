package dev.ridill.oar.settings.data.appInit

import dev.ridill.oar.budgetCycles.domain.repository.BudgetCycleRepository
import dev.ridill.oar.core.data.reminders.IosReminderCatchUp
import dev.ridill.oar.core.domain.model.Result
import dev.ridill.oar.core.domain.util.logE
import dev.ridill.oar.core.domain.util.logI
import dev.ridill.oar.core.domain.util.logW
import dev.ridill.oar.core.domain.util.rethrowIfCoroutineCancellation
import dev.ridill.oar.settings.domain.appInit.AppInitWorkManager
import dev.ridill.oar.settings.domain.repositoty.CurrencyRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * [AppInitWorkManager] for iOS, which has no WorkManager. Each job runs at once on the application
 * scope, one at a time, and does what the Android worker of the same name does. A job that fails
 * is not retried: the same work runs again on the next launch.
 */
internal class IosAppInitWorkManager(
    private val currencyRepo: CurrencyRepository,
    private val cycleRepo: BudgetCycleRepository,
    private val catchUp: IosReminderCatchUp,
    private val applicationScope: CoroutineScope
) : AppInitWorkManager {

    private val mutex = Mutex()

    /** As `CurrencyInitWorker`. */
    override fun startAppInitWorker() = run("currency init") {
        currencyRepo.initCurrenciesList()
    }

    /** As `CycleCatchUpWorker`. */
    override fun startCycleCatchUpWorker() = run("cycle catch-up") {
        catchUp.completeOverdueCycle()
    }

    /** Nothing to schedule: the host app runs the catch-up each time it comes to the foreground. */
    override fun scheduleDailyCycleCatchUp() = Unit

    /** As the restore chain without its backup step, since iOS has no Drive backup yet. */
    override fun startConfigRestoreWorkers() = startAlarmsAndReminderInitWorkers()

    /** As `BudgetCycleInitWorker` followed by the two reminder restore workers. */
    override fun startAlarmsAndReminderInitWorkers() = run("cycle and reminder init") {
        catchUp.completeOverdueCycle()
        when (val result = cycleRepo.scheduleLastCycleOrNew()) {
            is Result.Success -> logI(TAG) { "Cycle scheduled" }
            is Result.Error -> logW(TAG) { "Scheduling cycle failed: ${result.error}" }
        }
        catchUp.recordDuePileReminders()
        catchUp.reRegisterReminders()
    }

    private fun run(name: String, block: suspend () -> Unit) {
        applicationScope.launch {
            mutex.withLock {
                try {
                    block()
                    logI(TAG) { "$name done" }
                } catch (t: Throwable) {
                    t.rethrowIfCoroutineCancellation()
                    logE(t, TAG) { "$name failed" }
                }
            }
        }
    }

    private companion object {
        const val TAG = "IosAppInitWorkManager"
    }
}
