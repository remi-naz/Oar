package dev.ridill.oar.settings.presentation.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import dev.ridill.oar.core.ui.theme.isDynamicColorSupported
import dev.ridill.oar.shared.resources.ic_outlined_help
import dev.ridill.oar.shared.resources.ic_outlined_notification_bell
import dev.ridill.oar.shared.resources.ic_outlined_palette
import dev.ridill.oar.shared.resources.ic_outlined_sun_medium
import dev.ridill.oar.shared.resources.ic_rounded_login
import dev.ridill.oar.shared.resources.ic_rounded_logout
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.choose_theme
import dev.ridill.oar.shared.resources.destination_settings
import dev.ridill.oar.shared.resources.logout_clear_and_logout
import dev.ridill.oar.shared.resources.logout_clear_data_confirm_message
import dev.ridill.oar.shared.resources.logout_clear_data_confirm_title
import dev.ridill.oar.shared.resources.logout_clear_local_data
import dev.ridill.oar.shared.resources.logout_clearing_data
import dev.ridill.oar.shared.resources.logout_dialog_message
import dev.ridill.oar.shared.resources.logout_dialog_title
import dev.ridill.oar.shared.resources.logout_keep_local_data
import dev.ridill.oar.shared.resources.never_backed_up
import dev.ridill.oar.shared.resources.preference_app_theme
import dev.ridill.oar.shared.resources.preference_backup
import dev.ridill.oar.shared.resources.preference_backup_summary
import dev.ridill.oar.shared.resources.preference_budget_cycles
import dev.ridill.oar.shared.resources.preference_budget_cycles_summary
import dev.ridill.oar.shared.resources.preference_dynamic_colors
import dev.ridill.oar.shared.resources.preference_dynamic_colors_summary
import dev.ridill.oar.shared.resources.preference_help
import dev.ridill.oar.shared.resources.preference_help_summary
import dev.ridill.oar.shared.resources.preference_login
import dev.ridill.oar.shared.resources.preference_logout
import dev.ridill.oar.shared.resources.preference_notification_summary
import dev.ridill.oar.shared.resources.preference_notifications
import dev.ridill.oar.shared.resources.preference_security
import dev.ridill.oar.shared.resources.preference_security_summary
import dev.ridill.oar.shared.resources.preference_tags
import dev.ridill.oar.shared.resources.preference_tags_summary
import dev.ridill.oar.account.domain.model.AuthState
import dev.ridill.oar.core.ui.components.BackArrowButton
import dev.ridill.oar.core.ui.components.ConfirmationDialog
import dev.ridill.oar.core.ui.components.MultiActionConfirmationDialog
import dev.ridill.oar.core.ui.components.OarScaffold
import dev.ridill.oar.core.ui.components.RadioOptionListDialog
import dev.ridill.oar.core.ui.components.SnackbarController
import dev.ridill.oar.core.ui.components.rememberSnackbarController
import dev.ridill.oar.core.ui.resources.labelRes
import dev.ridill.oar.core.ui.theme.OarTheme
import dev.ridill.oar.core.ui.theme.PaddingScrollEnd
import dev.ridill.oar.core.ui.util.LocalDateFormatter
import dev.ridill.oar.core.ui.util.asString
import dev.ridill.oar.core.ui.util.prettyDateAgo
import dev.ridill.oar.settings.domain.modal.AppTheme
import dev.ridill.oar.settings.presentation.components.PreferenceIcon
import dev.ridill.oar.settings.presentation.components.SimpleSettingsPreference
import dev.ridill.oar.settings.presentation.components.SwitchPreference
import org.jetbrains.compose.resources.vectorResource

