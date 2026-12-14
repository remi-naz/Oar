package dev.ridill.oar.schedules.presentation.addEditSchedule

import androidx.annotation.DrawableRes
import dev.ridill.oar.R
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.delete
import org.jetbrains.compose.resources.StringResource

enum class AddEditScheduleOption(
    val labelRes: StringResource,
    @param:DrawableRes val iconRes: Int
) {
    DELETE(
        labelRes = Res.string.delete,
        iconRes = R.drawable.ic_outlined_delete
    )
}
