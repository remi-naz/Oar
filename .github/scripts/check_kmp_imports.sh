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

count() { # $1 = regex, $2 = optional path filter (grep -E on file path)
  local files
  files=$(grep -rlE "$1" "$SRC" --include='*.kt' || true)
  if [[ -n "${2:-}" ]]; then files=$(grep -E "$2" <<<"$files" || true); fi
  if [[ -z "$files" ]]; then echo 0; else wc -l <<<"$files" | tr -d ' '; fi
}

current() {
  echo "java_time=$(count '^import java\.time\.')"
  echo "java_util_currency=$(count '^import java\.util\.Currency')"
  echo "hilt_dagger_inject=$(count '^import (dagger|javax\.inject|androidx\.hilt)\.')"
  echo "timber=$(count '^import timber\.')"
  echo "retrofit_okhttp=$(count '^import (retrofit2|okhttp3)\.')"
  echo "parcelize=$(count '^import (android\.os\.Parcelable|kotlinx\.parcelize)')"
  echo "android_in_domain=$(count '^import android\.' '/domain/')"
  echo "support_sqlite=$(count '^import androidx\.sqlite\.db\.')"
  echo "jvm_crypto_in_domain=$(count '^import (javax\.crypto|java\.security)\.' '/domain/')"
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
