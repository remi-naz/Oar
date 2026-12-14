# Oar development standards

The rules for changing Oar. They apply to people and to AI agents alike. Every code change must
follow them. Rules have IDs (`DEV_01`, `DEV_02`, ...) so that reviews, commits and agent reports
can cite them.

Related documents:

- [ARCHITECTURE.md](ARCHITECTURE.md): where code lives and how the layers fit (`ARCH_` IDs).
- [CLAUDE.md](CLAUDE.md): how AI agents work in this repo (`AGENT_` IDs).

How to read this file:

- A line that starts with a rule ID is a rule. "Must" and "never" are hard rules. "Prefer" means
  do this unless there is a clear reason not to, and say what the reason is.
- IDs are never renumbered or reused. A rule that no longer applies is marked *(retired)* and
  kept. New rules take the next free number in this file, wherever they are placed.
- If a rule here conflicts with a direct instruction from the developer, the developer wins for
  that task; the rule itself changes only through `DEV_74`.

---

## 1. Attribution

**DEV_01** Never add attribution for AI agents or tools anywhere in this project: no
`Co-Authored-By` trailers, no "Generated with" lines, no mention of an AI tool in commit
messages, pull request titles or descriptions, issues, review comments, code comments or docs.

---

## 2. Branches, commits and pull requests

**DEV_02** The developer owns branches. Create, switch, rename, rebase or delete a branch only
when the developer asks. Branch names are `<issue number>-<short-slug>` (for example
`173-statistics`) or `<type>/<short-slug>` when there is no issue (for example
`refactor/tags-fuzzy-search`).

**DEV_03** `main` is the stable release line. Work branches start from `main` and their pull
requests target `main`, unless the developer names another base branch.

**DEV_04** Pull requests are opened, merged and closed by the developer only. AI agents never
open, merge, close, approve or comment on pull requests; they hand finished work over as set out
in `AGENT_20`.

**DEV_05** Never push to `main` directly, never force-push a branch someone else is working on,
and never rewrite history that has been pushed unless the developer asks.

**DEV_06** Make staged commits: each commit is one logical step, builds on its own and passes the
unit tests, so it can be reviewed and reverted alone. Do not mix unrelated changes in one
commit.

**DEV_07** Commit messages: a short imperative subject line (about 50 characters, no full stop),
a blank line, then a body wrapped at about 72 characters that says what changed and why. Mention
behaviour changes and stored-data risks in the body. Example subject:
`Move pile reminders to AlarmManager`.

**DEV_08** Pull request titles use a conventional prefix, as in the `main` history:
`feat:`, `fix:`, `refactor:`, `chore:`, `ci:`, `docs:`, `test:`. Pull requests are
squash-merged, so the title becomes the commit on `main`.

**DEV_09** A pull request description has: what changed and why, the files or areas touched,
any behaviour change the user will see, any stored-data risk (section 8), how it was tested
(commands and device checks), and the rule IDs it relies on or changes.

**DEV_10** Never change `versionCode` or `versionName` in `app/build.gradle.kts`. The Version
Bump workflow does that.

---

## 3. Kotlin and code style

**DEV_11** Follow the official Kotlin code style (`kotlin.code.style=official`): four-space
indent, no wildcard imports, one top-level public class per file named after the file (small
related types such as a model and its enum may share a file).

**DEV_12** Prefer immutable data: `val`, `data class`, read-only collections (`List`, `Set`,
`Map`). Use `sealed interface` for closed sets of types such as events and results, and
`enum class` for fixed options.

**DEV_13** Use coroutines and `Flow` for all asynchronous work. No callbacks, `LiveData`, RxJava
or `GlobalScope`. Launch from `viewModelScope` in ViewModels and from the injected
`@ApplicationScope` scope for work that must outlive a screen.

**DEV_14** Do not hard-code dispatchers inside classes. Room and DataStore already switch
threads; for CPU-heavy work inject `@Dispatcher(OarDispatchers.Default)`.

