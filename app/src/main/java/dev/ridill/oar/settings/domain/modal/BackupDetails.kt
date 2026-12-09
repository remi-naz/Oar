package dev.ridill.oar.settings.domain.modal

import dev.ridill.oar.core.domain.crypto.EncryptionScheme
import kotlinx.serialization.Serializable

@Serializable
data class BackupDetails(
    val name: String,
    val id: String,
    val timestamp: String,
    val hashSalt: String?,
    val scheme: EncryptionScheme
)