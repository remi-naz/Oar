# Oar development standards

The rules for changing Oar on the Kotlin Multiplatform (KMP) integration branch
`323-multiplatform-migration`. They apply to people and to AI agents alike. Every code change must
follow them. Rules have IDs (`DEV-01`, `DEV-02`, ...) so that reviews, commits and agent reports
can cite them.

Related documents:

- [ARCHITECTURE.md](ARCHITECTURE.md): where code lives, which module and source set, and how the
  layers fit (`ARCH-` IDs).
- [CLAUDE.md](CLAUDE.md): how AI agents work in this repo (`AGENT-` IDs).
- [UI_STANDARDS.md](UI_STANDARDS.md): theme, spacing, composable APIs, screens, top app bars,
  previews and accessibility (`UI-` IDs).
- [KMP_MIGRATION_PLAN.md](KMP_MIGRATION_PLAN.md): the migration phases, what each one moved and
  what is still to come.
- [TESTING.md](TESTING.md): test libraries, commands and templates for section 12.
- [RELEASE.md](RELEASE.md): versioning, signing and deployment, behind `DEV-10` and `DEV-70`.
- [PRODUCT.md](PRODUCT.md): what the app does today.
- [adr/](adr/README.md): the decisions behind these rules, and why they were made.

How to read this file:

- An ID is the document's prefix, a hyphen and a number padded to at least two digits (AGENT-03, ARCH-05, DEV-12, ARCH-100).
- A line that starts with a rule ID is a rule. "Must" and "never" are hard rules, and so is a
  rule written as a plain instruction or fact. "Prefer" means do this unless there is a clear
  reason not to, and say what the reason is.
- IDs are never renumbered or reused. A rule that no longer applies is marked *(retired)* and
  kept. New rules take the next free number in this file, wherever they are placed.
- If a rule here conflicts with a direct instruction from the developer, the developer wins for
  that task; the rule itself changes only through `DEV-74`.

---

## 1. Attribution

**DEV-01** Never add attribution for AI agents or tools anywhere in this project: no
`Co-Authored-By` trailers, no "Generated with" lines, no mention of an AI tool in commit
messages, pull request titles or descriptions, issues, review comments, code comments or docs.

---

## 2. Branches, commits and pull requests

**DEV-02** *(retired)* Replaced by `DEV-92` (who creates and changes branches) and `DEV-93`
(branch names): agents may now create their own work branches.

**DEV-92** An AI agent creates its own work branch without asking, from the base in `DEV-03` and
named as `DEV-93` says, unless the developer names a branch to work on; then it works on that
branch. Renaming or deleting a branch, or switching to or rebasing a branch the agent did not
create, needs the developer's ask; the rebase of an agent's own work branch in `DEV-87` is
allowed without asking.

**DEV-93** Branch names are `<issue number>-<short-slug>` (for example `173-statistics`, or
`358-kmp-phase-13-move-viewmodels-and-ui-to-shared` for a migration phase) or
`<type>/<short-slug>` when there is no issue (for example `refactor/tags-fuzzy-search`).

**DEV-03** `main` is the stable release line. `323-multiplatform-migration` is the integration
branch for the KMP migration: migration work branches start from it and their pull requests
target it, not `main`. Other work branches start from `main` and target `main`, unless the
developer names another base branch. The integration branch takes in `main`'s changes only when
the developer asks (by rebase or merge, `DEV-05`).

**DEV-04** Pull requests are opened, merged and closed by the developer only. AI agents never
open, merge, close, approve or comment on pull requests; they hand finished work over as set out
in `AGENT-20`. Agents cannot open pull requests: that would need a `gh` login on the developer's
machine, and the developer raises them. An agent's work ends with a pushed branch and its link
(`DEV-87`).

**DEV-87** After committing, an AI agent always pushes the work branch with
`git push -u origin <branch>`. It does not ask in chat and wait for an answer first: the tool
permission prompt is the only approval needed. Before giving the link, it runs `git fetch origin`
and rebases the work branch onto `origin/<base>`, the branch the pull request targets (`main`
unless the developer names another; `323-multiplatform-migration` for migration work, `DEV-03`).
It resolves conflicts only when the right result is clear, then rebuilds and re-runs the checks
in `DEV-69`; otherwise it runs `git rebase --abort` and reports the conflicting files instead of
the link. If the branch was already pushed, it pushes the rebased branch with
`git push --force-with-lease`. It then gives the developer the GitHub link to create the pull
request, `https://github.com/remi-naz/Oar/compare/<base>...<branch>?expand=1`, so the code can
be found on GitHub. That is the only force-push allowed: only on the agent's own work branch,
only after this rebase, only with `--force-with-lease`. Never use plain `--force`, and never push
`main` (`DEV-05`). Pushing does not change `DEV-04`: agents still never open, merge,
close or comment on pull requests.

**DEV-05** Never push to `main` directly, never force-push a branch someone else is working on,
and never rewrite history that has been pushed unless the developer asks. When the developer
asks for a rewrite of a shared branch (for example rebasing `323-multiplatform-migration` onto
`main`), keep a backup branch of the old tip, push with `--force-with-lease`, and confirm with the
developer right before the push. The one exception is `DEV-87`: an agent may push its own work
branch with `--force-with-lease` after rebasing it onto the target; never plain `--force`.

