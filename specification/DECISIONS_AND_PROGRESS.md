# SpendLog — Decisions and progress

Last updated: 2027-01-01
Authoritative product specification: ../plan.md (revision 1.1, including reference SQL).
Project: C:\D\SpendLog. IDE: Android Studio.

## T01 — Requirements and technical baseline

**Status: IN_PROGRESS**

| Subtask | Status | Evidence / next action |
|---|---|---|
| T01.1 Device and SDK baseline | IN_PROGRESS | User reports Android 17. Project currently compiles/targets API 37, minSdk 24. Proposed product minimum is API 30; verify physical device via ADB and align during foundation. |
| T01.2 Toolchain, dependencies and licenses | IN_PROGRESS | Generated Android Studio starter builds. Keep observed versions; pin the Compose compiler, BOM, KSP/Room and security/OCR dependencies after compatibility and license checks. |
| T01.3 Threat model and schema review | IN_PROGRESS | Reference ledger schema and acceptance rules in plan.md; database encryption and bundled OCR candidates documented below. Prototype required before claiming release security or offline OCR. |
| T01.4 Repository and documentation | IN_PROGRESS | Existing Git repository on master; 37 untracked files before these notes, no staged or unstaged tracked changes reported. Plan present and progress record created. Initial commit not performed; review starter and ignore rules first. |

### Verified starter configuration

- Root project: SpendLog; module: app; namespace/application ID: com.example.spendlog (generated; confirm final ID before first release).
- Android Gradle plugin: 9.5.3; Gradle wrapper: 9.6.0 with distribution SHA-256.
- Java source/target compatibility: 11; daemon JVM criteria: 25. Actual daemon/runtime not separately inspected.
- Current compile SDK and target SDK: 37; current min SDK: 24.
- Starter dependencies: Core KTX 1.20.0, AppCompat 1.6.1, Material 1.10.0, JUnit 4.13.2, AndroidX test ext JUnit 1.3.0, Espresso 3.7.0.
- Kotlin support is built into AGP 9.x; do not blindly apply an additional Kotlin Android plugin. Compose compiler plugin and UI dependencies still need configuration.
- No launcher activity declared in manifest; no functional UI implemented yet.
- Manifest has no explicit Internet permission but merged release manifest not verified. Generated allowBackup=true must be corrected and extraction rules audited before storing real financial data.
- No backend, server, login or cloud dependency will be introduced.

### Dependency decisions (proposed, not installed)

- Keep native Kotlin + Compose Material 3. Select mutually compatible stable Compose compiler/AGP/KSP versions based on the actual installed toolchain; do not upgrade the successful starter unnecessarily.
- Room plus modern SQLCipher for Android is the candidate encrypted SQLite implementation. Validate Room adapter compatibility, native library ABI/page size, key lifecycle and licensing before marking encryption complete.
- Offline receipt text recognition: bundled ML Kit text recognition, not the dynamically downloaded Play Services variant. Confirm no unexpected network permission, test a fresh install in airplane mode; no auto-save from OCR.
- Store amounts in signed native/base minor units with checked arithmetic, rate snapshots and atomic ledger legs as specified in plan.md.
- Preserve user-owned starter files and do not change signing/package identity without review.

References:
- https://developer.android.com/build/migrate-to-built-in-kotlin
- https://github.com/sqlcipher/sqlcipher-android
- https://developers.google.com/ml-kit/vision/text-recognition/v2/android

### Verification history

| Date | Check | Result |
|---|---|---|
| 2027-01-01 | Android Studio IDE build of unchanged starter | PASS; isSuccess=true, problems=[] |
| 2027-01-01 | Project tree and Git status | PASS; plan.md exists, Gradle app scaffold present; existing Git repository, initial files untracked |
| 2027-01-01 | Inspect source manifest, app Gradle, version catalog and wrapper | PASS; mismatches recorded above |

No domain, database, security, Compose UI or Android device tests have been executed in this project yet.

## Next

1. Finish T01: verify physical device/SDK, settle minimum SDK and permanent application ID, establish dependency/license inventory and Git baseline.
2. T02: original Midnight Ledger design tokens and screen prototype review.
3. T03: Compose foundation, navigation, privacy-safe manifest/storage and encrypted DB proof of concept. Build and test after each accepted change.

All other milestones T02–T16 remain PLANNED. Do not mark them verified without evidence.
