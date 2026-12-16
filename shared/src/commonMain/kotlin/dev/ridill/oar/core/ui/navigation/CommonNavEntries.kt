package dev.ridill.oar.core.ui.navigation

import androidx.compose.material3.MotionScheme
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.ridill.oar.dashboard.presentation.nav.dashboardEntries
import dev.ridill.oar.folders.presentation.nav.folderEntries
import dev.ridill.oar.moneyPiles.presentation.nav.moneyPileEntries
import dev.ridill.oar.schedules.presentation.nav.scheduleEntries
import dev.ridill.oar.settings.presentation.nav.settingsEntries
import dev.ridill.oar.statistics.presentation.nav.statisticsEntries
import dev.ridill.oar.tags.presentation.nav.tagEntries
import dev.ridill.oar.transactions.presentation.nav.transactionEntries

/** Scale of the screen underneath during a push or pop transition. */
const val NAV_ANIM_SCALE = 0.95f

/**
 * The navigation entries every platform shares. Entries that need platform launchers, permissions
 * or sign-in are added by each platform next to these. Public for `app`.
 */
fun EntryProviderScope<NavKey>.commonOarEntries(
    navigator: OarNavigator,
    motionScheme: MotionScheme,
) {
    dashboardEntries(navigator = navigator)
    transactionEntries(navigator = navigator, motionScheme = motionScheme)
    folderEntries(navigator = navigator)
    tagEntries(navigator = navigator)
    scheduleEntries(navigator = navigator, motionScheme = motionScheme)
    moneyPileEntries(navigator = navigator, motionScheme = motionScheme)
    settingsEntries(navigator = navigator)
    statisticsEntries(navigator = navigator)
}
