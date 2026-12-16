package dev.ridill.oar.moneyPiles.data.repository

import dev.ridill.oar.budgetCycles.data.local.entity.BudgetCycleEntity
import dev.ridill.oar.core.data.db.FtsQueryFormatter
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.data.db.inMemoryOarDatabase
import dev.ridill.oar.core.data.db.queryAllBlocking
import dev.ridill.oar.core.data.service.PlatformFormatting
import dev.ridill.oar.core.domain.model.FundMovement
import dev.ridill.oar.core.domain.model.Result
import dev.ridill.oar.moneyPiles.data.local.entity.MoneyPileEntity
import dev.ridill.oar.moneyPiles.domain.model.PileContributionMode
import dev.ridill.oar.moneyPiles.domain.model.PileIcon
import dev.ridill.oar.moneyPiles.domain.model.PileReminderBehavior
import dev.ridill.oar.moneyPiles.domain.model.PileReminderCadence
import dev.ridill.oar.transactions.data.local.TransactionPagedQueryBuilder
import dev.ridill.oar.transactions.data.repository.TransactionRepositoryImpl
import dev.ridill.oar.util.PlatformTest
import dev.ridill.oar.util.assertThat
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

/**
 * Moving funds into a pile that contributes from the balance saves a linked transaction whose
 * note is the localized `pile_tx_linked_tx_note`. Its text must match the notes already stored.
 */
class PileFundMovementRepositoryImplTest : PlatformTest() {

    private lateinit var db: OarDatabase
    private lateinit var repo: PileFundMovementRepositoryImpl

    @BeforeTest
    fun setUp() {
        db = inMemoryOarDatabase()

        val currencyInfo = PlatformFormatting.currencyInfoProvider()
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
                numberFormatter = PlatformFormatting.numberFormatter("en-US"),
                dateFormatter = PlatformFormatting.dateFormatter("en-US")
            )
        )
    }

    @AfterTest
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

        assertThat(result).isInstanceOf(Result.Success::class)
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
