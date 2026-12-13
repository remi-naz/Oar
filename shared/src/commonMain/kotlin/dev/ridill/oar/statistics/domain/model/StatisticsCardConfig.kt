package dev.ridill.oar.statistics.domain.model

/**
 * The user's layout preference for one [StatisticsCard].
 *
 * The position of a card is not stored here, it is the index of the config in the layout list.
 *
 * @property card The card this configuration applies to.
 * @property isVisible Whether the card is shown. Hidden cards still appear, dimmed, while
 * reordering so they can be shown again.
 * @property isCompact Whether the card uses its compact variant. On wide screens a compact card
 * takes a single grid column instead of the full row.
 */
data class StatisticsCardConfig(
    val card: StatisticsCard,
    val isVisible: Boolean = true,
    val isCompact: Boolean = card.defaultCompact
)