@Composable
fun SettingsScreen(
    snackbarController: SnackbarController,
    state: SettingsState,
    actions: SettingsActions,
    navigateUp: () -> Unit,
    navigateToNotificationSettings: () -> Unit,
    navigateToCycles: () -> Unit,
    navigateToManageTags: () -> Unit,
    navigateToBackupSettings: () -> Unit,
    navigateToSecuritySettings: () -> Unit,
    navigateToHelp: () -> Unit,
    // Sign-in and logout; off where Google sign-in is not configured
    showAccountPreferences: Boolean = true,
    // Drive backup; off where it does not exist yet
    showBackupPreferences: Boolean = showAccountPreferences
) {
    val layoutDirection = LocalLayoutDirection.current
    val topAppBarScrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    OarScaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
        topBar = {
            MediumFlexibleTopAppBar(
                title = { Text(stringResource(Res.string.destination_settings)) },
                navigationIcon = { BackArrowButton(onClick = navigateUp) },
                scrollBehavior = topAppBarScrollBehavior
            )
        },
        snackbarController = snackbarController
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    start = paddingValues.calculateStartPadding(layoutDirection),
                    end = paddingValues.calculateEndPadding(layoutDirection)
                )
                .verticalScroll(rememberScrollState())
                .padding(bottom = PaddingScrollEnd)
        ) {
            SimpleSettingsPreference(
                titleRes = Res.string.preference_app_theme,
                summary = stringResource(state.appTheme.labelRes),
                onClick = actions::onAppThemePreferenceClick,
                leadingIcon = vectorResource(Res.drawable.ic_outlined_sun_medium)
            )

            if (isDynamicColorSupported()) {
                SwitchPreference(
                    titleRes = Res.string.preference_dynamic_colors,
                    summary = stringResource(Res.string.preference_dynamic_colors_summary),
                    value = state.dynamicColorsEnabled,
                    onValueChange = actions::onDynamicThemeEnabledChange,
                    leadingIcon = { PreferenceIcon(imageVector = vectorResource(Res.drawable.ic_outlined_palette)) }
                )
            }

            SimpleSettingsPreference(
                titleRes = Res.string.preference_notifications,
                summary = stringResource(Res.string.preference_notification_summary),
                onClick = navigateToNotificationSettings,
                leadingIcon = vectorResource(Res.drawable.ic_outlined_notification_bell)
            )

            HorizontalDivider(
                modifier = Modifier
                    .padding(vertical = PreferenceDividerVerticalPadding)
            )

            SimpleSettingsPreference(
                titleRes = Res.string.preference_budget_cycles,
                summary = stringResource(Res.string.preference_budget_cycles_summary),
                onClick = navigateToCycles
            )

            SimpleSettingsPreference(
                titleRes = Res.string.preference_tags,
                summary = stringResource(Res.string.preference_tags_summary),
                onClick = navigateToManageTags
            )

            AnimatedVisibility(showBackupPreferences && state.authState is AuthState.Authenticated) {
                SimpleSettingsPreference(
                    titleRes = Res.string.preference_backup,
                    summary = stringResource(Res.string.preference_backup_summary),
                    onClick = navigateToBackupSettings,
                )
            }

            SimpleSettingsPreference(
                titleRes = Res.string.preference_security,
                summary = stringResource(Res.string.preference_security_summary),
                onClick = navigateToSecuritySettings
            )

            HorizontalDivider(
                modifier = Modifier
                    .padding(vertical = PreferenceDividerVerticalPadding)
            )

            if (showAccountPreferences) {
                Crossfade(state.authState) { authState ->
                    when (authState) {
                        is AuthState.Authenticated -> {
                            SimpleSettingsPreference(
                                titleRes = Res.string.preference_logout,
                                leadingIcon = vectorResource(Res.drawable.ic_rounded_logout),
                                onClick = actions::onLogoutClick,
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        }

                        AuthState.UnAuthenticated -> {
                            SimpleSettingsPreference(
                                titleRes = Res.string.preference_login,
                                leadingIcon = vectorResource(Res.drawable.ic_rounded_login),
                                onClick = actions::onLoginClick,
                            )
                        }
                    }
                }
            }

            SimpleSettingsPreference(
                titleRes = Res.string.preference_help,
                summary = stringResource(Res.string.preference_help_summary),
                leadingIcon = vectorResource(Res.drawable.ic_outlined_help),
                onClick = navigateToHelp
            )
        }

        if (state.showAppThemeSelection) {
            RadioOptionListDialog(
                titleRes = Res.string.choose_theme,
                options = AppTheme.entries,
                optionLabelRes = { it.labelRes },
                currentOption = state.appTheme,
                onDismiss = actions::onAppThemeSelectionDismiss,
                onOptionSelect = actions::onAppThemeSelectionConfirm
            )
        }

        when (state.logoutDialog) {
            LogoutDialog.CHOICE -> {
                MultiActionConfirmationDialog(
                    title = stringResource(Res.string.logout_dialog_title),
                    text = stringResource(Res.string.logout_dialog_message),
                    primaryActionLabelRes = Res.string.logout_keep_local_data,
                    onPrimaryActionClick = actions::onLogoutKeepDataClick,
                    secondaryActionLabelRes = Res.string.logout_clear_local_data,
                    onSecondaryActionClick = actions::onLogoutClearDataClick,
                    onDismiss = actions::onLogoutDialogDismiss
                )
            }

            LogoutDialog.CONFIRM_CLEAR_DATA -> {
                ConfirmationDialog(
                    title = stringResource(Res.string.logout_clear_data_confirm_title),
                    content = stringResource(
                        Res.string.logout_clear_data_confirm_message,
                        state.lastBackupDateTime
                            ?.let { LocalDateFormatter.current.prettyDateAgo(it.date) }
                            ?.asString()
                            ?: stringResource(Res.string.never_backed_up)
                    ),
                    confirmActionRes = Res.string.logout_clear_and_logout,
                    onConfirm = actions::onLogoutClearDataConfirm,
                    onDismiss = actions::onLogoutDialogDismiss
                )
            }

            null -> Unit
        }

        if (state.isClearingLocalData) {
            AlertDialog(
                onDismissRequest = {},
                properties = DialogProperties(
                    dismissOnBackPress = false,
                    dismissOnClickOutside = false
                ),
                title = { Text(stringResource(Res.string.logout_clearing_data)) },
                text = { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) },
                confirmButton = {}
            )
        }
    }
}

