package dev.ridill.oar.statistics.presentation

import dev.ridill.oar.budgetCycles.domain.model.BudgetCycleEntry
import dev.ridill.oar.core.domain.model.ChartSlice
import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.util.LocaleUtil
import dev.ridill.oar.statistics.domain.model.CycleSummary
import dev.ridill.oar.statistics.domain.model.StatisticsCardConfig
import dev.ridill.oar.statistics.presentation.components.StatTile

data class StatisticsState(
    val selectedCycle: BudgetCycleEntry? = null,
    val summary: CycleSummary? = null,
    val tagSlices: List<ChartSlice> = emptyList(),
    val remainingFunds: ChartSlice? = null,
    /** Highlight tiles in display order. Column count is decided by the grid from its width. */
    val statTiles: List<StatTile> = emptyList(),
    val currency: Currency = LocaleUtil.defaultCurrency,
    val showExcluded: Boolean = false,
    val isEmpty: Boolean = false,
    /**
     * Order, visibility and compact setting of every card. While [isReordering] this is the
     * unsaved draft, otherwise it is the saved layout.
     */
    val cardLayout: List<StatisticsCardConfig> = emptyList(),
    /** Whether the screen is in reorder mode, editing a draft of [cardLayout]. */
    val isReordering: Boolean = false
)
