# 0002. Kotlin, Compose and a single Activity

- **Status:** Accepted
- **Date:** 2025-05-21 ("Project Upload", the first code commit)

## Context

The app was uploaded as a Kotlin Android app with Jetpack Compose UI, Room and Hilt. Since then
Hilt has been replaced (0014) and the UI moved to Compose Multiplatform in `shared` (0010, 0015),
but the shape is the same: one Activity, `OarActivity`, hosting all UI.

## Decision

The app is written in Kotlin only, with Compose for all UI, inside a single Activity
(`OarActivity`) that hosts one `NavDisplay`. Screens follow a State + Actions + ViewModel pattern
with one-off events through an `EventBus`.

Why Compose and a single Activity were chosen: not recorded.

## Consequences

- Screen security (`FLAG_SECURE`) and app lock are applied once, in `OarActivity`, and cover every
  screen. A new Activity or Fragment would sit outside them.
- The Compose UI could move to Compose Multiplatform with little change (Phase 13).

## Related rules

`ARCH-18` to `ARCH-26`, `ARCH-50`, `DEV-28` to `DEV-34`, `DEV-54`.
