# 0010. Migrate to Kotlin Multiplatform in place, on an integration branch

- **Status:** Accepted
- **Date:** 2026-12-02 (PR #334, `KMP_MIGRATION_PLAN.md` and the import guardrails)

## Context

The plan states the goal: make the single-module Android app "KMP-ready while it keeps
shipping, so the later Compose Multiplatform conversion is mostly moving files", in the same repo,
converted in place. A scan of 46k lines found the blockers: `java.time`, `java.util.Currency`,
Hilt, Android-only Room APIs, Retrofit/OkHttp, Timber, Coil 2, Lottie, Parcelize, Android
resources and `android.*` imports in domain code.

## Decision

The migration runs in numbered phases, each one pull request of staged commits into the
integration branch `323-multiplatform-migration`, not `main`. No phase is meant to change
user-visible behaviour. `.github/scripts/check_kmp_imports.sh` counts files that still use the
blocked APIs and fails if a count rises above `.github/kmp-import-baseline.txt`; the baseline is
lowered as phases land. Firebase, Google sign-in, biometrics, notifications on iOS, moving tests
to common code and the iOS app are deferred.

## Consequences

- `main` keeps shipping the Android app; the integration branch takes `main`'s changes by rebase
  when the developer asks (it was rebased onto `main` on 2026-12-15).
- The documents on the integration branch describe the KMP code, and `main`'s describe the
  stable app.
- Every phase updates its section of the plan.

## Related rules

`DEV-03`, `DEV-06`, `DEV-80`, `ARCH-107`, `AGENT-22`.
