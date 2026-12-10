package dev.ridill.oar.settings.domain.repositoty

import dev.ridill.oar.settings.domain.backup.BackupWorkStatus
import dev.ridill.oar.settings.domain.modal.BackupInterval
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime

interface BackupSettingsRepository {
    fun getLastBackupTime(): Flow<LocalDateTime?>
    fun getImmediateBackupWorkInfo(): Flow<BackupWorkStatus?>
    fun getPeriodicBackupWorkInfo(): Flow<BackupWorkStatus?>
    suspend fun updateBackupIntervalAndScheduleJob(interval: BackupInterval)
    fun runBackupJob(interval: BackupInterval)
    fun runImmediateBackupJob()
    suspend fun restoreBackupJob()
    fun getFatalBackupError(): Flow<FatalBackupError?>
    fun isEncryptionPasswordAvailable(): Flow<Boolean>
    suspend fun isCurrentPasswordMatch(currentPasswordInput: String): Boolean
    suspend fun updateEncryptionPassword(password: String)
}