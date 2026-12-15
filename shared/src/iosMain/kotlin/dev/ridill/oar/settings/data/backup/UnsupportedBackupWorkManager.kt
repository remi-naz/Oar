package dev.ridill.oar.settings.data.backup

import dev.ridill.oar.settings.domain.modal.BackupDetails
import dev.ridill.oar.settings.domain.modal.BackupInterval
import dev.ridill.oar.settings.domain.backup.BackupWorkManager
import dev.ridill.oar.settings.domain.backup.BackupWorkStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** [BackupWorkManager] for iOS until Drive backup is built there: no work ever runs. */
internal class UnsupportedBackupWorkManager : BackupWorkManager {
    override fun schedulePeriodicBackupWork(interval: BackupInterval) = Unit
    override fun getPeriodicBackupWorkInfoFlow(): Flow<BackupWorkStatus?> = flowOf(null)
    override fun cancelPeriodicBackupWork() = Unit
    override fun cancelAllBackupAndRestoreWork() = Unit
    override fun runImmediateBackupWork() = Unit
    override fun getImmediateBackupWorkInfoFlow(): Flow<BackupWorkStatus?> = flowOf(null)
    override fun runImmediateRestoreWork(backupDetails: BackupDetails, password: String) = Unit
    override fun getRestoreDataDownloadWorkInfoFlow(): Flow<BackupWorkStatus?> = flowOf(null)
    override fun getImmediateDataRestoreWorkInfoFlow(): Flow<BackupWorkStatus?> = flowOf(null)
}
