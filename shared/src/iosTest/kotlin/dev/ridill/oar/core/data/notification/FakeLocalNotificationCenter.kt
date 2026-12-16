package dev.ridill.oar.core.data.notification

import kotlinx.datetime.LocalDateTime

/** Records notification changes in order. */
internal class FakeLocalNotificationCenter : LocalNotificationCenter {
    data class Pending(val at: LocalDateTime, val text: NotificationText)

    val pending = mutableMapOf<String, Pending>()
    val shown = mutableMapOf<String, NotificationText>()
    val log = mutableListOf<String>()

    override fun add(identifier: String, at: LocalDateTime, text: NotificationText) {
        pending[identifier] = Pending(at, text)
        log += "add $identifier"
    }

    override fun showNow(identifier: String, text: NotificationText) {
        shown[identifier] = text
        log += "show $identifier"
    }

    override fun remove(identifier: String) {
        pending.remove(identifier)
        log += "remove $identifier"
    }
}
