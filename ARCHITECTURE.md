# Oar architecture standard

This document describes how the code on `main` (the stable release line) is organised, and the
architecture rules every change must follow. Rules have IDs (`ARCH_01`, `ARCH_02`, ...) so that
reviews, commits and agent reports can cite them. Coding, workflow and stored-data rules are in
[DEVELOPMENT_STANDARDS.md](DEVELOPMENT_STANDARDS.md) (`DEV_` IDs). How agents work is in
[CLAUDE.md](CLAUDE.md) (`AGENT_` IDs).

How to read this file:

- A line that starts with a rule ID is a rule. "Must" and "never" are hard rules. "Prefer" means
  do this unless there is a clear reason not to, and say what the reason is.
- Text without an ID describes how things are today, so you can find your way.
- IDs are never renumbered or reused. A rule that no longer applies is marked *(retired)* and
  kept. IDs are grouped in blocks by section (`ARCH_10`-`ARCH_25` layers, `ARCH_30`s DI,
  `ARCH_40`s navigation, and so on); a new rule takes the next free number in its section's
  block.

---

## 1. Stack and build

| Concern | Library |
|---|---|
| UI | Jetpack Compose, Material 3, `material3-window-size-class` |
| Navigation | Navigation 3 (`NavKey` routes, `NavDisplay`, scene strategies) |
| Dependency injection | Hilt (KSP), `hilt-navigation-compose`, `hilt-work` |
| Database | Room with Paging 3, exported schemas in `app/schemas` |
| Settings | Preferences DataStore (one store encrypted with Tink) |
| Background work | WorkManager (Hilt workers) and `AlarmManager` with broadcast receivers |
| Networking | Retrofit and OkHttp, used only for the Google Drive API |
| Firebase | Auth, Crashlytics, Analytics, Remote Config, Cloud Messaging |
| Sign-in | Credential Manager with Google ID, Play Services Auth for Drive authorization |
| Logging | Timber, wrapped by `logI` / `logD` / `logW` / `logE` in `core/domain/util/LogUtil.kt` |
| Other | Coil (images), Lottie (animations), Keval (amount expressions), jBCrypt and argon2kt (backup crypto), `flow-combinetuple-kt` |
| Tests | JUnit 4, Robolectric, Truth, kotlinx-coroutines-test, Room testing, Work testing |

- Single Gradle module `:app`. Package root and namespace `dev.ridill.oar`.
- Min SDK 29, target SDK 37, compile SDK 37.1, JVM 17. Versions are in
  `gradle/libs.versions.toml`.
- Flavours (dimension `env`): `internal` (application ID suffix `.internal`) and `production`.
  Build types: `debug` (suffix `.debug`) and `release` (R8 minify and resource shrinking).
- App-wide compiler opt-ins (experimental Compose, Material 3, coroutines `FlowPreview`,
  serialization and so on) are set once in `app/build.gradle.kts`, so code does not need
  `@OptIn` for them.
- `app/google-services.json` and `keystore.properties` are not in the repo.

**ARCH_01** The app stays a single `:app` module. Adding a Gradle module needs the developer's
approval.

**ARCH_02** All code lives under `dev.ridill.oar`. Never change the application ID, namespace or
the package of an existing class that the system stores by name (see `DEV_43`-`DEV_49`).

---

## 2. Package layout

```
dev.ridill.oar
├── application/   OarApplication, OarActivity, OarViewModel, OarDeepLink, BootReceiver,
│                  TimeOrTimezoneChangeReceiver
├── di/            every Hilt module
├── core/
│   ├── data/      db/ (OarDatabase, converters, keyset paging), preferences/, logging/, util/
│   ├── domain/    model/ (Result, Error, DataError, preferences models), util/, service/,
│   │              crypto/, crashlytics/, remoteConfig/, messaging/, notification/, logging/
│   └── ui/        theme/, components/, navigation/, util/ (UiText, TextFormat, CompositionLocals)
└── <feature>/
    ├── data/          local/ (DAO, entity/, relation/, views/, paging), repository/,
    │                  remote/ (API, dto/), <Feature>Mapper.kt
    ├── domain/        model/, repository/ (interfaces), util/, notification/,
    │                  and Android entry points (workers, receivers, schedulers)
    └── presentation/  <screen>/ (Screen, State, Actions, ViewModel), components/, nav/
```

