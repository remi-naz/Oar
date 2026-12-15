package dev.ridill.oar.settings.data.appLock

import dev.ridill.oar.core.domain.util.logI
import dev.ridill.oar.settings.domain.appLock.AppAutoLockInterval
import dev.ridill.oar.settings.domain.appLock.AppLockScheduler
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSUserDefaults
import platform.posix.CLOCK_MONOTONIC
import platform.posix.clock_gettime_nsec_np

/**
 * [AppLockScheduler] for iOS. Apps can't run a timer in the background, so nothing fires: the
 * deadline is stored, and [hasDeadlinePassed] checks it when the app returns to the foreground,
 * which is also how Android catches a late or lost alarm.
 *
 * The deadline is measured on the monotonic clock, which keeps counting while the device sleeps
 * and can't be changed by the user. It restarts at boot, so a deadline that lies further ahead
 * than the longest interval came from an earlier boot and counts as passed.
 */
internal class IosAppLockScheduler(
    private val defaults: NSUserDefaults = NSUserDefaults.standardUserDefaults,
    private val monotonicNanos: () -> Long = ::currentMonotonicNanos
) : AppLockScheduler {

    // The lock is checked on return to the app, so it is never late
    override fun canScheduleExactAlarms(): Boolean = true

    override fun hasDeadlinePassed(): Boolean {
        if (defaults.objectForKey(KEY_DEADLINE) == null) return false
        return isDeadlinePassed(
            deadline = defaults.integerForKey(KEY_DEADLINE),
            now = monotonicNanos()
        )
    }

    override fun schedule(interval: AppAutoLockInterval) {
        defaults.setInteger(monotonicNanos() + interval.duration.inWholeNanoseconds, KEY_DEADLINE)
        logI(TAG) { "App lock deadline set in ${interval.duration}" }
    }

    override fun cancel() {
        defaults.removeObjectForKey(KEY_DEADLINE)
        logI(TAG) { "App lock deadline cleared" }
    }
}

/** A deadline further away than any interval allows was set before a reboot. */
internal fun isDeadlinePassed(deadline: Long, now: Long): Boolean =
    now >= deadline || deadline - now > MAX_INTERVAL_NANOS

private val MAX_INTERVAL_NANOS = AppAutoLockInterval.entries.maxOf { it.duration }.inWholeNanoseconds

@OptIn(ExperimentalForeignApi::class)
private fun currentMonotonicNanos(): Long = clock_gettime_nsec_np(CLOCK_MONOTONIC.toUInt()).toLong()

private const val TAG = "AppLockScheduler"
private const val KEY_DEADLINE = "app_lock_timer.deadline_monotonic_nanos"
