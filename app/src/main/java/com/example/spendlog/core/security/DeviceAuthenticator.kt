package com.example.spendlog.core.security

import android.app.Activity
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.CancellationSignal

/** Android API 30+ system prompt; no custom credential entry or credential storage. */
class DeviceAuthenticator(private val activity: Activity) {
    private var signal: CancellationSignal? = null

    fun authenticate(request: AuthRequest, onSuccess: (Long) -> Unit, onError: (Long, String) -> Unit) {
        cancel()
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        val cancellation = CancellationSignal()
        signal = cancellation
        try {
            val manager = activity.getSystemService(BiometricManager::class.java)
            if (manager == null || manager.canAuthenticate(authenticators) != BiometricManager.BIOMETRIC_SUCCESS) {
                signal = null
                onError(request.id, "Set up a secure screen lock or supported biometric in Android Settings, then try again.")
                return
            }
            BiometricPrompt.Builder(activity)
                .setTitle(when (request.purpose) {
                    AuthPurpose.ENABLE -> "Enable SpendLog lock"
                    AuthPurpose.DISABLE -> "Disable SpendLog lock"
                    AuthPurpose.UNLOCK -> "Unlock SpendLog"
                })
                .setSubtitle("Use your device authentication")
                .setAllowedAuthenticators(authenticators)
                .build()
                .authenticate(cancellation, activity.mainExecutor, object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        if (signal !== cancellation) return
                        signal = null
                        onSuccess(request.id)
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        if (signal !== cancellation) return
                        signal = null
                        onError(request.id, "Authentication was not completed. Please try again.")
                    }
                    // Failed biometric attempts are nonterminal; the system prompt handles retry.
                })
        } catch (_: RuntimeException) {
            if (signal === cancellation) signal = null
            cancellation.cancel()
            onError(request.id, "Device authentication could not start. Please try again.")
        }
    }

    fun cancel() {
        val active = signal
        signal = null
        active?.cancel()
    }
}
