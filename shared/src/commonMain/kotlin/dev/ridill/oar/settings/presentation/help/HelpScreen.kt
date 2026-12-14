package dev.ridill.oar.settings.presentation.help

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import dev.ridill.oar.shared.resources.ic_outlined_contracts
import dev.ridill.oar.shared.resources.ic_outlined_git_commit
import dev.ridill.oar.shared.resources.ic_outlined_globe
import dev.ridill.oar.shared.resources.ic_outlined_tree
import dev.ridill.oar.shared.resources.ic_rounded_link_square
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.app_name
import dev.ridill.oar.shared.resources.destination_help
import dev.ridill.oar.shared.resources.preference_about
import dev.ridill.oar.shared.resources.preference_about_summary
import dev.ridill.oar.shared.resources.preference_export_logs
import dev.ridill.oar.shared.resources.preference_export_logs_summary
import dev.ridill.oar.shared.resources.preference_privacy_policy
import dev.ridill.oar.shared.resources.preference_privacy_policy_summary
import dev.ridill.oar.shared.resources.preference_version
import dev.ridill.oar.core.ui.components.BackArrowButton
import dev.ridill.oar.core.ui.components.OarScaffold
import dev.ridill.oar.core.ui.components.SnackbarController
import dev.ridill.oar.core.ui.components.rememberSnackbarController
import dev.ridill.oar.core.ui.theme.OarTheme
import dev.ridill.oar.core.ui.theme.PaddingScrollEnd
import dev.ridill.oar.settings.presentation.components.SimpleSettingsPreference
import org.jetbrains.compose.resources.vectorResource

@Composable
fun HelpScreen(
    snackbarController: SnackbarController,
    state: HelpState,
    actions: HelpActions,
    navigateUp: () -> Unit,
    launchUriInBrowser: (String) -> Unit,
    appVersionName: String
) {
    val topAppBarScrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    OarScaffold(
        topBar = {
            MediumFlexibleTopAppBar(
                title = { Text(stringResource(Res.string.destination_help)) },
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
                .padding(bottom = PaddingScrollEnd)
        ) {
            if (state.hasValidWebsiteUrl) {
                SimpleSettingsPreference(
                    title = stringResource(
                        Res.string.preference_about,
                        stringResource(Res.string.app_name)
                    ),
                    summary = stringResource(Res.string.preference_about_summary),
                    leadingIcon = vectorResource(Res.drawable.ic_outlined_globe),
                    trailingIcon = vectorResource(Res.drawable.ic_rounded_link_square),
                    onClick = {
                        state.websiteUrl?.let { launchUriInBrowser(it) }
                    }
                )
            }

            if (state.hasValidPrivacyPolicyUrl) {
                SimpleSettingsPreference(
                    titleRes = Res.string.preference_privacy_policy,
                    summary = stringResource(Res.string.preference_privacy_policy_summary),
                    leadingIcon = vectorResource(Res.drawable.ic_outlined_contracts),
                    trailingIcon = vectorResource(Res.drawable.ic_rounded_link_square),
                    onClick = {
                        state.privacyPolicyUrl?.let { launchUriInBrowser(it) }
                    }
                )
            }

            SimpleSettingsPreference(
                titleRes = Res.string.preference_export_logs,
                summary = stringResource(Res.string.preference_export_logs_summary),
                leadingIcon = vectorResource(Res.drawable.ic_outlined_tree),
                onClick = actions::onExportLogsClick
            )

            SimpleSettingsPreference(
                titleRes = Res.string.preference_version,
                leadingIcon = vectorResource(Res.drawable.ic_outlined_git_commit),
                summary = appVersionName
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun PreviewHelpScreen() {
    OarTheme {
        HelpScreen(
            snackbarController = rememberSnackbarController(),
            state = HelpState(
                websiteUrl = "https://example.com",
                privacyPolicyUrl = "https://example.com/privacy"
            ),
            actions = object : HelpActions {
                override fun onExportLogsClick() {}
            },
            navigateUp = {},
            launchUriInBrowser = {},
            appVersionName = "1.0.0"
        )
    }
}
