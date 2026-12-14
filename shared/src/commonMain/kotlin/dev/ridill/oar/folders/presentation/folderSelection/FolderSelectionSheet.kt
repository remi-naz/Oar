package dev.ridill.oar.folders.presentation.folderSelection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.ridill.oar.shared.resources.ic_outlined_folder
import dev.ridill.oar.shared.resources.ic_outlined_folder_add
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.action_confirm
import dev.ridill.oar.shared.resources.cd_create_new_folder
import dev.ridill.oar.shared.resources.clear_selection
import dev.ridill.oar.shared.resources.create_new_folder
import dev.ridill.oar.shared.resources.search_folder
import dev.ridill.oar.shared.resources.select_folder
import dev.ridill.oar.core.domain.util.DatePattern
import dev.ridill.oar.core.ui.components.ExcludedIconSmall
import dev.ridill.oar.core.ui.components.ListItemLeadingContentContainer
import dev.ridill.oar.core.ui.components.ListSearchSheetContent
import dev.ridill.oar.core.ui.theme.spacing
import dev.ridill.oar.core.ui.util.exclusionGraphicsLayer
import dev.ridill.oar.core.ui.util.format
import dev.ridill.oar.folders.domain.model.Folder
import org.jetbrains.compose.resources.vectorResource

@Composable
fun FolderSelectionSheet(
    queryState: TextFieldState,
    foldersListLazyPagingItems: LazyPagingItems<Folder>,
    selectedId: Long?,
    onFolderSelect: (Long) -> Unit,
    onCreateNewClick: () -> Unit,
    onClearSelectionClick: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    ListSearchSheetContent(
        title = stringResource(Res.string.select_folder),
        inputState = queryState,
        placeholder = stringResource(Res.string.search_folder),
        modifier = modifier,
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
        stickyHeader(
            key = "ClearSelection",
            contentType = "ClearSelection"
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MaterialTheme.spacing.medium)
            ) {
                TextButton(
                    onClick = onClearSelectionClick,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                ) {
                    Text(
                        text = stringResource(Res.string.clear_selection),
                        textDecoration = TextDecoration.Underline
                    )
                }
            }
        }
        item(
            key = "CreateNewFolderItem",
            contentType = "CreateNewFolderItem"
        ) {
            NewFolderItem(
                onClick = onCreateNewClick,
                modifier = Modifier
                    .animateItem()
            )
        }
        items(
            count = foldersListLazyPagingItems.itemCount,
            key = foldersListLazyPagingItems.itemKey { it.id },
            contentType = foldersListLazyPagingItems.itemContentType { "FolderCard" }
        ) { index ->
            foldersListLazyPagingItems[index]?.let { folder ->
                FolderSelectionCard(
                    name = folder.name,
                    excluded = folder.excluded,
                    onClick = { onFolderSelect(folder.id) },
                    createdTimestamp = folder.createdTimestamp.format(DatePattern.MediumDate),
                    selected = folder.id == selectedId,
                    modifier = Modifier
                        .animateItem()
                )
            }
        }
    }
}

@Composable
private fun NewFolderItem(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ListItem(
        onClick = onClick,
        modifier = modifier,
        trailingContent = {
            Icon(
                imageVector = vectorResource(Res.drawable.ic_outlined_folder_add),
                contentDescription = stringResource(Res.string.cd_create_new_folder)
            )
        },
        colors = ListItemDefaults.colors(
            containerColor = BottomSheetDefaults.ContainerColor
        ),
        elevation = ListItemDefaults.elevation(BottomSheetDefaults.Elevation),
    ) {
        Text(stringResource(Res.string.create_new_folder))
    }
}

@Composable
private fun FolderSelectionCard(
    name: String,
    excluded: Boolean,
    selected: Boolean,
    createdTimestamp: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ListItem(
        onClick = onClick,
        modifier = Modifier
            .exclusionGraphicsLayer(excluded)
            .then(modifier),
        leadingContent = {
            ListItemLeadingContentContainer(
                containerColor = MaterialTheme.colorScheme.tertiary
            ) {
                Icon(
                    imageVector = vectorResource(Res.drawable.ic_outlined_folder),
                    contentDescription = null
                )
            }
        },
        supportingContent = { Text(createdTimestamp) },
        colors = ListItemDefaults.colors(
            containerColor = if (selected) MaterialTheme.colorScheme.surfaceContainerHigh
            else BottomSheetDefaults.ContainerColor
        ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
        ) {
            if (excluded) {
                ExcludedIconSmall()
            }
            Text(
                text = name,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}