**DEV_15** Prefer plain classes injected through Hilt over Kotlin `object` singletons and global
state. Use an `object` only when a framework requires it (for example a Hilt module) or for a
stateless group of constants, and say why in a comment. `LocaleUtil`, `TextFormat` and
`DateUtil` are existing objects: do not add new objects like them.

**DEV_16** Use the existing helpers instead of writing new ones: `String.Empty`, `Double.Zero`,
`orZero()`, `orFalse()`, `orTrue()`, `addOrRemove()`, `tryOrNull`, `trySuspend`,
`asStateFlow`, `DateUtil.now()` (see `ARCH_95`).

**DEV_17** Do not add `!!`. Handle `null` with `?.`, `?:`, `orZero()` and friends, or an early
return.

**DEV_18** Comments explain *why*, not *what*. Public interfaces and anything surprising get a
KDoc line. Do not leave commented-out code, `TODO`s without an issue number, or debug output.

**DEV_19** Keep functions small and focused. Split long composables into private composables. A
`@Suppress` needs a short comment saying why.

---

## 4. Naming

**DEV_20** Class names by role:

| Role | Name | Package |
|---|---|---|
| Room entity | `<Name>Entity` | `<feature>/data/local/entity` |
| Room query result | `<Name>Relation` | `<feature>/data/local/relation` |
| Room view | `<Name>View` | `<feature>/data/local/views` |
| DAO | `<Name>Dao` | `<feature>/data/local` |
| Paging | `<Name>PageKey`, `<Name>PagedQueryBuilder`, `<Name>PagingSource` | `<feature>/data/local` |
| DTO | `<Name>Dto` | `<feature>/data/remote/dto` |
| Mapper file | `<Feature>Mapper.kt` with `to<Target>()` extensions | `<feature>/data` |
| Repository | `<Name>Repository` / `<Name>RepositoryImpl` | `domain/repository` / `data/repository` |
| Screen files | `<Screen>Screen`, `<Screen>State`, `<Screen>Actions`, `<Screen>ViewModel` | `<feature>/presentation/<screen>` |
| Screen event | `<Screen>Event` (nested in the ViewModel) | same |
| Route | `<Screen>Route`, `<Name>SheetRoute` for sheets | `core/ui/navigation/OarNavKeys.kt` |
| Nav entries | `<Feature>NavEntries.kt` with `<feature>Entries()` | `<feature>/presentation/nav` |
| Hilt module | `<Feature>SingletonModule`, `<Feature>ViewModelModule` | `di` |
| Worker | `<Purpose>Worker` | feature `domain` |
| Receiver | `<Purpose>Receiver` | feature `domain` or `application` |
| Notification helper | `<Area>NotificationHelper` | feature `domain/notification` |

**DEV_21** Functions are `camelCase` verbs. UI action functions start with `on`
(`onSaveClick`, `onTagSelect`). Boolean properties read as a statement (`isExcluded`,
`showFilterOptions`). A DAO or repository function returning a `Flow` ends in `Flow` when a
suspend version with the same name also exists (`getTagsByIdFlow`).

**DEV_22** Constants are `UPPER_SNAKE_CASE` `const val`s. Database tables and columns are
`snake_case`; tables end in `_table`, FTS tables in `_fts` (`ARCH_61`).

**DEV_23** Do not rename existing packages, classes or files as a side effect of other work, even
when a name is wrong or misspelled (for example `settings/domain/modal`,
`settings/domain/repositoty`). Renames are their own change, approved by the developer, and
never touch names the system stores (`DEV_43`).

**DEV_24** Test names describe behaviour as `action_condition_expectedResult` or a plain
camel-case sentence, for example `recommendedAmountClick_replacesTypedAmount`,
`beforeDeadline_isNotPassed`.

---

## 5. Dependency injection

**DEV_25** Provide every new class through Hilt as described in `ARCH_30`-`ARCH_32`. Never
construct repositories, DAOs, managers or services by hand outside a Hilt module or a test.

