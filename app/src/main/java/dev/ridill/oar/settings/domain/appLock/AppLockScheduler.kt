package dev.ridill.oar.settings.domain.appLock

/** Locks the app once it has been in the background for the selected [AppAutoLockInterval]. */
interface AppLockScheduler {
    /** Whether short intervals can be honoured exactly; otherwise the lock may fire late. */
    fun canScheduleExactAlarms(): Boolean

    /**
     * Whether the auto lock interval has already run out since [schedule] was called.
     * The lock can fire late (or be lost, e.g. across a reboot), so callers use this
     * on return to the app instead of relying on it having fired.
     */
    fun hasDeadlinePassed(): Boolean

    fun schedule(interval: AppAutoLockInterval)

    /** Cancels the pending lock and forgets the deadline. */
    fun cancel()
}