Features: `account`, `aggregations`, `budgetCycles`, `dashboard`, `folders`, `moneyPiles`,
`onboarding`, `schedules`, `settings`, `statistics`, `tags`, `transactions`.

Today some Android-specific classes sit under `domain/` packages: workers, receivers, Firebase
wrappers, crypto managers, notification helpers and `*WorkManagerImpl`s. That is historical. Many
of them are stored by class name, so they stay where they are.

**ARCH_03** New code goes in the feature it belongs to, in the matching layer: persistence and
network in `data/`, models, interfaces and pure logic in `domain/`, UI and ViewModels in
`presentation/`.

**ARCH_04** Code used by two or more features goes in `core/` in the matching layer. Do not
import one feature's `presentation` package from another feature; shared UI moves to
`core/ui/components`.

**ARCH_05** A new feature gets its own top-level package with the same `data` / `domain` /
`presentation` layout, its own Hilt module(s) in `di/` (`ARCH_30`) and its own
`<Feature>NavEntries.kt` (`ARCH_40`).

**ARCH_06** `domain/` must not import from `presentation/`. New domain code must not import
`android.*`. When domain logic needs a platform service, define an interface in `domain` and
implement it in `data` (or next to the existing Android entry points), as `BackupWorkManager`,
`AppInitWorkManager`, `CrashlyticsManager` and `RemoteConfigService` do.

**ARCH_07** Never move or rename an existing class just to fix its layer if the system stores its
name (`DEV_43`). Leave it and note it in your report instead.

---

## 3. Layers and data flow

```
Room DAO / DataStore / Drive API
        │  entities, relations, views, DTOs
        ▼
Repository implementation (<feature>/data/repository)   maps to domain models
        │  Flow, suspend functions, PagingData, Result<D, E>
        ▼
ViewModel (<feature>/presentation/<screen>)   combines flows into one State
        │  StateFlow<State>, Flow<Event>
        ▼
Nav entry (<feature>/presentation/nav)   collects state and events, owns navigation
        │  state, actions, lambdas
        ▼
Screen composable   renders state, calls actions
```

### Data layer

**ARCH_10** Each repository is an interface in `<feature>/domain/repository` named
`<Name>Repository`, with one implementation in `<feature>/data/repository` named
`<Name>RepositoryImpl`. Other code depends on the interface only.

**ARCH_11** Repositories return domain models, never Room entities, relations, views or DTOs.
Mapping lives in `<feature>/data/<Feature>Mapper.kt` as extension functions named `to<Target>()`
(for example `TagEntity.toTag()`, `Currency.toEntity()`).

**ARCH_12** Reads that the UI observes return `Flow`. One-off reads and all writes are `suspend`.
Long lists use Paging 3 (`PagingData`), not full lists.

**ARCH_13** Operations that can fail in a way the user must see return
`Result<D, E : Error>`: `Result.Success(data)` or `Result.Error(error, message: UiText, data?)`.
Error types are enums implementing `Error`, such as `DataError.Network`, `DataError.Local`,
`BasicError`, or a feature enum.

**ARCH_14** Exceptions do not cross the repository boundary for expected failures. Use
`tryNetworkCall` for Drive calls and `trySuspend` / `tryOrNull` for other calls. Any custom
`catch (t: Throwable)` must call `t.rethrowIfCoroutineCancellation()` first.

**ARCH_15** Multi-step database writes that must succeed together run in one Room transaction
(`@Transaction` DAO method or `db.withTransaction`).

### Domain layer

**ARCH_16** Domain models are plain Kotlin classes (`data class`, `enum class`,
`sealed interface`). They do not hold Android resource IDs or Compose types in new code; map
those in `presentation` or `core/ui`.

