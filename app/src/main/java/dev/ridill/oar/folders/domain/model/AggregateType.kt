package dev.ridill.oar.folders.domain.model

import dev.ridill.oar.core.domain.util.Zero

enum class AggregateType {
    BALANCED,
    AGG_DEBIT,
    AGG_CREDIT;

    companion object {
        fun fromAmount(amount: Double): AggregateType = when {
            amount == Double.Zero -> BALANCED
            amount < Double.Zero -> AGG_CREDIT
            else -> AGG_DEBIT
        }
    }
}