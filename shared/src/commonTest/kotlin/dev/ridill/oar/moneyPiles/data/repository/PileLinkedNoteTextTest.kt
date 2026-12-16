package dev.ridill.oar.moneyPiles.data.repository

import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.pile_tx_linked_tx_note
import dev.ridill.oar.util.PlatformTest
import dev.ridill.oar.util.assertThat
import kotlin.test.Test
import kotlinx.coroutines.test.runTest
import org.jetbrains.compose.resources.getString

/**
 * The linked transaction note is saved in the transactions table, so its text must stay the same
 * as the notes written before the move to Compose Resources (Android's `Contribution to \'%s\'`).
 */
class PileLinkedNoteTextTest : PlatformTest() {

    @Test
    fun note_matchesTheTextSavedByEarlierVersions() = runTest {
        assertThat(getString(Res.string.pile_tx_linked_tx_note, "Rainy Day"))
            .isEqualTo("Contribution to 'Rainy Day'")
    }

    @Test
    fun note_insertsThePileNameAsIs() = runTest {
        val name = "It's 100% \"mine\" \\o/ %1\$s"
        assertThat(getString(Res.string.pile_tx_linked_tx_note, name))
            .isEqualTo("Contribution to '$name'")
    }
}