**ARCH_17** Pure logic (date calculation, scoring, parsing) lives in `<feature>/domain/util` as
classes with no Android dependencies, so it can be unit tested without Robolectric. Examples:
`CycleDateCalculator`, `ScheduleDateCalculator`, `FuzzyTagScorer`, `EditDistance`.

### Presentation layer

**ARCH_18** A screen is one package under `<feature>/presentation/<screen>/` with these files:
`<Screen>Screen.kt`, `<Screen>State.kt`, `<Screen>Actions.kt`, `<Screen>ViewModel.kt`. Extra
screen-only enums or option types sit in the same package.

**ARCH_19** `<Screen>State` is one immutable `data class` with a default for every property, so
`<Screen>State()` is a valid initial state. Dialog and sheet visibility are boolean properties
(`showDeleteConfirmation`, `showFilterOptions`).

**ARCH_20** `<Screen>Actions` is an interface with one function per user action (`onSaveClick`,
`onTagSelect(id)`), implemented by the ViewModel. The screen calls actions; it does not change
state itself.

**ARCH_21** The ViewModel is `@HiltViewModel`. It exposes exactly one `state: StateFlow<State>`,
built by combining its flows (`combine` or `combineTuple`) and ending with
`.asStateFlow(viewModelScope, <Screen>State())`, and one `events` flow from an injected
`EventBus<<Screen>Event>`.

**ARCH_22** UI state that must survive process death (inputs, selections, dialog flags) is kept
in `SavedStateHandle` (`getStateFlow`, `saveable` for `TextFieldState`). Its keys are
`private const val` at the bottom of the ViewModel file, in `UPPER_SNAKE_CASE`.

**ARCH_23** One-off effects (navigate, show a message, launch a picker) are cases of a
`sealed interface <Screen>Event` nested in the ViewModel and sent with `eventBus.send(...)`.
Never model them as state flags that the UI has to reset.

**ARCH_24** ViewModels with route arguments use assisted injection:
`@HiltViewModel(assistedFactory = <Name>ViewModel.Factory::class)`, an `@AssistedInject`
constructor taking the route, and a nested `@AssistedFactory interface Factory`.

**ARCH_25** ViewModels never hold a `Context`, a `View`, an `Activity` or a composable. Text
leaves the ViewModel as `UiText`.

---

## 4. Dependency injection

**ARCH_30** Hilt modules live in `di/` and are Kotlin `object`s with `@Provides` functions.
App-wide bindings go in a module installed in `SingletonComponent`, named
`<Feature>SingletonModule` (or `AppModule` for core). Bindings only ViewModels use, including
each screen's `EventBus<<Screen>Event>`, go in a `ViewModelComponent` module named
`<Feature>ViewModelModule`. A feature with only one kind may use `<Feature>Module`.

**ARCH_31** Shared infrastructure comes from `AppModule`: `OarDatabase`, the three DataStores and
their managers, `@ApplicationScope CoroutineScope` (a never-cancelled `SupervisorJob` scope that
reports failures to Crashlytics), `@Dispatcher(OarDispatchers.Default)`, `ExpEvalService`,
`ReceiverService` and the app event bus.

**ARCH_32** Workers are `@HiltWorker` with an `@AssistedInject` constructor taking
`@Assisted Context` and `@Assisted WorkerParameters`.

---

## 5. Navigation

- Routes are `@Serializable` `NavKey` types in `core/ui/navigation/OarNavKeys.kt`, grouped by
  feature. `INVALID_ID_LONG` (`-1`) means "new item".
- `OarNavigator` (`rememberOarNavigator`) owns the back stack: `navigate`, `goBack`,
  `replaceTop`, `navigateClearingBackStack`.
- `buildOarEntryProvider` in `OarNavEntries.kt` calls each feature's `<feature>Entries(...)`.
- Bottom sheets are shown through `BottomSheetSceneStrategy` metadata on the entry.
- Results between screens use `NavResultBus` (`LocalResultBus`): result types live in
  `OarNavResults.kt`; the receiving entry listens with `ResultEffect<T> { ... }`.
- Deep links and launcher shortcuts arrive in `OarActivity` through `OarDeepLink`.

