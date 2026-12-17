package dev.ridill.oar.core.data.notification

import dev.ridill.oar.core.domain.util.logE
import dev.ridill.oar.core.domain.util.logI
import dev.ridill.oar.core.domain.util.logW
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.number
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSDateComponents
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter

/** What a local notification shows. */
internal data class NotificationText(val title: String, val body: String)

/** The system's local notifications, behind an interface so tests need no app bundle. */
internal interface LocalNotificationCenter {
    /** Shows the notification at [at] in the device's time zone, replacing one with the same [identifier]. */
    fun add(identifier: String, at: LocalDateTime, text: NotificationText)

    /** Shows the notification right away, replacing one with the same [identifier]. */
    fun showNow(identifier: String, text: NotificationText)

    fun remove(identifier: String)
}

/**
 * [LocalNotificationCenter] on `UNUserNotificationCenter`, with calendar triggers. The trigger holds
 * the local wall time, not an instant, so it follows time zone changes without being re-registered,
 * which is what Android's time zone receiver does for its alarms. Nothing shows unless the host app
 * has been granted notification permission.
 */
internal class UserNotificationCenter : LocalNotificationCenter {

    private val center: UNUserNotificationCenter
        get() = UNUserNotificationCenter.currentNotificationCenter()

    override fun add(identifier: String, at: LocalDateTime, text: NotificationText) {
        val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(
            dateComponents = at.toDateComponents(),
            repeats = false
        )
        addRequest(identifier, text, trigger)
    }

    override fun showNow(identifier: String, text: NotificationText) {
        addRequest(identifier, text, trigger = null)
    }

    private fun addRequest(
        identifier: String,
        text: NotificationText,
        trigger: UNCalendarNotificationTrigger?
    ) {
        val content = UNMutableNotificationContent().apply {
            setTitle(text.title)
            setBody(text.body)
            setSound(UNNotificationSound.defaultSound)
        }
        val request = UNNotificationRequest.requestWithIdentifier(identifier, content, trigger)
        center.addNotificationRequest(request) { error ->
            if (error != null) logW(TAG) { "Failed to add notification $identifier: ${error.localizedDescription}" }
        }
    }

    override fun remove(identifier: String) {
        center.removePendingNotificationRequestsWithIdentifiers(listOf(identifier))
        center.removeDeliveredNotificationsWithIdentifiers(listOf(identifier))
    }

    private fun LocalDateTime.toDateComponents(): NSDateComponents = NSDateComponents().apply {
        calendar = NSCalendar(calendarIdentifier = NSCalendarIdentifierGregorian)
        year = this@toDateComponents.year.toLong()
        month = this@toDateComponents.month.number.toLong()
        day = this@toDateComponents.day.toLong()
        hour = this@toDateComponents.hour.toLong()
        minute = this@toDateComponents.minute.toLong()
        second = this@toDateComponents.second.toLong()
    }
}

/**
 * Runs notification changes one at a time, in the order they were asked for. The text comes from
 * Compose Resources, which is read in a coroutine, and a cancel must never overtake the add it
 * follows.
 */
internal class LocalNotificationScheduler(
    private val center: LocalNotificationCenter,
    scope: CoroutineScope
) {
    private val operations = Channel<suspend () -> Unit>(Channel.UNLIMITED)

    init {
        scope.launch {
            for (operation in operations) {
                try {
                    operation()
                } catch (e: Exception) {
                    logE(e, TAG) { "Notification change failed" }
                }
            }
        }
    }

    fun schedule(identifier: String, at: LocalDateTime, text: suspend () -> NotificationText) {
        operations.trySend {
            center.add(identifier, at, text())
            logI(TAG) { "Notification $identifier set for $at" }
        }
    }

    fun showNow(identifier: String, text: suspend () -> NotificationText) {
        operations.trySend {
            center.showNow(identifier, text())
            logI(TAG) { "Notification $identifier shown" }
        }
    }

    fun cancel(identifier: String) {
        operations.trySend {
            center.remove(identifier)
            logI(TAG) { "Notification $identifier cancelled" }
        }
    }
}

private const val TAG = "LocalNotifications"
