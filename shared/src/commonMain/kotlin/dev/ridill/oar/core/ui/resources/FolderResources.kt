package dev.ridill.oar.core.ui.resources

import androidx.compose.ui.graphics.Color
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.aggregate_type_balanced
import dev.ridill.oar.shared.resources.aggregate_type_credit
import dev.ridill.oar.shared.resources.aggregate_type_debit
import dev.ridill.oar.core.ui.theme.NegativeRed
import dev.ridill.oar.core.ui.theme.PositiveGreen
import dev.ridill.oar.folders.domain.model.AggregateType
import dev.ridill.oar.shared.resources.ic_rounded_arrow_down_left
import dev.ridill.oar.shared.resources.ic_rounded_arrow_up_down
import dev.ridill.oar.shared.resources.ic_rounded_arrow_up_right
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

val AggregateType.labelRes: StringResource
    get() = when (this) {
        AggregateType.BALANCED -> Res.string.aggregate_type_balanced
        AggregateType.AGG_DEBIT -> Res.string.aggregate_type_debit
        AggregateType.AGG_CREDIT -> Res.string.aggregate_type_credit
    }

internal val AggregateType.iconRes: DrawableResource
    get() = when (this) {
        AggregateType.BALANCED -> Res.drawable.ic_rounded_arrow_up_down
        AggregateType.AGG_DEBIT -> Res.drawable.ic_rounded_arrow_up_right
        AggregateType.AGG_CREDIT -> Res.drawable.ic_rounded_arrow_down_left
    }

internal val AggregateType.color: Color
    get() = when (this) {
        AggregateType.BALANCED -> Color.Unspecified
        AggregateType.AGG_DEBIT -> NegativeRed
        AggregateType.AGG_CREDIT -> PositiveGreen
    }
