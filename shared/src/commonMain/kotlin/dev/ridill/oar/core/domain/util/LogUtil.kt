package dev.ridill.oar.core.domain.util

import co.touchlab.kermit.Logger

@PublishedApi
internal const val DEFAULT_LOG_TAG = "AppDebug"

inline fun logI(tag: String? = null, crossinline message: () -> String) {
    Logger.i(tag = tag ?: DEFAULT_LOG_TAG) { message() }
}

inline fun logE(
    throwable: Throwable,
    tag: String? = null,
    crossinline message: () -> String = { String.Empty }
) {
    Logger.e(throwable = throwable, tag = tag ?: DEFAULT_LOG_TAG) { message() }
}

inline fun logD(tag: String? = null, crossinline message: () -> String) {
    Logger.d(tag = tag ?: DEFAULT_LOG_TAG) { message() }
}

/**
 * For failures worth a line in the log file but not a stack trace.
 * Prefer this with the exception class name over logE when a throwable's message could hold personal data.
 */
inline fun logW(tag: String? = null, crossinline message: () -> String) {
    Logger.w(tag = tag ?: DEFAULT_LOG_TAG) { message() }
}
