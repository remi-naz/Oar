package dev.ridill.oar.settings.presentation.backupSettings

import dev.ridill.oar.core.domain.util.DateUtil
import dev.ridill.oar.core.ui.util.UiText
import dev.ridill.oar.settings.domain.modal.BackupInterval
import dev.ridill.oar.settings.domain.repositoty.FatalBackupError
import java.time.LocalDateTime

data class BackupSettingsState(
    val userEmail: String? = null,
    val backupInterval: BackupInterval = BackupInterval.MANUAL,
    val showBackupIntervalSelection: Boolean = false,
    val lastBackupDateTime: LocalDateTime? = null,
    val isBackupRunning: Boolean = false,
    val isEncryptionPasswordAvailable: Boolean = false,
    val fatalBackupError: FatalBackupError? = null,
) {
    val lastBackupDateFormatted: UiText?
        get() = lastBackupDateTime?.let { DateUtil.prettyDateAgo(it.toLocalDate()) }

    fun getBackupTimeFormatted(is24HourFormat: Boolean): String? =
        lastBackupDateTime?.let { DateUtil.formatShortTime(it, is24HourFormat) }
}
