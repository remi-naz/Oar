package dev.ridill.oar.transactions.presentation.allTransactions

import androidx.annotation.DrawableRes
import dev.ridill.oar.R
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.all
import dev.ridill.oar.shared.resources.credits
import dev.ridill.oar.shared.resources.debits
import org.jetbrains.compose.resources.StringResource
import dev.ridill.oar.core.domain.model.FundMovement

enum class TransactionTypeFilter(
    @DrawableRes val iconRes: Int,
    val labelRes: StringResource
) {
    DEBITS(R.drawable.ic_rounded_arrow_down_left, Res.string.debits),
    ALL(R.drawable.ic_rounded_arrow_up_down, Res.string.all),
    CREDITS(R.drawable.ic_rounded_arrow_up_right, Res.string.credits);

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