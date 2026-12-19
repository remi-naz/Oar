package dev.ridill.oar.core.data.notsupported

import dev.ridill.oar.account.data.repository.SignedOutAuthRepository
import dev.ridill.oar.account.domain.model.AuthState
import dev.ridill.oar.core.data.crypto.UnsupportedLegacyCryptoManager
import dev.ridill.oar.core.data.logging.UnsupportedLogExporter
import dev.ridill.oar.core.data.remoteConfig.DefaultRemoteConfigService
import dev.ridill.oar.core.data.util.NotSupportedOnIosException
import dev.ridill.oar.core.domain.crypto.LegacyEncryptionNotSupportedException
import dev.ridill.oar.core.domain.model.Result
import dev.ridill.oar.core.domain.remoteConfig.RemoteConfig
import dev.ridill.oar.settings.data.backup.UnsupportedBackupRepository
import dev.ridill.oar.settings.data.backup.UnsupportedBackupWorkManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull

class NotSupportedServicesTest {

    @Test
    fun remoteConfig_returnsAndroidsUnfetchedValues() {
        assertEquals(
            RemoteConfig(websiteUrl = "", privacyPolicyUrl = "", deleteAccountFeatureEnabled = false),
            DefaultRemoteConfigService().getConfig()
        )
    }

    @Test
    fun auth_isSignedOutAndSignInFails() = runTest {
        val repo = SignedOutAuthRepository()
        assertNull(repo.getSignedInAccount())
        assertEquals(AuthState.UnAuthenticated, repo.getAuthState().first())
        assertIs<Result.Error<*, *>>(repo.signUserInWithToken("token"))
        assertIs<Result.Error<*, *>>(repo.authorizeUserAccount())
        assertIs<Result.Success<*, *>>(repo.signUserOut())
    }

    @Test
    fun backup_findsNothingAndRunsNoWork() = runTest {
        assertIs<Result.Error<*, *>>(UnsupportedBackupRepository().checkForBackup())
        val workManager = UnsupportedBackupWorkManager()
        assertNull(workManager.getPeriodicBackupWorkInfoFlow().first())
        assertNull(workManager.getImmediateDataRestoreWorkInfoFlow().first())
    }

    @Test
    fun legacyCrypto_matchesNothingAndThrowsTheLegacyFormatError() {
        val crypto = UnsupportedLegacyCryptoManager()
        assertFalse(crypto.areHashesMatch("a", "a"))
        assertFailsWith<LegacyEncryptionNotSupportedException> { crypto.hash("password", "salt") }
        assertFailsWith<LegacyEncryptionNotSupportedException> {
            crypto.decrypt(byteArrayOf(1), byteArrayOf(2), "password", "salt")
        }
    }

    @Test
    fun logExport_throws() = runTest {
        assertFailsWith<NotSupportedOnIosException> { UnsupportedLogExporter().exportLogs() }
    }
}
