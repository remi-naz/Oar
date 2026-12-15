# Releasing Oar

How Oar is versioned, built, signed and shipped to Google Play. Everything here is read from
`app/build.gradle.kts`, `.github/workflows/`, `.github/scripts/bump_version.py` and `fastlane/`.
The rules that apply are `DEV-10` (never change the version by hand), `DEV-51` (secrets),
`DEV-58` (R8 rules) and `DEV-70` (release build checks). Why the pipeline looks like this is in
[adr/0008](adr/0008-release-pipeline.md).

Agents never run a release, never trigger these workflows and never push tags (`AGENT-09`,
`AGENT-10`). Releases are run by the developer.

## 1. Variants

Two flavours (dimension `env`) times two build types:

| | `debug` (`.debug` suffix, debuggable) | `release` (R8, signed) |
|---|---|---|
| `internal` (`.internal` suffix, version `0.1.0`, code 1) | `internalDebug`: everyday development, `dev.ridill.oar.internal.debug` | `internalRelease`: not used by any workflow |
| `production` (version from the bump script) | `productionDebug`: `dev.ridill.oar.debug` | `productionRelease`: what ships to Play, `dev.ridill.oar` |

- APK files are named `Oar-<variant>-code<versionCode>-v<versionName>.apk`.
- `localeFilters` keeps English resources only.
- `BuildConfig.GOOGLE_APIS_BASE_URL` is `https://www.googleapis.com/` in every variant.
- Kermit logs to Logcat in debug and internal builds only; the file logger runs in every build
  (`ARCH-95`).

## 2. Versioning

- Only the `production` flavour's `versionCode` and `versionName` matter for releases. The
  `internal` flavour stays at `0.1.0` (code 1).
- `versionName` is semantic versioning, `MAJOR.MINOR.PATCH`, with an optional prerelease suffix
  `-<prefix>.<n>`, for example `1.13.0-beta.5`. `versionCode` goes up by one on every bump.
- Nobody edits them by hand (`DEV-10`). `.github/scripts/bump_version.py` changes them:
  - `major`, `minor`, `patch` raise that part of the version; `build` keeps the version core and
    only raises `versionCode` (the next beta, or finalising a beta as a stable release).
  - With a prerelease prefix (for example `beta`), the new name is `<core>-beta.<n>`, where `n` is
    one more than the highest existing tag `v<core>-beta.*`. Without a prefix the result is the
    plain core, which is how a beta is finalised.
  - It stops if the tag `v<new version>` already exists.
- At the time of writing the production version on this branch is `1.13.0-beta.5` (code 50), and
  the latest tag is `v1.13.0-beta.5`.

## 3. Tags

- Each release is an annotated tag `v<versionName>` (for example `v1.13.0-beta.5`) on the merged
  version-bump commit. The tag message is `release-track:<track>` (`internal`, `beta`,
  `production` or `skip`), which tells the Deploy workflow where to upload.
- A tag with a `-` is a prerelease on GitHub.
- Tags are created only by the Version Bump workflow.

## 4. Signing and secrets

The release signing config reads each value from `keystore.properties` in the repo root, or from
an environment variable when the file does not have it:

| `keystore.properties` key | Environment variable |
|---|---|
| `storeFile` (path to the `.jks`) | `SIGNING_STORE_FILE` |
| `storePassword` | `SIGNING_STORE_PASSWORD` |
| `keyAlias` | `SIGNING_KEY_ALIAS` |
| `keyPassword` | `SIGNING_KEY_PASSWORD` |

Where secrets live:

| Secret | Locally | In GitHub Actions secrets |
|---|---|---|
| Upload keystore | `*.jks` file named in `keystore.properties` (ignored by git) | `SIGNING_KEYSTORE_BASE64`, decoded to `$RUNNER_TEMP/release.jks` |
| Keystore passwords and alias | `keystore.properties` (ignored) | `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD` |
| Firebase config | `app/google-services.json` (ignored) | `GOOGLE_SERVICES_JSON` |
| Play Console service account | `fastlane/play-service-account.json` (ignored) | `PLAY_SERVICE_ACCOUNT_JSON` |
| Bot GitHub App (opens and merges the bump PR, creates releases) | none | `PR_COMBI_BOT_CLIENT_ID`, `PR_COMBI_BOT_PRIVATE_KEY` |

