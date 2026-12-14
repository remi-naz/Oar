package dev.ridill.oar.folders.presentation.folderDetails

import dev.ridill.oar.core.ui.components.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import dev.ridill.oar.shared.resources.ic_outlined_archive_in
import dev.ridill.oar.shared.resources.ic_outlined_archive_out
import dev.ridill.oar.shared.resources.ic_outlined_calendar_clock
import dev.ridill.oar.shared.resources.ic_outlined_delete
import dev.ridill.oar.shared.resources.ic_outlined_edit
import dev.ridill.oar.shared.resources.ic_outlined_folder_export
import dev.ridill.oar.shared.resources.ic_rounded_close
import dev.ridill.oar.shared.resources.ic_rounded_more_vert
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.action_irreversible_message
import dev.ridill.oar.shared.resources.cd_archive_folder
import dev.ridill.oar.shared.resources.cd_clear_transaction_selection
import dev.ridill.oar.shared.resources.cd_delete_folder
import dev.ridill.oar.shared.resources.cd_edit_folder
import dev.ridill.oar.shared.resources.cd_folder_created_date
import dev.ridill.oar.shared.resources.cd_more_options
import dev.ridill.oar.shared.resources.cd_remove_from_folder
import dev.ridill.oar.shared.resources.cd_see_cycle_aggregate
import dev.ridill.oar.shared.resources.cd_toggle_selection
import dev.ridill.oar.shared.resources.cd_unarchive_folder
import dev.ridill.oar.shared.resources.count_selected
import dev.ridill.oar.shared.resources.created
import dev.ridill.oar.shared.resources.delete_folder
import dev.ridill.oar.shared.resources.delete_folder_and_transactions
import dev.ridill.oar.shared.resources.delete_folder_confirmation_note
import dev.ridill.oar.shared.resources.delete_folders_confirmation_title
import dev.ridill.oar.shared.resources.delete_transactions_confirmation_title
import dev.ridill.oar.shared.resources.remove_transactions_from_folder_confirmation_title
import dev.ridill.oar.shared.resources.transactions
import dev.ridill.oar.shared.resources.transactions_in_folder_list_empty_message
import dev.ridill.oar.aggregations.presentation.AmountAggregatesList
import dev.ridill.oar.budgetCycles.domain.model.CycleIndicator
import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.model.FundMovement
import dev.ridill.oar.core.domain.util.DatePattern
import dev.ridill.oar.core.domain.util.DateUtil
import dev.ridill.oar.core.domain.util.One
import dev.ridill.oar.core.ui.components.BackArrowButton
import dev.ridill.oar.core.ui.components.ConfirmationDialog
import dev.ridill.oar.core.ui.components.ExcludedIcon
import dev.ridill.oar.core.ui.components.ItemListSheet
import dev.ridill.oar.core.ui.components.ListLabel
import dev.ridill.oar.core.ui.components.ListSeparator
import dev.ridill.oar.core.ui.components.MultiActionConfirmationDialog
import dev.ridill.oar.core.ui.components.OarPlainTooltip
import dev.ridill.oar.core.ui.components.OarScaffold
import dev.ridill.oar.core.ui.components.OptionListItem
import dev.ridill.oar.core.ui.components.SnackbarController
import dev.ridill.oar.core.ui.components.SpacerSmall
import dev.ridill.oar.core.ui.components.SwipeActionsContainer
import dev.ridill.oar.core.ui.components.listEmptyIndicator
import dev.ridill.oar.core.ui.components.rememberSnackbarController
import dev.ridill.oar.core.ui.resources.pileColor
import dev.ridill.oar.core.ui.theme.OarTheme
import dev.ridill.oar.core.ui.theme.PaddingScrollEnd
import dev.ridill.oar.core.ui.theme.spacing
import dev.ridill.oar.core.ui.util.format
import dev.ridill.oar.core.ui.util.formatCurrency
import dev.ridill.oar.core.ui.util.isEmpty
import dev.ridill.oar.moneyPiles.presentation.components.PileContributionItem
import dev.ridill.oar.transactions.domain.model.DateSeparatedTransactionEntryUiModel
import dev.ridill.oar.transactions.domain.model.TagIndicator
import dev.ridill.oar.transactions.presentation.components.NewTransactionFab
import dev.ridill.oar.transactions.presentation.components.TransactionListItem
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.LocalDateTime
import org.jetbrains.compose.resources.vectorResource