**DEV-06** Make staged commits: each commit is one logical step, builds on its own and passes the
unit tests and the import check (`DEV-69`), so it can be reviewed and reverted alone. Do not mix
unrelated changes in one commit. A migration phase is one pull request made of staged commits, in
the order its section of `KMP_MIGRATION_PLAN.md` gives, ending with a commit that updates that
section.

**DEV-07** Commit messages: a short imperative subject line (about 50 characters, no full stop),
a blank line, then a body wrapped at about 72 characters that says what changed and why. Mention
behaviour changes and stored-data risks in the body. Example subject:
`Move pile reminders to AlarmManager`.

**DEV-94** Every commit is made with the `git` command line on the developer's machine, using the
developer's own git config: their `user.name`, `user.email` and SSH signing key
(`user.signingkey`, with `gpg.format=ssh` and `commit.gpgsign=true`), so GitHub shows the commit
as Verified. AI agents never set or override any of these (no `-c user.*`, no `--no-gpg-sign`, no
other identity or key), and never write commits with tools that skip git's signing, such as
libraries that write commit objects directly. Before pushing, check that each new commit is
signed: `git cat-file commit <sha>` shows a `BEGIN SSH SIGNATURE` block. If a commit is unsigned,
stop and tell the developer instead of pushing. Why: two commits in #390 were written by such a
tool and showed as Unverified on GitHub.

**DEV-08** Pull request titles use a conventional prefix, as in the `main` history:
`feat:`, `fix:`, `refactor:`, `chore:`, `ci:`, `docs:`, `test:`. Pull requests are
squash-merged, so the title becomes the commit on the target branch.

**DEV-09** A pull request description has: what changed and why, the files or areas touched,
any behaviour change the user will see, any stored-data risk (section 8), how it was tested
(commands and device checks), and the rule IDs it relies on or changes.

**DEV-10** Never change `versionCode` or `versionName` in `app/build.gradle.kts`. The Version
Bump workflow does that.

---

## 3. Kotlin and code style

**DEV-11** Follow the official Kotlin code style (`kotlin.code.style=official`): four-space
indent, no wildcard imports, one top-level public class per file named after the file (small
related types such as a model and its enum may share a file). Files with `actual`s are named
`<Name>.android.kt` and `<Name>.ios.kt` next to the `expect` file's name.

**DEV-12** Prefer immutable data: `val`, `data class`, read-only collections (`List`, `Set`,
`Map`). Use `sealed interface` for closed sets of types such as events and results, and
`enum class` for fixed options.

**DEV-13** Use coroutines and `Flow` for all asynchronous work. No callbacks, `LiveData`, RxJava
or `GlobalScope`. Launch from `viewModelScope` in ViewModels and from the injected application
scope (`OarQualifier.ApplicationScope`) for work that must outlive a screen.

**DEV-88** In repository implementations and the data sources they read, transform a `Flow`
with `mapLatest`, not `map`, so a new upstream value cancels work on a stale one. Keep plain
`map` only on an event stream, where every value must arrive in order, and add a comment saying
why. Add `@OptIn(ExperimentalCoroutinesApi::class)` where the code does not opt in already
(`shared` and `app` opt in for the whole module in their build files). This rule is about
`Flow` only: `List.map`, `PagingData.map` and other collection maps stay as they are.

**DEV-95** Change a `MutableStateFlow` only with `update { }`, or with `getAndUpdate { }` /
`updateAndGet { }` when the old or new value is needed. Never assign to `.value`, not even to
reset it: write `status.update { null }`, not `status.value = null`. `update` is atomic, so two
coroutines changing the same flow cannot overwrite each other's change. Reading `.value` is fine.
This covers every `MutableStateFlow`, test fakes included; Compose `MutableState`
(`mutableStateOf`) is still set with `.value =`.

**DEV-14** Do not hard-code dispatchers inside classes. Room and DataStore already switch
threads; for CPU-heavy work inject the default dispatcher (`OarQualifier.DefaultDispatcher`).

**DEV-15** Prefer plain classes injected through Koin over Kotlin `object` singletons and global
state. Use an `object` only when a framework requires it or for a stateless group of constants
or pure functions, and say why in a comment. Existing objects such as `DateUtil`, `BuildUtil`,
`BiometricUtil` and `OarDeepLink` stay as they are, but do not add new objects like them: a new
service is an interface and a class bound in Koin (as `CurrencyInfoProvider`, `NumberFormatter`
and `DateFormatter` replaced the old `LocaleUtil` and `TextFormat` objects).

**DEV-89** Every class, object, interface, top-level function and top-level property is
`internal` (or `private`) by default. That includes repository implementations, data sources,
providers, mappers, navigation helpers, screens and ViewModels. Keep a declaration public only
when another module uses it (for `shared`, the `app` module and its tests; later, Swift code in
the iOS app), or when the Android manifest or WorkManager names it (`OarApplication`,
`OarActivity`, the broadcast receivers, `OarFirebaseMessagingService`, the workers). Tests in the
same module are not a reason. When a public function or property would expose an internal type,
make it internal too; when only Koin in the same module creates a public class, give it an
`internal constructor`. A public `inline` function that reads an internal declaration needs
`@PublishedApi` on that declaration. Internal is public in bytecode, so visibility never changes
a class name that is stored or named elsewhere (`DEV-43`).

**DEV-16** Use the existing helpers instead of writing new ones: `String.Empty`, `Double.Zero`,
`orZero()`, `orFalse()`, `orTrue()`, `addOrRemove()`, `isAnyOf()`, `tryOrNull`, `trySuspend`,
`asStateFlow`, `combineTuple`, `DateUtil.now()` / `dateNow()` (see `ARCH-95`).

