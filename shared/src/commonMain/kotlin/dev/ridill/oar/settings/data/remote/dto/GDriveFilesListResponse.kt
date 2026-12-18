package dev.ridill.oar.settings.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GDriveFilesListResponse(
    @SerialName("files")
    val files: List<GDriveFileDto>,
)