package dev.ridill.oar.core.ui.components

import androidx.compose.runtime.Composable
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState

/**
 * Handles system back while [enabled], like activity-compose's BackHandler (which is built on the
 * same navigation events) but available in common code.
 */
@Composable
internal fun BackHandler(
    enabled: Boolean = true,
    onBack: () -> Unit
) {
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = enabled,
        onBackCompleted = onBack
    )
}
