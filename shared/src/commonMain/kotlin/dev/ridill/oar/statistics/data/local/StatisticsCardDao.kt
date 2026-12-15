package dev.ridill.oar.statistics.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import dev.ridill.oar.core.data.db.BaseDao
import dev.ridill.oar.statistics.data.local.entity.StatisticsCardEntity
import kotlinx.coroutines.flow.Flow

@Dao
internal interface StatisticsCardDao : BaseDao<StatisticsCardEntity> {
    /** All saved card rows in display order. Emits again whenever the layout is saved. */
    @Query("SELECT * FROM statistics_card_table ORDER BY position ASC")
    fun getAll(): Flow<List<StatisticsCardEntity>>

    @Query("DELETE FROM statistics_card_table")
    suspend fun deleteAll()

    /** Replaces the whole saved layout in one transaction, so readers never see a partial one. */
    @Transaction
    suspend fun replaceAll(entities: List<StatisticsCardEntity>) {
        deleteAll()
        upsert(*entities.toTypedArray())
    }
}
