package dev.ridill.oar.budgetCycles.presentation.budgetUpdate

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.destination_update_budget
import dev.ridill.oar.shared.resources.monthly_budget_input_text
import dev.ridill.oar.core.domain.model.UiText
import dev.ridill.oar.core.ui.components.OutlinedTextFieldSheetContent
import dev.ridill.oar.core.ui.components.rememberAmountOutputTransformation
import dev.ridill.oar.core.ui.util.LocalCurrencyInfoProvider
import dev.ridill.oar.core.ui.util.LocalCurrencyPreference

@Composable
fun UpdateBudgetSheet(
    placeholder: String,
    inputState: TextFieldState,
    onConfirm: () -> Unit,
    errorMessage: UiText?,
    modifier: Modifier = Modifier
) {
    val localCurrency = LocalCurrencyPreference.current
    OutlinedTextFieldSheetContent(
        titleRes = Res.string.destination_update_budget,
        inputState = inputState,
        onConfirm = onConfirm,
        placeholder = placeholder,
        modifier = modifier,
        text = stringResource(Res.string.monthly_budget_input_text),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done
        ),
        errorMessage = errorMessage,
        outputTransformation = rememberAmountOutputTransformation(),
        prefix = { Text(LocalCurrencyInfoProvider.current.symbol(localCurrency)) }
    )
}