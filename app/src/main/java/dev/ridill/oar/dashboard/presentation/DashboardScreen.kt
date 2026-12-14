package dev.ridill.oar.dashboard.presentation

import dev.ridill.oar.core.ui.components.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scrim
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.LastBaseline
import dev.ridill.oar.shared.resources.ic_outlined_calendar_days
import dev.ridill.oar.shared.resources.ic_outlined_chart
import dev.ridill.oar.shared.resources.ic_outlined_folder
import dev.ridill.oar.shared.resources.ic_outlined_settings
import dev.ridill.oar.shared.resources.ic_rounded_close
import dev.ridill.oar.shared.resources.ic_rounded_menu_grid
import dev.ridill.oar.shared.resources.ic_rounded_person
import dev.ridill.oar.shared.resources.ic_rounded_pile
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.app_greeting
import dev.ridill.oar.shared.resources.cd_balance_and_budget_amounts
import dev.ridill.oar.shared.resources.destination_all_transactions
import dev.ridill.oar.shared.resources.destination_folders_graph
import dev.ridill.oar.shared.resources.destination_money_piles_graph
import dev.ridill.oar.shared.resources.destination_schedules_graph
import dev.ridill.oar.shared.resources.destination_settings
import dev.ridill.oar.shared.resources.destination_statistics
import dev.ridill.oar.shared.resources.fwd_slash_amount_value
import dev.ridill.oar.shared.resources.recent_spends
import dev.ridill.oar.shared.resources.recent_spends_list_empty_message
import dev.ridill.oar.shared.resources.schedules_this_month
import dev.ridill.oar.shared.resources.spent_this_month
import dev.ridill.oar.shared.resources.you_have_spent_a_total_of_amount_so_far_this_month
import dev.ridill.oar.shared.resources.your_balance
import dev.ridill.oar.account.domain.model.UserAccount
import dev.ridill.oar.core.domain.model.FundMovement
import dev.ridill.oar.core.domain.util.DatePattern
import dev.ridill.oar.core.domain.util.DateUtil
import dev.ridill.oar.core.domain.util.One
import dev.ridill.oar.core.domain.util.PartOfDay
import dev.ridill.oar.core.domain.util.WhiteSpace
import dev.ridill.oar.core.domain.util.Zero
import dev.ridill.oar.core.ui.components.BodyMediumText
import dev.ridill.oar.core.ui.components.DisplaySmallText
import dev.ridill.oar.core.ui.components.ListLabel
import dev.ridill.oar.core.ui.components.OarImage
import dev.ridill.oar.core.ui.components.OarProgressBar
import dev.ridill.oar.core.ui.components.OarRichTooltip
import dev.ridill.oar.core.ui.components.OarScaffold
import dev.ridill.oar.core.ui.components.OnLifecycleStartEffect
import dev.ridill.oar.core.ui.components.SnackbarController
import dev.ridill.oar.core.ui.components.SpacerMedium
import dev.ridill.oar.core.ui.components.SpacerSmall
import dev.ridill.oar.core.ui.components.TitleMediumText
import dev.ridill.oar.core.ui.components.VerticalNumberSpinnerContent
import dev.ridill.oar.core.ui.components.listEmptyIndicator
import dev.ridill.oar.core.ui.components.rememberSnackbarController
import dev.ridill.oar.core.ui.components.scrollableLayout.ScrollableHeaderLayout
import dev.ridill.oar.core.ui.components.scrollableLayout.ScrollableLayoutDefaults
import dev.ridill.oar.core.ui.navigation.AllFoldersRoute
import dev.ridill.oar.core.ui.navigation.AllMoneyPilesRoute
import dev.ridill.oar.core.ui.navigation.AllSchedulesRoute
import dev.ridill.oar.core.ui.navigation.SettingsRoute
import dev.ridill.oar.core.ui.navigation.StatisticsRoute
import dev.ridill.oar.core.ui.resources.labelRes
import dev.ridill.oar.core.ui.resources.pileColor
import dev.ridill.oar.core.ui.theme.ContentAlpha
import dev.ridill.oar.core.ui.theme.OarTheme
import dev.ridill.oar.core.ui.theme.PaddingScrollEnd
import dev.ridill.oar.core.ui.theme.elevation
import dev.ridill.oar.core.ui.theme.spacing
import dev.ridill.oar.core.ui.util.LocalCurrencyInfoProvider
import dev.ridill.oar.core.ui.util.format
import dev.ridill.oar.core.ui.util.formatCurrency
import dev.ridill.oar.core.ui.util.isEmpty
import dev.ridill.oar.core.ui.util.mergedContentDescription
import dev.ridill.oar.moneyPiles.presentation.components.PileContributionItem
import dev.ridill.oar.schedules.domain.model.ActiveSchedule
import dev.ridill.oar.schedules.presentation.components.ActiveScheduleItem
import dev.ridill.oar.transactions.domain.model.TransactionEntryUiModel
import dev.ridill.oar.transactions.presentation.components.NewTransactionFab
import dev.ridill.oar.transactions.presentation.components.TransactionListItem
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.vectorResource

