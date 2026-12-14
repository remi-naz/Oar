package dev.ridill.oar.transactions.presentation.addEditTransaction

import androidx.annotation.DrawableRes
import dev.ridill.oar.R
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.create_schedule_from_transaction
import dev.ridill.oar.shared.resources.delete
import dev.ridill.oar.shared.resources.duplicate
import org.jetbrains.compose.resources.StringResource

enum class AddEditTxOption(
    val labelRes: StringResource,
    @param:DrawableRes val iconRes: Int
) {
    DELETE(
        labelRes = Res.string.delete,
        iconRes = R.drawable.ic_outlined_delete
    ),
    CREATE_SCHEDULE_FROM_TRANSACTION(
        labelRes = Res.string.create_schedule_from_transaction,
        iconRes = R.drawable.ic_rounded_calendar_entries
    ),
    DUPLICATE(
        labelRes = Res.string.duplicate,
        iconRes = R.drawable.ic_outlined_duplicate
    ),
}