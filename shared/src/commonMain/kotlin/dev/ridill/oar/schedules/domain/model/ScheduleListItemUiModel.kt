package dev.ridill.oar.schedules.domain.model

import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.model.FundMovement
import dev.ridill.oar.core.domain.model.UiText
import kotlinx.datetime.LocalDateTime

sealed class ScheduleListItemUiModel {
    data class ScheduleItem(
        val id: Long,
        val amount: Double,
        val note: String?,
        val type: FundMovement,
        val currency: Currency,
        val repetition: ScheduleRepetition,
        val lastPaymentTimestamp: LocalDateTime?,
        val nextPaymentTimestamp: LocalDateTime?,
        val canMarkPaid: Boolean
    ) : ScheduleListItemUiModel()

    data class TypeSeparator(val label: UiText) : ScheduleListItemUiModel()
}