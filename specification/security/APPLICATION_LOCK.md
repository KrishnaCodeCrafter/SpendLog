# Optional application lock — T03.3 foundation

## Behavior and boundary

- Default is disabled for a new install. The setting is independently persisted as a boolean in private DataStore (app_lock). No PIN, biometric template, unlock token or financial data is persisted there. While the preference is being read, or if it cannot be read, the root UI gate hides the NavHost. Storage read errors must not be interpreted as lock disabled.
- Use Android framework BiometricPrompt with BIOMETRIC_STRONG | DEVICE_CREDENTIAL on min API 30. This satisfies the native system prompt requirement without introducing an additional AndroidX biometric dependency; USE_BIOMETRIC is the only added permission. The OS chooses the supported authenticator and owns the device PIN/pattern/password entry. No app-level numeric PIN or credential recovery is implemented.
- Settings offers Enable app lock / Disable app lock. Either setting change requires a fresh successful system authentication, and the gate waits for the durable write and observed preference before opening. Missing enrollment, unavailable authentication, cancellation, write failure, stale callbacks and unknown settings do not change the setting or grant access.
- The Activity-scoped LockSession is not saved or restored. An enabled lock requires a new challenge on cold launch and Activity recreation. onStop clears the grant immediately. The system credential UI may temporarily stop the Activity: a matching, explicit successful result after it starts is acceptable, but a success while stopped is rejected. Returning without success remains locked. Only one outstanding auth request and preference write are accepted. A foreground generation check prevents activation writes completing after backgrounding from granting a new session.
- FLAG_SECURE is applied before the first UI frame, while preference state is unresolved/unavailable, during lock activation, and whenever lock is enabled (including an unlocked session). It is removed only for a known disabled setting. This is the T03 default; configurable screenshot/recents policy, grace timeout and deep-link/widget/notification gates are T12 work.
- When locked, only the gate screen is composed: no dashboard, navigation, entry or settings. The UI gate is independent of the database passphrase and not a defense against root, instrumentation, an attacker with code execution, or device-owner tampering. Production ledger integration remains T04, and backup/recovery remains a separate explicit operation.

## Test plan

- JVM state-machine tests: checking/unavailable fail closed, disabled default, explicit success, cancellation, stale and concurrent callbacks, stop/restart, cold session, activation durable ordering, background during write, disabling requires fresh auth, write failure, preference change.
- Android emulator UI: seed synthetic enabled/disabled state only on emulator and restore prior setting; no device credentials changed. Verify lock gate hides financial navigation, secure window, recreation/background, unavailable credential path does not enable or unlock. Run existing navigation and encrypted database regressions in airplane mode.
- Physical or explicitly prepared test-device acceptance: with a user-configured PIN/biometric, verify real OS prompt success/cancel for enable, unlock and disable; re-enter after Home/recents, process death, rotation, device lockout and enrollment removal. No claim of real authentication acceptance until performed. Do not set or change a device credential automatically. T12 expands this to configurable timeout, recents/deep links/notifications/widgets and threat-model acceptance.

## References

- https://developer.android.com/reference/android/hardware/biometrics/BiometricPrompt.Builder#setAllowedAuthenticators(int)
- https://developer.android.com/reference/android/hardware/biometrics/BiometricManager#canAuthenticate(int)

## Verified foundation results (2027-01-01)

- Android Studio build, offline Gradle unit/test compilation and both APK assemblies passed. Nine lock-session JVM tests passed; total 10 JVM tests. Two lock UI tests plus all 13 prior instrumented tests passed on the API 37 emulator with airplane mode enabled (15/15, 19.87s); prior lock preference and airplane mode restored.
- Confirmed unavailable credential path refuses to enable/unlock; seeded enabled preference hides navigation on creation/recreation/background and applies FLAG_SECURE. No actual enrolled OS credential was available or configured. Positive device authentication is represented by the pure state-machine tests only; real device prompt success, lockout and enrollment removal remain manual acceptance checks.
- Merged manifest and APK audit passed; only USE_BIOMETRIC and app-specific signature permission, no network permissions. APK 16 KB ZIP alignment check passed.
- T03.5 decision (2027-01-01): Krishna approved closing the emulator-based foundation gate and deferring real-device acceptance to T12. Physical enrolled PIN/biometric success, cancellation, lockout, enrollment changes and device-specific behavior have not been verified. See FOUNDATION_PRIVACY_GATE.md.
