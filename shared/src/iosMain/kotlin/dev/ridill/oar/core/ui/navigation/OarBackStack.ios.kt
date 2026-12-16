package dev.ridill.oar.core.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack

@Composable
internal actual fun rememberOarBackStack(startKey: NavKey): NavBackStack<NavKey> =
    rememberNavBackStack(oarNavKeySavedStateConfiguration, startKey)
