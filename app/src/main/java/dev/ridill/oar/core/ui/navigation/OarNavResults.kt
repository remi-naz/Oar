package dev.ridill.oar.core.ui.navigation

// Transaction add/edit nav result
enum class AddEditTxResult {
    TRANSACTION_DELETED,
    TRANSACTION_SAVED,
}

// Schedule add/edit nav result
enum class AddEditScheduleResult {
    SCHEDULE_SAVED,
    SCHEDULE_DELETED
}

// Folder nav results
data class FolderSelectedResult(val id: Long)

data class FolderSavedResult(val id: Long)

data object FolderDeletedResult

data object FolderArchivedResult

// Cycle selection result
data class CycleSelectedResult(val id: Long?)

// Tag nav results
data class TagSelectedResult(val id: Long?)

data class TagSavedResult(val id: Long)

// Budget update result
data object BudgetUpdatedResult

// Backup encryption result
data object EncryptionPasswordUpdatedResult

// Money Pile nav results
enum class AddEditMoneyPileResult {
    PILE_DELETED,
    PILE_SAVED,
}

enum class PileFundMovementResult {
    FUND_ADDED,
    FUND_WITHDRAWN
}

data object PileSweptOutResult