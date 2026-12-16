package dev.ridill.oar.core.ui.navigation

import androidx.compose.material3.MotionScheme
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import dev.ridill.oar.onboarding.presentation.nav.onboardingEntries
import dev.ridill.oar.schedules.presentation.nav.platformScheduleEntries
import dev.ridill.oar.settings.presentation.nav.platformSettingsEntries

internal fun buildOarEntryProvider(
    navigator: OarNavigator,
    motionScheme: MotionScheme,
) = entryProvider<NavKey> {
    onboardingEntries(navigator = navigator)
    commonOarEntries(navigator = navigator, motionScheme = motionScheme)
    platformScheduleEntries(navigator = navigator)
    platformSettingsEntries(navigator = navigator)
}
