# Oar UI standards

The rules for writing Compose UI on the Kotlin Multiplatform (KMP) integration branch
`323-multiplatform-migration`: theme, composable APIs, screens, top app bars, previews and
accessibility. They apply to people and to AI agents alike, and every UI change must follow them.
Rules have IDs (`UI-01`, `UI-02`, ...) so that reviews, commits and agent reports can cite them.

Related documents:

- [ARCHITECTURE.md](ARCHITECTURE.md): where screens and components live, the screen pattern
  (`ARCH-18` to `ARCH-26`) and navigation (`ARCH-40` to `ARCH-45`).
- [DEVELOPMENT_STANDARDS.md](DEVELOPMENT_STANDARDS.md): strings, formatting, resources and
  everything else that is not UI-specific (`DEV-` IDs).
- [CLAUDE.md](CLAUDE.md): how AI agents work in this repo (`AGENT-` IDs).
- [adr/0017](adr/0017-spacing-scale-and-ui-standards.md): why these rules exist.

How to read this file:

- An ID is the document's prefix, a hyphen and a number padded to at least two digits (`UI-01`).
- A line that starts with a rule ID is a rule. "Must" and "never" are hard rules, and so is a
  rule written as a plain instruction or fact. "Prefer" means do this unless there is a clear
  reason not to, and say what the reason is.
- IDs are never renumbered or reused. A rule that no longer applies is marked *(retired)* and
  kept. New rules take the next free number in this file, wherever they are placed.
- Rules marked "moved from" came from `DEVELOPMENT_STANDARDS.md` or `ARCHITECTURE.md`; the old
  IDs stay there as pointers.
