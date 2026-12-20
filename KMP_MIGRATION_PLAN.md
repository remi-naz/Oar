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
  - Decided: `RoomRawQuery`. Every keyset `*PagedQueryBuilder` builds one through
    `KeysetPagedQuery` for an `@RawQuery` DAO method, FTS matching included, and Paging 3 loads
    through `KeysetPagingSource`. `KeysetCursorTest` checks the seek logic on every target
    (adr/0006, `ARCH-64`).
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
- Material icons (`material-icons-extended`) still works in CMP but is deprecated for new versions.
  - Decided: vendor the icons. #366 replaced them with vector drawables and removed the
    dependency; the icons now live in Compose Resources (`DEV-38`).

### Phase 10: Module split, scaffold `shared` and move the domain layer (staged commits, 1 PR)

**Survey (2026-12-10).** 148 files live under `*/domain/`. 55 of them (models, repository and
service interfaces) only depend on Kotlin, kotlinx and each other and can move as they are. The
other 93 are held back by a few root causes:

| Root cause | Files | Handling in this phase |
|---|---|---|
| Android resource IDs (`R.string`/`R.drawable`, `@StringRes`/`@DrawableRes`) in enums, `PartOfDay`, `BackupInterval` | ~22 | Domain enums drop resource IDs; presentation maps enum to resource (`val FundMovement.labelRes`) |
| `Result.Error` carries `UiText`, whose `asString()` needs Android `Context`/Compose `stringResource` | 1 (blocks ~25) | `UiText` data moves to common; `asString()` stays in `app` as extensions |
| Compose `Color` getters on models (`Tag`, `MoneyPileDetails`, transaction entries) | 7 | Models keep `colorCode: Int`; `color` becomes a presentation extension |
| Android entry points (9 workers, 5 receivers) | 14 | Stay in `app` with unchanged fully qualified names |
| Firebase wrappers, `OarFirebaseMessagingService`, `PushMessage` | 6 | Stay in `app` (move to a `data` package); interfaces go to common |
| Implementations or `data` imports inside `domain` (eg. `PileSweepOutRepositoryImpl`, `OarDatabase`, `NotificationHelper`) | ~12 | Implementations move to `data` packages in `app`; interfaces stay in domain |
| `WorkInfo` in `BackupWorkManager`/`BackupSettingsRepository` | 2 | Replace with a domain work-state type |
| `WindowInsets` helper in `HelperExt` | 1 | Move that helper to `core/ui/util` |
| `java.text.Normalizer` in `TextNormalizer` | 1 | Stays in `app` until its own issue |

Keval and Kermit are multiplatform, so `ExpEvalService` and `LogUtil` only need their common
artifacts.

**Module layout.** One `shared` KMP module, keeping today's `dev.ridill.oar.*` packages so class
names, R8 rules and serialized navigation keys do not change. `app` stays the Android application
and depends on `shared`. Split `shared` into feature modules later only if build times call for it.

