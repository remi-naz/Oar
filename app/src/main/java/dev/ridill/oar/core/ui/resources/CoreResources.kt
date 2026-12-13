package dev.ridill.oar.core.ui.resources

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import dev.ridill.oar.R
import dev.ridill.oar.core.domain.model.FundMovement
import dev.ridill.oar.core.domain.util.PartOfDay
import dev.ridill.oar.core.ui.theme.NegativeRed
import dev.ridill.oar.core.ui.theme.PositiveGreen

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

@get:StringRes
val FundMovement.creditOrDebitLabel: Int
    get() = when (this) {
        FundMovement.IN -> R.string.transaction_type_label_credit
        FundMovement.OUT -> R.string.transaction_type_label_debit
    }

@get:StringRes
val PartOfDay.labelRes: Int
    get() = when (this) {
        PartOfDay.MORNING -> R.string.part_of_day_morning
        PartOfDay.NOON -> R.string.part_of_day_noon
        PartOfDay.AFTERNOON -> R.string.part_of_day_afternoon
        PartOfDay.EVENING -> R.string.part_of_day_evening
    }
