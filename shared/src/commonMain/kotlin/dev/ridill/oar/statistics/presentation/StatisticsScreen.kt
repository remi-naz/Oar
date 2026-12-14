package dev.ridill.oar.statistics.presentation

import dev.ridill.oar.core.ui.components.BackHandler
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import dev.ridill.oar.shared.resources.ic_rounded_arrow_down
import dev.ridill.oar.shared.resources.ic_rounded_check
import dev.ridill.oar.shared.resources.ic_rounded_close
import dev.ridill.oar.shared.resources.ic_rounded_more_vert
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.action_cancel
import dev.ridill.oar.shared.resources.action_done
import dev.ridill.oar.shared.resources.cd_more_options
import dev.ridill.oar.shared.resources.destination_budget_cycle_selection
import dev.ridill.oar.shared.resources.destination_statistics
import dev.ridill.oar.shared.resources.hide_excluded_transactions
import dev.ridill.oar.shared.resources.show_excluded_transactions
import dev.ridill.oar.shared.resources.statistics_reorder_cards
import dev.ridill.oar.budgetCycles.domain.model.BudgetCycleEntry
import dev.ridill.oar.budgetCycles.presentation.currencyUpdate.CurrencySelectionButton
import dev.ridill.oar.core.domain.model.ChartSlice
import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.util.DateUtil
import dev.ridill.oar.core.domain.util.withDayOfMonth
import dev.ridill.oar.core.ui.components.BackArrowButton
import dev.ridill.oar.core.ui.components.OarScaffold
import dev.ridill.oar.core.ui.components.SnackbarController
import dev.ridill.oar.core.ui.components.rememberSnackbarController
import dev.ridill.oar.core.ui.theme.OarTheme
import dev.ridill.oar.core.ui.theme.PaddingScrollEnd
import dev.ridill.oar.core.ui.theme.SelectableColorsList
import dev.ridill.oar.core.ui.theme.spacing
import dev.ridill.oar.core.ui.util.PaddingSide
import dev.ridill.oar.core.ui.util.exclude
import dev.ridill.oar.core.ui.util.formatDateRange
import dev.ridill.oar.statistics.domain.model.CycleSummary
import dev.ridill.oar.statistics.domain.model.StatisticsCard
import dev.ridill.oar.statistics.domain.model.StatisticsCardConfig
import dev.ridill.oar.statistics.presentation.components.CardReorderHeader
import dev.ridill.oar.statistics.presentation.components.CycleSummaryCard
import dev.ridill.oar.statistics.presentation.components.StatTileGrid
import dev.ridill.oar.statistics.presentation.components.StatisticsEmptyState
import dev.ridill.oar.statistics.presentation.components.TagDonutChart
import dev.ridill.oar.statistics.presentation.components.rememberGridDragState
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import org.jetbrains.compose.resources.vectorResource

