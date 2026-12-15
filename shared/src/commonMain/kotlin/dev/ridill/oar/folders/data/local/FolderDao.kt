package dev.ridill.oar.folders.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.RawQuery
import androidx.room.RoomRawQuery
import androidx.room.Transaction
import dev.ridill.oar.core.data.db.BaseDao
import dev.ridill.oar.folders.data.local.entity.FolderEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime

@Dao
internal interface FolderDao : BaseDao<FolderEntity> {
    @RawQuery
    suspend fun getFoldersPagedRaw(query: RoomRawQuery): List<FolderEntity>

    @Query("SELECT * FROM folder_table WHERE id = :id")
    suspend fun getFolderById(id: Long): FolderEntity?

    @Query("SELECT * FROM folder_table WHERE id = :id")
    fun getFolderByIdFlow(id: Long): Flow<FolderEntity?>

    @Transaction
    suspend fun deleteFolderOnlyById(id: Long) {
        removeTransactionsFromFolderById(id)
        deleteFolderById(id)
    }

    @Transaction
    suspend fun deleteFolderAndTransactionsById(id: Long) {
        deleteTransactionsByFolderId(id)
        deleteFolderById(id)
    }

    @Query("UPDATE folder_table SET archived_timestamp = :timestamp WHERE id = :id")
    suspend fun updateArchivedTimestamp(id: Long, timestamp: LocalDateTime?)

    @Query("SELECT EXISTS(SELECT 1 FROM folder_table WHERE archived_timestamp IS NOT NULL)")
    fun archivedFoldersExist(): Flow<Boolean>

    @Query("DELETE FROM folder_table WHERE id = :id")
    suspend fun deleteFolderById(id: Long)

    @Query("DELETE FROM transaction_table WHERE folder_id = :folderId")
    suspend fun deleteTransactionsByFolderId(folderId: Long)

    @Query("UPDATE transaction_table SET folder_id = NULL WHERE folder_id = :folderId")
    suspend fun removeTransactionsFromFolderById(folderId: Long)
}