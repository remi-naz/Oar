# Oar: instructions for AI agents

Oar is a local-first Android app for tracking spending and budgets. On this branch
(`323-multiplatform-migration`) it is being migrated to Kotlin Multiplatform. It has two Gradle
modules: `:shared`, a KMP library (Android, `iosArm64`, `iosSimulatorArm64`) that holds the
domain, data, ViewModels and UI in `commonMain`, and `:app`, the Android application that holds
the Android entry points and platform code. Kotlin with Compose Multiplatform, Room KMP, Koin,
Navigation 3, kotlinx-datetime, Compose Resources, DataStore and WorkManager. Package root:
`dev.ridill.oar` in both modules, organised by feature, each with `data`, `domain` and
`presentation` layers. It holds people's financial records, so stored data must never break.

## The documents

| File | What it covers | Rule IDs |
|---|---|---|
| `CLAUDE.md` (this file) | How agents work: before, during and after a change | `AGENT-` |
| [ARCHITECTURE.md](ARCHITECTURE.md) | Modules, source sets, where code lives, layers, data flow, DI, navigation, UI, database, settings, background work, backup, multiplatform rules, known gaps | `ARCH-` |
| [DEVELOPMENT_STANDARDS.md](DEVELOPMENT_STANDARDS.md) | Git, style, naming, DI, strings, stored data, security, build, tests, verification, recipes | `DEV-` |
| [UI_STANDARDS.md](UI_STANDARDS.md) | Theme and spacing, composable APIs, screens, top app bars, previews, accessibility, known UI gaps | `UI-` |
| [AGENTS.md](AGENTS.md) | Pointer to this file for other agent tools | none |
| [TESTING.md](TESTING.md) | Test libraries, where tests live, commands, templates from real tests | none (cites `DEV-`) |
| [PRODUCT.md](PRODUCT.md) | What the app does today: features, screens, data model | none |
| [RELEASE.md](RELEASE.md) | Versioning, tags, signing, secrets, build types, R8, Play Store deployment | none (cites `DEV-`) |
| [adr/](adr/README.md) | Architecture decision records: what was decided, when and why | numbered records |
| [KMP_MIGRATION_PLAN.md](KMP_MIGRATION_PLAN.md) | The migration phases, what each moved and what is left | none |
| [README.md](README.md) | What Oar is, and links to all of the above | none |

`AGENTS.md` points other agent tools here. The four rule documents (`CLAUDE.md`,
`ARCHITECTURE.md`, `DEVELOPMENT_STANDARDS.md`, `UI_STANDARDS.md`) are binding for every code change; the others
describe and explain, and where they repeat a rule they cite its ID. Rule IDs are never
renumbered or reused; cite them in commits and reports.

How to read the rules: each rule starts on its own line with its bold ID. An ID is the document's prefix, a hyphen and a number padded to at least two digits (AGENT-03, ARCH-05, DEV-12, ARCH-100). "Must" and "never" are
hard rules. "Prefer" means follow it unless there is a clear reason not to, and state the reason.
A rule that no longer applies is marked *(retired)* and kept; new rules take the next free ID
(`AGENT-15`).

Order of authority: the developer's direct instruction for the current task, then this file,
then `DEVELOPMENT_STANDARDS.md`, `ARCHITECTURE.md` and `UI_STANDARDS.md`. A direct instruction overrides a rule only
for that task; a one-off instruction does not change the rule (`AGENT-14`).

## Commands

```bash
./gradlew assembleInternalDebug        # build the debug app
./gradlew installInternalDebug         # install on a connected device or emulator
./gradlew testInternalDebugUnitTest    # app unit tests, Room migration tests, KoinGraphTest
./gradlew testInternalDebugUnitTest --tests "dev.ridill.oar.tags.domain.util.EditDistanceTest"   # one test class
./gradlew :shared:allTests             # shared host tests and iOS simulator tests
./gradlew :shared:compileKotlinIosArm64 :shared:compileKotlinIosSimulatorArm64   # iOS compile
.github/scripts/check_kmp_imports.sh   # platform-import ratchet (counts may only go down)
./gradlew assembleProductionRelease    # release build with R8 (needs signing, see RELEASE.md)
```

