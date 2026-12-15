package dev.ridill.oar.core.ui.util

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import kotlin.system.exitProcess

internal fun Context.findActivity(): Activity {
    var context = this
    while (context is ContextWrapper) {
        if (context is Activity) return context
        context = context.baseContext
    }
    throw IllegalStateException("no activity")
}

internal fun Context.isPermissionGranted(
    permissionString: String
): Boolean = ContextCompat.checkSelfPermission(this, permissionString) ==
        PackageManager.PERMISSION_GRANTED

internal fun Activity.shouldShowPermissionRationale(
    permission: String
): Boolean = ActivityCompat.shouldShowRequestPermissionRationale(this, permission)

internal fun Context.launchAppNotificationSettings() {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
    }
    startActivity(intent)
}

/**
 * Opens the system screen to allow exact alarms for this app. No-op below Android 12,
 * where the permission is granted implicitly.
 */
internal fun Context.launchExactAlarmPermissionSettings() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
        data = Uri.fromParts("package", packageName, null)
    }
    startActivity(intent)
}

internal fun Context.launchShareFile(
    uri: Uri,
    mimeType: String,
    chooserTitle: String
) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    startActivity(Intent.createChooser(intent, chooserTitle))
}

internal fun Context.launchAppSettings() {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", packageName, null)
    }
    startActivity(intent)
}

internal fun Context.restartApplication(
    editIntent: Intent.() -> Unit = {}
) {
    val intent = packageManager.getLaunchIntentForPackage(packageName)?.apply {
        addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        editIntent()
    }
    startActivity(intent)
    exitProcess(0)
}