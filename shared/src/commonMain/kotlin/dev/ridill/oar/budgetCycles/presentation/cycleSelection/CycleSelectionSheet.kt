package dev.ridill.oar.budgetCycles.presentation.cycleSelection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.action_confirm
import dev.ridill.oar.shared.resources.destination_budget_cycle_selection
import dev.ridill.oar.shared.resources.search_cycle
import dev.ridill.oar.budgetCycles.domain.model.CycleSelector
import dev.ridill.oar.core.ui.components.ListSearchSheetContent
import dev.ridill.oar.core.ui.theme.spacing
import dev.ridill.oar.core.ui.util.formatDateRange

@Composable
fun CycleSelectionSheet(
    queryState: TextFieldState,
    cyclesLazyPagingItems: LazyPagingItems<CycleSelector>,
    selectedId: Long?,
    onCycleSelect: (Long) -> Unit,
    onConfirm: () -> Unit
) {
    ListSearchSheetContent(
        inputState = queryState,
        title = stringResource(Res.string.destination_budget_cycle_selection),
        placeholder = stringResource(Res.string.search_cycle),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        additionalEndContent = {
            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MaterialTheme.spacing.medium)
            ) {
                Text(stringResource(Res.string.action_confirm))
            }
        }
    ) {
        items(
            count = cyclesLazyPagingItems.itemCount,
            key = cyclesLazyPagingItems.itemKey { it.id },
            contentType = cyclesLazyPagingItems.itemContentType { CycleSelector::class }
        ) { index ->
            cyclesLazyPagingItems[index]?.let { cycle ->
                CycleSelectionItem(
                    description = formatDateRange(cycle.startDate, cycle.endDate),
                    selected = cycle.id == selectedId,
                    onClick = { onCycleSelect(cycle.id) },
                    modifier = Modifier
                        .fillParentMaxWidth()
                        .animateItem()
                )
            }
        }
    }
}

@Composable
private fun CycleSelectionItem(
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ListItem(
        onClick = onClick,
        modifier = modifier,
        colors = ListItemDefaults.colors(
            containerColor = if (selected) MaterialTheme.colorScheme.surfaceContainerHigh
            else BottomSheetDefaults.ContainerColor
        ),
    ) {
        Text(description)
    }
}