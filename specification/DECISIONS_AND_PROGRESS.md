# SpendLog — Decisions and progress

Last updated: 2027-01-01
Authoritative product specification: ../plan.md (revision 1.2, including reference SQL).
Project: C:\D\SpendLog. IDE: Android Studio.

## T01 — Requirements and technical baseline

**Status: BASELINE VERIFIED — physical-device confirmation deferred to T12 by user decision.**

| Subtask | Status | Evidence / next action |
|---|---|---|
| T01.1 Device and SDK baseline | VERIFIED (emulator); physical DEFERRED | API 37 compile/target and minimum API 30 configured; Android 17 API 37 emulator verified. User explicitly deferred physical device acceptance to T12 on 2027-01-01. |
| T01.2 Toolchain, dependencies and licenses | VERIFIED (current foundation) | AGP/Gradle/JBR baseline and actual compiler/KSP and transitive dependencies verified with strict checks in T03.1/T03.4; runtime license inventory complete at POM level. Future libraries and complete distribution notices remain release gates. |
| T01.3 Threat model and schema review | VERIFIED (specification review) | Reference SQL and ledger contracts reviewed against domain invariants; security and OCR implementation proof remains T03/T11–T13. |
| T01.4 Repository and documentation | VERIFIED | Initial local commit 17bd139 appeared during the session. README, Gradle helper, ignore rules and updated plan are tracked; Git author configured, no other outstanding changes at review. |

### Verified starter configuration

- Root project: SpendLog; module: app; namespace/application ID: com.example.spendlog (generated; confirm final ID before first release).
- Android Gradle plugin: 9.5.3; Gradle wrapper: 9.6.0 with distribution SHA-256.
- Java source/target compatibility: 11; verified Gradle launcher and daemon use Android Studio JetBrains JDK 25.0.4.1. Gradle's embedded Kotlin 2.3.21 is not proof of the AGP Kotlin compiler version.
- Current compile SDK and target SDK: 37; min SDK aligned to 30 (Android 11); build passed after alignment.
- Starter dependencies: Core KTX 1.20.0, AppCompat 1.6.1, Material 1.10.0, JUnit 4.13.2, AndroidX test ext JUnit 1.3.0, Espresso 3.7.0.
- Kotlin support is built into AGP 9.x; do not blindly apply an additional Kotlin Android plugin. Compose compiler plugin and UI dependencies still need configuration.
- No launcher activity declared in manifest; no functional UI implemented yet.
- Manifest has no explicit Internet permission but merged release manifest not verified. Generated allowBackup=true must be corrected and extraction rules audited before storing real financial data.
- No backend, server, login or cloud dependency will be introduced.

### Dependency decisions (proposed, not installed)

- Keep native Kotlin + Compose Material 3. Select mutually compatible stable Compose compiler/AGP/KSP versions based on the actual installed toolchain; do not upgrade the successful starter unnecessarily.
- Room plus modern SQLCipher for Android is the candidate encrypted SQLite implementation. Validate Room adapter compatibility, native library ABI/page size, key lifecycle and licensing before marking encryption complete.
- Offline receipt recognition: **Tesseract4Android with bundled English traineddata** is the primary candidate (optional Hindi later). ML Kit has been excluded because its published privacy terms describe metrics and occasional server contact, conflicting with zero telemetry. No runtime downloads. Validate native ABI/page alignment, APK size, model checksums, license notices and offline receipt quality before adoption.
- Store amounts in signed native/base minor units with checked arithmetic, rate snapshots and atomic ledger legs as specified in plan.md.
- Preserve user-owned starter files and do not change signing/package identity without review.

References:
- https://developer.android.com/build/migrate-to-built-in-kotlin
- https://github.com/sqlcipher/sqlcipher-android
- https://developers.google.com/ml-kit/vision/text-recognition/v2/android
- https://developers.google.com/ml-kit/terms
- https://github.com/adaptech-cz/Tesseract4Android
- https://github.com/tesseract-ocr/tessdata_fast
- https://developer.android.com/develop/ui/compose/bom
- https://developer.android.com/jetpack/androidx/releases/room
- https://github.com/sqlcipher/sqlcipher-android/blob/master/LICENSE

### T01 dependency and security review

