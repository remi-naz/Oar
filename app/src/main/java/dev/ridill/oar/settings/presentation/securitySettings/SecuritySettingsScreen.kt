package dev.ridill.oar.settings.presentation.securitySettings

import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import org.jetbrains.compose.resources.stringResource
import dev.ridill.oar.R
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.app_name
import dev.ridill.oar.shared.resources.auto_lock_after
import dev.ridill.oar.shared.resources.destination_security_settings
import dev.ridill.oar.shared.resources.preference_app_lock
import dev.ridill.oar.shared.resources.preference_app_lock_summary
import dev.ridill.oar.shared.resources.preference_exact_alarm_permission
import dev.ridill.oar.shared.resources.preference_exact_alarm_permission_summary
import dev.ridill.oar.shared.resources.preference_screen_security
import dev.ridill.oar.shared.resources.preference_screen_security_summary
import dev.ridill.oar.core.ui.components.BackArrowButton
import dev.ridill.oar.core.ui.components.LabelledRadioButton
import dev.ridill.oar.core.ui.components.OarScaffold
import dev.ridill.oar.core.ui.components.SnackbarController
import dev.ridill.oar.core.ui.resources.labelRes
import dev.ridill.oar.core.ui.theme.spacing
import dev.ridill.oar.settings.domain.appLock.AppAutoLockInterval
import dev.ridill.oar.settings.presentation.components.SimpleSettingsPreference
import dev.ridill.oar.settings.presentation.components.SwitchPreference

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SecuritySettingsScreen(
    snackbarController: SnackbarController,
    state: SecuritySettingsState,
    actions: SecuritySettingsActions,
    navigateUp: () -> Unit
) {
    val topAppBarScrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    OarScaffold(
        topBar = {
            MediumFlexibleTopAppBar(
                title = { Text(stringResource(Res.string.destination_security_settings)) },
                navigationIcon = { BackArrowButton(onClick = navigateUp) },
                scrollBehavior = topAppBarScrollBehavior
            )
        },
        snackbarController = snackbarController,
        modifier = Modifier
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            SwitchPreference(
                titleRes = Res.string.preference_app_lock,
                summary = stringResource(
                    Res.string.preference_app_lock_summary,
                    stringResource(Res.string.app_name)
                ),
                value = state.appLockEnabled,
                onValueChange = actions::onAppLockToggle
            )

            HorizontalDivider()

            AnimatedVisibility(visible = state.appLockEnabled) {
                Column {
                    AutoLockIntervalSelection(
                        selectedInterval = state.autoLockInterval,
                        onIntervalSelect = actions::onAutoLockIntervalSelect
                    )

                    HorizontalDivider()

                    if (state.exactAlarmPermissionRequired) {
                        SimpleSettingsPreference(
                            titleRes = Res.string.preference_exact_alarm_permission,
                            summary = stringResource(
                                Res.string.preference_exact_alarm_permission_summary,
                                stringResource(Res.string.app_name)
                            ),
                            leadingIcon = ImageVector.vectorResource(R.drawable.ic_outlined_clock),
                            onClick = actions::onExactAlarmPermissionClick
                        )

                        HorizontalDivider()
                    }
                }
            }

            SwitchPreference(
                titleRes = Res.string.preference_screen_security,
                summary = stringResource(Res.string.preference_screen_security_summary),
                value = state.screenSecurityEnabled,
                onValueChange = actions::onScreenSecurityToggle
            )
        }
    }
}

@Composable
private fun AutoLockIntervalSelection(
    selectedInterval: AppAutoLockInterval,
    onIntervalSelect: (AppAutoLockInterval) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
    ) {
        SimpleSettingsPreference(titleRes = Res.string.auto_lock_after)
        AppAutoLockInterval.entries.forEach { interval ->
            LabelledRadioButton(
                label = stringResource(interval.labelRes),
                selected = interval == selectedInterval,
                onClick = { onIntervalSelect(interval) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MaterialTheme.spacing.medium)
            )
        }
    }
}