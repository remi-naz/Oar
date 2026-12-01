package dev.ridill.oar.statistics.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Persisted layout preference for one Statistics card. Lives in the database so it is included
 * in backups. Rows are only written once the user saves a layout, missing cards fall back to
 * their defaults.
 *
 * @property cardId Name of the `StatisticsCard` this row belongs to.
 * @property position Zero based display order, lowest first.
 * @property isVisible Whether the card is shown.
 * @property isCompact Whether the card uses its compact variant.
 */
@Entity(tableName = "statistics_card_table")
data class StatisticsCardEntity(
    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = "card_id")
    val cardId: String,

    @ColumnInfo(name = "position")
    val position: Int,

    @ColumnInfo(name = "is_visible", defaultValue = "1")
    val isVisible: Boolean,

    @ColumnInfo(name = "is_compact", defaultValue = "0")
    val isCompact: Boolean
)
