package dev.ridill.oar.core.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import kotlin.math.abs
import kotlin.math.floor

internal val PrimaryBrandColor = Color(0xFF466644)
internal val onPrimaryBrandColor = Color(0xFFE3F5BD)

internal val NegativeRed = Color(0xFFEC7D7D)
internal val PositiveGreen = Color(0xFFC8D6A2)

internal val primaryLight = Color(0xFF2F4E2E)
internal val onPrimaryLight = Color(0xFFFFFFFF)
internal val primaryContainerLight = Color(0xFF466644)
internal val onPrimaryContainerLight = Color(0xFFBEE2B7)
internal val secondaryLight = Color(0xFF00483E)
internal val onSecondaryLight = Color(0xFFFFFFFF)
internal val secondaryContainerLight = Color(0xFF276459)
internal val onSecondaryContainerLight = Color(0xFFB3F2E4)
internal val tertiaryLight = Color(0xFF543513)
internal val onTertiaryLight = Color(0xFFFFFFFF)
internal val tertiaryContainerLight = Color(0xFF71502F)
internal val onTertiaryContainerLight = Color(0xFFFFDBB6)
internal val errorLight = Color(0xFFBA1A1A)
internal val onErrorLight = Color(0xFFFFFFFF)
internal val errorContainerLight = Color(0xFFFFDAD6)
internal val onErrorContainerLight = Color(0xFF93000A)
internal val backgroundLight = Color(0xFFFAFAF4)
internal val onBackgroundLight = Color(0xFF1A1C19)
internal val surfaceLight = Color(0xFFFAFAF4)
internal val onSurfaceLight = Color(0xFF1A1C19)
internal val surfaceVariantLight = Color(0xFFDFE4D9)
internal val onSurfaceVariantLight = Color(0xFF434840)
internal val outlineLight = Color(0xFF737970)
internal val outlineVariantLight = Color(0xFFC3C8BE)
internal val scrimLight = Color(0xFF000000)
internal val inverseSurfaceLight = Color(0xFF2F312E)
internal val inverseOnSurfaceLight = Color(0xFFF1F1EC)
internal val inversePrimaryLight = Color(0xFFACD0A6)
internal val surfaceDimLight = Color(0xFFDADAD5)
internal val surfaceBrightLight = Color(0xFFFAFAF4)
internal val surfaceContainerLowestLight = Color(0xFFFFFFFF)
internal val surfaceContainerLowLight = Color(0xFFF4F4EF)
internal val surfaceContainerLight = Color(0xFFEEEEE9)
internal val surfaceContainerHighLight = Color(0xFFE8E8E3)
internal val surfaceContainerHighestLight = Color(0xFFE3E3DE)

