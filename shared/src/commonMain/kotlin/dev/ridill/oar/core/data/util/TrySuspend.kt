package dev.ridill.oar.core.data.util

import dev.ridill.oar.core.domain.util.logE
import dev.ridill.oar.core.domain.util.rethrowIfCoroutineCancellation

suspend inline fun <T> trySuspend(
    crossinline block: suspend () -> T
): T? = try {
    block()
} catch (t: Throwable) {
    t.rethrowIfCoroutineCancellation()
    logE(t, "trySuspend")
    null
}
