package dev.ridill.oar.core.ui.util

import android.content.Context
import androidx.biometric.AuthenticationRequest
import androidx.biometric.AuthenticationResult
import androidx.biometric.AuthenticationResultCallback
import androidx.biometric.BiometricManager
import androidx.biometric.compose.rememberAuthenticationLauncher
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.retain.retain
import androidx.compose.ui.platform.LocalContext
import dev.ridill.oar.R

internal object BiometricUtil {
    val DefaultBiometricAuthenticators: Int
        get() = BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.DEVICE_CREDENTIAL

    /**
     * The prompt used by the app lock and the backup encryption reset: class 2 (weak) biometrics
     * or the device credential, the same authenticators as [DefaultBiometricAuthenticators].
     */
    fun authenticationRequest(context: Context): AuthenticationRequest {
        val title = context.getString(
            R.string.biometric_prompt_title_app_name,
            context.getString(R.string.app_name)
        )
        val subtitle = context.getString(R.string.biometric_or_screen_lock_prompt_message)
        return AuthenticationRequest.biometricRequest(
            title,
            AuthenticationRequest.Biometric.Fallback.DeviceCredential
        ) {
            setSubtitle(subtitle)
            setMinStrength(AuthenticationRequest.Biometric.Strength.Class2)
        }
    }

    /**
     * Success goes to [onSuccess] and an error (including the user cancelling) to [onError] with
     * the system's message. A wrong fingerprint or face goes to [onAttemptFailed]; the prompt
     * stays open then.
     */
    fun resultCallback(
        onSuccess: () -> Unit,
        onError: (CharSequence) -> Unit,
        onAttemptFailed: () -> Unit
    ): AuthenticationResultCallback = object : AuthenticationResultCallback {
        override fun onAuthResult(result: AuthenticationResult) {
            when (result) {
                is AuthenticationResult.Success -> onSuccess()
                is AuthenticationResult.Error -> onError(result.errString)
                // Oar sets no custom fallback options
                is AuthenticationResult.CustomFallbackSelected -> Unit
            }
        }

        override fun onAuthAttemptFailed() = onAttemptFailed()
    }
}

/**
 * Lets one authentication prompt open at a time. Since 1.4.0 the library cancels an open prompt
 * when it is asked for another one, and the late cancellation then breaks the new prompt. The app
 * lock asks again on every activity start, also when a rotation recreates the activity.
 */
internal class AuthenticationPromptGate {
    private var isPromptOpen = false

    fun open(showPrompt: () -> Unit) {
        if (isPromptOpen) return
        isPromptOpen = true
        showPrompt()
    }

    fun onPromptClosed() {
        isPromptOpen = false
    }
}

/**
 * Remembers an authentication launcher for the current screen and returns a function that shows
 * the prompt from [BiometricUtil.authenticationRequest], or does nothing while the prompt is
 * already open. The prompt survives rotation, and the result comes back through the callbacks of
 * the latest composition.
 */
@Composable
internal fun rememberOarAuthenticationLauncher(
    onSuccess: () -> Unit,
    onError: (CharSequence) -> Unit = {},
    onAttemptFailed: () -> Unit = {}
): () -> Unit {
    val context = LocalContext.current
    // Retained, not saved: the open prompt survives rotation but not process death
    val gate = retain { AuthenticationPromptGate() }
    val launcher = rememberAuthenticationLauncher(
        BiometricUtil.resultCallback(
            onSuccess = {
                gate.onPromptClosed()
                onSuccess()
            },
            onError = { message ->
                gate.onPromptClosed()
                onError(message)
            },
            onAttemptFailed = onAttemptFailed
        )
    )
    return remember(launcher, context, gate) {
        {
            gate.open { launcher.launch(BiometricUtil.authenticationRequest(context)) }
        }
    }
}
