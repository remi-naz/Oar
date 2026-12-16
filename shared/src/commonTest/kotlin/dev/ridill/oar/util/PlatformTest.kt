package dev.ridill.oar.util

/**
 * Base class for common tests that need the platform: on the Android host it runs the test under
 * Robolectric, which gives a `Context` for Room's Android builder and Compose Resources lookups;
 * on iOS it adds nothing.
 */
expect abstract class PlatformTest()
