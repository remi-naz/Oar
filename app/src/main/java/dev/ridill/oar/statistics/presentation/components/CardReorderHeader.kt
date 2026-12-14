package dev.ridill.oar.statistics.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.ridill.oar.shared.resources.ic_rounded_collapse
import dev.ridill.oar.shared.resources.ic_rounded_expand
import dev.ridill.oar.shared.resources.ic_rounded_eye
import dev.ridill.oar.shared.resources.ic_rounded_eye_off
import dev.ridill.oar.shared.resources.ic_rounded_grip
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.cd_drag_to_reorder
import dev.ridill.oar.shared.resources.cd_expand_card
import dev.ridill.oar.shared.resources.cd_hide_card
import dev.ridill.oar.shared.resources.cd_make_card_compact
import dev.ridill.oar.shared.resources.cd_show_card
import dev.ridill.oar.shared.resources.statistics_card_stat_tiles
import dev.ridill.oar.shared.resources.statistics_card_summary
import dev.ridill.oar.shared.resources.statistics_card_tag_donut
import dev.ridill.oar.core.ui.components.TitleMediumText
import dev.ridill.oar.core.ui.theme.OarTheme
import dev.ridill.oar.core.ui.theme.spacing
import dev.ridill.oar.statistics.domain.model.StatisticsCard
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.vectorResource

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
                painter = painterResource(Res.drawable.ic_rounded_grip),
                contentDescription = stringResource(Res.string.cd_drag_to_reorder)
            )
        }
        TitleMediumText(
            text = stringResource(card.labelRes()),
            modifier = Modifier.weight(1f)
        )
        if (showCompactToggle && card.supportsCompact) {
            IconButton(onClick = onCompactToggle) {
                Icon(
                    imageVector = if (isCompact) vectorResource(Res.drawable.ic_rounded_expand)
                    else vectorResource(Res.drawable.ic_rounded_collapse),
                    contentDescription = stringResource(
                        if (isCompact) Res.string.cd_expand_card
                        else Res.string.cd_make_card_compact
                    )
                )
            }
        }
        IconButton(onClick = onVisibilityToggle) {
            Icon(
                imageVector = if (isVisible) vectorResource(Res.drawable.ic_rounded_eye)
                else vectorResource(Res.drawable.ic_rounded_eye_off),
                contentDescription = stringResource(
                    if (isVisible) Res.string.cd_hide_card
                    else Res.string.cd_show_card
                )
            )
        }
    }
}

internal fun StatisticsCard.labelRes(): StringResource = when (this) {
    StatisticsCard.SUMMARY -> Res.string.statistics_card_summary
    StatisticsCard.TAG_DONUT -> Res.string.statistics_card_tag_donut
    StatisticsCard.STAT_TILES -> Res.string.statistics_card_stat_tiles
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
