# Oar: instructions for AI agents

Oar is a local-first Android app for tracking spending and budgets. It is a single Gradle module
(`:app`) written in Kotlin with Jetpack Compose, Room, Hilt, Navigation 3, WorkManager and
DataStore. Package root: `dev.ridill.oar`, organised by feature, each with `data`, `domain` and
`presentation` layers. It holds people's financial records, so stored data must never break.

## The documents

| File | What it covers | Rule IDs |
|---|---|---|
| `CLAUDE.md` (this file) | How agents work: before, during and after a change | `AGENT_` |
| [ARCHITECTURE.md](ARCHITECTURE.md) | Where code lives, layers, data flow, navigation, DI, database, background work | `ARCH_` |
| [DEVELOPMENT_STANDARDS.md](DEVELOPMENT_STANDARDS.md) | Git, style, naming, UI, strings, stored data, security, tests, verification, recipes | `DEV_` |

`AGENTS.md` points other agent tools here. All three documents are binding for every code
change. Rule IDs are never renumbered or reused; cite them in commits and reports.

Order of authority: the developer's direct instruction for the current task, then this file,
then `DEVELOPMENT_STANDARDS.md` and `ARCHITECTURE.md`. A direct instruction overrides a rule only
for that task; it does not change the rule (`AGENT_14`).

## Commands

```bash
./gradlew assembleInternalDebug        # build the debug app
./gradlew installInternalDebug         # install on a connected device or emulator
./gradlew testInternalDebugUnitTest    # unit tests, including Room migration tests
./gradlew assembleProductionRelease    # release build with R8 (needs keystore.properties)
```

`app/google-services.json` and `keystore.properties` are not in the repo. Never commit them.

## The rules most often broken

Read the full documents, but never miss these:

1. No AI attribution anywhere: commits, PRs, issues, comments, code (`DEV_01`).
2. Never open, merge or comment on pull requests; hand the branch to the developer (`AGENT_20`).
3. A schema change needs a version bump, a migration, the schema JSON and a migration test. A
   missing migration silently wipes user data because of `fallbackToDestructiveMigration`
   (`DEV_40`, `DEV_41`).
4. Never rename or move workers, receivers, `OarFirebaseMessagingService`, `OarActivity` or
   `OarApplication`; never change work names, DataStore files or keys, stored enum names, deep
   links or the backup format (`DEV_43`-`DEV_49`).
5. Dates: UTC instants on disk, local `LocalDateTime` in code, through `DateTimeConverter`
   (`DEV_42`, `ARCH_62`).
6. Screens: State + Actions + ViewModel + `EventBus` events; navigation only in nav entries
   (`ARCH_18`-`ARCH_25`, `ARCH_40`-`ARCH_44`).
7. Hilt-injected classes, not new `object` singletons (`DEV_15`, `ARCH_30`).
8. All user-facing text in `strings.xml`, passed out of ViewModels as `UiText`
   (`DEV_35`-`DEV_37`).
9. Tests use fakes, not mocks. New logic, every fix and every migration get unit tests, and
   every behaviour change updates its tests (`DEV_64`, `DEV_65`, `DEV_76`).
10. Run the tests and the debug build before saying the work is done (`DEV_69`).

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
(`DEV_56`); change anything in the stored-data section (`DEV_40`-`DEV_49`); touch backup,
crypto, app lock or screen security (`DEV_47`, `DEV_53`); add a permission, network call,
analytics event or Firebase feature (`DEV_50`, `DEV_54`); add a module, Activity or Fragment
(`ARCH_01`, `ARCH_50`); or change behaviour the user will notice beyond what was asked.

**AGENT_08** Commit in staged steps that each build and pass the tests (`DEV_06`), with messages
that follow `DEV_07` and carry no AI attribution (`DEV_01`). Do not commit secrets, build output
or local files such as `local.properties`.

**AGENT_09** Never push to `main`, force-push, or rewrite pushed history (`DEV_05`). Push your
work branch only when the developer has asked you to.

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

## 4. Before you hand over

**AGENT_16** Run `./gradlew testInternalDebugUnitTest` and `./gradlew assembleInternalDebug`
(`DEV_69`). Add `./gradlew assembleProductionRelease` for build, dependency, R8 or serialization
changes (`DEV_70`). Check user-facing changes on a device or emulator when one is available, and
say whether you did (`DEV_71`).

**AGENT_17** Review your own diff against the documents before handing over. At minimum check:
layer and package (`ARCH_03`-`ARCH_06`), naming (`DEV_20`-`DEV_22`), screen pattern
(`ARCH_18`-`ARCH_25`), strings (`DEV_35`-`DEV_37`), stored data (`DEV_40`-`DEV_49`), tests
(`DEV_62`-`DEV_68`, `DEV_76`), logging and privacy (`DEV_52`, `DEV_59`), and no attribution
(`DEV_01`).

**AGENT_18** Never delete, skip or weaken a test to make the build pass (`DEV_67`). Fix the cause,
or stop and report.

**AGENT_19** Report results as they are: failing tests, skipped checks and things you could not
verify are stated plainly (`DEV_72`).

## 5. Handing over

**AGENT_20** Never open, merge, close, approve or comment on a pull request (`DEV_04`). When the
work is done, tell the developer the branch is ready and give them:

- the branch name and the commits on it,
- what changed and why, with the main files,
- any behaviour change the user will see,
- any risk to stored data (database, DataStore, backups, WorkManager names, class names), or
  "none",
- the unit tests added or updated (`DEV_65`, `DEV_76`), test and build results, and what was
  checked on a device,
- the rule IDs that shaped the change, any approved exceptions, and any document changes,
- a suggested PR title (`DEV_08`) and description (`DEV_09`),
- follow-ups you noticed but did not do (`AGENT_06`).

The developer raises the pull request.

**AGENT_21** Write to the developer in plain, simple English. Lead with the result. When there is
a choice to make, give one recommendation and the reason, not a list of options.

## 6. Context

- `main` is the stable release line and what these documents describe. A Kotlin Multiplatform
  migration is under way on the `323-multiplatform-migration` branch, where the layout and
  libraries differ (Koin instead of Hilt, a `shared` module, Compose Resources,
  kotlinx-datetime). Do not apply its patterns on `main`, and do not apply these to that branch
  without checking.