internal val primaryLightMediumContrast = Color(0xFF1E3D1F)
internal val onPrimaryLightMediumContrast = Color(0xFFFFFFFF)
internal val primaryContainerLightMediumContrast = Color(0xFF466644)
internal val onPrimaryContainerLightMediumContrast = Color(0xFFFFFFFF)
internal val secondaryLightMediumContrast = Color(0xFF003A31)
internal val onSecondaryLightMediumContrast = Color(0xFFFFFFFF)
internal val secondaryContainerLightMediumContrast = Color(0xFF276459)
internal val onSecondaryContainerLightMediumContrast = Color(0xFFFFFFFF)
internal val tertiaryLightMediumContrast = Color(0xFF462804)
internal val onTertiaryLightMediumContrast = Color(0xFFFFFFFF)
internal val tertiaryContainerLightMediumContrast = Color(0xFF71502F)
internal val onTertiaryContainerLightMediumContrast = Color(0xFFFFFFFF)
internal val errorLightMediumContrast = Color(0xFF740006)
internal val onErrorLightMediumContrast = Color(0xFFFFFFFF)
internal val errorContainerLightMediumContrast = Color(0xFFCF2C27)
internal val onErrorContainerLightMediumContrast = Color(0xFFFFFFFF)
internal val backgroundLightMediumContrast = Color(0xFFFAFAF4)
internal val onBackgroundLightMediumContrast = Color(0xFF1A1C19)
internal val surfaceLightMediumContrast = Color(0xFFFAFAF4)
internal val onSurfaceLightMediumContrast = Color(0xFF10120F)
internal val surfaceVariantLightMediumContrast = Color(0xFFDFE4D9)
internal val onSurfaceVariantLightMediumContrast = Color(0xFF323830)
internal val outlineLightMediumContrast = Color(0xFF4E544C)
internal val outlineVariantLightMediumContrast = Color(0xFF696F66)
internal val scrimLightMediumContrast = Color(0xFF000000)
internal val inverseSurfaceLightMediumContrast = Color(0xFF2F312E)
internal val inverseOnSurfaceLightMediumContrast = Color(0xFFF1F1EC)
internal val inversePrimaryLightMediumContrast = Color(0xFFACD0A6)
internal val surfaceDimLightMediumContrast = Color(0xFFC6C7C2)
internal val surfaceBrightLightMediumContrast = Color(0xFFFAFAF4)
internal val surfaceContainerLowestLightMediumContrast = Color(0xFFFFFFFF)
internal val surfaceContainerLowLightMediumContrast = Color(0xFFF4F4EF)
internal val surfaceContainerLightMediumContrast = Color(0xFFE8E8E3)
internal val surfaceContainerHighLightMediumContrast = Color(0xFFDDDDD8)
internal val surfaceContainerHighestLightMediumContrast = Color(0xFFD2D2CD)

internal val primaryLightHighContrast = Color(0xFF143216)
internal val onPrimaryLightHighContrast = Color(0xFFFFFFFF)
internal val primaryContainerLightHighContrast = Color(0xFF315030)
internal val onPrimaryContainerLightHighContrast = Color(0xFFFFFFFF)
internal val secondaryLightHighContrast = Color(0xFF002C24)
internal val onSecondaryLightHighContrast = Color(0xFFFFFFFF)
internal val secondaryContainerLightHighContrast = Color(0xFF16564C)
internal val onSecondaryContainerLightHighContrast = Color(0xFFFFFFFF)
internal val tertiaryLightHighContrast = Color(0xFF371A00)
internal val onTertiaryLightHighContrast = Color(0xFFFFFFFF)
internal val tertiaryContainerLightHighContrast = Color(0xFF634221)
internal val onTertiaryContainerLightHighContrast = Color(0xFFFFFFFF)
internal val errorLightHighContrast = Color(0xFF600004)
internal val onErrorLightHighContrast = Color(0xFFFFFFFF)
internal val errorContainerLightHighContrast = Color(0xFF98000A)
internal val onErrorContainerLightHighContrast = Color(0xFFFFFFFF)
internal val backgroundLightHighContrast = Color(0xFFFAFAF4)
internal val onBackgroundLightHighContrast = Color(0xFF1A1C19)
internal val surfaceLightHighContrast = Color(0xFFFAFAF4)
internal val onSurfaceLightHighContrast = Color(0xFF000000)
internal val surfaceVariantLightHighContrast = Color(0xFFDFE4D9)
internal val onSurfaceVariantLightHighContrast = Color(0xFF000000)
internal val outlineLightHighContrast = Color(0xFF282E26)
internal val outlineVariantLightHighContrast = Color(0xFF454B43)
internal val scrimLightHighContrast = Color(0xFF000000)
internal val inverseSurfaceLightHighContrast = Color(0xFF2F312E)
internal val inverseOnSurfaceLightHighContrast = Color(0xFFFFFFFF)
internal val inversePrimaryLightHighContrast = Color(0xFFACD0A6)
internal val surfaceDimLightHighContrast = Color(0xFFB8B9B4)
internal val surfaceBrightLightHighContrast = Color(0xFFFAFAF4)
internal val surfaceContainerLowestLightHighContrast = Color(0xFFFFFFFF)
internal val surfaceContainerLowLightHighContrast = Color(0xFFF1F1EC)
internal val surfaceContainerLightHighContrast = Color(0xFFE3E3DE)
internal val surfaceContainerHighLightHighContrast = Color(0xFFD4D5D0)
internal val surfaceContainerHighestLightHighContrast = Color(0xFFC6C7C2)

