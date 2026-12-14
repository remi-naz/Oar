package dev.ridill.oar.core.ui.util

import androidx.savedstate.serialization.decodeFromSavedState
import androidx.savedstate.serialization.encodeToSavedState
import com.google.common.truth.Truth.assertThat
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.app_name
import dev.ridill.oar.shared.resources.days_past
import dev.ridill.oar.core.domain.crypto.EncryptionScheme
import dev.ridill.oar.core.domain.model.FundMovement
import dev.ridill.oar.core.domain.model.UiText
import dev.ridill.oar.folders.domain.model.Folder
import dev.ridill.oar.moneyPiles.domain.model.MoneyPileDetails
import dev.ridill.oar.moneyPiles.domain.model.PileContributionMode
import dev.ridill.oar.moneyPiles.domain.model.PileIcon
import dev.ridill.oar.moneyPiles.domain.model.PileReminderBehavior
import dev.ridill.oar.moneyPiles.domain.model.PileReminderCadence
import dev.ridill.oar.schedules.domain.model.Schedule
import dev.ridill.oar.schedules.domain.model.ScheduleRepetition
import dev.ridill.oar.settings.domain.modal.BackupDetails
import dev.ridill.oar.tags.domain.model.Tag
import dev.ridill.oar.transactions.domain.model.Transaction
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.nullable
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * ViewModels keep these types in saved state through kotlinx-serialization, so they must survive
 * the same encode/decode the system runs on process death.
 */
@RunWith(RobolectricTestRunner::class)
class SavedStateSerializationTest {

    private val timestamp = LocalDateTime(2026, 3, 31, 21, 45, 10)

    @Test
    fun transaction_roundTrips() = assertRoundTrips(
        Transaction.serializer().nullable,
        Transaction(
            id = 7L,
            amount = "12.50",
            note = "Groceries",
            currencyCode = "EUR",
            timestamp = timestamp,
            type = FundMovement.OUT,
            tagId = 3L,
            folderId = null,
            scheduleId = 9L,
            excluded = true,
            cycleId = 2L
        )
    )

    @Test
    fun schedule_roundTrips() = assertRoundTrips(
        Schedule.serializer().nullable,
        Schedule(
            id = 4L,
            amount = 99.99,
            note = null,
            currencyCode = "INR",
            type = FundMovement.IN,
            tagId = null,
            folderId = 5L,
            repetition = ScheduleRepetition.MONTHLY,
            nextPaymentTimestamp = timestamp,
            lastPaymentTimestamp = null,
            originalDueDate = timestamp
        )
    )

    @Test
    fun moneyPile_roundTrips() = assertRoundTrips(
        MoneyPileDetails.serializer().nullable,
        MoneyPileDetails(
            id = 1L,
            name = "Holiday",
            icon = PileIcon.entries.last(),
            colorCode = 0xFF336699.toInt(),
            contributionMode = PileContributionMode.entries.last(),
            targetAmount = 1500.0,
            targetDate = LocalDate(2027, 1, 15),
            locked = true,
            currencyCode = "USD",
            reminderCadence = PileReminderCadence.entries.last(),
            reminderBehavior = PileReminderBehavior.entries.last(),
            reminderAmount = 50.0,
            createdTimestamp = timestamp,
            completionTimestamp = null,
            nextReminderTimestamp = timestamp
        )
    )

    @Test
    fun tagAndFolder_roundTrip() {
        assertRoundTrips(Tag.serializer(), Tag(3L, "Food", 0xFF00FF00.toInt(), timestamp, true))
        assertRoundTrips(Folder.serializer(), Folder(5L, "Trip", timestamp, false, timestamp))
    }

    @Test
    fun backupDetails_roundTripsIncludingNull() {
        val serializer = BackupDetails.serializer().nullable
        assertRoundTrips(serializer, null)
        assertRoundTrips(
            serializer,
            BackupDetails(
                name = "Oar_db.backup",
                id = "drive-file-id",
                timestamp = "2026-03-31T21:45:10Z",
                hashSalt = "salt",
                scheme = EncryptionScheme.entries.last()
            )
        )
    }

    @Test
    fun uiText_roundTripsEverySubtype() {
        val serializer = UiText.serializer().nullable
        assertRoundTrips(serializer, null)
        assertRoundTrips(serializer, UiText.DynamicString("Oops", isErrorText = true))
        assertRoundTrips(
            serializer,
            UiText.StringResource(Res.string.app_name, isErrorText = true, args = listOf("a", "b"))
        )
        assertRoundTrips(serializer, UiText.PluralResource(Res.plurals.days_past, 3, "3"))
    }

    private fun <T> assertRoundTrips(serializer: KSerializer<T>, value: T) {
        val restored = decodeFromSavedState(serializer, encodeToSavedState(serializer, value))
        assertThat(restored).isEqualTo(value)
    }
}
