package dev.ridill.oar.transactions.data.repository

import dev.ridill.oar.core.domain.model.EntityIds
import dev.ridill.oar.core.domain.service.NumberFormatter
import dev.ridill.oar.core.domain.util.Zero
import dev.ridill.oar.folders.domain.repository.FolderDetailsRepository
import dev.ridill.oar.transactions.data.local.TransactionDao
import dev.ridill.oar.transactions.data.toEntity
import dev.ridill.oar.transactions.data.toTransaction
import dev.ridill.oar.transactions.domain.model.Transaction
import dev.ridill.oar.transactions.domain.repository.AddEditTransactionRepository
import dev.ridill.oar.transactions.domain.repository.TransactionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.withContext
import kotlin.math.roundToLong

internal class AddEditTransactionRepositoryImpl(
    private val dao: TransactionDao,
    private val repo: TransactionRepository,
    private val folderRepo: FolderDetailsRepository,
    private val numberFormatter: NumberFormatter
) : AddEditTransactionRepository {
    override suspend fun getTransactionById(
        id: Long
    ): Transaction? = withContext(Dispatchers.IO) {
        dao.getTransactionById(id)?.toTransaction(numberFormatter)
    }

    override fun getAmountRecommendations(): Flow<List<Long>> = dao.getTransactionAmountRange()
        .mapLatest { (upperLimit, lowerLimit) ->
            val roundedUpper = ((upperLimit.roundToLong() / 10) * 10)
                .coerceAtLeast(RANGE_MIN_VALUE)
            val roundedLower = ((lowerLimit.roundToLong() / 10) * 10)
                .coerceAtLeast(RANGE_MIN_VALUE)

            val range = roundedUpper - roundedLower

            if (range == Long.Zero) buildList {
                repeat(3) {
                    add(RANGE_MIN_VALUE * (it + 1))
                }
            }
            else listOf(roundedLower, roundedLower + (range / 2), roundedUpper)
        }

    override suspend fun saveTransaction(
        transaction: Transaction
    ): Long = withContext(Dispatchers.IO) {
        dao.upsert(transaction.toEntity(numberFormatter)).first()
    }

    override suspend fun deleteTransaction(id: Long) = repo.deleteById(id)

    override suspend fun toggleExclusionById(id: Long, excluded: Boolean) =
        withContext(Dispatchers.IO) {
            dao.toggleExclusionByIds(setOf(id), excluded)
        }

    override fun getFolderNameForId(id: Long?): Flow<String?> = folderRepo
        .getFolderDetailsById(id ?: EntityIds.INVALID_ID_LONG)
        .mapLatest { it?.name }
        .distinctUntilChanged()
}

private const val RANGE_MIN_VALUE = 50L