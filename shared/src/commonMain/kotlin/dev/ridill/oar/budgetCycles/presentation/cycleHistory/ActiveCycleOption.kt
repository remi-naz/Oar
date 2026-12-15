package dev.ridill.oar.budgetCycles.presentation.cycleHistory

import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.change_base_currency
import dev.ridill.oar.shared.resources.ic_outlined_exchange
import dev.ridill.oar.shared.resources.ic_outlined_money_security
import dev.ridill.oar.shared.resources.update_budget
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

internal enum class ActiveCycleOption(
    val iconRes: DrawableResource,
    val labelRes: StringResource
) {
    UPDATE_BUDGET(
        iconRes = Res.drawable.ic_outlined_money_security,
        labelRes = Res.string.update_budget
    ),
    CHANGE_BASE_CURRENCY(
        iconRes = Res.drawable.ic_outlined_exchange,
        labelRes = Res.string.change_base_currency
    )
}