**DEV-17** Do not add `!!`. Handle `null` with `?.`, `?:`, `orZero()` and friends, or an early
return.

**DEV-18** Comments explain *why*, not *what*. Public interfaces and anything surprising get a
KDoc line. Do not leave commented-out code, `TODO`s without an issue number, or debug output.

**DEV-19** *(retired)* Replaced by `DEV-90` and `DEV-91`: "small and focused" could not be
checked from a diff.

**DEV-90** Prefer functions that do one job. Split a long composable into private composables
(`UI-13`).

**DEV-91** A `@Suppress` has a short comment saying why.

---

## 4. Naming

**DEV-20** Class names by role:

| Role | Name | Module and package |
|---|---|---|
| Room entity | `<Name>Entity` | `shared/commonMain`, `<feature>/data/local/entity` |
| Room query result | `<Name>Relation` | `shared/commonMain`, `<feature>/data/local/relation` |
| Room view | `<Name>View` | `shared/commonMain`, `<feature>/data/local/view(s)` |
| DAO | `<Name>Dao` | `shared/commonMain`, `<feature>/data/local` |
| Paging | `<Name>PageKey`, `<Name>PagedQueryBuilder`, `<Name>PagingSource` | `shared/commonMain`, `<feature>/data/local` |
| DTO | `<Name>Dto` | `app`, `<feature>/data/remote/dto` |
| Mapper file | `<Feature>Mapper.kt` with `to<Target>()` extensions | `<feature>/data`, next to what it maps |
| Repository | `<Name>Repository` / `<Name>RepositoryImpl` | `domain/repository` / `data/repository` (`ARCH-10`) |
| Platform service | interface `<Name>` (`NumberFormatter`); implementation `Jdk<Name>`, `Android<Name>`, `AlarmManager<Name>`, `Firebase<Name>` ... | interface in `shared/commonMain` `domain`; implementation per `ARCH-101` |
| `expect`/`actual` file | `<Name>.kt`, `<Name>.android.kt`, `<Name>.ios.kt` | `commonMain`, `androidMain`, `iosMain` |
| Screen files | `<Screen>Screen`, `<Screen>State`, `<Screen>Actions`, `<Screen>ViewModel` | `shared/commonMain`, `<feature>/presentation/<screen>` |
| Screen event | `<Screen>Event` (nested in the ViewModel) | same |
| Route | `<Screen>Route`, `<Name>SheetRoute` for sheets | `shared/commonMain`, `core/ui/navigation/OarNavKeys.kt` |
| Nav result | `<Name>Result` | `shared/commonMain`, `core/ui/navigation/OarNavResults.kt` |
| Nav entries | `<Feature>NavEntries.kt` with `<feature>Entries()` | `app`, `<feature>/presentation/nav` |
| Resource mapping | `<Feature>Resources.kt` with `labelRes` / `iconRes` extensions | `shared/commonMain`, `core/ui/resources` |
| Koin module | `val <name>Module` (`sharedDataModule`, `settingsModule`) | `di` in its module |
| Koin qualifier | `OarQualifier.<Name>` constant | `shared/commonMain`, `di/OarQualifier.kt` |
| Worker | `<Purpose>Worker` | `app`; existing ones in feature `domain`, new ones per `DEV-81` |
| Receiver | `<Purpose>Receiver` | `app`; existing ones in feature `domain` or `application`, new ones per `DEV-81` |
| Notification helper | `<Area>NotificationHelper` | `app`, feature `data/notification` |

**DEV-21** Functions are `camelCase` verbs. UI action functions start with `on`
(`onSaveClick`, `onTagSelect`). Boolean properties read as a statement (`isExcluded`,
`showFilterOptions`). A DAO or repository function returning a `Flow` ends in `Flow` when a
suspend version with the same name also exists (`getTagsByIdFlow`).

**DEV-22** Constants are `UPPER_SNAKE_CASE` `const val`s. Database tables and columns are
`snake_case`; tables end in `_table`, FTS tables in `_fts` (`ARCH-61`).

**DEV-23** Do not rename existing packages, classes or files as a side effect of other work, even
when a name is wrong or misspelled (for example `settings/domain/modal`,
`settings/domain/repositoty`). Renames are their own change, approved by the developer, and
never touch names the system stores (`DEV-43`). Moving a file between modules or source sets
keeps its package and name (`ARCH-105`).

**DEV-24** Test names describe behaviour as `action_condition_expectedResult` or a plain
camel-case sentence, for example `recommendedAmountClick_replacesTypedAmount`,
`beforeDeadline_isNotPassed`.

---

## 5. Dependency injection

**DEV-25** Provide every new class through Koin as described in `ARCH-30` to `ARCH-36`. Never
construct repositories, DAOs, managers or services by hand outside a Koin module or a test.

**DEV-26** Use the Koin scopes that `ARCH-34` sets out: `single` only for shared state or
expensive objects, `factory` for everything else, `viewModelOf` for ViewModels. Each screen gets
its own `EventBus<<Screen>Event>` from the generic factory in `sharedModule` (`ARCH-31`).

