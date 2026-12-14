package dev.ridill.oar.core.ui.resources

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import dev.ridill.oar.R
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.aggregate_type_balanced
import dev.ridill.oar.shared.resources.aggregate_type_credit
import dev.ridill.oar.shared.resources.aggregate_type_debit
import dev.ridill.oar.core.ui.theme.NegativeRed
import dev.ridill.oar.core.ui.theme.PositiveGreen
import dev.ridill.oar.folders.domain.model.AggregateType
import org.jetbrains.compose.resources.StringResource

val AggregateType.labelRes: StringResource
    get() = when (this) {
        AggregateType.BALANCED -> Res.string.aggregate_type_balanced
        AggregateType.AGG_DEBIT -> Res.string.aggregate_type_debit
        AggregateType.AGG_CREDIT -> Res.string.aggregate_type_credit
    }

@get:DrawableRes
val AggregateType.iconRes: Int
    get() = when (this) {
        AggregateType.BALANCED -> R.drawable.ic_rounded_arrow_up_down
        AggregateType.AGG_DEBIT -> R.drawable.ic_rounded_arrow_up_right
        AggregateType.AGG_CREDIT -> R.drawable.ic_rounded_arrow_down_left
    }

val AggregateType.color: Color
    get() = when (this) {
        AggregateType.BALANCED -> Color.Unspecified
        AggregateType.AGG_DEBIT -> NegativeRed
        AggregateType.AGG_CREDIT -> PositiveGreen
    }
