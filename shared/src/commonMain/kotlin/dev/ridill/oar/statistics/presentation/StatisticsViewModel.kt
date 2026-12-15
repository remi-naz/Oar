package dev.ridill.oar.statistics.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.ridill.oar.core.domain.util.combineTuple
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.statistics_average_per_day
import dev.ridill.oar.shared.resources.statistics_busiest_tag
import dev.ridill.oar.shared.resources.statistics_excluding_excluded
import dev.ridill.oar.shared.resources.statistics_including_excluded
import dev.ridill.oar.shared.resources.statistics_largest_spend
import dev.ridill.oar.shared.resources.statistics_over_x_days
import dev.ridill.oar.shared.resources.statistics_transactions
import dev.ridill.oar.shared.resources.statistics_x_transactions
import dev.ridill.oar.budgetCycles.domain.repository.BudgetCycleRepository
import dev.ridill.oar.core.domain.model.ChartSlice
import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.model.EntityIds
import dev.ridill.oar.core.domain.model.UiText
import dev.ridill.oar.core.domain.service.CurrencyInfoProvider
import dev.ridill.oar.core.domain.service.DateFormatter
import dev.ridill.oar.core.domain.service.NumberFormatter
import dev.ridill.oar.core.domain.util.DatePattern
import dev.ridill.oar.core.domain.util.DateUtil
import dev.ridill.oar.core.domain.util.Zero
import dev.ridill.oar.core.domain.util.asStateFlow
import dev.ridill.oar.core.domain.util.orZero
import dev.ridill.oar.statistics.domain.model.CycleSummary
import dev.ridill.oar.statistics.domain.model.StatisticsCard
import dev.ridill.oar.statistics.domain.model.StatisticsCardConfig
import dev.ridill.oar.statistics.domain.model.TagSpend
import dev.ridill.oar.statistics.domain.repository.StatisticsRepository
import dev.ridill.oar.statistics.presentation.components.StatTile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.daysUntil

