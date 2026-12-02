package dev.ridill.oar.util

import org.junit.rules.TestWatcher
import org.junit.runner.Description
import java.util.Locale
import java.util.TimeZone

/**
 * Pins the JVM default time zone and locale for tests whose output depends on them,
 * restoring the originals afterwards.
 */
class DefaultTimeZoneRule(
    private val zoneId: String = "Asia/Kolkata",
    private val locale: Locale = Locale.US
) : TestWatcher() {

    private var originalZone: TimeZone? = null
    private var originalLocale: Locale? = null

    override fun starting(description: Description) {
        originalZone = TimeZone.getDefault()
        originalLocale = Locale.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone(zoneId))
        Locale.setDefault(locale)
    }

    override fun finished(description: Description) {
        originalZone?.let(TimeZone::setDefault)
        originalLocale?.let(Locale::setDefault)
    }
}
