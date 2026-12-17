<p align="center">
  <img src="docs/assets/icon.png" alt="Oar" width="96" height="96" />
</p>

<h1 align="center">Oar</h1>

<p align="center">
  <strong>Track and manage your expenses — calmly, and on your own terms.</strong>
</p>

<p align="center">
  Oar is a local-first Android app for tracking spending and managing budgets. Your financial data<br/>
  stays on your device by default, with optional end-to-end encrypted backup to <em>your own</em> Google Drive.
</p>

<p align="center">
  <img alt="Platform" src="https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-100%25-7F52FF?logo=kotlin&logoColor=white">
  <img alt="Min SDK" src="https://img.shields.io/badge/API-29%2B-brightgreen">
  <a href="https://github.com/remi-naz/Oar/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/remi-naz/Oar"></a>
  <a href="https://github.com/remi-naz/Oar/issues"><img alt="GitHub issues" src="https://img.shields.io/github/issues/remi-naz/Oar"></a>
</p>

<p align="center">
  <a href="https://play.google.com/store/apps/details?id=dev.ridill.oar" target="_blank" rel="noopener noreferrer"><strong>Get it on Google Play</strong></a>
  &nbsp;·&nbsp;
  <a href="https://github.com/remi-naz/Oar/issues">Report a Bug</a>
  &nbsp;·&nbsp;
  <a href="https://github.com/remi-naz/Oar/issues">Request a Feature</a>
  &nbsp;·&nbsp;
  <a href="https://remi-naz.github.io/Oar/privacy-policy.html" target="_blank" rel="noopener noreferrer">Privacy Policy</a>
</p>

---

## Table of Contents

