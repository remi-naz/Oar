package dev.ridill.oar.transactions.domain.repository

import androidx.paging.PagingData
import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.model.FundMovement
import dev.ridill.oar.transactions.domain.model.DateSeparatedTransactionEntryUiModel
import dev.ridill.oar.transactions.domain.model.TransactionEntryUiModel
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime

internal interface AllTransactionsRepository {
    fun getAllTransactionsPaged(
        cycleIds: Set<Long>? = null,
        fundMovement: FundMovement? = null,
        showExcluded: Boolean = true,
        tagIds: Set<Long>? = null,
        folderId: Long? = null,
        currency: Currency? = null
    ): Flow<PagingData<DateSeparatedTransactionEntryUiModel>>

    fun getSearchResults(
        query: String?
    ): Flow<PagingData<TransactionEntryUiModel>>

    suspend fun deleteTransactionsByIds(ids: Set<Long>)
    suspend fun setTagIdToTransactions(tagId: Long?, transactionIds: Set<Long>)
    fun getShowExcludedOption(): Flow<Boolean>
    suspend fun toggleShowExcludedOption(show: Boolean)
    suspend fun toggleTransactionExclusionByIds(ids: Set<Long>, excluded: Boolean)
    suspend fun addTransactionsToFolderByIds(ids: Set<Long>, folderId: Long)
    suspend fun removeTransactionsFromFolders(ids: Set<Long>)
    suspend fun aggregateTogether(ids: Set<Long>, dateTime: LocalDateTime): Long
    suspend fun updateCycleForTransactions(ids: Set<Long>, cycleId: Long)
    suspend fun getTransactionIdsInCycle(cycleId: Long): List<Long>
}