package dev.ridill.oar.schedules.presentation.addEditSchedule

import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.delete
import dev.ridill.oar.shared.resources.ic_outlined_delete
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

enum class AddEditScheduleOption(
    val labelRes: StringResource,
    val iconRes: DrawableResource
) {
    DELETE(
        labelRes = Res.string.delete,
        iconRes = Res.drawable.ic_outlined_delete
    )
}
