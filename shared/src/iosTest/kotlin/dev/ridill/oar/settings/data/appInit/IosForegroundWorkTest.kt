package dev.ridill.oar.settings.data.appInit

import dev.ridill.oar.core.domain.model.OarPreferences
import dev.ridill.oar.fakes.FakeAppInitWorkManager
import dev.ridill.oar.fakes.FakePreferencesManager
import dev.ridill.oar.settings.domain.appLock.AppAutoLockInterval
import dev.ridill.oar.settings.domain.modal.AppTheme
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class IosForegroundWorkTest {

    @Test
    fun beforeOnboarding_startsNothing() = runTest {
        val workManager = FakeAppInitWorkManager()

        foregroundWork(showOnboarding = true, workManager).run()

        assertTrue(workManager.calls.isEmpty())
    }

    @Test
    fun afterOnboarding_startsCycleAndReminderInit() = runTest {
        val workManager = FakeAppInitWorkManager()

        foregroundWork(showOnboarding = false, workManager).run()

        assertEquals(listOf("startAlarmsAndReminderInitWorkers"), workManager.calls)
    }

    private fun foregroundWork(
        showOnboarding: Boolean,
        workManager: FakeAppInitWorkManager
    ) = IosForegroundWork(
        preferencesManager = FakePreferencesManager(initial = preferences(showOnboarding)),
        appInitWorkManager = workManager,
        // Periodic backup is covered by IosBackupWorkManagerTest
        backupWorkManager = null
    )

    private fun preferences(showOnboarding: Boolean) = OarPreferences(
        showOnboarding = showOnboarding,
        appTheme = AppTheme.SYSTEM_DEFAULT,
        dynamicColorsEnabled = false,
        lastBackupDateTime = null,
        allTransactionsShowExcludedOption = false,
        appLockEnabled = false,
        appAutoLockInterval = AppAutoLockInterval.IMMEDIATELY,
        isAppLocked = false,
        screenSecurityEnabled = false,
        fatalBackupError = null,
        remoteConfigForceRefreshRequired = false
    )
}
