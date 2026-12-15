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
| `CLAUDE.md` (this file) | How agents work: before, during and after a change | `AGENT_` |
| [ARCHITECTURE.md](ARCHITECTURE.md) | Modules, source sets, where code lives, layers, data flow, DI, navigation, UI, database, settings, background work, backup, multiplatform rules, known gaps | `ARCH_` |
| [DEVELOPMENT_STANDARDS.md](DEVELOPMENT_STANDARDS.md) | Git, style, naming, DI, UI, strings, stored data, security, build, tests, verification, recipes | `DEV_` |
| [AGENTS.md](AGENTS.md) | Pointer to this file for other agent tools | none |
| [TESTING.md](TESTING.md) | Test libraries, where tests live, commands, templates from real tests | none (cites `DEV_`) |
| [PRODUCT.md](PRODUCT.md) | What the app does today: features, screens, data model | none |
| [RELEASE.md](RELEASE.md) | Versioning, tags, signing, secrets, build types, R8, Play Store deployment | none (cites `DEV_`) |
| [adr/](adr/README.md) | Architecture decision records: what was decided, when and why | numbered records |
| [KMP_MIGRATION_PLAN.md](KMP_MIGRATION_PLAN.md) | The migration phases, what each moved and what is left | none |
| [README.md](README.md) | What Oar is, and links to all of the above | none |

`AGENTS.md` points other agent tools here. The three rule documents (`CLAUDE.md`,
`ARCHITECTURE.md`, `DEVELOPMENT_STANDARDS.md`) are binding for every code change; the others
describe and explain, and where they repeat a rule they cite its ID. Rule IDs are never
renumbered or reused; cite them in commits and reports.

How to read the rules: each rule starts on its own line with its bold ID. "Must" and "never" are
hard rules. "Prefer" means follow it unless there is a clear reason not to, and state the reason.
A rule that no longer applies is marked *(retired)* and kept; new rules take the next free ID
(`AGENT_15`).

Order of authority: the developer's direct instruction for the current task, then this file,
then `DEVELOPMENT_STANDARDS.md` and `ARCHITECTURE.md`. A direct instruction overrides a rule only
for that task; a one-off instruction does not change the rule (`AGENT_14`).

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

All four are listed in `.gitignore`. Never commit them or print their contents (`DEV_51`).

## The rules most often broken

Read the full documents, but never miss these:

1. No AI attribution anywhere: commits, PRs, issues, comments, code (`DEV_01`).
2. Never open, merge or comment on pull requests; push the work branch only after asking, then
   give the developer the link to create the pull request (`AGENT_20`, `AGENT_26`, `DEV_87`).
3. A schema change needs a version bump, a migration, the schema JSON and a migration test. A
   missing migration silently wipes user data because of `fallbackToDestructiveMigration`
   (`DEV_40`, `DEV_41`).
4. Never rename or move (package included) workers, receivers, `OarFirebaseMessagingService`,
   `OarActivity` or `OarApplication`, not even between modules; never change work names,
   DataStore files or keys, stored enum names, config keys, crypto names, deep links or the
   backup format (`DEV_43`-`DEV_49`, `DEV_83`-`DEV_85`, `ARCH_104`).
5. Dates: UTC instants on disk, local kotlinx `LocalDateTime` in code, through
   `DateTimeConverter` (`DEV_42`, `ARCH_62`).
6. Screens: State + Actions + ViewModel + `EventBus` events in `shared`; navigation only in the
   nav entries in `app` (`ARCH_18`-`ARCH_26`, `ARCH_40`-`ARCH_45`).
7. Koin-injected classes, not new `object` singletons; every ViewModel in
   `sharedViewModelModule` and `KoinGraphTest` green (`DEV_15`, `ARCH_30`-`ARCH_36`).
8. New code goes in `shared/commonMain` unless it needs Android; nothing in `commonMain`
   imports `android.*`, `java.*` or `javax.*`; the import-check baseline only goes down
   (`ARCH_100`-`ARCH_103`, `DEV_78`, `DEV_80`).
9. User-facing text in Compose Resources (`Res.string`), passed out of ViewModels as `UiText`;
   formatting through the `NumberFormatter` / `DateFormatter` CompositionLocals in the UI
   (`DEV_35`-`DEV_39`, `ARCH_53`).
