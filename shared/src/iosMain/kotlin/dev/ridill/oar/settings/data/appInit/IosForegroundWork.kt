package dev.ridill.oar.settings.data.appInit

import dev.ridill.oar.core.data.preferences.PreferencesManager
import dev.ridill.oar.core.domain.util.logI
import dev.ridill.oar.settings.data.backup.IosBackupWorkManager
import dev.ridill.oar.settings.domain.appInit.AppInitWorkManager
import kotlinx.coroutines.flow.first

/**
 * What the iOS host app runs each time the app comes to the foreground. Nothing runs before
 * onboarding is done: onboarding starts the first cycle from the budget and start day the user
 * picks, as on Android, where no init worker runs before onboarding either.
 */
internal class IosForegroundWork(
    private val preferencesManager: PreferencesManager,
    private val appInitWorkManager: AppInitWorkManager,
    // Null without Google sign-in, where there is no Drive backup
    private val backupWorkManager: IosBackupWorkManager?
) {
    suspend fun run() {
        if (preferencesManager.preferences.first().showOnboarding) {
            logI(TAG) { "Onboarding not done, skipping foreground work" }
            return
        }
        appInitWorkManager.startAlarmsAndReminderInitWorkers()
        backupWorkManager?.resumePeriodicBackup()
    }

    private companion object {
        const val TAG = "IosForegroundWork"
    }
}
