package dev.ridill.oar.budgetCycles.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import dev.ridill.oar.core.domain.model.EntityIds
import kotlinx.datetime.LocalDate

@Entity(
    tableName = "budget_cycle_table",
    indices = [
        Index(
            value = ["start_date", "end_date"],
            orders = [Index.Order.DESC, Index.Order.DESC],
            unique = true
        )
    ]
)
data class BudgetCycleEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = EntityIds.DEFAULT_ID_LONG,

    @ColumnInfo(name = "start_date")
    val startDate: LocalDate,

    @ColumnInfo(name = "end_date")
    val endDate: LocalDate,

    @ColumnInfo(name = "budget")
    val budget: Long,

    @ColumnInfo(name = "currency_code")
    val currencyCode: String
)