class StatisticsViewModel internal constructor(
    private val savedStateHandle: SavedStateHandle,
    private val cycleRepo: BudgetCycleRepository,
    private val statisticsRepo: StatisticsRepository,
    private val currencyInfo: CurrencyInfoProvider,
    private val numberFormatter: NumberFormatter,
    private val dateFormatter: DateFormatter
) : ViewModel(), StatisticsActions {

    private val currentDate = MutableStateFlow(DateUtil.dateNow())
    private val selectedCycleId = savedStateHandle.getStateFlow<Long?>(SELECTED_CYCLE_ID, null)
    private val selectedCurrency = savedStateHandle
        .getStateFlow(SELECTED_CURRENCY, currencyInfo.deviceCurrency.currencyCode)
        .mapLatest { Currency(it) }
    private val showExcluded = savedStateHandle.getStateFlow(SHOW_EXCLUDED, false)

    private var lastResolvedCycleId: Long? = null
    private val resolvedCycle = selectedCycleId.flatMapLatest { id ->
        if (id != null) cycleRepo.getCycleByIdFlow(id)
        else cycleRepo.getActiveCycleFlow()
    }.distinctUntilChanged()
        .onEach { cycle ->
            // Default the currency to the cycle's currency only when the cycle changes,
            // so a user selected currency is kept across updates to the same cycle
            if (cycle == null || cycle.id == lastResolvedCycleId) return@onEach
            lastResolvedCycleId = cycle.id
            savedStateHandle[SELECTED_CURRENCY] = cycle.currency.currencyCode
        }
    private val resolvedCycleId = resolvedCycle
        .mapLatest { it?.id ?: EntityIds.INVALID_ID_LONG }
        .distinctUntilChanged()
    private val resolvedCurrency = combineTuple(
        selectedCurrency,
        resolvedCycle
    ).mapLatest { (currency, cycle) -> currency ?: cycle?.currency ?: currencyInfo.deviceCurrency }
        .distinctUntilChanged()

    // Cycle Summary
    private val cycleTotals = combineTuple(
        resolvedCycleId,
        resolvedCurrency,
        showExcluded
    ).flatMapLatest { (
                          cycleId,
                          currency,
                          addExcluded
                      ) ->
        if (cycleId == EntityIds.INVALID_ID_LONG) flowOf(null)
        else statisticsRepo.getCycleTotals(
            cycleId = cycleId,
            currency = currency,
            addExcluded = addExcluded
        )
    }

    private val cycleAggregate = cycleTotals.mapLatest {
        if (it == null) Double.Zero
        else it.spent - it.received
    }.distinctUntilChanged()

    private val budgetUsageFraction = combineTuple(
        resolvedCycle.mapLatest { it?.budget.orZero() }.distinctUntilChanged(),
        cycleAggregate
    ).mapLatest { (budget, agg) ->
        if (budget <= 0) 0f
        else (agg / budget).toFloat().coerceAtLeast(0f)
    }.distinctUntilChanged()

    private val cycleElapsedDays = combineTuple(
        currentDate,
        resolvedCycle
    ).mapLatest { (currentDate, cycle) ->
        when {
            cycle == null -> 0
            currentDate < cycle.startDate -> 0
            currentDate > cycle.endDate -> cycle.startDate.daysUntil(cycle.endDate)

            else -> cycle.startDate.daysUntil(currentDate)
        }
    }.distinctUntilChanged()
    private val cycleTotalDays = resolvedCycle
        .mapLatest {
            if (it == null) 0
            else it.startDate.daysUntil(it.endDate)
        }.distinctUntilChanged()

    private val cycleSummary = combineTuple(
        resolvedCycle,
        cycleTotals,
        cycleAggregate,
        budgetUsageFraction,
        cycleElapsedDays,
        cycleTotalDays,
    ).mapLatest { (
                      cycle,
                      totals,
                      agg,
                      usageFraction,
                      cycleElapsedDays,
                      cycleTotalDays,
                  ) ->
        if (cycle == null || totals == null) null
        else CycleSummary(
            cycleId = cycle.id,
            startDate = cycle.startDate,
            endDate = cycle.endDate,
            spent = totals.spent,
            received = totals.received,
            budget = cycle.budget,
            currency = cycle.currency,
            aggregate = agg,
            usageFraction = usageFraction,
            totalDays = cycleTotalDays,
            elapsedDays = cycleElapsedDays,
        )
    }.distinctUntilChanged()

    // Tag spends
    private val creditsInclusiveBudget = combineTuple(
        resolvedCycleId,
        resolvedCurrency,
        showExcluded
    ).flatMapLatest { (cycleId, currency, addExcluded) ->
        statisticsRepo.getCreditsInclusiveBudget(
            cycleId = cycleId,
            currency = currency,
            addExcluded = addExcluded
        )
    }.distinctUntilChanged()

    private val tagSlices = combineTuple(
        resolvedCycleId,
        resolvedCurrency,
        showExcluded,
        creditsInclusiveBudget
    ).flatMapLatest { (
                          cycleId,
                          currency,
                          addExcluded,
                          total
                      ) ->
        statisticsRepo.getTagSpends(
            cycleId = cycleId,
            currency = currency,
            addExcluded = addExcluded,
            total = total
        ).mapLatest { list -> list.map(TagSpend::toChartSlice) }
    }

    // What is left of the budget is the unfilled part of the donut, so it is not a slice
    private val remainingFunds = combineTuple(
        tagSlices,
        creditsInclusiveBudget
    ).mapLatest { (slices, total) ->
        val remaining = total - slices.sumOf { it.amount }
        if (slices.isEmpty() || total <= Double.Zero || remaining <= Double.Zero) null
        else ChartSlice(
            id = null,
            label = null,
            amount = remaining,
            fraction = (remaining / total).toFloat(),
            colorCode = null
        )
    }.distinctUntilChanged()

    // Stat tiles
    private val cycleDayAvg = cycleSummary.mapLatest {
        if (it == null) Double.Zero
        else it.spent / it.elapsedDays.coerceAtLeast(1)
    }.distinctUntilChanged()

    private val cycleLargest = combineTuple(
        resolvedCycleId,
        resolvedCurrency,
        showExcluded
    ).flatMapLatest { (cycleId, currency, addExcluded) ->
        if (cycleId == EntityIds.INVALID_ID_LONG) flowOf(null)
        else statisticsRepo.getLargestSpend(cycleId, currency, addExcluded)
    }

    private val cycleTransactionCount = combineTuple(
        resolvedCycleId,
        resolvedCurrency,
        showExcluded
    ).flatMapLatest { (cycleId, currency, addExcluded) ->
        if (cycleId == EntityIds.INVALID_ID_LONG) flowOf(0)
        else statisticsRepo.getTransactionCount(cycleId, currency, addExcluded)
    }.distinctUntilChanged()

    private val busiestTag = combineTuple(
        resolvedCycleId,
        resolvedCurrency,
        showExcluded
    ).flatMapLatest { (cycleId, currency, addExcluded) ->
        if (cycleId == EntityIds.INVALID_ID_LONG) flowOf(null)
        else statisticsRepo.getBusiestTag(cycleId, currency, addExcluded)
    }.distinctUntilChanged()

    private val statTiles = combineTuple(
        cycleSummary,
        cycleDayAvg,
        resolvedCurrency,
        cycleTransactionCount,
        cycleLargest,
        busiestTag,
        showExcluded
    ).mapLatest { (
                      cycle,
                      cycleDayAvg,
                      currency,
                      txCount,
                      largestSpend,
                      busiestTag,
                      addExcluded
                  ) ->
        if (cycle == null) return@mapLatest emptyList()

        buildList {
            add(
                StatTile(
                    key = "AveragePerDay",
                    label = UiText.StringResource(Res.string.statistics_average_per_day),
                    value = numberFormatter.currency(cycleDayAvg, currency),
                    sub = UiText.StringResource(
                        Res.string.statistics_over_x_days,
                        args = listOf(numberFormatter.number(cycle.elapsedDays))
                    )
                )
            )
            add(
                StatTile(
                    key = "Transactions",
                    label = UiText.StringResource(Res.string.statistics_transactions),
                    value = numberFormatter.number(txCount),
                    sub = UiText.StringResource(
                        if (addExcluded) Res.string.statistics_including_excluded
                        else Res.string.statistics_excluding_excluded
                    )
                )
            )
            largestSpend?.let {
                // Local copies: LargestSpend lives in the shared module, so its properties don't smart cast
                val folderName = it.folderName
                val tagName = it.tagName
                add(
                    StatTile(
                        key = "LargestSpend",
                        label = UiText.StringResource(Res.string.statistics_largest_spend),
                        value = numberFormatter.currency(it.amount, it.currency),
                        sub = when {
                            it.note.isNotEmpty() -> UiText.DynamicString(it.note)
                            !folderName.isNullOrEmpty() -> UiText.DynamicString(folderName)
                            !tagName.isNullOrEmpty() -> UiText.DynamicString(tagName)
                            else -> UiText.DynamicString(
                                dateFormatter.format(it.timestamp, DatePattern.MonthShortDayOrdinal)
                            )
                        }
                    )
                )
            }
            busiestTag?.let {
                add(
                    StatTile(
                        key = "BusiestTag",
                        label = UiText.StringResource(Res.string.statistics_busiest_tag),
                        value = it.name,
                        sub = UiText.StringResource(
                            Res.string.statistics_x_transactions,
                            args = listOf(numberFormatter.number(it.transactionCount))
                        )
                    )
                )
            }
        }
    }.distinctUntilChanged()

    // Card layout. The draft only exists while reordering and is persisted on Done
    /** Layout as persisted, defaults filled in for cards that were never saved. */
    private val savedCardLayout = statisticsRepo.getCardLayout()

    /** Unsaved layout being edited, `null` when not in reorder mode. */
    private val draftCardLayout = MutableStateFlow<List<StatisticsCardConfig>?>(null)

    /** The layout the UI shows: the draft while reordering, the saved layout otherwise. */
    private val cardLayout = combineTuple(
        savedCardLayout,
        draftCardLayout
    ).mapLatest { (saved, draft) -> draft ?: saved }
        .distinctUntilChanged()

    /** Reorder mode is exactly the period during which a draft exists. */
    private val isReordering = draftCardLayout
        .mapLatest { it != null }
        .distinctUntilChanged()

    private val isEmpty = cycleTransactionCount
        .mapLatest { it <= 0 }
        .distinctUntilChanged()

    val state = combineTuple(
        resolvedCycle,
        cycleSummary,
        tagSlices,
        remainingFunds,
        statTiles,
        resolvedCurrency,
        showExcluded,
        isEmpty,
        cardLayout,
        isReordering
    ).mapLatest { (
                      cycle,
                      summary,
                      tagSlices,
                      remainingFunds,
                      statTiles,
                      currency,
                      showExcluded,
                      isEmpty,
                      cardLayout,
                      isReordering
                  ) ->
        StatisticsState(
            selectedCycle = cycle,
            summary = summary,
            tagSlices = tagSlices,
            remainingFunds = remainingFunds,
            statTiles = statTiles,
            currency = currency,
            showExcluded = showExcluded,
            isEmpty = isEmpty,
            cardLayout = cardLayout,
            isReordering = isReordering
        )
    }.asStateFlow(viewModelScope, StatisticsState(currency = currencyInfo.deviceCurrency))

    override fun onExcludedToggle() {
        savedStateHandle[SHOW_EXCLUDED] = !showExcluded.value
    }

    override fun onCurrencySelect(currency: Currency) {
        savedStateHandle[SELECTED_CURRENCY] = currency.currencyCode
    }

    override fun onReorderStart() {
        viewModelScope.launch {
            if (draftCardLayout.value != null) return@launch
            draftCardLayout.update { state.value.cardLayout }
        }
    }

    override fun onCardMove(fromIndex: Int, toIndex: Int) {
        draftCardLayout.update { draft ->
            draft ?: return@update null
            if (fromIndex !in draft.indices || toIndex !in draft.indices) return@update draft
            draft.toMutableList().apply { add(toIndex, removeAt(fromIndex)) }
        }
    }

    override fun onCardVisibilityToggle(card: StatisticsCard) {
        updateDraftCard(card) { it.copy(isVisible = !it.isVisible) }
    }

    override fun onCardCompactToggle(card: StatisticsCard) {
        if (!card.supportsCompact) return
        updateDraftCard(card) { it.copy(isCompact = !it.isCompact) }
    }

    /** Applies [transform] to the draft config of [card]. Does nothing outside reorder mode. */
    private fun updateDraftCard(
        card: StatisticsCard,
        transform: (StatisticsCardConfig) -> StatisticsCardConfig
    ) {
        draftCardLayout.update { draft ->
            draft?.map { if (it.card == card) transform(it) else it }
        }
    }

    override fun onReorderDone() {
        val draft = draftCardLayout.value ?: return
        viewModelScope.launch {
            statisticsRepo.saveCardLayout(draft)
            draftCardLayout.update { null }
        }
    }

    override fun onReorderCancel() {
        draftCardLayout.update { null }
    }

    override fun onCycleSelect(
        cycleId: Long?
    ) {
        savedStateHandle[SELECTED_CYCLE_ID] = cycleId
    }
}

private const val SELECTED_CYCLE_ID = "SELECTED_CYCLE_ID"
private const val SELECTED_CURRENCY = "SELECTED_CURRENCY"
private const val SHOW_EXCLUDED = "SHOW_EXCLUDED"
