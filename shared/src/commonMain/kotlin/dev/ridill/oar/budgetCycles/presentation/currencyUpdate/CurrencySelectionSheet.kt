package dev.ridill.oar.budgetCycles.presentation.currencyUpdate

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.destination_select_currency
import dev.ridill.oar.shared.resources.search_currency
import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.ui.components.LabelledRadioButton
import dev.ridill.oar.core.ui.components.ListSearchSheetContent
import dev.ridill.oar.core.ui.util.LocalCurrencyInfoProvider

@Composable
fun CurrencySelectionSheet(
    searchQueryState: TextFieldState,
    selectedCode: String?,
    currenciesPagingData: LazyPagingItems<Currency>,
    onConfirm: (Currency) -> Unit,
    modifier: Modifier = Modifier
) {
    ListSearchSheetContent(
        inputState = searchQueryState,
        title = stringResource(Res.string.destination_select_currency),
        placeholder = stringResource(Res.string.search_currency),
        modifier = modifier
    ) {
        items(
            count = currenciesPagingData.itemCount,
            key = currenciesPagingData.itemKey { it.currencyCode },
            contentType = currenciesPagingData.itemContentType { "CurrencySelector" }
        ) { index ->
            currenciesPagingData[index]?.let { currency ->
                LabelledRadioButton(
                    label = "${LocalCurrencyInfoProvider.current.displayName(currency)} (${currency.currencyCode})",
                    selected = currency.currencyCode == selectedCode,
                    onClick = { onConfirm(currency) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem()
                )
            }
        }
    }
}