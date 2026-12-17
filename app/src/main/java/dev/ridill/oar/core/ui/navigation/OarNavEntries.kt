package dev.ridill.oar.core.ui.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.ridill.oar.onboarding.presentation.nav.onboardingEntries
import dev.ridill.oar.schedules.presentation.nav.platformScheduleEntries
import dev.ridill.oar.settings.presentation.nav.platformSettingsEntries

/** The entries that need Android launchers, permissions or sign-in. `OarApp` adds the rest. */
internal fun EntryProviderScope<NavKey>.androidOarEntries(navigator: OarNavigator) {
    onboardingEntries(navigator = navigator)
    platformScheduleEntries(navigator = navigator)
    platformSettingsEntries(navigator = navigator)
}
