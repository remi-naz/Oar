package dev.ridill.oar.dashboard.presentation.nav

import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import org.jetbrains.compose.resources.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.paging.compose.collectAsLazyPagingItems
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.action_view
import dev.ridill.oar.shared.resources.pile_deleted
import dev.ridill.oar.shared.resources.schedule_saved
import dev.ridill.oar.core.ui.components.CollectFlowEffect
import dev.ridill.oar.core.ui.components.rememberSnackbarController
import dev.ridill.oar.core.ui.navigation.AddEditMoneyPileResult
import dev.ridill.oar.core.ui.navigation.AddEditScheduleResult
import dev.ridill.oar.core.ui.navigation.AddEditScheduleRoute
import dev.ridill.oar.core.ui.navigation.AddEditTransactionRoute
import dev.ridill.oar.core.ui.navigation.AddEditTxResult
import dev.ridill.oar.core.ui.navigation.AllSchedulesRoute
import dev.ridill.oar.core.ui.navigation.AllTransactionsRoute
import dev.ridill.oar.core.ui.navigation.DashboardRoute
import dev.ridill.oar.core.ui.navigation.INVALID_ID_LONG
import dev.ridill.oar.core.ui.navigation.MoneyPileDetailsRoute
import dev.ridill.oar.core.ui.navigation.OarNavigator
import dev.ridill.oar.core.ui.navigation.ResultEffect
import dev.ridill.oar.core.ui.util.getString
import dev.ridill.oar.dashboard.presentation.DashboardScreen
import dev.ridill.oar.dashboard.presentation.DashboardViewModel
import org.koin.compose.viewmodel.koinViewModel

// region Dashboard
internal fun EntryProviderScope<NavKey>.dashboardEntries(navigator: OarNavigator) {
    entry<DashboardRoute> {
        val viewModel: DashboardViewModel = koinViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val recentSpendsLazyPagingItems =
            viewModel.recentSpendsPagingData.collectAsLazyPagingItems()

        val snackbarController = rememberSnackbarController()
        val context = LocalContext.current

        ResultEffect<AddEditTxResult> { result ->
            viewModel.onNavResult(result)
        }
        ResultEffect<AddEditScheduleResult> { result ->
            viewModel.onAddEditScheduleNavResult(result)
        }
        val pileDeletedMessage = stringResource(Res.string.pile_deleted)
        ResultEffect<AddEditMoneyPileResult> { result ->
            if (result == AddEditMoneyPileResult.PILE_DELETED) {
                snackbarController.showSnackbar(pileDeletedMessage)
            }
        }

        val scheduleSavedMessage = stringResource(Res.string.schedule_saved)
        val viewActionLabel = stringResource(Res.string.action_view)
        CollectFlowEffect(flow = viewModel.events, snackbarController, context) { event ->
            when (event) {
                DashboardViewModel.DashboardEvent.ScheduleSaved -> {
                    snackbarController.showSnackbar(
                        message = scheduleSavedMessage,
                        actionLabel = viewActionLabel,
                        onSnackbarResult = { result ->
                            if (result == SnackbarResult.ActionPerformed) {
                                navigator.navigate(AllSchedulesRoute)
                            }
                        }
                    )
                }

                is DashboardViewModel.DashboardEvent.ShowUiMessage -> {
                    snackbarController.showSnackbar(event.uiText.getString())
                }
            }
        }

        DashboardScreen(
            snackbarController = snackbarController,
            recentSpends = recentSpendsLazyPagingItems,
            state = state,
            navigateToAllTransactions = { navigator.navigate(AllTransactionsRoute) },
            navigateToAddEditTransaction = { id ->
                navigator.navigate(AddEditTransactionRoute(transactionId = id ?: INVALID_ID_LONG))
            },
            navigateToAddEditSchedule = { id ->
                navigator.navigate(AddEditScheduleRoute(scheduleId = id))
            },
            navigateToPileDetails = { id ->
                navigator.navigate(MoneyPileDetailsRoute(id))
            },
            navigateTo = { navigator.navigate(it) }
        )
    }
}

// endregion
