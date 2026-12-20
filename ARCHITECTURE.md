# Oar architecture standard

This document describes how the code on the Kotlin Multiplatform (KMP) integration branch
`323-multiplatform-migration` is organised, and the architecture rules every change on it must
follow. Rules have IDs (`ARCH-01`, `ARCH-02`, ...) so that reviews, commits and agent reports can
cite them. Coding, workflow and stored-data rules are in
[DEVELOPMENT_STANDARDS.md](DEVELOPMENT_STANDARDS.md) (`DEV-` IDs). How agents work is in
[CLAUDE.md](CLAUDE.md) (`AGENT-` IDs). UI rules are in [UI_STANDARDS.md](UI_STANDARDS.md)
(`UI-` IDs). The phase-by-phase history and what is still to come are in
[KMP_MIGRATION_PLAN.md](KMP_MIGRATION_PLAN.md). The reasons behind the main
decisions are in [adr/](adr/README.md); what the app does is in [PRODUCT.md](PRODUCT.md).

How to read this file:

- An ID is the document's prefix, a hyphen and a number padded to at least two digits (AGENT-03, ARCH-05, DEV-12, ARCH-100).
- A line that starts with a rule ID is a rule. "Must" and "never" are hard rules, and so is a
  rule written as a plain instruction or fact. "Prefer" means do this unless there is a clear
  reason not to, and say what the reason is.
- Text without an ID describes how things are today, so you can find your way.
- IDs are never renumbered or reused. A rule that no longer applies is marked *(retired)* and
  kept. IDs are grouped in blocks by section (`ARCH-01` to `ARCH-09` build and layout,
  `ARCH-10` to `ARCH-29` layers, `ARCH-3x` DI, `ARCH-4x` navigation, `ARCH-5x` UI, `ARCH-6x`
  database, `ARCH-7x` preferences, `ARCH-8x` background work, `ARCH-90` to `ARCH-94` backup,
  `ARCH-95` to `ARCH-99` cross-cutting services, `ARCH-1xx` multiplatform); a new rule takes the next
  free number in its section's block.

---

## 1. Stack and build

| Concern | Library | Where |
|---|---|---|
| UI | Compose Multiplatform 1.13 (foundation, animation, ui, material3, material3-window-size-class); Jetpack Compose BOM in `app` | `shared` (common), `app` |
| Navigation | Navigation 3: androidx `navigation3-runtime`, JetBrains `navigation3-ui`, `NavKey` routes, `NavDisplay`, scene strategies | `shared`, `app` |
| ViewModels | JetBrains lifecycle 2.11 (`lifecycle-viewmodel-compose`, `lifecycle-runtime-compose`, `lifecycle-viewmodel-navigation3`) | `shared` |
| Dependency injection | Koin (BOM 4.2): `koin-core`, `koin-compose-viewmodel` in `shared`; `koin-android`, `koin-androidx-workmanager` in `app` | both |
| Database | Room 2.8 KMP with the SQLite driver API, Paging 3 (`room-paging`, `paging-common`), schemas in `shared/schemas` | `shared` (Room compiler through KSP), builder in `app` |
| Settings | Preferences DataStore 1.3 (`datastore-preferences-core` in common); one store encrypted with Tink | managers in `shared`, builders and Tink in `app` |
| Dates and times | kotlinx-datetime 0.8 (`LocalDateTime`, `LocalDate`, `Instant`, `TimeZone`) | `shared` |
| Serialization | kotlinx-serialization 1.13 (routes, saved state, DTOs) | both |
| Resources | Compose Resources (`Res.string`, `Res.plurals`, `Res.drawable`, `Res.font`, `Res.readBytes`), generated in `dev.ridill.oar.shared.resources` | `shared` |
| Background work | WorkManager with Koin workers, and `AlarmManager` with broadcast receivers | `app` only |
| Networking | Ktor client (content negotiation, logging), used only for the Google Drive API; OkHttp engine in `app`, Darwin engine in `iosMain` | `shared` (`GDriveApi`), engines per platform |
| Firebase | Auth, Crashlytics, Analytics, Remote Config, Cloud Messaging | `app`; on iOS through the Swift `IosFirebase` bridge (section 12) |
| Sign-in | Credential Manager with Google ID; Play Services Auth for Drive authorization | `app`; on iOS through the Swift `IosGoogleSignIn` bridge (section 12) |
| Logging | Kermit, wrapped by `logI` / `logD` / `logW` / `logE` in `core/domain/util/LogUtil.kt` | `shared` API, writers in `app` |
| Images and animation | Coil 3 (`coil-compose`, Ktor network fetcher in `app`), Compottie (Lottie JSON) | both |
| Other | Keval (amount expressions), jBCrypt and argon2kt (backup crypto, `app`), biometric (`app`) | |
| Tests | `kotlin.test`, kotlinx-coroutines-test and bundled SQLite (`shared/commonTest`), Robolectric on the Android host (`shared/androidHostTest`); JUnit 4, Robolectric, Truth, Room testing, Work testing, Ktor mock (`app`) | |

Toolchain: AGP 9 with built-in Kotlin, Kotlin 2.4, KSP 2.3, Gradle 9. Versions live in
`gradle/libs.versions.toml`.

Modules:

- `:shared` is a KMP library (`org.jetbrains.kotlin.multiplatform` with AGP's
  `com.android.kotlin.multiplatform.library`, kotlinx-serialization, KSP, `androidx.room`,
  `org.jetbrains.compose` and the Compose compiler). Android namespace `dev.ridill.oar.shared`.
  Targets: `android` (min SDK 29, compile SDK 37.1, JVM 17, with host tests and Android
  resources enabled), `iosArm64` and `iosSimulatorArm64`. The iOS targets build the
  framework that the Swift host app in `iosApp/` embeds (Phase 16).
- `:app` is the Android application. Namespace and application ID `dev.ridill.oar`. It depends on
  `:shared`; `:shared` never depends on `:app`.

Source sets in `shared/src`:

| Source set | What lives there |
|---|---|
| `commonMain/kotlin` | Domain, data (Room, DataStore managers, repositories), ViewModels, screens, theme, components, navigation keys, common Koin modules |
| `commonMain/composeResources` | `values/strings.xml` (strings and plurals), `drawable*/` (vector drawables, `ic_google` bitmaps), `font/` (Clash Grotesk), `files/` (Lottie JSON) |
| `androidMain/kotlin` | JVM or Android implementations of shared interfaces (`Jdk*` services, `AndroidDatabaseCleaner`), Android `actual`s, `sharedAndroidModule` |
| `iosMain/kotlin` | iOS `actual`s |
| `commonTest/kotlin` | Tests of shared code, run on the Android host and the iOS simulator; fakes and test helpers |
| `androidHostTest/kotlin` | Android `actual`s of the test helpers (Robolectric base class) and JVM-only tests |
| `iosTest/kotlin` | iOS `actual`s of the test helpers and tests of the iOS implementations |

- Min SDK 29, target SDK 37, compile SDK 37.1, JVM 17 in both modules.
- Flavours of `app` (dimension `env`): `internal` (application ID suffix `.internal`) and
  `production`. Build types: `debug` (suffix `.debug`) and `release` (R8 minify and resource
  shrinking, `app/proguard-rules.pro`).
- Compiler opt-ins (experimental Compose, Material 3, coroutines `FlowPreview`, serialization,
  `SavedStateHandleSaveableApi` and so on) are set once in each module's build file, and the two
  lists match, so code does not need `@OptIn` for them.
- `app/google-services.json` and `keystore.properties` are not in the repo.

