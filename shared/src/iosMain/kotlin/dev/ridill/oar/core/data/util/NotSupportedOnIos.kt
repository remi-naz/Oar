package dev.ridill.oar.core.data.util

/**
 * Thrown by an iOS service whose feature isn't built for iOS yet (Google sign-in, Drive backup,
 * password-based encryption, log export). Callers already handle a failure from these services.
 */
internal class NotSupportedOnIosException(feature: String) :
    UnsupportedOperationException("$feature is not supported on iOS yet")
