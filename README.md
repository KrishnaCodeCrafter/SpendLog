# SpendLog

SpendLog is a native Android, private, offline personal finance app in development. No server, login, telemetry, live bank integration or cloud dependency. The starter project is not yet a functional expense tracker.

## Specification

- [Product and architecture plan](plan.md)
- [Decisions and progress](specification/DECISIONS_AND_PROGRESS.md)
- [Midnight Ledger review prototype](specification/design/prototype.html) — open locally in a browser, no server; sample data only.
- [Design system](specification/design/DESIGN_SYSTEM.md) and [47 screen wireframes](specification/design/SCREEN_WIREFRAMES.md).

For the T02 prototype review, use the screen picker, theme toggle, 200% text toggle and reset demo. Verify the calculator → history → analytics → daily-average flow. The prototype is HTML for review only, not the native app. Optional behavior checks: `node specification/design/prototype.test.cjs` and `.\specification\design\browser-qa.ps1` (Edge required).

## Local development

1. Open this directory in Android Studio and sync Gradle. The checked-in Gradle wrapper is 9.6.0, AGP 9.5.3, compile/target SDK 37, minimum SDK 30. Use Android Studio's configured Java 25 bundled runtime for the Gradle daemon.
2. Build from Android Studio, or in a Windows PowerShell terminal in the project root run the helper (with Android Studio open or a suitable JAVA_HOME already configured):

    ```powershell
    .\scripts\gradle-local.ps1 --version
    .\scripts\gradle-local.ps1 :app:testDebugUnitTest :app:assembleDebug --offline
    .\scripts\gradle-local.ps1 :app:lintDebug --offline
    ```

   First dependency resolution may require internet access on the development machine; omit --offline only when acquiring approved build dependencies. This does not permit Internet access in the app.

   The foundation verification entry point is `./scripts/verify-local.ps1`; add `-Online` only for approved first-time dependency acquisition, or `-EmulatorSerial emulator-5554` for the optional emulator regression. See [dependency and build verification](specification/dependencies/BUILD_VERIFICATION.md) for the lockfiles, checksum policy, license inventory and manual GitHub Actions workflow. The release APK produced by this task is unsigned.
3. For device tests, start the configured Android emulator or connect an approved Android phone via USB, enable developer options and USB debugging, and accept the connection prompt. Do not uninstall or reset any device containing real expenses. The Compose launcher now uses Navigation Compose and empty screens; financial persistence and transaction entry remain disabled until the encrypted ledger is ready.

    ```powershell
    .\scripts\gradle-local.ps1 :app:assembleDebug :app:assembleDebugAndroidTest --offline
    .\scripts\gradle-local.ps1 :app:connectedDebugAndroidTest --offline
    ```

    For the connected Gradle task, ensure only the intended test device is attached. Device tests use synthetic fixtures. To run the assembled APKs on the already-booted API 37 emulator, use `.\scripts\test-emulator.ps1 -Serial emulator-5554` (replace serial with the actual emulator serial). The runner accepts emulator serials only, enables airplane mode, disables Wi-Fi, verifies no active default network, cold-launches SpendLog, runs its tests, and restores prior airplane-mode and Wi-Fi states.
4. Audit source privacy policy and, after assembling the app, the merged manifest:

    ```powershell
    .\scripts\audit-privacy.ps1
    .\scripts\audit-privacy.ps1 -MergedManifest app/build/intermediates/merged_manifests/debug/processDebugManifest/AndroidManifest.xml
    ```

    The script checks backup rules and references, network permission removal and explicit component exports. The foundation verification script also checks packaged application APK permissions, backup flag, exports, SDK identity, release debuggability and ZIP alignment; seven temporary negative fixtures must be rejected. See [foundation privacy gate](specification/security/FOUNDATION_PRIVACY_GATE.md). Physical-device acceptance is deferred to T12 by user decision.

Do not commit signing keys, local.properties, receipt images, databases, exports, backups or financial data. Never add remote telemetry or an Internet permission to the application. Commit only reviewed project changes; no remote push is performed by the development workflow.
