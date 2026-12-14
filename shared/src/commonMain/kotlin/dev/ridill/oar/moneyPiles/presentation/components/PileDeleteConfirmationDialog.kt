package dev.ridill.oar.moneyPiles.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.delete_pile_confirmation_note
import dev.ridill.oar.shared.resources.delete_pile_confirmation_title
import dev.ridill.oar.core.ui.components.ConfirmationDialog
import dev.ridill.oar.core.ui.theme.OarTheme

@Composable
internal fun PileDeleteConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ConfirmationDialog(
        titleRes = Res.string.delete_pile_confirmation_title,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        modifier = modifier,
        additionalNote = stringResource(Res.string.delete_pile_confirmation_note),
    )
}

@PreviewLightDark
@Composable
private fun PreviewPileDeleteConfirmationDialog() {
    OarTheme {
        PileDeleteConfirmationDialog(
            onConfirm = {},
            onDismiss = {},
        )
    }
}
