package dev.ridill.oar.moneyPiles.data.repository

import dev.ridill.oar.core.data.db.withWriteTransaction
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.error_pile_not_found
import dev.ridill.oar.shared.resources.error_unknown
import dev.ridill.oar.shared.resources.pile_tx_linked_tx_note
import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.domain.model.BasicError
import dev.ridill.oar.core.domain.model.FundMovement
import dev.ridill.oar.core.domain.model.Result
import dev.ridill.oar.core.domain.model.RootError
import dev.ridill.oar.core.domain.model.UiText
import dev.ridill.oar.core.domain.util.logW
import dev.ridill.oar.core.domain.util.rethrowIfCoroutineCancellation
import dev.ridill.oar.moneyPiles.domain.model.ContributionSource
import dev.ridill.oar.moneyPiles.domain.model.MoneyPileDetails
import dev.ridill.oar.moneyPiles.domain.model.PileContributionMode
import dev.ridill.oar.moneyPiles.domain.repository.MoneyPileRepository
import dev.ridill.oar.moneyPiles.domain.repository.PileFundMovementError
import dev.ridill.oar.moneyPiles.domain.repository.PileFundMovementRepository
import dev.ridill.oar.moneyPiles.domain.repository.PileFundMovementThrowable
import dev.ridill.oar.transactions.domain.repository.TransactionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDateTime
import org.jetbrains.compose.resources.getString

class PileFundMovementRepositoryImpl(
    private val db: OarDatabase,
    private val pileRepo: MoneyPileRepository,
    private val transactionRepo: TransactionRepository,
) : PileFundMovementRepository {
    override fun getPileById(id: Long): Flow<MoneyPileDetails?> = pileRepo
        .getPileDetailsFlow(id)

    override suspend fun movePileFund(
        pileId: Long,
        amount: Double,
        movement: FundMovement,
        timestamp: LocalDateTime,
        cycleId: Long
    ): Result<Unit, RootError> = withContext(Dispatchers.IO) {
        try {
            db.withWriteTransaction {
                val pile = pileRepo.getPileDetails(pileId)
                    ?: throw PileFundMovementThrowable(PileFundMovementError.PileNotFound)
                var linkedTxId: Long? = null
                // Only add linked transaction if movement is into pile, and contribution mode is from balance
                if (movement == FundMovement.IN && pile.contributionMode == PileContributionMode.FROM_BALANCE) {
                    linkedTxId = transactionRepo.saveTransaction(
                        cycleId = cycleId,
                        amount = amount,
                        note = getString(Res.string.pile_tx_linked_tx_note, pile.name),
                        timestamp = timestamp,
                        type = FundMovement.OUT,
                        excluded = false,
                        currency = pile.currency,
                    ).id
                }

                pileRepo.addEntryToPile(
                    pileId = pileId,
                    amount = amount,
                    movement = movement,
                    source = ContributionSource.MANUAL,
                    timestamp = timestamp,
                    transactionId = linkedTxId
                )

                Result.Success(Unit)
            }
        } catch (_: PileFundMovementThrowable) {
            logW { "Move fund failed, pile $pileId not found" }
            Result.Error(
                PileFundMovementError.PileNotFound,
                UiText.StringResource(Res.string.error_pile_not_found, isErrorText = true)
            )
        } catch (t: Throwable) {
            t.rethrowIfCoroutineCancellation()
            logW { "Move fund failed for pile $pileId: ${t::class.simpleName}" }
            Result.Error(BasicError.UNKNOWN, UiText.StringResource(Res.string.error_unknown))
        }
    }
}
