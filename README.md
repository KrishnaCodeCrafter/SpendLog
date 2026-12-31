# SpendLog

SpendLog is a native Android, private, offline personal finance app in development. No server, login, telemetry, live bank integration or cloud dependency. The starter project is not yet a functional expense tracker.

## Specification

- [Product and architecture plan](plan.md)
- [Decisions and progress](specification/DECISIONS_AND_PROGRESS.md)

## Local development

1. Open this directory in Android Studio and sync Gradle. The checked-in Gradle wrapper is 9.6.0, AGP 9.5.3, compile/target SDK 37, minimum SDK 30. Use Android Studio's configured Java 25 bundled runtime for the Gradle daemon.
2. Build from Android Studio, or in a Windows PowerShell terminal in the project root run the helper (with Android Studio open or a suitable JAVA_HOME already configured):

    ```powershell
    .\scripts\gradle-local.ps1 --version
    .\scripts\gradle-local.ps1 :app:testDebugUnitTest :app:assembleDebug --offline
    .\scripts\gradle-local.ps1 :app:lintDebug --offline
    ```

   First dependency resolution may require internet access on the development machine; omit --offline only when acquiring approved build dependencies. This does not permit Internet access in the app.
3. For device tests, connect an approved Android phone via USB, enable developer options and USB debugging, and accept the connection prompt. Do not uninstall or reset any device containing real expenses. A launcher activity and functional screens will be added in later milestones.

Do not commit signing keys, local.properties, receipt images, databases, exports, backups or financial data. Never add remote telemetry or an Internet permission to the application. Commit only reviewed project changes; no remote push is performed by the development workflow.