**ARCH_40** Each feature registers its screens in
`<feature>/presentation/nav/<Feature>NavEntries.kt` as
`fun EntryProviderScope<NavKey>.<feature>Entries(navigator: OarNavigator, ...)`, and that
function is called from `buildOarEntryProvider`.

**ARCH_41** An entry gets its ViewModel with `hiltViewModel()` (or `hiltViewModel<VM, Factory>`
with `creationCallback` for assisted ones), collects state with `collectAsStateWithLifecycle()`
and paging with `collectAsLazyPagingItems()`, handles events with `CollectFlowEffect`, and passes
`state`, `actions` and navigation lambdas to the screen.

**ARCH_42** Only nav entries call `OarNavigator`. Screens and ViewModels never navigate
directly; ViewModels send an event, screens call a lambda.

**ARCH_43** New routes go in `OarNavKeys.kt` as `@Serializable` `data object` (no arguments) or
`data class` (arguments with defaults). Route properties are primitives, strings or other
`@Serializable` types; pass IDs, not whole models.

**ARCH_44** A screen that returns a value publishes a type from `OarNavResults.kt` through the
result bus. Do not pass callbacks between entries or share ViewModels across entries.

---

## 6. UI foundation

- Theme: `OarTheme` in `core/ui/theme/Theme.kt` (light, dark, dynamic colour), spacing through
  `MaterialTheme.spacing` and elevation through `MaterialTheme.elevation` (`Dimens.kt`),
  typography in `Type.kt`, shapes in `Shapes.kt`.
- Shared components in `core/ui/components`: `OarScaffold`, `OarModalBottomSheet`,
  `ConfirmationDialog`, `MultiActionConfirmationDialog`, `RadioOptionListDialog`,
  `FeatureInfoDialog`, `PermissionRationaleDialog`, typed text components (`TitleLargeText`,
  `BodyMediumText`, ...), `ButtonWithLoadingIndicator`, `BackArrowButton`,
  `EmptyListIndicator` / `listEmptyIndicator`, `OarSnackbarHost` with `SnackbarController`,
  swipe containers, donut chart, date/time pickers, permission helpers and side effects
  (`CollectFlowEffect`, `OnLifecycleStartEffect`, ...).
- `CompositionLocal`s: `LocalCurrencyPreference` (`core/ui/util/CompositionLocals.kt`),
  `LocalResultBus`, `LocalSpacing`, `LocalElevation`.
- `OarActivity` applies the theme, screen security (`FLAG_SECURE`), app lock, splash screen and
  edge-to-edge, and hosts the single `NavDisplay`.

**ARCH_50** All UI runs inside `OarActivity` and its single `NavDisplay`. Do not add Activities,
Fragments or Views without the developer's approval.

**ARCH_51** Use `OarTheme` colours and typography, `MaterialTheme.spacing` and the shared
components before writing new ones. A component used by more than one feature goes in
`core/ui/components`; one used by one feature goes in `<feature>/presentation/components`.

---

## 7. Database

- `OarDatabase` in `core/data/db/OarDatabase.kt`, file `Oar.db`, version 14.
- Schemas: `app/schemas/dev.ridill.oar.core.data.db.OarDatabase/<version>.json`. The debug unit
  tests read them as assets for migration tests.
- Migrations: `AutoMigration`s (some with specs such as `FtsIndexRebuildSpec`,
  `TagTrigramBackfillSpec`) in the `@Database` annotation, and hand-written `MIGRATION_5_6`,
  `MIGRATION_6_7` in `OarDatabase.kt`, added with `.addMigrations(...)` in `AppModule`.
- The builder also calls `fallbackToDestructiveMigration(dropAllTables = false)`. If a migration
  path is missing, Room deletes the user's data instead of crashing.
- Tables are `snake_case` with a `_table` suffix (`transaction_table`, `tag_table`); FTS tables
  end in `_fts`. Columns are `snake_case` through `@ColumnInfo(name = ...)`.
