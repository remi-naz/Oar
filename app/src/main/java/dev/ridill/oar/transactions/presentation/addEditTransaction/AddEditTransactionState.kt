package dev.ridill.oar.transactions.presentation.addEditTransaction

import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.model.FundMovement
import dev.ridill.oar.core.domain.util.DateUtil
import dev.ridill.oar.core.domain.util.LocaleUtil
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.time.Instant

data class AddEditTransactionState(
    val menuOptions: Set<AddEditTxOption> = emptySet(),
    val currency: Currency = LocaleUtil.defaultCurrency,
    val isLoading: Boolean = false,
    val fundMovement: FundMovement = FundMovement.OUT,
    val isAmountInputAnExpression: Boolean = false,
    val amountRecommendations: List<Long> = emptyList(),
    val timestamp: LocalDateTime = DateUtil.now(),
    val showDatePicker: Boolean = false,
    val showTimePicker: Boolean = false,
    val isTransactionExcluded: Boolean = false,
    val selectedTagId: Long? = null,
    val showDeleteConfirmation: Boolean = false,
    val linkedFolderName: String? = null,
    val cycleDescription: String? = null,
    val selectedCycleId: Long? = null,
) {
    val timestampUtc: Instant
        get() = timestamp.toInstant(TimeZone.currentSystemDefault())
}