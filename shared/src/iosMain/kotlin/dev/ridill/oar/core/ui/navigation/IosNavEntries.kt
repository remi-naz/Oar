package dev.ridill.oar.core.ui.navigation

import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.paging.compose.collectAsLazyPagingItems
import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.service.BiometricAuthenticator
import dev.ridill.oar.core.domain.service.BiometricAvailability
import dev.ridill.oar.core.ui.components.CollectFlowEffect
import dev.ridill.oar.core.ui.components.OnLifecycleStartEffect
import dev.ridill.oar.core.ui.components.rememberSnackbarController
import dev.ridill.oar.core.ui.util.appVersionName
import dev.ridill.oar.core.ui.util.getString
import dev.ridill.oar.core.ui.util.openAppNotificationSettings
import dev.ridill.oar.core.ui.util.openUrl
import dev.ridill.oar.core.ui.util.rememberNotificationPermissionGranted
import dev.ridill.oar.core.ui.util.requestNotificationPermission
import dev.ridill.oar.onboarding.domain.model.OnboardingPage
import dev.ridill.oar.onboarding.presentation.IosOnboardingPages
import dev.ridill.oar.onboarding.presentation.IosOnboardingScreen
import dev.ridill.oar.onboarding.presentation.OnboardingViewModel
import dev.ridill.oar.schedules.presentation.allSchedules.AllSchedulesScreen
import dev.ridill.oar.schedules.presentation.allSchedules.AllSchedulesViewModel
import dev.ridill.oar.settings.presentation.help.HelpScreen
import dev.ridill.oar.settings.presentation.help.HelpViewModel
import dev.ridill.oar.settings.presentation.securitySettings.SecuritySettingsScreen
import dev.ridill.oar.settings.presentation.securitySettings.SecuritySettingsViewModel
import dev.ridill.oar.settings.presentation.settings.SettingsScreen
import dev.ridill.oar.settings.presentation.settings.SettingsViewModel
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.biometric_or_screen_lock_prompt_message
import dev.ridill.oar.shared.resources.error_biometric_hw_unavailable
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

/**
 * The entries iOS gives in place of Android's platform entries in `app`. There is no Google
 * sign-in or Drive backup on iOS yet, so onboarding skips the account page, settings hide the
 * account and backup rows, and the backup routes have no entries.
 */
internal fun EntryProviderScope<NavKey>.iosOarEntries(navigator: OarNavigator) {
    onboardingEntry(navigator)
    allSchedulesEntry(navigator)
    settingsEntries(navigator)
}

private fun EntryProviderScope<NavKey>.onboardingEntry(navigator: OarNavigator) {
    entry<OnboardingRoute> {
        val viewModel: OnboardingViewModel = koinViewModel()
        val pagerState = rememberPagerState(pageCount = { IosOnboardingPages.size })
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarController = rememberSnackbarController()
        val scope = rememberCoroutineScope()

        val currentPage by remember(pagerState) { derivedStateOf { pagerState.currentPage } }
        LaunchedEffect(currentPage) {
            viewModel.onPageChange(IosOnboardingPages[currentPage].ordinal)
        }

        ResultEffect<Currency> { currency ->
            viewModel.onCurrencySelected(currency)
        }

        CollectFlowEffect(viewModel.events, snackbarController) { event ->
            when (event) {
                is OnboardingViewModel.OnboardingEvent.NavigateToPage -> {
                    // The account page is not shown on iOS, so it moves on to the next one
                    val target = if (event.page == OnboardingPage.ACCOUNT_SIGN_IN_AND_DATA_RESTORE)
                        OnboardingPage.SETUP_BUDGET_CYCLES
                    else event.page
                    val index = IosOnboardingPages.indexOf(target)
                    if (index >= 0 && !pagerState.isScrollInProgress) {
                        pagerState.animateScrollToPage(index)
                    }
                }

                OnboardingViewModel.OnboardingEvent.LaunchPermissionsRequest -> {
                    val granted = requestNotificationPermission()
                    viewModel.onPermissionsRequestResult(mapOf(NOTIFICATION_PERMISSION to granted))
                }

                is OnboardingViewModel.OnboardingEvent.ShowUiMessage -> {
                    snackbarController.showSnackbar(
                        event.uiText.getString(),
                        event.uiText.isErrorText
                    )
                }

                OnboardingViewModel.OnboardingEvent.OnboardingConcluded -> {
                    navigator.replaceTop(DashboardRoute)
                }

                // Sign-in, Drive restore and the restart after a restore do not exist on iOS yet
                is OnboardingViewModel.OnboardingEvent.StartAutoSignInFlow,
                OnboardingViewModel.OnboardingEvent.StartManualSignInFlow,
                is OnboardingViewModel.OnboardingEvent.StartAuthorizationFlow,
                OnboardingViewModel.OnboardingEvent.RestartApplication -> Unit
            }
        }

        IosOnboardingScreen(
            snackbarController = snackbarController,
            pagerState = pagerState,
            state = state,
            budgetInputState = viewModel.budgetInputState,
            onGivePermissionClick = viewModel::onGivePermissionsClick,
            onSkipPermissionClick = {
                scope.launch {
                    pagerState.animateScrollToPage(
                        IosOnboardingPages.indexOf(OnboardingPage.SETUP_BUDGET_CYCLES)
                    )
                }
            },
            navigateToCurrencySelection = {
                navigator.navigate(CurrencySelectionSheetRoute(preSelectedCurrCode = state.appCurrency.currencyCode))
            },
            actions = viewModel
        )
    }
}