- Entities live in `<feature>/data/local/entity` as `<Name>Entity`, query results in
  `relation/` as `<Name>Relation`, database views in `views/` as `<Name>View`.
- DAOs extend `BaseDao<T>` (`upsert`, `delete`, `update`) and are named `<Name>Dao`.
- Dates: `DateTimeConverter` stores `LocalDateTime` as a UTC instant string
  (`2026-06-30T05:00:00Z`) and reads it back in the device time zone; it still reads old
  local-time strings. `LocalDate` is stored as `yyyy-MM-dd` with no time zone. SQL that compares
  dates uses `DATETIME(column)` and the helpers in `SqliteDateTime.kt`.
- Money: each row stores `amount` as a `Double` with its own ISO 4217 `currency_code`. The app
  never converts between currencies.
- Enums are stored by constant name.
- Search uses Room `@Fts4` entities with `contentEntity` (Room keeps them in sync) and the
  `unicode61` tokenizer, queried through `FtsQueryFormatter`.
  Tag search also uses `tag_trigram` for fuzzy matching.
- Paged lists use keyset paging: a feature's `*PagedQueryBuilder` builds a `RoomRawQuery` with
  `KeysetPagedQuery` and `KeysetColumn`s, a `*PageKey` holds the cursor, and a
  `*PagingSource` (based on `KeysetPagingSource`) loads pages.

**ARCH_60** Every table, column, view, index and trigger change goes through `OarDatabase` with
a version bump and a migration, following `DEV_40`. Entities are only changed together with
their migration and schema JSON.

**ARCH_61** New tables follow the naming above: `<name>_table`, `snake_case` columns with
explicit `@ColumnInfo(name = ...)`, an entity named `<Name>Entity` in
`<feature>/data/local/entity`, and a DAO named `<Name>Dao` extending `BaseDao`.

**ARCH_62** Store date-times as `LocalDateTime` through `DateTimeConverter` (UTC on disk, local
in code) and calendar dates as `LocalDate`. Never store epoch millis, formatted strings or
local-time strings in new columns.

**ARCH_63** Store money as `amount: Double` plus `currency_code: String` (ISO 4217) on the same
row. Do not add currency conversion.

**ARCH_64** New paged lists use the keyset paging helpers (`KeysetPagedQuery`, a `*PageKey`, a
`*PagedQueryBuilder` and a `*PagingSource`). Do not use `OFFSET` paging. Raw queries bind every
value as a parameter; never concatenate user input into SQL.

**ARCH_65** New searchable text uses an `@Fts4` entity with `contentEntity`, added in a
migration like any other table, and is queried through `FtsQueryFormatter`.

---

## 8. Preferences

| Store file | Manager | Model |
|---|---|---|
| `preferences` | `PreferencesManager` / `PreferencesManagerImpl` | `OarPreferences` |
| `anim_preferences` | `AnimPreferencesManager` | `AnimPreferences` |
| `backup_encryption_preferences` | `BackupEncryptionPreferencesManager` (Tink AEAD) | `BackupEncryptionPreferences` |

Each manager exposes a `preferences: Flow<Model>` and `suspend fun update<Thing>(...)`
functions. Keys are in a private `Keys` object in the implementation. Enum values are stored by
name; date-times as UTC instant strings.

**ARCH_70** Settings go through a preferences manager, never directly through a `DataStore` or
`SharedPreferences`. Data that is a list of records belongs in Room, not DataStore.

**ARCH_71** Anything secret (password hashes, keys) goes in the encrypted
`backup_encryption_preferences` store, never in `preferences`.

---

## 9. Background work, alarms, notifications and messaging

- `AppInitWorkManager` schedules start-up work: currency list, budget cycle set-up, cycle
  catch-up (one-off and daily), and restoring schedule, pile and backup jobs after a restore.
- `BackupWorkManager` schedules Drive backup, download and restore.
- Unique work names are `"${context.packageName}.<NAME>_WORKER"`; some requests also use
  `name.toUUID()` as their work ID.
