package dev.ridill.oar.settings.presentation.backupSettings

import dev.ridill.oar.settings.domain.modal.BackupInterval
import dev.ridill.oar.settings.domain.repositoty.FatalBackupError
import kotlinx.datetime.LocalDateTime

data class BackupSettingsState(
    val userEmail: String? = null,
    val backupInterval: BackupInterval = BackupInterval.MANUAL,
    val showBackupIntervalSelection: Boolean = false,
    val lastBackupDateTime: LocalDateTime? = null,
    val isBackupRunning: Boolean = false,
    val isEncryptionPasswordAvailable: Boolean = false,
    val fatalBackupError: FatalBackupError? = null,
)
