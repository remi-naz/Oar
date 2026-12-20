package dev.ridill.oar.application

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.SinglePaneSceneStrategy
import androidx.navigation3.ui.NavDisplay
import dev.ridill.oar.core.domain.model.UiText
import dev.ridill.oar.core.domain.service.CurrencyInfoProvider
import dev.ridill.oar.core.domain.service.DateFormatter
import dev.ridill.oar.core.domain.service.NumberFormatter
import dev.ridill.oar.core.ui.components.CollectFlowEffect
import dev.ridill.oar.core.ui.components.circularReveal
import dev.ridill.oar.core.ui.components.slideInHorizontallyWithFadeIn
import dev.ridill.oar.core.ui.components.slideOutHorizontallyWithFadeOut
import dev.ridill.oar.core.ui.navigation.BottomSheetSceneStrategy
import dev.ridill.oar.core.ui.navigation.DashboardRoute
import dev.ridill.oar.core.ui.navigation.NAV_ANIM_SCALE
import dev.ridill.oar.core.ui.navigation.OarNavigator
import dev.ridill.oar.core.ui.navigation.OnboardingRoute
import dev.ridill.oar.core.ui.navigation.commonOarEntries
import dev.ridill.oar.core.ui.navigation.rememberNavResultBusNavEntryDecorator
import dev.ridill.oar.core.ui.navigation.rememberOarBackStack
import dev.ridill.oar.core.ui.navigation.rememberOarNavigator
import dev.ridill.oar.core.ui.theme.OarTheme
import dev.ridill.oar.core.ui.util.LocalCurrencyInfoProvider
import dev.ridill.oar.core.ui.util.LocalCurrencyPreference
import dev.ridill.oar.core.ui.util.LocalDateFormatter
import dev.ridill.oar.core.ui.util.LocalNumberFormatter
import dev.ridill.oar.settings.domain.modal.AppTheme
import dev.ridill.oar.settings.presentation.securitySettings.AppLockedOverlay
import org.koin.compose.koinInject

/**
 * The root of the app on every platform: theme, formatters, the navigation display and the app
 * lock overlay. Each platform hosts it and adds the entries that need its own launchers,
 * permissions or sign-in through [platformEntries]. Public for `app` and the iOS entry point.
 *
 * @param pendingDeepLink a screen to open over the dashboard once onboarding is done
 * @param onDeepLinkConsumed called after [pendingDeepLink] was put on the back stack
 * @param onDarkThemeChange called with the resolved dark theme, for system bar styling
 * @param onUnlockClick asks the platform to authenticate the user to unlock the app
 * @param closeApp leaves the app from the lock screen
 * @param overlay shown over every screen inside the app's theme, under the app lock overlay
 */
@Composable
fun OarApp(
    viewModel: OarViewModel,
    platformEntries: EntryProviderScope<NavKey>.(OarNavigator) -> Unit,
    onUnlockClick: () -> Unit,
    closeApp: () -> Unit,
    pendingDeepLink: NavKey? = null,
    onDeepLinkConsumed: () -> Unit = {},
    onDarkThemeChange: (Boolean) -> Unit = {},
    overlay: @Composable () -> Unit = {},
) {
    val currencyInfo: CurrencyInfoProvider = koinInject()
    val numberFormatter: NumberFormatter = koinInject()
    val dateFormatter: DateFormatter = koinInject()

    val appTheme by viewModel.appTheme.collectAsStateWithLifecycle(AppTheme.SYSTEM_DEFAULT)
    val showOnboarding by viewModel.showOnboarding.collectAsStateWithLifecycle()
    val dynamicTheme by viewModel.dynamicThemeEnabled.collectAsStateWithLifecycle(false)
    val isAppLocked by viewModel.isAppLocked.collectAsStateWithLifecycle(false)
    val appLockErrorMessage by viewModel.appLockAuthErrorMessage.collectAsStateWithLifecycle()
    val appCurrencyPreference by viewModel.currencyPreference
        .collectAsStateWithLifecycle(currencyInfo.deviceCurrency)
    val darkTheme = when (appTheme) {
        AppTheme.SYSTEM_DEFAULT -> isSystemInDarkTheme()
        AppTheme.LIGHT -> false
        AppTheme.DARK -> true
    }

    val currentOnDarkThemeChange by rememberUpdatedState(onDarkThemeChange)
    CollectFlowEffect(snapshotFlow { darkTheme }) { isDarkTheme ->
        currentOnDarkThemeChange(isDarkTheme)
    }

    val onboardingResolved = showOnboarding ?: return
    val backStack = rememberOarBackStack(
        if (onboardingResolved) OnboardingRoute else DashboardRoute
    )
    val navigator = rememberOarNavigator(backStack)

    LaunchedEffect(onboardingResolved) {
        if (onboardingResolved && backStack.lastOrNull() != OnboardingRoute) {
            navigator.navigateClearingBackStack(OnboardingRoute)
        }
    }

    LaunchedEffect(pendingDeepLink, onboardingResolved) {
        if (pendingDeepLink != null && !onboardingResolved) {
            backStack.clear()
            backStack.add(DashboardRoute)
            backStack.add(pendingDeepLink)
            onDeepLinkConsumed()
        }
    }

    CompositionLocalProvider(
        LocalCurrencyPreference provides appCurrencyPreference,
        LocalCurrencyInfoProvider provides currencyInfo,
        LocalNumberFormatter provides numberFormatter,
        LocalDateFormatter provides dateFormatter
    ) {
        ScreenContent(
            navigator = navigator,
            platformEntries = platformEntries,
            darkTheme = darkTheme,
            dynamicTheme = dynamicTheme,
            appLockErrorMessage = appLockErrorMessage,
            isAppLocked = isAppLocked,
            onUnlockClick = onUnlockClick,
            closeApp = closeApp,
            overlay = overlay
        )
    }
}

