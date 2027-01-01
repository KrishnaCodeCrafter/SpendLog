# Foundation dependency and build verification

## Baseline
- Gradle 9.6.0 wrapper (distribution SHA-256), AGP 9.5.3; Java 17 source/target; local Gradle runtime Android Studio JBR 25.
- SDK platform android-37.0 (API 37), Build Tools 36.0.0, target 37, minimum 30.
- Single app module, existing package boundaries and approved Midnight Ledger UI.
- Exact direct versions in gradle/libs.versions.toml; transitive project configuration versions in app/gradle.lockfile (STRICT mode). Gradle verification metadata records artifact SHA-256 hashes. Initial generation trusts the resolved development repository/cache; it is not an independent signature or provenance audit.
- Never use dynamic versions, unchecked repositories, remote analytics SDKs, or relax verification to fix a build. For an approved dependency change, update the catalog, regenerate locks and hashes with the dependency report AND relevant build/test/lint tasks, review every changed coordinate/checksum, refresh the inventory, then run normal strict verification without any write flags.

## Local verification
From the project root in Windows PowerShell:
- `./scripts/verify-local.ps1` (offline, cached dependencies required).
- `./scripts/verify-local.ps1 -Online` (first approved dependency acquisition only; the application remains offline).
- `./scripts/verify-local.ps1 -EmulatorSerial emulator-5554` (optional; only the intended emulator, synthetic tests with airplane mode enabled, Wi-Fi disabled and no active default network; restores prior settings).
- `./scripts/dependency-license-report.ps1` (regenerate release runtime POM inventory from the local Gradle cache).

The verification script runs JVM tests, debug and release lint, application and instrumentation APK assembly, and audits source backup rules, merged manifests, packaged permission allowlist, backup flag/references, exported launcher, SDK identity and 16 KB ZIP alignment on both application APKs. Release debuggability/test-only flags are rejected, and seven negative audit fixtures run in both local and hosted verification. Release output is unsigned, not a distributable release. Byte-identical APK reproduction and runtime 16 KB support are not established by this gate.

## CI
Manual workflow_dispatch only, Windows runner, Java 25, exact SDK package IDs, read-only repository access, no secrets/signing/deployment; no push or hosted execution initiated. Hosted environment (including installed SDK package availability/licensing and JDK distribution) remains to be verified on first authorized run. Workflow actions are pinned to the full hashes resolved from their upstream v6/v5 refs during this milestone.

## License review scope
runtime-license-inventory.tsv enumerates the 144 actual locked release runtime coordinates and their cached direct or inherited POM license declarations, including the source coordinate. Missing declarations are flagged REVIEW; all 144 currently have a declaration (the ListenableFuture license is inherited from guava-parent 26.0-android). The SQLCipher POM refers to the upstream license URL. This is a foundation inventory, not legal clearance or a complete redistribution notice. Before distribution, inspect all bundled/transitive native third-party notices, including SQLCipher and its cryptographic components, and include the complete required notices in the app. Repeat the review whenever dependencies or OCR models are added. No new runtime dependency is introduced by the verification scripts.
