package dev.ridill.oar.transactions.domain.model

import android.os.Parcelable
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.model.FundMovement
import dev.ridill.oar.core.domain.util.DateUtil
import dev.ridill.oar.core.domain.util.Empty
import dev.ridill.oar.core.domain.util.LocaleUtil
import kotlinx.datetime.LocalDateTime
import kotlinx.parcelize.Parcelize

@Parcelize
data class Transaction(
    val id: Long,
    val amount: String,
    val note: String,
    val currencyCode: String,
    val timestamp: LocalDateTime,
    val type: FundMovement,
    val tagId: Long?,
    val folderId: Long?,
    val scheduleId: Long?,
    val excluded: Boolean,
    val cycleId: Long
) : Parcelable {
    val currency: Currency
        get() = Currency(currencyCode)

    companion object {
        val DEFAULT = Transaction(
            id = OarDatabase.DEFAULT_ID_LONG,
            amount = String.Empty,
            note = String.Empty,
            timestamp = DateUtil.now(),
            type = FundMovement.OUT,
            currencyCode = LocaleUtil.defaultCurrency.currencyCode,
            tagId = null,
            folderId = null,
            excluded = false,
            scheduleId = null,
            cycleId = OarDatabase.INVALID_ID_LONG
        )
    }
}