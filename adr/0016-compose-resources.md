# 0016. Compose Resources for strings, drawables, font and animations

- **Status:** Accepted
- **Date:** 2026-12-14 (PR #369, Phase 12 strings; PR #371, Phase 13 drawables, font and Lottie)

## Context

Domain enums and `UiText` held Android resource IDs, which common code cannot use. The Phase 10
plan considered moving strings first and rejected it, because it "keeps domain tied to UI
resources and puts the largest resource change before anything else has moved". Phase 13 moved
the drawables, the font and the Lottie files because state classes held drawable IDs and the
ViewModels and UI had to move together.

## Decision

Strings, plurals, drawables, the font and Lottie JSON live in
`shared/src/commonMain/composeResources`, accessed through the generated `Res` class in
`dev.ridill.oar.shared.resources`. `UiText` holds `StringResource` and saves it by key. Strings
that only Android platform code reads (manifest, notifications, worker progress, the biometric
prompt) stay in `app/src/main/res`.

## Consequences

- Compose Resources formats only positional placeholders and formats `%d` with `toString()`
  (Latin digits), which changed two statistics strings for non-Latin-digit locales.
- Renaming a string key can break restoring saved state.
- 87 unused strings moved as they were.

## Related rules

`DEV-35` to `DEV-38`, `DEV-49`, `DEV-77`, `ARCH-52`.
