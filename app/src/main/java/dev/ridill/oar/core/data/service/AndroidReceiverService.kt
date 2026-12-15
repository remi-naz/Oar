package dev.ridill.oar.core.data.service

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import dev.ridill.oar.application.BootReceiver
import dev.ridill.oar.application.TimeOrTimezoneChangeReceiver
import dev.ridill.oar.core.domain.service.ReceiverService
import dev.ridill.oar.schedules.domain.scheduleReminder.MarkScheduleAsPaidActionReceiver

internal class AndroidReceiverService(
    private val context: Context
) : ReceiverService {
    override fun toggleNotificationActionReceivers(enable: Boolean) {
        toggleReceiver(MarkScheduleAsPaidActionReceiver::class.java, enable)
    }

    override fun toggleBootAndTimeReceivers(enable: Boolean) {
        toggleReceiver(BootReceiver::class.java, enable)
        toggleReceiver(TimeOrTimezoneChangeReceiver::class.java, enable)
    }

    private fun toggleReceiver(receiverClass: Class<*>, enable: Boolean) {
        val componentName = ComponentName(context, receiverClass)
        val newState = if (enable) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        else PackageManager.COMPONENT_ENABLED_STATE_DISABLED

        context.packageManager.setComponentEnabledSetting(
            componentName,
            newState,
            PackageManager.DONT_KILL_APP
        )
    }
}