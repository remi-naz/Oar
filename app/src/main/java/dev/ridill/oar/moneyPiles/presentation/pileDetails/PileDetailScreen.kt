package dev.ridill.oar.moneyPiles.presentation.pileDetails

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.nestedscroll.nestedScroll
import dev.ridill.oar.shared.resources.ic_outlined_delete
import dev.ridill.oar.shared.resources.ic_outlined_edit
import dev.ridill.oar.shared.resources.ic_outlined_notification_bell
import dev.ridill.oar.shared.resources.ic_outlined_notification_bell_off
import dev.ridill.oar.shared.resources.ic_outlined_sweep
import dev.ridill.oar.shared.resources.ic_rounded_circle_lock
import dev.ridill.oar.shared.resources.ic_rounded_more_vert
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.cd_delete_pile
import dev.ridill.oar.shared.resources.cd_edit_pile
import dev.ridill.oar.shared.resources.cd_more_options
import dev.ridill.oar.shared.resources.cd_sweep_out_pile
import dev.ridill.oar.shared.resources.completed_on
import dev.ridill.oar.shared.resources.delete
import dev.ridill.oar.shared.resources.destination_money_pile_details
import dev.ridill.oar.shared.resources.locked_entries_exist_message
import dev.ridill.oar.shared.resources.pile_action_add
import dev.ridill.oar.shared.resources.pile_action_withdraw
import dev.ridill.oar.shared.resources.pile_activity_label
import dev.ridill.oar.shared.resources.pile_goal_reached
import dev.ridill.oar.shared.resources.pile_locked
import dev.ridill.oar.shared.resources.pile_locked_banner_description
import dev.ridill.oar.shared.resources.pile_menu_hide_locked
import dev.ridill.oar.shared.resources.pile_menu_show_locked
import dev.ridill.oar.shared.resources.pile_no_goal_label
import dev.ridill.oar.shared.resources.pile_progress_label
import dev.ridill.oar.shared.resources.pile_projected_completion_label
import dev.ridill.oar.shared.resources.pile_remaining_label
import dev.ridill.oar.shared.resources.pile_reminder_auto_add
import dev.ridill.oar.shared.resources.pile_reminder_none
import dev.ridill.oar.shared.resources.pile_reminder_remind
import dev.ridill.oar.shared.resources.pile_saving_freely_label
import dev.ridill.oar.shared.resources.pile_transactions_empty_message
import dev.ridill.oar.shared.resources.show
import dev.ridill.oar.shared.resources.withdraw
import dev.ridill.oar.core.domain.model.Currency
import dev.ridill.oar.core.domain.model.FundMovement
import dev.ridill.oar.core.domain.util.DatePattern
import dev.ridill.oar.core.domain.util.DateUtil
import dev.ridill.oar.core.domain.util.orZero
import dev.ridill.oar.core.ui.components.AmountWithMovementIndicator
import dev.ridill.oar.core.ui.components.BackArrowButton
import dev.ridill.oar.core.ui.components.BodyMediumText
import dev.ridill.oar.core.ui.components.DisplaySmallText
import dev.ridill.oar.core.ui.components.ListLabel
import dev.ridill.oar.core.ui.components.OarPlainTooltip
import dev.ridill.oar.core.ui.components.OarScaffold
import dev.ridill.oar.core.ui.components.SnackbarController
import dev.ridill.oar.core.ui.components.SpacerExtraSmall
import dev.ridill.oar.core.ui.components.SpacerMedium
import dev.ridill.oar.core.ui.components.SpacerSmall
import dev.ridill.oar.core.ui.components.SwipeActionsContainer
import dev.ridill.oar.core.ui.components.VerticalNumberSpinnerContent
import dev.ridill.oar.core.ui.components.listEmptyIndicator
import dev.ridill.oar.core.ui.components.rememberSnackbarController
import dev.ridill.oar.core.ui.resources.color
import dev.ridill.oar.core.ui.resources.helpTextRes
import dev.ridill.oar.core.ui.resources.labelRes
import dev.ridill.oar.core.ui.theme.BorderWidthStandard
import dev.ridill.oar.core.ui.theme.IconSizeMedium
import dev.ridill.oar.core.ui.theme.OarTheme
import dev.ridill.oar.core.ui.theme.PaddingScrollEnd
import dev.ridill.oar.core.ui.theme.SelectableColorsList
import dev.ridill.oar.core.ui.theme.spacing
import dev.ridill.oar.core.ui.util.LocalCurrencyInfoProvider
import dev.ridill.oar.core.ui.util.excludeTop
import dev.ridill.oar.core.ui.util.format
import dev.ridill.oar.core.ui.util.formatCurrency
import dev.ridill.oar.core.ui.util.formatPercent
import dev.ridill.oar.core.ui.util.isEmpty
import dev.ridill.oar.core.ui.util.isNotEmpty
import dev.ridill.oar.core.ui.util.onlyTop
import dev.ridill.oar.core.ui.util.plus
import dev.ridill.oar.moneyPiles.domain.model.ContributionSource
import dev.ridill.oar.moneyPiles.domain.model.MoneyPileDetails
import dev.ridill.oar.moneyPiles.domain.model.PileContributionMode
import dev.ridill.oar.moneyPiles.domain.model.PileIcon
import dev.ridill.oar.moneyPiles.domain.model.PileReminderBehavior
import dev.ridill.oar.moneyPiles.domain.model.PileReminderCadence
import dev.ridill.oar.moneyPiles.domain.model.PileTransactionEntry
import dev.ridill.oar.moneyPiles.presentation.components.PileDeleteConfirmationDialog
import dev.ridill.oar.moneyPiles.presentation.components.PileIconIndicator
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PileDetailScreen(
    state: PileDetailState,
    actions: PileDetailActions,
    transactionPagingItems: LazyPagingItems<PileTransactionEntry>,
    navigateUp: () -> Unit,
    navigateToEditPile: () -> Unit,
    navigateToFundMovement: (FundMovement) -> Unit,
    navigateToSweepOut: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarController: SnackbarController = rememberSnackbarController(),
) {
    val pile = state.pile
    val topAppBarScrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    OarScaffold(
        isLoading = state.loading,
        topBar = {
            MediumFlexibleTopAppBar(
                title = { Text(stringResource(Res.string.destination_money_pile_details)) },
                navigationIcon = { BackArrowButton(onClick = navigateUp) },
                actions = {
                    if (!state.isComplete && pile != null) {
                        IconButton(onClick = navigateToEditPile) {
                            Icon(
                                imageVector = vectorResource(Res.drawable.ic_outlined_edit),
                                contentDescription = stringResource(Res.string.cd_edit_pile)
                            )
                        }
                    } else if (pile != null) {
                        IconButton(onClick = actions::onDeletePileClick) {
                            Icon(
                                imageVector = vectorResource(Res.drawable.ic_outlined_delete),
                                contentDescription = stringResource(Res.string.cd_delete_pile)
                            )
                        }
                    }

                    var showOptionsMenu by remember { mutableStateOf(false) }
                    IconButton(onClick = { showOptionsMenu = true }) {
                        Icon(
                            imageVector = vectorResource(Res.drawable.ic_rounded_more_vert),
                            contentDescription = stringResource(Res.string.cd_more_options)
                        )
                    }
                    DropdownMenu(
                        expanded = showOptionsMenu,
                        onDismissRequest = { showOptionsMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(
                                        if (state.includeLockedTransactions) Res.string.pile_menu_hide_locked
                                        else Res.string.pile_menu_show_locked
                                    )
                                )
                            },
                            onClick = {
                                actions.onIncludeLockedTransactionsToggle(!state.includeLockedTransactions)
                                showOptionsMenu = false
                            }
                        )
                    }
                },
                scrollBehavior = topAppBarScrollBehavior
            )
        },
        bottomBar = {
            if (!state.isComplete && pile != null) {
                PileActionsBar(
                    canWithdraw = state.canWithdraw,
                    onWithdrawClick = { navigateToFundMovement(FundMovement.OUT) },
                    onAddClick = { navigateToFundMovement(FundMovement.IN) },
                    onSweepOutClick = navigateToSweepOut,
                    modifier = Modifier
                        .padding(vertical = MaterialTheme.spacing.large)
                )
            }
        },
        snackbarController = snackbarController,
        modifier = modifier
            .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues.onlyTop()),
            contentPadding = paddingValues.excludeTop() + PaddingValues(bottom = PaddingScrollEnd)
        ) {
            pile?.let { pile ->
                item(
                    key = "PileHeader",
                    contentType = "PileHeader"
                ) {
                    PileHeroSection(
                        icon = pile.icon,
                        color = pile.color,
                        locked = pile.locked,
                        currency = pile.currency,
                        savedAmount = state.savedAmount,
                        progressState = state.progressState,
                        name = pile.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = MaterialTheme.spacing.medium)
                            .animateItem()
                    )
                }

                if (state.isComplete) {
                    item(
                        key = "PileCompletedBanner",
                        contentType = "PileCompletedBanner",
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem(),
                            contentAlignment = Alignment.Center
                        ) {
                            PileCompletedBanner(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = MaterialTheme.spacing.medium)
                                    .padding(top = MaterialTheme.spacing.small)
                            )
                        }
                    }
                }

                if (!state.isComplete) {
                    item(
                        key = "PileStatRow",
                        contentType = "PileStatRow"
                    ) {
                        PileStatRow(
                            progressPercent = state.progressFraction,
                            projectedCompletion = state.projectedCompletion,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = MaterialTheme.spacing.medium)
                                .padding(top = MaterialTheme.spacing.medium)
                                .animateItem()
                        )
                    }

                    item(
                        key = "PileReminderRow",
                        contentType = "PileReminderRow",
                    ) {
                        PileReminderRow(
                            cadence = pile.reminderCadence,
                            reminderLabel = when {
                                pile.reminderCadence == PileReminderCadence.NO_REMIND ->
                                    stringResource(Res.string.pile_reminder_none)

                                pile.reminderBehavior == PileReminderBehavior.AUTO_ADD ->
                                    stringResource(
                                        Res.string.pile_reminder_auto_add,
                                        formatCurrency(
                                            pile.reminderAmount.orZero(),
                                            pile.currency
                                        ),
                                        stringResource(pile.reminderCadence.labelRes)
                                    )

                                else -> stringResource(
                                    Res.string.pile_reminder_remind,
                                    stringResource(pile.reminderCadence.labelRes)
                                )
                            },
                            modeHelpText = stringResource(pile.contributionMode.helpTextRes),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = MaterialTheme.spacing.medium)
                                .padding(top = MaterialTheme.spacing.small)
                                .animateItem()
                        )
                    }
                }
            }

            if (transactionPagingItems.isNotEmpty()) {
                stickyHeader(
                    key = "Div_Header_History",
                    contentType = "Divider",
                ) {
                    Column(
                        modifier = Modifier
                            .clickable {
                                actions.onIncludeLockedTransactionsToggle(!state.includeLockedTransactions)
                            }
                            .padding(horizontal = MaterialTheme.spacing.medium)
                            .padding(top = MaterialTheme.spacing.medium)
                            .animateItem()

                    ) {
                        ListLabel(
                            text = stringResource(Res.string.pile_activity_label),
                            modifier = Modifier
                                .fillMaxWidth()
                        )
                        SpacerExtraSmall()
                        HorizontalDivider()
                    }
                }

                items(
                    count = transactionPagingItems.itemCount,
                    key = transactionPagingItems.itemKey { it.id },
                    contentType = transactionPagingItems.itemContentType { PileTransactionEntry::class },
                ) { index ->
                    transactionPagingItems[index]?.let { item ->
                        PileHistoryItem(
                            source = item.contributionSource,
                            movement = item.movement,
                            amount = item.amount,
                            timestamp = item.timestamp,
                            currency = pile?.currency ?: LocalCurrencyInfoProvider.current.deviceCurrency,
                            onDelete = { actions.onTransactionDelete(item.id) },
                            onActionRevealed = actions::onTransactionActionRevealed,
                            locked = item.locked || state.isComplete,
                            modifier = Modifier
                                .animateItem()
                        )
                    }
                }
            }

            if (state.includeLockedTransactions.not() && state.lockedEntriesExist) {
                item(
                    key = "locked_entries_exist_indicator",
                    contentType = "locked_entries_exist_indicator",
                ) {
                    LockedEntriesExistIndicator(
                        onShowClick = { actions.onIncludeLockedTransactionsToggle(true) },
                        modifier = Modifier
                            .animateItem()
                    )
                }
            }

            listEmptyIndicator(
                isListEmpty = transactionPagingItems.isEmpty(),
                messageRes = Res.string.pile_transactions_empty_message
            )
        }
    }

    if (state.showDeleteConfirmation) {
        PileDeleteConfirmationDialog(
            onConfirm = actions::onDeletePileConfirm,
            onDismiss = actions::onDeletePileConfirmationDismiss,
        )
    }
}

