package dev.ridill.oar.moneyPiles.domain.pileReminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dev.ridill.oar.core.domain.notification.NotificationHelper
import dev.ridill.oar.core.domain.util.DateUtil
import dev.ridill.oar.core.domain.util.logI
import dev.ridill.oar.di.OarQualifier
import dev.ridill.oar.moneyPiles.domain.model.MoneyPileDetails
import dev.ridill.oar.moneyPiles.domain.repository.PileReminderRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class PileReminderReceiver : BroadcastReceiver(), KoinComponent {

    private val applicationScope: CoroutineScope by inject(OarQualifier.ApplicationScope)

    private val repo: PileReminderRepository by inject()

    private val notificationHelper: NotificationHelper<MoneyPileDetails> by inject(OarQualifier.PileReminderNotifications)

    private val pileReminder: PileReminder by inject()

    override fun onReceive(context: Context?, intent: Intent?) {
        logI(PileReminderReceiver::class.simpleName) { "onReceive() called" }
        if (intent?.action != PileReminder.ACTION) return
        val id = intent.getLongExtra(PileReminder.EXTRA_PILE_ID, -1L)
            .takeIf { it > -1L }
            ?: return

        val pendingResult = goAsync()
        applicationScope.launch {
            try {
                handleReminder(id)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun handleReminder(id: Long) {
        logI(PileReminderReceiver::class.simpleName) { "handleReminder() called with: id = $id" }
        val pile = repo.getPileDetails(id) ?: return
        if (pile.completionTimestamp != null) {
            pileReminder.cancel(id)
            return
        }

        val nextReminder = pile.reminderCadence.nextReminderFrom(DateUtil.now())
        repo.recordReminderFired(pile, nextReminder)

        notificationHelper.postNotification(id = pile.id.hashCode(), data = pile)
        pileReminder.setReminder(pile.copy(nextReminderTimestamp = nextReminder))
    }
}
