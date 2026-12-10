package dev.ridill.oar.settings.domain.backup

import dev.ridill.oar.settings.domain.modal.BackupInterval

/** What the backup and restore screens need to know about a background backup or restore run. */
data class BackupWorkStatus(
    val state: State,
    /** Message the run returned, if any. */
    val outputMessage: String?,
    /** Interval a periodic backup run was scheduled with. */
    val interval: BackupInterval?
) {
    enum class State { ENQUEUED, RUNNING, SUCCEEDED, FAILED, BLOCKED, CANCELLED }
}
