package dev.ridill.oar.core.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable

/** Whether the platform has a wallpaper-based color scheme. */
internal expect fun isDynamicColorSupported(): Boolean

/** The platform's wallpaper-based color scheme, or null where it has none. */
@Composable
internal expect fun dynamicColorScheme(darkTheme: Boolean): ColorScheme?

/** Matches the status bar icons to [darkTheme]. */
@Composable
internal expect fun StatusBarAppearance(darkTheme: Boolean)
