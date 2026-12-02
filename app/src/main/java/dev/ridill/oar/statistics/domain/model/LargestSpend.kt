package dev.ridill.oar.statistics.domain.model

import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.ui.util.TextFormat
import kotlinx.datetime.LocalDateTime

data class LargestSpend(
    val amount: Double,
    val note: String,
    val tagName: String?,
    val folderName: String?,
    val timestamp: LocalDateTime,
    val currency: Currency
) {
    val amountFormatted: String
        get() = TextFormat.currency(amount, currency)
}
