package dev.ridill.oar.settings.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GDriveFileMetadataDto(
    @SerialName("name")
    val name: String,
    @SerialName("parents")
    val parents: List<String>,
    @SerialName("appProperties")
    val appProperties: Map<String, String>
)
