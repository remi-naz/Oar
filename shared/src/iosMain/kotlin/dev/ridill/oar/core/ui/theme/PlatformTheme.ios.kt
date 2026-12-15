package dev.ridill.oar.core.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable

internal actual fun isDynamicColorSupported(): Boolean = false

@Composable
internal actual fun dynamicColorScheme(darkTheme: Boolean): ColorScheme? = null

// The iOS host app will set the status bar style when it exists
@Composable
internal actual fun StatusBarAppearance(darkTheme: Boolean) = Unit
