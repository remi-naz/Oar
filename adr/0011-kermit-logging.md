# 0011. Kermit for logging

- **Status:** Accepted
- **Date:** 2026-12-02 (PR #335, migration Phase 1)

## Context

Logging used Timber, which is JVM-only, in three files. The plan's Phase 1 replaces it with
Kermit and ports the file logger to a Kermit `LogWriter`, keeping the `logI` / `logD` / `logW` /
`logE` API so call sites do not change, and keeping `LogRedactorTest` green.

## Decision

`core/domain/util/LogUtil.kt` wraps Kermit's `Logger`. `OarApplication` sets the writers: the
platform writer in debug and internal builds, and `FileLogWriter` (with `LogRedactor`) in every
build, so users can export redacted logs from Help.

## Consequences

- Logging works from common code.
- Redaction catches some personal data patterns, not all.

## Related rules

`DEV_52`, `DEV_59`, `ARCH_95`.
