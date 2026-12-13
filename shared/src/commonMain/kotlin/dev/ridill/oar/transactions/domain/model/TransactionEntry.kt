package dev.ridill.oar.transactions.domain.model


data class TagIndicator(
    val id: Long,
    val name: String,
    val colorCode: Int
)

data class FolderIndicator(
    val id: Long,
    val name: String,
)