**DEV_26** Use the right scope: `@Singleton` only for objects that hold shared state or are
expensive to build (database, DataStores, application scope). Everything else is unscoped. Each
screen gets its own `EventBus<<Screen>Event>` from its `ViewModelComponent` module.

**DEV_27** Use the existing qualifiers (`@ApplicationScope`, `@Dispatcher(...)`,
`@AppPreferences`, `@AnimPreferences`, `@BackupEncryptionPreferences`,
`@Argon2PasswordBasedCryptoManager`, `@GoogleApis`, `@BackupFeature`, `@AppInitFeature`)
instead of new ones. A new qualifier is an annotation class in the module
that provides it.

---

## 6. UI (Jetpack Compose)

**DEV_28** Follow the screen structure in `ARCH_18`-`ARCH_25` and the navigation rules in
`ARCH_40`-`ARCH_44`.

**DEV_29** Screen composables are stateless: they take `state`, `actions`, the `TextFieldState`s
and `SnackbarController` they need, navigation lambdas, and `modifier: Modifier = Modifier` as
the last parameter. They never receive a ViewModel, a repository or an `OarNavigator`.

**DEV_30** Reusable composables take `modifier: Modifier = Modifier` as the first optional
parameter and apply it to their root. Hoist state; use `remember` only for UI-only state such as
scroll or animation state.

**DEV_31** Use `OarTheme` colours (`MaterialTheme.colorScheme`), typography, shapes,
`MaterialTheme.spacing` and `MaterialTheme.elevation`. Never hard-code colours or dimensions
that a theme value covers. Use the shared components (`OarScaffold`, `OarModalBottomSheet`,
`ConfirmationDialog`, the typed text components, `ButtonWithLoadingIndicator`, ...) before
writing new ones (`ARCH_51`).

**DEV_32** Every new screen and shared component has a `@PreviewLightDark` preview wrapped in
`OarTheme`. Use `@PreviewScreenSizes` for screens whose layout changes with width.

**DEV_33** Show messages through `SnackbarController` (`rememberSnackbarController`) and
`OarSnackbarHost`. Errors use `UiText` with `isErrorText = true`.

**DEV_34** Accessibility: every icon that carries meaning has a `contentDescription` from a
`cd_` string; decorative icons pass `null`. Touch targets are at least 48 dp.

---

## 7. Strings, resources and formatting

**DEV_35** All user-facing text is a string resource in `app/src/main/res/values/strings.xml`.
Never hard-code user-facing text in Kotlin or XML. The app ships English only
(`localeFilters += "en"`); do not add translations without the developer's approval.

**DEV_36** String keys are `snake_case` and start with the area or purpose, following the
existing prefixes: `action_` (buttons), `cd_` (content descriptions), `destination_` (screen
titles), `error_` (errors), `preference_` (settings), `notification_`, and feature names
(`pile_`, `schedule_`, `statistics_`, `transaction_`, ...). Use `plurals` for counts and
positional placeholders (`%1$s`, `%1$d`).

**DEV_37** Text leaves ViewModels and repositories as `UiText` (`StringResource`,
`PluralResource`, or `DynamicString` for text the user typed). Resolve it in the UI with
`asString()`.

**DEV_38** Icons are vector drawables in `app/src/main/res/drawable`, named `ic_outlined_*` or
`ic_rounded_*` for UI icons (feature sets such as `ic_pile_*` keep their prefix), loaded with
`ImageVector.vectorResource(R.drawable...)`. Custom `ImageVector`s live in
`core/ui/components/icons`. Lottie animations are `res/raw/lottie_*.json`.

**DEV_39** Format money, numbers and percentages with `TextFormat` in the UI layer, using the
currency on the model or `LocalCurrencyPreference`. Format dates in the UI with the `DateUtil`
helpers. Domain models and repositories do not return formatted strings.

---

## 8. Stored data: never break existing installs

