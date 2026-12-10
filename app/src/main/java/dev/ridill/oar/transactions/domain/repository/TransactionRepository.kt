package dev.ridill.oar.transactions.domain.repository

import androidx.paging.PagingData
import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.model.EntityIds
import dev.ridill.oar.core.domain.model.FundMovement
import dev.ridill.oar.core.domain.util.DateUtil
import dev.ridill.oar.core.domain.util.Empty
import dev.ridill.oar.transactions.domain.model.DateSeparatedTransactionEntryUiModel
import dev.ridill.oar.transactions.domain.model.Transaction
import dev.ridill.oar.transactions.domain.model.TransactionEntryUiModel
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime

interface TransactionRepository {
    fun getTransactionEntriesPaged(
        query: String? = String.Empty,
        cycleIds: Set<Long>? = null,
        type: FundMovement? = null,
        showExcluded: Boolean = true,
        tagIds: Set<Long>? = null,
        folderId: Long? = null,
        currency: Currency? = null
    ): Flow<PagingData<TransactionEntryUiModel>>

    fun getDateSeparatedTransactionEntriesPaged(
        query: String? = String.Empty,
        cycleIds: Set<Long>? = null,
        type: FundMovement? = null,
        showExcluded: Boolean = true,
        tagIds: Set<Long>? = null,
        folderId: Long? = null,
        currency: Currency? = null
    ): Flow<PagingData<DateSeparatedTransactionEntryUiModel>>

    suspend fun saveTransaction(
        cycleId: Long,
        amount: Double,
        id: Long = EntityIds.DEFAULT_ID_LONG,
        note: String? = null,
        timestamp: LocalDateTime = DateUtil.now(),
        type: FundMovement = FundMovement.OUT,
        tagId: Long? = null,
        folderId: Long? = null,
        scheduleId: Long? = null,
        excluded: Boolean = false,
        currency: Currency? = null
    ): Transaction

    suspend fun deleteById(vararg ids: Long)
    suspend fun toggleExcluded(id: Long, excluded: Boolean)
}