**DEV-27** Use the existing `OarQualifier` constants (`ApplicationScope`, `DefaultDispatcher`,
`AppPreferences`, `AnimPreferences`, `BackupEncryptionPreferences`, `Argon2CryptoManager`,
`GoogleApis`, `BackupNotifications`, `AppInitNotifications`, `BudgetCycleNotifications`,
`PileReminderNotifications`, `ScheduleReminderNotifications`) instead of new ones. A new
qualifier is a new constant in `OarQualifier`, not a string or a `named(...)` qualifier
(`ARCH-35`).

---

## 6. UI (Compose Multiplatform)

The UI rules (theme and spacing, composable APIs, screens, top app bars, previews and
accessibility) are in [UI_STANDARDS.md](UI_STANDARDS.md) (`UI-` IDs).

**DEV-28** Follow the screen structure in `ARCH-18` to `ARCH-26` and the navigation rules in
`ARCH-40` to `ARCH-45`.

**DEV-29** *(moved)* Now `UI-12`.

**DEV-30** *(moved)* Now `UI-05` and `UI-08`.

**DEV-31** *(moved)* Now `UI-01` to `UI-04`.

**DEV-32** *(moved)* Now `UI-18`.

**DEV-33** *(moved)* Now `UI-14`.

**DEV-34** *(moved)* Now `UI-19`.

---

## 7. Strings, resources and formatting

**DEV-35** All user-facing text is a string resource. Never hard-code user-facing text in Kotlin
or XML. Where a string lives:

- Default: Compose Resources, `shared/src/commonMain/composeResources/values/strings.xml`, read
  with `stringResource(Res.string.…)` / `pluralStringResource(Res.plurals.…)` in composables,
  the suspend `getString(Res.string.…)` / `getPluralString` outside composition, and `UiText`
  from ViewModels and repositories.
- Android resources, `app/src/main/res/values/strings.xml`, only for text that only Android
  platform code reads: the manifest and XML (`app_name`, the shortcut label), the biometric
  prompt, notification channel and group names, notification texts and worker-only progress
  titles and messages. If shared code also needs one of these, move it to Compose Resources and
  have the platform code read it with `getString`.

The app ships English only (`localeFilters += "en"`); do not add translations without the
developer's approval.

**DEV-36** String keys are `snake_case` and start with the area or purpose, following the
existing prefixes: `action_` (buttons), `cd_` (content descriptions), `destination_` (screen
titles), `error_` (errors), `preference_` (settings), `notification_`, and feature names
(`pile_`, `schedule_`, `statistics_`, `transaction_`, ...). Use `plurals` for counts and
positional placeholders (`%1$s`, `%1$d`).

**DEV-37** Text leaves ViewModels and repositories as `UiText`: `UiText.StringResource(Res.string.…,
args = …)`, `UiText.PluralResource(Res.plurals.…, count, …)`, or `UiText.DynamicString` for text
the user typed. Arguments are strings. Resolve it in the UI with `asString()` in composition or
the suspend `getString()` in effects and the snackbar controller (`core/ui/util/UiTextResolver.kt`).

**DEV-38** Icons are vector drawables in `shared/src/commonMain/composeResources/drawable`, named
`ic_outlined_*` or `ic_rounded_*` for UI icons (feature sets such as `ic_pile_*` keep their
prefix), loaded with `vectorResource(Res.drawable.…)`, or `painterResource(Res.drawable.…)` where
a `Painter` is needed (the bitmap `ic_google`). Do not add `material-icons-extended` or hand-written `ImageVector`s; vendor the
drawable instead. Lottie animations are JSON files in `composeResources/files`, listed in the
`LottieFile` enum and loaded through the `core/ui/components` Lottie wrappers. Fonts are in
`composeResources/font`. Only the launcher icon, `ic_notification` and the shortcut icon
(`ic_rounded_add` copy) stay in `app/src/main/res`.

**DEV-39** Format money, numbers, percentages and dates in the UI layer: in composables through
`formatCurrency`, `formatNumber`, `formatPercent`, `LocalDate.format(pattern)`,
`LocalDateTime.format(pattern)` and `formatDateRange`, which read `LocalNumberFormatter` and
`LocalDateFormatter` (`ARCH-53`), with the currency on the model or `LocalCurrencyPreference`.
Code outside composition that must format or parse (UI models built in a repository, parsing a
typed amount, search over formatted dates) injects `NumberFormatter`, `DateFormatter` or
`CurrencyInfoProvider` through Koin. Never use `java.text`, `java.util.Locale`, `String.format`
or a `Jdk*` class directly. Domain models do not return formatted strings.

**DEV-77** Compose Resources strings only understand positional placeholders and do not
unescape `\'` or `\"`: write `%1$s`, `%2$d` and plain quotes. `%d` arguments are formatted with
`toString()`, so they always use Latin digits. Keep a string on one line; Compose Resources does
not collapse line breaks the way Android did.

---

## 8. Stored data: never break existing installs

Oar holds people's financial records. A change that breaks stored data cannot be undone on their
phones. Any change touching this section is called out in the commit body and the pull request
(`DEV-09`).

**DEV-40** Room schema changes (tables, columns, indices, views, FTS tables): bump `version` in
`OarDatabase` (`shared/commonMain`), add an `AutoMigration` (with a spec when a column or table
is renamed or deleted) or a hand-written `Migration` on `SQLiteConnection` in `OarDatabase.kt`
registered with `.addMigrations(...)` in `buildOarDatabase` (`app/di/AppModule.kt`), commit the
generated `shared/schemas/dev.ridill.oar.core.data.db.OarDatabase/<version>.json`, and add a
migration test in `shared/src/commonTest/kotlin/dev/ridill/oar/core/data/db` that creates the old
version with data, migrates, and checks the data (see `FolderArchiveMigrationTest`,
`TagTrigramMigrationTest`; build the helper with `driverMigrationTestHelper` from
`DbTestSupport.kt`). A provided spec (`@ProvidedAutoMigrationSpec`) is also added to the builder
and to `DbTestSupport.kt`, and a hand-written `Migration` is also added to `AllMigrationsTest`. Never edit
an existing schema JSON or an existing migration, and never move the schemas folder again.

