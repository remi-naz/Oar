# Oar product description

What Oar does today on the `323-multiplatform-migration` branch: its features, its screens and
its data model. It describes only what is built. Anything planned is marked **Planned**. For
how the code is organised see [ARCHITECTURE.md](ARCHITECTURE.md); for why, see [adr/](adr/README.md).

## 1. What Oar is

Oar is a local-first Android app for tracking spending and budgets. Everything is stored on the
device; nothing leaves it unless the user signs in with Google and turns on the encrypted Google
Drive backup ([adr/0001](adr/0001-local-first-with-optional-encrypted-drive-backup.md)). The app
ships in English only (`localeFilters += "en"`). It runs on Android 10 (API 29) and later.

The app is being migrated to Kotlin Multiplatform. **Planned:** an iOS app. Today the shared code
only compiles for iOS; there is no iOS app (`ARCHITECTURE.md` section 13, item 9).

## 2. Features

### Transactions
- Record money going out (`OUT`, spending) or coming in (`IN`) with an amount, note, date and
  time, currency, optional tag and optional folder. Each transaction belongs to the budget cycle
  its date falls in.
- The amount field accepts arithmetic expressions (for example `120+35`), evaluated by
  `ExpEvalService`.
- A transaction can be **excluded**, so it is kept but left out of totals.
- All Transactions: search, filter by type, tags and cycle, show or hide excluded ones, and
  multi-select to delete, change cycle, assign or remove a tag, exclude or include, add to or
  remove from a folder, or aggregate the selected transactions together.
- Paged with keyset paging ([adr/0006](adr/0006-keyset-paging.md)).

### Budget cycles
- Spending is tracked against a budget per cycle. A cycle has a start and end date, a budget
  and a currency.
- A cycle starts on the first day, the last day or a chosen day of the month
  (`CycleStartDayType`) and lasts a number of weeks or months (`CycleDurationUnit`).
- When a cycle ends, `CycleCompletionReceiver` and `CycleCatchUpWorker` start the next one and
  notify the user. The user can also complete the active cycle early from the cycle history.
- The budget and the cycle's currency can be changed from Settings.

### Dashboard
- The home screen shows the active cycle's balance, spent amount and budget used, this cycle's
  transactions, the schedules due this month (with a "mark as paid" action), the signed-in
  account, and entry points to the other features, including money piles.

### Statistics
- Cards for a chosen cycle and currency: a summary, a donut chart of spending by tag
  (`TAG_DONUT`) and stat tiles (`STAT_TILES`). Cards can be reordered, hidden and made compact;
  the layout is stored in `statistics_card_table`. Excluded transactions can be included.

### Tags
- Coloured labels for transactions, which can be excluded as a whole. Tag search is fuzzy
  (trigram and edit-distance matching, `FuzzyTagScorer`).
- Multi-select to delete.

### Folders
- Groups of transactions across cycles (for example a trip), with their own totals per cycle.
- A folder can be excluded, archived and unarchived. Deleting a folder can keep or delete its
  transactions.

### Schedules
- Planned payments or income that repeat (`NO_REPEAT`, `WEEKLY`, `MONTHLY`, `BI_MONTHLY`,
  `YEARLY`). A reminder notification is shown when one is due, with a "mark as paid" action that
  records the transaction.
- Reminders are set with exact alarms and restored after reboot, time or time-zone change and
  restore.

### Money piles
- Savings pots with a name, icon, colour, currency and optional target amount and date.
- Contribution mode: `FROM_BALANCE` (money moved into the pile comes out of the cycle's budget as
  a linked transaction) or `TRACK_ONLY` (the pile only tracks the amount).
- Optional reminders (`WEEKLY`, `MONTHLY`, `BI_MONTHLY`, `YEARLY`) that either remind the user
  (`REMIND`) or add the amount automatically (`AUTO_ADD`).
- Move funds in and out, lock contributions, see the history, and sweep out what is left (with an
  optional linked transaction). Deleting a pile asks for confirmation.

