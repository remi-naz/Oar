package dev.ridill.oar.transactions.presentation.components

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import dev.ridill.oar.shared.resources.ic_rounded_equals
import dev.ridill.oar.shared.resources.ic_rounded_gears
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.amount_zero
import dev.ridill.oar.shared.resources.cd_evaluate_expression
import dev.ridill.oar.shared.resources.cd_transform_amount
import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.util.Zero
import dev.ridill.oar.core.domain.util.orZero
import dev.ridill.oar.core.ui.components.ComponentViewModelScope
import dev.ridill.oar.core.ui.components.OarModalBottomSheet
import dev.ridill.oar.core.ui.components.OarTextField
import dev.ridill.oar.core.ui.components.rememberAmountOutputTransformation
import dev.ridill.oar.core.ui.theme.IconSizeMedium
import dev.ridill.oar.core.ui.util.LocalCurrencyInfoProvider
import dev.ridill.oar.transactions.presentation.amountTransformation.AmountTransformationSheet
import dev.ridill.oar.transactions.presentation.amountTransformation.AmountTransformationViewModel
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun AmountInput(
    inputState: TextFieldState,
    currency: Currency,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    enabled: Boolean = true,
    label: String? = null,
    placeholder: String? = stringResource(Res.string.amount_zero),
    colors: TextFieldColors = DefaultColors,
    prefix: @Composable (() -> Unit)? = { Text(LocalCurrencyInfoProvider.current.symbol(currency)) },
    supportingText: @Composable (() -> Unit)? = null,
    isInputAnExpression: Boolean = false,
    onExpressionEvalClick: () -> Unit = {},
    focusManager: FocusManager = LocalFocusManager.current,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = { focusManager.moveFocus(FocusDirection.Next) },
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.SingleLine,
) {
    if (LocalInspectionMode.current) return
    val showTransformButton by remember {
        derivedStateOf {
            inputState.text.toString()
                .toDoubleOrNull().orZero() > Double.Zero
        }
    }
    var showTransformationSheet by rememberSaveable { mutableStateOf(false) }

    ComponentViewModelScope("amount_input") {
        val amountTransformationViewModel: AmountTransformationViewModel = koinViewModel()

        OarTextField(
            state = inputState,
            modifier = modifier
                .defaultMinSize(minWidth = InputMinWidth),
            textStyle = MaterialTheme.typography.headlineMedium.copy(
                textAlign = TextAlign.Center
            ),
            label = label?.let {
                { Text(it) }
            },
            isError = isError,
            supportingText = supportingText,
            placeholder = placeholder?.let {
                {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier
                            .defaultMinSize(minWidth = InputMinWidth),
                        textAlign = TextAlign.Center
                    )
                }
            },
            prefix = prefix,
            keyboardOptions = keyboardOptions.copy(
                keyboardType = KeyboardType.Phone,
            ),
            enabled = enabled,
            colors = colors,
            onKeyboardAction = onKeyboardAction,
            lineLimits = lineLimits,
            outputTransformation = rememberAmountOutputTransformation(),
            trailingIcon = {
                when {
                    isInputAnExpression -> {
                        IconButton(onClick = onExpressionEvalClick) {
                            Icon(
                                imageVector = vectorResource(Res.drawable.ic_rounded_equals),
                                contentDescription = stringResource(Res.string.cd_evaluate_expression),
                                modifier = Modifier
                                    .size(IconSizeMedium)
                            )
                        }
                    }

                    showTransformButton -> {
                        IconButton(onClick = { showTransformationSheet = true }) {
                            Icon(
                                imageVector = vectorResource(Res.drawable.ic_rounded_gears),
                                contentDescription = stringResource(Res.string.cd_transform_amount)
                            )
                        }
                    }
                }
            }
        )

        if (showTransformationSheet) {
            val selectedTransformation by amountTransformationViewModel.selectedTransformation.collectAsStateWithLifecycle()

            OarModalBottomSheet(
                onDismissRequest = { showTransformationSheet = false }
            ) {
                AmountTransformationSheet(
                    selectedTransformation = selectedTransformation,
                    onTransformationSelect = amountTransformationViewModel::onTransformationSelect,
                    factorInput = amountTransformationViewModel.factorInputState,
                    onTransformClick = {
                        inputState.setTextAndPlaceCursorAtEnd(
                            amountTransformationViewModel
                                .transformedAmount(inputState.text.toString())
                        )
                        showTransformationSheet = false
                    }
                )
            }
        }
    }
}

private val InputMinWidth = 160.dp
private val DefaultColors: TextFieldColors
    @Composable get() = TextFieldDefaults.colors(
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
    )