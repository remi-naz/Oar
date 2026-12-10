package dev.ridill.oar.schedules.domain.model

import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.model.FundMovement
import dev.ridill.oar.core.domain.util.DatePattern
import dev.ridill.oar.core.domain.util.format
import kotlinx.datetime.LocalDateTime

data class ActiveSchedule(
    val id: Long,
    val note: String?,
    val amount: Double,
    val currency: Currency,
    val type: FundMovement,
    val nextPaymentDateTime: LocalDateTime
) {

    val dayFormatted: String
        get() = nextPaymentDateTime.format(DatePattern.DayOfMonthOrdinal)
}