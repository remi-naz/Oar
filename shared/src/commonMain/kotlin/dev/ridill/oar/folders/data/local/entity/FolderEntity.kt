package dev.ridill.oar.folders.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import dev.ridill.oar.core.domain.model.EntityIds
import kotlinx.datetime.LocalDateTime

@Entity(tableName = "folder_table")
internal data class FolderEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = EntityIds.DEFAULT_ID_LONG,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "created_timestamp")
    val createdTimestamp: LocalDateTime,

    @ColumnInfo(name = "is_excluded")
    val isExcluded: Boolean,

    @ColumnInfo(name = "archived_timestamp")
    val archivedTimestamp: LocalDateTime? = null
)