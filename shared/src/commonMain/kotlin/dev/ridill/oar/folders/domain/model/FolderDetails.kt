package dev.ridill.oar.folders.domain.model

import kotlinx.datetime.LocalDateTime

internal data class FolderDetails(
    val id: Long,
    val name: String,
    val createdTimestamp: LocalDateTime,
    val excluded: Boolean,
    val archivedTimestamp: LocalDateTime? = null
) {
    val isArchived: Boolean get() = archivedTimestamp != null
}