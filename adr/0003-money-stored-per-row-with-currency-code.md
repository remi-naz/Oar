# 0003. Money stored per row with its own currency code, never converted

- **Status:** Accepted
- **Date:** 2025-05-21 (`currency_code` columns are in the first code upload)

## Context

Transactions, schedules, money piles and budget cycles each have an amount. People may record
spending in more than one currency.

## Decision

Every row that holds money stores `amount` as a `Double` and its own ISO 4217 `currency_code`
next to it. The app never converts between currencies. Since 2026-12-02 (PR #336) the domain uses
its own `Currency` type (a code only), with symbols, names and fraction digits from
`CurrencyInfoProvider` (0012).

Why `Double` and why no conversion: not recorded.

## Consequences

- Totals are only meaningful per currency; screens that sum amounts must group or filter by
  currency.
- `Double` can carry rounding error for some decimal amounts; nothing in the code works around it.
- Changing the type or adding conversion would be a schema and behaviour change (`DEV-40`).

## Related rules

`ARCH-63`, `DEV-40`, `DEV-39`.
