# 0015. One `shared` module with unchanged packages

- **Status:** Accepted
- **Date:** 2026-12-13 (PR #365, migration Phase 10)

## Context

The Phase 10 plan records the choice: one `shared` KMP module, "keeping today's `dev.ridill.oar.*`
packages so class names, R8 rules and serialized navigation keys do not change", with `app` as the
Android application depending on it. Feature modules come later "only if build times call for
it". iOS targets are compile-only, because "compiling for iOS is what proves `commonMain` has no
JVM-only API in it".

## Decision

`:shared` targets Android, `iosArm64` and `iosSimulatorArm64`, with `commonMain`, `androidMain`,
`iosMain` and `commonTest`. Code moved there in Phases 10 to 13 (domain, data, ViewModels, UI)
with packages unchanged. Android entry points stored by name stay in `app`.

## Consequences

- The same package can be split across two modules.
- A class keeps its package when it moves, so stored names never change.
- `shared` must compile for iOS on every change.

## Related rules

`ARCH-01`, `ARCH-02`, `ARCH-08`, `ARCH-09`, `ARCH-100` to `ARCH-106`, `DEV-79`.