internal val primaryDark = Color(0xFFACD0A6)
internal val onPrimaryDark = Color(0xFF193719)
internal val primaryContainerDark = Color(0xFF466644)
internal val onPrimaryContainerDark = Color(0xFFBEE2B7)
internal val secondaryDark = Color(0xFF97D5C8)
internal val onSecondaryDark = Color(0xFF002C24)
internal val secondaryContainerDark = Color(0xFF276459)
internal val onSecondaryContainerDark = Color(0xFFB3F2E4)
internal val tertiaryDark = Color(0xFFE5BE9A)
internal val onTertiaryDark = Color(0xFF371A00)
internal val tertiaryContainerDark = Color(0xFF71502F)
internal val onTertiaryContainerDark = Color(0xFFFFDBB6)
internal val errorDark = Color(0xFFFFB4AB)
internal val onErrorDark = Color(0xFF690005)
internal val errorContainerDark = Color(0xFF93000A)
internal val onErrorContainerDark = Color(0xFFFFDAD6)
internal val backgroundDark = Color(0xFF121411)
internal val onBackgroundDark = Color(0xFFE3E3DE)
internal val surfaceDark = Color(0xFF121411)
internal val onSurfaceDark = Color(0xFFE3E3DE)
internal val surfaceVariantDark = Color(0xFF434840)
internal val onSurfaceVariantDark = Color(0xFFC3C8BE)
internal val outlineDark = Color(0xFF8D9289)
internal val outlineVariantDark = Color(0xFF434840)
internal val scrimDark = Color(0xFF000000)
internal val inverseSurfaceDark = Color(0xFFE3E3DE)
internal val inverseOnSurfaceDark = Color(0xFF2F312E)
internal val inversePrimaryDark = Color(0xFF466644)
internal val surfaceDimDark = Color(0xFF121411)
internal val surfaceBrightDark = Color(0xFF383A36)
internal val surfaceContainerLowestDark = Color(0xFF0D0F0C)
internal val surfaceContainerLowDark = Color(0xFF1A1C19)
internal val surfaceContainerDark = Color(0xFF1E201D)
internal val surfaceContainerHighDark = Color(0xFF292A27)
internal val surfaceContainerHighestDark = Color(0xFF333532)

