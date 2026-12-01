package dev.ridill.oar.statistics.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.UnfoldLess
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import dev.ridill.oar.R
import dev.ridill.oar.core.ui.components.TitleMediumText
import dev.ridill.oar.core.ui.theme.OarTheme
import dev.ridill.oar.core.ui.theme.spacing
import dev.ridill.oar.statistics.domain.model.StatisticsCard

/**
 * Controls shown above a card while the Statistics screen is in reorder mode.
 *
 * [dragHandleModifier] carries the drag gesture, so the handle is the only part that starts a drag.
 */
@Composable
internal fun CardReorderHeader(
    card: StatisticsCard,
    isVisible: Boolean,
    isCompact: Boolean,
    showCompactToggle: Boolean,
    onVisibilityToggle: () -> Unit,
    onCompactToggle: () -> Unit,
    dragHandleModifier: Modifier,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = dragHandleModifier.size(DragHandleSize)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_rounded_grip),
                contentDescription = stringResource(R.string.cd_drag_to_reorder)
            )
        }
        TitleMediumText(
            text = stringResource(card.labelRes()),
            modifier = Modifier.weight(1f)
        )
        if (showCompactToggle && card.supportsCompact) {
            IconButton(onClick = onCompactToggle) {
                Icon(
                    imageVector = if (isCompact) Icons.Default.UnfoldMore
                    else Icons.Default.UnfoldLess,
                    contentDescription = stringResource(
                        if (isCompact) R.string.cd_expand_card
                        else R.string.cd_make_card_compact
                    )
                )
            }
        }
        IconButton(onClick = onVisibilityToggle) {
            Icon(
                imageVector = if (isVisible) Icons.Default.Visibility
                else Icons.Default.VisibilityOff,
                contentDescription = stringResource(
                    if (isVisible) R.string.cd_hide_card
                    else R.string.cd_show_card
                )
            )
        }
    }
}

internal fun StatisticsCard.labelRes(): Int = when (this) {
    StatisticsCard.SUMMARY -> R.string.statistics_card_summary
    StatisticsCard.TAG_DONUT -> R.string.statistics_card_tag_donut
    StatisticsCard.STAT_TILES -> R.string.statistics_card_stat_tiles
}

private val DragHandleSize = 48.dp

@PreviewLightDark
@Composable
private fun PreviewCardReorderHeader() {
    OarTheme {
        Surface {
            CardReorderHeader(
                card = StatisticsCard.TAG_DONUT,
                isVisible = true,
                isCompact = false,
                showCompactToggle = true,
                onVisibilityToggle = {},
                onCompactToggle = {},
                dragHandleModifier = Modifier
            )
        }
    }
}
