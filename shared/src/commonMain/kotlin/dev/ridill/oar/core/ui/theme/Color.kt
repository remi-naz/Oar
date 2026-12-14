package dev.ridill.oar.core.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import kotlin.math.abs
import kotlin.math.floor

val PrimaryBrandColor = Color(0xFF466644)
val onPrimaryBrandColor = Color(0xFFE3F5BD)

val NegativeRed = Color(0xFFEC7D7D)
val PositiveGreen = Color(0xFFC8D6A2)

val primaryLight = Color(0xFF2F4E2E)
val onPrimaryLight = Color(0xFFFFFFFF)
val primaryContainerLight = Color(0xFF466644)
val onPrimaryContainerLight = Color(0xFFBEE2B7)
val secondaryLight = Color(0xFF00483E)
val onSecondaryLight = Color(0xFFFFFFFF)
val secondaryContainerLight = Color(0xFF276459)
val onSecondaryContainerLight = Color(0xFFB3F2E4)
val tertiaryLight = Color(0xFF543513)
val onTertiaryLight = Color(0xFFFFFFFF)
val tertiaryContainerLight = Color(0xFF71502F)
val onTertiaryContainerLight = Color(0xFFFFDBB6)
val errorLight = Color(0xFFBA1A1A)
val onErrorLight = Color(0xFFFFFFFF)
val errorContainerLight = Color(0xFFFFDAD6)
val onErrorContainerLight = Color(0xFF93000A)
val backgroundLight = Color(0xFFFAFAF4)
val onBackgroundLight = Color(0xFF1A1C19)
val surfaceLight = Color(0xFFFAFAF4)
val onSurfaceLight = Color(0xFF1A1C19)
val surfaceVariantLight = Color(0xFFDFE4D9)
val onSurfaceVariantLight = Color(0xFF434840)
val outlineLight = Color(0xFF737970)
val outlineVariantLight = Color(0xFFC3C8BE)
val scrimLight = Color(0xFF000000)
val inverseSurfaceLight = Color(0xFF2F312E)
val inverseOnSurfaceLight = Color(0xFFF1F1EC)
val inversePrimaryLight = Color(0xFFACD0A6)
val surfaceDimLight = Color(0xFFDADAD5)
val surfaceBrightLight = Color(0xFFFAFAF4)
val surfaceContainerLowestLight = Color(0xFFFFFFFF)
val surfaceContainerLowLight = Color(0xFFF4F4EF)
val surfaceContainerLight = Color(0xFFEEEEE9)
val surfaceContainerHighLight = Color(0xFFE8E8E3)
val surfaceContainerHighestLight = Color(0xFFE3E3DE)

val primaryLightMediumContrast = Color(0xFF1E3D1F)
val onPrimaryLightMediumContrast = Color(0xFFFFFFFF)
val primaryContainerLightMediumContrast = Color(0xFF466644)
val onPrimaryContainerLightMediumContrast = Color(0xFFFFFFFF)
val secondaryLightMediumContrast = Color(0xFF003A31)
val onSecondaryLightMediumContrast = Color(0xFFFFFFFF)
val secondaryContainerLightMediumContrast = Color(0xFF276459)
val onSecondaryContainerLightMediumContrast = Color(0xFFFFFFFF)
val tertiaryLightMediumContrast = Color(0xFF462804)
val onTertiaryLightMediumContrast = Color(0xFFFFFFFF)
val tertiaryContainerLightMediumContrast = Color(0xFF71502F)
val onTertiaryContainerLightMediumContrast = Color(0xFFFFFFFF)
val errorLightMediumContrast = Color(0xFF740006)
val onErrorLightMediumContrast = Color(0xFFFFFFFF)
val errorContainerLightMediumContrast = Color(0xFFCF2C27)
val onErrorContainerLightMediumContrast = Color(0xFFFFFFFF)
val backgroundLightMediumContrast = Color(0xFFFAFAF4)
val onBackgroundLightMediumContrast = Color(0xFF1A1C19)
val surfaceLightMediumContrast = Color(0xFFFAFAF4)
val onSurfaceLightMediumContrast = Color(0xFF10120F)
val surfaceVariantLightMediumContrast = Color(0xFFDFE4D9)
val onSurfaceVariantLightMediumContrast = Color(0xFF323830)
val outlineLightMediumContrast = Color(0xFF4E544C)
val outlineVariantLightMediumContrast = Color(0xFF696F66)
val scrimLightMediumContrast = Color(0xFF000000)
val inverseSurfaceLightMediumContrast = Color(0xFF2F312E)
val inverseOnSurfaceLightMediumContrast = Color(0xFFF1F1EC)
val inversePrimaryLightMediumContrast = Color(0xFFACD0A6)
val surfaceDimLightMediumContrast = Color(0xFFC6C7C2)
val surfaceBrightLightMediumContrast = Color(0xFFFAFAF4)
val surfaceContainerLowestLightMediumContrast = Color(0xFFFFFFFF)
val surfaceContainerLowLightMediumContrast = Color(0xFFF4F4EF)
val surfaceContainerLightMediumContrast = Color(0xFFE8E8E3)
val surfaceContainerHighLightMediumContrast = Color(0xFFDDDDD8)
val surfaceContainerHighestLightMediumContrast = Color(0xFFD2D2CD)

