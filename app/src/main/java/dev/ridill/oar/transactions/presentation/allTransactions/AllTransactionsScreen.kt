package dev.ridill.oar.transactions.presentation.allTransactions

import dev.ridill.oar.core.ui.components.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AppBarWithSearch
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarState
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import dev.ridill.oar.shared.resources.ic_rounded_chevron_arrow_up
import dev.ridill.oar.shared.resources.ic_rounded_close
import dev.ridill.oar.shared.resources.ic_rounded_filter
import dev.ridill.oar.shared.resources.ic_rounded_more_vert
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.action_irreversible_message
import dev.ridill.oar.shared.resources.all_transaction_search_placeholder
import dev.ridill.oar.shared.resources.all_transactions_list_empty_message
import dev.ridill.oar.shared.resources.cd_clear_search_query
import dev.ridill.oar.shared.resources.cd_clear_transaction_selection
import dev.ridill.oar.shared.resources.cd_filter_options
import dev.ridill.oar.shared.resources.cd_more_options
import dev.ridill.oar.shared.resources.cd_scroll_to_top
import dev.ridill.oar.shared.resources.cd_see_cycle_aggregate
import dev.ridill.oar.shared.resources.cd_toggle_selection
import dev.ridill.oar.shared.resources.clear
import dev.ridill.oar.shared.resources.clear_all
import dev.ridill.oar.shared.resources.count_selected
import dev.ridill.oar.shared.resources.delete_transactions_confirmation_title
import dev.ridill.oar.shared.resources.filter
import dev.ridill.oar.shared.resources.filter_section_more
import dev.ridill.oar.shared.resources.filter_section_tags
import dev.ridill.oar.shared.resources.filter_section_transaction_type
import dev.ridill.oar.shared.resources.show_excluded_transactions
import dev.ridill.oar.shared.resources.transaction_aggregation_confirmation_message
import dev.ridill.oar.shared.resources.transaction_aggregation_confirmation_title
import org.jetbrains.compose.resources.StringResource
import dev.ridill.oar.aggregations.presentation.AmountAggregatesList
import dev.ridill.oar.core.domain.model.UiText
import dev.ridill.oar.core.domain.util.DatePattern
import dev.ridill.oar.core.ui.components.BackArrowButton
import dev.ridill.oar.core.ui.components.ConfirmationDialog
import dev.ridill.oar.core.ui.components.CreateFloatingActionMenu
import dev.ridill.oar.core.ui.components.CreateOption
import dev.ridill.oar.core.ui.components.DisplaySmallText
import dev.ridill.oar.core.ui.components.FadedVisibility
import dev.ridill.oar.core.ui.components.ItemListSheet
import dev.ridill.oar.core.ui.components.ListLabel
import dev.ridill.oar.core.ui.components.ListSeparator
import dev.ridill.oar.core.ui.components.OarModalBottomSheet
import dev.ridill.oar.core.ui.components.OarScaffold
import dev.ridill.oar.core.ui.components.OptionListItem
import dev.ridill.oar.core.ui.components.SnackbarController
import dev.ridill.oar.core.ui.components.listEmptyIndicator
import dev.ridill.oar.core.ui.components.slideInHorizontallyWithFadeIn
import dev.ridill.oar.core.ui.components.slideInVerticallyWithFadeIn
import dev.ridill.oar.core.ui.components.slideOutHorizontallyWithFadeOut
import dev.ridill.oar.core.ui.components.slideOutVerticallyWithFadeOut
import dev.ridill.oar.core.ui.resources.pileColor
import dev.ridill.oar.core.ui.theme.PaddingScrollEnd
import dev.ridill.oar.core.ui.theme.spacing
import dev.ridill.oar.core.ui.util.asString
import dev.ridill.oar.core.ui.util.format
import dev.ridill.oar.core.ui.util.formatCurrency
import dev.ridill.oar.core.ui.util.isEmpty
import dev.ridill.oar.moneyPiles.presentation.components.PileContributionItem
import dev.ridill.oar.settings.presentation.components.SwitchPreference
import dev.ridill.oar.tags.presentation.tagSelection.TagSelectionField
import dev.ridill.oar.transactions.domain.model.DateSeparatedTransactionEntryUiModel
import dev.ridill.oar.transactions.domain.model.TransactionEntryUiModel
import dev.ridill.oar.transactions.presentation.components.TransactionListItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.vectorResource

