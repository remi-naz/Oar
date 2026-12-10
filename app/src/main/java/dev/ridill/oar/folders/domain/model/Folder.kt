package dev.ridill.oar.folders.domain.model

import dev.ridill.oar.core.domain.model.EntityIds
import dev.ridill.oar.core.domain.util.DateUtil
import dev.ridill.oar.core.domain.util.Empty
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Serializable
data class Folder(
    val id: Long,
    val name: String,
    val createdTimestamp: LocalDateTime,
    val excluded: Boolean,
    val archivedTimestamp: LocalDateTime? = null
) {
    val isArchived: Boolean get() = archivedTimestamp != null

    companion object {
        val NEW get() = Folder(
            id = EntityIds.DEFAULT_ID_LONG,
            name = String.Empty,
            createdTimestamp = DateUtil.now(),
            excluded = false
        )
    }
}