package dev.ridill.oar.moneyPiles.data.repository

import com.google.common.truth.Truth.assertThat
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.pile_tx_linked_tx_note
import kotlinx.coroutines.test.runTest
import org.jetbrains.compose.resources.getString
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * The linked transaction note is saved in the transactions table, so its text must stay the same
 * as the notes written before the move to Compose Resources (Android's `Contribution to \'%s\'`).
 */
@RunWith(RobolectricTestRunner::class)
class PileLinkedNoteTextTest {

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
