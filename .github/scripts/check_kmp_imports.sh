#!/usr/bin/env bash
# KMP-migration ratchet: counts files that still use JVM/Android-only APIs and fails if any
# count goes UP versus .github/kmp-import-baseline.txt. Lower the baseline as phases land.
#
#   check_kmp_imports.sh          compare against baseline (CI)
#   check_kmp_imports.sh --update write current counts to the baseline
set -euo pipefail

cd "$(git rev-parse --show-toplevel)"
SRC="app/src/main"
BASELINE=".github/kmp-import-baseline.txt"

# Workers and receivers under domain/ that stay Android-only at their current class names:
# WorkManager's database, pending alarms and receiver enabled-state store those names, so moving
# them would break existing installs. They move to androidMain unchanged later.
ANDROID_ENTRY_POINTS=(
  budgetCycles/domain/cycleManager/CycleCatchUpWorker.kt
  budgetCycles/domain/cycleManager/CycleCompletionReceiver.kt
  moneyPiles/domain/pileReminder/PileReminderReceiver.kt
  moneyPiles/domain/pileReminder/RestorePileRemindersWorker.kt
  schedules/domain/scheduleReminder/MarkScheduleAsPaidActionReceiver.kt
  schedules/domain/scheduleReminder/RestoreScheduleRemindersWorker.kt
  schedules/domain/scheduleReminder/ScheduledPaymentReminderReceiver.kt
  settings/domain/appInit/BudgetCycleInitWorker.kt
  settings/domain/appInit/CurrencyInitWorker.kt
  settings/domain/appLock/AppLockReceiver.kt
  settings/domain/backup/workers/GDriveDataBackupWorker.kt
  settings/domain/backup/workers/GDriveDataDownloadWorker.kt
  settings/domain/backup/workers/GDriveDataRestoreWorker.kt
  settings/domain/backup/workers/RestoreBackupJobsWorker.kt
)
ENTRY_POINTS_REGEX="/oar/($(IFS='|'; echo "${ANDROID_ENTRY_POINTS[*]}"))$"

count() { # $1 = regex, $2 = optional path filter, $3 = optional path exclusion, $4 = optional root
  local files
  files=$(grep -rlE "$1" "${4:-$SRC}" --include='*.kt' 2>/dev/null || true)
  if [[ -n "${2:-}" ]]; then files=$(grep -E "$2" <<<"$files" || true); fi
  if [[ -n "${3:-}" ]]; then files=$(grep -vE "$3" <<<"$files" || true); fi
  if [[ -z "$files" ]]; then echo 0; else wc -l <<<"$files" | tr -d ' '; fi
}

current() {
  echo "java_time=$(count '^import java\.time\.')"
  echo "java_util_currency=$(count '^import java\.util\.Currency')"
  echo "hilt_dagger_inject=$(count '^import (dagger|javax\.inject|androidx\.hilt)\.')"
  echo "timber=$(count '^import timber\.')"
  echo "retrofit_okhttp=$(count '^import (retrofit2|okhttp3)\.')"
  echo "parcelize=$(count '^import (android\.os\.Parcelable|kotlinx\.parcelize)')"
  echo "android_in_domain=$(count '^import android\.' '/domain/' "$ENTRY_POINTS_REGEX")"
  echo "android_in_viewmodels=$(count '^import android\.' 'ViewModel\.kt$')"
  echo "support_sqlite=$(count '^import androidx\.sqlite\.db\.')"
  echo "android_only_ui_libs=$(count '^import (coil\.|com\.airbnb\.lottie)')"
  echo "jvm_crypto_in_domain=$(count '^import (javax\.crypto|java\.security)\.' '/domain/')"
  # Locale-aware text stays behind CurrencyInfoProvider, NumberFormatter and DateFormatter
  echo "jvm_locale_text_outside_data=$(count '^import java\.(text\.|util\.Locale)' '' '/data/')"
  # Shared code must build for every target; the compiler also enforces this for iOS
  echo "platform_imports_in_common_main=$(count '^import (android|java|javax)\.' '' '' 'shared/src/commonMain')"
}

if [[ "${1:-}" == "--update" ]]; then
  current > "$BASELINE"
  echo "Baseline written to $BASELINE"
  cat "$BASELINE"
  exit 0
fi

[[ -f "$BASELINE" ]] || { echo "Missing $BASELINE (run with --update)"; exit 1; }

fail=0
while IFS='=' read -r key now; do
  base=$(grep -E "^${key}=" "$BASELINE" | cut -d= -f2 || true)
  base=${base:-0}
  if (( now > base )); then
    echo "FAIL  $key: $now files (baseline $base). New usages of an API being migrated to KMP."
    fail=1
  elif (( now < base )); then
    echo "NOTE  $key: $now files (baseline $base). Run with --update to lock in the improvement."
  else
    echo "ok    $key: $now"
  fi
done < <(current)

exit $fail