- [About](#about)
- [Screenshots](#screenshots)
- [Features](#features)
- [Built With](#built-with)
- [Getting Started](#getting-started)
- [Documentation](#documentation)
- [Contributing](#contributing)
- [Authors](#authors)

## About

<p align="center">
  <img src="docs/assets/feature.png" alt="Oar feature preview" width="560">
</p>

Oar helps individuals manage their finances effectively. Log what you earn and spend, group and tag
it however makes sense to you, set a monthly budget, and let scheduled reminders keep you on track —
all in a clean, distraction-free interface.

The guiding principle is **local-first**: everything lives on your device unless *you* choose to
turn
on backup. No accounts required to get started, no data leaving your phone by default.

> [!NOTE]
> This branch, `323-multiplatform-migration`, is moving Oar to Kotlin Multiplatform. The app is
> still Android-only; the shared code also compiles for iOS, but there is no iOS app yet. The
> stable app is on `main`. See [KMP_MIGRATION_PLAN.md](KMP_MIGRATION_PLAN.md).

## Screenshots

<p align="center">
  <img src="docs/assets/screenshots/screenshot-1.jpg" width="19%" alt="Balance & recent spends">
  <img src="docs/assets/screenshots/screenshot-2.jpg" width="19%" alt="Manage spending">
  <img src="docs/assets/screenshots/screenshot-3.jpg" width="19%" alt="Schedule reminders">
  <img src="docs/assets/screenshots/screenshot-4.jpg" width="19%" alt="Group & tag transactions">
  <img src="docs/assets/screenshots/screenshot-5.jpg" width="19%" alt="Stay on top of finances">
</p>

## Features

|                            |                                                                                            |
|----------------------------|--------------------------------------------------------------------------------------------|
| **Transactions**           | Log income and expenses, then browse them in a paged, filterable list.                     |
| **Folders**                | Group related transactions (a trip, a project) and track their combined total.             |
| **Tags**                   | Categorize spending and filter your history by tag.                                        |
| **Budget Cycles**          | Set a monthly budget and track your balance against it across cycles.                      |
| **Schedules**              | Set up recurring transactions with reminder notifications so nothing slips.                |
| **Money Piles**            | Save towards goals in separate pots, with optional reminders or automatic contributions.   |
| **Statistics**             | See spending per cycle as a summary, a breakdown by tag and stat tiles you can rearrange.  |
| **Aggregations**           | See spending broken down and summarized over time.                                         |
| **Encrypted Drive Backup** | Optionally sign in and back up/restore to your own Google Drive — encrypted before upload. |
| **Biometric App Lock**     | Lock the app behind device biometrics for extra privacy.                                   |
| **Local-First Storage**    | All data lives on-device by default; nothing is sent anywhere unless you enable backup.    |

## Built With

- **Kotlin Multiplatform**: a `shared` module (Android and iOS targets) holds the domain, data,
  ViewModels and UI; the `app` module is the Android app
- **Compose Multiplatform** & **Jetpack Compose** for the UI, with **Compose Resources** for
  strings, icons, the font and animations, and **Navigation 3** for app navigation
- **Room** (SQLite, KMP) for local persistence, with **Paging 3** for the transaction lists
- **kotlinx-datetime** and **kotlinx-serialization**
- **Koin** for dependency injection
- **WorkManager** for scheduled/background work (reminders, backups)
- **DataStore Preferences** for app settings
- **AndroidX Biometric** for app lock
- **Argon2 (argon2kt)** and **jBCrypt** for password hashing and key derivation in the encrypted
  backup flow, and **Tink** to encrypt the stored backup password hash
- **Firebase** (Auth, Crashlytics, Analytics, Remote Config) & the **Google Drive API** for optional
  sign-in and cloud backup
- **Ktor** for networking with the Google APIs
- **Coil** for image loading
- **Compottie** for Lottie animations in onboarding and empty states
- **Kermit** for logging
- **Keval** for expression evaluation in the amount input field

## Getting Started

**1. Clone the repo**

```bash
git clone https://github.com/remi-naz/Oar.git
```

**2. Build** — open the project in Android Studio, or from the CLI:

```bash
./gradlew assembleInternalDebug
```

**3. Install** on a connected device / emulator:

```bash
./gradlew installInternalDebug
```

> [!NOTE]
> The build needs a `google-services.json` under `app/`, since Firebase / Google credentials
> aren't checked into the repo; without it the Google services Gradle plugin stops the build
> ("File google-services.json is missing"). Google sign-in and Drive backup also need it to point
> at a Firebase project set up for them.

## Documentation

| Document | What it covers |
|---|---|
| [CLAUDE.md](CLAUDE.md) | Instructions for AI coding agents (`AGENT-` rules); start here if you are one |
| [AGENTS.md](AGENTS.md) | Pointer to `CLAUDE.md` for other agent tools |
| [ARCHITECTURE.md](ARCHITECTURE.md) | Modules, layers, DI, navigation, database, background work, multiplatform rules, known gaps (`ARCH-` rules) |
| [UI_STANDARDS.md](UI_STANDARDS.md) | Theme and spacing, composable APIs, screens, top app bars, previews, accessibility (`UI-` rules) |
| [DEVELOPMENT_STANDARDS.md](DEVELOPMENT_STANDARDS.md) | Git, style, naming, strings, stored data, security, tests, verification, recipes (`DEV-` rules) |
| [TESTING.md](TESTING.md) | Test libraries, where tests live, commands and templates |
| [PRODUCT.md](PRODUCT.md) | Features, screens and data model as built today |
| [RELEASE.md](RELEASE.md) | Versioning, tags, signing, build types and Play Store deployment |
| [adr/](adr/README.md) | Architecture decision records |
| [KMP_MIGRATION_PLAN.md](KMP_MIGRATION_PLAN.md) | The Kotlin Multiplatform migration, phase by phase |

The `docs/` folder is the public GitHub Pages site (privacy policy and data deletion pages), not
developer documentation.

## Contributing

Contributions are welcome! To propose a change:

1. **Fork** the project
2. Create your feature branch — `git checkout -b feature/AmazingFeature`
3. Commit your changes — `git commit -m 'Add some AmazingFeature'`
4. Push to the branch — `git push origin feature/AmazingFeature`
5. Open a **Pull Request**

Every change follows [DEVELOPMENT_STANDARDS.md](DEVELOPMENT_STANDARDS.md) and
[ARCHITECTURE.md](ARCHITECTURE.md), and must pass the checks in `DEV-69` (see
[TESTING.md](TESTING.md)). Work for the multiplatform migration targets
`323-multiplatform-migration`, not `main`.

Found a bug or have an idea? [Open an issue](https://github.com/remi-naz/Oar/issues).

## Authors

- **Ridill** — *Android Developer* — <a href="https://github.com/remi-naz" target="_blank" rel="noopener noreferrer">@remi-naz</a>

---

<div align="center">

Built with care by <a href="https://github.com/remi-naz" target="_blank" rel="noopener noreferrer">Ridill</a> &nbsp;·&nbsp; <a href="https://remi-naz.github.io/Oar/privacy-policy.html" target="_blank" rel="noopener noreferrer">Privacy Policy</a> &nbsp;·&nbsp; <a href="https://remi-naz.github.io/Oar/data-deletion.html" target="_blank" rel="noopener noreferrer">Delete My Data</a>

</div>