**ARCH-01** The build has two Gradle modules, `:app` and `:shared`. Adding, splitting or removing
a module needs the developer's approval.

**ARCH-02** All code lives under `dev.ridill.oar`, in both modules. Never change the application
ID, the `app` namespace, the `shared` namespace (`dev.ridill.oar.shared`), the generated resource
package (`dev.ridill.oar.shared.resources`) or the package of an existing class that the system
stores by name (see `DEV-43` to `DEV-49`).

**ARCH-08** `:shared` must never depend on `:app`, and shared code must never reach for anything
only `app` has (`BuildConfig`, `R`, `Context`, an `Activity`). Pass such values in as parameters
or through an interface (as `HelpScreen` takes the version name, and `LogExporter` hides
`LogFileManager`).

**ARCH-09** Every change must keep `:shared` compiling for `android`, `iosArm64` and
`iosSimulatorArm64` (`DEV-79`). A library added to `commonMain` must publish artifacts for all
three targets, checked before it is added (`DEV-56`).

---

## 2. Package layout

Packages are the same in both modules: `dev.ridill.oar.<feature>.<layer>`. A package can be split
across modules, for example `settings.domain.appInit` holds `AppInitWorkManager` in
`shared/commonMain` and `BudgetCycleInitWorker` in `app`.

`shared/src/commonMain/kotlin/dev/ridill/oar`:

```
dev.ridill.oar
├── di/            sharedModule, sharedDataModule, sharedViewModelModule, OarQualifier
├── core/
│   ├── data/      db/ (OarDatabase, converters, migrations, keyset paging, withWriteTransaction,
│   │              DatabaseCleaner), preferences/ (the three managers), util/ (trySuspend, tryNetworkCall)
│   ├── domain/    model/ (Result, Error, DataError, UiText, Currency, preferences models),
│   │              util/ (DateUtil, LogUtil, EventBus, CombineTuple, helpers), service/
│   │              (platform service interfaces), crypto/, crashlytics/, remoteConfig/,
│   │              messaging/, logging/ (LogRedactor, LogExporter)
│   └── ui/        theme/, components/, navigation/ (OarNavKeys, OarNavigator, OarNavResults,
│                  NavResultBus, BottomSheetSceneStrategy), resources/ (enum to resource
│                  mappings, model colours), util/ (UiText resolver, formatting
│                  CompositionLocals, Compose helpers)
└── <feature>/
    ├── data/          local/ (DAO, entity/, relation/, view(s)/, paging), repository/,
    │                  <Feature>Mapper.kt
    ├── domain/        model/, repository/ (interfaces), util/, platform service interfaces
    │                  (CycleManager, PileReminder, ScheduleReminder, AppLockScheduler,
    │                  BackupWorkManager, AppInitWorkManager, AuthService, ...)
    └── presentation/  <screen>/ (Screen, State, Actions, ViewModel), components/
```

`shared/src/androidMain/kotlin/dev/ridill/oar`: `di/SharedAndroidModule.kt`,
`core/data/service/` (`JdkCurrencyInfoProvider`, `JdkNumberFormatter`, `JdkDateFormatter`,
`JdkUnicodeNormalizer`), `core/data/db/AndroidDatabaseCleaner`, and the `*.android.kt` actuals
(theme, `is24HourFormat`, preview defaults, wave shader). `iosMain` has the matching `*.ios.kt`
actuals.

`app/src/main/java/dev/ridill/oar`:

```
dev.ridill.oar
├── application/   OarApplication, OarActivity, OarDeepLink, BootReceiver,
│                  TimeOrTimezoneChangeReceiver
├── di/            appModule, accountModule, budgetCycleModule, moneyPileModule,
│                  schedulesModule, settingsModule, workerModule, oarModules
├── core/
│   ├── data/      crypto/, crashlytics/, remoteConfig/, messaging/, logging/ (LogFileManager,
│   │              FileLogWriter), notification/ (NotificationHelper), preferences/
│   │              backupEncryption/ (Tink), service/ (AndroidReceiverService), util/
│   │              (BuildUtil, ConnectivityObserver, PendingIntents, JvmExts)
│   ├── domain/    messaging/OarFirebaseMessagingService
│   └── ui/        navigation/OarNavEntries, components/ (Permissions, MultiplePermissions,
│                  GoogleSignInButton), util/ (BiometricUtil, ContextExts)
└── <feature>/
    ├── data/          Android implementations (AlarmManager*, *WorkManagerImpl,
    │                  *NotificationHelper, AndroidBackupFileStore, Firebase services)
    ├── domain/        Android entry points that are stored by name (workers, receivers)
    └── presentation/  nav/<Feature>NavEntries.kt, Android-only composables (onboarding)
```

Features: `account`, `aggregations`, `budgetCycles`, `dashboard`, `folders`, `moneyPiles`,
`onboarding`, `schedules`, `settings`, `statistics`, `tags`, `transactions`.

Some Android classes sit under `domain/` packages in `app`: the workers, the receivers and
`OarFirebaseMessagingService`. That is historical. They are stored by class name, so they stay
where they are (`ARCH-07`, `ARCH-104`). `CycleNotificationHelper` sits in
`budgetCycles/presentation/notification` for the same historical reason.

**ARCH-03** New code goes in the feature it belongs to, in the matching layer: persistence in
`data/`, models, interfaces and pure logic in `domain/`, UI and ViewModels in `presentation/`.
Choose the module and source set by `ARCH-100`.

**ARCH-04** Code used by two or more features goes in `core/` in the matching layer. Do not
import one feature's `presentation` package from another feature; shared UI moves to
`core/ui/components`.

**ARCH-05** A new feature gets its own top-level package with the same `data` / `domain` /
`presentation` layout in `shared/commonMain`, its bindings in the shared Koin modules (and an
`app` module only for Android implementations, `ARCH-30`), and its own
`<Feature>NavEntries.kt` in `app` (`ARCH-40`).

**ARCH-06** `domain/` must not import from `data/` or `presentation/`. Nothing in
`shared/commonMain` may import `android.*`, `java.*` or `javax.*` (`DEV-78`), and new domain code
in `app` must not import `android.*` either. When shared logic needs a platform service, define an
interface in `domain` and implement it on the platform side as set out in `ARCH-101`, as
`CurrencyInfoProvider`, `NumberFormatter`, `DateFormatter`, `UnicodeNormalizer`,
`ReceiverService`, `CycleManager`, `BackupWorkManager`, `AppInitWorkManager`,
`CrashlyticsManager` and `RemoteConfigService` do.

**ARCH-07** Never move or rename an existing class just to fix its layer or module if the system
stores its name (`DEV-43`). Leave it and note it in your report instead.

---

## 3. Layers and data flow

```
Room DAO / DataStore (shared)            Drive API, Firebase, WorkManager, AlarmManager (app)
        │  entities, relations, views              │  DTOs, platform types
        ▼                                          ▼
Repository implementation (<feature>/data/repository)   maps to domain models
        │  Flow, suspend functions, PagingData, Result<D, E>
        ▼
ViewModel (shared: <feature>/presentation/<screen>)   combines flows into one State
        │  StateFlow<State>, Flow<Event>
        ▼
Nav entry (app: <feature>/presentation/nav)   collects state and events, owns navigation
        │  state, actions, lambdas
        ▼
Screen composable (shared)   renders state, calls actions
```

### Data layer

**ARCH-10** Each repository is an interface in `<feature>/domain/repository` named
`<Name>Repository`, with one implementation in `<feature>/data/repository` named
`<Name>RepositoryImpl`. Other code depends on the interface only. Both live in
`shared/commonMain` unless the implementation needs Android or a JVM-only library (today none
does: `AuthRepositoryImpl` and `BackupRepositoryImpl` moved to `shared` in Phase 17).

