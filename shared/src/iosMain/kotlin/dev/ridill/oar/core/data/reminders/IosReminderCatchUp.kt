package dev.ridill.oar.core.data.reminders

import dev.ridill.oar.budgetCycles.domain.repository.BudgetCycleRepository
import dev.ridill.oar.core.domain.model.Result
import dev.ridill.oar.core.domain.util.DateUtil
import dev.ridill.oar.core.domain.util.logI
import dev.ridill.oar.core.domain.util.logW
import dev.ridill.oar.moneyPiles.data.local.MoneyPileDao
import dev.ridill.oar.moneyPiles.data.toMoneyPileDetails
import dev.ridill.oar.moneyPiles.domain.model.MoneyPileDetails
import dev.ridill.oar.moneyPiles.domain.repository.PileReminderRepository
import dev.ridill.oar.schedules.domain.repository.SchedulesRepository
import kotlinx.datetime.LocalDateTime

/**
 * What Android's receivers and workers do in the background, done on iOS when the app starts or
 * returns to the foreground, since iOS runs no app code when a notification fires or the device
 * boots.
 */
internal class IosReminderCatchUp(
    private val cycleRepo: BudgetCycleRepository,
    private val schedulesRepo: SchedulesRepository,
    private val pileReminderRepo: PileReminderRepository,
    private val pileDao: MoneyPileDao
) {

    /** Completes the active cycle if its end date has passed, as `CycleCatchUpWorker` does. */
    suspend fun completeOverdueCycle() {
        when (val result = cycleRepo.completeOverdueCycleIfAny()) {
            is Result.Success -> logI(TAG) { "Overdue cycle completed = ${result.data != null}" }
            is Result.Error -> logW(TAG) { "Cycle catch-up failed: ${result.error}" }
        }
    }

    /**
     * Records each pile reminder that came due while the app was not running, as
     * `PileReminderReceiver` does when its alarm fires: auto-adds the amount where the pile asks
     * for it and moves the reminder on from now. A reminder missed several times is recorded once,
     * as on Android after the device was off.
     */
    suspend fun recordDuePileReminders() {
        val piles = pileDao.getPilesWithActiveReminders().map { it.toMoneyPileDetails() }
        duePileReminders(piles, DateUtil.now()).forEach { (pile, nextReminder) ->
            pileReminderRepo.recordReminderFired(pile, nextReminder)
        }
    }

    /** Sets every future reminder again, as the boot and time receivers do on Android. */
    suspend fun reRegisterReminders() {
        schedulesRepo.setAllFutureScheduleReminders()
        pileReminderRepo.setAllFuturePileReminders()
    }

    private companion object {
        const val TAG = "IosReminderCatchUp"
    }
}

/** The open piles whose reminder is due at [now], each with its next reminder counted from [now]. */
internal fun duePileReminders(
    piles: List<MoneyPileDetails>,
    now: LocalDateTime
): List<Pair<MoneyPileDetails, LocalDateTime?>> = piles
    .filter { pile -> pile.completionTimestamp == null }
    .filter { pile -> pile.nextReminderTimestamp?.let { it <= now } == true }
    .map { pile -> pile to pile.reminderCadence.nextReminderFrom(now) }
