package dev.ridill.oar.core.data.preferences

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import dev.ridill.oar.settings.domain.modal.AppTheme
import dev.ridill.oar.settings.domain.repositoty.FatalBackupError
import dev.ridill.oar.util.assertThat
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import okio.FileSystem
import okio.Path

class PreferencesManagerResetTest {

    private val directory: Path =
        FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "oar-prefs-test-${Random.nextLong().toULong()}"

    private val dataStoreScope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    @AfterTest
    fun tearDown() {
        dataStoreScope.cancel()
        FileSystem.SYSTEM.deleteRecursively(directory)
    }

    private fun manager() = PreferencesManagerImpl(
        PreferenceDataStoreFactory.createWithPath(
            scope = dataStoreScope,
            produceFile = { directory / "prefs.preferences_pb" }
        )
    )

    @Test
    fun resetDataPreferences_clearsDataAndSecurityFieldsAndReenablesOnboarding_keepsAppearance() = runTest {
        val manager = manager()
        manager.updateAppThem(AppTheme.DARK)
        manager.updateAppLockEnabled(true)
        manager.updateScreenSecurityEnabled(true)
        manager.concludeOnboarding()
        manager.updateLastBackupTimestamp(LocalDateTime(2026, 1, 1, 10, 0))
        manager.updateFatalBackupError(FatalBackupError.entries.first())
        manager.updateAllTransactionsShowExcludedOption(false)

        manager.resetDataPreferences()

        val prefs = manager.preferences.first()
        assertThat(prefs.lastBackupDateTime).isNull()
        assertThat(prefs.fatalBackupError).isNull()
        assertThat(prefs.allTransactionsShowExcludedOption).isTrue()
        assertThat(prefs.showOnboarding).isTrue()
        // Security toggles are reset along with the data they protected
        assertThat(prefs.appLockEnabled).isFalse()
        assertThat(prefs.screenSecurityEnabled).isFalse()

        assertThat(prefs.appTheme).isEqualTo(AppTheme.DARK)
    }
}
