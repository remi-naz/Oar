package dev.ridill.oar.budgetCycles.presentation.cycleHistory

import androidx.annotation.DrawableRes
import dev.ridill.oar.R
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.change_base_currency
import dev.ridill.oar.shared.resources.update_budget
import org.jetbrains.compose.resources.StringResource

enum class ActiveCycleOption(
    @DrawableRes val iconRes: Int,
    val labelRes: StringResource
) {
    UPDATE_BUDGET(
        iconRes = R.drawable.ic_outlined_money_security,
        labelRes = Res.string.update_budget
    ),
    CHANGE_BASE_CURRENCY(
        iconRes = R.drawable.ic_outlined_exchange,
        labelRes = Res.string.change_base_currency
    )
}