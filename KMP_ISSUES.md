# KMP sub-issues for #323

On https://github.com/remi-naz/Oar/issues/323 use **Create sub-issue**, then paste each title and body.
Suggested for each: label `enhancement`, assignee `remi-naz`.
Each body ends with: `Part of #323. Details: KMP_MIGRATION_PLAN.md`

---

## 1. KMP Phase 0: Baseline and guardrails

- Confirm unit tests and Room migration tests are green on `main`
- Tag current `main` as `pre-kmp`
- Optional: CI grep checks banning `java.time`, `javax.inject`, `timber` imports as phases land, and `android.*` in `domain/`

## 2. KMP Phase 1: Timber to Kermit

- Replace Timber (3 files) with Kermit; port `FileLoggingTree` to a Kermit `LogWriter`
- Keep the `LogUtil` API so call sites are unchanged; `LogRedactorTest` stays green

## 3. KMP Phase 2: Currency and locale abstraction

`java.util.Currency` is used in ~63 files, plus `Locale`/`NumberFormat`.
- Domain-owned `Currency` + `CurrencyFormatter`/`LocaleProvider` interfaces with an Android implementation
- Mechanical call-site migration; formatted output must stay identical (snapshot tests first)
- Verify `CurrencyInitWorker` and Statistics currency-mismatch handling

## 4. KMP Phase 3: java.time to kotlinx-datetime

~111 files. Keep the convention: DB stores UTC instants, domain uses local LocalDateTime.
- 3a: datetime helper layer (Clock/TimeZone providers, YearMonth/Year/ChronoUnit replacements)
- 3b: `DateTimeFormatterService` for locale-aware formatting (6 files)
- 3c: Room `DateTimeConverter` + entities/DAOs, with stored values unchanged
- 3d: domain/repositories in feature batches; extend Cycle/Schedule calculator tests first (DST, month ends, leap days)
- 3e: UI stragglers + CI grep forbidding `java.time`

Do not run concurrently with the Room phase.

## 5. KMP Phase 4: Retrofit/OkHttp to Ktor

Google Drive backup stack only (~6 files): Ktor client with OkHttp engine, kotlinx-serialization, Auth bearer plugin replacing `GoogleAccessTokenInterceptor`. Verify streaming upload/download and a real backup/restore on device.

## 6. KMP Phase 5: Crypto and security seams

- Put CryptoManager, Argon2, BCrypt and ExpEvalService behind common interfaces (Android impls unchanged)
- Check Keval KMP support
- Isolate the Tink `AeadSerializer` in `BackupEncryptionDataStoreSupport` for a later expect/actual
- Key derivation and ciphertext format must not change; existing backups must restore

## 7. KMP Phase 6: Room KMP readiness

- Remove `SupportSQLiteQuery`/`SimpleSQLiteQuery`/`openHelper` from 16 files (keyset paging builders, DAOs, `BackupService`); spike `RoomRawQuery` vs fixed `@Query`
- Switch to SQLite driver API (`BundledSQLiteDriver`) and `SQLiteConnection` migrations
- Verify 4 FTS entities and trigram/archive migrations on bundled SQLite
- Make all DAO functions suspend/Flow
- Rework `BackupService` DB file handling

Highest data-safety risk: full migration matrix (v1..v14 upgrades and fresh install).

## 8. KMP Phase 7: Hilt to Koin

- Koin 4.x + `koin-compose-viewmodel` (Nav3 scoping); 19 modules, 30 ViewModels, 7 workers (`workerOf`)
- Confirm `SavedStateHandle` use (25 files) and qualifiers
- Temporary Hilt-to-Koin bridge during migration; remove Hilt plugin/KSP in the last PR
- Add Koin `verify()`/check test replacing Hilt's compile-time validation

Can run in parallel with Phase 2.

## 9. KMP Phase 8: Android-leakage cleanup

- Parcelable/Parcelize (8 files incl. UiText, OarNavResults) to @Serializable
- Remove `Context`/`android.*` from domain and ViewModels behind interfaces; workers/receivers stay Android-only behind the existing interfaces
- Add CI check: no `android.*` in `domain/`

## 10. KMP Phase 9: UI libraries (Coil 3, Compottie)

- Coil 2 to Coil 3 (1 file)
- Lottie to Compottie (7 files)
- Inspect GMS import in `core/ui/components/Button.kt`
- Decide on `material-icons-extended` vs vendored icons