10. Tests use fakes, not mocks; new logic, every fix and every migration get tests; and every
    check in `DEV_69`, including the iOS compile, passes before the work is called done
    (`DEV_64`, `DEV_65`, `DEV_76`, `DEV_69`).

---

## 1. Before you change anything

**AGENT_01** Read this file in full, and the sections of `ARCHITECTURE.md` and
`DEVELOPMENT_STANDARDS.md` that cover the area you are changing. For common changes, follow the
recipes at the end of `DEVELOPMENT_STANDARDS.md`.

**AGENT_02** Read the code you will change and its neighbours, and copy the patterns already
there. When existing code and the documents disagree, follow the documents for new code, leave
the old code alone, and mention the mismatch in your report.

**AGENT_03** If the request can be read more than one way, pick the most likely reading, say
which one you picked, and carry on. Stop and ask only when the choice changes what the developer
gets, or when the next step cannot be undone.

**AGENT_04** Check which branch you are on before writing anything. Work on the branch the
developer gave you. Do not create, switch, rebase or delete branches unless asked (`DEV_02`).

## 2. While you work

**AGENT_05** Every code change must follow every rule in the three documents (`DEV_73`). If you
cannot follow a rule, stop and ask the developer before going further. Record an approved
exception, with the rule ID, in the commit body and your report.

**AGENT_06** Do only what was asked. No drive-by renames, reformatting, refactors, dependency
bumps or "while I'm here" fixes (`DEV_23`). If you spot something worth fixing, list it in your
report instead.

**AGENT_07** Ask the developer before you: add, remove or upgrade a library or plugin
(`DEV_56`); change anything in the stored-data section (`DEV_40`-`DEV_49`, `DEV_82`); touch
backup, crypto, app lock or screen security (`DEV_47`, `DEV_53`); add a permission, network
call, analytics event or Firebase feature (`DEV_50`, `DEV_54`); add a module, Activity or
Fragment (`ARCH_01`, `ARCH_50`); move something that stays in `app` into `shared`
(`ARCH_106`); or change behaviour the user will notice beyond what was asked.

**AGENT_08** Commit in staged steps that each build and pass the tests (`DEV_06`), with messages
that follow `DEV_07` and carry no AI attribution (`DEV_01`). Do not commit secrets, build output
or local files such as `local.properties`.

**AGENT_09** Never push to `main`, force-push, or rewrite pushed history (`DEV_05`). Push your
work branch only after asking the developer and getting a yes (`AGENT_26`, `DEV_87`).

**AGENT_10** Never change `versionCode` or `versionName` (`DEV_10`) or the CI workflows in
`.github/` unless that is the task.

**AGENT_11** Do not put developer documentation in `docs/`. It is the public GitHub Pages site
(privacy policy and data deletion pages) and is published on every push to `main`.

## 3. Keeping the documents right

**AGENT_12** If your change makes any of the three documents wrong or incomplete (a new pattern,
library, convention, command, stored name or file), the documents must be updated too
(`DEV_74`).

**AGENT_13** Document changes need the developer's explicit approval before they are committed.
Draft the change, show it to the developer with the reason, and commit it only after they agree,
as a separate `docs:` commit on the same branch.

**AGENT_14** Never edit a rule to make your own change fit, and never treat a one-off
instruction as a rule change. If a rule looks wrong or out of date, propose a change under
`AGENT_13` and keep following the current rule until it is approved.

