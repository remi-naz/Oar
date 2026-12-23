package dev.ridill.oar.application

import android.Manifest
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation3.runtime.NavKey
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.error_biometric_auth_failed
import dev.ridill.oar.core.data.util.BuildUtil
import dev.ridill.oar.core.domain.model.UiText
import dev.ridill.oar.core.domain.util.logI
import dev.ridill.oar.core.ui.components.CollectFlowEffect
import dev.ridill.oar.core.ui.navigation.androidOarEntries
import dev.ridill.oar.core.ui.util.BiometricUtil
import dev.ridill.oar.core.ui.util.rememberOarAuthenticationLauncher
import dev.ridill.oar.core.ui.util.isPermissionGranted
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class OarActivity : AppCompatActivity() {

    private val viewModel: OarViewModel by viewModel()
    private val pendingDeepLink = mutableStateOf<NavKey?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen().apply {
            setKeepOnScreenCondition { viewModel.showOnboarding.value == null }
        }
        super.onCreate(savedInstanceState)
        this.intent?.let {
            val runConfigRestore = it.getBooleanExtra(RUN_CONFIG_RESTORE_EXTRA, false)
            logI(OarActivity::class.simpleName) { "$RUN_CONFIG_RESTORE_EXTRA = $runConfigRestore" }
            if (runConfigRestore) viewModel.startConfigRestore()
        }
        pendingDeepLink.value = OarDeepLink.resolve(intent)
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.screenSecurityEnabled.collectLatest { enabled ->
                        if (enabled) {
                            window.setFlags(
                                WindowManager.LayoutParams.FLAG_SECURE,
                                WindowManager.LayoutParams.FLAG_SECURE
                            )
                        } else {
                            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                        }
                    }
                }
            }
        }

        setContent {
            val launchAuthentication = rememberOarAuthenticationLauncher(
                onSuccess = viewModel::onAppLockAuthSucceeded,
                onError = { message ->
                    viewModel.updateAppLockErrorMessage(UiText.DynamicString(message.toString()))
                },
                onAttemptFailed = {
                    viewModel.updateAppLockErrorMessage(UiText.StringResource(Res.string.error_biometric_auth_failed))
                }
            )
            val checkAndLaunchBiometric by rememberUpdatedState {
                if (canAuthenticateWithBiometrics()) launchAuthentication()
            }

            CollectFlowEffect(viewModel.events) { event ->
                when (event) {
                    OarViewModel.OarEvent.LaunchBiometricAuthentication -> checkAndLaunchBiometric()
                }
            }

            OarApp(
                viewModel = viewModel,
                platformEntries = { navigator -> androidOarEntries(navigator) },
                onUnlockClick = checkAndLaunchBiometric,
                closeApp = ::finish,
                pendingDeepLink = pendingDeepLink.value,
                onDeepLinkConsumed = { pendingDeepLink.value = null },
                onDarkThemeChange = { isDarkTheme ->
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.auto(
                            lightScrim = Color.TRANSPARENT,
                            darkScrim = Color.TRANSPARENT,
                            detectDarkMode = { isDarkTheme }
                        ),
                        navigationBarStyle = SystemBarStyle.auto(
                            lightScrim = Color.TRANSPARENT,
                            darkScrim = Color.TRANSPARENT,
                            detectDarkMode = { isDarkTheme }
                        )
                    )
                }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        checkAppPermissions()
    }

    override fun onStop() {
        viewModel.onAppStop()
        super.onStop()
    }

    override fun onStart() {
        viewModel.onAppStart()
        super.onStart()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val runConfigRestore = intent.getBooleanExtra(RUN_CONFIG_RESTORE_EXTRA, false)
        if (runConfigRestore) viewModel.startConfigRestore()
        pendingDeepLink.value = OarDeepLink.resolve(intent)
    }

    private fun checkAppPermissions() {
        if (viewModel.showOnboarding.value != false) return
        if (BuildUtil.isNotificationRuntimePermissionNeeded()) {
            val isNotificationPermissionGranted =
                isPermissionGranted(Manifest.permission.POST_NOTIFICATIONS)
            viewModel.onNotificationPermissionCheck(isNotificationPermissionGranted)
        }
    }

    private fun canAuthenticateWithBiometrics(): Boolean = BiometricManager.from(this)
        .canAuthenticate(BiometricUtil.DefaultBiometricAuthenticators) == BiometricManager.BIOMETRIC_SUCCESS
}

internal const val RUN_CONFIG_RESTORE_EXTRA = "RUN_CONFIG_RESTORE_EXTRA"