@Composable
internal fun AllTransactionsScreen(
    snackbarController: SnackbarController,
    transactionsLazyPagingItems: LazyPagingItems<DateSeparatedTransactionEntryUiModel>,
    searchQueryState: TextFieldState,
    searchResultsLazyPagingItems: LazyPagingItems<TransactionEntryUiModel>,
    state: AllTransactionsState,
    actions: AllTransactionsActions,
    navigateToAddEditTransaction: (Long?) -> Unit,
    navigateToCreateSchedule: () -> Unit,
    navigateToCreateFolder: () -> Unit,
    navigateToPileDetails: (Long) -> Unit,
    navigateUp: () -> Unit
) {
    val hapticFeedback = LocalHapticFeedback.current
    val areTransactionsEmpty by remember {
        derivedStateOf { transactionsLazyPagingItems.isEmpty() }
    }

    BackHandler(
        enabled = state.transactionMultiSelectionModeActive,
        onBack = actions::onDismissMultiSelectionMode
    )

    val searchBarState = rememberSearchBarState()
    LaunchedEffect(searchBarState) {
        snapshotFlow { searchBarState.currentValue }
            .collect {
                actions.onSearchBarValueChange(it)
            }
    }

    val coroutineScope = rememberCoroutineScope()
    var listScrollJob: Job? = remember { null }
    val transactionListState = rememberLazyListState()
    val showScrollUpButton by remember {
        derivedStateOf { transactionListState.firstVisibleItemIndex >= 5 }
    }

    OarScaffold(
        snackbarController = snackbarController,
        topBar = {
            AllTransactionsTopAppBar(
                placeholder = state.searchBarPlaceholder,
                searchBarState = searchBarState,
                searchQueryState = searchQueryState,
                onClearSearchQuery = actions::onClearSearchQuery,
                searchResults = searchResultsLazyPagingItems,
                onFilterOptionsClick = actions::onFilterOptionsClick,
                multiSelectionModeActive = state.transactionMultiSelectionModeActive,
                selectionCount = state.selectedTransactionIds.size,
                onDismissMultiSelectionMode = actions::onDismissMultiSelectionMode,
                onMultiSelectionOptionsClick = actions::onMultiSelectionOptionsClick,
                onSearchItemClick = { navigateToAddEditTransaction(it) },
                onPileClick = navigateToPileDetails,
                navigateUp = navigateUp,
            )
        },
        floatingActionButton = {
            CreateFloatingActionMenu(
                onOptionClick = { option ->
                    when (option) {
                        CreateOption.CREATE_TRANSACTION -> {
                            navigateToAddEditTransaction(null)
                        }

                        CreateOption.CREATE_SCHEDULE -> {
                            navigateToCreateSchedule()
                        }

                        CreateOption.CREATE_FOLDER -> {
                            navigateToCreateFolder()
                        }
                    }
                }
            )
        },
        bottomBar = {
            AnimatedVisibility(
                visible = state.showAggregates,
                enter = slideInVertically { it },
                exit = slideOutVertically { it }
            ) {
                AmountAggregatesList(
                    aggregatesList = state.aggregatesList,
                    modifier = Modifier
                )
            }
        }
    ) { paddingValues ->
        val localLayoutDirection = LocalLayoutDirection.current
        Column(
            modifier = Modifier
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    start = paddingValues.calculateStartPadding(localLayoutDirection),
                    end = paddingValues.calculateEndPadding(localLayoutDirection)
                )
        ) {
            TransactionListLabel(
                listLabel = state.transactionListLabel,
                modifier = Modifier
                    .padding(top = MaterialTheme.spacing.medium)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                LazyColumn(
                    state = transactionListState,
                    modifier = Modifier
                        .matchParentSize(),
                    contentPadding = PaddingValues(
                        top = MaterialTheme.spacing.medium,
                        bottom = paddingValues.calculateBottomPadding() + PaddingScrollEnd
                    )
                ) {
                    listEmptyIndicator(
                        isListEmpty = areTransactionsEmpty,
                        messageRes = Res.string.all_transactions_list_empty_message
                    )

                    repeat(transactionsLazyPagingItems.itemCount) { index ->
                        transactionsLazyPagingItems[index]?.let { item ->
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
                                                    onClick = { actions.onCycleHeaderClick(item.cycle.id) },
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
                                        TransactionListItem(
                                            onClick = {
                                                if (state.transactionMultiSelectionModeActive) actions
                                                    .onTransactionSelectionChange(item.id)
                                                else navigateToAddEditTransaction(item.id)
                                            },
                                            onLongClick = {
                                                hapticFeedback
                                                    .performHapticFeedback(HapticFeedbackType.LongPress)
                                                actions.onTransactionLongPress(item.id)
                                            },
                                            onLongClickLabel = stringResource(Res.string.cd_toggle_selection),
                                            note = item.note,
                                            amount = formatCurrency(
                                                item.amount,
                                                item.currency
                                            ),
                                            timestamp = item.timestamp,
                                            movement = item.type,
                                            tag = item.tag,
                                            folder = item.folder,
                                            excluded = item.excluded,
                                            selected = selected,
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
                                            onClick = { navigateToPileDetails(item.pileId) },
                                            pileName = item.pileName,
                                            pileColor = item.pileColor,
                                            amount = formatCurrency(
                                                item.amount,
                                                item.currency
                                            ),
                                            enabled = !state.transactionMultiSelectionModeActive,
                                            timestamp = item.timestamp,
                                            movement = item.movement,
                                            excluded = item.excluded,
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

                FadedVisibility(
                    showScrollUpButton,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = paddingValues.calculateBottomPadding() + MaterialTheme.spacing.medium)
                ) {
                    SmallFloatingActionButton(
                        onClick = {
                            listScrollJob?.cancel()
                            listScrollJob =
                                if (transactionListState.isScrollInProgress) coroutineScope.launch {
                                    transactionListState.scrollToItem(0)
                                } else coroutineScope.launch {
                                    transactionListState.animateScrollToItem(0)
                                }
                        },
                        shape = CircleShape
                    ) {
                        Icon(
                            imageVector = vectorResource(Res.drawable.ic_rounded_chevron_arrow_up),
                            contentDescription = stringResource(Res.string.cd_scroll_to_top),
                        )
                    }
                }
            }
        }
    }

    if (state.showDeleteTransactionConfirmation) {
        ConfirmationDialog(
            title = pluralStringResource(
                Res.plurals.delete_transactions_confirmation_title,
                state.selectedTransactionIds.size
            ),
            content = stringResource(Res.string.action_irreversible_message),
            onConfirm = actions::onDeleteTransactionConfirm,
            onDismiss = actions::onDeleteTransactionDismiss
        )
    }

    if (state.showAggregationConfirmation) {
        ConfirmationDialog(
            titleRes = Res.string.transaction_aggregation_confirmation_title,
            contentRes = Res.string.transaction_aggregation_confirmation_message,
            onConfirm = actions::onAggregationConfirm,
            onDismiss = actions::onAggregationDismiss
        )
    }

    if (state.showMultiSelectionOptions) {
        MultiSelectionOptionsSheet(
            onDismiss = actions::onMultiSelectionOptionsDismiss,
            onOptionClick = actions::onMultiSelectionOptionSelect
        )
    }

    if (state.showFilterOptions) {
        FilterOptionsSheet(
            onDismissRequest = actions::onFilterOptionsDismiss,
            onClearAllFiltersClick = actions::onClearAllFiltersClick,
            selectedTypeFilter = state.selectedTransactionTypeFilter,
            onTypeFilterSelect = actions::onTypeFilterSelect,
            showExcluded = state.showExcludedTransactions,
            onShowExcludedToggle = actions::onShowExcludedToggle,
            selectedTagFilterIds = state.selectedTagFilterIds,
            onTagFilterIdsChange = actions::onTagFilterIdsChange,
        )
    }
}

@Composable
private fun AllTransactionsTopAppBar(
    placeholder: UiText,
    searchBarState: SearchBarState,
    searchQueryState: TextFieldState,
    onClearSearchQuery: () -> Unit,
    searchResults: LazyPagingItems<TransactionEntryUiModel>,
    onFilterOptionsClick: () -> Unit,
    multiSelectionModeActive: Boolean,
    selectionCount: Int,
    onDismissMultiSelectionMode: () -> Unit,
    onMultiSelectionOptionsClick: () -> Unit,
    onSearchItemClick: (Long) -> Unit,
    onPileClick: (Long) -> Unit,
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isQueryNotEmpty by remember {
        derivedStateOf { searchQueryState.text.isNotEmpty() }
    }
    val coroutineScope = rememberCoroutineScope()
    val inputField = @Composable {
        SearchBarDefaults.InputField(
            textFieldState = searchQueryState,
            searchBarState = searchBarState,
            onSearch = {
                coroutineScope.launch { searchBarState.animateToCollapsed() }
            },
            placeholder = {
                if (searchBarState.currentValue == SearchBarValue.Expanded) {
                    Text(
                        text = stringResource(Res.string.all_transaction_search_placeholder),
                        modifier = Modifier
                            .clearAndSetSemantics {}
                    )
                } else {
                    AnimatedContent(
                        targetState = placeholder.asString(),
                        label = "SearchBarPlaceholder",
                        transitionSpec = {
                            slideInVerticallyWithFadeIn(
                                initialOffsetY = { it / 5 }
                            ) togetherWith slideOutVerticallyWithFadeOut(
                                targetOffsetY = { it / 5 }
                            )
                        },
                    ) { text ->
                        Text(
                            text = text,
                            modifier = Modifier
                                .clearAndSetSemantics {}
                        )
                    }
                }
            },
            trailingIcon = if (isQueryNotEmpty) {
                {
                    IconButton(onClick = onClearSearchQuery) {
                        Icon(
                            imageVector = vectorResource(Res.drawable.ic_rounded_close),
                            contentDescription = stringResource(Res.string.cd_clear_search_query)
                        )
                    }
                }
            } else null,
            leadingIcon = if (searchBarState.currentValue == SearchBarValue.Expanded) {
                {
                    BackArrowButton(
                        onClick = { coroutineScope.launch { searchBarState.animateToCollapsed() } }
                    )
                }
            } else null
        )
    }
    AnimatedContent(
        targetState = multiSelectionModeActive,
        modifier = modifier,
    ) { active ->
        if (active) {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            Res.string.count_selected,
                            selectionCount
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onDismissMultiSelectionMode) {
                        Icon(
                            imageVector = vectorResource(Res.drawable.ic_rounded_close),
                            contentDescription = stringResource(Res.string.cd_clear_transaction_selection)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onMultiSelectionOptionsClick) {
                        Icon(
                            imageVector = vectorResource(Res.drawable.ic_rounded_more_vert),
                            contentDescription = stringResource(Res.string.cd_more_options)
                        )
                    }
                }
            )
        } else {
            AppBarWithSearch(
                state = searchBarState,
                inputField = inputField,
                navigationIcon = {
                    BackArrowButton(
                        onClick = navigateUp,
                    )
                },
                actions = {
                    IconButton(onClick = onFilterOptionsClick) {
                        Icon(
                            imageVector = vectorResource(Res.drawable.ic_rounded_filter),
                            contentDescription = stringResource(resource = Res.string.cd_filter_options)
                        )
                    }
                }
            )

            ExpandedFullScreenSearchBar(
                state = searchBarState,
                inputField = inputField,
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(
                        top = MaterialTheme.spacing.medium,
                        bottom = PaddingScrollEnd
                    )
                ) {
                    items(
                        count = searchResults.itemCount,
                        key = searchResults.itemKey { it.id },
                        contentType = searchResults.itemContentType {
                            when (it) {
                                is TransactionEntryUiModel.TransactionItem -> TransactionEntryUiModel.TransactionItem::class
                                is TransactionEntryUiModel.PileContribution -> TransactionEntryUiModel.PileContribution::class
                            }
                        }
                    ) { index ->
                        searchResults[index]?.let { item ->
                            when (item) {
                                is TransactionEntryUiModel.TransactionItem -> {
                                    TransactionListItem(
                                        note = item.note,
                                        amount = formatCurrency(
                                            item.amount,
                                            item.currency
                                        ),
                                        timestamp = item.timestamp,
                                        leadingContentLine1 = item.timestamp.format(DatePattern.DayOfMonthOrdinal),
                                        leadingContentLine2 = item.timestamp.format(DatePattern.MonthShort),
                                        movement = item.type,
                                        tag = item.tag,
                                        folder = item.folder,
                                        colors = ListItemDefaults.colors(
                                            containerColor = SearchBarDefaults.colors().containerColor
                                        ),
                                        elevation = ListItemDefaults.elevation(
                                            elevation = SearchBarDefaults.TonalElevation
                                        ),
                                        onClick = { onSearchItemClick(item.id) },
                                        modifier = Modifier
                                            .animateItem()
                                    )
                                }

                                is TransactionEntryUiModel.PileContribution -> {
                                    PileContributionItem(
                                        onClick = { onPileClick(item.pileId) },
                                        pileName = item.pileName,
                                        pileColor = item.pileColor,
                                        amount = formatCurrency(
                                            item.amount,
                                            item.currency
                                        ),
                                        timestamp = item.timestamp,
                                        leadingContentLine1 = item.timestamp.format(DatePattern.DayOfMonthOrdinal),
                                        leadingContentLine2 = item.timestamp.format(DatePattern.MonthShort),
                                        movement = item.movement,
                                        colors = ListItemDefaults.colors(
                                            containerColor = SearchBarDefaults.colors().containerColor
                                        ),
                                        excluded = item.excluded,
                                        source = item.source,
                                        elevation = ListItemDefaults.elevation(
                                            elevation = SearchBarDefaults.TonalElevation
                                        ),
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
    }
}

@Composable
private fun TransactionListLabel(
    listLabel: UiText,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = Modifier
            .then(modifier)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        ) {
            Crossfade(
                targetState = listLabel,
                label = "ListLabel",
                modifier = Modifier
                    .padding(horizontal = MaterialTheme.spacing.medium)
            ) { label ->
                Text(
                    text = label.asString(),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            HorizontalDivider()
        }
    }
}

@Composable
private fun MultiSelectionOptionsSheet(
    onDismiss: () -> Unit,
    onOptionClick: (AllTransactionsMultiSelectionOption) -> Unit,
    modifier: Modifier = Modifier
) {
    ItemListSheet(
        onDismiss = onDismiss,
        items = AllTransactionsMultiSelectionOption.entries,
        key = { it.name },
        contentType = { AllTransactionsMultiSelectionOption::class },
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

@Composable
private fun FilterOptionsSheet(
    onDismissRequest: () -> Unit,
    onClearAllFiltersClick: () -> Unit,
    selectedTypeFilter: TransactionTypeFilter,
    onTypeFilterSelect: (TransactionTypeFilter) -> Unit,
    selectedTagFilterIds: Set<Long>,
    onTagFilterIdsChange: (Set<Long>) -> Unit,
    showExcluded: Boolean,
    onShowExcludedToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    OarModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    top = MaterialTheme.spacing.medium,
                    bottom = PaddingScrollEnd
                ),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MaterialTheme.spacing.medium)
            ) {
                DisplaySmallText(stringResource(Res.string.filter))
                TextButton(
                    onClick = onClearAllFiltersClick
                ) {
                    Text(
                        text = stringResource(Res.string.clear_all),
                        textDecoration = TextDecoration.Underline
                    )
                }
            }

            TypeFilterSection(
                selectedTypeFilter = selectedTypeFilter,
                onTypeFilterSelect = onTypeFilterSelect
            )

            FilterSectionTitle(
                resId = Res.string.filter_section_tags,
                showClearOption = selectedTagFilterIds.isNotEmpty(),
                onClearClick = { onTagFilterIdsChange(emptySet()) }
            )

            TagSelectionField(
                selectedIds = selectedTagFilterIds,
                onSelectedIdsChange = onTagFilterIdsChange,
                modifier = Modifier
                    .padding(horizontal = MaterialTheme.spacing.medium)
            )

            FilterSectionTitle(resId = Res.string.filter_section_more)
            SwitchPreference(
                titleRes = Res.string.show_excluded_transactions,
                value = showExcluded,
                onValueChange = onShowExcludedToggle
            )
        }
    }
}

@Composable
private fun FilterSectionTitle(
    resId: StringResource,
    modifier: Modifier = Modifier,
    showClearOption: Boolean = false,
    onClearClick: () -> Unit = {},
) {
    Column(
        modifier = modifier
            .padding(horizontal = MaterialTheme.spacing.medium)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = ButtonDefaults.MinHeight * 1.2f)
        ) {
            ListLabel(stringResource(resId))
            AnimatedVisibility(
                visible = showClearOption,
                enter = slideInHorizontallyWithFadeIn(),
                exit = slideOutHorizontallyWithFadeOut()
            ) {
                TextButton(onClick = onClearClick) {
                    Text(
                        text = stringResource(Res.string.clear),
                        textDecoration = TextDecoration.Underline
                    )
                }
            }
        }
        HorizontalDivider(
            modifier = Modifier
                .padding(vertical = MaterialTheme.spacing.small)
        )
    }
}

@Composable
private fun TypeFilterSection(
    selectedTypeFilter: TransactionTypeFilter,
    onTypeFilterSelect: (TransactionTypeFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    FilterSectionTitle(Res.string.filter_section_transaction_type)
    val filterEntries = remember { TransactionTypeFilter.entries }
    val filterEntriesSize = remember(filterEntries) { filterEntries.size }
    SingleChoiceSegmentedButtonRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = MaterialTheme.spacing.medium)
    ) {
        filterEntries.forEachIndexed { index, filter ->
            SegmentedButton(
                selected = filter == selectedTypeFilter,
                onClick = { onTypeFilterSelect(filter) },
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = filterEntriesSize
                ),
                label = { Text(stringResource(filter.labelRes)) }
            )
        }
    }
}

