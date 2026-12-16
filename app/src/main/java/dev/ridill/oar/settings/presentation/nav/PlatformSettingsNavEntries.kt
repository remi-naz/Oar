package dev.ridill.oar.settings.presentation.nav

import android.app.Activity
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.ridill.oar.account.presentation.util.IntentAuthorizationResponse
import dev.ridill.oar.account.presentation.util.rememberCredentialService
import dev.ridill.oar.account.presentation.util.toIntentSenderRequest
import dev.ridill.oar.core.data.util.BuildUtil
import dev.ridill.oar.core.ui.components.CollectFlowEffect
import dev.ridill.oar.core.ui.components.OnLifecycleStartEffect
import dev.ridill.oar.core.ui.components.rememberSnackbarController
import dev.ridill.oar.core.ui.navigation.AllTagsRoute
import dev.ridill.oar.core.ui.navigation.BackupEncryptionRoute
import dev.ridill.oar.core.ui.navigation.BackupSettingsRoute
import dev.ridill.oar.core.ui.navigation.BudgetCyclesRoute
import dev.ridill.oar.core.ui.navigation.EncryptionPasswordUpdatedResult
import dev.ridill.oar.core.ui.navigation.HelpRoute
import dev.ridill.oar.core.ui.navigation.LocalResultBus
import dev.ridill.oar.core.ui.navigation.OarNavigator
import dev.ridill.oar.core.ui.navigation.ResultEffect
import dev.ridill.oar.core.ui.navigation.SecuritySettingsRoute
import dev.ridill.oar.core.ui.navigation.SettingsRoute
import dev.ridill.oar.core.ui.util.BiometricUtil
import dev.ridill.oar.core.ui.util.getString
import dev.ridill.oar.core.ui.util.launchAppNotificationSettings
import dev.ridill.oar.core.ui.util.launchExactAlarmPermissionSettings
import dev.ridill.oar.core.ui.util.launchShareFile
import dev.ridill.oar.settings.presentation.backupEncryption.BackupEncryptionScreen
import dev.ridill.oar.settings.presentation.backupEncryption.BackupEncryptionViewModel
import dev.ridill.oar.settings.presentation.backupEncryption.ENCRYPTION_PASSWORD_UPDATED
import dev.ridill.oar.settings.presentation.backupSettings.BackupSettingsScreen
import dev.ridill.oar.settings.presentation.backupSettings.BackupSettingsViewModel
import dev.ridill.oar.settings.presentation.help.HelpScreen
import dev.ridill.oar.settings.presentation.help.HelpViewModel
import dev.ridill.oar.settings.presentation.securitySettings.SecuritySettingsScreen
import dev.ridill.oar.settings.presentation.securitySettings.SecuritySettingsViewModel
import dev.ridill.oar.settings.presentation.settings.SettingsScreen
import dev.ridill.oar.settings.presentation.settings.SettingsViewModel
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.error_biometric_hw_unavailable
import dev.ridill.oar.shared.resources.export_logs_chooser_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** Settings entries that need sign-in, Drive backup, biometrics, sharing or system settings. The rest are in `shared`. */
internal fun EntryProviderScope<NavKey>.platformSettingsEntries(navigator: OarNavigator) {
    entry<SettingsRoute> {
        val viewModel: SettingsViewModel = koinViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()

        val context = LocalContext.current
        val snackbarController = rememberSnackbarController()
        val credentialService = rememberCredentialService(context = context)
        val activity = LocalActivity.current

        CollectFlowEffect(
            viewModel.events,
            snackbarController,
            context,
            credentialService
        ) { event ->
            when (event) {
                is SettingsViewModel.SettingsEvent.ShowUiMessage -> {
                    snackbarController.showSnackbar(
                        event.uiText.getString(),
                        event.uiText.isErrorText
                    )
                }

                SettingsViewModel.SettingsEvent.StartManualSignInFlow -> {
                    activity?.let {
                        val result =
                            credentialService.startManualGetCredentialFlow(activityContext = it)
                        viewModel.onCredentialResult(result)
                    }
                }
            }
        }

        SettingsScreen(
            snackbarController = snackbarController,
            state = state,
            actions = viewModel,
            navigateUp = navigator::goBack,
            navigateToNotificationSettings = context::launchAppNotificationSettings,
            navigateToCycles = { navigator.navigate(BudgetCyclesRoute) },
            navigateToManageTags = { navigator.navigate(AllTagsRoute) },
            navigateToBackupSettings = { navigator.navigate(BackupSettingsRoute) },
            navigateToSecuritySettings = { navigator.navigate(SecuritySettingsRoute) },
            navigateToHelp = { navigator.navigate(HelpRoute) }
        )
    }

    entry<HelpRoute> {
        val viewModel: HelpViewModel = koinViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()

        val context = LocalContext.current
        val snackbarController = rememberSnackbarController()

        val shareLogsChooserTitle = stringResource(Res.string.export_logs_chooser_title)
        CollectFlowEffect(viewModel.events, snackbarController, context) { event ->
            when (event) {
                is HelpViewModel.HelpEvent.ShowUiMessage -> {
                    snackbarController.showSnackbar(
                        event.uiText.getString(),
                        event.uiText.isErrorText
                    )
                }

                is HelpViewModel.HelpEvent.ShareLogs -> {
                    context.launchShareFile(
                        uri = event.uri.toUri(),
                        mimeType = "application/zip",
                        chooserTitle = shareLogsChooserTitle
                    )
                }
            }
        }

        HelpScreen(
            snackbarController = snackbarController,
            state = state,
            actions = viewModel,
            navigateUp = navigator::goBack,
            launchUriInBrowser = {
                context.startActivity(Intent(Intent.ACTION_VIEW, it.toUri()))
            },
            appVersionName = BuildUtil.versionName
        )
    }

    entry<BackupSettingsRoute> {
        val viewModel: BackupSettingsViewModel = koinViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()

        val snackbarController = rememberSnackbarController()
        val context = LocalContext.current

        ResultEffect<EncryptionPasswordUpdatedResult> { _ ->
            viewModel.onDestinationResult(ENCRYPTION_PASSWORD_UPDATED)
        }

        val authorizationResultLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartIntentSenderForResult(),
            onResult = { result ->
                if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
                result.data?.let { viewModel.onAuthorizationResult(IntentAuthorizationResponse(it)) }
            }
        )

        CollectFlowEffect(viewModel.events, snackbarController, context) { event ->
            when (event) {
                is BackupSettingsViewModel.BackupSettingsEvent.ShowUiMessage -> {
                    snackbarController.showSnackbar(
                        event.uiText.getString(),
                        event.uiText.isErrorText
                    )
                }

                is BackupSettingsViewModel.BackupSettingsEvent.NavigateToBackupEncryptionScreen -> {
                    navigator.navigate(BackupEncryptionRoute)
                }

                is BackupSettingsViewModel.BackupSettingsEvent.StartAuthorizationFlow -> {
                    authorizationResultLauncher.launch(
                        event.resolution.toIntentSenderRequest()
                    )
                }
            }
        }

        BackupSettingsScreen(
            snackbarController = snackbarController,
            state = state,
            actions = viewModel,
            navigateUp = navigator::goBack
        )
    }

    entry<BackupEncryptionRoute> {
        val viewModel: BackupEncryptionViewModel = koinViewModel()
        val currentPasswordState = viewModel.currentPasswordState
        val newPasswordState = viewModel.newPasswordState
        val confirmNewPasswordState = viewModel.confirmNewPasswordState
        val state by viewModel.state.collectAsStateWithLifecycle()

        val context = LocalContext.current
        val snackbarController = rememberSnackbarController()
        val biometricManager = remember(context) { BiometricManager.from(context) }

        val resultBus = LocalResultBus.current

        LaunchedEffect(viewModel, context, snackbarController, biometricManager) {
            viewModel.events.collect { event ->
                when (event) {
                    is BackupEncryptionViewModel.BackupEncryptionEvent.ShowUiMessage -> {
                        snackbarController.showSnackbar(
                            event.message.getString(),
                            event.message.isErrorText
                        )
                    }

                    BackupEncryptionViewModel.BackupEncryptionEvent.PasswordUpdated -> {
                        resultBus.sendResult<EncryptionPasswordUpdatedResult>(
                            EncryptionPasswordUpdatedResult
                        )
                        navigator.goBack()
                    }

                    BackupEncryptionViewModel.BackupEncryptionEvent.LaunchBiometricAuthentication -> {
                        BiometricUtil.startBiometricAuthentication(
                            context = context,
                            onAuthSuccess = viewModel::onBiometricAuthSucceeded
                        )
                    }
                }
            }
        }

        BackupEncryptionScreen(
            snackbarController = snackbarController,
            state = state,
            currentPasswordState = currentPasswordState,
            newPasswordState = newPasswordState,
            confirmNewPasswordState = confirmNewPasswordState,
            actions = viewModel,
            navigateUp = navigator::goBack
        )
    }

    entry<SecuritySettingsRoute> {
        val viewModel: SecuritySettingsViewModel = koinViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()

        val context = LocalContext.current
        val snackbarController = rememberSnackbarController()

        val biometricHwUnavailableMessage = stringResource(Res.string.error_biometric_hw_unavailable)

        val biometricManager = remember(context) { BiometricManager.from(context) }
        val biometricEnrollLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult(),
            onResult = { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    if (biometricManager.canAuthenticate(BiometricUtil.DefaultBiometricAuthenticators) == BiometricManager.BIOMETRIC_SUCCESS) {
                        BiometricUtil.startBiometricAuthentication(
                            context = context,
                            onAuthSuccess = viewModel::onAuthenticationSuccess
                        )
                    }
                }
            }
        )

        // The exact alarm permission is granted in system settings, so re-check on return
        OnLifecycleStartEffect { viewModel.refreshExactAlarmPermission() }

        LaunchedEffect(snackbarController, context) {
            viewModel.events.collect { event ->
                when (event) {
                    SecuritySettingsViewModel.SecuritySettingsEvent.LaunchBiometricAuthentication -> {
                        when (biometricManager.canAuthenticate(BiometricUtil.DefaultBiometricAuthenticators)) {
                            BiometricManager.BIOMETRIC_SUCCESS -> {
                                BiometricUtil.startBiometricAuthentication(
                                    context = context,
                                    onAuthSuccess = viewModel::onAuthenticationSuccess
                                )
                            }

                            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> {
                                snackbarController.showSnackbar(biometricHwUnavailableMessage)
                            }

                            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                                if (BuildUtil.isApiLevelAtLeast30) {
                                    val enrollIntent =
                                        Intent(Settings.ACTION_BIOMETRIC_ENROLL).apply {
                                            putExtra(
                                                Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED,
                                                BiometricUtil.DefaultBiometricAuthenticators
                                            )
                                        }
                                    biometricEnrollLauncher.launch(enrollIntent)
                                }
                            }

                            else -> Unit
                        }
                    }

                    SecuritySettingsViewModel.SecuritySettingsEvent.LaunchExactAlarmPermissionSettings -> {
                        context.launchExactAlarmPermissionSettings()
                    }
                }
            }
        }

        SecuritySettingsScreen(
            snackbarController = snackbarController,
            state = state,
            actions = viewModel,
            navigateUp = navigator::goBack
        )
    }
}