**ARCH-11** Repositories return domain models, never Room entities, relations, views or DTOs.
Mapping lives in `<feature>/data/<Feature>Mapper.kt` as extension functions named `to<Target>()`
(for example `TagEntity.toTag()`, `Currency.toEntity()`).

**ARCH-12** Reads that the UI observes return `Flow`. One-off reads and all writes are `suspend`.
Every DAO function is `suspend` or returns `Flow` or `PagingSource`; Room KMP has no blocking
DAO calls. Long lists use Paging 3 (`PagingData`), not full lists.

**ARCH-13** Operations that can fail in a way the user must see return
`Result<D, E : Error>`: `Result.Success(data)` or `Result.Error(error, message: UiText, data?)`.
Error types are enums implementing `Error`, such as `DataError.Network`, `DataError.Local`,
`BasicError`, or a feature enum. The message is a `UiText` built from a Compose Resources string
(`UiText.StringResource(Res.string.…)`, `DEV-37`).

**ARCH-14** Exceptions do not cross the repository boundary for expected failures. Use
`tryNetworkCall` (`shared`, `core/data/util/TryNetworkCall.kt`) for Drive and Firebase calls and
`trySuspend`
(`shared`, `core/data/util/TrySuspend.kt`) / `tryOrNull` (`core/domain/util/Utils.kt`) for other
calls. Any custom `catch (t: Throwable)` must call `t.rethrowIfCoroutineCancellation()` first.

**ARCH-15** Multi-step database writes that must succeed together run in one transaction: a
`@Transaction` DAO method or `db.withWriteTransaction { }` (`core/data/db/DatabaseTransactions.kt`).
Never use Room's `withTransaction`: it goes through the Android-only open helper and fails with
the SQLite driver the app uses.

### Domain layer

**ARCH-16** Domain models are plain Kotlin classes (`data class`, `enum class`,
`sealed interface`) in `shared/commonMain`. They never hold Android resource IDs, Compose Resources
types or Compose types (`Color`, `ImageVector`). Models keep raw values (a `colorCode: Int`, an
enum such as `PileIcon`), and `presentation` or `core/ui/resources` maps them to colours, strings
and drawables (`Tag.color`, `PileIcon.iconRes`, `PileIcon.labelRes`). `UiText` is the one
exception: it is a domain type that holds a `StringResource`, because results and events carry
user-facing text (`ARCH-13`).

**ARCH-17** Pure logic (date calculation, scoring, parsing) lives in `<feature>/domain/util` in
`shared/commonMain` as classes with no platform dependencies, so it can be unit tested in
`commonTest` on every target. Examples: `CycleDateCalculator`, `ScheduleDateCalculator`, `FuzzyTagScorer`,
`EditDistance`, `TrigramGenerator`, `TextNormalizer`.

### Presentation layer

**ARCH-18** A screen is one package under `<feature>/presentation/<screen>/` in
`shared/commonMain` with these files: `<Screen>Screen.kt`, `<Screen>State.kt`,
`<Screen>Actions.kt`, `<Screen>ViewModel.kt`. Extra screen-only enums or option types sit in the
same package. Only its nav entry lives in `app` (`ARCH-40`).

**ARCH-19** `<Screen>State` is one immutable `data class` with a default for every property, so
`<Screen>State()` is a valid initial state. Dialog and sheet visibility are boolean properties
(`showDeleteConfirmation`, `showFilterOptions`).

**ARCH-20** `<Screen>Actions` is an interface with one function per user action (`onSaveClick`,
`onTagSelect(id)`), implemented by the ViewModel. The screen calls actions; it does not change
state itself.

**ARCH-21** The ViewModel is a plain class extending `androidx.lifecycle.ViewModel`, with every
dependency in its constructor, registered in `sharedViewModelModule` (`ARCH-30`). It exposes
exactly one `state: StateFlow<State>`, built by combining its flows (`combine`, or `combineTuple`
from `core/domain/util/CombineTuple.kt` for more than five) and ending with
`.asStateFlow(viewModelScope, <Screen>State())`, and one `events` flow from an injected
`EventBus<<Screen>Event>`. Paged lists are separate `Flow<PagingData<T>>` properties with
`.cachedIn(viewModelScope)`.

**ARCH-22** UI state that must survive process death (inputs, selections, dialog flags) is kept
in `SavedStateHandle`: `getStateFlow` for primitives, strings and sets of them; `saveable` with
`TextFieldState.Saver` for text fields; and `saved(serializer = …)` with
`MutableStateFlowSerializer` for `@Serializable` models and `UiText`. Its keys are
`private const val` at the bottom of the ViewModel file, in `UPPER_SNAKE_CASE`. A type kept in
saved state must be `@Serializable` and covered by `SavedStateSerializationTest`.

**ARCH-23** One-off effects (navigate, show a message, launch a picker) are cases of a
`sealed interface <Screen>Event` nested in the ViewModel and sent with `eventBus.send(...)`.
Never model them as state flags that the UI has to reset.

**ARCH-24** A ViewModel with route arguments takes the route itself as a constructor parameter
(`val route: FolderDetailsRoute`) and is still registered with `viewModelOf(::…)`. The nav entry
passes it with `koinViewModel<…> { parametersOf(key) }`. Every such ViewModel needs an entry in
the `routes` map of `KoinGraphTest` (`ARCH-36`).

**ARCH-25** ViewModels never hold a `Context`, a `View`, an `Activity`, a platform type or a
composable, and never import `android.*` (guarded by `check_kmp_imports.sh`). Text leaves the
ViewModel as `UiText`. A platform capability a ViewModel needs comes through an interface
(`LogExporter`, `CredentialError` instead of `CredentialService`) or as plain data from the nav
entry (`isNotificationPermissionGranted`).

**ARCH-26** A reusable component that needs its own ViewModel (a sheet, a dialog, a list item)
gets an isolated store with `ComponentViewModelScope(key = …) { }` from `core/ui/components`, so
the ViewModel is tied to that key and not to the enclosing entry.

---

## 4. Dependency injection (Koin)

Koin starts in `OarApplication.onCreate()` with `startKoin { androidContext(…); modules(oarModules) }`,
before anything else. `oarModules` in `app/di/OarModules.kt` lists every module:

| Module | File | Holds |
|---|---|---|
| `sharedModule` | `shared/commonMain/.../di/SharedModule.kt` | Domain classes: `ExpEvalService`, `LogRedactor`, the one generic `EventBus` factory, `CycleDateCalculator`, `ScheduleDateCalculator`, `EditDistance`, `FuzzyTagScorer` |
| `sharedDataModule` | `shared/commonMain/.../di/SharedDataModule.kt` | DAOs (from `OarDatabase`), the three preference managers, `FtsQueryFormatter`, `*PagedQueryBuilder`s, `TextNormalizer`, `TrigramGenerator`, every shared repository |
| `sharedViewModelModule` | `shared/commonMain/.../di/SharedViewModelModule.kt` | The 29 feature ViewModels (`viewModelOf`) and `OarViewModel` |
| `sharedAndroidModule` | `shared/androidMain/.../di/SharedAndroidModule.kt` | `JdkCurrencyInfoProvider`, `JdkNumberFormatter`, `JdkDateFormatter` (singles), `JdkUnicodeNormalizer`, `AndroidDatabaseCleaner` |
| `appModule` | `app/.../di/AppModule.kt` | `OarDatabase` builder, the three DataStores, application scope, default dispatcher, `ReceiverService`, crypto managers, `Json`, Firebase services, `ConnectivityObserver`, `LogFileManager` (also bound as `LogExporter`), `PushMessagingManager` |
| `accountModule` | `app/.../di/AccountModule.kt` | `CredentialService`, `AuthService`, `AuthorizationService` |
| `budgetCycleModule`, `moneyPileModule`, `schedulesModule` | `app/.../di/` | `CycleManager`, `PileReminder`, `ScheduleReminder` (AlarmManager implementations) and their notification helpers |
| `settingsModule` | `app/.../di/SettingsModule.kt` | Google APIs Ktor client, `GDriveApi`, `BackupService`, `BackupWorkManager`, `AppInitWorkManager`, `AppLockScheduler`, backup and app-init notification helpers |
| `workerModule` | `app/.../di/WorkerModule.kt` | Every WorkManager worker |

