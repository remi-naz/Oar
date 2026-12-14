package dev.ridill.oar.folders.presentation.addEditFolder

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.action_confirm
import dev.ridill.oar.shared.resources.destination_edit_folder
import dev.ridill.oar.shared.resources.destination_new_folder
import dev.ridill.oar.shared.resources.folder_name
import dev.ridill.oar.shared.resources.new_folder_input_text
import dev.ridill.oar.core.domain.model.UiText
import dev.ridill.oar.core.domain.util.One
import dev.ridill.oar.core.ui.components.ButtonWithLoadingIndicator
import dev.ridill.oar.core.ui.components.MarkExcludedSwitch
import dev.ridill.oar.core.ui.components.OutlinedTextFieldSheetContent
import dev.ridill.oar.core.ui.theme.spacing
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun AddEditFolderSheet(
    isLoading: Boolean,
    nameState: TextFieldState,
    excluded: () -> Boolean?,
    errorMessage: UiText?,
    isEditMode: Boolean,
    actions: AddEditFolderActions,
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(isEditMode) {
        if (!isEditMode) {
            delay(500.milliseconds)
            focusRequester.requestFocus()
        }
    }

    OutlinedTextFieldSheetContent(
        title = {
            Row(
                modifier = Modifier
                    .padding(horizontal = MaterialTheme.spacing.medium)
            ) {
                Text(
                    text = stringResource(
                        resource = if (!isEditMode) Res.string.destination_new_folder
                        else Res.string.destination_edit_folder
                    ),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier
                        .weight(Float.One)
                )
            }
        },
        inputState = nameState,
        text = {
            if (!isEditMode) {
                Text(
                    text = stringResource(Res.string.new_folder_input_text),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .padding(horizontal = MaterialTheme.spacing.medium)
                )
            }
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Text,
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Done
        ),
        label = stringResource(Res.string.folder_name),
        errorMessage = errorMessage,
        focusRequester = focusRequester,
        contentAfterTextField = {
            MarkExcludedSwitch(
                excluded = excluded() == true,
                onToggle = actions::onExclusionChange,
                modifier = Modifier
                    .padding(horizontal = MaterialTheme.spacing.medium)
                    .align(Alignment.End)
            )
        },
        modifier = modifier,
        actionButton = {
            ButtonWithLoadingIndicator(
                onClick = actions::onConfirm,
                textRes = Res.string.action_confirm,
                loading = isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MaterialTheme.spacing.medium)
            )
        }
    )
}