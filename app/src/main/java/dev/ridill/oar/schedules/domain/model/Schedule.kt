package dev.ridill.oar.schedules.domain.model

import android.os.Parcelable
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.model.FundMovement
import dev.ridill.oar.core.domain.util.LocaleUtil
import dev.ridill.oar.core.domain.util.Zero
import kotlinx.datetime.LocalDateTime
import kotlinx.parcelize.Parcelize

@Parcelize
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
) : Parcelable {
    val currency: Currency
        get() = Currency(currencyCode)

    companion object {
        val DEFAULT = Schedule(
            id = OarDatabase.DEFAULT_ID_LONG,
            amount = Double.Zero,
            note = null,
            currencyCode = LocaleUtil.defaultCurrency.currencyCode,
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