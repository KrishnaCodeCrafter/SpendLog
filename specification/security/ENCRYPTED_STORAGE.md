# Encrypted storage foundation — T03.3

## Scope

Room 2.8.5 and SQLCipher Community Android 4.22.0 with SQLite 2.7.0 are pinned. The native Room adapter is shared application code; the only current Room schema is an Android instrumented proof fixture. It must never store user transactions. T04 will define and export the real Room schema, migration chain, repositories and singleton ownership. No key, database or financial record is created at app startup in this milestone.

## Key envelope contract (v1)

- A separate random 32-byte passphrase per database name is generated locally with SecureRandom. An AndroidKeyStore AES-256 key under the database-specific alias wraps it using AES-GCM, provider-generated 12-byte IV, 128-bit authentication tag and associated data binding app identity, database name and envelope version.
- A fixed 64-byte binary envelope consists of four version/magic bytes, 12 IV bytes, 32 encrypted bytes and 16 authentication-tag bytes. Raw passphrases are never stored in DataStore or filesystem. The envelope is in the app's no-backup directory, with AtomicFile write/verification and a process-wide monitor; only single-process access is supported.
- Missing envelope with an existing DB, WAL, SHM, journal or interrupted envelope write fails closed. Existing envelope with missing Keystore alias, invalid length/version/authentication tag or I/O failure fails closed. No automated deletion, key reset, re-key or plaintext fallback.
- If a first-write alias survives without an envelope and no database artifacts exist, reuse that alias to wrap a new random passphrase. If an unfinished envelope write exists, stop rather than silently overwrite. A fresh install can generate a key; restore or key loss requires a separate explicit recovery flow.
- The factory uses the SQLCipher SQLiteOpenHelper with a preserving DatabaseErrorHandler and rejects destructive delete callbacks; forward Room callbacks, no destructive migration. Room is eagerly opened and must return a nonempty cipher_version. The returned EncryptedRoom owns the passphrase until close. The Java byte array is cleared on close or open failure, but no guarantee is made about native/provider copies or a compromised process. No passphrase logging.

## Acceptance and follow-up

- Synthetic tests: keyed creation/reopen; SQLCipher cipher_version; plaintext search of main DB/WAL; ordinary SQLite reader failure; wrong passphrase; missing/tampered envelope; missing alias; corrupt database readability failure without replacement; orphaned WAL prevention. Unique fixture names and aliases are cleaned up only by tests.
- T04 must add real schema, transactional golden tests and migrations; never open DB on main thread. Add exclusive ownership to repository/DI, restore staging and process-death recovery checks, logging audit, migration failure and WAL crash consistency tests before accepting real records.
- The T03.3 authenticated UI gate foundation is described in APPLICATION_LOCK.md. The database wrapping key does not require per-use user authentication: UI authentication and local storage encryption have separate purposes. Lock preferences fail closed on read failure, start locked when enabled, use Android system biometric/device credential prompt, relock on background, and never store or ask for a PIN in SpendLog. Real device authentication acceptance, T12 expansion, full backup/export and key-loss recovery remain later milestones.
- Android emulator is not proof of hardware-backed Keystore, real-device biometric behavior or 16KB runtime support. Verify native ABIs/page alignment, notices, dependency locks and actual Android 17 device in later acceptance. No claim of protection against rooted/compromised OS or process memory access.

## Upstream references

- Room releases: https://developer.android.com/jetpack/androidx/releases/room
- SQLCipher Android integration and license: https://github.com/sqlcipher/sqlcipher-android and https://www.zetetic.net/sqlcipher/license/
- Android Keystore: https://developer.android.com/privacy-and-security/keystore
- AtomicFile: https://developer.android.com/reference/android/util/AtomicFile