Oar holds people's financial records. A change that breaks stored data cannot be undone on their
phones. Any change touching this section is called out in the commit body and the pull request
(`DEV_09`).

**DEV_40** Room schema changes (tables, columns, indices, views, FTS tables): bump `version` in
`OarDatabase`, add an `AutoMigration` (with a spec when a column or table is renamed or deleted)
or a hand-written `Migration` registered in `AppModule`, commit the generated
`app/schemas/.../<version>.json`, and add a migration test that creates the old version with
data, migrates, and checks the data (see `FolderArchiveMigrationTest`,
`TagTrigramMigrationTest`). Never edit an existing schema JSON or an existing migration.

**DEV_41** Never leave a migration path missing. The database builder uses
`fallbackToDestructiveMigration`, so a gap silently deletes the user's data instead of crashing.
A missing migration is a data-loss bug.

**DEV_42** Keep the date convention: `LocalDateTime` columns hold UTC instant strings written by
`DateTimeConverter` and read back in local time; the code works with local `LocalDateTime`.
`LocalDate` columns hold plain dates. Never change `DateTimeConverter`'s output format.

**DEV_43** Never rename or move (package included) a class the system stores by name: every
WorkManager worker, every broadcast receiver, `OarFirebaseMessagingService`, `OarActivity`,
`OarApplication`. WorkManager's database, pending alarms, the manifest, launcher shortcuts and
receiver enabled-state refer to them. New ones are permanent from their first release.

**DEV_44** Never change WorkManager unique work names (`"${packageName}.<NAME>_WORKER"`), the
work IDs derived from them, or tags
(the `WORK_INTERVAL-` prefix), notification channel and group IDs, notification IDs used to
update or cancel notifications, or the FCM topic name (`refresh_remote_config`).

**DEV_45** Never rename DataStore files (`preferences`, `anim_preferences`,
`backup_encryption_preferences`) or existing preference keys, and never reuse a key for another
meaning. To change a key, add a new one and migrate the old value.

**DEV_46** Never rename a constant of an enum that is stored by name in Room or DataStore (for
example `FundMovement`, `AppTheme`), and never change what an existing constant means. Add new
constants instead.

**DEV_47** Keep the backup readable both ways: the file name (`<app_name>_db.backup`), the
encryption schemes (`ARGON2_GCM`, `LEGACY_BCRYPT_PBKDF2_CBC`), key derivation and file layout
must not change. Changes to backup or crypto need the developer's approval and a test that
restores a backup made the old way (`ARCH_90`).

**DEV_48** Keep deep links and shortcuts stable: the `dev.ridill.oar://app/...` URIs, the extras
and targets in `application/OarDeepLink.kt`, and the shortcut IDs in `res/xml/shortcuts.xml`.
Pending notifications, alarms and pinned shortcuts hold them.

**DEV_49** Route classes and saved-state types (`@Serializable` `NavKey`s, `Parcelable` models,
`UiText`, `SavedStateHandle` keys) are restored after process death. Add properties with
defaults; do not rename or remove existing ones.

---

## 9. Privacy and security

**DEV_50** Oar is local-first. Do not add network calls, analytics events, tracking, new
Firebase features or any data leaving the device without the developer's approval.

**DEV_51** Never commit secrets: `app/google-services.json`, `keystore.properties`, `*.jks`,
API keys or tokens. Never print them in logs or messages.

**DEV_52** Never log personal or financial data (amounts, notes, names, emails, tokens,
passwords). `LogRedactor` catches some patterns, not all; do not rely on it.

**DEV_53** Do not change the crypto managers, key derivation, password hashing, app lock,
biometric prompt or screen security without an explicit request from the developer.

**DEV_54** All UI stays inside `OarActivity` so screen security (`FLAG_SECURE`) and app lock
cover it (`ARCH_50`). New manifest permissions need the developer's approval and a rationale
dialog (`PermissionRationaleDialog`).

---

