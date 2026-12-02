package dev.ridill.oar.tags.domain.model

import androidx.compose.ui.graphics.Color
import dev.ridill.oar.core.domain.util.DatePattern
import dev.ridill.oar.core.domain.util.format
import dev.ridill.oar.folders.domain.model.AggregateType
import kotlinx.datetime.LocalDateTime

data class TagInfo(
    val id: Long,
    val name: String,
    val color: Color,
    val createdTimestamp: LocalDateTime,
    val excluded: Boolean,
    val aggregate: Double
) {
    val createdTimestampFormatted: String
        get() = createdTimestamp.format(DatePattern.MediumDate)

    val aggregateType: AggregateType
        get() = AggregateType.fromAmount(aggregate)
}