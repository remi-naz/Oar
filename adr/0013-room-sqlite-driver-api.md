# 0013. Room on the SQLite driver API with the platform SQLite

- **Status:** Accepted
- **Date:** 2026-12-08 (PR #345, migration Phase 6)

## Context

Room KMP does not support `SupportSQLiteQuery`, `SimpleSQLiteQuery` or the open helper, and it
needs `suspend` or `Flow` DAO functions. The plan called this phase the "highest data-safety
risk" and suggested the bundled SQLite driver. The builder that landed uses `AndroidSQLiteDriver`;
its code comment gives the reason: the platform SQLite through the KMP driver API keeps the "same
SQLite build and FTS support as before".

## Decision

`OarDatabase` runs on the SQLite driver API with `AndroidSQLiteDriver` on Android. Migrations and
callbacks work on `SQLiteConnection`. Multi-step writes use `withWriteTransaction`, because Room's
`withTransaction` fails once a driver is set. Raw queries use `RoomRawQuery`. In Phase 11 the
Room layer and the schemas moved to `shared`, and `clearAllTables()` (Android-only) went behind
`DatabaseCleaner`.

## Consequences

- FTS behaviour is the platform's, as before. Tests in `commonTest` use the bundled driver.
- `fallbackToDestructiveMigration` is still on, so missing migrations still wipe data.

## Related rules

`ARCH-15`, `ARCH-60` to `ARCH-66`, `DEV-40`, `DEV-41`.
