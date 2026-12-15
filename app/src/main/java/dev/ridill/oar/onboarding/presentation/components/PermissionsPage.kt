package dev.ridill.oar.onboarding.presentation.components

import android.Manifest
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import dev.ridill.oar.shared.resources.ic_outlined_notification_bell
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.action_skip
import dev.ridill.oar.shared.resources.app_name
import dev.ridill.oar.shared.resources.give_permission
import dev.ridill.oar.shared.resources.i_understand
import dev.ridill.oar.shared.resources.onboarding_page_permissions_title
import dev.ridill.oar.shared.resources.permission_notification
import dev.ridill.oar.shared.resources.permission_rationale_notification
import org.jetbrains.compose.resources.StringResource
import dev.ridill.oar.core.domain.util.One
import dev.ridill.oar.core.ui.components.DisplayMediumText
import dev.ridill.oar.core.ui.components.MultiplePermissionsState
import dev.ridill.oar.core.ui.components.SpacerMedium
import dev.ridill.oar.core.ui.theme.spacing
import org.jetbrains.compose.resources.vectorResource

@Composable
internal fun PermissionsPage(
    permissionsState: MultiplePermissionsState,
    onGivePermissionClick: () -> Unit,
    onSkipClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val areAllPermissionsGranted by remember {
        derivedStateOf { permissionsState.areAllPermissionsGranted }
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(MaterialTheme.spacing.large),
    ) {
        DisplayMediumText(
            text = stringResource(Res.string.onboarding_page_permissions_title),
            modifier = Modifier
                .padding(vertical = MaterialTheme.spacing.medium)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(Float.One)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)
        ) {
            permissionsState.permissions.forEach { permission ->
                val icon = when (permission) {
                    Manifest.permission.POST_NOTIFICATIONS -> vectorResource(Res.drawable.ic_outlined_notification_bell)
                    else -> null
                }
                val titleRes = when (permission) {
                    Manifest.permission.POST_NOTIFICATIONS -> Res.string.permission_notification
                    else -> null
                }
                val messageRes = when (permission) {
                    Manifest.permission.POST_NOTIFICATIONS -> Res.string.permission_rationale_notification
                    else -> null
                }
                if (icon != null && titleRes != null && messageRes != null) {
                    PermissionDetails(
                        icon = icon,
                        titleRes = titleRes,
                        message = stringResource(messageRes, stringResource(Res.string.app_name)),
                        modifier = Modifier
                            .fillMaxWidth()
                    )
                }
            }
        }

        if (!areAllPermissionsGranted) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OnboardingTextButton(
                    onClick = onSkipClick,
                ) {
                    Text(stringResource(Res.string.action_skip))
                }

                OnboardingButton(
                    onClick = onGivePermissionClick,
                ) {
                    Text(stringResource(Res.string.give_permission))
                }
            }
        } else {
            OnboardingButton(
                onClick = onGivePermissionClick,
                modifier = Modifier
                    .align(Alignment.End)
            ) {
                Text(stringResource(Res.string.i_understand))
            }
        }
    }
}

@Composable
private fun PermissionDetails(
    icon: ImageVector,
    titleRes: StringResource,
    message: String,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(
//        LocalContentColor provides MaterialTheme.colorScheme.onPrimary
    ) {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier
                    .size(32.dp)
            )

            SpacerMedium()

            Column(
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
            ) {
                Text(
                    text = stringResource(titleRes),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.Underline
                )

                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}