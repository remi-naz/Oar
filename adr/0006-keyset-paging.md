# 0006. Keyset paging instead of OFFSET paging

- **Status:** Accepted
- **Date:** 2026-07-16 (PR #153)

## Context

Long lists (transactions, tags, folders, schedules) used Room's default OFFSET-based paging. The
commit says keyset (seek) paging replaces it "for better performance on large datasets".

## Decision

Paged lists use `KeysetPagingSource`, `KeysetPagedQuery`, `KeysetCursor` and per-feature
`*PageKey` and `*PagedQueryBuilder` classes, with deterministic multi-column ordering. The same
change added a `cycle_id` + `timestamp` index on `transaction_table` (database version 8). In
Phase 6 the raw queries moved from `SupportSQLiteQuery` to `RoomRawQuery` so they work with Room
KMP.

## Consequences

- Every new paged list needs a page key and a query builder.
- Raw SQL is built in code, so every value must be bound as a parameter.
- `KeysetCursorTest` in `shared/commonTest` checks the seek logic on real SQLite on every target.

## Related rules

`ARCH-64`, `DEV-20`.
