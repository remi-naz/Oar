package dev.ridill.oar.statistics.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.ridill.oar.core.ui.components.LottieFile
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.new_transaction
import dev.ridill.oar.shared.resources.statistics_choose_another_cycle
import dev.ridill.oar.shared.resources.statistics_empty_message
import dev.ridill.oar.shared.resources.statistics_empty_title
import dev.ridill.oar.core.ui.components.EmptyListIndicator
import dev.ridill.oar.core.ui.components.SpacerLarge
import dev.ridill.oar.core.ui.components.SpacerMedium
import dev.ridill.oar.core.ui.components.TitleLargeText
import dev.ridill.oar.core.ui.theme.ContentAlpha
import dev.ridill.oar.core.ui.theme.OarTheme
import dev.ridill.oar.core.ui.theme.spacing

@Composable
internal fun StatisticsEmptyState(
    onAddTransactionClick: () -> Unit,
    onChooseCycleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxSize()
            .padding(
                horizontal = MaterialTheme.spacing.extraLarge,
                vertical = MaterialTheme.spacing.extraLarge
            )
    ) {
        EmptyListIndicator(animFile = LottieFile.EMPTY_LIST_GHOST)

        SpacerMedium()

        TitleLargeText(
            text = stringResource(Res.string.statistics_empty_title),
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(Res.string.statistics_empty_message),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = LocalContentColor.current
                .copy(alpha = ContentAlpha.SUB_CONTENT)
        )

        SpacerLarge()

        Button(onClick = onAddTransactionClick) {
            Text(stringResource(Res.string.new_transaction))
        }

        TextButton(onClick = onChooseCycleClick) {
            Text(stringResource(Res.string.statistics_choose_another_cycle))
        }
    }
}

@PreviewLightDark
@Composable
private fun PreviewStatisticsEmptyState() {
    OarTheme {
        StatisticsEmptyState(
            onAddTransactionClick = {},
            onChooseCycleClick = {},
            modifier = Modifier
                .fillMaxSize()
        )
    }
}
