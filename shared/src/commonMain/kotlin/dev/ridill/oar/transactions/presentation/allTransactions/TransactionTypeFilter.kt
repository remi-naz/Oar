package dev.ridill.oar.transactions.presentation.allTransactions

import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.all
import dev.ridill.oar.shared.resources.credits
import dev.ridill.oar.shared.resources.debits
import dev.ridill.oar.shared.resources.ic_rounded_arrow_down_left
import dev.ridill.oar.shared.resources.ic_rounded_arrow_up_down
import dev.ridill.oar.shared.resources.ic_rounded_arrow_up_right
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import dev.ridill.oar.core.domain.model.FundMovement

enum class TransactionTypeFilter(
    val iconRes: DrawableResource,
    val labelRes: StringResource
) {
    DEBITS(Res.drawable.ic_rounded_arrow_down_left, Res.string.debits),
    ALL(Res.drawable.ic_rounded_arrow_up_down, Res.string.all),
    CREDITS(Res.drawable.ic_rounded_arrow_up_right, Res.string.credits);

    companion object {
        fun mapToTransactionType(
            filter: TransactionTypeFilter
        ): FundMovement? = when (filter) {
            DEBITS -> FundMovement.OUT
            CREDITS -> FundMovement.IN
            ALL -> null
        }
    }
}