**AGENT_15** New rules take the next free ID in their document (in `ARCHITECTURE.md`, the next
free ID in the section's block). Old IDs are never renumbered or
reused; a dropped rule is marked *(retired)* and kept.

**AGENT_25** A change that makes a new architecture decision (stack, modules, DI, navigation,
storage, the time or money model, release and signing, privacy) also adds a decision record in
`adr/`, in the same `docs:` commit and under the same approval as `AGENT_13` (`DEV_86`).

## 4. Before you hand over

**AGENT_16** Run every check in `DEV_69`: `./gradlew testInternalDebugUnitTest`,
`./gradlew :shared:allTests`, the iOS compile tasks, `./gradlew assembleInternalDebug` and
`.github/scripts/check_kmp_imports.sh`. Add `./gradlew assembleProductionRelease` for build, dependency, R8 or serialization
changes (`DEV_70`). Check user-facing changes on a device or emulator when one is available, and
say whether you did (`DEV_71`).

**AGENT_17** Review your own diff against the documents before handing over. At minimum check:
module, source set, layer and package (`ARCH_03`-`ARCH_08`, `ARCH_100`-`ARCH_105`), naming
(`DEV_20`-`DEV_22`), screen pattern (`ARCH_18`-`ARCH_26`), Koin bindings (`ARCH_30`-`ARCH_36`),
strings and formatting (`DEV_35`-`DEV_39`, `DEV_77`), stored data (`DEV_40`-`DEV_49`,
`DEV_82`), tests (`DEV_62`-`DEV_68`, `DEV_76`), the import baseline (`DEV_80`), logging and
privacy (`DEV_52`, `DEV_59`), and no attribution (`DEV_01`).

**AGENT_18** Never delete, skip or weaken a test to make the build pass (`DEV_67`). Fix the cause,
or stop and report.

**AGENT_19** Report results as they are: failing tests, skipped checks and things you could not
verify are stated plainly (`DEV_72`).

## 5. Handing over

**AGENT_20** Never open, merge, close, approve or comment on a pull request (`DEV_04`). When the
work is done, tell the developer the branch is ready and give them:

- the branch name and the commits on it,
- whether the branch is pushed: after a push, the link to create the pull request (`AGENT_26`);
  before one, the question asking whether to push,
- what changed and why, with the main files,
- any behaviour change the user will see,
- any risk to stored data (database, DataStore, backups, WorkManager names, class names), or
  "none",
- the unit tests added or updated (`DEV_65`, `DEV_76`), test and build results, and what was
  checked on a device,
- the rule IDs that shaped the change, any approved exceptions, and any document changes,
- a suggested PR title (`DEV_08`) and description (`DEV_09`),
- follow-ups you noticed but did not do (`AGENT_06`).

The developer raises the pull request: opening one would need a `gh` login on the developer's
machine (`DEV_04`).

**AGENT_26** When the work is ready, ask the developer before pushing (`DEV_87`). After a yes,
push the work branch with `git push -u origin <branch>` and give the developer the link to create
the pull request, `https://github.com/remi-naz/Oar/compare/<base>...<branch>?expand=1`, where `<base>` is
the branch the pull request targets (`323-multiplatform-migration` for migration work,
`DEV_03`). Never push without asking, and never push `main`, force-push or rewrite pushed history
unless the developer asks (`AGENT_09`, `DEV_05`).

## 6. Communication

**AGENT_21** Write to the developer in plain, simple English. Lead with the result. When there is
a choice to make, give one recommendation and the reason, not a list of options.

**AGENT_24** Ask before you start when the task needs a choice only the developer can make (a
branch, whether work is committed, an approval from `AGENT_07`), and ask once, with your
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
- The migration runs in phases described in `KMP_MIGRATION_PLAN.md`. Phases 0-13 are done: the
  domain, data, ViewModels and UI are in `shared/commonMain`, strings, drawables, the font and
  Lottie files are in Compose Resources, and DI is Koin. Still to come: common abstractions for
  permissions, Google sign-in, biometrics and notifications, moving the remaining `app` code,
  iOS implementations of the platform services, moving tests to `commonTest`, and an iOS app.
  What stays in `app` and why is in `ARCHITECTURE.md` section 12.

**AGENT_22** Migration work follows `KMP_MIGRATION_PLAN.md`: one branch and one pull request per
phase, based on and targeting `323-multiplatform-migration` (`DEV_03`), with staged commits in
the order the plan gives (`DEV_06`). When the work differs from the plan, update the plan's
section for that phase in the last commit and say what changed and why.

**AGENT_23** Before moving any file between `app`, `shared/commonMain` and `shared/androidMain`,
check that its package and name stay the same (`ARCH_105`), that it is not stored by name or, if
it is, that nothing about its name changes (`DEV_43`), and that its Koin binding moves with it
and keeps its scope (`ARCH_34`). Report every move in the hand-over.
