package dev.ridill.oar.util

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toKString
import platform.Foundation.NSTimeZone
import platform.Foundation.resetSystemTimeZone
import platform.posix.getenv
import platform.posix.setenv
import platform.posix.unsetenv

/**
 * kotlinx-datetime reads `NSTimeZone.systemTimeZone` after resetting Foundation's cache, and the
 * system zone follows the `TZ` environment variable, so set that and reset the cache.
 */
@OptIn(ExperimentalForeignApi::class)
actual object TestTimeZone {
    private var saved = false
    private var originalTz: String? = null

    actual fun set(zoneId: String) {
        if (!saved) {
            originalTz = getenv("TZ")?.toKString()
            saved = true
        }
        setenv("TZ", zoneId, 1)
        NSTimeZone.resetSystemTimeZone()
    }

    actual fun reset() {
        if (!saved) return
        originalTz?.let { setenv("TZ", it, 1) } ?: unsetenv("TZ")
        NSTimeZone.resetSystemTimeZone()
        saved = false
        originalTz = null
    }
}
