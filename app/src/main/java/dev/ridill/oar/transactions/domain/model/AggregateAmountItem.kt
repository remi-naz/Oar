package dev.ridill.oar.transactions.domain.model

import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.folders.domain.model.AggregateType
import kotlin.math.absoluteValue

data class AggregateAmountItem(
    val amount: Double,
    val currency: Currency
) {

    val aggregateType: AggregateType?
        get() = AggregateType.fromAmount(amount)
}