**ARCH-30** Koin modules are top-level `val <name>Module = module { }` values in a `di` package.
Bindings for classes in `shared/commonMain` go in the shared modules (`sharedModule` for domain,
`sharedDataModule` for data, `sharedViewModelModule` for ViewModels); bindings for `androidMain`
classes go in `sharedAndroidModule`; bindings for `app` classes go in the matching `app` module.
A new module is added to `oarModules`, or nothing will load it. Do not add a module for one or two
bindings; use the existing one for the feature.

**ARCH-31** Shared infrastructure comes from `appModule`: `OarDatabase`, the three DataStores
(`OarQualifier.AppPreferences`, `AnimPreferences`, `BackupEncryptionPreferences`), the
application scope (`OarQualifier.ApplicationScope`, a never-cancelled `SupervisorJob` scope whose
handler logs and reports failures to Crashlytics), the default dispatcher
(`OarQualifier.DefaultDispatcher`), the crypto managers, `Json`, `ReceiverService` and
`LogExporter`. Each screen's `EventBus<<Screen>Event>` comes from the single generic
`factory { EventBus<Any?>() }` in `sharedModule`: every injection gets a new bus.

**ARCH-32** Workers are plain `CoroutineWorker` classes with a constructor taking the `Context`,
the `WorkerParameters` and their dependencies, registered in `workerModule` with
`worker { (params: WorkerParameters) -> … }`. WorkManager creates them through
`KoinWorkerFactory`, set in `OarApplication.workManagerConfiguration`, which looks them up by
class name.

**ARCH-33** Use constructor injection everywhere. `by inject()` and `get()` outside a module are
only for Android classes the framework creates and Koin cannot: `OarApplication`, `OarActivity`,
the broadcast receivers and `OarFirebaseMessagingService` (through `KoinComponent`). Composables
get ViewModels with `koinViewModel()`, never other dependencies; the services composables need
arrive through CompositionLocals (`ARCH-53`).

**ARCH-34** Scopes: `single` only for objects that hold shared state or are expensive to build
(database, DataStores, application scope, `Json`, the Ktor client, the `Jdk*` formatting
services, `FtsQueryFormatter`, `LogFileManager`); everything else is `factory`; ViewModels use
`viewModelOf` (or `viewModel { }` when a parameter needs a qualifier). Keep a binding's scope
when you move it between modules.

**ARCH-35** Qualifiers are the constants of the `OarQualifier` enum in
`shared/commonMain/.../di/OarQualifier.kt`. Use the existing ones; a new qualifier is a new enum
constant. Koin keys bindings by class and erases generics, so two bindings of the same generic
interface (`NotificationHelper<Schedule>`, `NotificationHelper<Unit>`) must each have a
qualifier.

**ARCH-36** `KoinGraphTest` (`app/src/test/.../di`) replaces compile-time graph checks. It
resolves every definition, builds every worker through `KoinWorkerFactory`, checks that the four
shared modules are in `oarModules`, and scans `app/src/main/java` and
`shared/src/commonMain/kotlin` for ViewModels and workers with no definition. It must pass after
every DI change; a new ViewModel with a route needs a `routes` entry there, and a new platform
binding that cannot run under Robolectric needs a fake in its `platformFakes`.

---

## 5. Navigation

- Routes are `@Serializable` `NavKey` types in `shared/commonMain/.../core/ui/navigation/OarNavKeys.kt`,
  grouped by feature. `INVALID_ID_LONG` (`-1`) means "new item".
- `OarNavigator` (`rememberOarNavigator`) owns the back stack: `navigate`, `goBack`,
  `replaceTop`, `navigateClearingBackStack`.
- `OarActivity` builds the back stack (`rememberNavBackStack`, starting at `OnboardingRoute` or
  `DashboardRoute`) and hosts the single `NavDisplay` with the saveable-state
  (`rememberSaveableStateHolderNavEntryDecorator`), ViewModel-store
  (`rememberViewModelStoreNavEntryDecorator`) and result-bus
  (`rememberNavResultBusNavEntryDecorator`) entry decorators, so each entry gets its own
  ViewModels and saved state.
- `buildOarEntryProvider` in `app/.../core/ui/navigation/OarNavEntries.kt` calls each feature's
  `<feature>Entries(...)`.
- Bottom sheets are shown through `BottomSheetSceneStrategy` metadata on the entry.
- Results between screens use `NavResultBus` (`LocalResultBus`): result types live in
  `OarNavResults.kt`; the receiving entry listens with `ResultEffect<T> { ... }`.
- Deep links and launcher shortcuts arrive in `OarActivity` through `OarDeepLink`.
- The nav entries stay in `app` because they hold `Context`, activity result launchers,
  permission state and the credential and authorization flows. They call the shared screens.

**ARCH-40** Each feature registers its screens in
`app/.../<feature>/presentation/nav/<Feature>NavEntries.kt` as
`fun EntryProviderScope<NavKey>.<feature>Entries(navigator: OarNavigator, ...)`, and that
function is called from `buildOarEntryProvider`.

**ARCH-41** An entry gets its ViewModel with `koinViewModel()` (or
`koinViewModel<VM> { parametersOf(key) }` for one with a route, `ARCH-24`), collects state with
`collectAsStateWithLifecycle()` and paging with `collectAsLazyPagingItems()`, handles events with
`CollectFlowEffect`, resolves `UiText` with `getString()` there, and passes `state`, `actions` and
navigation lambdas to the screen. Text the entry needs is read with
`stringResource(Res.string.…)`.

**ARCH-42** Only nav entries call `OarNavigator`. Screens and ViewModels never navigate
directly; ViewModels send an event, screens call a lambda.

**ARCH-43** New routes go in `OarNavKeys.kt` as `@Serializable` `data object` (no arguments) or
`data class` (arguments with defaults). Route properties are primitives, strings or other
`@Serializable` types; pass IDs, not whole models.

**ARCH-44** A screen that returns a value publishes a type from `OarNavResults.kt` through the
result bus. Do not pass callbacks between entries or share ViewModels across entries.

**ARCH-45** Keep platform objects out of the shared screens: an entry that needs a launcher, a
permission state or a `Context` turns it into plain values and lambdas for the screen
(`AllSchedulesScreen` takes `isNotificationPermissionGranted`, `HelpScreen` takes the version
name and opens URLs as strings). Back handling in shared code uses the `BackHandler` wrapper in
`core/ui/components`, not activity-compose's.

---

## 6. UI foundation

- Theme: `OarTheme` in `shared/.../core/ui/theme/Theme.kt` (light, dark, dynamic colour where
  the platform has it), spacing through `MaterialTheme.spacing` (`Spacing.kt`, a 4 dp scale with
  aliases, `UI-01`; gaps between siblings, `UI-20`) and elevation through `MaterialTheme.elevation` (`Dimens.kt`), typography built in composition by `oarTypography()`
  (`Type.kt`, Clash Grotesk from `Res.font`), shapes in `Shapes.kt`. `PlatformTheme.kt` declares
  the `expect`s `isDynamicColorSupported`, `dynamicColorScheme` and `StatusBarAppearance`.
