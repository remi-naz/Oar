# 0009. AlarmManager timer for app lock

- **Status:** Accepted
- **Date:** 2026-11-09 (PR #302)

## Context

App lock used a foreground service to lock the app after a time in the background. PR #302
("replace app lock foreground service with AlarmManager timer") replaced it. The commit records
no reason. The code comment on `AlarmManagerAppLockScheduler` says it uses an exact alarm when the
exact-alarm permission is available, "so short intervals are honoured", and an inexact,
idle-safe alarm otherwise.

## Decision

`AppLockScheduler` (`shared` interface) is implemented by `AlarmManagerAppLockScheduler` in
`app`, and `AppLockReceiver` locks the app when the alarm fires.

## Consequences

- `AppLockReceiver` is stored by name like the other receivers.
- Without the exact-alarm permission, the lock can fire later than the chosen interval.

## Related rules

`ARCH-80`, `ARCH-81`, `DEV-43`, `DEV-53`.
