package dev.ridill.oar.statistics.data

import com.google.common.truth.Truth.assertThat
import dev.ridill.oar.statistics.data.local.entity.StatisticsCardEntity
import dev.ridill.oar.statistics.domain.model.StatisticsCard
import dev.ridill.oar.statistics.domain.model.StatisticsCardConfig
import org.junit.Test

class StatisticsCardMapperTest {

    private fun entity(
        id: String,
        position: Int,
        visible: Boolean = true,
        compact: Boolean = false
    ) = StatisticsCardEntity(id, position, visible, compact)

    @Test
    fun emptyTable_returnsDefaultsInEnumOrder() {
        val result = emptyList<StatisticsCardEntity>().toCardConfigs()

        assertThat(result.map { it.card }).containsExactlyElementsIn(StatisticsCard.entries).inOrder()
        assertThat(result.all { it.isVisible }).isTrue()
    }

    @Test
    fun savedOrderAndFlags_arePreserved() {
        val result = listOf(
            entity("STAT_TILES", 0, compact = true),
            entity("SUMMARY", 1, visible = false),
            entity("TAG_DONUT", 2),
        ).toCardConfigs()

        assertThat(result.map { it.card }).containsExactly(
            StatisticsCard.STAT_TILES, StatisticsCard.SUMMARY, StatisticsCard.TAG_DONUT
        ).inOrder()
        assertThat(result[0].isCompact).isTrue()
        assertThat(result[1].isVisible).isFalse()
    }

    @Test
    fun unknownIds_areDropped_andMissingCardsAppended() {
        val result = listOf(
            entity("REMOVED_CARD", 0),
            entity("TAG_DONUT", 1),
        ).toCardConfigs()

        assertThat(result.map { it.card }).containsExactly(
            StatisticsCard.TAG_DONUT, StatisticsCard.SUMMARY, StatisticsCard.STAT_TILES
        ).inOrder()
    }

    @Test
    fun duplicateRows_keepFirst() {
        val result = listOf(
            entity("SUMMARY", 0, visible = false),
            entity("SUMMARY", 1, visible = true),
        ).toCardConfigs()

        assertThat(result.count { it.card == StatisticsCard.SUMMARY }).isEqualTo(1)
        assertThat(result.first { it.card == StatisticsCard.SUMMARY }.isVisible).isFalse()
    }

    @Test
    fun compactIgnored_forCardsThatDontSupportIt() {
        val result = listOf(entity("SUMMARY", 0, compact = true)).toCardConfigs()

        assertThat(result.first { it.card == StatisticsCard.SUMMARY }.isCompact).isFalse()
    }

    @Test
    fun toEntities_rewritesPositionsSequentially() {
        val entities = listOf(
            StatisticsCardConfig(StatisticsCard.STAT_TILES, isVisible = false, isCompact = true),
            StatisticsCardConfig(StatisticsCard.SUMMARY),
        ).toCardEntities()

        assertThat(entities.map { it.position }).containsExactly(0, 1).inOrder()
        assertThat(entities[0]).isEqualTo(entity("STAT_TILES", 0, visible = false, compact = true))
    }
}