private fun EntryProviderScope<NavKey>.allSchedulesEntry(navigator: OarNavigator) {
    entry<AllSchedulesRoute> {
        val viewModel: AllSchedulesViewModel = koinViewModel()
        val allSchedulesPagingItems = viewModel.schedulesPagingData.collectAsLazyPagingItems()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarController = rememberSnackbarController()
        val notificationPermissionGranted = rememberNotificationPermissionGranted()

        ResultEffect<AddEditScheduleResult> { result ->
            viewModel.onAddEditScheduleNavResult(result)
        }

        CollectFlowEffect(flow = viewModel.events, snackbarController) { event ->
            when (event) {
                is AllSchedulesViewModel.AllSchedulesEvent.ShowUiMessage -> {
                    snackbarController.showSnackbar(event.uiText.getString())
                }

                AllSchedulesViewModel.AllSchedulesEvent.RequestNotificationPermission -> {
                    openAppNotificationSettings()
                }
            }
        }

        OnLifecycleStartEffect(viewModel, block = viewModel::refreshCurrentDate)

        AllSchedulesScreen(
            snackbarController = snackbarController,
            isNotificationPermissionGranted = notificationPermissionGranted,
            allSchedulesPagingItems = allSchedulesPagingItems,
            state = state,
            actions = viewModel,
            navigateUp = navigator::goBack,
            navigateToAddEditSchedule = {
                navigator.navigate(AddEditScheduleRoute(scheduleId = it ?: INVALID_ID_LONG))
            }
        )
    }
}

private fun EntryProviderScope<NavKey>.settingsEntries(navigator: OarNavigator) {
    entry<SettingsRoute> {
        val viewModel: SettingsViewModel = koinViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarController = rememberSnackbarController()

        CollectFlowEffect(viewModel.events, snackbarController) { event ->
            when (event) {
                is SettingsViewModel.SettingsEvent.ShowUiMessage -> {
                    snackbarController.showSnackbar(
                        event.uiText.getString(),
                        event.uiText.isErrorText
                    )
                }

                // The sign-in row is hidden on iOS
                SettingsViewModel.SettingsEvent.StartManualSignInFlow -> Unit
            }
        }

        SettingsScreen(
            snackbarController = snackbarController,
            state = state,
            actions = viewModel,
            navigateUp = navigator::goBack,
            navigateToNotificationSettings = ::openAppNotificationSettings,
            navigateToCycles = { navigator.navigate(BudgetCyclesRoute) },
            navigateToManageTags = { navigator.navigate(AllTagsRoute) },
            navigateToBackupSettings = {},
            navigateToSecuritySettings = { navigator.navigate(SecuritySettingsRoute) },
            navigateToHelp = { navigator.navigate(HelpRoute) },
            showAccountPreferences = false
        )
    }

    entry<HelpRoute> {
        val viewModel: HelpViewModel = koinViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarController = rememberSnackbarController()

        CollectFlowEffect(viewModel.events, snackbarController) { event ->
            when (event) {
                is HelpViewModel.HelpEvent.ShowUiMessage -> {
                    snackbarController.showSnackbar(
                        event.uiText.getString(),
                        event.uiText.isErrorText
                    )
                }

                // Log export is not built on iOS, so the view model reports an error instead
                is HelpViewModel.HelpEvent.ShareLogs -> Unit
            }
        }

        HelpScreen(
            snackbarController = snackbarController,
            state = state,
            actions = viewModel,
            navigateUp = navigator::goBack,
            launchUriInBrowser = ::openUrl,
            appVersionName = appVersionName()
        )
    }

    entry<SecuritySettingsRoute> {
        val viewModel: SecuritySettingsViewModel = koinViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarController = rememberSnackbarController()
        val biometricAuthenticator: BiometricAuthenticator = koinInject()

        val reason = stringResource(Res.string.biometric_or_screen_lock_prompt_message)
        val unavailableMessage = stringResource(Res.string.error_biometric_hw_unavailable)

        CollectFlowEffect(viewModel.events, snackbarController) { event ->
            when (event) {
                SecuritySettingsViewModel.SecuritySettingsEvent.LaunchBiometricAuthentication -> {
                    when (biometricAuthenticator.availability()) {
                        BiometricAvailability.AVAILABLE -> {
                            if (biometricAuthenticator.authenticate(reason)) {
                                viewModel.onAuthenticationSuccess()
                            }
                        }

                        // iOS has no screen to set up Face ID or a passcode from an app
                        BiometricAvailability.NONE_ENROLLED,
                        BiometricAvailability.HARDWARE_UNAVAILABLE -> {
                            snackbarController.showSnackbar(unavailableMessage)
                        }
                    }
                }

                // Local notifications need no exact alarm permission on iOS
                SecuritySettingsViewModel.SecuritySettingsEvent.LaunchExactAlarmPermissionSettings -> Unit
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

/** The key the onboarding view model's permission result uses for notifications on iOS. */
private const val NOTIFICATION_PERMISSION = "notifications"