internal val primaryDarkMediumContrast = Color(0xFFC1E6BB)
internal val onPrimaryDarkMediumContrast = Color(0xFF0D2C10)
internal val primaryContainerDarkMediumContrast = Color(0xFF779973)
internal val onPrimaryContainerDarkMediumContrast = Color(0xFF000000)
internal val secondaryDarkMediumContrast = Color(0xFFA5E3D6)
internal val onSecondaryDarkMediumContrast = Color(0xFF001E17)
internal val secondaryContainerDarkMediumContrast = Color(0xFF448074)
internal val onSecondaryContainerDarkMediumContrast = Color(0xFF000000)
internal val tertiaryDarkMediumContrast = Color(0xFFF3CCA8)
internal val onTertiaryDarkMediumContrast = Color(0xFF290D00)
internal val tertiaryContainerDarkMediumContrast = Color(0xFF8E6B49)
internal val onTertiaryContainerDarkMediumContrast = Color(0xFF000000)
internal val errorDarkMediumContrast = Color(0xFFFFD2CC)
internal val onErrorDarkMediumContrast = Color(0xFF540003)
internal val errorContainerDarkMediumContrast = Color(0xFFFF5449)
internal val onErrorContainerDarkMediumContrast = Color(0xFF000000)
internal val backgroundDarkMediumContrast = Color(0xFF121411)
internal val onBackgroundDarkMediumContrast = Color(0xFFE3E3DE)
internal val surfaceDarkMediumContrast = Color(0xFF121411)
internal val onSurfaceDarkMediumContrast = Color(0xFFFFFFFF)
internal val surfaceVariantDarkMediumContrast = Color(0xFF434840)
internal val onSurfaceVariantDarkMediumContrast = Color(0xFFD8DED3)
internal val outlineDarkMediumContrast = Color(0xFFAEB4A9)
internal val outlineVariantDarkMediumContrast = Color(0xFF8C9288)
internal val scrimDarkMediumContrast = Color(0xFF000000)
internal val inverseSurfaceDarkMediumContrast = Color(0xFFE3E3DE)
internal val inverseOnSurfaceDarkMediumContrast = Color(0xFF292B27)
internal val inversePrimaryDarkMediumContrast = Color(0xFF304F2F)
internal val surfaceDimDarkMediumContrast = Color(0xFF121411)
internal val surfaceBrightDarkMediumContrast = Color(0xFF434541)
internal val surfaceContainerLowestDarkMediumContrast = Color(0xFF060806)
internal val surfaceContainerLowDarkMediumContrast = Color(0xFF1C1E1B)
internal val surfaceContainerDarkMediumContrast = Color(0xFF272825)
internal val surfaceContainerHighDarkMediumContrast = Color(0xFF313330)
internal val surfaceContainerHighestDarkMediumContrast = Color(0xFF3C3E3B)

internal val primaryDarkHighContrast = Color(0xFFD5FACE)
internal val onPrimaryDarkHighContrast = Color(0xFF000000)
internal val primaryContainerDarkHighContrast = Color(0xFFA8CCA3)
internal val onPrimaryContainerDarkHighContrast = Color(0xFF000F01)
internal val secondaryDarkHighContrast = Color(0xFFB3F2E4)
internal val onSecondaryDarkHighContrast = Color(0xFF000000)
internal val secondaryContainerDarkHighContrast = Color(0xFF97D5C8)
internal val onSecondaryContainerDarkHighContrast = Color(0xFF000402)
internal val tertiaryDarkHighContrast = Color(0xFFFFDBB6)
internal val onTertiaryDarkHighContrast = Color(0xFF000000)
internal val tertiaryContainerDarkHighContrast = Color(0xFFE5BE9A)
internal val onTertiaryContainerDarkHighContrast = Color(0xFF0A0000)
internal val errorDarkHighContrast = Color(0xFFFFECE9)
internal val onErrorDarkHighContrast = Color(0xFF000000)
internal val errorContainerDarkHighContrast = Color(0xFFFFAEA4)
internal val onErrorContainerDarkHighContrast = Color(0xFF220001)
internal val backgroundDarkHighContrast = Color(0xFF121411)
internal val onBackgroundDarkHighContrast = Color(0xFFE3E3DE)
internal val surfaceDarkHighContrast = Color(0xFF121411)
internal val onSurfaceDarkHighContrast = Color(0xFFFFFFFF)
internal val surfaceVariantDarkHighContrast = Color(0xFF434840)
internal val onSurfaceVariantDarkHighContrast = Color(0xFFFFFFFF)
internal val outlineDarkHighContrast = Color(0xFFECF2E7)
internal val outlineVariantDarkHighContrast = Color(0xFFBFC4BA)
internal val scrimDarkHighContrast = Color(0xFF000000)
internal val inverseSurfaceDarkHighContrast = Color(0xFFE3E3DE)
internal val inverseOnSurfaceDarkHighContrast = Color(0xFF000000)
internal val inversePrimaryDarkHighContrast = Color(0xFF304F2F)
internal val surfaceDimDarkHighContrast = Color(0xFF121411)
internal val surfaceBrightDarkHighContrast = Color(0xFF4F514D)
internal val surfaceContainerLowestDarkHighContrast = Color(0xFF000000)
internal val surfaceContainerLowDarkHighContrast = Color(0xFF1E201D)
internal val surfaceContainerDarkHighContrast = Color(0xFF2F312E)
internal val surfaceContainerHighDarkHighContrast = Color(0xFF3A3C39)
internal val surfaceContainerHighestDarkHighContrast = Color(0xFF464744)

