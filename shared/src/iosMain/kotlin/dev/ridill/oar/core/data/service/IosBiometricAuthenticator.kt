package dev.ridill.oar.core.data.service

import dev.ridill.oar.core.domain.service.BiometricAuthenticator
import dev.ridill.oar.core.domain.service.BiometricAvailability
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCObjectVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSError
import platform.LocalAuthentication.LAContext
import platform.LocalAuthentication.LAErrorBiometryNotEnrolled
import platform.LocalAuthentication.LAErrorPasscodeNotSet
import platform.LocalAuthentication.LAPolicyDeviceOwnerAuthentication
import kotlin.coroutines.resume

/**
 * [BiometricAuthenticator] backed by `LAContext`. The policy accepts biometrics or the device
 * passcode, as Android's BIOMETRIC_WEAK or DEVICE_CREDENTIAL does.
 */
@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
internal class IosBiometricAuthenticator : BiometricAuthenticator {

    override fun availability(): BiometricAvailability = memScoped {
        val error = alloc<ObjCObjectVar<NSError?>>()
        val canEvaluate = LAContext().canEvaluatePolicy(LAPolicyDeviceOwnerAuthentication, error.ptr)
        if (canEvaluate) BiometricAvailability.AVAILABLE
        else biometricAvailabilityFor(error.value?.code)
    }

    override suspend fun authenticate(reason: String): Boolean {
        val context = LAContext()
        return suspendCancellableCoroutine { continuation ->
            continuation.invokeOnCancellation { context.invalidate() }
            context.evaluatePolicy(LAPolicyDeviceOwnerAuthentication, reason) { success, _ ->
                if (continuation.isActive) continuation.resume(success)
            }
        }
    }
}

/** Maps the `LAError` code from a failed policy check; lockout and missing hardware are unavailable. */
internal fun biometricAvailabilityFor(errorCode: Long?): BiometricAvailability = when (errorCode) {
    LAErrorPasscodeNotSet, LAErrorBiometryNotEnrolled -> BiometricAvailability.NONE_ENROLLED
    else -> BiometricAvailability.HARDWARE_UNAVAILABLE
}
