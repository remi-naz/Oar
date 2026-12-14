package dev.ridill.oar.moneyPiles.data.local.view

import androidx.room.DatabaseView
import dev.ridill.oar.core.domain.model.EntityIds
import dev.ridill.oar.moneyPiles.domain.model.PileContributionMode
import dev.ridill.oar.moneyPiles.domain.model.PileIcon
import dev.ridill.oar.moneyPiles.domain.model.PileReminderBehavior
import dev.ridill.oar.moneyPiles.domain.model.PileReminderCadence
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

@DatabaseView(
    value = """
        SELECT 
        pile.id AS id,
        pile.name AS name,
        pile.icon AS icon,
        pile.color AS color,
        pile.contribution_mode AS contributionMode,
        pile.reminder_cadence AS reminderCadence,
        pile.reminder_behavior AS reminderBehavior,
        pile.locked AS locked,
        pile.currency_code AS currencyCode,
        pile.target_remaining_amount AS remainingAmount,
        pile.target_date AS targetDate,
        pile.created_timestamp AS createdTimestamp,
        pile.completion_timestamp AS completionTimestamp,
        IFNULL(SUM(
            CASE
                WHEN tx.movement = 'OUT' THEN -tx.amount
                WHEN tx.movement = 'IN' THEN tx.amount
            END
        ), 0) as aggregate
        FROM money_pile_table pile
        LEFT JOIN money_pile_transactions_table tx ON (pile.id = tx.pile_id and tx.locked = 0)
        GROUP BY pile.id
    """,
    viewName = "money_pile_aggregate_view"
)
data class MoneyPileAggregateView(
    val id: Long = EntityIds.DEFAULT_ID_LONG,
    val name: String,
    val icon: PileIcon,
    val color: Int,
    val contributionMode: PileContributionMode,
    val reminderCadence: PileReminderCadence,
    val reminderBehavior: PileReminderBehavior,
    val locked: Boolean,
    val currencyCode: String,
    val remainingAmount: Double?,
    val targetDate: LocalDate?,
    val createdTimestamp: LocalDateTime,
    val completionTimestamp: LocalDateTime?,
    val aggregate: Double,
)