private val PreferenceDividerVerticalPadding = 12.dp

@Preview(showBackground = true)
@Composable
internal fun PreviewSimplePreference() {
    OarTheme {
        Surface {
            SimpleSettingsPreference(
                titleRes = Res.string.preference_app_theme,
                modifier = Modifier
                    .fillMaxWidth(),
                summary = stringResource(AppTheme.SYSTEM_DEFAULT.labelRes),
                leadingIcon = vectorResource(Res.drawable.ic_outlined_sun_medium)
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun PreviewSettingsScreen() {
    OarTheme {
        SettingsScreen(
            snackbarController = rememberSnackbarController(),
            state = SettingsState(),
            actions = object : SettingsActions {
                override fun onAppThemePreferenceClick() {}
                override fun onAppThemeSelectionDismiss() {}
                override fun onAppThemeSelectionConfirm(appTheme: AppTheme) {}
                override fun onDynamicThemeEnabledChange(enabled: Boolean) {}
                override fun onLoginClick() {}
                override fun onLogoutClick() {}
                override fun onLogoutDialogDismiss() {}
                override fun onLogoutKeepDataClick() {}
                override fun onLogoutClearDataClick() {}
                override fun onLogoutClearDataConfirm() {}
            },
            navigateUp = {},
            navigateToNotificationSettings = {},
            navigateToCycles = {},
            navigateToManageTags = {},
            navigateToBackupSettings = {},
            navigateToSecuritySettings = {},
            navigateToHelp = {}
        )
    }
}
