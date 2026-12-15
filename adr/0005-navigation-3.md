# 0005. Navigation 3 with typed keys

- **Status:** Accepted
- **Date:** 2026-07-02 (PR #112, issue #73)

## Context

The app used a destination-based navigation setup. The commit "Migrate to Jetpack Navigation 3"
says the move replaced it with Navigation 3's key-based routing "providing better type safety and
a more modern API surface".

## Decision

Routes are `@Serializable` `NavKey`s in `OarNavKeys.kt`. `OarNavigator` owns the back stack,
`NavResultBus` passes results between screens, `BottomSheetSceneStrategy` shows sheets, and
`OarDeepLink` turns notification and shortcut intents into keys. `OarActivity` uses
`launchMode="singleTop"` for deep links.

## Consequences

- Route classes are restored after process death, so their properties are saved state.
- Navigation 3 and its lifecycle integration have common artifacts, which let the keys, the
  navigator and the screens move to `shared` in Phase 13.
- The nav entries stay in `app` while they need `Context` and launchers.

## Related rules

`ARCH-40` to `ARCH-45`, `DEV-48`, `DEV-49`.
