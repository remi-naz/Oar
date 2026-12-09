# Oar: KMP base-prep plan (Android-first)

Goal: make the existing single-module Android app *KMP-ready* while it keeps shipping, so the later
Compose Multiplatform conversion is mostly moving files. Same repo, converted in place. DI target: **Koin**.

Rule for every phase: one or more PRs to the integration branch `323-multiplatform-migration`
(not `main`), each leaves the Android build, unit tests and Room migration tests green. No phase changes user-visible behaviour.

## Scan results (app module, ~46k LOC Kotlin, 619 files)

| Area | Current | Size | Blocker for KMP? |
|---|---|---|---|
| `java.time` | LocalDate (95 files), LocalDateTime (81), ZoneId (12), Instant (9), Duration (7), YearMonth/Period/Year (~13), `java.time.format` (6) | 111 files | Yes, pervasive |
| `java.util.Currency` | 63 files, plus `Locale`, `NumberFormat`, `Normalizer` | ~70 files | **Yes, not obvious up front** |
| Hilt/Dagger | 19 `@Module`, 30 `@HiltViewModel`, ~29 `@Inject`, 7 `@HiltWorker`-style workers | 69 files | Yes |
| Room | v14, 14 schema JSONs, 4 FTS entities, custom migrations/triggers, 53 files | | Needs Room-KMP readiness |
| Room raw SQL | `SupportSQLite*` / `SimpleSQLiteQuery` in 16 files (keyset paged query builders, DAOs, `BackupService`) | 16 files | **Yes** (`SupportSQLite` is Android-only) |
| Paging | 58 files | | No (Paging 3.3+ is KMP) |
| DataStore | 7 files, with `datastore-tink` (`AeadSerializer`, Tink) for encrypted backup prefs | | Tink part is JVM-only |
| Retrofit/OkHttp | 6 files (`GDriveApi`, token interceptor, `BackupRepositoryImpl`) | small | Yes |
| Timber | 3 files (`LogUtil`, `FileLoggingTree`, `OarApplication`) | tiny | Yes |
| Coil 2 | 1 file | tiny | Yes |
| Lottie | 7 files | small | Yes |
| Crypto | `Argon2CryptoManager` (argon2kt), `DefaultCryptoManager` (Keystore/`javax.crypto`), jBCrypt, Tink | ~8 files | Yes, platform-specific |
| Keval (`ExpEvalService`) | 1 file | tiny | Verify KMP support |
| WorkManager | 7 workers + 2 managers behind interfaces | 17 files | Stays Android-only |
| Firebase / Credentials / GMS | 11 files | | Deferred (decide later) |
| Biometric | 3 files | | Deferred (`expect`/`actual` later) |
| Parcelize / `Parcelable` | 8 files (`UiText`, `OarNavResults`, models) | | Yes |
| `android.*` imports | 87 files; `Context` in 56 | | Domain/VM leakage to audit |
| `R.string` and resources | 136 files, `strings.xml` 713 lines | | Later: Compose Resources |
| Tests | 24 files (Robolectric + fakes + Truth) | | Port later |

Positives: Navigation 3, Room 2.8, DataStore, Lifecycle/ViewModel, Paging are already KMP-capable
artifacts. `BackupWorkManager` / `AppInitWorkManager` already sit behind interfaces. Feature layout
is already `data / domain / presentation` per feature.

## Phases (in order, with rationale)

### Phase 0: Baseline and guardrails (1 PR)
- Confirm `./gradlew testProductionDebugUnitTest` etc. is green on `main`; note any pre-existing failures.
- Tag current `main` as `pre-kmp` for a permanent reference.
- Add a `docs`-free tracking checklist (this file). Optionally add a Gradle lint/detekt rule or
  grep CI check later to ban new `java.time` / `javax.inject` / `timber` imports as phases land.

### Phase 1: Logging, Timber to Kermit (1 small PR)
- Replace Timber with Kermit; port `FileLoggingTree` to a Kermit `LogWriter`; keep `LogUtil` API
  (`logI`, ...) so call sites don't change. `LogRedactorTest` must stay green.
- Risk: low.

