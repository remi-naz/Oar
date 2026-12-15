package dev.ridill.oar.account.presentation.util

import android.app.PendingIntent
import android.content.Intent
import androidx.activity.result.IntentSenderRequest
import dev.ridill.oar.account.domain.service.AuthorizationResolution
import dev.ridill.oar.account.domain.service.AuthorizationResponse

/** On Android, authorization is resolved by launching Play Services' consent screen. */
internal class PendingIntentResolution(val pendingIntent: PendingIntent) : AuthorizationResolution

internal class IntentAuthorizationResponse(val intent: Intent) : AuthorizationResponse

/** Every resolution on Android comes from [DefaultAuthorizationService], so it wraps a PendingIntent. */
internal fun AuthorizationResolution.toIntentSenderRequest(): IntentSenderRequest =
    IntentSenderRequest.Builder((this as PendingIntentResolution).pendingIntent).build()
