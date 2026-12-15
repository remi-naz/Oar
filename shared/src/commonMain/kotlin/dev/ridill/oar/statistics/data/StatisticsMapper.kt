package dev.ridill.oar.statistics.data

import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.statistics.data.local.entity.StatisticsCardEntity
import dev.ridill.oar.statistics.data.local.relation.BusiestTagRelation
import dev.ridill.oar.statistics.data.local.relation.LargestSpendRelation
import dev.ridill.oar.statistics.data.local.relation.TagSpendRelation
import dev.ridill.oar.statistics.domain.model.BusiestTag
import dev.ridill.oar.statistics.domain.model.LargestSpend
import dev.ridill.oar.statistics.domain.model.StatisticsCard
import dev.ridill.oar.statistics.domain.model.StatisticsCardConfig
import dev.ridill.oar.statistics.domain.model.TagSpend

internal fun TagSpendRelation.toTagSpend(totalSpend: Double): TagSpend {
    val fraction = if (totalSpend > 0) (amount / totalSpend).toFloat() else 0f
    return if (tagId == null
        || tagName.isNullOrEmpty()
        || tagColorCode == null
    ) TagSpend(
        tagId = null,
        name = null,
        colorCode = null,
        amount = amount,
        fraction = fraction
    ) else TagSpend(
        tagId = tagId,
        name = tagName,
        colorCode = tagColorCode,
        amount = amount,
        fraction = fraction
    )
}

internal fun LargestSpendRelation.toLargestSpend(currency: Currency): LargestSpend = LargestSpend(
    amount = amount,
    note = note,
    tagName = tagName,
    folderName = folderName,
    timestamp = timestamp,
    currency = currency
)

internal fun BusiestTagRelation.toBusiestTag(): BusiestTag = BusiestTag(
    name = tagName,
    transactionCount = transactionCount
)

/**
 * Builds the card layout from persisted rows, merged with the [StatisticsCard] defaults.
 *
 * - Rows with an unknown card id (for example a card removed in a later version) are dropped.
 * - Duplicate rows for the same card keep the first one.
 * - Cards without a row (for example a newly added card) are appended in enum order with their
 *   default settings.
 * - The compact flag is ignored for cards that don't support compact.
 *
 * The receiver is expected to already be ordered by position.
 */
fun List<StatisticsCardEntity>.toCardConfigs(): List<StatisticsCardConfig> {
    val byCard = mapNotNull { entity ->
        StatisticsCard.entries.firstOrNull { it.name == entity.cardId }?.let { it to entity }
    }.distinctBy { it.first }
    val saved = byCard.map { (card, entity) ->
        StatisticsCardConfig(
            card = card,
            isVisible = entity.isVisible,
            isCompact = card.supportsCompact && entity.isCompact
        )
    }
    val missing = StatisticsCard.entries
        .filterNot { card -> byCard.any { it.first == card } }
        .map { StatisticsCardConfig(card = it) }
    return saved + missing
}

/** Converts a layout to rows, rewriting positions as 0..n in list order. */
fun List<StatisticsCardConfig>.toCardEntities(): List<StatisticsCardEntity> =
    mapIndexed { index, config ->
        StatisticsCardEntity(
            cardId = config.card.name,
            position = index,
            isVisible = config.isVisible,
            isCompact = config.isCompact
        )
    }