- Shared components in `shared/.../core/ui/components`: `OarScaffold`, `OarModalBottomSheet`,
  `ConfirmationDialog`, `MultiActionConfirmationDialog`, `RadioOptionListDialog`,
  `FeatureInfoDialog`, `PermissionRationaleDialog`, typed text components (`TitleLargeText`,
  `BodyMediumText`, ...), `ButtonWithLoadingIndicator`, `BackArrowButton`,
  `EmptyListIndicator` / `listEmptyIndicator`, `OarSnackbarHost` with `SnackbarController`,
  swipe containers, donut chart, date/time pickers, Lottie wrappers (`LottieFile`),
  `ComponentViewModelScope`, `BackHandler` and side effects (`CollectFlowEffect`,
  `OnLifecycleStartEffect`, ...). Android-only components stay in `app/.../core/ui/components`:
  `Permissions`, `MultiplePermissions`, `GoogleSignInButton`.
- Resource mappings in `shared/.../core/ui/resources`: enum to `StringResource` /
  `DrawableResource` extensions per feature (`CoreResources.kt`, `FolderResources.kt`,
  `MoneyPileResources.kt`, ...) and model colours (`ModelColors.kt`).
- CompositionLocals: `LocalCurrencyPreference`, `LocalCurrencyInfoProvider`
  (`core/ui/util/CompositionLocals.kt`), `LocalNumberFormatter` (`NumberFormatting.kt`),
  `LocalDateFormatter` (`DateFormatting.kt`), `LocalResultBus`, `LocalSpacing`,
  `LocalElevation`. `OarActivity` provides the currency preference and the three formatting
  services from Koin. Their defaults only serve previews (`PreviewDefaults.kt`, an `expect` that
  uses the `Jdk*` services on Android).
- `OarActivity` applies the theme, screen security (`FLAG_SECURE`), app lock, splash screen and
  edge-to-edge, and hosts the single `NavDisplay`.

**ARCH-50** All UI runs inside `OarActivity` and its single `NavDisplay`. Do not add Activities,
Fragments or Views without the developer's approval.

**ARCH-51** *(moved)* Now `UI-04`.

**ARCH-52** Enum and model to resource mappings live in `core/ui/resources` (or the feature's
`presentation` package when only one feature uses them), never on the domain type (`ARCH-16`).

**ARCH-53** Formatting services reach composables only through `LocalNumberFormatter`,
`LocalDateFormatter` and `LocalCurrencyInfoProvider`, read through the helpers
(`formatCurrency`, `formatNumber`, `formatPercent`, `LocalDate.format(pattern)`,
`formatDateRange`). Composables never create a formatter or call a `Jdk*` class. A new
CompositionLocal for a service is provided in `OarActivity` from Koin, with a preview default.

---

## 7. Database

- `OarDatabase` in `shared/commonMain/.../core/data/db/OarDatabase.kt`, file `Oar.db`, version 14,
  `@ConstructedBy(OarDatabaseConstructor::class)` (an `expect object` that Room's KSP generates
  the `actual`s for, per target).
- Room runs through KSP in `shared` for `android`, `iosArm64` and `iosSimulatorArm64`. `app` has
  no Room compiler.
- Schemas: `shared/schemas/dev.ridill.oar.core.data.db.OarDatabase/<version>.json`
  (`room { schemaDirectory("$projectDir/schemas") }`). The `app` debug unit tests read them as
  assets for migration tests.
- The builder is `buildOarDatabase` in `app/di/AppModule.kt`: `Room.databaseBuilder` with
  `AndroidSQLiteDriver()` (the platform SQLite, so FTS behaves as before), `.addMigrations(MIGRATION_5_6,
  MIGRATION_6_7)`, `.addAutoMigrationSpec(TagTrigramBackfillSpec(...))`, a callback that logs
  opens and destructive migrations, and `fallbackToDestructiveMigration(dropAllTables = false)`.
  If a migration path is missing, Room deletes the user's data instead of crashing.
- Migrations: `AutoMigration`s in the `@Database` annotation (some with specs:
  `FtsIndexRebuildSpec`, and `TagTrigramBackfillSpec`, a `@ProvidedAutoMigrationSpec` that takes a
  `TrigramGenerator`), and hand-written `MIGRATION_5_6`, `MIGRATION_6_7` on `SQLiteConnection`, all
  in `OarDatabase.kt`.
- Tables are `snake_case` with a `_table` suffix (`transaction_table`, `tag_table`); FTS tables
  end in `_fts`. Columns are `snake_case` through `@ColumnInfo(name = ...)`.
- Entities live in `<feature>/data/local/entity` as `<Name>Entity`, query results in
  `relation/` as `<Name>Relation`, database views in `view/` or `views/` as `<Name>View`.
- DAOs extend `BaseDao<T>` (`upsert`, `delete`, `update`) and are named `<Name>Dao`.
- Dates: `DateTimeConverter` stores kotlinx `LocalDateTime` as a UTC instant string
  (`2026-06-30T05:00:00Z`) and reads it back in the device time zone; it still reads old
  local-time strings. `LocalDate` is stored as `yyyy-MM-dd` with no time zone. SQL that compares
  dates uses `DATETIME(column)` and the helpers in `SqliteDateTime.kt`.
- Money: each row stores `amount` as a `Double` with its own ISO 4217 `currency_code`. The app
  never converts between currencies.
- Enums are stored by constant name.
- Search uses Room `@Fts4` entities with `contentEntity` (Room keeps them in sync) and the
  `unicode61` tokenizer, queried through `FtsQueryFormatter`. Tag search also uses `tag_trigram`
  for fuzzy matching (`TextNormalizer`, `UnicodeNormalizer`, `TrigramGenerator`).
- Paged lists use keyset paging: a feature's `*PagedQueryBuilder` builds a `RoomRawQuery` with
  `KeysetPagedQuery` and `KeysetColumn`s (`KeysetCursor`), a `*PageKey` holds the cursor, and a
  `*PagingSource` (based on `KeysetPagingSource`) loads pages.
- Clearing all data goes through `DatabaseCleaner` (`AndroidDatabaseCleaner` calls
  `clearAllTables()`, which Room has only on Android).

**ARCH-60** Every table, column, view, index and trigger change goes through `OarDatabase` with
a version bump and a migration, following `DEV-40`. Entities are only changed together with
their migration and schema JSON.

**ARCH-61** New tables follow the naming above: `<name>_table`, `snake_case` columns with
explicit `@ColumnInfo(name = ...)`, an entity named `<Name>Entity` in
`<feature>/data/local/entity`, and a DAO named `<Name>Dao` extending `BaseDao`, all in
`shared/commonMain`.

**ARCH-62** Store date-times as kotlinx `LocalDateTime` through `DateTimeConverter` (UTC on disk,
local in code) and calendar dates as `LocalDate`. Never store epoch millis, formatted strings or
local-time strings in new columns, and never put `Instant` or a `TimeZone` in a domain model to
work around the convention.

**ARCH-63** Store money as `amount: Double` plus `currency_code: String` (ISO 4217) on the same
row. Do not add currency conversion.

**ARCH-64** New paged lists use the keyset paging helpers (`KeysetPagedQuery`, a `*PageKey`, a
`*PagedQueryBuilder` and a `*PagingSource`). Do not use `OFFSET` paging. Raw queries are
`RoomRawQuery` and bind every value as a parameter; never concatenate user input into SQL, and
never use `SupportSQLiteQuery`, `SimpleSQLiteQuery` or the open helper (`androidx.sqlite.db`).

