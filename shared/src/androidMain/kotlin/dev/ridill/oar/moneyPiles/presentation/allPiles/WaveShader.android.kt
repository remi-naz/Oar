package dev.ridill.oar.moneyPiles.presentation.allPiles

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativePaint
import androidx.compose.ui.graphics.toArgb

@Composable
internal actual fun rememberWaveShader(): WaveShader? = remember {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) AgslWaveShader() else null
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private class AgslWaveShader : WaveShader {
    private val shader = RuntimeShader(WAVE_SHADER)

    override fun DrawScope.drawWave(
        time: Float,
        level: Float,
        color: Color,
        seed: Float,
        alpha: Float
    ) {
        shader.setFloatUniform("resolution", size.width, size.height)
        shader.setFloatUniform("time", time)
        shader.setFloatUniform("level", level)
        shader.setFloatUniform("bufferMin", WAVE_ANIM_LIMIT_LOWER)
        shader.setFloatUniform("bufferMax", WAVE_ANIM_LIMIT_UPPER)
        shader.setColorUniform("waveColor", color.toArgb())
        shader.setFloatUniform("seed", seed)
        drawIntoCanvas { canvas ->
            val paint = Paint().apply {
                this.nativePaint.shader = shader
                this.alpha = alpha
            }
            canvas.drawRect(
                left = 0f,
                top = 0f,
                right = size.width,
                bottom = size.height,
                paint = paint
            )
        }
    }
}

private const val WAVE_ANIM_LIMIT_LOWER = 0.05f
private const val WAVE_ANIM_LIMIT_UPPER = 0.95f

private val WAVE_SHADER = """
    uniform float2 resolution;
    uniform float time;
    uniform float level;
    uniform float bufferMin;
    uniform float bufferMax;
    uniform float seed; // unique per grid item, e.g. 0.0 - 1.0
    layout(color) uniform half4 waveColor;

    // cheap deterministic hash -> pseudo-random float in [0,1)
    float hash(float n) {
        return fract(sin(n * 12.9898) * 43758.5453);
    }

    half4 main(float2 fragCoord) {
        float2 uv = fragCoord / resolution;

        float edge = 0.02;
        float fadeIn  = smoothstep(bufferMin - edge, bufferMin + edge, level);
        float fadeOut = 1.0 - smoothstep(bufferMax - edge, bufferMax + edge, level);
        float animFactor = fadeIn * fadeOut;

        float amplitudeSafety = smoothstep(0.0, 0.06, level) * smoothstep(0.0, 0.06, 1.0 - level);
        float amp = animFactor * amplitudeSafety;

        // Derive small per-item variations from the seed.
        // Keep the ranges tight so it still reads as "the same animation".
        float phase1 = hash(seed + 1.0) * 6.2831853; // 0 - 2π
        float phase2 = hash(seed + 2.0) * 6.2831853;
        float phase3 = hash(seed + 3.0) * 6.2831853;

        float speedJitter1 = 0.85 + hash(seed + 4.0) * 0.3; // 0.85 - 1.15
        float speedJitter2 = 0.85 + hash(seed + 5.0) * 0.3;
        float speedJitter3 = 0.85 + hash(seed + 6.0) * 0.3;

        float ampJitter = 0.85 + hash(seed + 7.0) * 0.3; // 0.85 - 1.15

        float wave1 = sin(uv.x * 10.0 + time * 0.9 * speedJitter1 + phase1) * 0.015 * amp * ampJitter;
        float wave2 = sin(uv.x * 20.0 - time * 0.7 * speedJitter2 + phase2) * 0.008 * amp * ampJitter;
        float wave3 = sin(uv.x * 6.0  + time * 0.5 * speedJitter3 + phase3) * 0.010 * amp * ampJitter;

        float waveY = clamp((1.0 - level) + wave1 + wave2 + wave3, 0.0, 1.0);
        float dist = uv.y - waveY;

        half4 bgColor = half4(0.0, 0.0, 0.0, 0.0);
        float mixFactor = smoothstep(0.0, 0.008, dist);

        return mix(bgColor, waveColor, mixFactor);
    }
""".trimIndent()
