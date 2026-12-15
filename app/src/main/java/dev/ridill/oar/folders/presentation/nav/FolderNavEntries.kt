package dev.ridill.oar.folders.presentation.nav

import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.paging.compose.collectAsLazyPagingItems
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.action_undo
import dev.ridill.oar.shared.resources.folder_archived
import dev.ridill.oar.shared.resources.folder_unarchived
import dev.ridill.oar.shared.resources.transaction_folder_deleted
import dev.ridill.oar.shared.resources.transaction_folder_updated
import dev.ridill.oar.shared.resources.transaction_removed_from_this_folder
import dev.ridill.oar.core.ui.components.CollectFlowEffect
import dev.ridill.oar.core.ui.components.rememberSnackbarController
import dev.ridill.oar.core.ui.navigation.AddEditFolderSheetRoute
import dev.ridill.oar.core.ui.navigation.AddEditScheduleResult
import dev.ridill.oar.core.ui.navigation.AddEditTransactionRoute
import dev.ridill.oar.core.ui.navigation.AddEditTxResult
import dev.ridill.oar.core.ui.navigation.AllFoldersRoute
import dev.ridill.oar.core.ui.navigation.BottomSheetSceneStrategy
import dev.ridill.oar.core.ui.navigation.FolderArchivedResult
import dev.ridill.oar.core.ui.navigation.FolderDeletedResult
import dev.ridill.oar.core.ui.navigation.FolderDetailsRoute
import dev.ridill.oar.core.ui.navigation.FolderSavedResult
import dev.ridill.oar.core.ui.navigation.FolderSelectedResult
import dev.ridill.oar.core.ui.navigation.FolderSelectionSheetRoute
import dev.ridill.oar.core.ui.navigation.INVALID_ID_LONG
import dev.ridill.oar.core.ui.navigation.LocalResultBus
import dev.ridill.oar.core.ui.navigation.OarNavigator
import dev.ridill.oar.core.ui.navigation.ResultEffect
import dev.ridill.oar.core.ui.util.getString
import dev.ridill.oar.folders.presentation.addEditFolder.AddEditFolderSheet
import dev.ridill.oar.folders.presentation.addEditFolder.AddEditFolderViewModel
import dev.ridill.oar.folders.presentation.allFolders.AllFoldersScreen
import dev.ridill.oar.folders.presentation.allFolders.AllFoldersViewModel
import dev.ridill.oar.folders.presentation.folderDetails.FolderDetailsScreen
import dev.ridill.oar.folders.presentation.folderDetails.FolderDetailsViewModel
import dev.ridill.oar.folders.presentation.folderSelection.FolderSelectionSheet
import dev.ridill.oar.folders.presentation.folderSelection.FolderSelectionViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

// region Folders