@Composable
private fun PileHeroSection(
    icon: PileIcon,
    color: Color,
    locked: Boolean,
    currency: Currency,
    savedAmount: Double,
    progressState: PileProgressState,
    name: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            PileIconIndicator(
                icon = icon,
                color = color,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .size(PileHeroAvatarSize)
            )

            if (locked) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier.size(PileLockBadgeSize)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = vectorResource(Res.drawable.ic_rounded_circle_lock),
                            contentDescription = stringResource(Res.string.pile_locked),
                            modifier = Modifier.size(IconSizeMedium)
                        )
                    }
                }
            }
        }

        SpacerSmall()

        if (progressState !is PileProgressState.Completed) {
            VerticalNumberSpinnerContent(savedAmount) { amount ->
                DisplaySmallText(
                    text = formatCurrency(amount, currency),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Crossfade(progressState) { state ->
            BodyMediumText(
                text = when (state) {
                    is PileProgressState.AmountToGo -> stringResource(
                        Res.string.pile_remaining_label,
                        formatCurrency(state.amount, currency)
                    )

                    PileProgressState.GoalReached -> stringResource(Res.string.pile_goal_reached)
                    PileProgressState.SavingFreely -> stringResource(Res.string.pile_saving_freely_label)
                    is PileProgressState.Completed -> stringResource(
                        Res.string.completed_on,
                        state.timestamp.format(DatePattern.LongDate)
                    )
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        SpacerMedium()

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = MaterialTheme.shapes.medium,
        ) {
            BodyMediumText(
                text = name,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(
                        horizontal = MaterialTheme.spacing.medium,
                        vertical = MaterialTheme.spacing.small,
                    )
            )
        }
    }
}

@Composable
private fun PileStatRow(
    progressPercent: Float?,
    projectedCompletion: LocalDate?,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        modifier = Modifier
            .fillMaxWidth()
            .then(modifier)
    ) {
        PileStatCard(
            label = stringResource(Res.string.pile_progress_label),
            value = progressPercent?.let { formatPercent(it) }
                ?: stringResource(Res.string.pile_no_goal_label),
            modifier = Modifier
                .fillMaxWidth(0.50f)
        )
        PileStatCard(
            label = stringResource(Res.string.pile_projected_completion_label),
            value = projectedCompletion?.format(DatePattern.MonthShortDayOrdinal)
                ?: stringResource(Res.string.pile_no_goal_label),
            modifier = Modifier
                .fillMaxWidth()
        )
    }
}

@Composable
private fun PileStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .padding(MaterialTheme.spacing.medium)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            SpacerExtraSmall()
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun PileReminderRow(
    cadence: PileReminderCadence,
    reminderLabel: String,
    modeHelpText: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            modifier = Modifier
                .padding(MaterialTheme.spacing.medium)
        ) {
            Icon(
                imageVector = if (cadence == PileReminderCadence.NO_REMIND) vectorResource(Res.drawable.ic_outlined_notification_bell_off)
                else vectorResource(Res.drawable.ic_outlined_notification_bell),
                contentDescription = null
            )
            Column {
                Text(
                    text = reminderLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = modeHelpText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PileActionsBar(
    canWithdraw: Boolean,
    onWithdrawClick: () -> Unit,
    onAddClick: () -> Unit,
    onSweepOutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface {
        Row(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MaterialTheme.spacing.medium)
                .then(modifier)
        ) {
            if (canWithdraw) {
                FilledTonalIconButton(
                    onClick = onSweepOutClick,
                    modifier = Modifier
                        .weight(0.5f)
                ) {
                    Icon(
                        imageVector = vectorResource(Res.drawable.ic_outlined_sweep),
                        contentDescription = stringResource(Res.string.cd_sweep_out_pile)
                    )
                }

                OutlinedButton(
                    onClick = onWithdrawClick,
                    modifier = Modifier.weight(1.5f)
                ) {
                    Text(stringResource(Res.string.withdraw))
                }
            }
            Button(
                onClick = onAddClick,
                modifier = Modifier.weight(2f)
            ) {
                Text(stringResource(Res.string.pile_action_add))
            }
        }
    }
}

@Composable
private fun PileHistoryItem(
    source: ContributionSource,
    movement: FundMovement,
    amount: Double,
    currency: Currency,
    timestamp: LocalDateTime,
    onDelete: () -> Unit,
    onActionRevealed: () -> Unit,
    locked: Boolean,
    modifier: Modifier = Modifier
) {
    var isRevealed by remember { mutableStateOf(false) }
    SwipeActionsContainer(
        isRevealed = isRevealed,
        onRevealedChange = { revealed ->
            isRevealed = revealed
            if (revealed) {
                onActionRevealed()
            }
        },
        actions = {
            OarPlainTooltip(
                tooltipText = stringResource(Res.string.delete)
            ) {
                IconButton(
                    onClick = {
                        onDelete()
                        isRevealed = false
                    },
                ) {
                    Icon(
                        imageVector = vectorResource(Res.drawable.ic_outlined_delete),
                        contentDescription = stringResource(Res.string.delete)
                    )
                }
            }
        },
        gesturesEnabled = !locked,
        modifier = Modifier
            .fillMaxWidth()
    ) {
        ListItem(
            modifier = modifier,
            supportingContent = {
                Text(timestamp.format(DatePattern.MonthShortDayOrdinal))
            },
            enabled = !locked,
            trailingContent = {
                AmountWithMovementIndicator(
                    value = formatCurrency(amount, currency),
                    movement = movement,
                )
            }
        ) {
            Text(
                text = stringResource(
                    if (source != ContributionSource.SWEEP_OUT && movement == FundMovement.OUT) Res.string.pile_action_withdraw
                    else source.labelRes
                ),
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

private val PileHeroAvatarSize = 88.dp
private val PileLockBadgeSize = 26.dp

@Composable
private fun LockedEntriesExistIndicator(
    onShowClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = MaterialTheme.shapes.small
    val contentColor = LocalContentColor.current
    Box(
        modifier = modifier
            .fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(MaterialTheme.spacing.medium)
                .drawWithCache {
                    val outline = shape.createOutline(size, layoutDirection, this)
                    onDrawBehind {
                        drawOutline(
                            outline = outline,
                            color = contentColor,
                            style = Stroke(
                                width = BorderWidthStandard.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                            )
                        )
                    }
                }
                .padding(horizontal = MaterialTheme.spacing.small)
        ) {
            Icon(
                imageVector = vectorResource(Res.drawable.ic_rounded_circle_lock),
                contentDescription = null
            )
            Text(
                text = stringResource(Res.string.locked_entries_exist_message),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .weight(1f, false)
            )

            TextButton(
                onClick = onShowClick
            ) {
                Text(stringResource(Res.string.show))
            }
        }
    }
}

@Composable
private fun PileCompletedBanner(
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        border = BorderStroke(
            width = BorderWidthStandard,
            color = MaterialTheme.colorScheme.tertiary,
        ),
        modifier = modifier
    ) {
        CompositionLocalProvider(
            LocalContentColor provides MaterialTheme.colorScheme.onTertiaryContainer
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
                modifier = Modifier
                    .padding(MaterialTheme.spacing.medium)
            ) {
                Icon(
                    imageVector = vectorResource(Res.drawable.ic_rounded_circle_lock),
                    contentDescription = null,
                    modifier = Modifier.size(IconSizeMedium)
                )
                Column {
                    Text(
                        text = stringResource(Res.string.pile_locked),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    SpacerExtraSmall()
                    Text(
                        text = stringResource(Res.string.pile_locked_banner_description),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun PreviewPileDetailScreen() {
    val transactionPagingItems = flowOf(
        PagingData.empty<PileTransactionEntry>()
    ).collectAsLazyPagingItems()

    OarTheme {
        PileDetailScreen(
            state = PileDetailState(
                pile = MoneyPileDetails(
                    id = 1L,
                    name = "Japan trip",
                    icon = PileIcon.Travel,
                    colorCode = SelectableColorsList.random().toArgb(),
                    currencyCode = LocalCurrencyInfoProvider.current.deviceCurrency.currencyCode,
                    contributionMode = PileContributionMode.FROM_BALANCE,
                    targetAmount = 5000.0,
                    locked = false,
                    reminderCadence = PileReminderCadence.WEEKLY,
                    reminderBehavior = PileReminderBehavior.REMIND,
                    reminderAmount = 150.0,
                    createdTimestamp = DateUtil.now(),
                    targetDate = null,
                    completionTimestamp = null,
                    nextReminderTimestamp = null,
                ),
                progressState = PileProgressState.Completed(DateUtil.now()),
                canWithdraw = true,
                includeLockedTransactions = false,
                lockedEntriesExist = true,
                isComplete = true,
            ),
            actions = object : PileDetailActions {
                override fun onTransactionActionRevealed() {}
                override fun onTransactionDelete(id: Long) {}
                override fun onIncludeLockedTransactionsToggle(includeLocked: Boolean) {}
                override fun onDeletePileClick() {}
                override fun onDeletePileConfirmationDismiss() {}
                override fun onDeletePileConfirm() {}
            },
            transactionPagingItems = transactionPagingItems,
            navigateUp = {},
            navigateToEditPile = {},
            navigateToFundMovement = {},
            navigateToSweepOut = {},
        )
    }
}