val primaryLightHighContrast = Color(0xFF143216)
val onPrimaryLightHighContrast = Color(0xFFFFFFFF)
val primaryContainerLightHighContrast = Color(0xFF315030)
val onPrimaryContainerLightHighContrast = Color(0xFFFFFFFF)
val secondaryLightHighContrast = Color(0xFF002C24)
val onSecondaryLightHighContrast = Color(0xFFFFFFFF)
val secondaryContainerLightHighContrast = Color(0xFF16564C)
val onSecondaryContainerLightHighContrast = Color(0xFFFFFFFF)
val tertiaryLightHighContrast = Color(0xFF371A00)
val onTertiaryLightHighContrast = Color(0xFFFFFFFF)
val tertiaryContainerLightHighContrast = Color(0xFF634221)
val onTertiaryContainerLightHighContrast = Color(0xFFFFFFFF)
val errorLightHighContrast = Color(0xFF600004)
val onErrorLightHighContrast = Color(0xFFFFFFFF)
val errorContainerLightHighContrast = Color(0xFF98000A)
val onErrorContainerLightHighContrast = Color(0xFFFFFFFF)
val backgroundLightHighContrast = Color(0xFFFAFAF4)
val onBackgroundLightHighContrast = Color(0xFF1A1C19)
val surfaceLightHighContrast = Color(0xFFFAFAF4)
val onSurfaceLightHighContrast = Color(0xFF000000)
val surfaceVariantLightHighContrast = Color(0xFFDFE4D9)
val onSurfaceVariantLightHighContrast = Color(0xFF000000)
val outlineLightHighContrast = Color(0xFF282E26)
val outlineVariantLightHighContrast = Color(0xFF454B43)
val scrimLightHighContrast = Color(0xFF000000)
val inverseSurfaceLightHighContrast = Color(0xFF2F312E)
val inverseOnSurfaceLightHighContrast = Color(0xFFFFFFFF)
val inversePrimaryLightHighContrast = Color(0xFFACD0A6)
val surfaceDimLightHighContrast = Color(0xFFB8B9B4)
val surfaceBrightLightHighContrast = Color(0xFFFAFAF4)
val surfaceContainerLowestLightHighContrast = Color(0xFFFFFFFF)
val surfaceContainerLowLightHighContrast = Color(0xFFF1F1EC)
val surfaceContainerLightHighContrast = Color(0xFFE3E3DE)
val surfaceContainerHighLightHighContrast = Color(0xFFD4D5D0)
val surfaceContainerHighestLightHighContrast = Color(0xFFC6C7C2)

val primaryDark = Color(0xFFACD0A6)
val onPrimaryDark = Color(0xFF193719)
val primaryContainerDark = Color(0xFF466644)
val onPrimaryContainerDark = Color(0xFFBEE2B7)
val secondaryDark = Color(0xFF97D5C8)
val onSecondaryDark = Color(0xFF002C24)
val secondaryContainerDark = Color(0xFF276459)
val onSecondaryContainerDark = Color(0xFFB3F2E4)
val tertiaryDark = Color(0xFFE5BE9A)
val onTertiaryDark = Color(0xFF371A00)
val tertiaryContainerDark = Color(0xFF71502F)
val onTertiaryContainerDark = Color(0xFFFFDBB6)
val errorDark = Color(0xFFFFB4AB)
val onErrorDark = Color(0xFF690005)
val errorContainerDark = Color(0xFF93000A)
val onErrorContainerDark = Color(0xFFFFDAD6)
val backgroundDark = Color(0xFF121411)
val onBackgroundDark = Color(0xFFE3E3DE)
val surfaceDark = Color(0xFF121411)
val onSurfaceDark = Color(0xFFE3E3DE)
val surfaceVariantDark = Color(0xFF434840)
val onSurfaceVariantDark = Color(0xFFC3C8BE)
val outlineDark = Color(0xFF8D9289)
val outlineVariantDark = Color(0xFF434840)
val scrimDark = Color(0xFF000000)
val inverseSurfaceDark = Color(0xFFE3E3DE)
val inverseOnSurfaceDark = Color(0xFF2F312E)
val inversePrimaryDark = Color(0xFF466644)
val surfaceDimDark = Color(0xFF121411)
val surfaceBrightDark = Color(0xFF383A36)
val surfaceContainerLowestDark = Color(0xFF0D0F0C)
val surfaceContainerLowDark = Color(0xFF1A1C19)
val surfaceContainerDark = Color(0xFF1E201D)
val surfaceContainerHighDark = Color(0xFF292A27)
val surfaceContainerHighestDark = Color(0xFF333532)