@Composable
internal fun DashboardScreen(
    snackbarController: SnackbarController,
    recentSpends: LazyPagingItems<TransactionEntryUiModel>,
    state: DashboardState,
    navigateToAllTransactions: () -> Unit,
    navigateToAddEditTransaction: (id: Long?) -> Unit,
    navigateToAddEditSchedule: (id: Long) -> Unit,
    navigateToPileDetails: (id: Long) -> Unit,
    navigateTo: (NavKey) -> Unit,
) {
    val areActiveSchedulesEmpty by remember(state.activeSchedules) {
        derivedStateOf { state.activeSchedules.isEmpty() }
    }
    val areRecentSpendsEmpty by remember {
        derivedStateOf { recentSpends.isEmpty() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        OarScaffold(
            modifier = Modifier
                .fillMaxSize(),
            bottomBar = {
                BottomAppBar(
                    actions = {},
                    floatingActionButton = {
                        NewTransactionFab(
                            onClick = { navigateToAddEditTransaction(null) },
                            elevation = FloatingActionButtonDefaults.bottomAppBarFabElevation()
                        )
                    }
                )
            },
            snackbarController = snackbarController,
        ) { paddingValues ->
            val scrollableLayoutBehaviour = ScrollableLayoutDefaults
                .exitUntilCollapsedScrollBehavior(parallaxFactor = 2f)
            ScrollableHeaderLayout(
                modifier = Modifier
                    .fillMaxSize(),
                scrollBehavior = scrollableLayoutBehaviour,
                header = {
                    DashboardHeader(
                        signedInUser = state.signedInUser,
                        balance = state.balance,
                        budget = state.monthlyBudgetInclCredits,
                        usageFraction = { state.usagePercent },
                        areActiveSchedulesEmpty = areActiveSchedulesEmpty,
                        activeSchedules = state.activeSchedules,
                        onScheduleClick = { navigateToAddEditSchedule(it.id) },
                        onProfileClick = { navigateTo(SettingsRoute) },
                        contentPadding = PaddingValues(
                            top = paddingValues.calculateTopPadding()
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = MaterialTheme.spacing.small)
                            .padding(bottom = MaterialTheme.spacing.small)
                    )
                }
            ) {
                Surface {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                    ) {
                        SpacerSmall()
                        RecentSpendsHeader(
                            amount = state.spentAmount,
                            onAllTransactionsClick = navigateToAllTransactions,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = MaterialTheme.spacing.medium,
                                    vertical = MaterialTheme.spacing.medium
                                )
                        )

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(Float.One),
                            contentPadding = PaddingValues(
                                bottom = paddingValues.calculateBottomPadding() + PaddingScrollEnd
                            )
                        ) {
                            listEmptyIndicator(
                                isListEmpty = areRecentSpendsEmpty,
                                messageRes = Res.string.recent_spends_list_empty_message
                            )

                            items(
                                count = recentSpends.itemCount,
                                key = recentSpends.itemKey { it.id },
                                contentType = recentSpends.itemContentType {
                                    when (it) {
                                        is TransactionEntryUiModel.TransactionItem -> TransactionEntryUiModel.TransactionItem::class
                                        is TransactionEntryUiModel.PileContribution -> TransactionEntryUiModel.PileContribution::class
                                    }
                                }
                            ) { index ->
                                recentSpends[index]?.let { item ->
                                    when (item) {
                                        is TransactionEntryUiModel.TransactionItem -> {
                                            TransactionListItem(
                                                onClick = { navigateToAddEditTransaction(item.id) },
                                                note = item.note,
                                                amount = formatCurrency(
                                                    item.amount,
                                                    item.currency
                                                ),
                                                timestamp = item.timestamp,
                                                movement = item.type,
                                                tag = item.tag,
                                                folder = item.folder,
                                                modifier = Modifier
                                                    .fillParentMaxWidth()
                                                    .animateItem(),
                                            )
                                        }

                                        is TransactionEntryUiModel.PileContribution -> {
                                            PileContributionItem(
                                                onClick = { navigateToPileDetails(item.pileId) },
                                                pileName = item.pileName,
                                                pileColor = item.pileColor,
                                                amount = formatCurrency(
                                                    item.amount,
                                                    item.currency
                                                ),
                                                timestamp = item.timestamp,
                                                excluded = item.excluded,
                                                source = item.source,
                                                movement = item.movement,
                                                modifier = Modifier
                                                    .animateItem()
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        var expanded by remember { mutableStateOf(false) }
        FeatureMenu(
            expanded = expanded,
            onExpandedChange = { expanded = it },
            navigateToRoute = navigateTo,
            modifier = Modifier
                .align(Alignment.BottomStart)
        )
    }
}

@Composable
private fun FeatureMenu(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    navigateToRoute: (NavKey) -> Unit,
    modifier: Modifier = Modifier,
) {
    val bottomNavItems = remember {
        listOf(
            Triple(
                StatisticsRoute,
                Res.drawable.ic_outlined_chart,
                Res.string.destination_statistics
            ),
            Triple(
                AllMoneyPilesRoute,
                Res.drawable.ic_rounded_pile,
                Res.string.destination_money_piles_graph
            ),
            Triple(
                AllSchedulesRoute,
                Res.drawable.ic_outlined_calendar_days,
                Res.string.destination_schedules_graph
            ),
            Triple(
                AllFoldersRoute,
                Res.drawable.ic_outlined_folder,
                Res.string.destination_folders_graph
            ),
            Triple(
                SettingsRoute,
                Res.drawable.ic_outlined_settings,
                Res.string.destination_settings
            ),
        )
    }

    BackHandler(
        enabled = expanded,
        onBack = { onExpandedChange(false) }
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.BottomStart,
    ) {
        val scrimAlpha = animateFloatAsState(
            targetValue = if (expanded) Float.One else Float.Zero,
            animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
            label = "ScrimAlphaAnimation",
        )

        if (expanded) {
            Scrim(
                contentDescription = null,
                onClick = { onExpandedChange(false) },
                alpha = { scrimAlpha.value },
            )
        }

        FloatingActionButtonMenu(
            expanded = expanded,
            button = {
                FilledTonalIconToggleButton(
                    checked = expanded,
                    onCheckedChange = onExpandedChange,
                    shapes = IconButtonDefaults.toggleableShapes(),
                    colors = IconButtonDefaults.filledTonalIconToggleButtonColors(
                        containerColor = BottomAppBarDefaults.containerColor,
                    ),
                ) {
                    Icon(
                        imageVector = if (expanded) vectorResource(Res.drawable.ic_rounded_close)
                        else vectorResource(Res.drawable.ic_rounded_menu_grid),
                        contentDescription = null,
                    )
                }
            },
            horizontalAlignment = Alignment.Start,
            modifier = Modifier
                .padding(BottomAppBarDefaults.windowInsets.asPaddingValues())
        ) {
            val menuItemContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            bottomNavItems.forEach { (route, iconRes, labelRes) ->
                FloatingActionButtonMenuItem(
                    onClick = {
                        onExpandedChange(false)
                        navigateToRoute(route)
                    },
                    text = {
                        Text(
                            text = stringResource(resource = labelRes),
                            fontWeight = FontWeight.Medium
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = vectorResource(iconRes),
                            contentDescription = stringResource(labelRes),
                        )
                    },
                    containerColor = menuItemContainerColor,
                    contentColor = contentColorFor(menuItemContainerColor),
                    modifier = Modifier
                        .padding(vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun DashboardHeader(
    signedInUser: UserAccount?,
    balance: Double,
    budget: Double,
    usageFraction: () -> Float,
    areActiveSchedulesEmpty: Boolean,
    activeSchedules: List<ActiveSchedule>,
    onScheduleClick: (ActiveSchedule) -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    shape: CornerBasedShape = MaterialTheme.shapes.large
) {
    Surface(
        modifier = modifier,
        shape = shape,
        tonalElevation = MaterialTheme.elevation.level2
    ) {
        Column(
            modifier = Modifier
                .padding(vertical = MaterialTheme.spacing.large)
                .padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)
        ) {
            GreetingBar(
                signedInUser = signedInUser,
                onProfileClick = onProfileClick,
                modifier = Modifier
                    .padding(horizontal = MaterialTheme.spacing.medium)
            )
            BalanceAndUsage(
                balance = balance,
                budget = budget,
                usageFraction = usageFraction,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MaterialTheme.spacing.medium)
            )

            if (!areActiveSchedulesEmpty) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    ListLabel(
                        text = stringResource(Res.string.schedules_this_month),
                        modifier = Modifier
                            .padding(horizontal = MaterialTheme.spacing.medium)
                    )

                    ActiveSchedulesRow(
                        activeSchedules = activeSchedules,
                        onScheduleClick = onScheduleClick
                    )
                }
            } else {
                SpacerSmall()
            }
        }
    }
}

@Composable
private fun GreetingBar(
    signedInUser: UserAccount?,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var partOfDay by remember { mutableStateOf(PartOfDay.MORNING) }

    OnLifecycleStartEffect {
        partOfDay = DateUtil.getPartOfDay()
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
    ) {
        signedInUser?.let {
            OarImage(
                url = it.photoUrl,
                contentDescription = it.displayName,
                size = ProfileIconSize,
                placeholderRes = Res.drawable.ic_rounded_person,
                modifier = Modifier
                    .clickable(
                        interactionSource = null,
                        indication = null,
                        onClick = onProfileClick
                    )
            )
        }

        Crossfade(
            targetState = partOfDay,
            label = "Greeting",
        ) { part ->
            TitleMediumText(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            fontWeight = FontWeight.Normal,
                            color = LocalContentColor.current.copy(
                                alpha = ContentAlpha.SUB_CONTENT
                            )
                        )
                    ) {
                        append(stringResource(Res.string.app_greeting, stringResource(part.labelRes)))
                    }

                    signedInUser?.let {
                        append(String.WhiteSpace)

                        withStyle(SpanStyle(fontWeight = FontWeight.Medium)) {
                            append(it.displayName)
                        }
                    }
                },
            )
        }
    }
}

private val ProfileIconSize = 32.dp

@Composable
private fun BalanceAndUsage(
    balance: Double,
    budget: Double,
    usageFraction: () -> Float,
    modifier: Modifier = Modifier
) {
    val balanceAndBudgetContentDescription = stringResource(
        Res.string.cd_balance_and_budget_amounts,
        formatCurrency(balance),
        formatCurrency(budget)
    )

    Column(
        modifier = modifier
    ) {
        BodyMediumText(
            text = stringResource(Res.string.your_balance),
            color = LocalContentColor.current.copy(
                alpha = ContentAlpha.SUB_CONTENT
            )
        )

        Row(
            modifier = Modifier
                .mergedContentDescription(balanceAndBudgetContentDescription),
            verticalAlignment = Alignment.Bottom
        ) {
            VerticalNumberSpinnerContent(
                balance,
                modifier = Modifier
                    .alignBy(LastBaseline)
            ) {
                DisplaySmallText(
                    text = formatCurrency(it),
                    modifier = Modifier,
                )
            }

            SpacerSmall()

            VerticalNumberSpinnerContent(
                number = budget,
                modifier = Modifier
                    .alignBy(LastBaseline)
            ) {
                TitleMediumText(
                    text = stringResource(
                        Res.string.fwd_slash_amount_value,
                        formatCurrency(amount = it)
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = LocalContentColor.current.copy(
                        alpha = ContentAlpha.SUB_CONTENT
                    ),
                    fontWeight = FontWeight.Normal
                )
            }
        }

        SpacerMedium()

        OarProgressBar(
            progress = usageFraction,
            modifier = Modifier
                .fillMaxWidth(),
        )
    }
}

@Composable
private fun RecentSpendsHeader(
    amount: Double,
    onAllTransactionsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        OarRichTooltip(
            tooltipTitle = stringResource(Res.string.spent_this_month),
            tooltipText = stringResource(
                Res.string.you_have_spent_a_total_of_amount_so_far_this_month,
                formatCurrency(amount)
            ),
            state = rememberTooltipState(isPersistent = true),
            tooltipColors = TooltipDefaults.richTooltipColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            TitleMediumText(
                text = stringResource(Res.string.recent_spends),
                modifier = Modifier
                    .alignBy(LastBaseline)
            )
        }

        TextButton(
            onClick = onAllTransactionsClick,
            modifier = Modifier
                .alignBy(LastBaseline)
        ) {
            Text("${stringResource(Res.string.destination_all_transactions)} >")
        }
    }
}

@Composable
private fun ActiveSchedulesRow(
    activeSchedules: List<ActiveSchedule>,
    onScheduleClick: (ActiveSchedule) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
        contentPadding = PaddingValues(
            top = MaterialTheme.spacing.medium,
            start = MaterialTheme.spacing.medium,
            end = PaddingScrollEnd
        )
    ) {
        items(
            items = activeSchedules,
            key = { it.id },
            contentType = { "ActiveSchedule" }
        ) { schedule ->
            ActiveScheduleItem(
                note = schedule.note,
                amount = formatCurrency(schedule.amount, schedule.currency),
                movement = schedule.type,
                paymentDay = schedule.nextPaymentDateTime.format(DatePattern.DayOfMonthOrdinal),
                onClick = { onScheduleClick(schedule) },
                modifier = Modifier
                    .fillParentMaxWidth(ACTIVE_SCHEDULE_WIDTH_FRACTION)
                    .animateItem()
            )
        }
    }
}

private const val ACTIVE_SCHEDULE_WIDTH_FRACTION = 0.80f

@PreviewLightDark
@PreviewScreenSizes
@Composable
private fun PreviewDashboardScreen() {
    OarTheme {
        DashboardScreen(
            state = DashboardState(
                balance = 1_000.0,
                spentAmount = 500.0,
                monthlyBudgetInclCredits = 5_000.0,
                activeSchedules = List(3) {
                    ActiveSchedule(
                        id = it.toLong(),
                        note = null, // "Really long transaction note",
                        amount = 200.0,
                        currency = LocalCurrencyInfoProvider.current.deviceCurrency,
                        type = FundMovement.OUT,
                        nextPaymentDateTime = DateUtil.now()
                    )
                }
            ),
            navigateToAllTransactions = {},
            navigateToAddEditTransaction = {},
            navigateToAddEditSchedule = {},
            snackbarController = rememberSnackbarController(),
            navigateTo = {},
            navigateToPileDetails = {},
            recentSpends = flowOf(PagingData.empty<TransactionEntryUiModel>()).collectAsLazyPagingItems(),
        )
    }
}