### Phase 2: Currency and locale abstraction (2 PRs)
**Added because the scan found it: `java.util.Currency` is used in 63 files.**
- Introduce a domain-owned `Currency` (code, symbol/display name via a provider) and a
  `CurrencyFormatter`/`LocaleProvider` interface. Android implementation wraps `java.util.Currency`,
  `NumberFormat`, `Locale`. Later an iOS `actual` uses `NSNumberFormatter`/`NSLocale`.
- PR 2a: introduce abstraction + Android impl. PR 2b: mechanical call-site migration, then remove
  direct `java.util.Currency` imports from domain/UI.
- Includes `CurrencyInitWorker` (which builds the currency list) and Statistics currency-mismatch
  handling (see project memory), so verify those paths specifically.
- Risk: medium (wide, but mechanical; formatting output must stay byte-identical, so snapshot a few
  formatted values in tests first).

### Phase 3: `java.time` to kotlinx-datetime (biggest phase, 4-5 PRs)
Per the existing UTC memory: DB stores UTC instants, domain keeps local `LocalDateTime`. That
convention is preserved.
- 3a: Add `kotlinx-datetime` (use `kotlin.time.Instant`/`Clock`, `kotlin.time.Duration` from the stdlib on
  Kotlin 2.4). Add a `core/domain/util/datetime` layer: `Clock`/`TimeZone` providers (testable
  "now"), conversion helpers, and replacements for things kotlinx-datetime lacks (`YearMonth`
  equivalent, `Year`, `ChronoUnit`-style math, `DayOfWeek` helpers).
- 3b: **Locale-aware formatting** (`java.time.format`, 6 files, plus `DateFormat.is24Hour` in
  Android): define a `DateTimeFormatterService` interface, with an Android implementation using
  `DateTimeFormatter`. kotlinx-datetime cannot localise "MMM d"-style output.
- 3c: Room `DateTimeConverter` + entities/DAOs (53 Room files). DB column values must not change; add a
  converter test asserting round-trip of stored values, plus existing migration tests.
- 3d: Domain (cycle/schedule calculators, repositories), in feature batches. Their tests
  (`CycleDateCalculatorTest`, `ScheduleDateCalculatorTest`) are the safety net; extend them (month
  ends, DST, leap days) *before* migrating.
- 3e: UI/presentation + remaining stragglers; add a CI grep to forbid `java.time`.
- Risk: **high for subtle behaviour** (DST, month-end arithmetic, `Period` semantics). Mitigate with
  characterization tests written against the old implementation first.

### Phase 4: Networking, Retrofit/OkHttp to Ktor (1-2 PRs)
- Only the Google Drive backup stack. Ktor client (OkHttp engine on Android), `ContentNegotiation`
  with kotlinx-serialization, `Auth` bearer plugin replacing `GoogleAccessTokenInterceptor`.
- Streaming upload/download of backup files needs care (Retrofit `ResponseBody`/`RequestBody` today).
- Risk: low-medium; verify real backup + restore on a device.

### Phase 5: Crypto and security seams (1-2 PRs)
- Put `CryptoManager`, `Argon2`, BCrypt, `ExpEvalService` behind common interfaces (some already are).
  Android implementations stay as is (Keystore, `javax.crypto`, argon2kt, Tink). iOS `actual`s come
  during the real KMP phase (CryptoKit / a KMP argon2 lib).
- Check whether Keval is KMP (it appears to be); if so keep it, otherwise wrap it.
- Isolate `BackupEncryptionDataStoreSupport` (Tink `AeadSerializer`): plain DataStore will become
  common; the encrypted serializer needs an `expect`/`actual`.
- Risk: medium. **Must not change key derivation or ciphertext format**, so existing backups still restore.

### Phase 6: Room KMP readiness (2-3 PRs)
- Remove `SupportSQLiteQuery` / `SimpleSQLiteQuery` / `openHelper` from the 16 files above. The keyset
  paged-query builders (`KeysetPagedQuery`, `*PagedQueryBuilder`, `*Dao`) need a design: KMP Room
  supports `@RawQuery` only with `RoomRawQuery`, so either migrate to that or move to
  fixed `@Query` variants. Investigate before committing to one.
- Switch Android to the **SQLite Driver API** (`BundledSQLiteDriver`) and `SQLiteConnection`-based
  migrations (`Migration` using `SQLiteConnection`, not `SupportSQLiteDatabase`). Verify the 4 FTS
  entities and the trigram/archive migrations (`TagTrigramMigrationTest`, `FolderArchiveMigrationTest`)
  work on the bundled SQLite. Bundled SQLite also changes the SQLite version and FTS availability.