// --- Selectable Colors ---
internal val Purple = Color(0xFF6B4DFF)
internal val Purple1 = Color(0xFFC34CFF)
internal val Purple2 = Color(0xFFFF4CFF)
internal val Purple1Light = Color(0xFFEECCFF)
internal val Purple2Light = Color(0xFFFFBFFF)
internal val Purple1Dark = Color(0xFF622680)
internal val Purple2Dark = Color(0xFF802680)

internal val Blue = Color(0xFF4CC3FF)
internal val Blue2 = Color(0xFF45E6E6)
internal val Blue3 = Color(0xFF457BE6)
internal val BlueLight = Color(0xFFB3E6FF)
internal val Blue2Light = Color(0xFFB3FFFF)
internal val Blue3Light = Color(0xFFCCDDFF)
internal val BlueDark = Color(0xFF266280)
internal val Blue2Dark = Color(0xFF227373)
internal val Blue3Dark = Color(0xFF223D73)

internal val Green = Color(0xFF14CC9E)
internal val Green2 = Color(0xFF45E67B)
internal val Green3 = Color(0xFF96E645)
internal val Green4 = Color(0xFFC7E62E)
internal val GreenLight = Color(0xFFAAF2E0)
internal val Green2Light = Color(0xFF99FFBB)
internal val Green3Light = Color(0xFFCCFF99)
internal val Green4Light = Color(0xFFEEFF99)
internal val GreenDark = Color(0xFF0A664F)
internal val Green2Dark = Color(0xFF22733D)
internal val Green3Dark = Color(0xFF66804D)
internal val Green4Dark = Color(0xFF637317)

internal val Yellow = Color(0xFFFFEE33)
internal val YellowLight = Color(0xFFFFF799)
internal val YellowDark = Color(0xFF807719)

internal val Orange = Color(0xFFF29F30)
internal val Orange2 = Color(0xFFE67B45)
internal val Orange3 = Color(0xFFFFC34C)
internal val OrangeLight = Color(0xFFFFDEB3)
internal val Orange2Light = Color(0xFFFFCCB3)
internal val Orange3Light = Color(0xFFFFDC99)
internal val OrangeDark = Color(0xFF734B17)
internal val Orange2Dark = Color(0xFF66371F)
internal val Orange3Dark = Color(0xFF806226)

internal val Red = Color(0xFFFF4060)
internal val Red2 = Color(0xFFE62E2E)
internal val Red3 = Color(0xFFFF4CA6)
internal val RedLight = Color(0xFFFFCCD5)
internal val Red2Light = Color(0xFFFFB3B3)
internal val Red3Light = Color(0xFFFFCCE6)
internal val RedDark = Color(0xFF801919)
internal val Red2Dark = Color(0xFF802030)
internal val Red3Dark = Color(0xFF802653)

