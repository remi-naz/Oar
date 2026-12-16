package dev.ridill.oar.core.data.service

import dev.ridill.oar.core.domain.service.ReceiverService

/** iOS has no broadcast receivers to turn on or off. */
internal class NoOpReceiverService : ReceiverService {
    override fun toggleNotificationActionReceivers(enable: Boolean) = Unit
    override fun toggleBootAndTimeReceivers(enable: Boolean) = Unit
}