**DEV-41** Never leave a migration path missing. The database builder uses
`fallbackToDestructiveMigration`, so a gap silently deletes the user's data instead of crashing.
A missing migration is a data-loss bug.

**DEV-42** Keep the date convention: `LocalDateTime` (kotlinx) columns hold UTC instant strings
written by `DateTimeConverter` and read back in local time; the domain and UI work with local
`LocalDateTime`. `LocalDate` columns hold plain dates. Never change `DateTimeConverter`'s output
format.

**DEV-43** Never rename or move (package included) a class the system stores by name: every
WorkManager worker, every broadcast receiver, `OarFirebaseMessagingService`, `OarActivity`,
`OarApplication`. WorkManager's database, pending alarms, the manifest, launcher shortcuts and
receiver enabled-state refer to them. New ones are permanent from their first release. Moving one
between modules or source sets is allowed only with its package and name unchanged
(`ARCH-104`).

**DEV-44** Never change WorkManager unique work names (`"${packageName}.<NAME>_WORKER"`), the
work IDs derived from them, or tags
(the `WORK_INTERVAL-` prefix), worker input and output data keys (`BackupWorkManager.KEY_*`),
notification channel and group IDs, notification IDs used to update or cancel notifications, or
the FCM topic name (`refresh_remote_config`).

