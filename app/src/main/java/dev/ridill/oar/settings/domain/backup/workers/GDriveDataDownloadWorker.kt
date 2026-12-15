package dev.ridill.oar.settings.domain.backup.workers

import android.content.Context
import android.content.pm.ServiceInfo
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import dev.ridill.oar.R
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.downloading_app_data
import dev.ridill.oar.shared.resources.error_app_data_restore_failed
import dev.ridill.oar.core.data.notification.NotificationHelper
import dev.ridill.oar.core.domain.util.DateUtil
import dev.ridill.oar.core.domain.util.logE
import dev.ridill.oar.core.domain.util.logI
import dev.ridill.oar.core.domain.util.logW
import dev.ridill.oar.core.domain.util.rethrowIfCoroutineCancellation
import dev.ridill.oar.settings.data.remote.GoogleAuthorizationRequiredException
import dev.ridill.oar.settings.data.repository.BackupDownloadFailedThrowable
import dev.ridill.oar.settings.domain.backup.BackupWorkManager
import dev.ridill.oar.settings.domain.repositoty.BackupRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.getString

class GDriveDataDownloadWorker internal constructor(
    private val appContext: Context,
    params: WorkerParameters,
    private val repo: BackupRepository,
    private val notificationHelper: NotificationHelper<String>,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        startForegroundService()
        logI(GDriveDataDownloadWorker::class.simpleName) { "Backup download started" }
        val timestamp = inputData.getString(BackupWorkManager.KEY_BACKUP_TIMESTAMP)
            ?.let { DateUtil.parseDateTimeOrNull(it) }
            ?: run {
                logW(GDriveDataDownloadWorker::class.simpleName) {
                    "Backup download failed, missing or invalid timestamp input"
                }
                return@withContext Result.failure(
                    workDataOf(
                        BackupWorkManager.KEY_MESSAGE to appContext.getString(R.string.error_download_backup_failed)
                    )
                )
            }
        try {
            val backupFileId = inputData.getString(BackupWorkManager.KEY_BACKUP_FILE_ID)
                ?: throw BackupDownloadFailedThrowable()
            repo.downloadAndCacheBackupData(backupFileId, timestamp)
            logI(GDriveDataDownloadWorker::class.simpleName) { "Backup data downloaded and cached" }
            Result.success(
                workDataOf(
                    BackupWorkManager.KEY_BACKUP_TIMESTAMP to timestamp.toString()
                )
            )
        } catch (t: BackupDownloadFailedThrowable) {
            logE(t, GDriveDataDownloadWorker::class.simpleName) { "BackupDownloadFailedThrowable" }
            Result.failure(
                workDataOf(
                    BackupWorkManager.KEY_MESSAGE to appContext.getString(R.string.error_download_backup_failed)
                )
            )
        } catch (e: GoogleAuthorizationRequiredException) {
            logE(e, GDriveDataDownloadWorker::class.simpleName) { "GoogleAuthorizationRequiredException" }
            Result.failure(
                workDataOf(
                    BackupWorkManager.KEY_MESSAGE to appContext.getString(R.string.error_google_auth_failed)
                )
            )
        } catch (t: Throwable) {
            logE(t, GDriveDataDownloadWorker::class.simpleName) { "Throwable" }
            t.rethrowIfCoroutineCancellation()
            Result.failure(
                workDataOf(
                    BackupWorkManager.KEY_MESSAGE to getString(Res.string.error_app_data_restore_failed)
                )
            )
        }
    }

    private suspend fun startForegroundService() {
        setForeground(
            ForegroundInfo(
                BackupWorkManager.BACKUP_WORKER_NOTIFICATION_ID.hashCode(),
                notificationHelper.buildBaseNotification()
                    .setContentTitle(getString(Res.string.downloading_app_data))
                    .setProgress(100, 0, true)
                    .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
                    .build(),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        )
    }
}