@Composable
private fun ScreenContent(
    navigator: OarNavigator,
    platformEntries: EntryProviderScope<NavKey>.(OarNavigator) -> Unit,
    darkTheme: Boolean,
    dynamicTheme: Boolean,
    appLockErrorMessage: UiText?,
    isAppLocked: Boolean,
    onUnlockClick: () -> Unit,
    closeApp: () -> Unit,
    overlay: @Composable () -> Unit
) {
    val unlockIconAnimProgress = remember { Animatable(0f) }
    val lockScreenVisibilityProgress = remember { Animatable(0f) }
    var showAppLock by rememberSaveable { mutableStateOf(isAppLocked) }

    LaunchedEffect(isAppLocked) {
        if (isAppLocked) {
            unlockIconAnimProgress.snapTo(0f)
            showAppLock = true
            lockScreenVisibilityProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = APP_SCREEN_VISIBILITY_ANIM_DURATION)
            )
        } else {
            unlockIconAnimProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = UNLOCK_ICON_ANIM_DURATION)
            )
            lockScreenVisibilityProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = APP_SCREEN_VISIBILITY_ANIM_DURATION)
            )
            showAppLock = false
        }
    }

    OarTheme(
        darkTheme = darkTheme,
        dynamicColor = dynamicTheme
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            val motionScheme = MaterialTheme.motionScheme
            val slideAnimationSpec = motionScheme.defaultSpatialSpec<IntOffset>()
            val scaleOrFadeAnimationSpec = motionScheme.defaultSpatialSpec<Float>()
            // Fast, critically-damped spring so the predictive pop transition can be seeked
            // 1:1 with gesture progress and settle quickly on release, mirroring
            // NavDisplay's own defaultPredictivePopTransitionSpec()
            val predictivePopSlideSpec = spring<IntOffset>(
                dampingRatio = 1.0f, // reflects material3 motionScheme.defaultEffectsSpec()
                stiffness = 1600.0f, // reflects material3 motionScheme.defaultEffectsSpec()
            )
            val predictivePopScaleOrFadeSpec = spring<Float>(
                dampingRatio = 1.0f, // reflects material3 motionScheme.defaultEffectsSpec()
                stiffness = 1600.0f, // reflects material3 motionScheme.defaultEffectsSpec()
            )
            NavDisplay(
                backStack = navigator.backStack,
                onBack = navigator::goBack,
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                    rememberNavResultBusNavEntryDecorator(),
                ),
                entryProvider = entryProvider {
                    commonOarEntries(navigator = navigator, motionScheme = motionScheme)
                    platformEntries(navigator)
                },
                sceneStrategies = listOf(
                    BottomSheetSceneStrategy(),
                    SinglePaneSceneStrategy()
                ),
                transitionSpec = {
                    ContentTransform(
                        targetContentEnter = slideInHorizontallyWithFadeIn(
                            slideAnimationSpec = slideAnimationSpec,
                            fadeAnimationSpec = scaleOrFadeAnimationSpec,
                            initialOffsetX = { it / 2 }
                        ),
                        initialContentExit = scaleOut(
                            animationSpec = scaleOrFadeAnimationSpec,
                            targetScale = NAV_ANIM_SCALE,
                            transformOrigin = TransformOrigin.Center,
                        ) + fadeOut(animationSpec = scaleOrFadeAnimationSpec),
                    )
                },
                popTransitionSpec = {
                    ContentTransform(
                        targetContentEnter = scaleIn(
                            animationSpec = scaleOrFadeAnimationSpec,
                            initialScale = NAV_ANIM_SCALE,
                            transformOrigin = TransformOrigin.Center,
                        ) + fadeIn(animationSpec = scaleOrFadeAnimationSpec),
                        initialContentExit = slideOutHorizontallyWithFadeOut(
                            slideAnimationSpec = slideAnimationSpec,
                            fadeAnimationSpec = scaleOrFadeAnimationSpec,
                            targetOffsetX = { it / 2 }
                        )
                    )
                },
                predictivePopTransitionSpec = {
                    ContentTransform(
                        targetContentEnter = scaleIn(
                            animationSpec = predictivePopScaleOrFadeSpec,
                            initialScale = NAV_ANIM_SCALE,
                            transformOrigin = TransformOrigin.Center,
                        ) + fadeIn(animationSpec = predictivePopScaleOrFadeSpec),
                        initialContentExit = slideOutHorizontallyWithFadeOut(
                            slideAnimationSpec = predictivePopSlideSpec,
                            fadeAnimationSpec = predictivePopScaleOrFadeSpec,
                            targetOffsetX = { it / 2 }
                        )
                    )
                }
            )

            overlay()

            if (showAppLock) {
                AppLockedOverlay(
                    onBack = closeApp,
                    unlockAnimProgress = unlockIconAnimProgress.asState(),
                    onUnlockClick = onUnlockClick,
                    errorMessage = appLockErrorMessage,
                    modifier = Modifier
                        .circularReveal(
                            transitionProgress = lockScreenVisibilityProgress.asState(),
                            revealFrom = Offset(0f, 0f)
                        )
                )
            }
        }
    }
}

private const val UNLOCK_ICON_ANIM_DURATION = 800
private const val APP_SCREEN_VISIBILITY_ANIM_DURATION = 500