| Component | Baseline selection / license action | Acceptance check |
|---|---|---|
| AGP / Gradle | Keep 9.5.3 / 9.6.0 and wrapper checksum | IDE build and wrapper --version verified |
| Kotlin / Compose | AGP built-in Kotlin; compiler plugin must match actual Kotlin compiler, not Gradle embedded Kotlin. Candidate Compose BOM 2026.09.00, stable Material 3; AndroidX license notices | Verify resolved catalog with T03 compile + UI test |
| Room / KSP | Candidate Room 2.8.5 with KSP and exported schema; no destructive fallback | Verify compatible KSP and encrypted adapter with migration test |
| SQLCipher | Community Android candidate 4.22.0; upstream BSD-style license requires notices, inspect packaged transitive licenses | Test Room 2 SupportOpenHelperFactory, keystore-wrapped key, native ABI and encrypted file |
| OCR | Tesseract4Android / tessdata_fast English, Apache-2.0 upstream; audit bundled native components separately | Pin artifact/checksum and license inventory, test native library alignment and airplane-mode receipt recognition; no remote metrics |
| Other app components | Activity/Navigation Compose, Lifecycle, Coroutines, Hilt, DataStore, CameraX, WorkManager, AndroidX Biometric; local PdfDocument/SAF/Keystore | Pin only approved dependencies when introduced; record direct/transitive versions and notices, manifest and traffic audit |

Version candidates are documented sources, not yet installed or resolved in this project. The successful starter remains on its existing toolchain. No paid/runtime service planned. Reject dynamic versions, unverified dependencies, or telemetry SDKs. Native dependencies need 16 KB page size/ABI smoke tests. No need to fetch unapproved dependencies during this baseline milestone.

### Ledger schema / threat review

- Reference SQL already passed the golden SQLite test in the specification preparation. It is not a Room migration. Enforce account-leg cardinality/sign/currency, category kind and hierarchy, refund limits and original valuation, matching linked transfer fee, recurrence identity and occurrence state through atomic domain-service writes; SQL alone cannot enforce cross-table invariants.
- Check date parsing, UUID/decimal rate bounds, aggregate overflow, budget scope overlap and restore/deletion dependencies before commit. Add negative tests; never silently cascade away financial history.
- Device sandbox and encrypted database/receipts, Keystore key lifecycle, no Internet permission or telemetry (including transitive dependencies), explicit backup/restore only, secure notification/widget/lock paths. Disable default OS backup and audit extraction rules at T03 before storage begins.
- Backup replacement must be staged, authenticated, bounded and rollback-safe. No passwords or real financial fixtures in source/Git. No security or release claim until physical/airplane-mode testing.

### Reproducible development baseline

Created README.md and scripts/gradle-local.ps1. The helper discovers Android Studio's JBR when JAVA_HOME is unset, without persistent environment changes. The CLI wrapper can run while Android Studio is open. Root ignore rules now exclude IDE-local config, build artifacts, local signing keys/passwords, personal backups and local expense data; retain only synthetic fixtures.

### Verification history

| Date | Check | Result |
|---|---|---|
| 2027-01-01 | Android Studio IDE build of unchanged starter | PASS; isSuccess=true, problems=[] |
| 2027-01-01 | Project tree and Git status | PASS; plan.md exists, Gradle app scaffold present; existing Git repository, initial files untracked |
| 2027-01-01 | Inspect source manifest, app Gradle, version catalog and wrapper | PASS; mismatches recorded above |
| 2027-01-01 | Git log and physical device discovery | Initial branch has no commits; adb devices reports no connected device |
| 2027-01-01 | Gradle wrapper with Android Studio JBR | PASS; Gradle 9.6.0, JBR 25.0.4.1; no global JAVA_HOME change |
| 2027-01-01 | Pre-alignment CLI unit tests and assembleDebug --offline | PASS; BUILD SUCCESSFUL, cached/up-to-date tasks. Combined lint run timed out, lint result unverified. |
| 2027-01-01 | Android Studio build after SDK minimum changed to 30 | PASS; isSuccess=true, problems=[] |
| 2027-01-01 | PowerShell helper unit-test/debug build after SDK alignment | Helper invoked Gradle and unit test task reached UP-TO-DATE; command timed out during packaging. Final CLI exit and lint still unverified. IDE build above passed. |
| 2027-01-01 | PowerShell helper --version; Git ignore checks | PASS; helper exited zero using bundled JBR. Local properties, IDE config, build directory, signing key, test private DB/backup/export paths correctly ignored. |
| 2027-01-01 | Git baseline review | Initial commit 17bd139, tracked README/plan/helper/app Gradle/progress; only progress record modified before this update. |

