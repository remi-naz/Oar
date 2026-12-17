package dev.ridill.oar.application

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.window.ComposeUIViewController
import androidx.lifecycle.compose.LifecycleStartEffect
import dev.ridill.oar.core.domain.model.UiText
import dev.ridill.oar.core.domain.service.BiometricAuthenticator
import dev.ridill.oar.core.domain.service.BiometricAvailability
import dev.ridill.oar.core.ui.components.CollectFlowEffect
import dev.ridill.oar.core.ui.navigation.iosOarEntries
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.biometric_or_screen_lock_prompt_message
import dev.ridill.oar.shared.resources.error_biometric_auth_failed
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import platform.UIKit.UIViewController

/**
 * The view controller the iOS host app shows: the whole app, as `OarActivity` shows it on Android.
 * Call `initOarKoin()` before creating it. Public for Swift.
 */
@Suppress("FunctionName")
fun MainViewController(): UIViewController = ComposeUIViewController {
    OarIosRoot()
}

/** What `OarActivity` does around `OarApp`: the app lock lifecycle and the unlock prompt. */
@Composable
private fun OarIosRoot() {
    val viewModel: OarViewModel = koinViewModel()
    val biometricAuthenticator: BiometricAuthenticator = koinInject()
    val scope = rememberCoroutineScope()
    val reason = stringResource(Res.string.biometric_or_screen_lock_prompt_message)

    fun unlock() {
        // As on Android, nothing is shown when the device cannot authenticate the user
        if (biometricAuthenticator.availability() != BiometricAvailability.AVAILABLE) return
        scope.launch {
            if (biometricAuthenticator.authenticate(reason)) {
                viewModel.onAppLockAuthSucceeded()
            } else {
                viewModel.updateAppLockErrorMessage(
                    UiText.StringResource(Res.string.error_biometric_auth_failed)
                )
            }
        }
    }

    LifecycleStartEffect(viewModel) {
        viewModel.onAppStart()
        onStopOrDispose { viewModel.onAppStop() }
    }

    CollectFlowEffect(viewModel.events) { event ->
        when (event) {
            OarViewModel.OarEvent.LaunchBiometricAuthentication -> unlock()
        }
    }

    OarApp(
        viewModel = viewModel,
        platformEntries = { navigator -> iosOarEntries(navigator) },
        onUnlockClick = ::unlock,
        // iOS apps do not close themselves; the lock screen stays until the user unlocks
        closeApp = {}
    )
}