@Composable
fun StatisticsScreen(
    snackbarController: SnackbarController,
    state: StatisticsState,
    actions: StatisticsActions,
    navigateUp: () -> Unit,
    navigateToCycleSelection: () -> Unit,
    navigateToAddEditTransaction: () -> Unit
) {
    val cycle = state.selectedCycle
    val topAppBarScrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val gridState = rememberLazyGridState()
    val currentState by rememberUpdatedState(state)
    val dragState = rememberGridDragState(
        gridState = gridState,
        isDraggable = { key -> key is String && key in CardKeys },
        onSwap = { fromKey, toKey ->
            val layout = currentState.cardLayout
            val fromIndex = layout.indexOfFirst { it.card.name == fromKey }
            val toIndex = layout.indexOfFirst { it.card.name == toKey }
            if (fromIndex >= 0 && toIndex >= 0) actions.onCardMove(fromIndex, toIndex)
        }
    )

    BackHandler(enabled = state.isReordering, onBack = actions::onReorderCancel)
    LaunchedEffect(state.isReordering) {
        if (!state.isReordering) dragState.onDragEnd()
    }

    OarScaffold(
        snackbarController = snackbarController,
        isLoading = cycle == null,
        modifier = Modifier
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
        topBar = {
            MediumFlexibleTopAppBar(
                title = { Text(stringResource(Res.string.destination_statistics)) },
                navigationIcon = {
                    if (state.isReordering) {
                        IconButton(onClick = actions::onReorderCancel) {
                            Icon(
                                imageVector = vectorResource(Res.drawable.ic_rounded_close),
                                contentDescription = stringResource(Res.string.action_cancel)
                            )
                        }
                    } else {
                        BackArrowButton(onClick = navigateUp)
                    }
                },
                actions = {
                    if (state.isReordering) {
                        IconButton(onClick = actions::onReorderDone) {
                            Icon(
                                imageVector = vectorResource(Res.drawable.ic_rounded_check),
                                contentDescription = stringResource(Res.string.action_done)
                            )
                        }
                    } else {
                        CurrencySelectionButton(
                            currency = state.currency,
                            onCurrencySelect = actions::onCurrencySelect
                        )
                        var menuExpanded by remember { mutableStateOf(false) }
                        Box {
                            IconButton(onClick = { menuExpanded = true }) {
                                Icon(
                                    imageVector = vectorResource(Res.drawable.ic_rounded_more_vert),
                                    contentDescription = stringResource(Res.string.cd_more_options)
                                )
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            stringResource(
                                                if (state.showExcluded) Res.string.hide_excluded_transactions
                                                else Res.string.show_excluded_transactions
                                            )
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        actions.onExcludedToggle()
                                    }
                                )
                                if (!state.isEmpty) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(Res.string.statistics_reorder_cards)) },
                                        onClick = {
                                            menuExpanded = false
                                            actions.onReorderStart()
                                        }
                                    )
                                }
                            }
                        }
                    }
                },
                scrollBehavior = topAppBarScrollBehavior
            )
        }
    ) { paddingValues ->
        if (cycle == null) return@OarScaffold
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues.exclude(PaddingSide.BOTTOM))
        ) {
            // Layout concerns follow the window, never the saved preferences, so a backup
            // restored on another device still looks right
            val columns = when {
                maxWidth >= ExpandedWidth -> 3
                maxWidth >= MediumWidth -> 2
                else -> 1
            }
            val visibleCards = state.cardLayout.filter { config ->
                (state.isReordering || config.isVisible) && state.hasContentFor(config.card)
            }

            LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Fixed(columns),
                contentPadding = PaddingValues(
                    start = MaterialTheme.spacing.medium,
                    end = MaterialTheme.spacing.medium,
                    top = MaterialTheme.spacing.small,
                    bottom = PaddingScrollEnd
                ),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
                modifier = Modifier.fillMaxSize()
            ) {
                item(
                    key = "CycleSelector",
                    span = { GridItemSpan(maxLineSpan) },
                    contentType = "CycleSelector",
                ) {
                    Row(
                        modifier = Modifier
                            .padding(vertical = MaterialTheme.spacing.extraSmall)
                            .animateItem()
                    ) {
                        AssistChip(
                            onClick = navigateToCycleSelection,
                            label = { Text(formatDateRange(cycle.startDate, cycle.endDate)) },
                            trailingIcon = {
                                Icon(
                                    imageVector = vectorResource(Res.drawable.ic_rounded_arrow_down),
                                    contentDescription = stringResource(Res.string.destination_budget_cycle_selection)
                                )
                            }
                        )
                    }
                }

                if (state.isEmpty) {
                    item(
                        key = "EmptyState",
                        span = { GridItemSpan(maxLineSpan) },
                        contentType = "EmptyState"
                    ) {
                        StatisticsEmptyState(
                            onAddTransactionClick = navigateToAddEditTransaction,
                            onChooseCycleClick = navigateToCycleSelection,
                            modifier = Modifier
                                .height(maxHeight * EmptyStateHeightFraction)
                                .animateItem()
                        )
                    }
                } else {
                    items(
                        items = visibleCards,
                        key = { it.card.name },
                        span = { config ->
                            // Compact cards share a row on wide screens; on a phone there is
                            // only one column, so every card spans it
                            GridItemSpan(
                                if (config.isCompact && config.card.supportsCompact) 1
                                else maxLineSpan
                            )
                        },
                        contentType = { it.card }
                    ) { config ->
                        val card = config.card
                        val isDragging = dragState.isDragged(card.name)
                        Column(
                            modifier = Modifier
                                // The dragged card follows the finger, so it must not also
                                // animate its own placement
                                .then(
                                    if (isDragging) Modifier.zIndex(1f)
                                    else Modifier.animateItem()
                                )
                                .graphicsLayer {
                                    val translation = dragState.translationFor(card.name)
                                    translationX = translation.x
                                    translationY = translation.y
                                }
                        ) {
                            if (state.isReordering) {
                                CardReorderHeader(
                                    card = card,
                                    isVisible = config.isVisible,
                                    isCompact = config.isCompact,
                                    showCompactToggle = columns > 1,
                                    onVisibilityToggle = { actions.onCardVisibilityToggle(card) },
                                    onCompactToggle = { actions.onCardCompactToggle(card) },
                                    dragHandleModifier = Modifier.pointerInput(card, dragState) {
                                        detectDragGestures(
                                            onDragStart = { dragState.onDragStart(card.name) },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                dragState.onDrag(dragAmount)
                                            },
                                            onDragEnd = dragState::onDragEnd,
                                            onDragCancel = dragState::onDragEnd
                                        )
                                    }
                                )
                            }
                            Box(
                                modifier = Modifier.alpha(
                                    if (config.isVisible) 1f else HiddenCardAlpha
                                )
                            ) {
                                StatisticsCardContent(card = card, state = state)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatisticsCardContent(
    card: StatisticsCard,
    state: StatisticsState,
    modifier: Modifier = Modifier
) {
    val summary = state.summary ?: return
    when (card) {
        StatisticsCard.SUMMARY -> CycleSummaryCard(
            net = summary.aggregate,
            budget = summary.budget,
            usageFraction = summary.usageFraction,
            elapsedDays = summary.elapsedDays,
            totalDays = summary.totalDays,
            spent = summary.spent,
            received = summary.received,
            baseCurrency = summary.currency,
            currency = state.currency,
            modifier = modifier
        )

        StatisticsCard.TAG_DONUT -> TagDonutChart(
            entries = state.tagSlices,
            remainingFunds = state.remainingFunds,
            currency = state.currency,
            modifier = modifier
        )

        StatisticsCard.STAT_TILES -> StatTileGrid(
            tiles = state.statTiles,
            modifier = modifier
        )
    }
}

private fun StatisticsState.hasContentFor(card: StatisticsCard): Boolean =
    summary != null && when (card) {
        StatisticsCard.SUMMARY -> true
        StatisticsCard.TAG_DONUT -> tagSlices.isNotEmpty()
        StatisticsCard.STAT_TILES -> statTiles.isNotEmpty()
    }

private val CardKeys = StatisticsCard.entries.map { it.name }.toSet()
private val MediumWidth = 600.dp
private val ExpandedWidth = 840.dp
private const val HiddenCardAlpha = 0.4f
private const val EmptyStateHeightFraction = 0.85f

private val PreviewActions = object : StatisticsActions {
    override fun onExcludedToggle() {}
    override fun onCycleSelect(cycleId: Long?) {}
    override fun onCurrencySelect(currency: Currency) {}
    override fun onReorderStart() {}
    override fun onCardMove(fromIndex: Int, toIndex: Int) {}
    override fun onCardVisibilityToggle(card: StatisticsCard) {}
    override fun onCardCompactToggle(card: StatisticsCard) {}
    override fun onReorderDone() {}
    override fun onReorderCancel() {}
}

private fun previewStatisticsState(): StatisticsState {
    val currency = Currency("INR")
    val startDate = DateUtil.dateNow().withDayOfMonth(1)
    val endDate = startDate.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)

    val cycle = BudgetCycleEntry(
        id = 5L,
        startDate = startDate,
        endDate = endDate,
        budget = 60_000L,
        currency = currency,
        active = true
    )

    val summary = CycleSummary(
        cycleId = cycle.id,
        startDate = startDate,
        endDate = endDate,
        spent = 41_280.0,
        received = 8_400.0,
        budget = cycle.budget,
        currency = currency,
        aggregate = 10_000.0,
        usageFraction = 0.50f,
        totalDays = 30,
        elapsedDays = 10,
    )

    val tagAmounts = listOf(
        "Rent & Bills" to 11_000.0,
        "Food & Drink" to 9_860.0,
        "Transport" to 6_420.0,
        "Shopping" to 5_980.0,
        "Health" to 3_540.0
    )
    val tagTotal = tagAmounts.sumOf { it.second }
    val tagBreakdown = tagAmounts.mapIndexed { index, (name, amount) ->
        ChartSlice(
            id = index.toLong(),
            label = name,
            amount = amount,
            fraction = (amount / tagTotal).toFloat(),
            colorCode = SelectableColorsList[index].toArgb()
        )
    }

    return StatisticsState(
        currency = currency,
        selectedCycle = cycle,
        summary = summary,
        tagSlices = tagBreakdown,
        showExcluded = false,
        isEmpty = false,
        cardLayout = StatisticsCard.entries.map { StatisticsCardConfig(it) }
    )
}

@PreviewLightDark
@Composable
private fun PreviewStatisticsScreen() {
    OarTheme {
        StatisticsScreen(
            snackbarController = rememberSnackbarController(),
            state = previewStatisticsState(),
            actions = PreviewActions,
            navigateUp = {},
            navigateToCycleSelection = {},
            navigateToAddEditTransaction = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun PreviewStatisticsScreenEmpty() {
    val base = previewStatisticsState()
    OarTheme {
        StatisticsScreen(
            snackbarController = rememberSnackbarController(),
            state = base.copy(
                summary = base.summary?.copy(
                    spent = 0.0,
                    received = 0.0,
                ),
                tagSlices = emptyList(),
                isEmpty = true
            ),
            actions = PreviewActions,
            navigateUp = {},
            navigateToCycleSelection = {},
            navigateToAddEditTransaction = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun PreviewStatisticsScreenReordering() {
    OarTheme {
        StatisticsScreen(
            snackbarController = rememberSnackbarController(),
            state = previewStatisticsState().copy(isReordering = true),
            actions = PreviewActions,
            navigateUp = {},
            navigateToCycleSelection = {},
            navigateToAddEditTransaction = {}
        )
    }
}