**ARCH-65** New searchable text uses an `@Fts4` entity with `contentEntity`, added in a
migration like any other table, and is queried through `FtsQueryFormatter`.

**ARCH-66** Database code that needs something Room only has on Android goes behind an
interface in `core/data/db` with an implementation in `shared/androidMain`, as `DatabaseCleaner`
does. Migrations and callbacks work on `SQLiteConnection`, never `SupportSQLiteDatabase`.

---

## 8. Preferences

| Store file | Manager (interface / implementation, `shared`) | Model | Built in |
|---|---|---|---|
| `preferences` | `PreferencesManager` / `PreferencesManagerImpl` | `OarPreferences` | `appModule` |
| `anim_preferences` | `AnimPreferencesManager` / `AnimPreferencesManagerImpl` | `AnimPreferences` | `appModule` |
| `backup_encryption_preferences` | `BackupEncryptionPreferencesManager` / `BackupEncryptionPreferencesManagerImpl` | `BackupEncryptionPreferences` | `appModule`, with the Tink serializer and `LegacyBackupEncryptionPreferencesMigration` from `app/.../core/data/preferences/backupEncryption` |

Each manager exposes a `preferences: Flow<Model>` and `suspend fun update<Thing>(...)`
functions over a `DataStore<Preferences>` injected by qualifier. Keys are in a private `Keys`
object in the implementation. Store file names are the managers' `NAME` constants. Enum values
are stored by name; date-times as UTC instant strings. Read failures use `okio.IOException`.

**ARCH-70** Settings go through a preferences manager, never directly through a `DataStore` or
`SharedPreferences`. Data that is a list of records belongs in Room, not DataStore. The
DataStore builders, file locations and encryption stay in `app`; the managers stay in
`shared/commonMain`.

**ARCH-71** Anything secret (password hashes, keys) goes in the encrypted
`backup_encryption_preferences` store, never in `preferences`.

---

## 9. Background work, alarms, notifications and messaging

All of this is Android-only and lives in `app`. Shared code reaches it only through the domain
interfaces (`AppInitWorkManager`, `BackupWorkManager`, `CycleManager`, `ScheduleReminder`,
`PileReminder`, `AppLockScheduler`, `ReceiverService`), whose work states are domain types such
as `BackupWorkStatus`, never `WorkInfo`.

- `AppInitWorkManager` (`AppInitWorkManagerImpl`) schedules start-up work: currency list, budget
  cycle set-up, cycle catch-up (one-off and daily), and restoring schedule, pile and backup jobs
  after a restore.
- `BackupWorkManager` (`BackupWorkManagerImpl`) schedules Drive backup, download and restore.
- Unique work names are `"${context.packageName}.<NAME>_WORKER"`; some requests also use
  `name.toUUID()` as their work ID.
- Workers (all in `app`, all stored by name): `BudgetCycleInitWorker`, `CurrencyInitWorker`,
  `CycleCatchUpWorker`, `GDriveDataBackupWorker`, `GDriveDataDownloadWorker`,
  `GDriveDataRestoreWorker`, `RestoreBackupJobsWorker`, `RestorePileRemindersWorker`,
  `RestoreScheduleRemindersWorker`.
- Receivers (all in `app`, all stored by name): `BootReceiver`, `TimeOrTimezoneChangeReceiver`,
  `CycleCompletionReceiver`, `PileReminderReceiver`, `ScheduledPaymentReminderReceiver`,
  `MarkScheduleAsPaidActionReceiver`, `AppLockReceiver`.
- Reminders (`ScheduleReminder` / `AlarmManagerScheduleReminder`, `PileReminder` /
  `AlarmManagerPileReminder`), the cycle end (`CycleManager` / `CycleAlarmManager`) and the
  app-lock timer (`AppLockScheduler` / `AlarmManagerAppLockScheduler`) use `AlarmManager` and
  broadcast receivers. `BootReceiver` and `TimeOrTimezoneChangeReceiver` call
  `AppInitWorkManager.startAlarmsAndReminderInitWorkers()`, which runs the `Restore*Worker`s that
  reschedule them. `ReceiverService` (`AndroidReceiverService`) enables and disables the
  notification-action, boot and time receivers.
- Notifications go through `NotificationHelper<T>` (`app/.../core/data/notification`)
  implementations, one per area (`ScheduleReminderNotificationHelper`,
  `PileReminderNotificationHelper`, `CycleNotificationHelper`, `BackupNotificationHelper`,
  `AppInitNotificationHelper`), each bound with its own `OarQualifier`. Each owns its channel;
  channels belong to the groups in `NotificationHelper.Groups`. Notification, channel and
  worker-progress text is Android string resources in `app/src/main/res/values/strings.xml`
  (`DEV-35`).
- `OarFirebaseMessagingService` receives data pushes; the `refresh_remote_config` topic
  (`PushTopic`) forces a Remote Config refresh.

**ARCH-80** Background work is a WorkManager worker scheduled through a `*WorkManager`
interface, with a unique work name in the existing format. Exact-time user reminders use
`AlarmManager` plus a receiver, and must be rescheduled after a reboot, a time or time-zone
change and a restore, through a `Restore*Worker` started from
`AppInitWorkManager.startAlarmsAndReminderInitWorkers()`.

**ARCH-81** Every new receiver, service or worker is registered where needed (manifest,
`workerModule`) and its class name is treated as permanent from its first release (`DEV-43`).

**ARCH-82** Notifications go through a `NotificationHelper<T>` implementation with its own
channel in an existing group and its own `OarQualifier`. Notification text uses string resources:
Android resources when only the notification reads the text, Compose Resources (read with the
suspend `getString`) when shared code uses the same string (`DEV-35`).

---

## 10. Backup and security

The backup format, `BackupService`, `GDriveApi` and `BackupRepositoryImpl` are in
`shared/commonMain` since Phase 17. The file store, the work scheduling, the Android crypto
managers and the app-lock alarm stay in `app` (section 12).

- Backup: `BackupService` copies the database into `Oar_db.backup` (`BACKUP_FILE_NAME`,
  `DEV-47`), encrypts it with a password-based key and `BackupRepositoryImpl`
  uploads it through `GDriveApi` (Ktor, `settings/data/remote`, with `GoogleAccessTokenPlugin` for
  bearer tokens). New backups use `EncryptionScheme.ARGON2_GCM`; older ones use
  `LEGACY_BCRYPT_PBKDF2_CBC`. Restore runs in `GDriveDataDownloadWorker` and
  `GDriveDataRestoreWorker`, then `AppInitWorkManager` restores reminders and jobs.
- Crypto: interfaces and types in `shared/.../core/domain/crypto/CryptoManager.kt`
  (`PasswordBasedCryptoManager`, `KeystoreCryptoManager`, `EncryptionScheme`,
  `EncryptionResult`); implementations in
  `app/.../core/data/crypto` (`Argon2CryptoManager`, `DefaultCryptoManager`,
  `DefaultKeystoreCryptoManager`), with instrumented tests in `app/src/androidTest`.
- App lock: `settings/domain/appLock` (shared interface and model), `AlarmManagerAppLockScheduler`
  and `AppLockReceiver` in `app`, biometric prompt through `BiometricUtil`; screen security sets
  `FLAG_SECURE` on `OarActivity`.

**ARCH-90** The backup must restore on every released version that reads it, and every released
backup must restore on the new version. Any change to `BackupService`, the crypto managers,
the backup file name or the encryption scheme needs the developer's approval and a test.

