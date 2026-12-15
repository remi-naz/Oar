# 0001. Local-first storage with optional encrypted Google Drive backup

- **Status:** Accepted
- **Date:** 2025-05-21 (first code upload; the principle is written down in the README revamp of
  2026-07-08 and the privacy policy effective 2026-07-08)

## Context

Oar holds people's income, spending and budgets. The README calls "local-first" the guiding
principle: "everything lives on your device unless you choose to turn on backup", with no account
needed to start. The privacy policy (`docs/privacy-policy.html`) says the data never leaves the
device unless the user turns on Google Drive backup, and that the backup is encrypted with the
user's password before upload into the Drive "app data folder", which other apps and the developer
cannot read.

## Decision

All user data is stored on the device (Room and DataStore). The only way data leaves the device is
the optional Drive backup, which the user turns on by signing in with Google. Backups are
encrypted on the device with a password the user chooses. Android's own backup is off
(`android:allowBackup="false"`).

## Consequences

- Losing the phone without a backup loses the data; there is no server copy.
- The backup format and encryption must keep working across versions (0007).
- Any new network call, analytics or Firebase feature changes this decision and needs approval.
- Firebase Crashlytics and Remote Config are used for diagnostics and configuration, as the
  privacy policy describes. Firebase Analytics is linked; see `ARCHITECTURE.md` section 13,
  item 17.

## Related rules

`DEV-50`, `DEV-51`, `DEV-52`, `DEV-47`, `DEV-85`, `ARCH-90`, `ARCH-71`.