- Reminders (`ScheduleReminder` / `AlarmManagerScheduleReminder`, `PileReminder` /
  `AlarmManagerPileReminder`), the cycle end (`CycleManager`, `CycleAlarmManager`) and the
  app-lock timer (`AppLockScheduler`) use `AlarmManager` and broadcast receivers. `BootReceiver` and
  `TimeOrTimezoneChangeReceiver` call
  `AppInitWorkManager.startAlarmsAndReminderInitWorkers()`, which runs the `Restore*Worker`s
  that reschedule them. `ReceiverService` enables and disables
  the notification-action, boot and time receivers.
- Notifications go through `NotificationHelper<T>` implementations, one per area
  (`ScheduleReminderNotificationHelper`, `PileReminderNotificationHelper`,
  `CycleNotificationHelper`, `BackupNotificationHelper`, `AppInitNotificationHelper`). Each owns
  its channel; channels belong to the groups in `NotificationHelper.Groups`.
- `OarFirebaseMessagingService` receives data pushes; the `refresh_remote_config` topic
  (`PushTopic`) forces a Remote Config refresh.

**ARCH_80** Background work is a WorkManager worker scheduled through a `*WorkManager`
interface, with a unique work name in the existing format. Exact-time user reminders use
`AlarmManager` plus a receiver, and must be rescheduled after a reboot, a time or time-zone
change and a restore, through a `Restore*Worker` started from
`AppInitWorkManager.startAlarmsAndReminderInitWorkers()`.

**ARCH_81** Every new receiver, service or worker is registered where needed (manifest, Hilt) and
its class name is treated as permanent from its first release (`DEV_43`).

**ARCH_82** Notifications go through a `NotificationHelper<T>` implementation with its own
channel in an existing group. Notification text uses string resources.

---

## 10. Backup and security

- Backup: `BackupService` copies the database into `<app_name>_db.backup`, encrypts it with a
  password-based key and `BackupRepositoryImpl` uploads it through `GDriveApi`
  (`settings/data/remote`). New backups use `EncryptionScheme.ARGON2_GCM`; older ones use
  `LEGACY_BCRYPT_PBKDF2_CBC`. Restore runs in `GDriveDataDownloadWorker` and
  `GDriveDataRestoreWorker`, then `AppInitWorkManager` restores reminders and jobs.
- Crypto: `core/domain/crypto` (`CryptoManager`, `Argon2CryptoManager`, `DefaultCryptoManager`,
  `DefaultKeystoreCryptoManager`).
- App lock: `settings/domain/appLock` with biometric prompt; screen security sets
  `FLAG_SECURE` on `OarActivity`.

**ARCH_90** The backup must restore on every released version that reads it, and every released
backup must restore on the new version. Any change to `BackupService`, the crypto managers,
the backup file name or the encryption scheme needs the developer's approval and a test.

---

## 11. Cross-cutting services

- Logging: `logI` / `logD` / `logW` / `logE` (Timber). Debug and internal builds also log to
  Logcat. Every build plants `FileLoggingTree`, which writes redacted logs (`LogRedactor`) that
  the user can export from Help.
- Crash reporting: `CrashlyticsManager` (`FirebaseCrashlyticsManager`).
- Remote Config: `RemoteConfigService` returns `RemoteConfig` (`websiteUrl`,
  `privacyPolicyUrl`, `deleteAccountFeatureEnabled`).
- Connectivity: `ConnectivityObserver`.
- Expression evaluation for the amount field: `ExpEvalService` (Keval).
- Dates: `DateUtil` (`now()`, `dateNow()`, parsing, millis conversion, pretty ranges).
- Currency and number formatting: `LocaleUtil` and `TextFormat` (existing `object`s).
- Small helpers in `core/domain/util/HelperExt.kt` and `Utils.kt`: `String.Empty`,
  `Double.Zero`, `orZero()`, `orFalse()`, `orTrue()`, `addOrRemove`, `tryOrNull`,
  `asStateFlow`, `rethrowIfCoroutineCancellation`.

**ARCH_95** Use these services and helpers instead of writing new ones. Get "now" through
`DateUtil`, log through `LogUtil`, report errors through `CrashlyticsManager`.