@Composable
internal fun FolderDetailsScreen(
    snackbarController: SnackbarController,
    state: FolderDetailsState,
    transactionPagingItems: LazyPagingItems<DateSeparatedTransactionEntryUiModel>,
    actions: FolderDetailsActions,
    navigateToEditFolder: () -> Unit,
    navigateToAddEditTransaction: (Long?) -> Unit,
    navigateUp: () -> Unit
) {
    val areTransactionsEmpty by remember {
        derivedStateOf { transactionPagingItems.isEmpty() }
    }

    BackHandler(
        enabled = state.transactionMultiSelectionModeActive,
        onBack = actions::onMultiSelectionModeDismiss
    )

    val layoutDirection = LocalLayoutDirection.current
    val topAppBarScrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    OarScaffold(
        topBar = {
            MediumFlexibleTopAppBar(
                title = {
                    if (state.transactionMultiSelectionModeActive) {
                        Text(
                            stringResource(
                                Res.string.count_selected,
                                state.selectedTransactionIds.size
                            )
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
                        ) {
                            AnimatedVisibility(state.isExcluded) {
                                ExcludedIcon()
                            }
                            Text(state.folderName)
                        }
                    }
                },
                navigationIcon = {
                    if (state.transactionMultiSelectionModeActive) {
                        IconButton(onClick = actions::onMultiSelectionModeDismiss) {
                            Icon(
                                imageVector = vectorResource(Res.drawable.ic_rounded_close),
                                contentDescription = stringResource(Res.string.cd_clear_transaction_selection)
                            )
                        }
                    } else {
                        BackArrowButton(onClick = navigateUp)
                    }
                },
                actions = {
                    if (state.transactionMultiSelectionModeActive) {
                        IconButton(onClick = actions::onMultiSelectionOptionsClick) {
                            Icon(
                                imageVector = vectorResource(Res.drawable.ic_rounded_more_vert),
                                contentDescription = stringResource(Res.string.cd_more_options)
                            )
                        }
                    } else {
                        IconButton(
                            onClick = if (state.isArchived) actions::onUnarchiveClick
                            else actions::onArchiveClick
                        ) {
                            Icon(
                                imageVector = if (state.isArchived) vectorResource(Res.drawable.ic_outlined_archive_out)
                                else vectorResource(Res.drawable.ic_outlined_archive_in),
                                contentDescription = stringResource(
                                    if (state.isArchived) Res.string.cd_unarchive_folder
                                    else Res.string.cd_archive_folder
                                )
                            )
                        }

                        IconButton(onClick = navigateToEditFolder) {
                            Icon(
                                imageVector = vectorResource(Res.drawable.ic_outlined_edit),
                                contentDescription = stringResource(Res.string.cd_edit_folder)
                            )
                        }

                        IconButton(onClick = actions::onDeleteClick) {
                            Icon(
                                imageVector = vectorResource(Res.drawable.ic_outlined_delete),
                                contentDescription = stringResource(Res.string.cd_delete_folder)
                            )
                        }
                    }
                },
                scrollBehavior = topAppBarScrollBehavior
            )
        },
        floatingActionButton = {
            NewTransactionFab(onClick = { navigateToAddEditTransaction(null) })
        },
        bottomBar = {
            AnimatedVisibility(
                visible = state.transactionMultiSelectionModeActive,
                enter = slideInVertically { it },
                exit = slideOutVertically { it }
            ) {
                AmountAggregatesList(
                    aggregatesList = state.aggregatesList,
                    modifier = Modifier
                )
            }
        },
        snackbarController = snackbarController,
        modifier = Modifier
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    start = paddingValues.calculateStartPadding(layoutDirection),
                    end = paddingValues.calculateEndPadding(layoutDirection),
                )
        ) {
            SpacerSmall()

            FolderDetails(
                createdTimestamp = state.createdTimestamp.format(DatePattern.MediumDate),
                modifier = Modifier
                    .fillMaxWidth()
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize(),
                contentPadding = PaddingValues(
                    top = MaterialTheme.spacing.medium,
                    start = paddingValues.calculateStartPadding(layoutDirection),
                    end = paddingValues.calculateEndPadding(layoutDirection),
                    bottom = paddingValues.calculateBottomPadding() + PaddingScrollEnd
                ),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
            ) {
                stickyHeader(
                    key = "TransactionListHeader",
                    contentType = "TransactionListHeader"
                ) {
                    ListLabel(
                        text = stringResource(Res.string.transactions),
                        modifier = Modifier
                            .padding(
                                horizontal = MaterialTheme.spacing.medium,
                                vertical = MaterialTheme.spacing.small
                            )
                            .animateItem()
                    )
                }

                listEmptyIndicator(
                    isListEmpty = areTransactionsEmpty,
                    messageRes = Res.string.transactions_in_folder_list_empty_message
                )

                repeat(transactionPagingItems.itemCount) { index ->
                    transactionPagingItems[index]?.let { item ->
                        when (item) {
                            is DateSeparatedTransactionEntryUiModel.CycleSeparator -> {
                                stickyHeader(
                                    key = "CycleId-${item.cycle.id}",
                                    contentType = DateSeparatedTransactionEntryUiModel.CycleSeparator::class
                                ) {
                                    ListSeparator(
                                        label = item.cycle.description,
                                        modifier = Modifier
                                            .clickable(
                                                onClick = { actions.onCycleSelect(item.cycle.id) },
                                                onClickLabel = stringResource(Res.string.cd_see_cycle_aggregate)
                                            )
                                            .animateItem()
                                    )
                                }
                            }

                            is DateSeparatedTransactionEntryUiModel.DateSeparatedTransactionItem -> {
                                item(
                                    key = item.id,
                                    contentType = DateSeparatedTransactionEntryUiModel.DateSeparatedTransactionItem::class
                                ) {
                                    val selected = item.id in state.selectedTransactionIds
                                    TransactionInFolderItem(
                                        note = item.note,
                                        amount = formatCurrency(item.amount, item.currency),
                                        timestamp = item.timestamp,
                                        type = item.type,
                                        tag = item.tag,
                                        excluded = item.excluded,
                                        multiSelectionActive = state.transactionMultiSelectionModeActive,
                                        selected = selected,
                                        onSelectionChange = {
                                            actions.onTransactionSelectionChange(item.id)
                                        },
                                        onLongPress = { actions.onTransactionLongPress(item.id) },
                                        onClick = { navigateToAddEditTransaction(item.id) },
                                        onRevealed = actions::onTransactionSwipeActionRevealed,
                                        onRemoveFromFolderClick = {
                                            actions.onRemoveTransactionFromFolderClick(item.id)
                                        },
                                        showSwipePreview = state.shouldShowActionPreview && index == 1,
                                        modifier = Modifier
                                            .fillParentMaxWidth()
                                            .animateItem()
                                    )
                                }
                            }

                            is DateSeparatedTransactionEntryUiModel.PileContribution -> {
                                item(
                                    key = item.id,
                                    contentType = DateSeparatedTransactionEntryUiModel.PileContribution::class
                                ) {
                                    PileContributionItem(
                                        pileName = item.pileName,
                                        pileColor = item.pileColor,
                                        amount = formatCurrency(
                                            item.amount,
                                            item.currency
                                        ),
                                        timestamp = item.timestamp,
                                        movement = item.movement,
                                        source = item.source,
                                        modifier = Modifier
                                            .animateItem()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (state.showDeleteConfirmation) {
            if (transactionPagingItems.itemCount == 0) {
                ConfirmationDialog(
                    title = pluralStringResource(
                        Res.plurals.delete_folders_confirmation_title,
                        Int.One
                    ),
                    content = stringResource(Res.string.action_irreversible_message),
                    onConfirm = actions::onDeleteFolderOnlyClick,
                    onDismiss = actions::onDeleteDismiss
                )
            } else {
                MultiActionConfirmationDialog(
                    title = pluralStringResource(
                        Res.plurals.delete_folders_confirmation_title,
                        Int.One
                    ),
                    text = stringResource(Res.string.action_irreversible_message),
                    primaryActionLabelRes = Res.string.delete_folder,
                    additionalNote = stringResource(Res.string.delete_folder_confirmation_note),
                    onPrimaryActionClick = actions::onDeleteFolderOnlyClick,
                    secondaryActionLabelRes = Res.string.delete_folder_and_transactions,
                    onSecondaryActionClick = actions::onDeleteFolderAndTransactionsClick,
                    onDismiss = actions::onDeleteDismiss
                )
            }
        }
    }

    if (state.showMultiSelectionOptions) {
        FolderTransactionsOptionsSheet(
            onDismiss = actions::onMultiSelectionOptionDismiss,
            onOptionClick = actions::onMultiSelectionOptionClick
        )
    }

    if (state.showDeleteTransactionsConfirmation) {
        ConfirmationDialog(
            title = pluralStringResource(
                Res.plurals.delete_transactions_confirmation_title,
                state.selectedTransactionIds.size
            ),
            content = stringResource(Res.string.action_irreversible_message),
            onConfirm = actions::onDeleteTransactionsConfirm,
            onDismiss = actions::onDeleteTransactionsDismiss
        )
    }

    if (state.showRemoveTransactionsConfirmation) {
        ConfirmationDialog(
            title = pluralStringResource(
                Res.plurals.remove_transactions_from_folder_confirmation_title,
                state.selectedTransactionIds.size
            ),
            content = stringResource(Res.string.action_irreversible_message),
            onConfirm = actions::onRemoveTransactionsFromFolderConfirm,
            onDismiss = actions::onRemoveTransactionsFromFolderDismiss
        )
    }
}

@Composable
private fun FolderDetails(
    createdTimestamp: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(horizontal = MaterialTheme.spacing.medium),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)
    ) {
        FolderCreatedDate(date = createdTimestamp)

        HorizontalDivider()
    }
}

@Composable
private fun FolderCreatedDate(
    date: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = stringResource(Res.string.created),
                style = MaterialTheme.typography.labelSmall
            )
            Text(
                text = date,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        SpacerSmall()
        Icon(
            imageVector = vectorResource(Res.drawable.ic_outlined_calendar_clock),
            contentDescription = stringResource(Res.string.cd_folder_created_date)
        )
    }
}

@Composable
private fun TransactionInFolderItem(
    note: String,
    amount: String,
    timestamp: LocalDateTime,
    type: FundMovement,
    tag: TagIndicator?,
    excluded: Boolean,
    multiSelectionActive: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onSelectionChange: () -> Unit,
    onLongPress: () -> Unit,
    onRemoveFromFolderClick: () -> Unit,
    onRevealed: () -> Unit,
    showSwipePreview: Boolean,
    modifier: Modifier = Modifier,
    hapticFeedback: HapticFeedback = LocalHapticFeedback.current,
) {
    var isRevealed by remember { mutableStateOf(false) }
    LaunchedEffect(multiSelectionActive) {
        if (multiSelectionActive) {
            isRevealed = false
        }
    }
    SwipeActionsContainer(
        isRevealed = isRevealed,
        onRevealedChange = { revealed ->
            isRevealed = revealed
            if (revealed) {
                onRevealed()
            }
        },
        actions = {
            OarPlainTooltip(
                tooltipText = stringResource(Res.string.cd_remove_from_folder)
            ) {
                IconButton(
                    onClick = {
                        isRevealed = false
                        onRemoveFromFolderClick()
                    }
                ) {
                    Icon(
                        imageVector = vectorResource(Res.drawable.ic_outlined_folder_export),
                        contentDescription = stringResource(Res.string.cd_remove_from_folder)
                    )
                }
            }
        },
        animatePreview = showSwipePreview,
        gesturesEnabled = !multiSelectionActive
    ) {
        TransactionListItem(
            onClick = if (multiSelectionActive) onSelectionChange else onClick,
            onLongClick = {
                hapticFeedback
                    .performHapticFeedback(HapticFeedbackType.LongPress)
                onLongPress()
            },
            onLongClickLabel = stringResource(Res.string.cd_toggle_selection),
            note = note,
            amount = amount,
            timestamp = timestamp,
            movement = type,
            selected = selected,
            tag = tag,
            excluded = excluded,
            modifier = modifier
        )
    }
}

@Composable
private fun FolderTransactionsOptionsSheet(
    onDismiss: () -> Unit,
    onOptionClick: (FolderTransactionsMultiSelectionOption) -> Unit,
    modifier: Modifier = Modifier
) {
    ItemListSheet(
        onDismiss = onDismiss,
        items = FolderTransactionsMultiSelectionOption.entries,
        key = { it.name },
        contentType = { FolderTransactionsMultiSelectionOption::class },
        modifier = modifier
    ) { option ->
        OptionListItem(
            iconRes = option.iconRes,
            label = stringResource(option.labelRes),
            onClick = { onOptionClick(option) },
            onClickLabel = null,
            modifier = Modifier
                .fillParentMaxWidth()
                .animateItem()
        )
    }
}

@PreviewLightDark
@Composable
private fun PreviewFolderDetailsScreen() {
    val transactionPagingItems = flowOf(
        PagingData.from(
            listOf(
                DateSeparatedTransactionEntryUiModel.CycleSeparator(
                    CycleIndicator(1L, "August 2023")
                ),
                DateSeparatedTransactionEntryUiModel.DateSeparatedTransactionItem(
                    id = 1L,
                    note = "Sample Transaction",
                    amount = 100.0,
                    currency = Currency("INR"),
                    timestamp = DateUtil.now(),
                    type = FundMovement.OUT,
                    excluded = false,
                    cycle = CycleIndicator(1L, "August 2023"),
                    tag = null,
                    folder = null,
                    scheduleId = null
                )
            )
        )
    ).collectAsLazyPagingItems()

    OarTheme {
        FolderDetailsScreen(
            snackbarController = rememberSnackbarController(),
            state = FolderDetailsState(
                folderName = "Sample Folder",
                createdTimestamp = DateUtil.now()
            ),
            transactionPagingItems = transactionPagingItems,
            actions = object : FolderDetailsActions {
                override fun onCycleSelect(id: Long) {}
                override fun onArchiveClick() {}
                override fun onUnarchiveClick() {}
                override fun onDeleteClick() {}
                override fun onDeleteDismiss() {}
                override fun onDeleteFolderOnlyClick() {}
                override fun onDeleteFolderAndTransactionsClick() {}
                override fun onTransactionSwipeActionRevealed() {}
                override fun onRemoveTransactionFromFolderClick(id: Long) {}
                override fun onTransactionLongPress(id: Long) {}
                override fun onTransactionSelectionChange(id: Long) {}
                override fun onMultiSelectionModeDismiss() {}
                override fun onMultiSelectionOptionDismiss() {}
                override fun onMultiSelectionOptionsClick() {}
                override fun onMultiSelectionOptionClick(option: FolderTransactionsMultiSelectionOption) {}
                override fun onDeleteTransactionsDismiss() {}
                override fun onDeleteTransactionsConfirm() {}
                override fun onRemoveTransactionsFromFolderDismiss() {}
                override fun onRemoveTransactionsFromFolderConfirm() {}
            },
            navigateToEditFolder = {},
            navigateToAddEditTransaction = {},
            navigateUp = {}
        )
    }
}