**DEV-45** Never rename DataStore files (`preferences`, `anim_preferences`,
`backup_encryption_preferences`, the managers' `NAME` constants) or existing preference keys,
and never reuse a key for another meaning. To change a key, add a new one and migrate the old
value.

**DEV-46** Never rename a constant of an enum that is stored by name in Room or DataStore (for
example `FundMovement`, `AppTheme`, `PileIcon`), and never change what an existing constant
means. Add new constants instead.

**DEV-47** Keep the backup readable both ways: the file name (`Oar_db.backup`, `BACKUP_FILE_NAME` in
`settings/data/backup/BackupFileFormat.kt`), the encryption schemes (`ARGON2_GCM`,
`LEGACY_BCRYPT_PBKDF2_CBC`), key derivation and file layout must not change. Changes to backup or
crypto need the developer's approval and a test that restores a backup made the old way
(`ARCH-90`).

**DEV-48** Keep deep links and shortcuts stable: the `dev.ridill.oar://app/...` URIs, the extras
and targets in `application/OarDeepLink.kt`, and the shortcut IDs in `res/xml/shortcuts.xml`.
Pending notifications, alarms and pinned shortcuts hold them.

**DEV-49** Route classes and saved-state types (`@Serializable` `NavKey`s, `@Serializable` models
kept with `saved(...)`, `UiText`, `SavedStateHandle` keys) are restored after process death. Add
properties with defaults; do not rename or remove existing ones. `UiText` saves a string by its
resource key and throws if the key is gone, so renaming or deleting a string key that a `UiText`
can hold is a saved-state change too.

**DEV-82** Text the app writes into stored data must keep producing the same output. Today that
is `pile_tx_linked_tx_note` (saved as a transaction note), pinned by `PileLinkedNoteTextTest` and
`PileFundMovementRepositoryImplTest`. Any new localized string written to the database or
DataStore needs the same kind of test.

**DEV-83** Never change the names that unlock stored secrets: the Tink keyset name
(`oar_backup_encryption_keyset`), its preferences file (`oar_backup_encryption_keyset_prefs`), the
master key URI (`android-keystore://oar_backup_encryption_master_key`) and the associated data in
`BackupEncryptionSerializer.kt`, and the legacy Keystore alias (`oar_backup_encryption_key`) and
legacy store file (`security_preferences`) that `LegacyBackupEncryptionPreferencesMigration`
still reads. A changed name makes the existing encrypted store unreadable, and the corruption
handler then replaces it with an empty one (`ARCHITECTURE.md` section 13).

**DEV-84** Never rename or reuse the keys and values stored as text in Room: the `ConfigKey`
constants in `config_table` (`BACKUP_INTERVAL`, `CYCLE_BUDGET_AMOUNT`, `CYCLE_CURRENCY_CODE`,
`CYCLE_START_DAY_TYPE`, `CYCLE_START_DAY_OF_MONTH`, `CYCLE_DURATION`, `CYCLE_DURATION_UNIT`,
`ACTIVE_CYCLE_ID`), the enum names stored as their values (`BackupInterval`,
`CycleStartDayType`, `CycleDurationUnit`), and the `StatisticsCard` names stored in
`statistics_card_table.card_id`. Rules of `DEV-46` apply to all of them.

**DEV-85** Keep the Drive backup metadata stable: backups live in the Drive `appDataFolder`
space; restoring a backup made by an older version reads the file's `appProperties` keys
(`hashSalt`, `backupTimestamp`, `encryptionScheme`, in `GDriveApi`) and the `EncryptionScheme`
constant name stored under `encryptionScheme` (`DEV-47`). The associated data of the Tink store
is the `backup_encryption_preferences` file name, so that name is covered by `DEV-45` and
`DEV-83` both.

---

## 9. Privacy and security

**DEV-50** Oar is local-first. Do not add network calls, analytics events, tracking, new
Firebase features or any data leaving the device without the developer's approval.

**DEV-51** Never commit secrets: `app/google-services.json`, `keystore.properties`, `*.jks`,
API keys or tokens. Never print them in logs or messages.

**DEV-52** Never log personal or financial data (amounts, notes, names, emails, tokens,
passwords). `LogRedactor` catches some patterns, not all; do not rely on it.

**DEV-53** Do not change the crypto managers, key derivation, password hashing, app lock,
biometric prompt or screen security without an explicit request from the developer.

**DEV-54** All UI stays inside `OarActivity` so screen security (`FLAG_SECURE`) and app lock
cover it (`ARCH-50`). New manifest permissions need the developer's approval and a rationale
dialog (`PermissionRationaleDialog`).

---

## 10. Dependencies and build

**DEV-55** All libraries, plugins and versions are declared in `gradle/libs.versions.toml`.
Library aliases follow the Maven group and name (`androidx-room-runtime` is used as
`libs.androidx.room.runtime`). Never hard-code a version or coordinate in a build file. Shared
dependencies go in the right source set of `shared/build.gradle.kts` (`commonMain`,
`androidMain`, `commonTest`, `androidHostTest`); `api` only when a public shared type exposes the
library's types (today only `components-resources`, because `UiText` holds `StringResource`).

**DEV-56** Ask the developer before adding, removing or replacing a library or Gradle plugin.
Prefer what the app already uses. Before proposing a library for `commonMain`, check that it
resolves for `android`, `iosArm64` and `iosSimulatorArm64`, and that its iOS klibs were built
with a Kotlin version this build can read (Coil is pinned to 3.6.3 in `shared` for that reason
until Kotlin 2.5).

**DEV-57** Dependency and toolchain upgrades are their own pull request (`chore:`), not mixed
with feature work, and include a release build check (`DEV-70`) and the iOS compile check
(`DEV-69`).

**DEV-58** Keep R8 rules in `app/proguard-rules.pro` up to date for anything used through
reflection or serialization (DTOs, DataStore protos), including classes in `shared`: `app` is
the only module R8 runs on. A change that can affect R8 needs a release build check.

**DEV-78** Code in `shared/src/commonMain` never imports `android.*`, `java.*` or `javax.*`, and
never uses a JVM-only API through a fully qualified name. The iOS compile and
`check_kmp_imports.sh` both catch this; fix the code, never the check (`ARCH-103`).

**DEV-79** Keep `:shared` compiling for all three targets. Run the iOS compile tasks
(`DEV-69`) after any change in `shared`, not only the Android build.

**DEV-80** Never raise a count in `.github/kmp-import-baseline.txt`, and never add a file to
`ANDROID_ENTRY_POINTS` or otherwise loosen `check_kmp_imports.sh` to get a change through. When a
change lowers a count, run `.github/scripts/check_kmp_imports.sh --update` and commit the lower
baseline in the same commit. Every count is 0 today.

**DEV-81** New Android entry points (workers, receivers, services) go in `app`, in the feature's
`data` package (for example `settings/data/backup`), not in `domain`, so the domain import check
stays at 0. Their package and name are permanent from the first release (`DEV-43`).

---

## 11. Errors and logging

**DEV-59** Log through `logI` / `logD` / `logW` / `logE` from `core/domain/util/LogUtil.kt`.
Never use `println`, `android.util.Log`, `NSLog` or Kermit's `Logger` directly.

**DEV-60** Expected failures become `Result.Error` with a `UiText` message (`ARCH-13`).
Unexpected failures are logged with `logE` and, where the user cannot act on them, reported
through `CrashlyticsManager`. Never swallow an exception silently.

**DEV-61** Never catch `CancellationException` without rethrowing it; call
`rethrowIfCoroutineCancellation()` in every broad `catch` (`ARCH-14`).

---

## 12. Tests

**DEV-62** Unit tests live in the same package as the code under test, named
`<ClassUnderTest>Test`. Tests of classes in `shared` go in `shared/src/commonTest/kotlin`, so they
run on the Android host and the iOS simulator. A test of a platform-only class goes in
`shared/src/androidHostTest/kotlin` or `shared/src/iosTest/kotlin` (such as
`JdkCurrencyInfoProviderTest`). The Room migration tests are tests of `shared` and go in
`commonTest` too. Tests of `app` code, `KoinGraphTest` and `OarDatabaseOpenTest` live in
`app/src/test/java/dev/ridill/oar`. Instrumented tests that need a
real device (the crypto managers) live in `app/src/androidTest`.

**DEV-63** In `shared/src/commonTest`, use `kotlin.test` (`@Test`, `@BeforeTest`, `@AfterTest`)
with the helpers in `dev.ridill.oar.util`: `assertThat` from `Assertions.kt` (a subset of Truth's
API), `TestMainDispatcher` for anything that uses `viewModelScope`, `TestTimeZone` when a test
depends on the time zone, and the `PlatformTest` base class when a test needs a `Context` on
Android (Room's builder, Compose Resources lookups). Use `inMemoryOarDatabase()` from
`DbTestSupport.kt`, on `BundledSQLiteDriver`, for databases (migration tests use
`driverMigrationTestHelper`, on the driver the app uses on each platform), and `PlatformFormatting` for the
formatting services. In `app/src/test`, use JUnit 4, Truth, kotlinx-coroutines-test and
Robolectric (`@RunWith(RobolectricTestRunner::class)`) when Android classes are needed.

**DEV-64** No mocking library. Use or extend the fakes in
`shared/src/commonTest/kotlin/dev/ridill/oar/fakes` (`FakeRepositories.kt`, `FakePreferences.kt`,
`FakeWorkManagers.kt`, `FakeReminders.kt`). New interfaces get a fake there when tests need one.
`FakeRemoteConfigService.kt` stays in `app/src/test/java/dev/ridill/oar/fakes` for
`KoinGraphTest`. Platform bindings that cannot run under Robolectric get a fake in
`KoinGraphTest`'s `platformFakes`.

**DEV-65** Add tests with the change: unit tests for new logic in `domain/util`, repositories and
ViewModels; a test that fails before the fix for every bug fix; a migration test for every schema
change (`DEV-40`); a `SavedStateSerializationTest` case for every new saved-state type
(`ARCH-22`); a `KoinGraphTest` `routes` entry for every new ViewModel with a route (`ARCH-36`).

**DEV-76** Every behaviour change must add or update the unit tests that cover that behaviour,
so the tests describe what the code does now. A change in domain logic, a repository or a
ViewModel is not done until its tests reflect it. Update an existing test only to match the new,
intended behaviour, and say in the commit body which tests changed and why.

**DEV-66** Date and cycle logic (`CycleDateCalculator`, `ScheduleDateCalculator`, `DateUtil`,
`DateTimeConverter`) needs cases for month ends, leap days and time-zone or DST changes.

**DEV-67** Never delete, skip (`@Ignore`) or weaken a test to make a change pass. If a test is
wrong, fix it in its own commit and say why.

**DEV-68** Tests are deterministic: no real network (use Ktor's `MockEngine`, as `GDriveApiTest`
does), no dependence on the machine's time zone or clock without setting it, no sleeps, and no
races with background writers (wait for the work, as `FileLogWriterTest` does).

---

## 13. Verification before handing over

**DEV-69** Before work is called done, all of these must pass:

```bash
./gradlew testInternalDebugUnitTest      # app unit tests, KoinGraphTest, OarDatabaseOpenTest
./gradlew :shared:allTests                # shared host and iOS simulator tests, Room migration tests
./gradlew :shared:compileKotlinIosArm64 :shared:compileKotlinIosSimulatorArm64
./gradlew assembleInternalDebug
.github/scripts/check_kmp_imports.sh
```

**DEV-70** For changes to R8 rules, serialization, reflection, dependencies or the build, also
build the release variant (needs the signing setup in `keystore.properties`):

```bash
./gradlew assembleProductionRelease
```

**DEV-71** Check user-facing changes on a device or emulator (`./gradlew installInternalDebug`),
especially the database, backups, notifications, reminders and app lock, and anything loaded
through Compose Resources (strings, icons, the font, Lottie). Say what was checked and what was
not.

**DEV-72** Report results as they are. A failing test, a build that was not run or a check that
was skipped is stated plainly, never hidden.

---

## 14. These documents

**DEV-73** Every code change follows `CLAUDE.md`, `ARCHITECTURE.md`, `UI_STANDARDS.md` and this
file. If a change
cannot follow a rule, stop and ask the developer first. An approved exception is noted, with the
rule ID, in the commit body and the pull request.

**DEV-74** If a change makes these documents wrong or incomplete (a new pattern, library,
convention, command, stored name, or something moving between `app` and `shared`), update them in
the same branch, in a separate `docs:` commit. Document changes need the developer's explicit
approval before they are committed. New rules take the next free ID; old IDs are never reused.
A migration phase also updates its section of `KMP_MIGRATION_PLAN.md`.

**DEV-75** Keep the documents in plain, simple English, describe what is true on the branch they
live on (on `323-multiplatform-migration`, the KMP code; on `main`, the stable release), and keep
`CLAUDE.md` short: details belong here or in `ARCHITECTURE.md`.

**DEV-86** A new architecture decision (stack, modules, DI, navigation, storage, the time or
money model, release and signing, privacy) is recorded in `adr/` as a new numbered record in the
format of `adr/README.md`, in the same branch as the change. A record is never rewritten: a
changed decision gets a new record, and the old one is marked superseded. `TESTING.md`,
`RELEASE.md` and `PRODUCT.md` are kept true in the same way as the rule documents (`DEV-74`).

---

## Recipes

Step-by-step guides for common changes. They are not rules themselves; they point to the rules
that apply.

### Add a screen

1. Add a `@Serializable` route to `shared/.../core/ui/navigation/OarNavKeys.kt` (`ARCH-43`).
2. Create `shared/src/commonMain/.../<feature>/presentation/<screen>/` with `State`, `Actions`,
   `ViewModel` (constructor injection, the route as a parameter if it has arguments, a nested
   `sealed interface <Screen>Event`) and `Screen` (`ARCH-18` to `ARCH-25`, `UI-12`).
3. Register the ViewModel with `viewModelOf(::…)` in `sharedViewModelModule`, and bind any new
   repository in `sharedDataModule` (`ARCH-30`, `DEV-26`). If the ViewModel takes a route, add it
   to the `routes` map in `KoinGraphTest` (`ARCH-36`).
4. Add an `entry<Route>` in `app/.../<feature>/presentation/nav/<Feature>NavEntries.kt` with
   `koinViewModel()` (`ARCH-40`, `ARCH-41`). Sheets use `BottomSheetSceneStrategy` metadata.
   Turn any launcher, permission or `Context` need into plain values for the screen (`ARCH-45`).
5. Add strings to Compose Resources (`DEV-35`, `DEV-36`), a `@PreviewLightDark` preview
   (`UI-18`) and a ViewModel test in `shared/src/commonTest` if it has logic (`DEV-62`, `DEV-65`).
6. Run the checks in `DEV-69`, including the iOS compile.

### Add a column or table

1. Change or add the entity and DAO in `shared/.../<feature>/data/local` (`ARCH-61` to `ARCH-63`).
2. Bump `version` in `OarDatabase`; add an `AutoMigration` (with a spec if needed) or a
   hand-written `Migration` on `SQLiteConnection`, registered in `buildOarDatabase` in
   `AppModule` (`DEV-40`, `DEV-41`).
3. Build once so Room writes `shared/schemas/.../<new version>.json`, and commit it.
4. Add a migration test in `shared/src/commonTest/kotlin/dev/ridill/oar/core/data/db`, using
   `driverMigrationTestHelper` from `DbTestSupport.kt`; add a hand-written `Migration` to
   `AllMigrationsTest` too.
5. Update the mapper, domain model and repository (`ARCH-11`).
6. Remember that a restored older backup goes through the same migrations (`DEV-47`).

### Add a preference

1. Add the property to `OarPreferences` (or the matching model) in `shared/.../core/domain/model`.
2. In `PreferencesManagerImpl` (`shared/.../core/data/preferences`), add a new key to `Keys`, read
   it with a default, and add `suspend fun update<Thing>(...)` to `PreferencesManager` and the
   implementation (`ARCH-70`, `DEV-45`). Store enums by name and date-times as UTC instants.
3. Update the fakes, and `PreferencesManagerResetTest` if reset behaviour changes.

### Add a worker

1. Write a `CoroutineWorker` in `app`, in the feature's `data` package (`DEV-81`), with a
   constructor taking the `Context`, the `WorkerParameters` and its dependencies (`ARCH-32`).
   Choose its name and package with care: they are permanent (`DEV-43`).
2. Register it in `workerModule` with `worker { (params: WorkerParameters) -> … }`.
   `KoinGraphTest` checks it is registered and can be built.
3. Enqueue it through `AppInitWorkManager` or `BackupWorkManager` (or a new `*WorkManager`
   interface in `shared` with its implementation in `app`) with a unique name
   `"${packageName}.<NAME>_WORKER"` (`ARCH-80`, `DEV-44`). Report progress to shared code as a
   domain status type, not `WorkInfo`.
4. Add a fake for the work manager interface if tests need it (`DEV-64`).

### Add a reminder or alarm

1. Put the scheduling behind an interface in the feature's `domain` package in `shared` (like
   `ScheduleReminder`), with an `AlarmManager<Name>` implementation in `app` bound in the
   feature's `app` module.
2. Add a receiver in `app` (`DEV-81`) and register it in the manifest. Add a
   `Restore<Name>Worker` and start it from `AppInitWorkManager.startAlarmsAndReminderInitWorkers()`,
   which `BootReceiver` and `TimeOrTimezoneChangeReceiver` call, so alarms come back after a
   reboot, a time change or a restore (`ARCH-80`, `ARCH-81`).
3. Post notifications through a `NotificationHelper<T>` with its own channel and `OarQualifier`
   (`ARCH-82`).

### Add a string

1. Add it to `shared/src/commonMain/composeResources/values/strings.xml` with the right prefix
   (`DEV-36`), positional placeholders and plain quotes (`DEV-77`); use `plurals` for counts. Use
   `app/src/main/res/values/strings.xml` only for text that only Android platform code reads
   (`DEV-35`).
2. Use `stringResource(Res.string.…)` in composables, `UiText` from ViewModels and repositories
   (`DEV-37`), or the suspend `getString` in platform code.

### Add an icon or animation

1. Put the vector drawable in `shared/src/commonMain/composeResources/drawable` with the right
   prefix, or the Lottie JSON in `composeResources/files` with a new `LottieFile` constant
   (`DEV-38`).
2. Load it with `vectorResource(Res.drawable.…)` or the Lottie wrappers. Map enums to it in
   `core/ui/resources` (`ARCH-52`).

### Add a platform service

1. Define the interface in `shared/commonMain`: `core/domain/service` if more than one feature
   uses it, otherwise the feature's `domain` package (`ARCH-101`).
2. Implement it in `shared/androidMain/.../core/data/service` if it needs only JVM or Android
   library APIs (bind it in `sharedAndroidModule`), or in `app` if it needs `Context` or anything
   only `app` has (bind it in the matching `app` module).
3. If composables need it, add a CompositionLocal with a preview default and provide it in
   `OarActivity` (`ARCH-53`).
4. Add a fake for tests (`DEV-64`) and run the checks in `DEV-69`.

### Add an `expect`/`actual`

1. Only when an injected interface does not fit (`ARCH-102`). Declare the `expect` in
   `commonMain` in `<Name>.kt`.
2. Add `actual`s in `androidMain/<Name>.android.kt` and `iosMain/<Name>.ios.kt`; the iOS one gives
   a safe fallback.
3. Run the iOS compile tasks (`DEV-69`).
