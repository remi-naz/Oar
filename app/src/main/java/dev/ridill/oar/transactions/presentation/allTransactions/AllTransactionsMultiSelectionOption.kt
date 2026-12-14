package dev.ridill.oar.transactions.presentation.allTransactions

import androidx.annotation.DrawableRes
import dev.ridill.oar.R
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.action_delete
import dev.ridill.oar.shared.resources.all_transactions_multi_selection_option_add_to_folder
import dev.ridill.oar.shared.resources.all_transactions_multi_selection_option_aggregate_together
import dev.ridill.oar.shared.resources.all_transactions_multi_selection_option_assign_tag
import dev.ridill.oar.shared.resources.all_transactions_multi_selection_option_change_cycle
import dev.ridill.oar.shared.resources.all_transactions_multi_selection_option_mark_excluded
import dev.ridill.oar.shared.resources.all_transactions_multi_selection_option_remove_from_folders
import dev.ridill.oar.shared.resources.all_transactions_multi_selection_option_remove_tag
import dev.ridill.oar.shared.resources.all_transactions_multi_selection_option_un_mark_excluded
import org.jetbrains.compose.resources.StringResource

enum class AllTransactionsMultiSelectionOption(
    @DrawableRes val iconRes: Int,
    val labelRes: StringResource
) {
    DELETE(
        iconRes = R.drawable.ic_outlined_delete,
        labelRes = Res.string.action_delete
    ),
    CHANGE_CYCLE(
        iconRes = R.drawable.ic_outlined_cycle,
        labelRes = Res.string.all_transactions_multi_selection_option_change_cycle
    ),
    ASSIGN_TAG(
        iconRes = R.drawable.ic_outlined_tag,
        labelRes = Res.string.all_transactions_multi_selection_option_assign_tag
    ),
    REMOVE_TAG(
        iconRes = R.drawable.ic_outlined_tag_remove,
        labelRes = Res.string.all_transactions_multi_selection_option_remove_tag
    ),
    EXCLUDE_FROM_EXPENDITURE(
        iconRes = R.drawable.ic_excluded,
        labelRes = Res.string.all_transactions_multi_selection_option_mark_excluded
    ),
    INCLUDE_IN_EXPENDITURE(
        iconRes = R.drawable.ic_outlined_add_circle,
        labelRes = Res.string.all_transactions_multi_selection_option_un_mark_excluded
    ),
    ADD_TO_FOLDER(
        iconRes = R.drawable.ic_outlined_folder_import,
        labelRes = Res.string.all_transactions_multi_selection_option_add_to_folder
    ),
    REMOVE_FROM_FOLDERS(
        iconRes = R.drawable.ic_outlined_folder_export,
        labelRes = Res.string.all_transactions_multi_selection_option_remove_from_folders
    ),
    AGGREGATE_TOGETHER(
        iconRes = R.drawable.ic_outlined_summation_circle,
        labelRes = Res.string.all_transactions_multi_selection_option_aggregate_together
    )
}