package dev.ridill.oar.statistics.domain.model

/**
 * A card that can be shown on the Statistics screen.
 *
 * Declaration order is the default display order, and entries are persisted by [name], so never
 * rename an entry without a database migration.
 *
 * @property defaultCompact Whether the card is compact until the user changes it.
 * @property supportsCompact Whether the card has a compact variant. Cards that don't support it
 * ignore the compact flag entirely.
 */
enum class StatisticsCard(
    val defaultCompact: Boolean = false,
    val supportsCompact: Boolean = false
) {
    /** Net spend for the cycle against the budget, plus spent and received totals. */
    SUMMARY,

    /** Donut chart of spending broken down by tag. */
    TAG_DONUT(supportsCompact = true),

    /** Grid of small highlight tiles (average per day, transaction count, largest spend...). */
    STAT_TILES(supportsCompact = true)
}
