package dev.ridill.oar.onboarding.presentation

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import dev.ridill.oar.core.domain.util.One
import dev.ridill.oar.core.ui.components.DisplayMediumText
import dev.ridill.oar.core.ui.components.OarScaffold
import dev.ridill.oar.core.ui.components.SnackbarController
import dev.ridill.oar.core.ui.components.SpacerMedium
import dev.ridill.oar.core.ui.theme.BorderWidthStandard
import dev.ridill.oar.core.ui.theme.spacing
import dev.ridill.oar.onboarding.domain.model.OnboardingPage
import dev.ridill.oar.onboarding.presentation.components.OnboardingButton
import dev.ridill.oar.onboarding.presentation.components.OnboardingTextButton
import dev.ridill.oar.onboarding.presentation.components.SetupBudgetCyclesPage
import dev.ridill.oar.onboarding.presentation.components.SignInAndDataRestore
import dev.ridill.oar.onboarding.presentation.components.WelcomeMessagePage
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.action_skip
import dev.ridill.oar.shared.resources.app_name
import dev.ridill.oar.shared.resources.give_permission
import dev.ridill.oar.shared.resources.ic_outlined_notification_bell
import dev.ridill.oar.shared.resources.onboarding_page_permissions_title
import dev.ridill.oar.shared.resources.permission_notification
import dev.ridill.oar.shared.resources.permission_rationale_notification
import dev.ridill.oar.shared.resources.sign_in_with_google
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/**
 * The onboarding pages iOS shows: Android's, with the account page only when Google sign-in is
 * configured in the app.
 */
internal fun iosOnboardingPages(signInAvailable: Boolean): List<OnboardingPage> = listOfNotNull(
    OnboardingPage.WELCOME,
    OnboardingPage.APP_PERMISSIONS,
    OnboardingPage.ACCOUNT_SIGN_IN_AND_DATA_RESTORE.takeIf { signInAvailable },
    OnboardingPage.SETUP_BUDGET_CYCLES
)

/** Android's `OnboardingScreen` with the notification prompt of iOS and its own sign-in button. */
@Composable
internal fun IosOnboardingScreen(
    snackbarController: SnackbarController,
    pages: List<OnboardingPage>,
    pagerState: PagerState,
    state: OnboardingState,
    budgetInputState: TextFieldState,
    onGivePermissionClick: () -> Unit,
    onSkipPermissionClick: () -> Unit,
    navigateToCurrencySelection: () -> Unit,
    actions: OnboardingActions
) {
    OarScaffold(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        snackbarController = snackbarController,
        modifier = Modifier
            .imePadding()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(Float.One)
            ) { page ->
                when (pages[page]) {
                    OnboardingPage.WELCOME -> WelcomeMessagePage()

                    OnboardingPage.APP_PERMISSIONS -> NotificationPermissionPage(
                        onGivePermissionClick = onGivePermissionClick,
                        onSkipClick = onSkipPermissionClick
                    )

                    OnboardingPage.SETUP_BUDGET_CYCLES -> SetupBudgetCyclesPage(
                        budgetInput = budgetInputState,
                        selectedCurrency = state.appCurrency,
                        onCurrencyClick = navigateToCurrencySelection,
                        onStartBudgetingClick = actions::onStartBudgetingClick
                    )

                    OnboardingPage.ACCOUNT_SIGN_IN_AND_DATA_RESTORE -> SignInAndDataRestore(
                        state = state.signInAndDataRestoreState,
                        authState = state.authState,
                        signInButton = { onClick ->
                            OnboardingButton(onClick = onClick) {
                                Text(stringResource(Res.string.sign_in_with_google))
                            }
                        },
                        onSignInClick = actions::onSignInClick,
                        onSignInSkip = actions::onSkipSignInClick,
                        restoreState = state.dataRestoreState,
                        onCheckForBackupClick = actions::onCheckOrRestoreClick,
                        onSkipClick = actions::onDataRestoreSkip,
                        showEncryptionPasswordInput = state.showEncryptionPasswordInput,
                        onEncryptionPasswordInputDismiss = actions::onEncryptionPasswordInputDismiss,
                        onEncryptionPasswordSubmit = actions::onEncryptionPasswordSubmit,
                        appRestartTimer = state.appRestartTimer,
                        // iOS can't restart itself: the page asks the user to reopen the app
                        restartsAfterRestore = false
                    )
                }
            }

            PageProgress(
                pageCount = pagerState.pageCount,
                currentPage = pagerState.currentPage,
                modifier = Modifier
                    .fillMaxWidth()
            )
        }
    }
}

@Composable
private fun NotificationPermissionPage(
    onGivePermissionClick: () -> Unit,
    onSkipClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(MaterialTheme.spacing.large)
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
                .verticalScroll(rememberScrollState())
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = vectorResource(Res.drawable.ic_outlined_notification_bell),
                    contentDescription = null,
                    modifier = Modifier.size(32.dp)
                )
                SpacerMedium()
                Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
                    Text(
                        text = stringResource(Res.string.permission_notification),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = TextDecoration.Underline
                    )
                    Text(
                        text = stringResource(
                            Res.string.permission_rationale_notification,
                            stringResource(Res.string.app_name)
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OnboardingTextButton(onClick = onSkipClick) {
                Text(stringResource(Res.string.action_skip))
            }
            OnboardingButton(onClick = onGivePermissionClick) {
                Text(stringResource(Res.string.give_permission))
            }
        }
    }
}

@Composable
private fun PageProgress(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(
            MaterialTheme.spacing.medium,
            Alignment.CenterHorizontally
        )
    ) {
        repeat(pageCount) { page ->
            val backgroundColor by animateColorAsState(
                targetValue = if (page <= currentPage) LocalContentColor.current
                else Color.Transparent,
                label = "PageIndicatorBackgroundColor"
            )
            Box(
                modifier = Modifier
                    .size(PageIndicatorSize)
                    .clip(CircleShape)
                    .border(
                        width = BorderWidthStandard,
                        color = LocalContentColor.current,
                        shape = CircleShape
                    )
                    .drawBehind { drawCircle(color = backgroundColor) }
            )
        }
    }
}

private val PageIndicatorSize = 12.dp