### Onboarding
- First run: notification permission, optional Google sign-in, checking for and restoring a
  backup (asks for the backup password), then setting the first budget.

### Settings
- Appearance: theme (`SYSTEM_DEFAULT`, `LIGHT`, `DARK`) and dynamic colours on Android 12+.
- Budget and currency of the active cycle; cycle history.
- Google account: sign in, sign out (keep or clear local data).
- Backup: interval (`DAILY`, `WEEKLY`, `MANUAL`), back up now, backup password (set, change,
  "forgot password").
- Security: app lock with weak biometrics or the device credential (PIN, pattern, password), auto-lock after `IMMEDIATELY`,
  5 seconds, 30 seconds or 1 minute in the background; screen security (`FLAG_SECURE`, which
  blocks screenshots and blanks the app in Recents); a prompt for the exact-alarm permission.
- Help: export the app's redacted logs.
- Links to the website and privacy policy, whose URLs come from Remote Config.

### Backup and restore
- Encrypted with the user's password (Argon2id + AES-GCM for new backups; old
  bcrypt/PBKDF2/CBC backups still restore) and stored in the user's Drive app data folder
  ([adr/0007](adr/0007-backup-encryption-argon2-and-tink.md)).
- Scheduled by `GDriveDataBackupWorker`; restore downloads and restores through
  `GDriveDataDownloadWorker` and `GDriveDataRestoreWorker`, then restores reminders and jobs.

### Other
- Launcher shortcut "Add new transaction" (see `ARCHITECTURE.md` section 13, item 7).
- Push messages through Firebase Cloud Messaging can ask the app to refresh Remote Config.
- Account deletion exists in the auth layer behind the Remote Config flag
  `deleteAccountFeatureEnabled`, but no screen on this branch calls it.

## 3. Screens

Each screen is a route in `core/ui/navigation/OarNavKeys.kt`. Sheets are shown as bottom sheets.

| Route | Screen | Kind |
|---|---|---|
| `OnboardingRoute` | Onboarding pages | Screen |
| `DashboardRoute` | Home | Screen (start) |
| `AddEditTransactionRoute` | Add or edit a transaction | Screen |
| `AllTransactionsRoute` | All transactions with search and filters | Screen |
| `StatisticsRoute` | Statistics cards | Screen |
| `AllFoldersRoute` | All folders | Screen |
| `FolderDetailsRoute` | One folder and its transactions | Screen |
| `AddEditFolderSheetRoute` | Add or edit a folder | Sheet |
| `FolderSelectionSheetRoute` | Pick a folder | Sheet |
| `AllTagsRoute` | All tags | Screen |
| `AddEditTagSheetRoute` | Add or edit a tag | Sheet |
| `TagSelectionSheetRoute` | Pick a tag | Sheet |
| `AllSchedulesRoute` | All schedules | Screen |
| `AddEditScheduleRoute` | Add or edit a schedule | Screen |
| `AllMoneyPilesRoute` | All money piles | Screen |
| `MoneyPileDetailsRoute` | One pile and its history | Screen |
| `AddEditMoneyPileRoute` | Add or edit a pile | Screen |
| `MoneyPileFundMovementRoute` | Move funds in or out of a pile | Screen |
| `PileSweepOutConfirmationSheetRoute` | Confirm sweeping out a pile | Sheet |
| `SettingsRoute` | Settings | Screen |
| `UpdateBudgetSheetRoute` | Change the cycle budget | Sheet |
| `BackupSettingsRoute` | Backup settings | Screen |
| `BackupEncryptionRoute` | Backup password | Screen |
| `SecuritySettingsRoute` | App lock and screen security | Screen |
| `HelpRoute` | Help and log export | Screen |
| `BudgetCyclesRoute` | Cycle history | Screen |
| `CurrencySelectionSheetRoute` | Pick a currency | Sheet |
| `CycleSelectionSheetRoute` | Pick a cycle | Sheet |

