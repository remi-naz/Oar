package dev.ridill.oar.moneyPiles.data.local

import androidx.room.RoomRawQuery
import dev.ridill.oar.core.data.db.KeysetColumn
import dev.ridill.oar.core.data.db.KeysetPagedQuery
import dev.ridill.oar.core.data.db.PageLoadDirection
import dev.ridill.oar.core.data.db.SortDirection

internal object PileTransactionPagedQueryBuilder {

    private val COLUMNS = listOf(
        KeysetColumn("DATETIME(created_timestamp)", SortDirection.DESC),
        KeysetColumn("id", SortDirection.DESC)
    )

    fun build(
        pileId: Long,
        cursor: PileTransactionKey?,
        direction: PageLoadDirection,
        limit: Int,
        includeLocked: Boolean = true,
    ): RoomRawQuery {
        val builder = KeysetPagedQuery("money_pile_transactions_table", COLUMNS)
        builder.where("pile_id = ?") { s, i -> s.bindLong(i, pileId); i + 1 }
        if (!includeLocked) {
            builder.where("locked = 0")
        }

        return builder.build(cursor, direction, limit)
    }
}