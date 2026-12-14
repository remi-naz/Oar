package dev.ridill.oar.moneyPiles.data.repository

import androidx.room.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.ridill.oar.budgetCycles.data.local.entity.BudgetCycleEntity
import dev.ridill.oar.core.data.db.FtsQueryFormatter
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.data.db.addProvidedAutoMigrationSpecs
import dev.ridill.oar.core.data.db.queryAllBlocking
import dev.ridill.oar.core.data.service.JdkCurrencyInfoProvider
import dev.ridill.oar.core.data.service.JdkDateFormatter
import dev.ridill.oar.core.data.service.JdkNumberFormatter
import dev.ridill.oar.core.domain.model.FundMovement
import dev.ridill.oar.core.domain.model.Result
import dev.ridill.oar.moneyPiles.data.local.entity.MoneyPileEntity
import dev.ridill.oar.moneyPiles.domain.model.PileContributionMode
import dev.ridill.oar.moneyPiles.domain.model.PileIcon
import dev.ridill.oar.moneyPiles.domain.model.PileReminderBehavior
import dev.ridill.oar.moneyPiles.domain.model.PileReminderCadence
import dev.ridill.oar.transactions.data.local.TransactionPagedQueryBuilder
import dev.ridill.oar.transactions.data.repository.TransactionRepositoryImpl
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Moving funds into a pile that contributes from the balance saves a linked transaction whose
 * note is the localized `pile_tx_linked_tx_note`. Its text must match the notes already stored.
 */
@RunWith(RobolectricTestRunner::class)
class PileFundMovementRepositoryImplTest {

    private lateinit var db: OarDatabase
    private lateinit var repo: PileFundMovementRepositoryImpl

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            OarDatabase::class.java
        ).setDriver(AndroidSQLiteDriver())
            .addProvidedAutoMigrationSpecs()
            .allowMainThreadQueries()
            .build()

        val currencyInfo = JdkCurrencyInfoProvider()
        repo = PileFundMovementRepositoryImpl(
            db = db,
            pileRepo = MoneyPileRepositoryImpl(
                pileDao = db.moneyPileDao(),
                transactionDao = db.moneyPileTransactionsDao()
            ),
            transactionRepo = TransactionRepositoryImpl(
                dao = db.transactionDao(),
                queryBuilder = TransactionPagedQueryBuilder(FtsQueryFormatter()),
                db = db,
                applicationScope = TestScope(),
                currencyInfo = currencyInfo,
                numberFormatter = JdkNumberFormatter(currencyInfo),
                dateFormatter = JdkDateFormatter()
            )
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun movingFundsIn_savesTheLinkedNoteWithTheSameTextAsBefore() = runTest {
        val cycleId = db.budgetCycleDao().upsert(
            BudgetCycleEntity(
                startDate = LocalDate(2026, 1, 1),
                endDate = LocalDate(2026, 1, 31),
                budget = 1_000L,
                currencyCode = "INR"
            )
        ).single()
        val pileId = db.moneyPileDao().upsert(pile(name = "Trip to 'Goa'")).single()

        val result = repo.movePileFund(
            pileId = pileId,
            amount = 250.0,
            movement = FundMovement.IN,
            timestamp = LocalDateTime(2026, 1, 10, 12, 0),
            cycleId = cycleId
        )

        assertThat(result).isInstanceOf(Result.Success::class.java)
        val notes = db.queryAllBlocking("SELECT note FROM transaction_table") { it.getText(0) }
        assertThat(notes).containsExactly("Contribution to 'Trip to 'Goa''")
    }

    private fun pile(name: String) = MoneyPileEntity(
        name = name,
        icon = PileIcon.entries.first(),
        color = 0,
        contributionMode = PileContributionMode.FROM_BALANCE,
        reminderCadence = PileReminderCadence.entries.first(),
        reminderBehavior = PileReminderBehavior.entries.first(),
        reminderAmount = null,
        locked = false,
        currencyCode = "INR",
        targetAmount = null,
        targetRemainingAmount = null,
        targetDate = null,
        createdTimestamp = LocalDateTime(2026, 1, 1, 0, 0),
        completionTimestamp = null,
        nextReminderTimestamp = null
    )
}
