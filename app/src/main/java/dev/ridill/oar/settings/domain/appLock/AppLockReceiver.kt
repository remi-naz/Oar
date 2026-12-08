package dev.ridill.oar.settings.domain.appLock

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dev.ridill.oar.core.data.preferences.PreferencesManager
import dev.ridill.oar.core.domain.util.logE
import dev.ridill.oar.core.domain.util.logI
import dev.ridill.oar.core.domain.util.rethrowIfCoroutineCancellation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import dev.ridill.oar.di.OarQualifier

class AppLockReceiver : BroadcastReceiver(), KoinComponent {

    private val applicationScope: CoroutineScope by inject(OarQualifier.ApplicationScope)

    private val preferencesManager: PreferencesManager by inject()

    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action != ACTION_LOCK_APP) return
        logI(TAG) { "App lock alarm received" }
        val pendingResult = goAsync()
        applicationScope.launch {
            try {
                // Don't leave a stale locked flag behind if app lock was turned off meanwhile
                if (preferencesManager.preferences.first().appLockEnabled) {
                    preferencesManager.updateAppLocked(true)
                    logI(TAG) { "App locked" }
                }
            } catch (t: Throwable) {
                t.rethrowIfCoroutineCancellation()
                logE(t, TAG) { "Failed to lock app" }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_LOCK_APP = "dev.ridill.oar.ACTION_LOCK_APP"
    }
}

private const val TAG = "AppLockReceiver"
