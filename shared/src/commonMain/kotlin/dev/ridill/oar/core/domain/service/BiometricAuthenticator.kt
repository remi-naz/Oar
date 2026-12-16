package dev.ridill.oar.core.domain.service

/**
 * Confirms the device owner with biometrics or the device's screen lock, as the app lock and the
 * backup encryption settings need.
 *
 * iOS implements this. Android still prompts through `BiometricUtil` in `app`, from the nav
 * entries, until they move to `shared`.
 */
internal interface BiometricAuthenticator {

    fun availability(): BiometricAvailability

    /**
     * Shows the platform prompt with [reason] and suspends until the user finishes it.
     * @return true if the user was confirmed, false if they failed or cancelled
     */
    suspend fun authenticate(reason: String): Boolean
}

internal enum class BiometricAvailability {
    AVAILABLE,

    /** The device has the hardware, but no biometric or screen lock is set up */
    NONE_ENROLLED,

    /** No usable hardware, or it is locked out or turned off */
    HARDWARE_UNAVAILABLE
}