- Existing code that does not follow these rules yet is listed under [Known gaps](#7-known-gaps).
  New code follows the rules; old code is fixed in its own change.

---

## 1. Theme

The theme is `OarTheme` in `shared/.../core/ui/theme/Theme.kt`. It provides the colour scheme,
typography (`Type.kt`), shapes (`Shapes.kt`), spacing (`Spacing.kt`, read as
`MaterialTheme.spacing`) and elevation (`Dimens.kt`, read as `MaterialTheme.elevation`).

The spacing scale is on a 4 dp grid. `Spacing` and `MaterialTheme.spacing` are public; the instance is created and provided only by `OarTheme`:

| Step | dp | Use |
|---|---|---|
| `extraSmall` | 4 | Icon to label, lines inside a chip or legend entry |
| `small` | 8 | Between related items; vertical padding of compact rows |
| `smallIncreased` | 12 | Around dividers and inside compact containers |
| `medium` | 16 | Screen edges, card padding, between sections |
| `mediumIncreased` | 20 | A container that needs a little more room than a card |
| `large` | 24 | Dialogs, onboarding pages, hero blocks |
| `extraLarge` | 32 | Around illustrations and empty states |
| `extraExtraLarge` | 48 | Between a hero area and the content below it |

| Alias | Value | Use |
|---|---|---|
| `screenPadding` | `medium` | Horizontal padding at a screen's edges, list start and end padding |
| `screenVerticalPadding` | `medium` | Above and below a screen's content, inside its scroll container |
| `sectionGap` | `medium` | Between the sections or form fields of a screen, sheet or dialog (set as `UI-20` says) |
| `itemGap` | `small` | Between the items of one list, row or group (set as `UI-20` says) |
| `cardPadding` | `medium` | Inside a card or tile |

**UI-01** Spacing (padding, content padding, gaps, `Arrangement.spacedBy`, `Spacer`) comes from
`MaterialTheme.spacing`, never from a dp literal or a dp property of your own. Prefer an alias
(`screenPadding`, `screenVerticalPadding`, `sectionGap`, `itemGap`, `cardPadding`) when its meaning fits, and a step
otherwise. A value that is not on the scale is not allowed; if a design really needs a new
step, add it to `Spacing` (with KDoc and a `SpacingTest` case) in its own change. `Spacing` and `MaterialTheme.spacing` are public, so `app` uses the same scale (`DEV-89`); the constructor and `LocalSpacing` stay internal, and only `OarTheme` provides the scale. How the gap between the children of a `Row` or `Column` is set is `UI-20`.

**UI-20** The space between the children of a `Row`, `Column`, `FlowRow` or `FlowColumn` is
set by the parent, never by padding on a child:

- If every gap between the children is the same, the parent sets it with
  `Arrangement.spacedBy(MaterialTheme.spacing.x)`: `verticalArrangement` on a `Column`,
  `horizontalArrangement` on a `Row`. A parent with two children has one gap, so this applies.
  Prefer a shared arrangement helper for the step when one exists; there are none yet (see
  [Known gaps](#7-known-gaps)), so write `Arrangement.spacedBy` for now.
- If the gaps differ, the parent has no `spacedBy`, and each gap is a spacer with a
  `MaterialTheme.spacing` value (`UI-01`). Prefer the spacer helpers in
  `core/ui/components/Spacer.kt`: the named helper for the step (`SpacerSmall()`,
  `SpacerMedium()`, ...), and `Spacer(MaterialTheme.spacing.x)` for a step that has no named
  helper. Write `Spacer(Modifier.height(…))` in a `Column` or `Spacer(Modifier.width(…))` in a
  `Row` only where no helper can be used. Children with no gap between them get no spacer.
  Never mix `spacedBy` with extra spacers in the same parent.
- Never put top or bottom padding (start or end padding in a `Row`) on a child to push it away
  from a sibling. `Modifier.padding` is only for space inside an element, between its edge and
  its content, or at a container's edge, as the container's own padding.

A weight spacer (`Spacer(weight = 1f)`, or `Spacer(Modifier.weight(1f))`), which fills the
free space, is not a gap and may be used with either form.

**UI-02** Any other size (widths, heights, icon and avatar sizes, strokes, corner radii, touch
targets, breakpoints) is a named property, never a literal inside layout code. Use a
`private val` at the top of the file, after the imports. When several files use it, make it
`internal` in a shared UI package (`core/ui/theme/Dimens.kt` for app-wide sizes, or the feature's
`presentation/components`).

**UI-03** Colour, shape, typography and elevation come from theme roles only:
`MaterialTheme.colorScheme`, `MaterialTheme.typography`, `MaterialTheme.shapes` and
`MaterialTheme.elevation`. Never write `Color(0x…)` or `Color.Red` and the like outside
`core/ui/theme`, except in previews. Colours that come from data (a tag's or pile's colour) are
not theme roles; map them in `core/ui/resources` (`ARCH-52`). *(Moved from `DEV-31`.)*

**UI-04** Use the shared components (`OarScaffold`, `OarModalBottomSheet`, `ConfirmationDialog`,
the typed text components, `ButtonWithLoadingIndicator`, ...) before writing new ones. A
component used by more than one feature goes in `shared/.../core/ui/components`; one used by one
feature goes in `<feature>/presentation/components`. Only a component that cannot be common (it
needs Android APIs) goes in `app`. *(Moved from `ARCH-51` and `DEV-31`.)*

---

## 2. Composable API

These follow the
[Jetpack Compose API guidelines](https://android.googlesource.com/platform/frameworks/support/+/androidx-main/compose/docs/compose-component-api-guidelines.md).

**UI-05** Parameter order: required parameters first, then `modifier: Modifier = Modifier` as
the first optional parameter, then the other optional parameters, then a trailing
`@Composable` content slot if there is one. Every composable that emits UI takes a `modifier`,
private ones included. *(Moved from `DEV-30`.)*

**UI-06** Apply `modifier` once, to the outermost element the composable emits, at the start of
its chain: `modifier.fillMaxWidth().padding(…)`, not `Modifier.padding(…).then(modifier)` and not
on an inner element. Inner elements start from a fresh `Modifier`. Padding in the chain is only
for space inside the element or at its edge, never to push it away from a sibling (`UI-20`).

**UI-07** Naming: a composable that emits UI and returns `Unit` is a PascalCase noun
(`TransactionListItem`, `CycleSummaryCard`). A composable that returns a remembered object is
named `remember…` (`rememberSnackbarController`). Event parameters are `on` plus a present-tense
verb (`onClick`, `onValueChange`, `onTagSelect`), never past tense (`onClicked`, `onSwiped`).

**UI-08** Composables are stateless: state comes in as parameters and changes go out as event
lambdas (state hoisting). Use `remember` only for UI-only state such as scroll, animation or
focus state, and expose a `remember…State` with defaults when callers may want to control it.
*(Moved from `DEV-30`.)*

**UI-09** Parameters are immutable or stable: `data class`es of `val`s, read-only `List`, `Set`
and `Map`, enums, primitives and lambdas. Never pass `MutableList`, `MutableState`, a
`SnapshotStateList` or a ViewModel to a composable.

**UI-10** Every `items` / `itemsIndexed` call in a lazy list or grid passes a stable `key` (the
model's ID, never the index) and a `contentType`. Single `item` calls in a mixed list pass a
`key` and `contentType` too.

**UI-11** Read fast-changing state (scroll offset, drag position, animation values) as low as
possible: in the composable that needs it, in a lambda modifier (`Modifier.offset { }`,
`graphicsLayer { }`, `drawBehind { }`) or behind `derivedStateOf`, so a change does not
recompose the whole screen.

---

## 3. Screens

**UI-12** Screen composables are stateless: they take `state`, `actions`, the `TextFieldState`s
and `SnackbarController` they need, navigation lambdas, and `modifier: Modifier = Modifier`
(placed as `UI-05` says). They never receive a ViewModel, a repository, an `OarNavigator` or a
platform object (`Context`, `PermissionState`, a launcher). *(Moved from `DEV-29`.)*

**UI-13** A long screen is split into private composables (`DEV-90`). Each one takes only the
values and lambdas it needs, plus `modifier`, never the whole `<Screen>State` or the
`<Screen>Actions` object. The screen maps actions to lambdas where it calls the section, for
example `onSaveClick = actions::onSaveClick`. These sections must be `private` and live in the screen's file, below the screen composable; only the screen and route composables are `internal` (or public when `app`'s nav entries call them, `DEV-89`). A section that another file needs moves out as a shared component instead of becoming `internal` (`UI-04`).

**UI-14** Show messages through `SnackbarController` (`rememberSnackbarController`) and
`OarSnackbarHost`. Errors use `UiText` with `isErrorText = true`. *(Moved from `DEV-33`.)*

---

## 4. Top app bars

**UI-15** Every screen with a top app bar attaches a `TopAppBarScrollBehavior`. The default is
`TopAppBarDefaults.exitUntilCollapsedScrollBehavior()` with a medium or large flexible top app
bar (`MediumFlexibleTopAppBar`, `LargeFlexibleTopAppBar`), so the bar collapses to its small
height as the content scrolls and expands again when the list returns to the top. Pass the
behaviour to the bar's `scrollBehavior` and add
`Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)` to the `Scaffold` /
`OarScaffold` modifier.

**UI-16** A screen that must use a small `TopAppBar` uses
`TopAppBarDefaults.pinnedScrollBehavior()` instead, wired the same way, with a comment saying why
the bar is small.

**UI-17** A top app bar that overrides `colors` also sets `scrolledContainerColor`, so the bar
still changes colour when content scrolls under it.

---

## 5. Previews

**UI-18** Every new screen and shared component has a `@PreviewLightDark` preview wrapped in
`OarTheme`, using the common `androidx.compose.ui.tooling.preview` annotations. Use
`@PreviewScreenSizes` for screens whose layout changes with width. Previews run without Koin, so
they rely on the CompositionLocal preview defaults; never call Koin from a preview.
*(Moved from `DEV-32`.)*

---

## 6. Accessibility

**UI-19** Every icon that carries meaning has a `contentDescription` from a `cd_` string;
decorative icons pass `null`. Touch targets are at least 48 dp. *(Moved from `DEV-34`.)*

---

## 7. Known gaps

Code that does not follow these rules yet, found when this document was written (2026-12-17).
They describe what the code does today; none of them is a rule. Fixing one is its own change,
with the developer's approval. When one is fixed, remove it here in the same branch (`DEV-74`).
Paths are under `shared/src/commonMain/kotlin/dev/ridill/oar/` unless they start with `app/`.

1. **Spacing written as dp (`UI-01`).**
   - `dashboard/presentation/DashboardScreen.kt`: `padding(vertical = 2.dp)`, which is off the
     4 dp grid.
   - `core/ui/components/DateTimePicker.kt`: `DatePickerTitlePadding` and the time picker padding
     are `PaddingValues` of 24, 12 and 16 dp.
   - `settings/presentation/settings/SettingsScreen.kt`: `PreferenceDividerVerticalPadding = 12.dp`.
   - `core/ui/components/Dialog.kt`: `RationaleContentPadding = 24.dp`.
   - `moneyPiles/presentation/allPiles/AllPilesScreen.kt`: `SeparatorDotSpacing = 4.dp`.
   - `budgetCycles/presentation/currencyUpdate/CurrencySelectionButton.kt`:
     `ContentPadding = PaddingValues(4.dp)`.
   - `tags/presentation/tagSelection/TagSelectionField.kt`: parameter defaults
     `labelStartOffset = 16.dp` and `labelHorizontalPadding = 4.dp`.
   - `tags/presentation/components/TagComponents.kt`: two `Spacer(Modifier.width(0.dp))`.
   - `core/ui/theme/Dimens.kt`: `PaddingScrollEnd = 80.dp`, the bottom or end content padding
     that keeps the last list item clear of the FAB, is not on the spacing scale. It is used in
     16 files.
   - No screen uses the aliases yet; all spacing uses the steps.
2. **Size literals inside layout code (`UI-02`).** `statistics/presentation/components/TagDonutChart.kt`
   (`size(16.dp)`, `size(9.dp)`), `folders/presentation/allFolders/FolderGridItem.kt`
   (`size(16.dp)`), `settings/presentation/components/AccountInfo.kt` (`size = 24.dp`),
   `statistics/presentation/components/GridDragState.kt` (72, 12 and 24 dp inside
   `remember`), `core/ui/components/CreateFab.kt` (`shadowElevation = 3.dp.toPx()`, which
   should be an elevation level), and
   `app/.../onboarding/presentation/components/PermissionsPage.kt` (`size(32.dp)`).
3. **Named sizes at the bottom of the file (`UI-02`).** All 33 files outside `core/ui/theme`
   that declare named dp properties put them after the composables, not at the top.
4. **Hard-coded colours outside previews (`UI-03`).**
   `moneyPiles/presentation/sweepout/PileSweepOutConfirmationSheet.kt`
   (`WarningColor = Color(0xFFF9A825)`) and `core/ui/components/ListComponents.kt`
   (`Color.Black`).
5. **No `modifier` parameter (`UI-05`, `UI-12`).** Screens: `StatisticsScreen`,
   `SettingsScreen`, `BackupEncryptionScreen`, `BackupSettingsScreen`, `SecuritySettingsScreen`,
   `HelpScreen`, `AllSchedulesScreen`, `DashboardScreen`, `AllTransactionsScreen`,
   `AllFoldersScreen`, `FolderDetailsScreen` and `app`'s `OnboardingScreen`. Components:
   `CycleSelectionSheet`, `MultiActionConfirmationDialog`, `EmptyPreferenceIconSpacer` and the
   spacer helpers in `core/ui/components/Spacer.kt`.
6. **Modifier applied at the end of the chain (`UI-06`).** 26 places in 18 files use
   `Modifier.….then(modifier)`: `AccountInfo.kt`, `Preferences.kt`, `MovePileFundScreen.kt`,
   `PileIcon.kt`, `PileContributionItem.kt`, `PileDetailScreen.kt`, `ListComponents.kt`,
   `EmptyIndicators.kt`, `ExclusionComponents.kt`, `Switch.kt`, `RadioButton.kt`,
   `AddEditScheduleScreen.kt`, `ScheduleComponents.kt`, `TagComponents.kt`,
   `AddEditTransactionScreen.kt`, `TransactionComponents.kt`, `AllTransactionsScreen.kt` and
   `FolderSelectionSheet.kt`.
7. **Past-tense event names (`UI-07`).** `onActionRevealed` (`PileDetailScreen.kt`,
   `AllSchedulesScreen.kt`), `onSwiped` (`SwipeToAction.kt`), `onRevealed`
   (`FolderDetailsScreen.kt`), `onCompleteCycleSwiped` (`CycleHistoryScreen.kt`) and
   `onDeepLinkConsumed` (`application/OarApp.kt`).
8. **Lazy list without `contentType` (`UI-10`).** `statistics/presentation/StatisticsScreen.kt`:
   the cards' `items` call has a key but no `contentType`. Every other `items` call has both.
9. **A private section takes the whole state (`UI-13`).** `StatisticsScreen.kt`:
   `StatisticsCardContent(card, state: StatisticsState, …)`.
10. **Top app bar without a scroll behaviour (`UI-15`, `UI-16`).**
    `transactions/presentation/allTransactions/AllTransactionsScreen.kt` uses a small
    `TopAppBar` (multi-selection mode) and `AppBarWithSearch` with no scroll behaviour and no
    comment saying why. The dashboard uses its own `ScrollableHeaderLayout` instead of a top app
    bar. Every other screen with a top app bar follows `UI-15`, and no bar overrides `colors`.
11. **Screens and sheets without a preview (`UI-18`).** `SecuritySettingsScreen.kt`,
    `AllSchedulesScreen.kt`, `AllTagsScreen.kt`, `AllTransactionsScreen.kt`, `BottomSheet.kt`,
    `AddEditTagSheet.kt`, `AmountTransformationSheet.kt`, `FolderSelectionSheet.kt`,
    `AddEditFolderSheet.kt`, `CurrencySelectionSheet.kt`, `UpdateBudgetSheet.kt`,
    `CycleSelectionSheet.kt` and `app`'s `OnboardingScreen.kt`. Previews of composables in
    `shared` have not been checked since Phase 13 (`ARCHITECTURE.md` section 13, item 11).
12. **Not audited.** Content descriptions and touch targets (`UI-19`) and reads of
    fast-changing state (`UI-11`) have not been checked across the code.
13. **Vertical screen padding does not match `screenVerticalPadding` (16 dp) yet (`UI-01`).**
    - Top padding of `spacing.small` (8 dp): `AllPilesScreen.kt`, `StatisticsScreen.kt`.
    - No top padding (the content starts at the scaffold or top bar): `DashboardScreen.kt`
      (recent spends list), `PileDetailScreen.kt`, `AllSchedulesScreen.kt`,
      `BackupSettingsScreen.kt`, `HelpScreen.kt`, `SecuritySettingsScreen.kt`, `SettingsScreen.kt`.
    - `spacing.large` (24 dp) on all sides: the onboarding pages `PermissionsPage.kt` (`app`),
      `SetupBudgetCyclesPage.kt` and `WelcomeMessagePage.kt`.
    - Bottom padding: 14 screens end with `PaddingScrollEnd` (80 dp) so the last item clears the
      FAB: `CycleHistoryScreen.kt`, `DashboardScreen.kt`, `AllFoldersScreen.kt`,
      `FolderDetailsScreen.kt`, `AllPilesScreen.kt`, `MovePileFundScreen.kt`,
      `PileDetailScreen.kt`, `AddEditScheduleScreen.kt`, `HelpScreen.kt`, `SettingsScreen.kt`,
      `StatisticsScreen.kt`, `AllTagsScreen.kt`, `AddEditTransactionScreen.kt` and
      `AllTransactionsScreen.kt`. `AllSchedulesScreen.kt`, `BackupSettingsScreen.kt` and
      `SecuritySettingsScreen.kt` have none. Only `AddEditPileScreen.kt` and
      `BackupEncryptionScreen.kt` use 16 dp at both ends. Whether FAB clearance replaces or adds
      to `screenVerticalPadding` is not decided yet (see item 1, `PaddingScrollEnd`).
14. **Space between siblings set the wrong way (`UI-20`).** Found by checking the direct
    children of every `Row`, `Column` and `FlowRow` in `shared` and `app`; lazy lists and custom
    layouts were not checked.
    - Every gap is the same but is written as spacers, so the parent should use `spacedBy`:
      `app/.../onboarding/presentation/components/PermissionsPage.kt` (`PermissionDetails`),
      `onboarding/presentation/components/SignInAndDataRestorePage.kt` (`RestoreStatus`),
      `statistics/presentation/components/CycleSummaryCard.kt` (`CycleSummaryCard`: the net
      amount `Row` and the budget usage `Column`),
      `moneyPiles/presentation/addEditPile/AddEditPileScreen.kt` (`AddEditPileScreen`: the
      contribution mode `Column` and the reminder behaviour `Column`),
      `moneyPiles/presentation/pileDetails/PileDetailScreen.kt` (`PileDetailScreen`: the
      history header `Column`; `PileStatCard`; `PileCompletedBanner`),
      `core/ui/components/Dialog.kt` (`PermissionRationaleDialog`),
      `core/ui/components/ListItem.kt` (`OptionListItem`),
      `core/ui/components/RadioButton.kt` (`LabelledRadioButton`),
      `dashboard/presentation/DashboardScreen.kt` (`BalanceAndUsage`: the amounts `Row`),
      `folders/presentation/folderDetails/FolderDetailsScreen.kt` (`FolderCreatedDate`) and
      `aggregations/presentation/AggregatesList.kt` (`AggregateAmount`).
    - `spacedBy` mixed with extra spacers:
      `statistics/presentation/components/CycleSummaryCard.kt` (`CycleSummaryCard`: a
      `SpacerSmall()` before the tiles row),
      `budgetCycles/presentation/cycleHistory/CycleHistoryScreen.kt` (`ActiveCycleDetails`) and
      `dashboard/presentation/DashboardScreen.kt` (`DashboardHeader`: a `SpacerSmall()` when there
      are no active schedules).
    - Padding on a child that pushes it away from a sibling:
      `settings/presentation/settings/SettingsScreen.kt` (`SettingsScreen`: vertical padding on
      the `HorizontalDivider`s),
      `settings/presentation/backupSettings/BackupSettingsScreen.kt` (`BackupSettingsScreen`:
      animated vertical padding on `BackupInfoText`, inside a `spacedBy` parent),
      `moneyPiles/presentation/movePileFund/MovePileFundScreen.kt` (`MovePileFundScreen`: vertical
      padding on `AmountInput` and bottom padding on the next `Row`, inside a `spacedBy` parent),
      `moneyPiles/presentation/addEditPile/AddEditPileScreen.kt` (`AddEditPileScreen`: bottom
      padding on the reminder label above the `FlowRow`),
      `moneyPiles/presentation/allPiles/AllPilesScreen.kt` (`CompletedSeparator`) and
      `folders/presentation/allFolders/AllFoldersScreen.kt` (`ArchivedSeparator`): horizontal
      padding on the label between the two lines,
      `transactions/presentation/allTransactions/AllTransactionsScreen.kt`
      (`FilterSectionTitle`: vertical padding on the `HorizontalDivider`),
      `dashboard/presentation/DashboardScreen.kt` (`DashboardScreen`: vertical padding on
      `RecentSpendsHeader`, after a leading `SpacerSmall()`),
      `aggregations/presentation/AggregatesList.kt` (`AmountAggregatesList`: vertical padding on
      the label above the `LazyRow`), and the onboarding page titles, vertical padding on
      `DisplayMediumText`, in `app/.../onboarding/presentation/components/PermissionsPage.kt`
      (`PermissionsPage`), `onboarding/presentation/components/SetupBudgetCyclesPage.kt`
      (`SetupBudgetCyclesPage`) and `onboarding/presentation/components/WelcomeMessagePage.kt`
      (`WelcomeMessagePage`).
    - A spacer with a value that is not from `MaterialTheme.spacing`: the toggle buttons in
      `schedules/presentation/addEditSchedule/AddEditScheduleScreen.kt` and
      `transactions/presentation/addEditTransaction/AddEditTransactionScreen.kt` use
      `Spacer(ToggleButtonDefaults.IconSpacing)` between the icon and the label.
15. **Spacer and arrangement helpers do not cover the spacing scale (`UI-20`).**
    - `core/ui/components/Spacer.kt` has named `ColumnScope` and `RowScope` spacers for
      `extraSmall`, `small`, `medium`, `large` and `extraLarge` only. There is none for
      `smallIncreased`, `mediumIncreased`, `extraExtraLarge` or the gap aliases (`sectionGap`,
      `itemGap`).
    - `SpacerExtraSmall()`, `SpacerLarge()`, `SpacerExtraLarge()`, `VerticalSpacer` and
      `HorizontalSpacer` are `internal`, so `app` cannot use them.
    - There are no `Arrangement.spacedBy` helpers for the spacing steps or aliases.
      (`ArrangementTopWithFooter` in `core/ui/components/VerticalArrangement.kt` is a layout
      arrangement, not a gap helper.)
