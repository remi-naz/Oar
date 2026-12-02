package dev.ridill.oar.statistics.presentation

import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.statistics.domain.model.StatisticsCard

interface StatisticsActions {
    fun onExcludedToggle()
    fun onCycleSelect(cycleId: Long?)
    fun onCurrencySelect(currency: Currency)
    /** Enters reorder mode, starting a draft from the saved layout. */
    fun onReorderStart()

    /**
     * Moves a card in the draft layout.
     * @param fromIndex Index of the card in the layout list.
     * @param toIndex Index in the layout list the card should end up at.
     */
    fun onCardMove(fromIndex: Int, toIndex: Int)

    /** Shows or hides [card] in the draft layout. */
    fun onCardVisibilityToggle(card: StatisticsCard)

    /** Switches [card] between compact and full in the draft layout. No-op if unsupported. */
    fun onCardCompactToggle(card: StatisticsCard)

    /** Saves the draft layout and leaves reorder mode. */
    fun onReorderDone()

    /** Discards the draft layout and leaves reorder mode. */
    fun onReorderCancel()
}
