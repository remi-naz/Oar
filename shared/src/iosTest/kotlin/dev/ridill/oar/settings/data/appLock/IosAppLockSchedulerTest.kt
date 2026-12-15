package dev.ridill.oar.settings.data.appLock

import dev.ridill.oar.settings.domain.appLock.AppAutoLockInterval
import platform.Foundation.NSUserDefaults
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.seconds

class IosAppLockSchedulerTest {

    private val suiteName = "IosAppLockSchedulerTest"
    private val defaults = NSUserDefaults(suiteName = suiteName)
    private var now = 10.days.inWholeNanoseconds
    private val scheduler = IosAppLockScheduler(defaults) { now }

    @AfterTest
    fun tearDown() {
        defaults.removePersistentDomainForName(suiteName)
    }

    @Test
    fun noDeadline_hasNotPassed() {
        assertFalse(scheduler.hasDeadlinePassed())
    }

    @Test
    fun deadline_passesAfterTheInterval() {
        scheduler.schedule(AppAutoLockInterval.THIRTY_SECONDS)

        now += 29.seconds.inWholeNanoseconds
        assertFalse(scheduler.hasDeadlinePassed())
        now += 1.seconds.inWholeNanoseconds
        assertTrue(scheduler.hasDeadlinePassed())
    }

    @Test
    fun immediately_passesAtOnce() {
        scheduler.schedule(AppAutoLockInterval.IMMEDIATELY)

        assertTrue(scheduler.hasDeadlinePassed())
    }

    @Test
    fun deadlineFromBeforeAReboot_hasPassed() {
        scheduler.schedule(AppAutoLockInterval.ONE_MINUTE)

        // The monotonic clock restarts at boot
        now = 5.seconds.inWholeNanoseconds
        assertTrue(scheduler.hasDeadlinePassed())
    }

    @Test
    fun cancel_forgetsTheDeadline() {
        scheduler.schedule(AppAutoLockInterval.IMMEDIATELY)
        scheduler.cancel()

        assertFalse(scheduler.hasDeadlinePassed())
    }

    @Test
    fun exactTiming_isAlwaysAvailable() {
        assertTrue(scheduler.canScheduleExactAlarms())
    }
}
