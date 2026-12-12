package dev.ridill.oar.schedules.domain.model

import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.model.EntityIds
import dev.ridill.oar.core.domain.model.FundMovement
import dev.ridill.oar.core.domain.util.Zero
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Serializable
data class Schedule(
    val id: Long,
    val amount: Double,
    val note: String?,
    val currencyCode: String,
    val type: FundMovement,
    val tagId: Long?,
    val folderId: Long?,
    val repetition: ScheduleRepetition,
    val nextPaymentTimestamp: LocalDateTime?,
    val lastPaymentTimestamp: LocalDateTime?,
    /**
     * The due date/time as originally set by the user (e.g. the 31st of the month), kept
     * unchanged as [nextPaymentTimestamp] advances automatically on each payment. Used to
     * recover the intended day-of-month/day-of-year after it gets clamped by a shorter
     * calendar period (e.g. February), instead of permanently losing it.
     */
    val originalDueDate: LocalDateTime?
) {
    val currency: Currency
        get() = Currency(currencyCode)

    companion object {
        fun new(currency: Currency) = Schedule(
            id = EntityIds.DEFAULT_ID_LONG,
            amount = Double.Zero,
            note = null,
            currencyCode = currency.currencyCode,
            type = FundMovement.OUT,
            tagId = null,
            folderId = null,
            repetition = ScheduleRepetition.NO_REPEAT,
            nextPaymentTimestamp = null,
            lastPaymentTimestamp = null,
            originalDueDate = null
        )
    }
}