No domain, database, security, Compose UI or Android device tests have been executed in this project yet.

## T02 — Design system and screen prototypes

**Status: VERIFIED — Midnight Ledger design approved by Krishna on 2027-01-01.**

| Subtask | Status | Evidence |
|---|---|---|
| T02.1 Midnight Ledger design tokens | VERIFIED (design baseline) | specification/design/DESIGN_SYSTEM.md; AMOLED/light tokens, typography, geometry, components, contrast pairs and state rules documented. |
| T02.2 Screen wireframes S01–S47 | VERIFIED (design scope) | SCREEN_WIREFRAMES.md and 47 distinct prototype routes; 18 interactive/higher-fidelity screens, 29 structural wireframes. |
| T02.3 Clickable entry → history → analytics | VERIFIED (prototype) | prototype.html: calculator, save, category/account, expense/income/transfer, history, period analytics, daily average, drill-down, delete/restore; synthetic in-memory ledger only. |
| T02.4 Empty/error/large-font states | VERIFIED (prototype review) | Empty/retry demo, 200% text and both themes; document permission/destructive/archived/lock states; sample contrast review, browser checks and visual inspection. Native TalkBack/layout audit pending later phases. |
| T02.5 User approval | VERIFIED | User explicitly approved Midnight Ledger and instructed completion of T02 and progression to T03 on 2027-01-01. |

### T02 verification on 2027-01-01

- Node prototype smoke suite: eight groups passed on both scratch and connected Windows project.
- Microsoft Edge headless final QA: 57 assertions passed, including 47 route horizontal fits, click calculator/save/history/analytics/averages, narrow-shell fit and footer non-overlap. Reproducible browser-qa.ps1 supplied.
- Re-ran the checked-in PowerShell browser QA script: PASS, 57 assertions (ASCII Unicode escapes preserve currency string checks in Windows PowerShell). Android Studio build after design-file edits: PASS, isSuccess=true, problems=[].
- Inspected dark home, entry and light analytics screenshots. Corrected narrow review controls and sticky Save overlay; final entry has numeric keypad before optional notes, separate Save footer. Longer screens intentionally scroll.
- Demo date 31 December 2026; golden fixture gross ₹1,100, refunds ₹100, net ₹1,000, average ₹32.26 over 31 days. Record ₹250 → net ₹1,250 and average ₹40.32; weekly example includes zero-spend elapsed days. No real data, persistence, backend, OCR, security lock, import/export or native app logic.
- No Gradle dependency, Android app code, or package/signing identity modifications in T02.

## T03 — Native application foundation

**Status: VERIFIED — T03 foundation closed on 2027-01-01. User approved emulator-based acceptance and deferred physical-device acceptance to T12.**

| Subtask | Status | Evidence / remaining work |
|---|---|---|
| T03.1 Gradle/module scaffold | VERIFIED (foundation scope) | Existing single app module and pinned dependencies retained; Java 17 target; SDK 37/37/30 and Build Tools 36.0.0. Strict dependency locks and SHA-256 verification pass the offline build/test/lint tasks. Release runtime license inventory covers 144 coordinates; final bundled notices remain a distribution gate. |
| T03.2 Compose theme/navigation/DI | VERIFIED (foundation scope) | Native NavHost, Hilt Application/Activity injection, DataStore appearance preference, Midnight Ledger dark/light theme; empty Home/History/Add/Analytics/Budgets/Accounts/Settings surfaces. Native navigation and theme restoration tests PASS on emulator. Full screens, accessibility and financial flows follow later milestones. |
| T03.3 Lock shell/encrypted Room feasibility | VERIFIED (foundation scope) | Keystore-wrapped passphrase and preserving SQLCipher factory, synthetic Room schema only; seven encrypted-storage tests PASS. Native optional lock gate/system prompt wired, nine lock-state JVM tests and two API 37 emulator lock-screen tests PASS. Real enrolled-credential acceptance, T12 security expansion and production ledger integration pending. |
| T03.4 CI/reproducible tasks | VERIFIED (local foundation; hosted run pending) | End-to-end verify-local.ps1 PASS, including strict offline unit/debug/release lint and all three APK assemblies, 10 JVM tests, zero lint issues in both variants, both app APK audits, and 15/15 emulator tests in airplane mode. Manual-only CI configured with pinned actions; hosted run is not claimed. |
| T03.5 Manifest audit | VERIFIED (foundation scope) | Source, both merged manifests, both packaged APKs and installed target debug app audited. Seven negative fixtures rejected. Explicit offline cold launch and 18/18 instrumentation tests PASS, airplane mode on, Wi-Fi off, no active default network. Real-device acceptance deferred to T12. |

