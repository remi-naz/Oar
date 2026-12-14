package dev.ridill.oar.core.ui.resources

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import dev.ridill.oar.R
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.part_of_day_afternoon
import dev.ridill.oar.shared.resources.part_of_day_evening
import dev.ridill.oar.shared.resources.part_of_day_morning
import dev.ridill.oar.shared.resources.part_of_day_noon
import dev.ridill.oar.shared.resources.transaction_type_label_credit
import dev.ridill.oar.shared.resources.transaction_type_label_debit
import dev.ridill.oar.core.domain.model.FundMovement
import dev.ridill.oar.core.domain.util.PartOfDay
import dev.ridill.oar.core.ui.theme.NegativeRed
import dev.ridill.oar.core.ui.theme.PositiveGreen
import org.jetbrains.compose.resources.StringResource

@get:DrawableRes
val FundMovement.iconRes: Int
    get() = when (this) {
        FundMovement.IN -> R.drawable.ic_arrow_bottom_right
        FundMovement.OUT -> R.drawable.ic_arrow_top_right
    }

val FundMovement.color: Color
    get() = when (this) {
        FundMovement.IN -> PositiveGreen
        FundMovement.OUT -> NegativeRed
    }

val FundMovement.creditOrDebitLabel: StringResource
    get() = when (this) {
        FundMovement.IN -> Res.string.transaction_type_label_credit
        FundMovement.OUT -> Res.string.transaction_type_label_debit
    }

val PartOfDay.labelRes: StringResource
    get() = when (this) {
        PartOfDay.MORNING -> Res.string.part_of_day_morning
        PartOfDay.NOON -> Res.string.part_of_day_noon
        PartOfDay.AFTERNOON -> Res.string.part_of_day_afternoon
        PartOfDay.EVENING -> Res.string.part_of_day_evening
    }
