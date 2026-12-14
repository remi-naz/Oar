package dev.ridill.oar.moneyPiles.presentation.allPiles

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

/** Draws a pile's fill level as an animated wave. */
internal interface WaveShader {
    /** [level] is the fill fraction, from 0 to 1, and [seed] varies the wave per pile. */
    fun DrawScope.drawWave(time: Float, level: Float, color: Color, seed: Float, alpha: Float)
}

/** Null where the platform has no runtime shaders; the pile then shows a flat fill. */
@Composable
internal expect fun rememberWaveShader(): WaveShader?
