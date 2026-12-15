package dev.ridill.oar.core.data.messaging

import com.google.firebase.messaging.RemoteMessage
import dev.ridill.oar.core.domain.messaging.PushMessage

internal fun RemoteMessage.toPushMessage(): PushMessage {
    return when (val type = data[PushMessage.Types.KEY]) {
        PushMessage.Types.REFRESH_REMOTE_CONFIG -> PushMessage.RefreshRemoteConfig
        else -> PushMessage.Unknown(type)
    }
}
