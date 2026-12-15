package dev.ridill.oar.tags.data

import dev.ridill.oar.tags.data.local.entity.TagEntity
import dev.ridill.oar.tags.domain.model.Tag
import dev.ridill.oar.tags.domain.model.TagInfo
import dev.ridill.oar.transactions.data.local.relation.TagAndAggregateRelation

internal fun TagEntity.toTag(): Tag = Tag(
    id = id,
    name = name,
    colorCode = colorCode,
    createdTimestamp = createdTimestamp,
    excluded = isExcluded
)

internal fun TagAndAggregateRelation.toTagInfo(): TagInfo = TagInfo(
    id = id,
    name = name,
    colorCode = colorCode,
    createdTimestamp = createdTimestamp,
    excluded = excluded,
    aggregate = aggregate
)