Notifications and the shortcut open screens through `OarDeepLink`: add/edit transaction, all
schedules, backup settings, a money pile's details and all money piles.

## 4. Data model

The database is `OarDatabase` (Room, version 14). All date-times are stored as UTC instant
strings and shown in local time ([adr/0004](adr/0004-utc-instants-on-disk-local-time-in-code.md)).
Amounts are `Double` with their own currency code; there is no currency conversion
([adr/0003](adr/0003-money-stored-per-row-with-currency-code.md)).

### Tables

| Table | What it holds | Main columns |
|---|---|---|
| `transaction_table` | Transactions | `id`, `note`, `amount`, `currency_code`, `timestamp`, `type` (`FundMovement`), `is_excluded`, `cycle_id` → budget cycle, `tag_id` → tag, `folder_id` → folder, `schedule_id` → schedule |
| `budget_cycle_table` | Budget cycles | `id`, `start_date`, `end_date`, `budget`, `currency_code` |
| `tag_table` | Tags | `id`, `name`, `color_code`, `created_timestamp`, `is_excluded` |
| `folder_table` | Folders | `id`, `name`, `created_timestamp`, `is_excluded`, `archived_timestamp` |
| `schedules_table` | Schedules | `id`, `amount`, `note`, `currency_code`, `type`, `tag_id`, `folder_id`, `repetition`, `last_payment_timestamp`, `next_payment_timestamp`, `original_due_date` |
| `money_pile_table` | Money piles | `id`, `name`, `icon`, `color`, `contribution_mode`, `reminder_cadence`, `reminder_behavior`, `reminder_amount`, `locked`, `currency_code`, `target_amount`, `target_remaining_amount`, `target_date`, `created_timestamp`, `completion_timestamp`, `next_reminder_timestamp` |
| `money_pile_transactions_table` | Pile fund movements | `id`, `pile_id` → pile (cascade delete), linked transaction (set null on delete), `amount`, `movement`, `contribution_source` (`STARTER`, `AUTO`, `MANUAL`, `SWEEP_OUT`), `created_timestamp`, `locked` |
| `config_table` | Key-value app config | `config_key`, `config_value` (`ConfigKey`: backup interval, cycle budget, currency, start day, duration, active cycle id) |
| `currency_list_table` | Currencies for search | `currency_code`, `display_name` |
| `statistics_card_table` | Statistics layout | `card_id` (`StatisticsCard` name), `position`, `is_visible`, `is_compact` |
| `tag_trigram` | Trigram index for fuzzy tag search | → tag (cascade delete) |
| `transaction_fts`, `tag_fts`, `folder_fts`, `money_pile_fts` | Full-text search indexes | |

Views: `transaction_details_view`, `budget_cycle_details_view`, `money_pile_aggregate_view`.

Enums are stored by their constant names (`DEV-46`). The exact schema of every version is in
`shared/schemas/dev.ridill.oar.core.data.db.OarDatabase/<version>.json`.

### Other stored data

| Store | What it holds |
|---|---|
| DataStore `preferences` | Theme, dynamic colours, onboarding done, last backup time, backup error, app lock settings, screen security, show-excluded option, Remote Config refresh flag |
| DataStore `anim_preferences` | Whether swipe-action previews on list items have been shown |
| DataStore `backup_encryption_preferences` (Tink-encrypted) | Backup password hash, its salt and the `EncryptionScheme` it was made with |
| WorkManager | Backup, restore, init and catch-up work, by unique name |
| Alarms | Schedule, pile and cycle reminders; app lock |
| Google Drive app data folder | Encrypted backup file and its `appProperties` |

Drive access tokens are not stored: they are fetched from Play Services when needed.
`OarApplication` deletes the old `access_token_preferences` store left by earlier versions.

The DataStore file names and keys and the work names are listed in `ARCHITECTURE.md` sections 8
and 9 and must never change (`DEV-43` to `DEV-45`).
