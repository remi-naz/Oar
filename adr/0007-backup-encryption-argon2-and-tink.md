# 0007. Argon2id backup encryption, and a Tink-encrypted secrets store

- **Status:** Accepted
- **Date:** 2026-08-01 (PR #143, Argon2id); 2026-11-04 (PR #270, Tink store)

## Context

Backups were encrypted with a scheme now called `LEGACY_BCRYPT_PBKDF2_CBC`. PR #143 ("Implement
Argon2id encryption and Keystore-backed hashing") added `ARGON2_GCM`. PR #270 moved the backup
encryption preferences into a DataStore encrypted with Tink. Neither commit records the reasons.
Code comments record two constraints: the Tink keyset name, master key URI and associated data
"must not change", and a password hash still stored with the legacy scheme makes the app ask for
a new password.

## Decision

New backups use `EncryptionScheme.ARGON2_GCM`; backups made with `LEGACY_BCRYPT_PBKDF2_CBC` still
restore. The scheme is stored with each backup in its Drive `appProperties`. Password hashes and
related secrets live in `backup_encryption_preferences`, a DataStore whose serializer encrypts
the file with Tink AEAD and a Keystore-wrapped keyset; a migration moves data from the old
plaintext `security_preferences` store.

## Consequences

- Both schemes must keep working for as long as old backups may exist.
- The crypto implementations (argon2kt, jBCrypt, Keystore, Tink) are Android or JVM only and stay
  in `app` (Phase 5 kept them behind interfaces).
- A corrupt secrets file is replaced with an empty one (`ARCHITECTURE.md` section 13, item 6).

## Related rules

`ARCH-71`, `ARCH-90`, `DEV-47`, `DEV-53`, `DEV-83`, `DEV-85`.
