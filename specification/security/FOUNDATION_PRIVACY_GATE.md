# T03.5 — Foundation privacy acceptance

## Scope and user decision (2027-01-01)
The product plan defines T03 acceptance as: APK starts offline, smoke test passes, no Internet permission, and encryption prototype verified. Krishna explicitly approved the emulator-based foundation gate and deferred physical-device acceptance to T12. This is not a production ledger, release signing, real biometric/PIN, OEM migration, packet capture, 16 KB runtime or full security acceptance claim. T01 physical baseline follows that deferred device check.

## Reproducible verification
On the booted API 37 emulator, run from the project root:
```powershell
.\scripts\verify-local.ps1 -EmulatorSerial emulator-5554
```
This uses strict cached dependencies and never updates locks or hashes. It assembles the debug app, instrumentation and unsigned release APKs, runs JVM and lint tasks, checks both merged manifests and actual packaged application manifests, and runs seven negative audit fixtures. The emulator runner accepts emulator serials only; it installs in place (does not wipe data), enables airplane mode, turns Wi-Fi off, waits for absence of an active default network, cold-starts the launcher, runs synthetic tests, rechecks network state and restores prior airplane/Wi-Fi state. Do not run against a physical device or erase real user data.

## Verification coverage
- Source and merged manifests: exact backup rule references, allowBackup=false, no backup override, all nine storage domains excluded in legacy/cloud/device transfer rules, no additional transfer mode, no Internet or network-state declarations, explicit exported flags and only the launcher exported. Release cannot be debuggable or test-only.
- Both application APKs: allowlist consists only of USE_BIOMETRIC and app-specific signature receiver permission. Inspect binary manifest backup flag/references, components, correct identity/SDK/launcher, release flags and 16 KB ZIP alignment.
- Installed debug target: PackageManager confirms permissions denied, signature protection, backup disabled, target SDK, only exported launcher (including disabled components); parse packaged backup XML to confirm exclusion of all nine domains and no cross-platform opt-in. Offline flag verified in instrumentation.
- Negative fixtures mutate temporary copies of the merged manifest (backup enabled, missing extraction rules, INTERNET permission, implicit export, extra export, debuggable release); passing a debug APK as release must fail as well. No application source or generated artifact is mutated.
- Existing synthetic UI, lock state, Keystore and encrypted Room tests remain required. No financial data, OS credential, or real production database is created or changed.

## Platform considerations
Android's docs note that allowBackup=false alone may not disable some OEM device-to-device transfers, so both explicit legacy and modern exclusions are retained. Android 16 QPR2 and later support opt-in cross-platform transfers; SpendLog does not opt in and the regression checks reject any extra transfer mode. References:
- https://developer.android.com/about/versions/12/behavior-changes-12#backup-restore
- https://developer.android.com/identity/data/autobackup

## Deferred release acceptance
T12: real API 37 phone and enrolled device credential, authenticated enable/unlock/disable and cancellation, process death, lockout/enrollment changes, privacy deep links/notifications/widgets, OEM device transfer and runtime privacy checks with actual production data flows. Before release: permanent package identity/signing, complete bundled licenses, 16 KB native runtime, backup/restore and no telemetry across future OCR/receipts/export/ledger implementations. The hosted CI workflow is configured, not run; no remote push performed.

## Final results
- `verify-local.ps1 -EmulatorSerial emulator-5554`: exit 0, BUILD SUCCESSFUL, PASS foundation verification. JVM tests 10/10; debug and release lint clean; both manifests and APK audits PASS; negative fixtures 7/7 rejected.
- Offline explicit cold launch: Status ok, 1743 ms. Instrumentation 18/18 PASS in 21.015s, including three added privacy cases. Airplane mode enabled, Wi-Fi disabled, no default network before and after tests; previous airplane mode off and Wi-Fi enabled restored.
- Final Android Studio IDE build succeeded with no reported problems. T03 closed at foundation scope only.
