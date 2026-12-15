package dev.ridill.oar.budgetCycles.data.cycleManager

import android.content.Context
import androidx.core.app.NotificationCompat
import dev.ridill.oar.R
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.error_failed_to_start_cycle
import dev.ridill.oar.budgetCycles.domain.model.BudgetCycleEntry
import dev.ridill.oar.budgetCycles.domain.model.BudgetCycleSummary
import dev.ridill.oar.core.data.notification.NotificationHelper
import dev.ridill.oar.core.domain.service.NumberFormatter
import dev.ridill.oar.core.ui.resources.labelRes
import org.jetbrains.compose.resources.getString

internal suspend fun NotificationHelper<BudgetCycleEntry>.postCycleCompleted(
    context: Context,
    cycleId: Long,
    summary: BudgetCycleSummary,
    numberFormatter: NumberFormatter
) {
    val aggregateLabel = getString(summary.aggregateType.labelRes)
    postNotification(cycleId.hashCode()) {
        this.setContentTitle(context.getString(R.string.cycle_completed))
        this.setStyle(
            NotificationCompat.BigTextStyle()
                .setBigContentTitle(context.getString(R.string.cycle_completed))
                .setSummaryText(
                    context.getString(
                        R.string.cycle_summary,
                        aggregateLabel,
                        numberFormatter.currency(summary.aggregateAmount, summary.currency)
                    )
                )
        )
    }
}

internal suspend fun NotificationHelper<BudgetCycleEntry>.postCycleStartFailed(
    context: Context,
    cycleId: Long
) {
    val title = getString(Res.string.error_failed_to_start_cycle)
    postNotification(cycleId.hashCode()) {
        this.setContentTitle(title)
    }
}
