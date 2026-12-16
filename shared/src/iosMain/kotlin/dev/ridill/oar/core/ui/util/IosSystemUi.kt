package dev.ridill.oar.core.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSBundle
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenNotificationSettingsURLString
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusEphemeral
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNUserNotificationCenter
import kotlin.coroutines.resume

/** Opens [url] in the system browser or the app that handles it. */
internal fun openUrl(url: String) {
    val nsUrl = NSURL.URLWithString(url) ?: return
    UIApplication.sharedApplication.openURL(nsUrl, options = emptyMap<Any?, Any>(), completionHandler = null)
}

/** Opens this app's notification settings in the Settings app. */
internal fun openAppNotificationSettings() = openUrl(UIApplicationOpenNotificationSettingsURLString)

/** `CFBundleShortVersionString` of the host app, or an empty string in a test binary. */
internal fun appVersionName(): String =
    NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: ""

/** Whether the user lets the app show notifications. */
internal suspend fun isNotificationPermissionGranted(): Boolean =
    suspendCancellableCoroutine { continuation ->
        UNUserNotificationCenter.currentNotificationCenter()
            .getNotificationSettingsWithCompletionHandler { settings ->
                val status = settings?.authorizationStatus
                val granted = status == UNAuthorizationStatusAuthorized ||
                        status == UNAuthorizationStatusProvisional ||
                        status == UNAuthorizationStatusEphemeral
                if (continuation.isActive) continuation.resume(granted)
            }
    }

/**
 * Asks for permission to show notifications. iOS shows its prompt only the first time; after that
 * this returns the answer the user gave then.
 */
internal suspend fun requestNotificationPermission(): Boolean =
    suspendCancellableCoroutine { continuation ->
        UNUserNotificationCenter.currentNotificationCenter().requestAuthorizationWithOptions(
            UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge
        ) { granted, _ ->
            if (continuation.isActive) continuation.resume(granted)
        }
    }

/** Whether notifications are allowed, checked again each time the screen resumes. */
@Composable
internal fun rememberNotificationPermissionGranted(): Boolean {
    var granted by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    LifecycleResumeEffect(Unit) {
        val job = scope.launch {
            granted = isNotificationPermissionGranted()
        }
        onPauseOrDispose { job.cancel() }
    }
    return granted
}
