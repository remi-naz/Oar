package dev.ridill.oar.budgetCycles.presentation.currencyUpdate

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import dev.ridill.oar.core.domain.util.UtilConstants
import dev.ridill.oar.core.domain.util.textAsFlow
import dev.ridill.oar.settings.domain.repositoty.CurrencyRepository
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest

class CurrencySelectionViewModel(
    private val repo: CurrencyRepository
) : ViewModel() {

    val searchQueryState = TextFieldState()

    val currencyPagingData = searchQueryState.textAsFlow()
        .debounce(UtilConstants.DebounceTimeoutDuration)
        .flatMapLatest { query ->
            repo.getCurrencyListPaged(query)
        }.cachedIn(viewModelScope)
}