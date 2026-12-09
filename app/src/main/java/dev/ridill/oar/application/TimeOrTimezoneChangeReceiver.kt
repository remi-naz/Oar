package dev.ridill.oar.application

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dev.ridill.oar.core.domain.util.isAnyOf
import dev.ridill.oar.core.domain.util.logE
import dev.ridill.oar.core.domain.util.logI
import dev.ridill.oar.core.domain.util.rethrowIfCoroutineCancellation
import dev.ridill.oar.di.OarQualifier
import dev.ridill.oar.settings.domain.appInit.AppInitWorkManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

private const val TAG = "TimeChangeReceiver"

class TimeOrTimezoneChangeReceiver : BroadcastReceiver(), KoinComponent {

    private val applicationScope: CoroutineScope by inject(OarQualifier.ApplicationScope)

    private val appInitManager: AppInitWorkManager by inject()

    override fun onReceive(context: Context?, intent: Intent?) {
        if (
            intent?.action?.isAnyOf(
                Intent.ACTION_TIME_CHANGED,
                Intent.ACTION_TIMEZONE_CHANGED
            ) != true
        ) return
        logI(TAG) { "Received ${intent.action}, starting init workers" }
        val pendingResult = goAsync()
        applicationScope.launch {
            try {
                appInitManager.startAlarmsAndReminderInitWorkers()
            } catch (t: Throwable) {
                t.rethrowIfCoroutineCancellation()
                logE(t, TAG) { "Failed to start init workers" }
            } finally {
                pendingResult.finish()
            }
        }
    }
}