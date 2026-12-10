package dev.ridill.oar.core.ui.util

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged

val Dp.Companion.Zero: Dp get() = 0.dp
fun Dp?.orZero(): Dp = this ?: Dp.Zero

val WindowInsets.Companion.Zero: WindowInsets
    get() = WindowInsets(Dp.Zero)

fun TextFieldState.textAsFlow(): Flow<String> = snapshotFlow { this.text.toString() }
    .distinctUntilChanged()
