package dev.ridill.oar.core.data.util

import android.app.PendingIntent

/** Flags for every PendingIntent the app creates: replace extras on reuse, never mutable. */
internal val DefaultPendingIntentFlags: Int
    get() = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
