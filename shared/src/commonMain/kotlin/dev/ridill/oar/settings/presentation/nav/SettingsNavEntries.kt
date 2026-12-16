package dev.ridill.oar.settings.presentation.nav

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.paging.compose.collectAsLazyPagingItems
import dev.ridill.oar.budgetCycles.presentation.budgetUpdate.UpdateBudgetSheet
import dev.ridill.oar.budgetCycles.presentation.budgetUpdate.UpdateBudgetViewModel
import dev.ridill.oar.budgetCycles.presentation.currencyUpdate.CurrencySelectionSheet
import dev.ridill.oar.budgetCycles.presentation.currencyUpdate.CurrencySelectionViewModel
import dev.ridill.oar.budgetCycles.presentation.cycleHistory.BudgetCyclesScreenContent
import dev.ridill.oar.budgetCycles.presentation.cycleHistory.BudgetCyclesViewModel
import dev.ridill.oar.budgetCycles.presentation.cycleSelection.CycleSelectionSheet
import dev.ridill.oar.budgetCycles.presentation.cycleSelection.CycleSelectionViewModel
import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.ui.components.CollectFlowEffect
import dev.ridill.oar.core.ui.components.OnLifecycleStartEffect
import dev.ridill.oar.core.ui.components.rememberSnackbarController
import dev.ridill.oar.core.ui.navigation.BottomSheetSceneStrategy
import dev.ridill.oar.core.ui.navigation.BudgetCyclesRoute
import dev.ridill.oar.core.ui.navigation.BudgetUpdatedResult
import dev.ridill.oar.core.ui.navigation.CurrencySelectionSheetRoute
import dev.ridill.oar.core.ui.navigation.CycleSelectedResult
import dev.ridill.oar.core.ui.navigation.CycleSelectionSheetRoute
import dev.ridill.oar.core.ui.navigation.LocalResultBus
import dev.ridill.oar.core.ui.navigation.OarNavigator
import dev.ridill.oar.core.ui.navigation.ResultEffect
import dev.ridill.oar.core.ui.navigation.UpdateBudgetSheetRoute
import dev.ridill.oar.core.ui.util.LocalCurrencyPreference
import dev.ridill.oar.core.ui.util.formatNumber
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.budget_updated
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

internal fun EntryProviderScope<NavKey>.settingsEntries(navigator: OarNavigator) {
    entry<UpdateBudgetSheetRoute>(metadata = BottomSheetSceneStrategy.bottomSheet()) {
        val viewModel: UpdateBudgetViewModel = koinViewModel()
        val currentBudget by viewModel.currentBudget.collectAsStateWithLifecycle(0L)
        val inputState = viewModel.budgetInputState
        val inputError by viewModel.budgetInputError.collectAsStateWithLifecycle()

        val resultBus = LocalResultBus.current

        CollectFlowEffect(viewModel.events) { event ->
            when (event) {
                UpdateBudgetViewModel.UpdateBudgetEvent.BudgetUpdated -> {
                    resultBus.sendResult<BudgetUpdatedResult>(BudgetUpdatedResult)
                    navigator.goBack()
                }
            }
        }

        UpdateBudgetSheet(
            placeholder = formatNumber(currentBudget),
            inputState = inputState,
            onConfirm = viewModel::onConfirm,
            errorMessage = inputError
        )
    }

    entry<BudgetCyclesRoute> {
        val viewModel: BudgetCyclesViewModel = koinViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val cycleHistory = viewModel.history.collectAsLazyPagingItems()
        val currencyPreference = LocalCurrencyPreference.current

        val snackbarController = rememberSnackbarController()

        OnLifecycleStartEffect { viewModel.refreshCurrentDate() }

        ResultEffect<Currency> { currency ->
            viewModel.onCurrencySelected(currency)
        }
        val budgetUpdatedMessage = stringResource(Res.string.budget_updated)
        ResultEffect<BudgetUpdatedResult> { _ ->
            snackbarController.showSnackbar(budgetUpdatedMessage)
        }

        BudgetCyclesScreenContent(
            snackbarController = snackbarController,
            state = state,
            history = cycleHistory,
            actions = viewModel,
            navigateUp = navigator::goBack,
            navigateToUpdateBudget = { navigator.navigate(UpdateBudgetSheetRoute) },
            navigateToCurrencySelection = {
                navigator.navigate(CurrencySelectionSheetRoute(preSelectedCurrCode = currencyPreference.currencyCode))
            }
        )
    }

    entry<CurrencySelectionSheetRoute>(metadata = BottomSheetSceneStrategy.bottomSheet()) { key ->
        val viewModel: CurrencySelectionViewModel = koinViewModel()
        val searchQueryState = viewModel.searchQueryState
        val currenciesLazyPagingItems = viewModel.currencyPagingData.collectAsLazyPagingItems()

        val resultBus = LocalResultBus.current

        CurrencySelectionSheet(
            searchQueryState = searchQueryState,
            selectedCode = key.preSelectedCurrCode,
            currenciesPagingData = currenciesLazyPagingItems,
            onConfirm = { currency ->
                resultBus.sendResult<Currency>(currency)
                navigator.goBack()
            }
        )
    }

    entry<CycleSelectionSheetRoute>(metadata = BottomSheetSceneStrategy.bottomSheet()) { key ->
        val viewModel = koinViewModel<CycleSelectionViewModel> { parametersOf(key) }
        val queryState = viewModel.query
        val cyclesLazyPagingItems = viewModel.cyclesPagingData.collectAsLazyPagingItems()
        val selectedId by viewModel.selectedId.collectAsStateWithLifecycle()

        val resultBus = LocalResultBus.current

        CycleSelectionSheet(
            queryState = queryState,
            cyclesLazyPagingItems = cyclesLazyPagingItems,
            selectedId = selectedId,
            onCycleSelect = viewModel::onCycleSelect,
            onConfirm = {
                resultBus.sendResult<CycleSelectedResult>(CycleSelectedResult(selectedId))
                navigator.goBack()
            }
        )
    }
}