val primaryDarkMediumContrast = Color(0xFFC1E6BB)
val onPrimaryDarkMediumContrast = Color(0xFF0D2C10)
val primaryContainerDarkMediumContrast = Color(0xFF779973)
val onPrimaryContainerDarkMediumContrast = Color(0xFF000000)
val secondaryDarkMediumContrast = Color(0xFFA5E3D6)
val onSecondaryDarkMediumContrast = Color(0xFF001E17)
val secondaryContainerDarkMediumContrast = Color(0xFF448074)
val onSecondaryContainerDarkMediumContrast = Color(0xFF000000)
val tertiaryDarkMediumContrast = Color(0xFFF3CCA8)
val onTertiaryDarkMediumContrast = Color(0xFF290D00)
val tertiaryContainerDarkMediumContrast = Color(0xFF8E6B49)
val onTertiaryContainerDarkMediumContrast = Color(0xFF000000)
val errorDarkMediumContrast = Color(0xFFFFD2CC)
val onErrorDarkMediumContrast = Color(0xFF540003)
val errorContainerDarkMediumContrast = Color(0xFFFF5449)
val onErrorContainerDarkMediumContrast = Color(0xFF000000)
val backgroundDarkMediumContrast = Color(0xFF121411)
val onBackgroundDarkMediumContrast = Color(0xFFE3E3DE)
val surfaceDarkMediumContrast = Color(0xFF121411)
val onSurfaceDarkMediumContrast = Color(0xFFFFFFFF)
val surfaceVariantDarkMediumContrast = Color(0xFF434840)
val onSurfaceVariantDarkMediumContrast = Color(0xFFD8DED3)
val outlineDarkMediumContrast = Color(0xFFAEB4A9)
val outlineVariantDarkMediumContrast = Color(0xFF8C9288)
val scrimDarkMediumContrast = Color(0xFF000000)
val inverseSurfaceDarkMediumContrast = Color(0xFFE3E3DE)
val inverseOnSurfaceDarkMediumContrast = Color(0xFF292B27)
val inversePrimaryDarkMediumContrast = Color(0xFF304F2F)
val surfaceDimDarkMediumContrast = Color(0xFF121411)
val surfaceBrightDarkMediumContrast = Color(0xFF434541)
val surfaceContainerLowestDarkMediumContrast = Color(0xFF060806)
val surfaceContainerLowDarkMediumContrast = Color(0xFF1C1E1B)
val surfaceContainerDarkMediumContrast = Color(0xFF272825)
val surfaceContainerHighDarkMediumContrast = Color(0xFF313330)
val surfaceContainerHighestDarkMediumContrast = Color(0xFF3C3E3B)

