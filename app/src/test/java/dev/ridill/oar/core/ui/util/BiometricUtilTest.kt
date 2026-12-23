package dev.ridill.oar.core.ui.util

import android.content.Context
import androidx.biometric.AuthenticationRequest
import androidx.biometric.AuthenticationResult
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BiometricUtilTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun authenticationRequest_allowsWeakBiometricsOrDeviceCredential() {
        val request = BiometricUtil.authenticationRequest(context) as AuthenticationRequest.Biometric

        assertThat(request.minStrength).isEqualTo(AuthenticationRequest.Biometric.Strength.Class2)
        assertThat(request.authFallbacks)
            .containsExactly(AuthenticationRequest.Biometric.Fallback.DeviceCredential)
        assertThat(BiometricUtil.DefaultBiometricAuthenticators).isEqualTo(
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL
        )
    }

    @Test
    fun authenticationRequest_usesAppNameTitleAndScreenLockSubtitle() {
        val request = BiometricUtil.authenticationRequest(context) as AuthenticationRequest.Biometric

        assertThat(request.title).isEqualTo("Unlock Oar")
        assertThat(request.subtitle).isEqualTo("Use your biometric or screen lock to continue")
        assertThat(request.isConfirmationRequired).isTrue()
    }

    @Test
    fun resultCallback_success_callsOnSuccessOnly() {
        val calls = mutableListOf<String>()
        val callback = callbackRecording(calls)

        callback.onAuthResult(AuthenticationResult.Success(null, BiometricPrompt.AUTHENTICATION_RESULT_TYPE_BIOMETRIC))

        assertThat(calls).containsExactly("success")
    }

    @Test
    fun resultCallback_error_passesSystemMessageToOnError() {
        val calls = mutableListOf<String>()
        val callback = callbackRecording(calls)

        callback.onAuthResult(AuthenticationResult.Error(BiometricPrompt.ERROR_USER_CANCELED, "Canceled by user"))

        assertThat(calls).containsExactly("error:Canceled by user")
    }

    @Test
    fun resultCallback_failedAttempt_callsOnAttemptFailedOnly() {
        val calls = mutableListOf<String>()
        val callback = callbackRecording(calls)

        callback.onAuthAttemptFailed()

        assertThat(calls).containsExactly("attemptFailed")
    }

    @Test
    fun promptGate_whilePromptIsOpen_ignoresAnotherOpen() {
        var shown = 0
        val gate = AuthenticationPromptGate()

        gate.open { shown++ }
        gate.open { shown++ }

        assertThat(shown).isEqualTo(1)
    }

    @Test
    fun promptGate_afterPromptCloses_opensAgain() {
        var shown = 0
        val gate = AuthenticationPromptGate()

        gate.open { shown++ }
        gate.onPromptClosed()
        gate.open { shown++ }

        assertThat(shown).isEqualTo(2)
    }

    private fun callbackRecording(calls: MutableList<String>) = BiometricUtil.resultCallback(
        onSuccess = { calls += "success" },
        onError = { calls += "error:$it" },
        onAttemptFailed = { calls += "attemptFailed" }
    )
}