### Verification on 2027-01-01

- Android Studio build of Compose shell: PASS, no problems. CLI Kotlin compilation and debug APK assembly: PASS after development dependency resolution; cached offline repeat with configuration cache: PASS.
- Starter JVM test suite: 1 test, zero failures/errors. This is not a ledger or UI smoke test. Debug APK from app/build/outputs/apk/debug/app-debug.apk (27,859,401 bytes).
- scripts/audit-privacy.ps1: source and merged-debug manifest checks PASS; synthetic Internet-permission injection rejected. aapt dump permissions on APK lists only app-specific signature permission DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION; no INTERNET or ACCESS_NETWORK_STATE.
- Removed unnecessary external profile-installer benchmark receiver; normal startup initializer retained. Manifest merger warns that network removal markers match no current dependencies (intentional defense in depth); debug packaging retained an unstripped AndroidX graphics native library.
- Existing app identity com.example.spendlog retained until permanent identity is agreed. On-device launch, actual rendering, accessibility, encrypted Room, optional lock, lint and final dependency verification are not yet accepted. No ADB device was connected at discovery.
- The shell intentionally shows no sample financial data, saves no transactions, and does not represent a working ledger. Theme state is saved across activity recreation but not persistently stored yet; native charts, calculator and delete/restore follow later ledger milestones.

### T03 continuation — Navigation Compose and device smoke

- Navigation Compose 2.9.8 replaces the manual destination/previous state. NavHost owns back stack and saved tab state, and nonfunctional entry remains disabled. Three native Compose UI tests cover add/back, analytics period, and accounts/settings; the existing application-context smoke remains.
- The configured Medium_Phone_API_37.0 AVD was started without wiping or resetting data. ADB emulator-5554 reported boot completed and SDK 37.
- Android Studio build PASS; debug application and instrumentation APK assembly PASS in offline Gradle mode after first dependency resolution. The combined connected-test Gradle task hit a terminal timeout during packaging, so both APKs were installed on the emulator with adb and the AndroidJUnitRunner invoked directly. All four tests passed (7.114s), while airplane mode was enabled; previous airplane-mode setting restored. Physical-phone acceptance still pending.
- Hilt 2.59.2 / KSP 2.3.6, Java 17 target, and DataStore Preferences 1.2.1 integrated. Android Studio build PASS; both app and test APKs assembled with offline Gradle after first dependency resolution. Initial long terminal commands timed out during packaging; cached retries succeeded. Appearance store contains only a non-financial dark-mode preference.
- Added appearance restoration test and independent synthetic Android Keystore AES-GCM test. All six instrumented tests PASS on API 37 emulator in airplane mode, 10.025s; theme change survives activity recreation, Keystore round-trip matches random 32-byte test secret and tampered ciphertext is rejected. Test alias removed, transient plaintext arrays cleared; prior theme/network state restored. Repeat with scripts/test-emulator.ps1 -Serial emulator-5554 after assembling both APKs.
- Latest offline JVM unit-test task PASS; aapt APK permission dump confirms only the app-specific signature permission. Updated merged debug manifest audit PASS: no network permissions, automatic backup disabled, only launcher exported. Latest debug APK is 31,300,404 bytes. Room/SQLCipher, production key envelope lifecycle, actual authenticated lock, physical-device acceptance, full lint and release dependency audit remain pending.

