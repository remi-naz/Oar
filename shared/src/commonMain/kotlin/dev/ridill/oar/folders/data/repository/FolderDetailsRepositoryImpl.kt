package dev.ridill.oar.folders.data.repository

import androidx.paging.PagingData
import dev.ridill.oar.core.data.preferences.animPreferences.AnimPreferencesManager
import dev.ridill.oar.core.domain.util.DateUtil
import dev.ridill.oar.folders.data.local.FolderDao
import dev.ridill.oar.folders.data.toFolderDetails
import dev.ridill.oar.folders.domain.model.FolderDetails
import dev.ridill.oar.folders.domain.repository.FolderDetailsRepository
import dev.ridill.oar.transactions.data.local.TransactionDao
import dev.ridill.oar.transactions.domain.model.DateSeparatedTransactionEntryUiModel
import dev.ridill.oar.transactions.domain.repository.TransactionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.withContext

internal class FolderDetailsRepositoryImpl(
    private val dao: FolderDao,
    private val transactionDao: TransactionDao,
    private val transactionRepo: TransactionRepository,
    private val animPreferencesManager: AnimPreferencesManager
) : FolderDetailsRepository {
    override fun getFolderDetailsById(id: Long): Flow<FolderDetails?> = dao
        .getFolderByIdFlow(id).mapLatest { it?.toFolderDetails() }

    override fun getTransactionsInFolderPaged(
        folderId: Long
    ): Flow<PagingData<DateSeparatedTransactionEntryUiModel>> = transactionRepo
        .getDateSeparatedTransactionEntriesPaged(folderId = folderId)

    override suspend fun addTransactionsToFolderByIds(folderId: Long, transactionIds: Set<Long>) =
        withContext(Dispatchers.IO) {
            transactionDao.setFolderIdToTransactionsByIds(
                ids = transactionIds,
                folderId = folderId
            )
        }

    override suspend fun archiveFolder(id: Long) = withContext(Dispatchers.IO) {
        dao.updateArchivedTimestamp(id, DateUtil.now())
    }

    override suspend fun unarchiveFolder(id: Long) = withContext(Dispatchers.IO) {
        dao.updateArchivedTimestamp(id, null)
    }

    override suspend fun deleteFolderById(id: Long) = withContext(Dispatchers.IO) {
        dao.deleteFolderOnlyById(id)
    }

    override suspend fun deleteFolderWithTransactions(id: Long) = withContext(Dispatchers.IO) {
        dao.deleteFolderAndTransactionsById(id)
    }

    override suspend fun removeTransactionFromFolderById(ids: Set<Long>) =
        withContext(Dispatchers.IO) {
            transactionDao.setFolderIdToTransactionsByIds(
                ids = ids,
                folderId = null
            )
        }

    override suspend fun deleteTransactionsByIds(ids: Set<Long>) = withContext(Dispatchers.IO) {
        transactionDao.deleteMultipleTransactionsById(ids)
    }

    override suspend fun addTransactionToFolder(
        txId: Long,
        folderId: Long
    ) = withContext(Dispatchers.IO) {
        transactionDao.setFolderIdToTransactionsByIds(
            ids = setOf(txId),
            folderId = folderId
        )
    }

    override fun shouldShowActionPreview(): Flow<Boolean> = animPreferencesManager.preferences
        .mapLatest { it.showTxInFolderItemActionPreview }
        .distinctUntilChanged()

    override suspend fun disableActionPreview() =
        animPreferencesManager.disableTxInFolderItemActionPreview()

    override suspend fun getTransactionIdsInFolder(
        cycleId: Long,
        folderId: Long
    ): List<Long> = withContext(Dispatchers.IO) {
        transactionDao.getTransactionIdsInCycle(cycleId = cycleId, folderId = folderId)
    }
}