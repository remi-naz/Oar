# 0014. Koin instead of Hilt

- **Status:** Accepted
- **Date:** 2026-12-09 (PR #347, migration Phase 7); the plan named Koin as the DI target on
  2026-12-02

## Context

Hilt and Dagger run only on Android/JVM, so the plan lists them as a KMP blocker (19 modules, 30
ViewModels, 7 workers). The plan names Koin as the target with `koin-compose-viewmodel` for
Navigation 3 scoping and `koin-androidx-workmanager` for workers, and notes the cost: runtime
failures replace compile-time ones, "so the verify test is mandatory". Why Koin rather than
another multiplatform DI library: not recorded.

## Decision

All DI is Koin. Modules are listed in `oarModules`; shared modules live in `shared`, Android ones
in `app`. Qualifiers are the `OarQualifier` enum. Workers are created by `KoinWorkerFactory`.
`KoinGraphTest` resolves every definition and scans the sources for unregistered ViewModels and
workers.

## Consequences

- A missing binding is found by `KoinGraphTest`, not by the compiler.
- Generic bindings need qualifiers because Koin keys by erased class.

## Related rules

`ARCH-30` to `ARCH-36`, `DEV-25` to `DEV-27`.
