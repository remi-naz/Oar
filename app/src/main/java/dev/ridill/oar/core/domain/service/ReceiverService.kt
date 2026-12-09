package dev.ridill.oar.core.domain.service

/** Turns the app's system event receivers on only while something depends on them. */
interface ReceiverService {
    fun toggleNotificationActionReceivers(enable: Boolean)
    fun toggleBootAndTimeReceivers(enable: Boolean)
}
