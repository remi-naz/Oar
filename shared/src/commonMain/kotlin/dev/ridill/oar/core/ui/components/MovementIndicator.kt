package dev.ridill.oar.core.ui.components

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import dev.ridill.oar.core.domain.model.FundMovement
import dev.ridill.oar.core.ui.resources.creditOrDebitLabel
import dev.ridill.oar.core.ui.resources.color
import dev.ridill.oar.core.ui.resources.creditOrDebitLabel
import dev.ridill.oar.core.ui.resources.iconRes
import org.jetbrains.compose.resources.vectorResource

@Composable
internal fun MovementIndicatorIcon(
    movement: FundMovement,
    modifier: Modifier = Modifier
) {
    Icon(
        imageVector = vectorResource(movement.iconRes),
        contentDescription = stringResource(movement.creditOrDebitLabel),
        tint = movement.color,
        modifier = modifier
    )
}
