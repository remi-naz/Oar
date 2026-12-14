package dev.ridill.oar.transactions.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.insertSeparators
import androidx.paging.map
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.model.FundMovement
import dev.ridill.oar.core.domain.service.CurrencyInfoProvider
import dev.ridill.oar.core.domain.service.DateFormatter
import dev.ridill.oar.core.domain.service.NumberFormatter
import dev.ridill.oar.core.domain.util.UtilConstants
import dev.ridill.oar.transactions.data.local.TransactionDao
import dev.ridill.oar.transactions.data.local.TransactionPagedQueryBuilder
import dev.ridill.oar.transactions.data.local.TransactionPagingSource
import dev.ridill.oar.transactions.data.local.entity.TransactionEntity
import dev.ridill.oar.transactions.data.toDateSeparatedTransactionEntryUiModel
import dev.ridill.oar.transactions.data.toTransaction
import dev.ridill.oar.transactions.data.toTransactionEntryUiModel
import dev.ridill.oar.transactions.domain.model.DateSeparatedTransactionEntryUiModel
import dev.ridill.oar.transactions.domain.model.Transaction
import dev.ridill.oar.transactions.domain.model.TransactionEntryUiModel
import dev.ridill.oar.transactions.domain.repository.TransactionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDateTime

class TransactionRepositoryImpl(
    private val dao: TransactionDao,
    private val queryBuilder: TransactionPagedQueryBuilder,
    private val db: OarDatabase,
    private val applicationScope: CoroutineScope,
    private val currencyInfo: CurrencyInfoProvider,
    private val numberFormatter: NumberFormatter,
    private val dateFormatter: DateFormatter
) : TransactionRepository {
    override fun getTransactionEntriesPaged(
        query: String?,
        cycleIds: Set<Long>?,
        type: FundMovement?,
        showExcluded: Boolean,
        tagIds: Set<Long>?,
        folderId: Long?,
        currency: Currency?
    ): Flow<PagingData<TransactionEntryUiModel>> = Pager(
        config = PagingConfig(pageSize = UtilConstants.DEFAULT_PAGE_SIZE),
        pagingSourceFactory = {
            TransactionPagingSource(
                dao = dao,
                queryBuilder = queryBuilder,
                db = db,
                applicationScope = applicationScope,
                query = query,
                cycleIds = cycleIds?.takeIf { it.isNotEmpty() },
                type = type,
                showExcluded = showExcluded,
                tagIds = tagIds?.takeIf { it.isNotEmpty() },
                folderId = folderId,
                currencyCode = currency?.currencyCode
            )
        }
    ).flow
        .mapLatest { it.map { view -> view.toTransactionEntryUiModel(dateFormatter) } }

    override fun getDateSeparatedTransactionEntriesPaged(
        query: String?,
        cycleIds: Set<Long>?,
        type: FundMovement?,
        showExcluded: Boolean,
        tagIds: Set<Long>?,
        folderId: Long?,
        currency: Currency?
    ): Flow<PagingData<DateSeparatedTransactionEntryUiModel>> = Pager(
        config = PagingConfig(pageSize = UtilConstants.DEFAULT_PAGE_SIZE),
        pagingSourceFactory = {
            TransactionPagingSource(
                dao = dao,
                queryBuilder = queryBuilder,
                db = db,
                applicationScope = applicationScope,
                query = query,
                cycleIds = cycleIds?.takeIf { it.isNotEmpty() },
                type = type,
                showExcluded = showExcluded,
                tagIds = tagIds?.takeIf { it.isNotEmpty() },
                folderId = folderId,
                currencyCode = currency?.currencyCode
            )
        }
    ).flow
        .mapLatest { pagingData -> pagingData.map { it.toDateSeparatedTransactionEntryUiModel(dateFormatter) } }
        .mapLatest { pagingData ->
            pagingData
                .insertSeparators<DateSeparatedTransactionEntryUiModel, DateSeparatedTransactionEntryUiModel>
                { before, after ->
                    if (before?.cycle?.id != after?.cycle?.id) after?.cycle
                        ?.let { DateSeparatedTransactionEntryUiModel.CycleSeparator(it) }
                    else null
                }
        }

    override suspend fun saveTransaction(
        cycleId: Long,
        amount: Double,
        id: Long,
        note: String?,
        timestamp: LocalDateTime,
        type: FundMovement,
        tagId: Long?,
        folderId: Long?,
        scheduleId: Long?,
        excluded: Boolean,
        currency: Currency?
    ): Transaction = withContext(Dispatchers.IO) {
        val currencyPref = currency ?: currencyInfo.deviceCurrency
        val entity = TransactionEntity(
            id = id,
            note = note.orEmpty(),
            amount = amount,
            timestamp = timestamp,
            type = type,
            isExcluded = excluded,
            tagId = tagId,
            folderId = folderId,
            scheduleId = scheduleId,
            currencyCode = currencyPref.currencyCode,
            cycleId = cycleId
        )
        val insertedId = dao.upsert(entity).first()
        entity.copy(id = insertedId)
            .toTransaction(numberFormatter)
    }

    override suspend fun deleteById(
        vararg ids: Long
    ) = withContext(Dispatchers.IO) {
        dao.deleteMultipleTransactionsById(ids.toSet())
    }

    override suspend fun toggleExcluded(id: Long, excluded: Boolean) = withContext(Dispatchers.IO) {
        dao.toggleExclusionByIds(setOf(id), excluded)
    }
}