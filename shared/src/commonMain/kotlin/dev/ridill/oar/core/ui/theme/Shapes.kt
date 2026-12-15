package dev.ridill.oar.core.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

internal val CornerRadiusExtraSmall = 4.dp
internal val CornerRadiusSmall = 8.dp
internal val CornerRadiusMedium = 12.dp
internal val CornerRadiusLarge = 16.dp
internal val CornerRadiusExtraLarge = 24.dp

internal val Shapes = Shapes(
    extraSmall = RoundedCornerShape(CornerRadiusExtraSmall),
    small = RoundedCornerShape(CornerRadiusSmall),
    medium = RoundedCornerShape(CornerRadiusMedium),
    large = RoundedCornerShape(CornerRadiusLarge),
    extraLarge = RoundedCornerShape(CornerRadiusExtraLarge),
)