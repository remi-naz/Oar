package dev.ridill.oar.folders.presentation.folderDetails

import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.action_delete
import dev.ridill.oar.shared.resources.folder_multi_select_option_remove_from_this_folder
import dev.ridill.oar.shared.resources.ic_outlined_delete
import dev.ridill.oar.shared.resources.ic_outlined_folder_export
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

enum class FolderTransactionsMultiSelectionOption(
    val iconRes: DrawableResource,
    val labelRes: StringResource
) {
    DELETE(
        iconRes = Res.drawable.ic_outlined_delete,
        labelRes = Res.string.action_delete
    ),
    REMOVE_FROM_FOLDERS(
        iconRes = Res.drawable.ic_outlined_folder_export,
        labelRes = Res.string.folder_multi_select_option_remove_from_this_folder
    ),
}