### T03.3 continuation — encrypted Room proof

- Integrated Room 2.8.5, SQLite 2.7.0, SQLCipher Community Android 4.22.0 with KSP; artifact POM verifies coordinates and upstream license URL. Four packaged candidate ABIs were inspected in the SQLCipher AAR. License notices and physical-device verification remain release gates.
- DatabaseKeyEnvelope uses a random 32-byte passphrase, Keystore AES-256/GCM, database-bound associated data, versioned fixed-size AtomicFile envelope in private no-backup storage and fail-closed missing/tampered key checks. EncryptedRoom forces keyed SQLCipher open, validates cipher_version, clears owned passphrase on close/failure. PreservingSqlCipherFactory supplies a non-destructive error handler and rejects deletion callbacks rather than relying on the library default. No real ledger/schema or key created at app startup.
- Initial IDE compiler identified platform AtomicFile.exists incompatibility, corrected by checking base/legacy backup paths. Final Android Studio build PASS, KSP/test compilation and both debug APK builds PASS (cached offline retries after initial terminal packaging timeouts). API 37 emulator booted without wipe, page size 4096 bytes.
- Full instrumented suite PASS, 13/13 tests, 14.945s, airplane mode enabled and restored. Seven added synthetic Room tests verify encrypted create/reopen, main/WAL plaintext marker absence, ordinary SQLite reader rejection, wrong passphrase with correct-key recovery, tampered envelope, missing envelope/alias, corruption without deletion, and orphaned WAL rejection. Original financial data not accessed; unique fixture aliases/files cleaned up.
- Source/merged debug manifest and aapt permission audit PASS, no Internet or network-state permission; only app-specific signature permission. zipalign -c -P 16 4 PASS; direct ELF program-header checks of all 12 packaged native libraries across four ABIs found minimum PT_LOAD alignment 16384. These are static checks; 16 KB runtime acceptance remains pending. Debug APK size 40,002,628 bytes. Offline JVM test task PASS.
- See specification/security/ENCRYPTED_STORAGE.md for key format, ownership, recovery and limitations. This is a tested feasibility adapter, not a production database, backup, migration or security release claim. Actual biometric/device credential gate remains next.

### T03.3 continuation — application lock foundation

- Implemented LockSession (Activity-local authentication grant, matching challenge IDs, durable setting change ordering, foreground generation, immediate relock on stop), LockPreferences (separate nonfinancial DataStore, default off, unreadable settings fail closed), DeviceAuthenticator (Android framework BiometricPrompt, BIOMETRIC_STRONG or DEVICE_CREDENTIAL), and LockGateScreen ahead of NavHost. Settings enables/disables protection only with a current successful system authentication; no custom PIN or biometric data is collected. Chose framework API 30+ prompt rather than adding AndroidX Biometric dependency; existing min SDK 30 supports it.
- Secure-window flag is applied before first content and while lock is enabled/unknown/activation pending. It remains active while the enabled session is unlocked; configurable screenshot/recents and timeout/deep-link/widget policies remain T12 work.
- Android Studio build PASS; offline JVM test and AndroidTest compilation PASS. JVM 10/10 (including nine new LockSession cases), both debug APK assemblies PASS offline. API 37 emulator full instrumented regression PASS 15/15 (19.87s) in airplane mode, restored previous network state. Two new lock UI tests verified hidden NavHost, secure-window flag, recreation/background, and unavailable credential cannot enable or unlock. Test-only seeded lock preference restored; no device credentials set or changed. Encrypted storage and navigation regressions still PASS.
- Source/merged manifest and APK permission audit PASS: USE_BIOMETRIC and app-specific signature permission only; no Internet/network permission. Automatic backup disabled, only launcher exported. zipalign -c -P 16 4 PASS; latest debug APK 40,105,193 bytes.
- T03.3 foundation accepted (lock shell plus encrypted Room feasibility), not a full production security claim. The emulator has no enrolled system credential: genuine positive OS authentication with device PIN/biometric, process-death and lockout/enrollment changes need user-configured test device/physical phone verification. T12 will expand the lock and T03 final gate still requires outstanding foundation checks. See specification/security/APPLICATION_LOCK.md.

### T03.1/T03.4 continuation — build controls