More test commands are in [TESTING.md](TESTING.md).

## Local files that are not in the repo

| File | What it is | Needed for |
|---|---|---|
| `local.properties` | Android SDK path | Every build (Android Studio writes it) |
| `app/google-services.json` | Firebase configuration | Building `app` (the Google services plugin reads it), sign-in, backup, Crashlytics |
| `keystore.properties` and the `*.jks` it names | Release signing (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`) | `assembleProductionRelease`; CI uses `SIGNING_*` environment variables instead |
| `fastlane/play-service-account.json` | Play Console service account | Play Store upload; CI writes it from a secret |

All four are listed in `.gitignore`. Never commit them or print their contents (`DEV-51`).

## The rules most often broken

Read the full documents, but never miss these:

1. No AI attribution anywhere: commits, PRs, issues, comments, code (`DEV-01`).
2. Never open, merge or comment on pull requests; the developer raises them. After committing,
   always push the work branch without asking in chat first, rebase it onto the target, then give
   the developer the link to create the pull request; `--force-with-lease` on your own branch
   after that rebase is the only force-push (`AGENT-20`, `AGENT-26`, `DEV-87`).
3. A schema change needs a version bump, a migration, the schema JSON and a migration test. A
   missing migration silently wipes user data because of `fallbackToDestructiveMigration`
   (`DEV-40`, `DEV-41`).
4. Never rename or move (package included) workers, receivers, `OarFirebaseMessagingService`,
   `OarActivity` or `OarApplication`, not even between modules; never change work names,
   DataStore files or keys, stored enum names, config keys, crypto names, deep links or the
   backup format (`DEV-43` to `DEV-49`, `DEV-83` to `DEV-85`, `ARCH-104`).
5. Dates: UTC instants on disk, local kotlinx `LocalDateTime` in code, through
   `DateTimeConverter` (`DEV-42`, `ARCH-62`).
6. Screens: State + Actions + ViewModel + `EventBus` events in `shared`; navigation only in the
   nav entries in `app` (`ARCH-18` to `ARCH-26`, `ARCH-40` to `ARCH-45`).
7. Koin-injected classes, not new `object` singletons; every ViewModel in
   `sharedViewModelModule` and `KoinGraphTest` green (`DEV-15`, `ARCH-30` to `ARCH-36`).
8. New code goes in `shared/commonMain` unless it needs Android; nothing in `commonMain`
   imports `android.*`, `java.*` or `javax.*`; the import-check baseline only goes down
   (`ARCH-100` to `ARCH-103`, `DEV-78`, `DEV-80`).
9. User-facing text in Compose Resources (`Res.string`), passed out of ViewModels as `UiText`;
   formatting through the `NumberFormatter` / `DateFormatter` CompositionLocals in the UI
   (`DEV-35` to `DEV-39`, `ARCH-53`).
10. Tests use fakes, not mocks; new logic, every fix and every migration get tests; and every
    check in `DEV-69`, including the iOS compile, passes before the work is called done
    (`DEV-64`, `DEV-65`, `DEV-76`, `DEV-69`).

---

## 1. Before you change anything

**AGENT-01** Read this file in full, and the sections of `ARCHITECTURE.md` and
`DEVELOPMENT_STANDARDS.md` that cover the area you are changing, and `UI_STANDARDS.md` for any
UI change. For common changes, follow the
recipes at the end of `DEVELOPMENT_STANDARDS.md`.

**AGENT-02** Read the code you will change and its neighbours, and copy the patterns already
there. When existing code and the documents disagree, follow the documents for new code, leave
the old code alone, and mention the mismatch in your report.

**AGENT-03** If the request can be read more than one way, pick the most likely reading, say
which one you picked, and carry on. Stop and ask only when the choice changes what the developer
gets, or when the next step cannot be undone.

**AGENT-04** Check which branch you are on before writing anything. Work on the branch the
developer gave you. Do not create, switch, rebase or delete branches unless asked (`DEV-02`).

## 2. While you work

**AGENT-05** Every code change must follow every rule in the four rule documents (`DEV-73`). If you
cannot follow a rule, stop and ask the developer before going further. Record an approved
exception, with the rule ID, in the commit body and your report.

**AGENT-06** Do only what was asked. No drive-by renames, reformatting, refactors, dependency
bumps or "while I'm here" fixes (`DEV-23`). If you spot something worth fixing, list it in your
report instead.

**AGENT-07** Ask the developer before you: add, remove or upgrade a library or plugin
(`DEV-56`); change anything in the stored-data section (`DEV-40` to `DEV-49`, `DEV-82`); touch
backup, crypto, app lock or screen security (`DEV-47`, `DEV-53`); add a permission, network
call, analytics event or Firebase feature (`DEV-50`, `DEV-54`); add a module, Activity or
Fragment (`ARCH-01`, `ARCH-50`); move something that stays in `app` into `shared`
(`ARCH-106`); or change behaviour the user will notice beyond what was asked.

**AGENT-08** Commit in staged steps that each build and pass the tests (`DEV-06`), with messages
that follow `DEV-07` and carry no AI attribution (`DEV-01`). Do not commit secrets, build output
or local files such as `local.properties`.

**AGENT-09** Never push to `main`, never force-push except with `--force-with-lease` on your own
work branch after the rebase in `AGENT-26`, and never rewrite pushed history otherwise
(`DEV-05`). After committing, always push your work branch (`AGENT-26`, `DEV-87`).

**AGENT-10** Never change `versionCode` or `versionName` (`DEV-10`) or the CI workflows in
`.github/` unless that is the task.

**AGENT-11** Do not put developer documentation in `docs/`. It is the public GitHub Pages site
(privacy policy and data deletion pages) and is published on every push to `main`.

## 3. Keeping the documents right

**AGENT-12** If your change makes any of the four rule documents wrong or incomplete (a new pattern,
library, convention, command, stored name or file), the documents must be updated too
(`DEV-74`).

**AGENT-13** Document changes need the developer's explicit approval before they are committed.
Draft the change, show it to the developer with the reason, and commit it only after they agree,
as a separate `docs:` commit on the same branch.

**AGENT-14** Never edit a rule to make your own change fit, and never treat a one-off
instruction as a rule change. If a rule looks wrong or out of date, propose a change under
`AGENT-13` and keep following the current rule until it is approved.

**AGENT-15** New rules take the next free ID in their document (in `ARCHITECTURE.md`, the next
free ID in the section's block). Old IDs are never renumbered or
reused; a dropped rule is marked *(retired)* and kept.

**AGENT-25** A change that makes a new architecture decision (stack, modules, DI, navigation,
storage, the time or money model, release and signing, privacy) also adds a decision record in
`adr/`, in the same `docs:` commit and under the same approval as `AGENT-13` (`DEV-86`).

## 4. Before you hand over

**AGENT-16** Run every check in `DEV-69`: `./gradlew testInternalDebugUnitTest`,
`./gradlew :shared:allTests`, the iOS compile tasks, `./gradlew assembleInternalDebug` and
`.github/scripts/check_kmp_imports.sh`. Add `./gradlew assembleProductionRelease` for build, dependency, R8 or serialization
changes (`DEV-70`). Check user-facing changes on a device or emulator when one is available, and
say whether you did (`DEV-71`).

**AGENT-17** Review your own diff against the documents before handing over. At minimum check:
module, source set, layer and package (`ARCH-03` to `ARCH-08`, `ARCH-100` to `ARCH-105`), naming
(`DEV-20` to `DEV-22`), visibility and Flow operators (`DEV-88`, `DEV-89`), screen pattern
(`ARCH-18` to `ARCH-26`), UI rules (`UI-01` to `UI-20`), Koin bindings (`ARCH-30` to `ARCH-36`), strings and formatting (`DEV-35`
to `DEV-39`, `DEV-77`), stored data (`DEV-40` to `DEV-49`, `DEV-82`), tests (`DEV-62` to `DEV-68`,
`DEV-76`), the import baseline (`DEV-80`), logging and privacy (`DEV-52`, `DEV-59`), and no
attribution (`DEV-01`).

**AGENT-18** Never delete, skip or weaken a test to make the build pass (`DEV-67`). Fix the cause,
or stop and report.

**AGENT-19** Report results as they are: failing tests, skipped checks and things you could not
verify are stated plainly (`DEV-72`).

## 5. Handing over

**AGENT-20** Never open, merge, close, approve or comment on a pull request (`DEV-04`). When the
work is done, tell the developer the branch is ready and give them:

- the branch name and the commits on it,
- the link to create the pull request for the pushed, rebased branch, or the conflicting files if
  the rebase was aborted (`AGENT-26`),
- what changed and why, with the main files,
- any behaviour change the user will see,
- any risk to stored data (database, DataStore, backups, WorkManager names, class names), or
  "none",
- the unit tests added or updated (`DEV-65`, `DEV-76`), test and build results, and what was
  checked on a device,
- the rule IDs that shaped the change, any approved exceptions, and any document changes,
- a suggested PR title (`DEV-08`) and description (`DEV-09`),
- follow-ups you noticed but did not do (`AGENT-06`).

The developer raises the pull request: opening one would need a `gh` login on the developer's
machine (`DEV-04`).

**AGENT-26** After committing, always push the work branch with `git push -u origin <branch>`
(`DEV-87`). Do not ask in chat and wait for an answer first: the tool permission prompt is the
only approval needed. Before you give the link, run `git fetch origin` and rebase the work
branch onto `origin/<base>`, the branch the pull request targets (`main` unless the developer
names another; `323-multiplatform-migration` for migration work, `DEV-03`). Resolve conflicts
only when the right result is clear, then rebuild and re-run the checks in `DEV-69`; otherwise
run `git rebase --abort` and report the conflicting files instead of the link. If the branch was
already pushed, push the rebased branch with `git push --force-with-lease`. Then give the
developer the link to create the pull request,
`https://github.com/remi-naz/Oar/compare/<base>...<branch>?expand=1`. Never open the pull
request yourself (`AGENT-20`). That is the only force-push allowed: only on your own work
branch, only after this rebase, only with `--force-with-lease`. Never use plain `--force`, and
never push `main` (`AGENT-09`, `DEV-05`).

## 6. Communication

**AGENT-21** Write to the developer in plain, simple English. Lead with the result. When there is
a choice to make, give one recommendation and the reason, not a list of options.

**AGENT-24** Ask before you start when the task needs a choice only the developer can make (a
branch, whether work is committed, an approval from `AGENT-07`), and ask once, with your
recommendation. Say what you are doing first in one line when the work will take a while. Never
present a guess as a fact: when the code, the docs or the history do not say why something was
done, say so.

---

## 7. Context

- These documents describe the `323-multiplatform-migration` branch, the integration branch of
  the Kotlin Multiplatform migration. `main` is the stable release line; it still has the
  single-module Android app (Hilt, Android resources, no `shared` module) and its own version
  of these documents. Do not apply the patterns here to branches based on `main`, or `main`'s
  patterns here.
- The migration runs in phases described in `KMP_MIGRATION_PLAN.md`. Phases 0-15 are done: the
  domain, data, ViewModels and UI are in `shared/commonMain`, strings, drawables, the font and
  Lottie files are in Compose Resources, DI is Koin, every platform service has an iOS
  implementation, and the tests of shared code run on both platforms from `shared/commonTest`.
  Still to come: common abstractions for permissions, Google sign-in, biometrics and
  notifications, moving the remaining `app` code, the migration tests on both platforms, and an
  iOS app.
  What stays in `app` and why is in `ARCHITECTURE.md` section 12.

**AGENT-22** Migration work follows `KMP_MIGRATION_PLAN.md`: one branch and one pull request per
phase, based on and targeting `323-multiplatform-migration` (`DEV-03`), with staged commits in
the order the plan gives (`DEV-06`). When the work differs from the plan, update the plan's
section for that phase in the last commit and say what changed and why.

**AGENT-23** Before moving any file between `app`, `shared/commonMain` and `shared/androidMain`,
check that its package and name stay the same (`ARCH-105`), that it is not stored by name or, if
it is, that nothing about its name changes (`DEV-43`), and that its Koin binding moves with it
and keeps its scope (`ARCH-34`). Report every move in the hand-over.
