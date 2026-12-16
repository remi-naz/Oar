package dev.ridill.oar.util

import java.util.Locale
import java.util.TimeZone

/** Sets the JVM default zone, which kotlinx-datetime reads, and pins the locale to US. */
actual object TestTimeZone {
    private var originalZone: TimeZone? = null
    private var originalLocale: Locale? = null

    actual fun set(zoneId: String) {
        if (originalZone == null) {
            originalZone = TimeZone.getDefault()
            originalLocale = Locale.getDefault()
        }
        TimeZone.setDefault(TimeZone.getTimeZone(zoneId))
        Locale.setDefault(Locale.US)
    }

    actual fun reset() {
        originalZone?.let(TimeZone::setDefault)
        originalLocale?.let(Locale::setDefault)
        originalZone = null
        originalLocale = null
    }
}