- Plugins: `org.jetbrains.kotlin.multiplatform`, `com.android.kotlin.multiplatform.library`
  (AGP 9's KMP Android target), kotlinx-serialization. Compose Multiplatform is not needed until
  Phase 12/13, because domain will no longer use Compose types.
- Targets: `android` plus `iosArm64` and `iosSimulatorArm64`, compile-only for now. Compiling for
  iOS is what proves `commonMain` has no JVM-only API in it.
- Source sets: `commonMain` (domain), `androidMain` (`JdkCurrencyInfoProvider`, `JdkNumberFormatter`,
  `JdkDateFormatter`, other Android implementations of domain interfaces as they move).
- Koin: `koin-core` in common. Definitions that need Android stay in `app` modules.
- Tests: stay in `app` for this phase, testing `shared` classes through the dependency. Moving them
  to `commonTest` is Phase 15.
- Guard: `check_kmp_imports.sh` also scans `shared/src`, and fails on `android.*`/`java.*`
  imports in `shared/src/commonMain`.

**Commit order.**
1. Scaffold `shared` (build files, targets, empty source sets) and make `app` depend on it.
2. Decouple domain from Android inside `app`, per the table above. Behaviour stays the same.
3. Move the clean domain files to `shared/commonMain` and the Jdk* formatters to `androidMain`.
4. Common Koin module for what moved; `KoinGraphTest` still covers the whole graph.

**Done when** the app builds and behaves as before (spot-checked on a device), unit tests pass, and
`shared` compiles for Android and both iOS targets.

**Alternative considered.** Do Compose Resources (Phase 12) first, so domain enums could reference
`Res.string.*` from common code instead of losing their resource IDs. Rejected: it keeps domain tied
to UI resources and puts the largest resource change before anything else has moved.

### Phase 11: Move the data layer to `shared` (staged commits, 1 PR)

Branch: `356-kmp-phase-11-move-the-data-layer-to-shared`, PR into `323-multiplatform-migration`.

**Stays in `app`:**
- Notifications, alarms and the receiver service: `*NotificationHelper`,
  `CycleCompletionNotifications`, `AlarmManager*`, `CycleAlarmManager`, `AndroidReceiverService`,
  `PendingIntents`.
- WorkManager implementations: `AppInitWorkManagerImpl`, `BackupWorkManagerImpl`.
- The Drive backup stack: `GDriveApi`, `GoogleAccessTokenPlugin`, the 5 DTOs, `BackupFileMapper`,
  `BackupService`, `BackupRepositoryImpl`, `tryNetworkCall` in `Utils.kt`.
- Crypto (`Argon2CryptoManager`, `DefaultCryptoManager`, `DefaultKeystoreCryptoManager`) and Tink
  (`BackupEncryptionSerializer`, `BackupEncryptionDataStoreSupport`).
- Firebase: `FirebaseAuthService`, `AccountMapper`, `AuthRepositoryImpl`, Crashlytics, Remote
  Config, `PushMessagingManager`, `PushMessageMapper`.
- Logging (`LogFileManager`, `FileLogWriter`), `AndroidConnectivityObserver`,
  `ConnectivityObserver`, `BuildUtil`, `JvmExts`.
- Repositories that use `R.string`: `BudgetCycleRepositoryImpl`, `PileFundMovementRepositoryImpl`,
  `PileSweepOutRepositoryImpl` and `AllSchedulesRepositoryImpl` (its error messages). They move in
  Phase 12, once their strings come from Compose Resources (`Res.string`).
  `PileFundMovementRepositoryImpl` saves a localized string (`pile_tx_linked_tx_note`) as a
  transaction note, so that text must come out the same after the move.
- `AuthRepositoryImpl` (Firebase) and `BackupRepositoryImpl` (Drive, `Context`, crypto) stay until
  their deferred phases.

**Root causes fixed inside `app` first (commit 2):**
- `java.text.Normalizer` in `TextNormalizer` (used by `OarDatabase`'s `TagTrigramBackfillSpec` and
  `TagsRepositoryImpl`) becomes a `UnicodeNormalizer` interface with a JVM implementation.
- `AllSchedulesRepositoryImpl` puts `R.string` labels in `ScheduleListItemUiModel.TypeSeparator`.
  It becomes an enum that presentation maps to a string.

**Module layout.** Same `shared` module, same packages. Moved files go to `shared/commonMain`
unless noted. The DB and DataStore builders stay in `app/di/AppModule.kt`.

**Dependencies.**
- `libs.versions.toml`: plugin `androidx-room`; libraries `androidx-sqlite-core`
  (`androidx.sqlite:sqlite`), `androidx-sqlite-bundled` (tests only),
  `androidx-datastore-preferences-core`, `org-jetbrains-kotlin-test`.
- `shared/build.gradle.kts`: plugins KSP and `androidx.room`. `commonMain`: room-runtime,
  room-paging, sqlite, paging-common, datastore-preferences-core. `commonTest`: kotlin-test,
  sqlite-bundled, kotlinx-coroutines-test. KSP runs the Room compiler for `android`, `iosArm64` and
  `iosSimulatorArm64`. `room { schemaDirectory("$projectDir/schemas") }`.
- `app/build.gradle.kts`: drop the Room compiler, the `room.schemaLocation` KSP argument and the
  KSP plugin (Room is its only user), and room-ktx. Keep room-runtime and sqlite for the builder and
  `AndroidSQLiteDriver`. Debug test assets point at `$rootDir/shared/schemas`.
- `flow-combinetuple-kt` (`combineTuple` in `StatisticsRepositoryImpl`) is JVM-only, so that one use
  becomes `kotlinx.coroutines.flow.combine`. Presentation keeps the library.
- Host tests (`androidHostTest`) use `androidx-sqlite-bundled-jvm`, which has the desktop native
  library, in place of `sqlite-bundled-android`.

**Checks (2026-12-14).** room-paging 2.8.5 and datastore-preferences-core 1.3.0 resolve for
`iosArm64` and `iosSimulatorArm64`. `RoomDatabase.clearAllTables()` is Android-only in Room 2.8.5
(not in common or native), so `DataResetRepositoryImpl` goes through a `DatabaseCleaner` interface
(commit 8). `flow-combinetuple-kt` 1.3.0 is a JVM jar. The iOS tests compile but are not run yet:
the build Mac has no simulator.

**Commit order.**
1. Build setup: catalog, `shared` plugins and dependencies, no code moves.
2. Decouple inside `app`, behaviour unchanged: `UnicodeNormalizer` + `JdkUnicodeNormalizer`;
   `TagTrigramBackfillSpec` becomes a `@ProvidedAutoMigrationSpec` taking a `TrigramGenerator`,
   added to the builder with `.addAutoMigrationSpec(...)` (nothing else in the builder changes);
   `ScheduleSeparator` enum replaces the `R.string` labels; `trySuspend` moves to `TrySuspend.kt`;
   `java.io.IOException` becomes `okio.IOException` in the preference managers; `combineTuple` in
   `StatisticsRepositoryImpl` becomes `combine`.
3. Move the Room layer and schemas together: `core/data/db/*`, every `*/data/local/**` file,
   `TextNormalizer` and `TrigramGenerator` to `commonMain`, `JdkUnicodeNormalizer` to `androidMain`.
   `OarDatabase` gets `@ConstructedBy(OarDatabaseConstructor::class)`. `git mv app/schemas
   shared/schemas`; the JSON must not change. New `KeysetCursorTest` in `commonTest` on an in-memory
   `BundledSQLiteDriver` database. Migration, converter and trigram tests stay in `app`.
4. Move the DataStore preference managers. Builders, file names and
   `LegacyBackupEncryptionPreferencesMigration` stay in `AppModule`.
5. Move the mappers and repositories that do not depend on anything staying in `app`, plus
   `TrySuspend.kt`.
6. Common Koin module `SharedDataModule` for what moved, keeping today's single/factory scopes.
   `JdkUnicodeNormalizer` joins `SharedAndroidModule`. `app` keeps `OarDatabase`, the three
   DataStores, qualifiers and platform bindings. Lower the `check_kmp_imports.sh` baseline.
7. Move `OarQualifier` (a plain Koin qualifier enum) to `commonMain`, and with it the bindings that
   inject by qualifier: the three preference managers and the FolderList, AllPiles, PileDetail,
   Tags, Transaction and BackupSettings repositories. `app` still provides the DataStores, the
   application scope and the crypto managers.
8. `DatabaseCleaner` in `core/data/db` (`commonMain`), with `AndroidDatabaseCleaner` calling
   `clearAllTables()` in `androidMain`. `DataResetRepositoryImpl` uses it and moves to `commonMain`;
   its order of steps is unchanged. Hand-written `DELETE`s were rejected: they would have to track
   every table, including the FTS and trigram ones.

**What changed against the first plan.**
- `TransactionMapper` moved in commit 3, not 5: code in `app` can't smart-cast the nullable view
  properties of a class from another module.
- `MoneyPilesPagingSource`, `BackupEncryptionPreferencesManagerImpl` and the repository classes
  that were `internal` are public, because their bindings or tests were still in `app`.
- Room checks for provided auto-migration specs when it builds the database. Test builders and
  the migration helper add `TagTrigramBackfillSpec` through `DbTestSupport.kt`, and
  `OarDatabaseOpenTest` opens a database through the real Koin graph.
- The aggregations and currency Koin modules ended up empty and were removed.

**Done when** the app builds, unit and migration tests pass, `KeysetCursorTest` passes in
`commonTest`, the schema JSONs are unchanged renames, and `shared` compiles for Android and both
iOS targets.

### Phase 12: Strings to Compose Resources (staged commits, 1 PR)

Branch: `357-kmp-phase-12-compose-resources`, PR into `323-multiplatform-migration`.

**Setup.** `shared` applies `org.jetbrains.compose` 1.13.0 and the Compose compiler plugin (the
resources plugin requires it, and the compiler in turn needs `org.jetbrains.compose.runtime` on the
classpath). `components-resources` is an `api` dependency of `commonMain`, because `UiText` exposes
its types. `compose.resources { publicResClass = true; packageOfResClass =
"dev.ridill.oar.shared.resources"; generateResClass = always }`. The Android target sets
`androidResources { enable = true }` so the strings ship as assets, and `compileSdk` is 37.1 like
`app`, which Compose UI 1.13 requires.

**Strings.** 598 strings and 12 plurals moved to
`shared/src/commonMain/composeResources/values/strings.xml`. There are no translations. Compose
Resources only formats positional `%1$s`/`%1$d` and does not unescape `\'` or `\"`, so the copy uses
positional placeholders and plain quotes, and the one multi-line string is joined the way Android
collapsed it. A temporary `StringParityTest` (commit 1, removed in commit 3) compared every copied
string and plural with its Android original, with and without arguments, under Robolectric.

**Stayed Android** (`app/src/main/res/values/strings.xml`, 31 strings, text unchanged): `app_name`
(manifest label and the Drive backup file name; a copy also lives in Compose Resources for the UI),
the launcher shortcut label (`res/xml/shortcuts.xml`), the biometric prompt title and the
`tools:override` of the androidx.biometric message, notification channel and group names,
notification texts (backup failure, schedule reminder and its action, cycle completed and summary,
pile reminders), and the worker-only progress titles and result messages. The rule: a string stays
Android when only Android platform code (manifest/XML, notification helpers, workers) reads it; a
string any shared or Compose code uses moves, and platform code reads it with the suspend
`getString` (the backup/restore workers, `MarkScheduleAsPaidActionReceiver`, and
`postCycleCompleted`/`postCycleStartFailed`, which became suspend).

**UiText.** `UiText.StringResource(resource: StringResource, ...)` and
`UiText.PluralResource(resource: PluralStringResource, ...)`. Saved state stores the resource key and
looks it up in `Res.allStringResources`/`allPluralStringResources`, so it no longer depends on
build-specific Int IDs. `UiText.asString(context)` became the suspend `UiText.getString()`, used from
the `CollectFlowEffect` collectors and the snackbar controller. `@StringRes Int` holders (enum labels,
component parameters, `core/ui/resources` mappings) are `StringResource`.

**Repositories moved** to `commonMain` with unchanged packages, bindings in `sharedDataModule` with the
same factory scope: `BudgetCycleRepositoryImpl`, `PileFundMovementRepositoryImpl` (no longer takes a
`Context`; now public for its test), `PileSweepOutRepositoryImpl`, `AllSchedulesRepositoryImpl`
(`localizedMessage` became `message`). `CycleManager` and `PileReminder` are still bound in `app`.

**Persisted data.** No Room schema, migration, backup, DataStore key, WorkManager name or class name
changed. `pile_tx_linked_tx_note` is the one localized string written to the database. Its old text
was `Contribution to \'%s\'` and the new one is `Contribution to '%1$s'`; both produce
`Contribution to '<pile name>'`. `PileLinkedNoteTextTest` and `PileFundMovementRepositoryImplTest`
pin it.

**Behaviour changes.**
- `%1$d` strings (`statistics_day_x_of_y`, `statistics_tag_count`) are formatted with `toString()`,
  not `String.format` with the device locale, so locales with non-Latin digits now show Latin digits.
- The schedules list keys its sticky headers by `ScheduleSeparator.name` instead of the label text.
- The mark-as-paid notification title is read when the notification is updated, not when the
  broadcast arrives.

**Commit order.**
1. Compose Resources setup in `shared` and the strings copied, with the parity and pile note tests.
2. `UiText` switch and all call sites; platform code reads moved strings with `getString`.
3. Remove the moved strings from `app` and the parity test.
4. Move the four repositories and their Koin bindings.
5. This section.

**Left for later.** 87 strings have no code reference (old destination labels, content descriptions,
unused messages). They moved as they were; deleting them is a separate cleanup. Animation JSON in
`res/raw` and the drawables are still Android resources.

### Phase 13: Move the ViewModels and UI to `shared` (staged commits, 1 PR)

Branch: `358-kmp-phase-13-move-viewmodels-and-ui-to-shared`, PR into `323-multiplatform-migration`.

**Scope.** ViewModels and UI move together: state classes held drawable IDs, and the ViewModels use
the nav keys, theme and components, so they could not move apart. That pulled drawables, the font and
the Lottie files into Compose Resources in this phase.

**Moved to `commonMain`** with unchanged packages: `core/ui` (theme, components, nav keys, scenes and
result bus, resource mappings, formatting utilities; 63 files) and every feature's presentation package
(135 files: 29 ViewModels, their state, actions and UI models, screens, sheets and components).

**Stays in `app`:** `OarActivity`, `OarApplication`, `OarViewModel`, the receivers and deep links; the
`*NavEntries` files and `OarNavEntries` (they hold `Context`, activity result launchers and the
credential and authorization flows, and call the shared screens); `OnboardingScreen` with
`PermissionsPage` and `SignInAndDataRestorePage`; `Permissions`/`MultiplePermissions`,
`GoogleSignInButton`, `BiometricUtil`, `ContextExts`; the account credential and authorization
services; `CycleNotificationHelper` and the other notification helpers.

**Dependencies.** `shared/commonMain` gets Compose Multiplatform 1.13.0 foundation, animation, ui,
ui-tooling-preview, material3 and material3-window-size-class; JetBrains lifecycle 2.11.0
(viewmodel-compose, runtime-compose, viewmodel-navigation3); Navigation 3 runtime (androidx) and ui
(JetBrains 1.2.0); paging-compose; koin-compose-viewmodel; Coil and Compottie. `androidMain` gets
core-ktx. Coil's 3.7.0 iOS klibs are built with Kotlin 2.5, which Kotlin 2.4 cannot read, so `shared`
declares Coil 3.6.3; Android still resolves 3.7.0 from `app`. Raise it with Kotlin 2.5. `shared` uses
`app`'s compiler opt-ins. `flow-combinetuple-kt` (JVM-only) is removed: `combineTuple` and `Tuple4`
to `Tuple15` are our own, in `core/domain/util/CombineTuple.kt`, built on kotlinx `combine`.

**Platform seams.**
- `expect`/`actual`: `isDynamicColorSupported`, `dynamicColorScheme` and `StatusBarAppearance` (theme),
  `is24HourFormat` (iOS reads `NSDateFormatter`'s "j" template), the preview defaults of the
  formatting CompositionLocals (the Jdk* services on Android, an error on iOS until it has its own), and
  `rememberWaveShader` (the AGSL wave on Android 13+, the flat fill elsewhere and on iOS).
- Interfaces: `LogExporter` (implemented by `LogFileManager`) for `HelpViewModel`. `CredentialError`
  is a domain enum, so ViewModels do not see `CredentialService`.
- Parameters: `HelpScreen` takes the version name and opens URLs as strings;
  `AllSchedulesScreen` takes `isNotificationPermissionGranted` instead of `PermissionState`.
- `BackHandler` is a `core/ui` wrapper over the common `NavigationBackHandler`, which activity-compose's
  `BackHandler` also uses.
- `ColorUtils` HSL conversion and `Math.toDegrees`/`toRadians` have common ports with the same
  arithmetic.

**Resources.** 101 vector drawables and `ic_google` (all densities) moved to
`composeResources/drawable`, with `@android:color/white` written as `#FFFFFFFF`, which renders the same.
The three Lottie JSONs moved to `composeResources/files` (`LottieFile` enum, `Res.readBytes`), and
Clash Grotesk to `composeResources/font`. Typography is built in composition (`oarTypography()`).
Android keeps `ic_notification`, `ic_launcher_foreground` and a copy of `ic_rounded_add` for the
launcher shortcut.

**Koin.** `sharedViewModelModule` (commonMain) binds the 29 ViewModels with the same `viewModelOf`
definitions; the six `app` modules that only held ViewModels were removed. `KoinGraphTest` scans
`shared/src/commonMain` as well for unregistered ViewModels and workers.

**Persisted data.** No Room schema, migration, backup, DataStore key, WorkManager name or class name
changed. Nav keys and `SavedStateHandle` keys keep their packages and names. Pile icons are stored as
the `PileIcon` enum, not as drawable IDs.

**Behaviour changes.** None intended. Icons, the font and Lottie now load through Compose Resources
instead of Android resources, so icons, font weights, the empty-list/fingerprint/wallet animations
and the pile wave need a device spot-check.

**Commit order.**
0. Fix a race in `FileLogWriterTest` (it could read the log before an earlier line landed).
1. Dependencies in `shared`, no code moves.
2. Decouple inside `app`: `combineTuple`, `LogExporter`, `CredentialError`, `BackHandler`, Help and
   backup settings screens, `GoogleSignInButton` in its own file.
3. Drawables, font and Lottie to Compose Resources.
4. Move `core/ui` with the theme and formatting `expect`s.
5. Move the feature presentation packages.
6. `sharedViewModelModule`.
7. This section.

**Left for later.** `OnboardingScreen` and the permission and sign-in composables need common
abstractions (permissions, Google sign-in) before they can move. The `*NavEntries` files need the same
for launchers and `Context`. Android Studio previews of the moved composables are not checked yet;
the Android target may need `ui-tooling` as a debug dependency. The iOS `actual`s for the formatting services came in Phase 14.

### Phase 14: iOS platform implementations (staged commits, 1 PR)

Branch `359-kmp-phase-14-ios-platform-implementations` (issue #359). Gives every platform service
that `app` binds on Android an iOS implementation in `shared/iosMain`, so the whole shared graph,
ViewModels included, resolves on iOS. There is still no iOS app: the framework links and the iOS
simulator tests run, nothing more.

**Decisions.**

| Area | iOS implementation | Why |
|---|---|---|
| Formatting (`CurrencyInfoProvider`, `NumberFormatter`, `DateFormatter`, `UnicodeNormalizer`) | Foundation formatters (ICU), Gregorian calendar, UTC on both ends | Android devices format through ICU too, so iOS matches devices |
| Database | `buildIosOarDatabase()`, `BundledSQLiteDriver`, `Application Support/Oar.db`; builder config shared through `configureOarDatabase()` | One place for migrations, specs and fallback |
| Clearing the database | `SqliteDatabaseCleaner` in `commonMain` | Room has no `clearAllTables()` outside Android |
| DataStore | `PreferenceDataStoreFactory.createWithPath`, `Application Support/datastore/<name>.preferences_pb` | Same file and key names as Android |
| Backup encryption store | Same format as Android, key in the Keychain | See crypto |
| `KeystoreCryptoManager` | Keychain P-256 key (`WhenUnlockedThisDeviceOnly`), ECIES with AES-GCM; the returned IV is empty | iOS has no symmetric key in the Secure Enclave; ECIES carries its own IV |
| Biometrics and app lock | `IosBiometricAuthenticator` (`LAContext`), `IosAppLockScheduler` (monotonic clock in `NSUserDefaults`) | The UI that calls them is still in `app` |
| Connectivity | `IosConnectivityObserver` (`NWPathMonitor`); `ConnectivityObserver` moved to `commonMain` | |
| Schedule and pile reminders | Local notifications with calendar triggers, applied in order by `LocalNotificationScheduler` | No alarms on iOS; the trigger keeps the local wall time |
| Cycle completion, missed reminders | `IosReminderCatchUp`, run by `IosAppInitWorkManager` when the app starts or comes to the foreground | iOS runs no app code when a notification fires or the device boots |
| `AppInitWorkManager` | Runs each job inline on the application scope, one at a time | No WorkManager; the work is short |
| Crashlytics | Logs through Kermit | Firebase on iOS needs the host app |
| Remote Config | Firebase's unfetched values (empty URLs, deletion off) | Same reason |
| Auth, Drive backup, password crypto, log export | Signed out; backup finds nothing; password crypto and log export throw `NotSupportedOnIosException` | Need Google Sign-In from Swift and Argon2 with the same ciphertext; their own phase |
| Koin | `sharedIosModule` and `oarIosModules`; public `initOarKoin()` and `onOarAppForeground()` for Swift | Everything else `internal` (`DEV-89`) |

**ICU differences.** The formatting contract tests in `commonTest` run on the JVM and on iOS. Where
the desktop JDK and ICU disagree, the test states both:

| Case | JDK (host tests) | ICU (iOS, Android devices) |
|---|---|---|
| INR in `en-IN` | `₹1,234,567.89` | `₹12,34,567.89` |
| KWD in `en-US` | `KWD1.5` | `KWD 1.5` (no-break space) |
| Medium date, short time | `Jun 30, 2026, 10:30` | `Jun 30, 2026 at 10:30` |

Currency fraction digits come from ICU on iOS, as on Android devices, not from the JDK table.

**Persisted data.** Android: no Room schema, migration, DataStore file or key, backup format,
WorkManager name or class name changed. `buildOarDatabase` now calls `configureOarDatabase()`, which
holds the same migrations, auto-migration spec, callback and destructive fallback as before; the
migration tests, `OarDatabaseOpenTest` and `KoinGraphTest` pass. iOS uses the Android file and key
names; Keychain items use the service tag `dev.ridill.oar.keystore.<alias>`; app lock uses the
`NSUserDefaults` key `app_lock_timer.deadline_monotonic_nanos`; notifications use the identifiers
`schedule_reminder_<id>` and `pile_reminder_<id>`.

**Behaviour changes.** None on Android. Compose Resources gain the five reminder notification
strings (Android still reads its `app/res` copies) and `error_feature_not_supported_on_device`.

**Commit order.**
1. Link `shared` as a static iOS framework.
2. iOS formatting services and the common contract tests.
3. Shared database builder config, iOS database, `SqliteDatabaseCleaner`.
4. iOS DataStore and connectivity.
5. Keychain crypto, biometrics and app lock.
6. Reminders and the launch catch-up.
7. Stand-ins for the services not built yet.
8. `sharedIosModule`, the Swift entry points and `IosKoinGraphTest`.
9. This section and `ARCHITECTURE.md`.

**What changed from the plan.**
- Fraction digits come from ICU rather than the JDK table, to match Android devices.
- `KeystoreCryptoManager` uses ECIES, so its IV is empty, and has a `PrivateKeyStore` seam: test
  binaries have no Keychain (`errSecNotAvailable`), so the tests use an in-memory key store. Keychain
  storage itself is not verified until there is a host app.
- `BiometricAuthenticator` is a new interface used only on iOS for now.
- `SqliteDatabaseCleaner` lives in `commonMain`, not `iosMain`; Android keeps `AndroidDatabaseCleaner`.
- iOS has no cycle completion notification yet: the cycle is completed on launch without one.
- The backup UI is not hidden on iOS yet; sign-in and backup fail with the "not available" message.
- New code follows `DEV-89`: everything is `internal` except the two Swift entry points.

**Left for later.** The iOS host app (it calls `initOarKoin()` once and `onOarAppForeground()` on each
foreground, and asks for notification permission), Firebase on iOS, Google sign-in and Drive backup
with Argon2, the cycle completion notification, hiding the backup UI on iOS, log files on iOS, and
checking the Keychain, notifications and biometrics on a device.

### Phase 15: Common tests (staged commits, 1 PR)

Branch `360-kmp-phase-15-common-tests` (issue #360, the tests half; the iOS host app and CI are
still to come). Moves the unit tests of `shared` classes from `app/src/test` into `shared`, so they
run on the Android host JVM and the iOS simulator through `./gradlew :shared:allTests`.

**Decisions.**

| Area | Choice | Why |
|---|---|---|
| Assertions | `util/Assertions.kt`: the subset of Truth's `assertThat` the tests use, built on `kotlin.test` | Truth is JVM only; the moved tests keep their assertions word for word |
| Time zone | `TestTimeZone.set/reset` replaces `DefaultTimeZoneRule`. JVM: default `TimeZone` and `Locale`; iOS: `TZ` and `NSTimeZone.resetSystemTimeZone()` | kotlinx-datetime reads those on each platform |
| Main dispatcher | `TestMainDispatcher.set/reset` replaces `MainDispatcherRule` | No JUnit rules in common code |
| Android `Context` | `PlatformTest` base class: Robolectric on the host (`@RunWith` is inherited), nothing on iOS. `androidHostTest` gains Robolectric and AndroidX Test, both already used by `app`, and includes Android resources | Room's Android builder and Compose Resources need a `Context` |
| Database | `inMemoryOarDatabase()` on the bundled driver with the provided specs; `platformDatabaseCleaner()` is `AndroidDatabaseCleaner` or `SqliteDatabaseCleaner` | `DEV-63`; the data reset test now also covers the iOS cleaner |
| Formatters | `PlatformFormatting` in `en-US` where tests used the `Jdk*` classes | The same tests check the iOS formatters |
| DataStore | `PreferenceDataStoreFactory.createWithPath` on an okio temp directory | Same as iOS; no JVM `File` |
| Fakes | `commonTest/fakes`; `FakeRemoteConfigService` stays in `app` for `KoinGraphTest` | |

**Moved to `commonTest`.** `CycleDateCalculatorTest`, `ScheduleDateCalculatorTest`,
`ScheduleDateCalculatorBoundaryTest`, `LogRedactorTest`, `CurrencyTest`, `EditDistanceTest`,
`FuzzyTagScorerTest`, `TextNormalizerTest`, `TrigramGeneratorTest`, `SchedulePagedQueryBuilderTest`,
`StatisticsCardMapperTest`, `AppAutoLockIntervalTest`, `DateTimeConverterTest`, `SqliteDateTimeTest`,
`DateUtilTest`, `PrettyDateAgoTest`, `SettingsViewModelLogoutTest`, `AddEditTransactionViewModelTest`,
`DataResetRepositoryImplTest`, `PileLinkedNoteTextTest`, `SavedStateSerializationTest`,
`PreferencesManagerResetTest`, `TagsRepositoryFuzzySearchTest`, `PileFundMovementRepositoryImplTest`.
`JdkCurrencyInfoProviderTest` moved to `androidHostTest`.

**Still in `app`.** `KoinGraphTest` and `OarDatabaseOpenTest` (the app's Koin graph and database
builder), `FileLogWriterTest`, `GDriveApiTest`, `AppLockDeadlineTest` and `ImageLoaderTest` (they test
`app` code), the crypto instrumented tests, and the three migration tests (`LegacyMigrationsTest`,
`FolderArchiveMigrationTest`, `TagTrigramMigrationTest`) with `DbTestSupport.kt`. The migration tests
could not move yet:
- Android host: Room's Android `MigrationTestHelper` reads the schema JSON from instrumentation
  assets, and `shared` is a library with no debug variant to add `shared/schemas` as test assets
  (adding them to `androidMain` would ship them in the app). The JVM `room-testing-jvm` helper reads
  from a path but fails against `room-runtime-android` (`NoSuchMethodError` on a
  `DatabaseConfiguration` constructor).
- iOS: `room-testing` 2.8.5 works with a schema path, but its `room-migration` needs
  `kotlinx-serialization-json-okio` 1.8.1, which does not link against our serialization 1.13.0
  (`IrLinkageError`); aligning it means adding that library at 1.13.0.

In `app` they keep running on the production `AndroidSQLiteDriver`.

**Persisted data.** None changed: no schema, migration, DataStore file or key, backup format, work
name or class name. Test code only, plus test dependencies in `shared`.

**Behaviour changes.** None. Two tests changed how they set up, not what they check:
the repository tests run on the bundled driver instead of `AndroidSQLiteDriver` on the Android host,
and `PreferencesManagerResetTest` uses an okio-backed DataStore instead of a JVM `FileStorage`.

**Commit order.**
1. Pure logic tests and the assertion shim.
2. `TestTimeZone` and the date and converter tests.
3. `PlatformTest`, `TestMainDispatcher`, the database helpers, the fakes, the ViewModel tests and
   `DataResetRepositoryImplTest`.
4. The resource, saved state, DataStore and remaining repository tests.
5. This section.

**What changed from the plan.** The migration tests stay in `app` (see above).

**Left for later.** The migration tests on both platforms (needs either a way to give the library's
host tests the schema assets, or an aligned `kotlinx-serialization-json-okio` for iOS plus a host
helper that links), the iOS host app, and CI that runs `:shared:allTests`.

### Phase 16: iOS host app (staged commits, 1 PR)

Branch `381-kmp-phase-16-ios-host-app` (issue #381). Adds the Xcode app in `iosApp/` that embeds the
static `Shared` framework and runs the same Compose UI as Android. To get there, the navigation
entries and the root composable move to `shared`, and iOS gives its own versions of the entries
that need Android launchers, permissions or sign-in.

**Decisions.**

| Area | Choice | Why |
|---|---|---|
| Navigation | `commonOarEntries()` and `OarApp` (theme, formatters, `NavDisplay`, app lock overlay) in `shared/commonMain`; `OarViewModel` too. Each platform passes its own entries through `platformEntries`: `androidOarEntries` in `app`, `iosOarEntries` in `iosMain` | One graph for both platforms. The entries that differ really differ (sign-in, backup, permissions, system settings), so they stay per platform instead of behind a large interface |
| Back stack saved state | `rememberOarBackStack`: Android keeps the reflective `rememberNavBackStack`; iOS uses `oarNavKeySavedStateConfiguration`, which lists every route (`OarNavKeySavedStateTest`) | No reflection on iOS; Android's saved state is unchanged |
| iOS entry | `MainViewController()` (`ComposeUIViewController`) shown by a SwiftUI `App`; it runs the app lock on lifecycle start and stop and unlocks with `BiometricAuthenticator` | What `OarActivity` does around `OarApp` |
| Xcode project | Hand-written, synchronized folder group, generated `Info.plist`, a build phase running `:shared:embedAndSignAppleFrameworkForXcode`; simulator builds exclude x86_64 | No CocoaPods, XcodeGen or Tuist |
| Bundle ID | `dev.ridill.oar`, iOS 17 and later, no signing team yet | Matches Android's `applicationId` |
| Sign-in and backup on iOS | Hidden: onboarding skips the account page, settings hide the sign-in, logout and backup rows (`showAccountPreferences`), the backup routes have no iOS entries | Google sign-in and Drive backup do not exist on iOS yet |
| Cycle completion notification | Shown by `IosReminderCatchUp` when it completes an overdue cycle; one identifier, `cycle_completed`; the app delegate shows notifications in the foreground | iOS runs no code when a cycle ends, and the catch-up runs while the app is open |
| Firebase | Swift Package Manager (`firebase-ios-sdk` 13, up to the next major, `Package.resolved` committed): Core, Crashlytics, Remote Config. Swift implements `IosFirebase` and passes it to `initOarKoin`; without `GoogleService-Info.plist` (gitignored, so CI and fresh checkouts) Firebase is not configured and the logging and default stand-ins are used. Release builds upload dSYMs when the plist is present | Firebase stopped publishing to CocoaPods in October 2026; Swift cannot implement Kotlin `suspend` functions, so the bridge uses callbacks |
| Push | None for now | Needs a paid Apple Developer account and an APNs key; the only push type refreshes Remote Config, which the app also does at launch |
| CI | `KMP iOS` workflow on macOS: `:shared:allTests`, the release device framework, an unsigned simulator build | Repo is public, so macOS minutes are free |
| Gradle heap | 4 GB | The release device framework runs out of memory at 2 GB |

**Persisted data.** Android: none changed. Moved classes keep their package and name (`ARCH-105`);
the back stack still saves through reflection; no schema, DataStore file or key, backup format, work
name or entry-point class changed. iOS: the notification identifier `cycle_completed` is new.

**Behaviour changes.** None on Android. The moved navigation entries no longer key their event
collectors on `Context`, which never changed while an entry was shown. On iOS there is no screen
security (`FLAG_SECURE` has no iOS equivalent) and the lock screen's back does nothing.

**Commit order.**
1. Move the common navigation entries to `shared`.
2. Move the root composable and `OarViewModel` to `shared`, with the iOS back stack configuration.
3. The iOS entry point and the iOS navigation entries.
4. The Xcode host app.
5. The cycle completion notification on iOS.
6. CI.
7. A 4 GB Gradle heap.
8. This section.
9. A partial `iosApp/Info.plist` with `CADisableMinimumFrameDurationOnPhone`: Compose stops the
   app at launch without it, and Xcode drops it from `INFOPLIST_KEY_` settings.
10. `IosForegroundWork`: the foreground work waits until onboarding is done, so a first launch no
    longer starts an empty cycle from the default config beside the one onboarding creates.
11. A follow-up PR (`381-ios-firebase`): `IosFirebase`, `IosFirebaseCrashlyticsManager` and
    `IosFirebaseRemoteConfigService` in `iosMain`, with the Android Remote Config keys and fetch
    timeout and the error mapping of `tryNetworkCall`.
12. The same PR: the Firebase packages, `OarFirebase.swift` and the Crashlytics symbol upload in the
    Xcode project.

**What changed from the plan.** Platform actions are not one interface: the entries that need them
stay per platform, which kept the Android sign-in and backup code untouched. Firebase was wired in
a follow-up PR, once the iOS app was registered in Firebase.

**Left for later.** Reporting Kotlin crashes (not only recorded errors) to Crashlytics, Firebase
Auth, Google
sign-in and Drive backup (done in Phase 17), push, log files, device checks of the Keychain, notifications and
biometrics, a signing team, and the migration tests on both platforms. On the security screen,
the screen lock text names Android, and screen security does nothing on iOS: both need iOS wording
or hiding.

### Phase 17: iOS sign-in and Drive backup (staged commits, 1 PR)

Branch `kmp-phase-17-ios-sign-in-and-backup`. Moves the backup format, the Drive client and the
backup and auth repositories to `shared`, then gives iOS Google sign-in, Firebase Auth, the backup
crypto, Drive backup and a staged restore, all reading and writing the same Drive files as Android.

**Decisions.**

| Area | Choice | Why |
|---|---|---|
| Backup contract | Pinned by golden vectors in `commonTest` before anything moved: Drive folder and file names, `appProperties`, the `[ivSize][iv][ct+tag]` file, the Argon2id key of the encoded hash, the `[db][wal][shm]` plaintext | A backup made on either platform must restore on the other |
| Shared backup code | `BackupFileFormat`, `BackupService`, `GDriveApi` (Ktor), `BackupRepositoryImpl` and the auth repository in `commonMain`; `BackupFileStore` gives the paths per platform | One implementation of the format |
| Newer backups | A backup whose `user_version` is above the app's database version is refused with its own message on both platforms | Room would wipe a database from a newer schema |
| iOS crypto | Argon2id from the vendored reference `phc-winner-argon2` through cinterop (`-DARGON2_NO_THREADS`); AES-256-GCM from cryptography-kotlin 0.6.0 on CryptoKit | Same parameters and bytes as Android's Argon2 and `Cipher` |
| Legacy backups | The old PBKDF2 scheme is not supported on iOS (`UnsupportedLegacyCryptoManager`); the restore says to back up again from Android | No user ever restored one on iOS, and Android still reads them |
| iOS sign-in | GoogleSignIn-iOS 10 and FirebaseAuth through Swift Package Manager; Swift implements `IosGoogleSignIn` and passes it to `initOarKoin`. The URL scheme comes from `REVERSED_CLIENT_ID` in `GoogleService-Info.plist` at build time | The plist is gitignored, so no client ID is in git; without it, sign-in and backup stay hidden as in Phase 16 |
| Account page | `SignInAndDataRestorePage` moved to `shared` with a `signInButton` slot (Android passes the Play Services button) and `restartsAfterRestore` | iOS shows the same page; the move is an exception to the "stays in app" table (`ARCH-106`), approved with this phase |
| iOS Drive client | Ktor Darwin engine (`ktor-client-darwin` 3.6.0, `iosMain` only) with Android's client configuration | Ktor needs an engine per platform |
| iOS restore | Staged: download, decrypt and the version check write to `Application Support/restore/` and a `READY` marker; `initOarKoin` applies it before Room opens, keeps `Oar.db.bak` until the restored database opens, and rolls back if it does not, then shows "Restore failed, your previous data was kept." once at the next launch. An app killed mid-apply applies it again at next launch | iOS can't restart itself, and Room must not have the database open while it is replaced |
| iOS backup schedule | Daily and weekly backups run from `IosForegroundWork` when due; no backup runs while a restore waits | No WorkManager on iOS; background tasks are left for later |
| Gradle heap | 6 GB | The release device framework runs out of memory at 4 GB with the new iOS dependencies |
| concurrent-futures | 1.2.0, as the test libraries need | Instrumented tests failed to resolve it |

**Persisted data.** Android: none changed. No schema, DataStore file or key, work name, class name
or backup format changed; `BackupFileStore.restoreDatabasePath` defaults to the live database, so
Android restores as before. iOS: new files in `Application Support/restore/` (deleted once applied)
and `Oar.db.bak` while a restore is applied, and backup caches in `Caches/backup`.

**Behaviour changes.** Android: a backup from a newer app version is refused with a message instead
of being restored. iOS: sign-in, backup and restore appear when `GoogleService-Info.plist` has an
iOS OAuth client; a restore finishes when the user closes and reopens the app.

**Commit order.**
1. Pin the Drive backup contract with golden vectors.
2. Move the backup format and Drive client to `shared`.
3. Move the backup and auth repositories to `shared`.
4. Refuse to restore a backup from a newer app version.
5. Align concurrent-futures with the test libraries.
6. Raise the Gradle heap to 6 GB.
7. Argon2 and AES-GCM backup crypto on iOS.
8. Google sign-in and Firebase Auth on iOS.
9. Move the onboarding account page to `shared`.
10. Show Google sign-in on iOS.
11. Drive backup and staged restore on iOS.
12. The backup screens on iOS.
13. Tell the user when a staged restore is rolled back on iOS.
14. This section.

**What changed from the plan.** The Gradle heap went up again, the account page moved to `shared`
so iOS could show it, and the Ktor Darwin engine was added for the iOS Drive client.

**Left for later.** Deleting the account (no screen on either platform), a notification when a
backup fails on iOS, backups in the background on iOS, a test of the full flow with a real Google account on a device, and the migration tests on
both platforms.

### Phase 18: Migration tests on both platforms (staged commits, 1 PR)

Branch `383-kmp-phase-18-migration-tests` (issue #383). Moves the Room migration tests from `app`
to `shared/src/commonTest`, so they run on the Android host and the iOS simulator through
`./gradlew :shared:allTests`, and adds a test of every migration from version 1 to the latest.

**Decisions.**

| Area | Choice | Why |
|---|---|---|
| Android schemas | `shared/schemas` added to the host tests' assets through `androidComponents.onVariants { hostTests[UNIT_TEST_TYPE].sources.assets }` | Room's Android `MigrationTestHelper` reads assets; the KMP library plugin has no debug variant, and this never reaches `androidMain` or the app |
| iOS schemas | A generated `iosTest` constant `SCHEMA_DIRECTORY` with the absolute path of `shared/schemas` (task `generateIosTestSchemaPath`) | Room's native helper reads a path, and the simulator can read the host's files |
| json-okio | `kotlinx-serialization-json-okio` 1.13.0 in `iosTest` (catalog entry on the `kotlinx-serialization` version), approved with this phase (`DEV-56`) | `room-migration` 2.8.5 asks for 1.8.1, which does not link against serialization 1.13.0 (`IrLinkageError`) |
| Drivers | `AndroidSQLiteDriver` on the Android host, `BundledSQLiteDriver` on iOS | The driver the app uses on each platform; the Android tests check what they checked in `app` |
| Connections | Closed with `use` in each test | Common tests have no JUnit rule to close them |
| Assertions | `MapSubject.containsExactly` added to `Assertions.kt` | `LegacyMigrationsTest` keeps its assertion |

**Moved to `commonTest`.** `LegacyMigrationsTest`, `FolderArchiveMigrationTest`,
`TagTrigramMigrationTest`, and `driverMigrationTestHelper` into the shared `DbTestSupport.kt`
(with `expect fun platformMigrationTestHelper`). `app` loses `room-testing` and the schemas in its
debug assets.

**New.** `AllMigrationsTest` walks an empty database from version 1 to `OarDatabase.VERSION` one
step at a time and checks each version against its schema JSON.

**Persisted data.** None changed: no schema, migration, DataStore file or key, backup format, work
name or class name. Test code and test dependencies only.

**Behaviour changes.** None.

**Commit order.**
1. `room-testing` and json-okio for the shared tests, and the schema assets and path.
2. Move the three migration tests and their helper.
3. `AllMigrationsTest`.
4. This section.

**What changed from the plan.** `AllMigrationsTest` was added so every migration from version 1 is
covered, as the issue asks; before, five of the thirteen steps had a test.

**Left for later.** The rule documents still say the migration tests live in `app`; their update
waits for the developer's approval (`AGENT-13`).

### Deferred (decide after base is ready)
Firebase (Auth, Crashlytics, Remote Config, Messaging), Google sign-in/Credentials, biometrics,
notifications/alarms/boot receivers on iOS, test migration (Robolectric to common tests), and the
actual Gradle conversion (`androidApp` + `shared` modules, iOS host app).

## Suggested order
0, 1, then **start 2 and 7 in parallel** (different files), then 3, 4, 5, 6, 8, 9.
Phase 6 (Room) and Phase 3 (dates) touch the same DB files, so do not run them concurrently.

## Open questions
1. Phase 6: `RoomRawQuery` vs fixed `@Query` for keyset pagination? Decided: `RoomRawQuery`
   (Phase 6, adr/0006, `ARCH-64`).
2. Is a one-way DB format/backup compatibility guarantee needed between Android versions? (Assumed yes.)
3. Keep `material-icons-extended` or vendor icons? Decided: vendored as drawables in #366, the
   dependency is removed (`DEV-38`).
