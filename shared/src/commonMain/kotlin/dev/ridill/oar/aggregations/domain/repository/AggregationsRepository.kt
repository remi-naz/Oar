package dev.ridill.oar.aggregations.domain.repository

import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.model.FundMovement
import dev.ridill.oar.transactions.domain.model.AggregateAmountItem
import kotlinx.coroutines.flow.Flow

internal interface AggregationsRepository {
    fun getAmountAggregateForTransactions(
        selectedTxIds: Set<Long>,
        addExcluded: Boolean = false
    ): Flow<List<AggregateAmountItem>>

    fun getAmountAggregateForCycle(
        cycleId: Long,
        currency: Currency? = null,
        addExcluded: Boolean = false,
        type: FundMovement? = null
    ): Flow<List<AggregateAmountItem>>

    fun getTotalDebitsForCycle(id: Long, currency: Currency): Flow<Double>
    fun getTotalCreditsForCycle(id: Long, currency: Currency): Flow<Double>
    suspend fun getAggregateAmountForCycle(id: Long): Double

    fun getAggregateForMoneyPile(id: Long): Flow<Double>
}