---

## 11. Cross-cutting services

- Logging: `logI` / `logD` / `logW` / `logE` (Kermit `Logger`, `shared`). `OarApplication`
  sets the writers: the platform writer (Logcat) in debug and internal builds, and in every build
  `FileLogWriter`, which writes redacted logs (`LogRedactor`) through `LogFileManager`. The user
  can export them from Help (`LogExporter`).
- Crash reporting: `CrashlyticsManager` (`FirebaseCrashlyticsManager` in `app`).
- Remote Config: `RemoteConfigService` returns `RemoteConfig` (`websiteUrl`,
  `privacyPolicyUrl`, `deleteAccountFeatureEnabled`); `FirebaseRemoteConfigService` in `app`.
- Connectivity: `ConnectivityObserver` (`AndroidConnectivityObserver`, `app`).
- Expression evaluation for the amount field: `ExpEvalService` (Keval, `shared`).
- Dates: `DateUtil` (`now()`, `dateNow()`, `timeNow()`, `systemTimeZone()`, parsing, millis
  conversion, `getPartOfDay()`), on kotlinx-datetime and `Clock.System`.
- Currency: `Currency` (`core/domain/model`) holds only an ISO 4217 code;
  `CurrencyInfoProvider` gives symbols, names, fraction digits and the device currency.
- Locale-aware text: `NumberFormatter` (currency, number, percent, parsing typed numbers) and
  `DateFormatter` (`DatePattern`s, month names, short time, date ranges). Their Android
  implementations are `JdkCurrencyInfoProvider`, `JdkNumberFormatter` and `JdkDateFormatter` in
  `shared/androidMain`; the iOS ones are in `shared/iosMain` (section 12).
- Small helpers in `core/domain/util/HelperExt.kt` and `Utils.kt`: `String.Empty`,
  `Double.Zero`, `orZero()`, `orFalse()`, `orTrue()`, `addOrRemove`, `isAnyOf`, `tryOrNull`,
  `asStateFlow`, `rethrowIfCoroutineCancellation`; `combineTuple` in `CombineTuple.kt`.

**ARCH-95** Use these services and helpers instead of writing new ones. Get "now" through
`DateUtil`, log through `LogUtil`, report errors through `CrashlyticsManager`, format through
`NumberFormatter` / `DateFormatter` (`ARCH-53`, `DEV-39`), and get currency data through
`CurrencyInfoProvider`.

---

## 12. Multiplatform rules

What stays in `app`, and why:

| Stays in `app` | Why |
|---|---|
| `OarApplication`, `OarActivity`, `OarDeepLink` | Android entry points; `OarActivity` and `OarApplication` are stored by name |
| Workers, receivers, `OarFirebaseMessagingService` | Android entry points stored by name (`DEV-43`) |
| `*WorkManagerImpl`, `AlarmManager*`, `CycleAlarmManager`, `AndroidReceiverService`, `PendingIntents` | WorkManager and `AlarmManager` are Android-only |
| `NotificationHelper` and every `*NotificationHelper`, `CycleCompletionNotifications` | Android notifications |
| Drive backup: `AndroidBackupFileStore`, `BackupWorkManagerImpl` | App paths from `Context`, and WorkManager (the format, Drive client and repository are in `shared/commonMain` since Phase 17) |
| Android crypto managers (`Argon2CryptoManager`, `DefaultCryptoManager`, `DefaultKeystoreCryptoManager`), Tink serializer and legacy migration | argon2kt, jBCrypt, Android Keystore and Tink are JVM or Android only (iOS has its own in `iosMain`) |
| Firebase on Android: `FirebaseAuthService`, `AccountMapper`, `AndroidCredentialStateCleaner`, Crashlytics, Remote Config, `PushMessagingManager`, `PushMessageMapper` | The Firebase Android SDK (`AuthRepositoryImpl` is in `shared/commonMain` since Phase 17) |
| `CredentialService`, `DefaultCredentialService`, `DefaultAuthorizationService`, `GoogleSignInButton` | Credential Manager and Play Services |
| `*NavEntries`, `OarNavEntries` | Hold `Context`, launchers, permissions and sign-in flows |
| `OnboardingScreen`, `PermissionsPage`, `Permissions`, `MultiplePermissions`, `BiometricUtil`, `ContextExts` | Need common permission and biometric abstractions first (`SignInAndDataRestorePage` moved to `shared/commonMain` in Phase 17, with a slot for the sign-in button) |
| `LogFileManager`, `FileLogWriter`, `AndroidConnectivityObserver`, `BuildUtil`, `JvmExts` | Files, `ConnectivityManager`, `BuildConfig`, JVM APIs |
| DB and DataStore builders | Need `Context` and the Android SQLite driver (the builder config is shared: `configureOarDatabase()`) |

The iOS side of each platform service is in `shared/src/iosMain`, in the same `data` package as its
Android counterpart, and is bound in `sharedIosModule` (`di/SharedIosModule.kt`); `oarIosModules`
lists every module for iOS, as `oarModules` does for Android. Services that are not built for iOS yet
(log export, and the old PBKDF2 backup scheme) have stand-ins there that find nothing or throw
`NotSupportedOnIosException` or `LegacyEncryptionNotSupportedException`. Google sign-in, Firebase
Auth and Drive backup are bound only when the Swift host passes its Google Sign-In bridge to
`initOarKoin(firebase, googleSignIn)`; without it, signed-out and unsupported stand-ins are bound
and the screens hide sign-in and backup. A restore on iOS is staged and applied by `initOarKoin`
before Room opens (`IosStagedRestore`). Work Android does in receivers and
workers runs on iOS when the app starts or comes to the foreground (`IosReminderCatchUp`,
`IosAppInitWorkManager`). The Swift host app reaches `shared` only through `initOarKoin(firebase, googleSignIn)`,
`onOarAppForeground()` and the bridges it implements (`IosFirebase`, `IosGoogleSignIn`). Phases
14, 16 and 17 in `KMP_MIGRATION_PLAN.md` have the details.

**ARCH-100** New code goes in `shared/commonMain` by default. It goes in `app` only when it needs
the Android framework, Play Services, Firebase, WorkManager, `AlarmManager`, notifications, an
`Activity` or `Context`, or a JVM-only library, or when it is an Android entry point. It goes in
`shared/androidMain` only when it implements a shared interface or `expect` with a JVM or Android
API and needs nothing from `app`.

**ARCH-101** A platform service is an interface in `shared/commonMain`: in
`core/domain/service` when more than one feature uses it, otherwise in the feature's `domain`
package. Its implementation goes in a `data` package on the platform side: in
`shared/androidMain/.../core/data/service` (bound in `sharedAndroidModule`) when it only needs JVM
or Android library APIs, or in `app` (bound in the matching `app` module) when it needs `Context`
or anything else only `app` has. Name implementations after what they use: `Jdk*` for JVM APIs,
`Android*` for the Android SDK, `AlarmManager*`, `Firebase*` and so on.

**ARCH-102** Use `expect`/`actual` only where an injected interface does not fit: small
composable or platform functions (`isDynamicColorSupported`, `dynamicColorScheme`,
`StatusBarAppearance`, `is24HourFormat`, `rememberWaveShader`, the preview defaults) and Room's
`OarDatabaseConstructor`. Every `expect` has an `actual` in both `androidMain` and `iosMain`, in
files named `<Name>.android.kt` and `<Name>.ios.kt`. An iOS `actual` gives a safe fallback (the
flat fill instead of the wave shader, no dynamic colour); one that throws is allowed only where
the plan records it as pending.

