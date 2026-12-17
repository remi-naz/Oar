package dev.ridill.oar.core.ui.theme

import androidx.compose.ui.unit.dp
import dev.ridill.oar.util.assertThat
import kotlin.test.Test

class SpacingTest {

    private val spacing = Spacing()

    private val steps = listOf(
        spacing.extraSmall,
        spacing.small,
        spacing.smallIncreased,
        spacing.medium,
        spacing.mediumIncreased,
        spacing.large,
        spacing.extraLarge,
        spacing.extraExtraLarge,
    )

    @Test
    fun everyStep_sitsOnTheFourDpGrid() {
        steps.forEach { step ->
            assertThat(step.value % 4f).isEqualTo(0f)
        }
    }

    @Test
    fun steps_growInOrder() {
        steps.zipWithNext().forEach { (smaller, larger) ->
            assertThat(larger).isGreaterThan(smaller)
        }
    }

    @Test
    fun steps_matchTheScale() {
        assertThat(steps).containsExactly(
            4.dp, 8.dp, 12.dp, 16.dp, 20.dp, 24.dp, 32.dp, 48.dp
        ).inOrder()
    }

    @Test
    fun aliases_matchTheDesign() {
        assertThat(spacing.screenPadding).isEqualTo(spacing.medium)
        assertThat(spacing.screenVerticalPadding).isEqualTo(spacing.medium)
        assertThat(spacing.sectionGap).isEqualTo(spacing.medium)
        assertThat(spacing.itemGap).isEqualTo(spacing.small)
        assertThat(spacing.cardPadding).isEqualTo(spacing.medium)
    }
}