@Suppress("LongMethod")
internal fun EntryProviderScope<NavKey>.folderEntries(navigator: OarNavigator) {
    entry<AllFoldersRoute> {
        val viewModel: AllFoldersViewModel = koinViewModel()
        val foldersPagingItems = viewModel.folderListPagingData.collectAsLazyPagingItems()

        val showArchived by viewModel.showArchived.collectAsStateWithLifecycle()
        val archivedFoldersExist by viewModel.archivedFoldersExist.collectAsStateWithLifecycle()

        val snackbarController = rememberSnackbarController()
        ResultEffect<FolderSavedResult> { result ->
            navigator.navigate(FolderDetailsRoute(result.id))
        }
        val folderDeletedMessage = stringResource(Res.string.transaction_folder_deleted)
        ResultEffect<FolderDeletedResult> { _ ->
            snackbarController.showSnackbar(folderDeletedMessage)
        }
        val folderArchivedMessage = stringResource(Res.string.folder_archived)
        ResultEffect<FolderArchivedResult> { _ ->
            snackbarController.showSnackbar(folderArchivedMessage)
        }

        AllFoldersScreen(
            snackbarController = snackbarController,
            foldersPagingItems = foldersPagingItems,
            showArchived = showArchived,
            archivedFoldersExist = archivedFoldersExist,
            onShowArchivedToggle = viewModel::onShowArchivedToggle,
            navigateToFolderDetails = { navigator.navigate(FolderDetailsRoute(it)) },
            navigateUp = navigator::goBack,
            navigateToAddFolder = { navigator.navigate(AddEditFolderSheetRoute()) }
        )
    }

    entry<FolderDetailsRoute> { key ->
        val viewModel = koinViewModel<FolderDetailsViewModel> { parametersOf(key) }
        val state by viewModel.state.collectAsStateWithLifecycle()
        val transactionPagingItems = viewModel.transactionPagingData.collectAsLazyPagingItems()

        val context = LocalContext.current
        val snackbarController = rememberSnackbarController()

        val resultBus = LocalResultBus.current

        ResultEffect<AddEditTxResult> { result ->
            viewModel.onAddEditTxNavResult(result)
        }
        ResultEffect<AddEditScheduleResult> { result ->
            viewModel.onAddEditScheduleNavResult(result)
        }
        val folderUpdatedMessage = stringResource(Res.string.transaction_folder_updated)
        ResultEffect<FolderSavedResult> { _ ->
            snackbarController.showSnackbar(folderUpdatedMessage)
        }

        val folderUnarchivedMessage = stringResource(Res.string.folder_unarchived)
        val transactionRemovedMessage = pluralStringResource(
            Res.plurals.transaction_removed_from_this_folder, 1
        )
        val undoActionLabel = stringResource(Res.string.action_undo)
        CollectFlowEffect(viewModel.events, context, snackbarController) { event ->
            when (event) {
                is FolderDetailsViewModel.FolderDetailsEvent.ShowUiMessage -> {
                    snackbarController.showSnackbar(
                        event.uiText.getString(),
                        event.uiText.isErrorText
                    )
                }

                FolderDetailsViewModel.FolderDetailsEvent.FolderArchived -> {
                    resultBus.sendResult<FolderArchivedResult>(FolderArchivedResult)
                    navigator.goBack()
                }

                FolderDetailsViewModel.FolderDetailsEvent.FolderUnarchived -> {
                    snackbarController.showSnackbar(folderUnarchivedMessage)
                }

                FolderDetailsViewModel.FolderDetailsEvent.FolderDeleted -> {
                    resultBus.sendResult<FolderDeletedResult>(FolderDeletedResult)
                    navigator.goBack()
                }

                is FolderDetailsViewModel.FolderDetailsEvent.TransactionRemovedFromFolder -> {
                    snackbarController.showSnackbar(
                        message = transactionRemovedMessage,
                        actionLabel = undoActionLabel,
                        onSnackbarResult = {
                            if (it == SnackbarResult.ActionPerformed) {
                                viewModel.onRemoveTransactionUndo(event.txId)
                            }
                        }
                    )
                }
            }
        }

        FolderDetailsScreen(
            snackbarController = snackbarController,
            transactionPagingItems = transactionPagingItems,
            state = state,
            actions = viewModel,
            navigateToAddEditTransaction = { transactionId ->
                navigator.navigate(
                    AddEditTransactionRoute(
                        transactionId = transactionId ?: INVALID_ID_LONG,
                        linkFolderId = key.folderId
                    )
                )
            },
            navigateToEditFolder = { navigator.navigate(AddEditFolderSheetRoute(folderId = key.folderId)) },
            navigateUp = navigator::goBack
        )
    }

    entry<AddEditFolderSheetRoute>(
        metadata = BottomSheetSceneStrategy.bottomSheet()
    ) { key ->
        val viewModel = koinViewModel<AddEditFolderViewModel> { parametersOf(key) }
        val input = viewModel.folderInput.collectAsStateWithLifecycle()
        val folderNameState = viewModel.folderNameState
        val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
        val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

        val editMode = key.folderId != INVALID_ID_LONG
        val resultBus = LocalResultBus.current

        CollectFlowEffect(flow = viewModel.events) { event ->
            when (event) {
                is AddEditFolderViewModel.AddEditFolderEvent.FolderSaved -> {
                    resultBus.sendResult<FolderSavedResult>(FolderSavedResult(event.tagId))
                    navigator.goBack()
                }
            }
        }

        AddEditFolderSheet(
            isLoading = isLoading,
            nameState = folderNameState,
            excluded = { input.value.excluded },
            errorMessage = errorMessage,
            isEditMode = editMode,
            actions = viewModel
        )
    }

    entry<FolderSelectionSheetRoute>(metadata = BottomSheetSceneStrategy.bottomSheet()) { key ->
        val viewModel = koinViewModel<FolderSelectionViewModel> { parametersOf(key) }
        val searchQueryState = viewModel.searchQueryState
        val foldersList = viewModel.folderListPaged.collectAsLazyPagingItems()
        val selectedId by viewModel.selectedFolderId.collectAsStateWithLifecycle()

        val resultBus = LocalResultBus.current

        ResultEffect<FolderSavedResult> { result ->
            viewModel.onFolderSelect(result.id)
        }

        FolderSelectionSheet(
            queryState = searchQueryState,
            foldersListLazyPagingItems = foldersList,
            onFolderSelect = viewModel::onFolderSelect,
            onCreateNewClick = { navigator.navigate(AddEditFolderSheetRoute()) },
            onClearSelectionClick = {
                resultBus.sendResult<FolderSelectedResult>(FolderSelectedResult(INVALID_ID_LONG))
                navigator.goBack()
            },
            onConfirm = {
                resultBus.sendResult<FolderSelectedResult>(
                    FolderSelectedResult(
                        selectedId ?: INVALID_ID_LONG
                    )
                )
                navigator.goBack()
            },
            selectedId = selectedId
        )
    }
}

// endregion