**ARCH-103** A JVM-only library is never added to `commonMain`. When shared code needs one,
replace it with a common API or a small port of our own (as `combineTuple` replaced
`flow-combinetuple-kt`, and `okio.IOException` replaced `java.io.IOException`), or put it behind a
platform service (`ARCH-101`, as `UnicodeNormalizer` hides `java.text.Normalizer`).

**ARCH-104** Workers, receivers and `OarFirebaseMessagingService` keep their fully qualified
class names forever, even though some sit in `domain` packages in `app`. If they ever move to
`androidMain`, they move with the same package and name. `check_kmp_imports.sh` lists them in
`ANDROID_ENTRY_POINTS`, so its domain check skips them.

**ARCH-105** A class keeps its package when it moves between `app`, `shared/commonMain` and
`shared/androidMain`. Class names, R8 rules, serialized route classes and saved-state types
depend on it.

**ARCH-106** Moving something out of the "stays in `app`" table is a migration step of its own:
it needs a common abstraction, the developer's approval and its own commit or phase. New code
that depends on one of those classes goes in `app` too, or reaches it through an interface.

**ARCH-107** `.github/scripts/check_kmp_imports.sh` is a ratchet against platform APIs. It
counts files that still import `java.time`, `java.util.Currency`, Hilt/Dagger/`javax.inject`,
Timber, Retrofit/OkHttp, Parcelize, `android.*` in `domain` (entry points excepted) or in
ViewModels, `androidx.sqlite.db`, Coil 2 or Lottie, JVM crypto in `domain`, `java.text` /
`java.util.Locale` outside `data`, and `android.*` / `java.*` / `javax.*` in
`shared/src/commonMain`. It scans `app/src/main` (and `shared/src/commonMain` for the last
count) and fails when any count is higher than `.github/kmp-import-baseline.txt`. Every count
there is now 0. Counts may only go down (`DEV-80`).

---

## 13. Known gaps

Risks found in the code when these documents were written (2026-12-15). They describe what the
code does today; none of them is a rule. Fixing one is its own change, with the developer's
approval. When one is fixed, remove it here in the same branch (`DEV-74`).

1. **A missing migration deletes the user's data.** `buildOarDatabase` calls
   `fallbackToDestructiveMigration(dropAllTables = false)`, so a gap in the migration path wipes
   the database instead of crashing. Covered by `DEV-40` and `DEV-41`.
2. **Fixed in Phase 17.** `BackupService.restoreBackupFromCache` now refuses a backup whose
   database version is newer than the app's (`BackupFromNewerAppVersionThrowable`) before it
   writes anything. Kept as a numbered item so later item numbers stay the same.
3. **Fixed in Phase 17.** The restore now reads and writes whole files through okio, with no
   copy loops. Kept as a numbered item so later item numbers stay the same.
4. **Enums read by name can crash.** Room stores enum columns by name (`FundMovement`,
   `ScheduleRepetition`, `PileIcon`, `PileContributionMode`, `ContributionSource`,
   `PileReminderCadence`, `PileReminderBehavior`) and throws on an unknown name. Some `valueOf`
   calls have no fallback: `AppTheme.valueOf` in `PreferencesManagerImpl` (this breaks the whole
   preferences flow), and `BackupInterval.valueOf` in `BackupSettingsRepositoryImpl`,
   `BackupRepositoryImpl` and `BackupWorkManagerImpl`. `CycleStartDayType`, `CycleDurationUnit` and
   `FatalBackupError` are read through `tryOrNull`. Covered by `DEV-46`.
5. **A force unwrap on stored data.** `ScheduleEntity.toActiveSchedule()` in `ScheduleMapper.kt` uses
   `nextPaymentTimestamp!!`, but `next_payment_timestamp` is nullable (a finished schedule has
   none). Its only caller today, the dashboard's upcoming-schedules query, matches rows by the
   month of `next_payment_timestamp`, which leaves out nulls. Any new caller without that filter
   would crash. It and `restoreDirectory.parent!!` in `IosStagedRestore.kt` (`iosMain`) are the
   only `!!`s in the code (`DEV-17`).
6. **A corrupt preferences file is silently replaced.** All three DataStores use
   `ReplaceFileCorruptionHandler { emptyPreferences() }`. For `backup_encryption_preferences` that
   loses the stored backup password hash without telling the user.
7. **The launcher shortcut may not open Add Transaction.** `res/xml/shortcuts.xml` sends
   `android:data="dev.ridill.oar://app/add_edit_transaction"` with `targetPackage="dev.ridill.oar"`,
   but `OarDeepLink.resolve` only reads the `EXTRA_DEEPLINK_TARGET` extra, not the data URI. From the
   code, the shortcut opens the app at its start screen, and the fixed target package does not match
   the `.debug` and `.internal` application IDs. Not checked on a device. Shortcut IDs and URIs are
   protected by `DEV-48`.
8. **CI runs only part of the checks.** On pull requests, `.github/workflows/kmp-guardrails.yml`
   runs `check_kmp_imports.sh`, and `.github/workflows/kmp-ios.yml` runs `:shared:allTests`, the
   release device framework and an unsigned simulator build of `iosApp`. The `app` unit tests
   (`testInternalDebugUnitTest`) and the debug build run only when someone runs them (`DEV-69`).
9. **iOS is not checked on a device.** The host app in `iosApp/` builds and the iOS graph
   resolves (`IosKoinGraphTest`), but the full sign-in and backup flow has not been tried with a
   real Google account on a device. The Keychain, notifications and biometrics are tested only
   through seams, since simulator test binaries have no Keychain or notification permission.
   Without `GoogleService-Info.plist`, which is not in the repo, Firebase uses its stand-ins.
10. **Migration tests run only on Android.** Tests of `shared` classes run on both platforms from
    `shared/src/commonTest` (`DEV-62`), but the Room migration tests stay in `app/src/test`:
    Room's Android test helper reads the schemas from instrumentation assets, which a library's
    host tests lack, and on iOS `room-testing` 2.8.5 needs a newer
    `kotlinx-serialization-json-okio`. See the Phase 15 section of `KMP_MIGRATION_PLAN.md`.
11. **Previews of the moved composables are not checked.** Android Studio previews of composables
    in `shared` have not been tried since Phase 13; `shared` may need `ui-tooling` as a debug
    dependency.
12. **Two Coil versions.** `shared` declares Coil 3.6.3 because Coil 3.7.0's iOS klibs need Kotlin
    2.5; Android resolves 3.7.0 through `app` (`DEV-56`).
13. **Unused strings.** 87 strings in Compose Resources have no code reference. They were moved as
    they were in Phase 12.
14. **Blocking calls.** `OarFirebaseMessagingService` refreshes Remote Config inside
    `runBlocking`, and `LogFileManager.flushBlocking()` uses `runBlocking` from the uncaught
    exception handler. Both run off the main thread today.
15. **Saved `UiText` throws on a missing key.** `UiText` saves a string by its resource key and
    throws `SerializationException` if the key no longer exists when state is restored
    (`DEV-49`).
16. **The privacy policy mentions an SMS feature the code does not have.** `docs/privacy-policy.html`
    (effective 8 July 2026) describes SMS auto-detection and Remote Config patterns for SMS
    parsing. No SMS code exists on this branch. The policy is published from `main`.
17. **Firebase Analytics is linked but its automatic collection is not turned off.** `app` depends on
    `firebase-analytics`; no code logs events, and the manifest sets no flag to disable the SDK's
    automatic collection. The privacy policy says there are no behavioral analytics. Whether these
    match needs checking against what the SDK sends (`DEV-50`).
