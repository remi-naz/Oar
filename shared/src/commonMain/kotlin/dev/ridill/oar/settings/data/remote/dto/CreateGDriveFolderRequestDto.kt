package dev.ridill.oar.settings.data.remote.dto

import dev.ridill.oar.settings.data.remote.APP_DATA_SPACE
import dev.ridill.oar.settings.data.remote.G_DRIVE_FOLDER_MIME_TYPE
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateGDriveFolderRequestDto(
    @SerialName("name")
    val name: String,
    @SerialName("parents")
    val parents: List<String> = listOf(APP_DATA_SPACE),
    @SerialName("mimeType")
    val mimeType: String = G_DRIVE_FOLDER_MIME_TYPE
)