val primaryDarkHighContrast = Color(0xFFD5FACE)
val onPrimaryDarkHighContrast = Color(0xFF000000)
val primaryContainerDarkHighContrast = Color(0xFFA8CCA3)
val onPrimaryContainerDarkHighContrast = Color(0xFF000F01)
val secondaryDarkHighContrast = Color(0xFFB3F2E4)
val onSecondaryDarkHighContrast = Color(0xFF000000)
val secondaryContainerDarkHighContrast = Color(0xFF97D5C8)
val onSecondaryContainerDarkHighContrast = Color(0xFF000402)
val tertiaryDarkHighContrast = Color(0xFFFFDBB6)
val onTertiaryDarkHighContrast = Color(0xFF000000)
val tertiaryContainerDarkHighContrast = Color(0xFFE5BE9A)
val onTertiaryContainerDarkHighContrast = Color(0xFF0A0000)
val errorDarkHighContrast = Color(0xFFFFECE9)
val onErrorDarkHighContrast = Color(0xFF000000)
val errorContainerDarkHighContrast = Color(0xFFFFAEA4)
val onErrorContainerDarkHighContrast = Color(0xFF220001)
val backgroundDarkHighContrast = Color(0xFF121411)
val onBackgroundDarkHighContrast = Color(0xFFE3E3DE)
val surfaceDarkHighContrast = Color(0xFF121411)
val onSurfaceDarkHighContrast = Color(0xFFFFFFFF)
val surfaceVariantDarkHighContrast = Color(0xFF434840)
val onSurfaceVariantDarkHighContrast = Color(0xFFFFFFFF)
val outlineDarkHighContrast = Color(0xFFECF2E7)
val outlineVariantDarkHighContrast = Color(0xFFBFC4BA)
val scrimDarkHighContrast = Color(0xFF000000)
val inverseSurfaceDarkHighContrast = Color(0xFFE3E3DE)
val inverseOnSurfaceDarkHighContrast = Color(0xFF000000)
val inversePrimaryDarkHighContrast = Color(0xFF304F2F)
val surfaceDimDarkHighContrast = Color(0xFF121411)
val surfaceBrightDarkHighContrast = Color(0xFF4F514D)
val surfaceContainerLowestDarkHighContrast = Color(0xFF000000)
val surfaceContainerLowDarkHighContrast = Color(0xFF1E201D)
val surfaceContainerDarkHighContrast = Color(0xFF2F312E)
val surfaceContainerHighDarkHighContrast = Color(0xFF3A3C39)
val surfaceContainerHighestDarkHighContrast = Color(0xFF464744)

// --- Selectable Colors ---
val Purple = Color(0xFF6B4DFF)
val Purple1 = Color(0xFFC34CFF)
val Purple2 = Color(0xFFFF4CFF)
val Purple1Light = Color(0xFFEECCFF)
val Purple2Light = Color(0xFFFFBFFF)
val Purple1Dark = Color(0xFF622680)
val Purple2Dark = Color(0xFF802680)

val Blue = Color(0xFF4CC3FF)
val Blue2 = Color(0xFF45E6E6)
val Blue3 = Color(0xFF457BE6)
val BlueLight = Color(0xFFB3E6FF)
val Blue2Light = Color(0xFFB3FFFF)
val Blue3Light = Color(0xFFCCDDFF)
val BlueDark = Color(0xFF266280)
val Blue2Dark = Color(0xFF227373)
val Blue3Dark = Color(0xFF223D73)

val Green = Color(0xFF14CC9E)
val Green2 = Color(0xFF45E67B)
val Green3 = Color(0xFF96E645)
val Green4 = Color(0xFFC7E62E)
val GreenLight = Color(0xFFAAF2E0)
val Green2Light = Color(0xFF99FFBB)
val Green3Light = Color(0xFFCCFF99)
val Green4Light = Color(0xFFEEFF99)
val GreenDark = Color(0xFF0A664F)
val Green2Dark = Color(0xFF22733D)
val Green3Dark = Color(0xFF66804D)
val Green4Dark = Color(0xFF637317)

val Yellow = Color(0xFFFFEE33)
val YellowLight = Color(0xFFFFF799)
val YellowDark = Color(0xFF807719)

val Orange = Color(0xFFF29F30)
val Orange2 = Color(0xFFE67B45)
val Orange3 = Color(0xFFFFC34C)
val OrangeLight = Color(0xFFFFDEB3)
val Orange2Light = Color(0xFFFFCCB3)
val Orange3Light = Color(0xFFFFDC99)
val OrangeDark = Color(0xFF734B17)
val Orange2Dark = Color(0xFF66371F)
val Orange3Dark = Color(0xFF806226)

val Red = Color(0xFFFF4060)
val Red2 = Color(0xFFE62E2E)
val Red3 = Color(0xFFFF4CA6)
val RedLight = Color(0xFFFFCCD5)
val Red2Light = Color(0xFFFFB3B3)
val Red3Light = Color(0xFFFFCCE6)
val RedDark = Color(0xFF801919)
val Red2Dark = Color(0xFF802030)
val Red3Dark = Color(0xFF802653)

val SelectableColorsList: List<Color>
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

fun Color.contentColor(
    onLight: Color = Color.Black,
    onDark: Color = Color.White
): Color = if (luminance() >= 0.4f) onLight
else onDark

private const val ON_CONTAINER_LIGHTNESS_LIGHT = 0.20f
private const val ON_CONTAINER_LIGHTNESS_DARK = 0.90f

fun Color.adjustedContentColor(): Color {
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