## 10. Dependencies and build

**DEV_55** All libraries, plugins and versions are declared in `gradle/libs.versions.toml`.
Library aliases follow the Maven group and name (`androidx-room-runtime` is used as
`libs.androidx.room.runtime`). Never hard-code a version or coordinate in a build file.

**DEV_56** Ask the developer before adding, removing or replacing a library or Gradle plugin.
Prefer what the app already uses.

**DEV_57** Dependency and toolchain upgrades are their own pull request (`chore:`), not mixed
with feature work, and include a release build check (`DEV_70`).

**DEV_58** Keep R8 rules in `app/proguard-rules.pro` up to date for anything used through
reflection or serialization (DTOs, DataStore protos). A change that can affect R8 needs a
release build check.

---

## 11. Errors and logging

**DEV_59** Log through `logI` / `logD` / `logW` / `logE` from `core/domain/util/LogUtil.kt`.
Never use `println`, `android.util.Log` or Timber directly.

**DEV_60** Expected failures become `Result.Error` with a `UiText` message (`ARCH_13`).
Unexpected failures are logged with `logE` and, where the user cannot act on them, reported
through `CrashlyticsManager`. Never swallow an exception silently.

**DEV_61** Never catch `CancellationException` without rethrowing it; call
`rethrowIfCoroutineCancellation()` in every broad `catch` (`ARCH_14`).

---

## 12. Tests

**DEV_62** Unit tests live in `app/src/test/java/dev/ridill/oar`, in the same package as the code
under test, named `<ClassUnderTest>Test`.

**DEV_63** Use JUnit 4, Truth (`assertThat`), kotlinx-coroutines-test (`runTest`) and Robolectric
(`@RunWith(RobolectricTestRunner::class)`) when Android classes are needed. Use
`MainDispatcherRule` for anything that uses `viewModelScope`.

**DEV_64** No mocking library. Use or extend the fakes in
`app/src/test/java/dev/ridill/oar/fakes` (`FakeRepositories.kt`, `FakePreferences.kt`,
`FakeWorkManagers.kt`, ...). New interfaces get a fake there when tests need one.

**DEV_65** Add tests with the change: unit tests for new logic in `domain/util`, repositories and
ViewModels; a test that fails before the fix for every bug fix; a migration test for every schema
change (`DEV_40`).

**DEV_76** Every behaviour change must add or update the unit tests that cover that behaviour,
so the tests describe what the code does now. A change in domain logic, a repository or a
ViewModel is not done until its tests reflect it. Update an existing test only to match the new,
intended behaviour, and say in the commit body which tests changed and why.

**DEV_66** Date and cycle logic (`CycleDateCalculator`, `ScheduleDateCalculator`, `DateUtil`)
needs cases for month ends, leap days and time-zone or DST changes.

**DEV_67** Never delete, skip (`@Ignore`) or weaken a test to make a change pass. If a test is
wrong, fix it in its own commit and say why.

**DEV_68** Tests are deterministic: no real network, no dependence on the machine's time zone or
clock without setting it, no sleeps.

---

## 13. Verification before handing over

**DEV_69** Before work is called done, both of these must pass:

```bash
./gradlew testInternalDebugUnitTest
./gradlew assembleInternalDebug
```

**DEV_70** For changes to R8 rules, serialization, reflection, dependencies or the build, also
build the release variant (needs the signing setup in `keystore.properties`):

```bash
./gradlew assembleProductionRelease
```

**DEV_71** Check user-facing changes on a device or emulator (`./gradlew installInternalDebug`),
especially the database, backups, notifications, reminders and app lock. Say what was checked
and what was not.

**DEV_72** Report results as they are. A failing test, a build that was not run or a check that
was skipped is stated plainly, never hidden.

---

## 14. These documents

**DEV_73** Every code change follows `CLAUDE.md`, `ARCHITECTURE.md` and this file. If a change
cannot follow a rule, stop and ask the developer first. An approved exception is noted, with the
rule ID, in the commit body and the pull request.

