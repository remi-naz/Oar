package dev.ridill.oar.statistics.domain.model

import dev.ridill.oar.core.domain.model.Currency
import kotlinx.datetime.LocalDateTime

internal data class LargestSpend(
    val amount: Double,
    val note: String,
    val tagName: String?,
    val folderName: String?,
    val timestamp: LocalDateTime,
    val currency: Currency
) {
}
