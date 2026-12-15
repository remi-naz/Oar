package dev.ridill.oar.settings.data.backup

import dev.ridill.oar.core.domain.model.DataError
import dev.ridill.oar.core.domain.model.Result
import dev.ridill.oar.core.domain.model.UiText
import dev.ridill.oar.core.domain.crypto.EncryptionScheme
import dev.ridill.oar.settings.domain.modal.BackupDetails
import dev.ridill.oar.settings.domain.repositoty.BackupRepository
import dev.ridill.oar.settings.domain.repositoty.FatalBackupError
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.error_feature_not_supported_on_device
import kotlinx.datetime.LocalDateTime

/**
 * [BackupRepository] for iOS until Drive backup is built there. Looking for a backup fails with a
 * message saying it isn't supported; the rest does nothing, since no backup can start.
 */
internal class UnsupportedBackupRepository : BackupRepository {
    override suspend fun checkForBackup(): Result<BackupDetails, DataError> = Result.Error(
        DataError.Network.UNKNOWN,
        UiText.StringResource(Res.string.error_feature_not_supported_on_device, true)
    )

    override suspend fun performAppDataBackup() = Unit

    override suspend fun downloadAndCacheBackupData(fileId: String, timestamp: LocalDateTime) = Unit

    override suspend fun performAppDataRestoreFromCache(
        password: String,
        passwordSalt: String,
        scheme: EncryptionScheme,
        timestamp: LocalDateTime
    ) = Unit

    override suspend fun tryClearLocalCache() = Unit

    override suspend fun setBackupError(error: FatalBackupError?) = Unit

    override suspend fun restoreBackupJobs() = Unit
}