**DEV_74** If a change makes these documents wrong or incomplete (a new pattern, library,
convention, command or stored name), update them in the same branch, in a separate `docs:`
commit. Document changes need the developer's explicit approval before they are committed. New
rules take the next free ID; old IDs are never reused.

**DEV_75** Keep the documents in plain, simple English, describe what is true on `main`, and keep
`CLAUDE.md` short: details belong here or in `ARCHITECTURE.md`.

---

## Recipes

Step-by-step guides for common changes. They are not rules themselves; they point to the rules
that apply.

### Add a screen

1. Add a `@Serializable` route to `core/ui/navigation/OarNavKeys.kt` (`ARCH_43`).
2. Create `<feature>/presentation/<screen>/` with `State`, `Actions`, `ViewModel` (with a nested
   `sealed interface <Screen>Event`) and `Screen` (`ARCH_18`-`ARCH_25`, `DEV_29`).
3. Provide the `EventBus<<Screen>Event>` and any new repository in the feature's
   `ViewModelComponent` module (`ARCH_30`, `DEV_26`).
4. Add an `entry<Route>` in `<feature>/presentation/nav/<Feature>NavEntries.kt` (`ARCH_40`,
   `ARCH_41`). Sheets use `BottomSheetSceneStrategy` metadata.
5. Add strings (`DEV_35`, `DEV_36`), a `@PreviewLightDark` preview (`DEV_32`) and a ViewModel test
   if it has logic (`DEV_65`).

### Add a column or table

1. Change or add the entity and DAO in `<feature>/data/local` (`ARCH_61`-`ARCH_63`).
2. Bump `version` in `OarDatabase`; add an `AutoMigration` (with a spec if needed) or a
   hand-written `Migration` registered in `AppModule` (`DEV_40`, `DEV_41`).
3. Build once so Room writes `app/schemas/.../<new version>.json`, and commit it.
4. Add a migration test in `app/src/test/java/dev/ridill/oar/core/data/db`.
5. Update the mapper, domain model and repository (`ARCH_11`).
6. Remember that a restored older backup goes through the same migrations (`DEV_47`).

### Add a preference

1. Add the property to `OarPreferences` (or the matching model).
2. In `PreferencesManagerImpl`, add a new key to `Keys`, read it with a default, and add
   `suspend fun update<Thing>(...)` to `PreferencesManager` and the implementation (`ARCH_70`,
   `DEV_45`). Store enums by name and date-times as UTC instants.
3. Update the fakes, and `PreferencesManagerResetTest` if reset behaviour changes.

### Add a worker

1. Write a `@HiltWorker` class with an `@AssistedInject` constructor (`ARCH_32`) in the feature's
   `domain` package. Choose its name and package with care: they are permanent (`DEV_43`).
2. Enqueue it through `AppInitWorkManager` or `BackupWorkManager` (or a new `*WorkManager`
   interface) with a unique name `"${packageName}.<NAME>_WORKER"` (`ARCH_80`, `DEV_44`).
3. Add a fake for the work manager interface if tests need it (`DEV_64`).

### Add a reminder or alarm

1. Put the scheduling behind an interface (like `ScheduleReminder`) with an `AlarmManager`
   implementation.
2. Add a receiver and register it in the manifest. Add a `Restore<Name>Worker` and start it
   from `AppInitWorkManager.startAlarmsAndReminderInitWorkers()`, which `BootReceiver` and
   `TimeOrTimezoneChangeReceiver` call, so alarms come back after a reboot, a time change or a
   restore (`ARCH_80`, `ARCH_81`).
3. Post notifications through a `NotificationHelper<T>` with its own channel (`ARCH_82`).

### Add a string

1. Add it to `strings.xml` with the right prefix (`DEV_36`); use `plurals` for counts.
2. Use `stringResource` in composables, or `UiText` from ViewModels and repositories (`DEV_37`).