- Make all DAO functions `suspend` or `Flow`-returning (KMP Room disallows blocking DAOs; scan found
  several non-suspend queries, e.g. aggregate getters).
- Rework `BackupService`, which touches the DB file directly (copy/restore); KMP path handling differs.
- Risk: **highest data-safety risk in the plan** (user financial data, 14 schema versions).
  Do on a branch with full migration tests; consider a fresh-install and an upgrade-from-v1..v13 matrix.

### Phase 7: Hilt to Koin (4-5 PRs, can run in parallel with 3-6 on a separate set of files)
- Koin 4.x + `koin-compose-viewmodel` (+ Navigation 3 ViewModel scoping). Constructor `@Inject`
  classes become `singleOf` / `factoryOf` / `viewModelOf`; the 19 `@Module`s become Koin `module { }`s
  (they are already split per feature, so migrate feature by feature).
- `SavedStateHandle` is used in 25 files; confirm each VM gets it correctly via Koin.
- Workers (`@HiltWorker` pattern) become `workerOf` (`koin-androidx-workmanager`).
- Co-existence: Hilt and Koin can run side by side during the transition; use a temporary bridge so
  migrated Koin code can read still-Hilt singletons (DB, DataStore, `OarApplication`) until the
  last PR removes the Hilt plugin/KSP.
- Add a Koin `verify()` / `checkModules` test to replace Hilt's compile-time graph validation. Add
  `Qualifier`s (`javax.inject.Qualifier` used in 2 files) as Koin named qualifiers.
- Risk: medium. Runtime failures replace compile-time ones, so the verify test is mandatory.

### Phase 8: Android-leakage cleanup (2-3 PRs)
- `Parcelable`/`Parcelize` (8 files: `UiText`, `OarNavResults`, models) to `@Serializable` (Nav3 keys
  already use kotlinx-serialization).
- Remove `Context`/`android.*` from domain and ViewModels (56/87 files): resource-string lookup
  via `UiText` + a resolver, `Intent`/`PendingIntent`/`AlarmManager`/notification code behind
  interfaces (reminder receivers, `CycleCompletionReceiver`, app lock). Most of this code is
  legitimately Android-only; the goal is just that nothing in `domain/` or `presentation/` VMs
  imports `android.*`.
- Workers stay Android-only, behind the existing `*WorkManager` interfaces.
- Done: workers and broadcast receivers under `domain/` keep their class names (WorkManager's DB,
  pending alarms and receiver enabled-state persist them); `check_kmp_imports.sh` lists them by
  name and they move to `androidMain` unchanged. Everything else in `domain/` and every ViewModel
  is free of `android.*`.

### Phase 9: UI libraries (1-2 PRs)
- Coil 2 to Coil 3 (1 file), Lottie to Compottie (7 files, `res/raw` JSON assets will move to
  Compose Resources later), `core/ui/components/Button.kt` has a GMS import to inspect.
  - Done: Coil 3.7.0 with `coil-network-ktor3`, Compottie 2.4.0. Animation JSON is still read from
    `res/raw`. `GoogleSignInButton` keeps the Play Services `SignInButton` as Android-only UI for now;
    replace it with a Compose button when the onboarding sign-in page moves to shared code.
- Material icons (`material-icons-extended`) still works in CMP but is deprecated for new versions;
  decide later whether to vendor the icons.

### Deferred (decide after base is ready)
Firebase (Auth, Crashlytics, Remote Config, Messaging), Google sign-in/Credentials, biometrics,
notifications/alarms/boot receivers on iOS, Compose Resources migration for `strings.xml`
(713 lines, 136 usages), test migration (Robolectric to common tests), and the actual Gradle
conversion (`androidApp` + `shared` modules, iOS host app).

## Suggested order
0, 1, then **start 2 and 7 in parallel** (different files), then 3, 4, 5, 6, 8, 9.
Phase 6 (Room) and Phase 3 (dates) touch the same DB files, so do not run them concurrently.

## Open questions
1. Phase 6: `RoomRawQuery` vs fixed `@Query` for keyset pagination. Needs a spike.
2. Is a one-way DB format/backup compatibility guarantee needed between Android versions? (Assumed yes.)
3. Keep `material-icons-extended` or vendor icons?
