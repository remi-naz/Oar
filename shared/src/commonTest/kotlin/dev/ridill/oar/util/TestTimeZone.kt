package dev.ridill.oar.util

/**
 * Pins the zone that `TimeZone.currentSystemDefault()` returns, for tests whose results depend on
 * it (`DEV-68`). Call [set] in `@BeforeTest` (and again inside a test to switch zones) and [reset]
 * in `@AfterTest`; [reset] restores the zone that was in place before the first [set].
 */
expect object TestTimeZone {
    fun set(zoneId: String)
    fun reset()
}
