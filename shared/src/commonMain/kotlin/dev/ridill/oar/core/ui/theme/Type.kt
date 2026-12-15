package dev.ridill.oar.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.clash_grotesk
import org.jetbrains.compose.resources.Font

private val ClashGroteskWeights = listOf(
    FontWeight.Thin,
    FontWeight.ExtraLight,
    FontWeight.Light,
    FontWeight.Normal,
    FontWeight.Medium,
    FontWeight.SemiBold,
    FontWeight.Bold,
    FontWeight.ExtraBold,
    FontWeight.Black
)

// Compose Resources loads fonts in composition
@Composable
private fun clashGroteskFontFamily(): FontFamily = FontFamily(
    ClashGroteskWeights.map { weight ->
        Font(
            resource = Res.font.clash_grotesk,
            weight = weight,
            variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
        )
    }
)

private fun TextStyle.clashGrotesk(fontFamily: FontFamily) = copy(fontFamily = fontFamily)

private val DefaultTypography = Typography()

@Composable
internal fun oarTypography(): Typography {
    val fontFamily = clashGroteskFontFamily()
    return remember(fontFamily) { oarTypography(fontFamily) }
}

private fun oarTypography(fontFamily: FontFamily): Typography = with(DefaultTypography) {
    Typography(
        displayLarge = displayLarge.clashGrotesk(fontFamily),
        displayMedium = displayMedium.clashGrotesk(fontFamily),
        displaySmall = displaySmall.clashGrotesk(fontFamily),
        headlineLarge = headlineLarge.clashGrotesk(fontFamily),
        headlineMedium = headlineMedium.clashGrotesk(fontFamily),
        headlineSmall = headlineSmall.clashGrotesk(fontFamily),
        titleLarge = titleLarge.clashGrotesk(fontFamily),
        titleMedium = titleMedium.clashGrotesk(fontFamily).copy(fontSize = 18.sp),
        titleSmall = titleSmall.clashGrotesk(fontFamily),
        bodyLarge = bodyLarge.clashGrotesk(fontFamily),
        bodyMedium = bodyMedium.clashGrotesk(fontFamily),
        bodySmall = bodySmall.clashGrotesk(fontFamily),
        labelLarge = labelLarge.clashGrotesk(fontFamily),
        labelMedium = labelMedium.clashGrotesk(fontFamily),
        labelSmall = labelSmall.clashGrotesk(fontFamily)
    )
}