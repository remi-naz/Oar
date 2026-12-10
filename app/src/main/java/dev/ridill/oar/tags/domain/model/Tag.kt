package dev.ridill.oar.tags.domain.model

import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.domain.util.DateUtil
import dev.ridill.oar.core.domain.util.Empty
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Serializable
data class Tag(
    val id: Long,
    val name: String,
    val colorCode: Int,
    val createdTimestamp: LocalDateTime,
    val excluded: Boolean
) {
    companion object {
        fun new(colorCode: Int) = Tag(
            id = OarDatabase.DEFAULT_ID_LONG,
            name = String.Empty,
            colorCode = colorCode,
            createdTimestamp = DateUtil.now(),
            excluded = false
        )
    }
}