package dev.ridill.oar.folders.presentation.folderDetails

import androidx.annotation.DrawableRes
import dev.ridill.oar.R
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.action_delete
import dev.ridill.oar.shared.resources.folder_multi_select_option_remove_from_this_folder
import org.jetbrains.compose.resources.StringResource

enum class FolderTransactionsMultiSelectionOption(
    @DrawableRes val iconRes: Int,
    val labelRes: StringResource
) {
    DELETE(
        iconRes = R.drawable.ic_outlined_delete,
        labelRes = Res.string.action_delete
    ),
    REMOVE_FROM_FOLDERS(
        iconRes = R.drawable.ic_outlined_folder_export,
        labelRes = Res.string.folder_multi_select_option_remove_from_this_folder
    ),
}