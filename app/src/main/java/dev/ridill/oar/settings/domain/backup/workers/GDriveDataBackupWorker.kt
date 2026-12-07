package dev.ridill.oar.settings.domain.backup.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dev.ridill.oar.R
import dev.ridill.oar.core.domain.notification.NotificationHelper
import dev.ridill.oar.core.domain.util.logE
import dev.ridill.oar.core.domain.util.logI
import dev.ridill.oar.core.domain.util.logW
import dev.ridill.oar.core.domain.util.rethrowIfCoroutineCancellation
import dev.ridill.oar.di.BackupFeature
import dev.ridill.oar.settings.data.remote.dto.GDriveErrorDto
import dev.ridill.oar.settings.data.remote.GoogleAuthorizationRequiredException
import dev.ridill.oar.settings.data.repository.InvalidEncryptionPasswordThrowable
import dev.ridill.oar.settings.domain.backup.BackupCachingFailedThrowable
import dev.ridill.oar.settings.domain.backup.BackupWorkManager
import dev.ridill.oar.settings.domain.repositoty.BackupRepository
import dev.ridill.oar.settings.domain.repositoty.FatalBackupError
import kotlinx.coroutines.Dispatchers
import io.ktor.client.plugins.HttpRequestTimeoutException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import io.ktor.client.plugins.ResponseException
import io.ktor.client.statement.bodyAsText

@HiltWorker
class GDriveDataBackupWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted params: WorkerParameters,
    private val repo: BackupRepository,
    @BackupFeature private val notificationHelper: NotificationHelper<String>,
    private val workManager: BackupWorkManager,
    private val json: Json
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        logI(GDriveDataBackupWorker::class.simpleName) { "Backup started, attempt = $runAttemptCount" }
        try {
            repo.performAppDataBackup()
            logI(GDriveDataBackupWorker::class.simpleName) { "Backup Completed" }
            repo.setBackupError(null)
            Result.success(
                workDataOf(
                    BackupWorkManager.KEY_MESSAGE to appContext.getString(R.string.backup_complete)
                )
            )
        } catch (t: InvalidEncryptionPasswordThrowable) {
            logE(
                t,
                GDriveDataBackupWorker::class.simpleName
            ) { "InvalidEncryptionPasswordThrowable" }
            repo.setBackupError(FatalBackupError.PASSWORD_CORRUPTED)
            notificationHelper.postNotification(
                BackupWorkManager.BACKUP_WORKER_NOTIFICATION_ID.hashCode(),
                appContext.getString(R.string.error_app_data_backup_failed)
            )
            workManager.cancelPeriodicBackupWork()
            Result.failure(
                workDataOf(
                    BackupWorkManager.KEY_MESSAGE to appContext.getString(R.string.error_app_data_backup_failed)
                )
            )
        } catch (e: GoogleAuthorizationRequiredException) {
            logE(e, GDriveDataBackupWorker::class.simpleName) { "GoogleAuthorizationRequiredException" }
            authFailureResult()
        } catch (e: ResponseException) {
            logE(e, GDriveDataBackupWorker::class.simpleName) { "ResponseException" }
            val errorBody = runCatching {
                json.decodeFromString<GDriveErrorDto>(e.response.bodyAsText())
            }.getOrNull()

            logW(GDriveDataBackupWorker::class.simpleName) {
                "Drive error: code = ${errorBody?.data?.code}, " +
                        "reasons = ${errorBody?.data?.reasons?.map { it.reason }}, " +
                        "message = ${errorBody?.data?.message}"
            }

            val error = when (errorBody?.data?.reasons?.firstOrNull()?.reason) {
                "authError" -> FatalBackupError.GOOGLE_AUTH_FAILURE
                "storageQuotaExceeded" -> FatalBackupError.STORAGE_QUOTA_EXCEEDED
                "teamDriveFileLimitExceeded" -> FatalBackupError.STORAGE_QUOTA_EXCEEDED
                else -> null
            }
            if (e.response.status.value == 401 || error == FatalBackupError.GOOGLE_AUTH_FAILURE) {
                logW(GDriveDataBackupWorker::class.simpleName) { "Backup failed with auth error, http = ${e.response.status.value}" }
                return@withContext authFailureResult()
            }

            repo.setBackupError(error)
            resultForHttpCode(e.response.status.value).also {
                logW(GDriveDataBackupWorker::class.simpleName) {
                    "Backup failed, http = ${e.response.status.value}, error = $error, " +
                            "result = ${it.label()}, attempt = $runAttemptCount"
                }
            }
        } catch (t: BackupCachingFailedThrowable) {
            logE(t, GDriveDataBackupWorker::class.simpleName) {
                "BackupCachingFailedThrowable, retrying, attempt = $runAttemptCount"
            }
            repo.setBackupError(null)
            Result.retry()
        } catch (t: Throwable) {
            t.rethrowIfCoroutineCancellation()
            if (t.isNetworkFailure()) {
                // Expected when connectivity drops; the class name is enough, no stack trace needed
                logW(GDriveDataBackupWorker::class.simpleName) {
                    "${t::class.simpleName}, retrying, attempt = $runAttemptCount"
                }
            } else {
                logE(t, GDriveDataBackupWorker::class.simpleName) {
                    "Throwable, retrying, attempt = $runAttemptCount"
                }
            }
            repo.setBackupError(null)
            Result.retry()
        } finally {
            if (isStopped) {
                logW(GDriveDataBackupWorker::class.simpleName) {
                    "Backup stopped by WorkManager, stopReason = $stopReason, attempt = $runAttemptCount"
                }
            }
            repo.tryClearLocalCache()
        }
    }

    // Periodic work is kept scheduled so backups resume once the user re-authorizes
    private suspend fun authFailureResult(): Result {
        repo.setBackupError(FatalBackupError.GOOGLE_AUTH_FAILURE)
        notificationHelper.postNotification(
            BackupWorkManager.BACKUP_WORKER_NOTIFICATION_ID.hashCode(),
            appContext.getString(R.string.error_google_auth_failed)
        )
        return Result.failure(
            workDataOf(
                BackupWorkManager.KEY_MESSAGE to appContext.getString(R.string.error_google_auth_failed)
            )
        )
    }

    private fun Throwable.isNetworkFailure(): Boolean = this is UnknownHostException ||
            this is ConnectException ||
            this is SocketTimeoutException ||
            this is HttpRequestTimeoutException

    // Result subclasses are obfuscated in release builds, so log a fixed label
    private fun Result.label(): String = when (this) {
        is Result.Success -> "success"
        is Result.Retry -> "retry"
        is Result.Failure -> "failure"
        else -> "unknown"
    }

    private fun resultForHttpCode(code: Int): Result = when (code) {
        in listOf(400, 401, 404, 429) -> Result.failure(
            workDataOf(
                BackupWorkManager.KEY_MESSAGE to appContext.getString(R.string.error_app_data_backup_failed)
            )
        )

        else -> Result.retry()
    }
}