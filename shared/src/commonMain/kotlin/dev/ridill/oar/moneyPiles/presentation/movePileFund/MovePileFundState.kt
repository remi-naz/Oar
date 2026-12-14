package dev.ridill.oar.moneyPiles.presentation.movePileFund

import dev.ridill.oar.core.domain.util.DateUtil
import dev.ridill.oar.moneyPiles.domain.model.MoneyPileDetails
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.time.Instant

data class MovePileFundState(
    val loading: Boolean = false,
    val pile: MoneyPileDetails? = null,
    val timestamp: LocalDateTime = DateUtil.now(),
    val showDatePicker: Boolean = false,
    val showTimePicker: Boolean = false,
    val cycleDescription: String? = null,
    val selectedCycleId: Long? = null,
) {
    val timestampUtc: Instant
        get() = timestamp.toInstant(TimeZone.currentSystemDefault())
}
