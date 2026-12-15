package dev.ridill.oar.transactions.presentation.amountTransformation

import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.amount_transformation_label_divide_by
import dev.ridill.oar.shared.resources.amount_transformation_label_multiplier
import dev.ridill.oar.shared.resources.amount_transformation_label_percent
import org.jetbrains.compose.resources.StringResource

internal enum class AmountTransformation(
    val labelRes: StringResource,
    val symbol: String
) {
    DIVIDE_BY(Res.string.amount_transformation_label_divide_by, "/"),
    MULTIPLIER(Res.string.amount_transformation_label_multiplier, "x"),
    PERCENT(Res.string.amount_transformation_label_percent, "%")
}