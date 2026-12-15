package dev.ridill.oar.core.data.service

import dev.ridill.oar.core.domain.service.BiometricAvailability
import platform.LocalAuthentication.LAErrorBiometryLockout
import platform.LocalAuthentication.LAErrorBiometryNotAvailable
import platform.LocalAuthentication.LAErrorBiometryNotEnrolled
import platform.LocalAuthentication.LAErrorPasscodeNotSet
import kotlin.test.Test
import kotlin.test.assertEquals

class IosBiometricAuthenticatorTest {

    @Test
    fun nothingSetUp_isNoneEnrolled() {
        assertEquals(BiometricAvailability.NONE_ENROLLED, biometricAvailabilityFor(LAErrorPasscodeNotSet))
        assertEquals(BiometricAvailability.NONE_ENROLLED, biometricAvailabilityFor(LAErrorBiometryNotEnrolled))
    }

    @Test
    fun otherFailures_areHardwareUnavailable() {
        assertEquals(BiometricAvailability.HARDWARE_UNAVAILABLE, biometricAvailabilityFor(LAErrorBiometryNotAvailable))
        assertEquals(BiometricAvailability.HARDWARE_UNAVAILABLE, biometricAvailabilityFor(LAErrorBiometryLockout))
        assertEquals(BiometricAvailability.HARDWARE_UNAVAILABLE, biometricAvailabilityFor(null))
    }

    @Test
    fun availability_answersWithoutPrompting() {
        // The simulator has no passcode set up, so this only checks the call completes
        IosBiometricAuthenticator().availability()
    }
}