internal val SelectableColorsList: List<Color>
    get() = listOf(
        Purple,
        Purple1,
        Purple2,
        Purple1Light,
        Purple2Light,
        Purple1Dark,
        Purple2Dark,
        Blue,
        Blue2,
        Blue3,
        BlueLight,
        Blue2Light,
        Blue3Light,
        BlueDark,
        Blue2Dark,
        Blue3Dark,
        Green,
        Green2,
        Green3,
        Green4,
        GreenLight,
        Green2Light,
        Green3Light,
        Green4Light,
        GreenDark,
        Green2Dark,
        Green3Dark,
        Green4Dark,
        Yellow,
        YellowLight,
        YellowDark,
        Orange,
        Orange2,
        Orange3,
        OrangeLight,
        Orange2Light,
        Orange3Light,
        OrangeDark,
        Orange2Dark,
        Orange3Dark,
        Red,
        Red2,
        Red3,
        RedLight,
        Red2Light,
        Red3Light,
        RedDark,
        Red2Dark,
        Red3Dark,
    )

object ContentAlpha {
    const val PERCENT_08 = 0.08f
    const val PERCENT_16 = 0.16f
    const val PERCENT_32 = 0.32f
    const val PERCENT_50 = 0.50f
    const val SUB_CONTENT = 0.72f

    const val EXCLUDED = 0.50f
}

internal fun Color.contentColor(
    onLight: Color = Color.Black,
    onDark: Color = Color.White
): Color = if (luminance() >= 0.4f) onLight
else onDark

private const val ON_CONTAINER_LIGHTNESS_LIGHT = 0.20f
private const val ON_CONTAINER_LIGHTNESS_DARK = 0.90f

internal fun Color.adjustedContentColor(): Color {
    val hsl = colorToHsl(this.toArgb())
    hsl[2] = if (this.luminance() >= 0.4f) ON_CONTAINER_LIGHTNESS_LIGHT
    else ON_CONTAINER_LIGHTNESS_DARK
    return Color(hslToColor(hsl))
}

// Same conversions as androidx.core's ColorUtils.colorToHSL and HSLToColor, which are Android-only

internal fun colorToHsl(argb: Int): FloatArray {
    val rf = ((argb shr 16) and 0xFF) / 255f
    val gf = ((argb shr 8) and 0xFF) / 255f
    val bf = (argb and 0xFF) / 255f
    val max = maxOf(rf, gf, bf)
    val min = minOf(rf, gf, bf)
    val deltaMaxMin = max - min
    var h: Float
    val s: Float
    val l = (max + min) / 2f
    if (max == min) {
        h = 0f
        s = 0f
    } else {
        h = when (max) {
            rf -> ((gf - bf) / deltaMaxMin) % 6f
            gf -> ((bf - rf) / deltaMaxMin) + 2f
            else -> ((rf - gf) / deltaMaxMin) + 4f
        }
        s = deltaMaxMin / (1f - abs(2f * l - 1f))
    }
    h = (h * 60f) % 360f
    if (h < 0) h += 360f
    return floatArrayOf(h.coerceIn(0f, 360f), s.coerceIn(0f, 1f), l.coerceIn(0f, 1f))
}

/** Returns an opaque ARGB color, like ColorUtils.HSLToColor. */
internal fun hslToColor(hsl: FloatArray): Int {
    val h = hsl[0]
    val s = hsl[1]
    val l = hsl[2]
    val c = (1f - abs(2 * l - 1f)) * s
    val m = l - 0.5f * c
    val x = c * (1f - abs((h / 60f % 2f) - 1f))
    val (r, g, b) = when ((h / 60).toInt()) {
        0 -> Triple(c + m, x + m, m)
        1 -> Triple(x + m, c + m, m)
        2 -> Triple(m, c + m, x + m)
        3 -> Triple(m, x + m, c + m)
        4 -> Triple(x + m, m, c + m)
        5, 6 -> Triple(c + m, m, x + m)
        else -> Triple(0f, 0f, 0f)
    }
    fun channel(value: Float): Int = (255f * value).roundToIntLikeJava().coerceIn(0, 255)
    return (0xFF shl 24) or (channel(r) shl 16) or (channel(g) shl 8) or channel(b)
}

// java.lang.Math.round(float): floor(x + 0.5)
private fun Float.roundToIntLikeJava(): Int = floor(this + 0.5f).toInt()