- Explicit Build Tools 36.0.0; removed unused starter resources and dependency aliases; narrowly scoped MissingClass suppression to the intentionally removed profiling receiver. Initial debug lint failed with 1 error and 10 warnings; subsequent debug lint report states No issues found.
- Offline Gradle dependency report and actual build task bootstrap generated lock state successfully (including the previously missing androidApis empty configuration). SHA-256 verification metadata covers 488 components, 783 hash entries, no blanket trusted artifacts. Initial bootstrap timeouts left busy build daemons; one identified stale daemon was stopped. Eventual bootstrap BUILD SUCCESSFUL in 5m 50s; normal strict offline Gradle repeat without write flags BUILD SUCCESSFUL in 4m 25s (daemon output verified despite IDE terminal timeout). Lock and metadata timestamps unchanged during strict run.
- Added scripts/verify-local.ps1 (two-worker cap), scripts/audit-apk.ps1, scripts/dependency-license-report.ps1, and .github/workflows/android-verification.yml (workflow_dispatch, immutable action pins from upstream refs, read-only permission, no push or hosted execution). See specification/dependencies/BUILD_VERIFICATION.md. License inventory covers 144 release runtime coordinates, all with direct/inherited POM declarations; ListenableFuture inherits Apache 2.0 from guava-parent. Final redistribution notices and native component license review remain required before release.
- Debug, instrumentation and unsigned release APK assembly passed. Fresh strict-run XML: 10 JVM tests, zero failures/errors; debug and release lint both report No issues found. Source and both merged manifest audits PASS; both packaged APK allowlist and 16 KB ZIP alignment PASS. Expected manifest removal-marker and native strip warnings noted. Release APK is unsigned; runtime/physical-device checks remain later gates.
- Final end-to-end scripts/verify-local.ps1 -EmulatorSerial emulator-5554 exited 0, PASS: SpendLog foundation verification. All 15 native instrumented tests passed in airplane mode (21.037s); previous airplane-mode setting restored. Final Android Studio IDE build PASS (isSuccess=true, problems=[]). No enrolled-credential or physical-device test performed.

### T03.5 — final privacy and offline gate (2027-01-01)

- User explicitly approved closing T03 against the emulator-based foundation gate and deferring real-device acceptance to T12. Only emulator-5554 was attached; no physical credential or positive OS prompt acceptance claimed.
- Strengthened source/merged/APK audits: backup flag and both rule attachments, all backup domains excluded, no cross-platform transfer opt-in, explicit component exports, package and SDK identity, release not debuggable/test-only, and 16 KB ZIP alignment. Installed package tests verify permissions/denials, signature permission, backup flag, exported launcher, and actual packaged XML. Seven temporary negative audit fixtures rejected for intended reasons.
- Final strict offline `scripts/verify-local.ps1 -EmulatorSerial emulator-5554` exited 0; BUILD SUCCESSFUL (4s cached), cold launcher start Status: ok (1743 ms); 18/18 instrumented tests PASS (21.015s) with airplane mode on, Wi-Fi disabled and no active default network. Prior airplane mode off and Wi-Fi enabled restored. All 10 JVM tests remain passing, debug/release lint clean, both app APK manifest and alignment audits PASS; Android Studio IDE build PASS, problems=[].
- This satisfies plan.md T03 gate: APK starts offline, smoke passes, no Internet permission and encrypted Room prototype verified. No new runtime dependency, no data wipe, no real ledger and no hosted CI run. See specification/security/FOUNDATION_PRIVACY_GATE.md.

## Next

1. T01 emulator baseline established; physical API 37 confirmation and real enrolled-credential acceptance deferred to T12 at user request. Confirm permanent package ID before distribution. Complete notices and future dependency audits remain release gates.
2. T02 approved and closed (design/prototype only).
3. T03.1–T03.5 foundation verified locally and closed. Run hosted CI only on explicit authorization. Next implement T04.1 production ledger Room entities, indices, views, and schema v1; retain all ledger invariants and non-destructive encryption contract.

T04–T16 remain PLANNED. Do not mark them verified without evidence. Physical device and enrolled credential verification explicitly deferred to T12. Final distribution dependency/license checks are deferred until all dependencies are implemented.
