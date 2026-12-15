package dev.ridill.oar.transactions.data.repository

import androidx.paging.PagingData
import dev.ridill.oar.core.data.db.withWriteTransaction
import dev.ridill.oar.aggregations.data.local.AggregationsDao
import dev.ridill.oar.budgetCycles.domain.repository.BudgetCycleRepository
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.data.preferences.PreferencesManager
import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.model.EntityIds
import dev.ridill.oar.core.domain.model.FundMovement
import dev.ridill.oar.core.domain.service.CurrencyInfoProvider
import dev.ridill.oar.core.domain.util.Empty
import dev.ridill.oar.core.domain.util.Zero
import dev.ridill.oar.transactions.data.local.TransactionDao
import dev.ridill.oar.transactions.data.local.entity.TransactionEntity
import dev.ridill.oar.transactions.domain.model.DateSeparatedTransactionEntryUiModel
import dev.ridill.oar.transactions.domain.model.TransactionEntryUiModel
import dev.ridill.oar.transactions.domain.repository.AllTransactionsRepository
import dev.ridill.oar.transactions.domain.repository.TransactionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDateTime
import kotlin.math.absoluteValue

internal class AllTransactionsRepositoryImpl(
    private val db: OarDatabase,
    private val transactionsDao: TransactionDao,
    private val aggregationsDao: AggregationsDao,
    private val cycleRepo: BudgetCycleRepository,
    private val repo: TransactionRepository,
    private val preferencesManager: PreferencesManager,
    private val currencyInfo: CurrencyInfoProvider,
) : AllTransactionsRepository {
    override fun getAllTransactionsPaged(
        cycleIds: Set<Long>?,
        fundMovement: FundMovement?,
        showExcluded: Boolean,
        tagIds: Set<Long>?,
        folderId: Long?,
        currency: Currency?
    ): Flow<PagingData<DateSeparatedTransactionEntryUiModel>> = repo.getDateSeparatedTransactionEntriesPaged(
        cycleIds = cycleIds,
        type = fundMovement,
        showExcluded = showExcluded,
        tagIds = tagIds,
        folderId = folderId,
        currency = currency
    )

    override fun getSearchResults(query: String?): Flow<PagingData<TransactionEntryUiModel>> = repo
        .getTransactionEntriesPaged(query = query)

    override suspend fun setTagIdToTransactions(
        tagId: Long?,
        transactionIds: Set<Long>
    ) = withContext(Dispatchers.IO) {
        transactionsDao.setTagIdToTransactionsByIds(tagId = tagId, ids = transactionIds)
    }

    override fun getShowExcludedOption(): Flow<Boolean> = preferencesManager.preferences
        .mapLatest { it.allTransactionsShowExcludedOption }
        .distinctUntilChanged()

    override suspend fun toggleShowExcludedOption(show: Boolean) =
        preferencesManager.updateAllTransactionsShowExcludedOption(show)

    override suspend fun toggleTransactionExclusionByIds(ids: Set<Long>, excluded: Boolean) =
        withContext(Dispatchers.IO) {
            transactionsDao.toggleExclusionByIds(ids, excluded)
        }

    override suspend fun deleteTransactionsByIds(ids: Set<Long>) =
        repo.deleteById(*(ids.toLongArray()))

    override suspend fun addTransactionsToFolderByIds(
        ids: Set<Long>,
        folderId: Long
    ) = withContext(Dispatchers.IO) {
        transactionsDao.setFolderIdToTransactionsByIds(ids = ids, folderId = folderId)
    }

    override suspend fun removeTransactionsFromFolders(ids: Set<Long>) =
        withContext(Dispatchers.IO) {
            transactionsDao.removeFolderFromTransactionsByIds(ids)
        }

    override suspend fun aggregateTogether(
        ids: Set<Long>,
        dateTime: LocalDateTime
    ): Long = withContext(Dispatchers.IO) {
        db.withWriteTransaction {
            val currentCurrencyPref = cycleRepo.getActiveCycleFlow().first()?.currency
                ?: currencyInfo.deviceCurrency
            val aggregatedAmount = aggregationsDao.getAggregateAmountForCycle(-1L)
            var insertedId = -1L
            if (aggregatedAmount != Double.Zero) {
                val type = if (aggregatedAmount > 0) FundMovement.OUT
                else FundMovement.IN
                val entity = TransactionEntity(
                    note = String.Empty,
                    amount = aggregatedAmount.absoluteValue,
                    timestamp = dateTime,
                    type = type,
                    isExcluded = false,
                    tagId = null,
                    folderId = null,
                    scheduleId = null,
                    currencyCode = currentCurrencyPref.currencyCode,
                    cycleId = EntityIds.INVALID_ID_LONG
                )
                insertedId = transactionsDao.upsert(entity).first()
            }
            transactionsDao.deleteMultipleTransactionsById(ids)
            insertedId
        }
    }

    override suspend fun updateCycleForTransactions(
        ids: Set<Long>,
        cycleId: Long
    ) = withContext(Dispatchers.IO) {
        transactionsDao.updateCycleIdForTransactions(ids, cycleId)
    }

    override suspend fun getTransactionIdsInCycle(
        cycleId: Long
    ): List<Long> = withContext(Dispatchers.IO) {
        transactionsDao.getTransactionIdsInCycle(cycleId = cycleId)
    }
}