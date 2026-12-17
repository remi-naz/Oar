# 0017. A 4 dp spacing scale and a UI rules document

- **Status:** Accepted
- **Date:** 2026-12-17

## Context

`Dimens.kt` held a `Spacing` data class with six values (0, 4, 8, 16, 24, 32 dp) provided
through `compositionLocalOf`. Screens used it for most spacing, but some padding was still
written as dp literals or as private dp properties (12, 24 and 2 dp among them), and nothing named
what a value was for, such as the padding at a screen's edges. The UI rules were spread over
`DEVELOPMENT_STANDARDS.md` (`DEV-29` to `DEV-34`) and `ARCHITECTURE.md` (`ARCH-51`), and said
nothing about composable parameter order, where to apply a modifier, lazy list keys or top app
bar scroll behaviour.

## Decision

- Spacing is one `@Immutable` `Spacing` class in `core/ui/theme/Spacing.kt` on a 4 dp grid:
  `extraSmall` 4, `small` 8, `smallIncreased` 12, `medium` 16, `mediumIncreased` 20, `large` 24,
  `extraLarge` 32, `extraExtraLarge` 48 dp, with the aliases `screenPadding`, `sectionGap` and
  `cardPadding` (16 dp) and `itemGap` (8 dp) taken from what the screens use most. It is
  provided through `staticCompositionLocalOf` in `OarTheme`, because it never changes while
  the app runs, and read as `MaterialTheme.spacing`. `SpacingTest` pins the grid, the order and
  the aliases. The unused `default` (0 dp) value was dropped.
- The UI rules live in their own document, `UI_STANDARDS.md`, with `UI-` IDs. The UI rules
  that were in the other documents moved there with new IDs; the old IDs stay as pointers.
  The composable API rules follow the Jetpack Compose API guidelines.

## Consequences

- Every scale value used today (4, 8, 12, 16, 24, 32 dp) is a step. 20 and 48 dp are not used
  yet. 2 dp and the 80 dp end-of-list padding are not on the scale.
- Existing code that breaks the new rules is listed under "Known gaps" in `UI_STANDARDS.md`
  and is fixed in later changes; no screen changed with this decision.
- A new spacing value needs a new step in `Spacing` and a test case, not a local dp value.

## Related rules

`UI-01` to `UI-19`, `DEV-19`, `DEV-28`, `ARCH-18` to `ARCH-26`.
