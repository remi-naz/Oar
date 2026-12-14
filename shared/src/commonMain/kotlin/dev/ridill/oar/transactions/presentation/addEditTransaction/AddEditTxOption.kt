package dev.ridill.oar.transactions.presentation.addEditTransaction

import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.create_schedule_from_transaction
import dev.ridill.oar.shared.resources.delete
import dev.ridill.oar.shared.resources.duplicate
import dev.ridill.oar.shared.resources.ic_outlined_delete
import dev.ridill.oar.shared.resources.ic_outlined_duplicate
import dev.ridill.oar.shared.resources.ic_rounded_calendar_entries
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

enum class AddEditTxOption(
    val labelRes: StringResource,
    val iconRes: DrawableResource
) {
    DELETE(
        labelRes = Res.string.delete,
        iconRes = Res.drawable.ic_outlined_delete
    ),
    CREATE_SCHEDULE_FROM_TRANSACTION(
        labelRes = Res.string.create_schedule_from_transaction,
        iconRes = Res.drawable.ic_rounded_calendar_entries
    ),
    DUPLICATE(
        labelRes = Res.string.duplicate,
        iconRes = Res.drawable.ic_outlined_duplicate
    ),
}