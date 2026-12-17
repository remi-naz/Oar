# Architecture decision records

Each file in this folder records one decision about how Oar is built: what was decided, when, why,
and what follows from it. The rule documents ([ARCHITECTURE.md](../ARCHITECTURE.md),
[DEVELOPMENT_STANDARDS.md](../DEVELOPMENT_STANDARDS.md), [UI_STANDARDS.md](../UI_STANDARDS.md),
[CLAUDE.md](../CLAUDE.md)) say what to do;
these records say why.

The records were first written on 2026-12-15 from the code, the existing documents, the
migration plan and the git history. A record only gives reasons that were written down at the
time (a commit message, a code comment, the migration plan, the README or the privacy policy).
Where nothing was written down, the record says "not recorded" instead of guessing.

## Format

File name: `NNNN-short-title.md`, numbered in order from `0001`.

```markdown
# NNNN. Title

- **Status:** Accepted | Superseded by NNNN | Deprecated
- **Date:** YYYY-MM-DD (when the decision was made or first landed)

## Context
What was true and what problem needed a decision. Cite PRs, commits or files.

## Decision
What was decided, in a few plain sentences.

## Consequences
What follows, good and bad, including risks and what it rules out.

## Related rules
The rule IDs that carry this decision (`ARCH-`, `DEV-`, `AGENT-`).
```

Rules for records:

- Numbers are never reused, and a record is never deleted.
- A record is never rewritten to describe a new decision. When a decision changes, write a new
  record, set the old one's status to "Superseded by NNNN", and leave the rest of it alone.
  Fixing a typo or a broken link is fine.
- A new decision gets its record in the same branch and the same `docs:` commit as the rule
  changes it brings, with the developer's approval (`DEV-86`, `AGENT-25`, `AGENT-13`).

## Index

| No. | Decision | Status | Date |
|---|---|---|---|
| [0001](0001-local-first-with-optional-encrypted-drive-backup.md) | Local-first storage with optional encrypted Google Drive backup | Accepted | 2025-05-21 |
| [0002](0002-kotlin-compose-single-activity.md) | Kotlin, Compose and a single Activity | Accepted | 2025-05-21 |
| [0003](0003-money-stored-per-row-with-currency-code.md) | Money stored per row with its own currency code, never converted | Accepted | 2025-05-21 |
| [0004](0004-utc-instants-on-disk-local-time-in-code.md) | UTC instants on disk, local date-times in code | Accepted | 2026-06-30 |
| [0005](0005-navigation-3.md) | Navigation 3 with typed keys | Accepted | 2026-07-02 |
| [0006](0006-keyset-paging.md) | Keyset paging instead of OFFSET paging | Accepted | 2026-07-16 |
| [0007](0007-backup-encryption-argon2-and-tink.md) | Argon2id backup encryption, and a Tink-encrypted secrets store | Accepted | 2026-08-01 |
| [0008](0008-release-pipeline.md) | Tag-driven release pipeline to Google Play | Accepted | 2026-08-15 |
| [0009](0009-alarmmanager-for-app-lock.md) | AlarmManager timer for app lock | Accepted | 2026-11-09 |
| [0010](0010-kotlin-multiplatform-migration-in-place.md) | Migrate to Kotlin Multiplatform in place, on an integration branch | Accepted | 2026-12-02 |
| [0011](0011-kermit-logging.md) | Kermit for logging | Accepted | 2026-12-02 |
| [0012](0012-domain-currency-and-formatting-services.md) | Domain currency and injected formatting services | Accepted | 2026-12-02 |
| [0013](0013-room-sqlite-driver-api.md) | Room on the SQLite driver API with the platform SQLite | Accepted | 2026-12-08 |
| [0014](0014-koin-for-dependency-injection.md) | Koin instead of Hilt | Accepted | 2026-12-09 |
| [0015](0015-one-shared-module-same-packages.md) | One `shared` module with unchanged packages | Accepted | 2026-12-13 |
| [0016](0016-compose-resources.md) | Compose Resources for strings, drawables, font and animations | Accepted | 2026-12-14 |
| [0017](0017-spacing-scale-and-ui-standards.md) | A 4 dp spacing scale and a UI rules document | Accepted | 2026-12-17 |
