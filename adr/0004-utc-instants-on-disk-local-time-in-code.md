# 0004. UTC instants on disk, local date-times in code

- **Status:** Accepted
- **Date:** 2026-06-30 (PR #110, issue #74 "change timestamp handling to UTC")

## Context

Before this change, date-times were stored as local-time strings. The commit "Migrate date-time
storage to UTC timestamps" changed the database to version 6 with `MIGRATION_5_6`, which converts
the stored local strings to UTC ISO strings in the transactions, schedules, folders and tags
tables, and changed the last-backup preference to a UTC instant. The reason for the change is not
written in the commit beyond the issue title.

In Phase 3 of the KMP migration (PR #337, 2026-12-02) `java.time` was replaced by
kotlinx-datetime, keeping this convention; the plan says the convention "is preserved".

## Decision

`DateTimeConverter` stores a `LocalDateTime` as a UTC instant string (for example
`2026-06-30T05:00:00Z`) and reads it back in the device's time zone. It still reads the old
local-time strings. `LocalDate` is stored as `yyyy-MM-dd` with no time zone. Domain and UI code
work with local `LocalDateTime`.

## Consequences

- Stored moments stay correct when the device's time zone changes; displayed times follow the
  device.
- The converter's output format can never change without a migration.
- Date and cycle logic needs tests for month ends, leap days and DST.

## Related rules

`ARCH_62`, `DEV_42`, `DEV_66`.
