# 0012. Domain currency and injected formatting services

- **Status:** Accepted
- **Date:** 2026-12-02 (PR #336, domain `Currency`); 2026-12-10 (PR #353, post-Koin cleanup)

## Context

`java.util.Currency`, `Locale` and `NumberFormat` were used in about 70 files, and kotlinx-datetime
cannot produce localized text such as "MMM d". The plan (Phases 2 and 3) adds a domain `Currency`
and formatting interfaces with Android implementations, and requires formatted output to stay the
same. The developer's working rule is to prefer plain classes injected through DI over `object`
singletons; PR #353 replaced the `LocaleUtil` and `TextFormat` objects on that basis. The commit
itself records no further reason.

## Decision

`Currency` holds only an ISO 4217 code. `CurrencyInfoProvider`, `NumberFormatter` and
`DateFormatter` are interfaces in `core/domain/service`, implemented by `JdkCurrencyInfoProvider`,
`JdkNumberFormatter` and `JdkDateFormatter` in `shared/androidMain` and bound as singles in Koin.
Composables read them through CompositionLocals provided by `OarActivity`; other code injects them.

## Consequences

- iOS needs its own implementations before it can show amounts or dates (none exist yet).
- Previews use preview defaults, because they run without Koin.

## Related rules

`ARCH-53`, `ARCH-101`, `DEV-15`, `DEV-39`.
