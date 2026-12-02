package dev.ridill.oar.transactions.domain.model

import kotlinx.datetime.LocalDate

data class TransactionDateLimits(
    val maxDate: LocalDate,
    val minDate: LocalDate
)