Never commit, print or paste any of these (`DEV-51`). Whether the key is enrolled in Play App
Signing is not recorded in the repo.

## 5. Shrinking and obfuscation

- `release` builds run R8 with `isMinifyEnabled = true` and `isShrinkResources = true`, using
  `proguard-android-optimize.txt` and `app/proguard-rules.pro`.
- Native debug symbols are packaged at `debugSymbolLevel = "FULL"`.
- The Firebase Crashlytics Gradle plugin is applied to `app`; with its default settings it uploads
  the R8 mapping file so Crashlytics can deobfuscate stack traces. The build file does not change
  those defaults.
- Classes kept by name (serialization, Koin reflection, workers, receivers) need keep rules when
  they change; build the release variant to check (`DEV-58`, `DEV-70`).

## 6. Building a release locally

```bash
# Needs keystore.properties (or the SIGNING_* variables) and app/google-services.json
./gradlew assembleProductionRelease     # signed APK, app/build/outputs/apk/production/release/
./gradlew bundleProductionRelease       # signed AAB, what Play receives
```

## 7. Shipping to Google Play

Play is the only distribution channel; GitHub releases carry no files.

1. **Version Bump** (`.github/workflows/version-bump.yml`, run by hand). Choose the branch under
   "Use workflow from", then:
   - `bump-type`: `patch`, `minor`, `major` or `build`;
   - `prerelease`: a letters-only prefix such as `beta`; required on any branch other than
     `main`;
   - `track`: `skip` (build only, the default), `internal`, `beta` or `production`. Production is
     refused for prereleases and for branches other than `main`.

   The workflow runs the bump script, commits on `chore/bump-v<version>`, opens a pull request
   into the chosen branch as the bot, squash-merges it (GitHub signs the merge commit, which
   satisfies `main`'s signed-commit rule), and pushes the annotated tag.
2. **Build Release** (`.github/workflows/build-release.yml`, runs on every `v*` tag, or by hand
   for an existing tag). It decodes the keystore, writes `google-services.json`, runs
   `./gradlew bundleProductionRelease` on JDK 17, renames the AAB to
   `Oar-productionRelease-code<N>-v<version>.aab`, zips the merged native libraries, uploads both
   as a private Actions artifact kept for 30 days, and creates the GitHub release with generated
   notes as the bot (so the next workflow fires).
3. **Deploy** (`.github/workflows/deploy.yml`, runs when the release is published, or by hand
   with a tag and track). It reads the track from the tag message (`skip` if missing, in which
   case nothing is uploaded), downloads the AAB artifact for that version, writes the Play
   changelog `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt` with "Bug fixes and
   general improvements" unless a changelog for that code is already committed, and runs
   `bundle exec fastlane deploy track:<track>`. The `deploy` lane uploads the AAB with
   `upload_to_play_store` and `release_status: "completed"`.

To write real release notes, commit
`fastlane/metadata/android/en-US/changelogs/<versionCode>.txt` before the deploy runs. To
redeploy an old version, run Deploy by hand while its artifact is less than 30 days old;
otherwise re-run Build Release for its tag first.

## 8. What is not automated

- No workflow runs the unit tests, `:shared:allTests` or the iOS compile before a release
  (`ARCHITECTURE.md` section 13, item 8). Run the `DEV-69` checks before bumping.
- There is no staged rollout; uploads go out as `completed` on the chosen track.
- Store listing text and screenshots are not managed in the repo.
- A release from any branch other than `main`, such as `323-multiplatform-migration`, must be a
  prerelease and cannot go to the production track (checked by the Version Bump workflow).
