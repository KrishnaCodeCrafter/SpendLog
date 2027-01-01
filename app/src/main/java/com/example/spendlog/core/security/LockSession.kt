package com.example.spendlog.core.security

enum class LockPreference { LOADING, DISABLED, ENABLED, UNAVAILABLE }
enum class LockGate { CHECKING, OPEN, LOCKED, UNAVAILABLE, SAVING }
enum class AuthPurpose { ENABLE, DISABLE, UNLOCK }
data class AuthRequest(val id: Long, val purpose: AuthPurpose)
data class LockChange(val id: Long, val enable: Boolean)
data class LockSnapshot(
    val gate: LockGate,
    val preference: LockPreference,
    val busy: Boolean,
    val secureWindow: Boolean,
    val message: String?
)

/**
 * In-memory Activity-scoped authorization, never saved to disk or saved instance state.
 * Invoke exclusively on the main thread. Only a matching system-authentication success
 * can grant access or authorize a persistent preference change.
 */
class LockSession {
    private var preference = LockPreference.LOADING
    private var foreground = false
    private var granted = false
    private var generation = 0L
    private var sequence = 0L
    private var request: AuthRequest? = null
    private var write: PendingWrite? = null
    private var message: String? = null

    private data class PendingWrite(
        val change: LockChange, val generation: Long, val persisted: Boolean = false
    )

    val snapshot: LockSnapshot get() {
        val gate = when {
            preference == LockPreference.UNAVAILABLE -> LockGate.UNAVAILABLE
            preference == LockPreference.LOADING -> LockGate.CHECKING
            write != null -> LockGate.SAVING
            preference == LockPreference.DISABLED -> LockGate.OPEN
            granted && foreground -> LockGate.OPEN
            else -> LockGate.LOCKED
        }
        return LockSnapshot(gate, preference, request != null || write != null,
            preference != LockPreference.DISABLED || request?.purpose == AuthPurpose.ENABLE || write != null,
            message)
    }

    fun onStart() { foreground = true }

    fun onStop() {
        foreground = false
        granted = false
        generation++
        // The device credential activity may stop this Activity. Keep the request
        // token, but reject a success received while stopped. A fresh explicit
        // system success after the Activity starts may grant access.
    }

    fun preferenceChanged(value: LockPreference) {
        if (preference != value) {
            preference = value
            granted = false
            request = null
            if (value == LockPreference.UNAVAILABLE || value == LockPreference.LOADING) write = null
        }
        finishWriteIfReady()
    }

    fun begin(purpose: AuthPurpose): AuthRequest? {
        if (!foreground || request != null || write != null) return null
        val allowed = when (purpose) {
            AuthPurpose.ENABLE -> preference == LockPreference.DISABLED
            AuthPurpose.DISABLE -> preference == LockPreference.ENABLED && granted
            AuthPurpose.UNLOCK -> preference == LockPreference.ENABLED && !granted
        }
        if (!allowed) return null
        message = null
        return AuthRequest(++sequence, purpose).also { request = it }
    }

    fun authenticationRejected(id: Long, reason: String) {
        if (request?.id != id) return
        request = null
        message = reason
    }

    fun authenticationSucceeded(id: Long): LockChange? {
        val active = request?.takeIf { it.id == id } ?: return null
        request = null
        if (!foreground) {
            message = "Authentication expired. Please try again."
            return null
        }
        message = null
        return when (active.purpose) {
            AuthPurpose.UNLOCK -> {
                if (preference == LockPreference.ENABLED) granted = true
                null
            }
            AuthPurpose.ENABLE, AuthPurpose.DISABLE -> {
                val enable = active.purpose == AuthPurpose.ENABLE
                if ((enable && preference != LockPreference.DISABLED) ||
                    (!enable && preference != LockPreference.ENABLED)) return null
                LockChange(id, enable).also { write = PendingWrite(it, generation) }
            }
        }
    }

    fun preferenceWriteFinished(change: LockChange, success: Boolean) {
        val pending = write?.takeIf { it.change == change } ?: return
        if (!success) {
            write = null
            granted = false
            message = "Could not save application lock. Please try again."
            return
        }
        write = pending.copy(persisted = true)
        finishWriteIfReady()
    }

    private fun finishWriteIfReady() {
        val pending = write ?: return
        val expected = if (pending.change.enable) LockPreference.ENABLED else LockPreference.DISABLED
        if (!pending.persisted || preference != expected) return
        write = null
        granted = pending.change.enable && foreground && generation == pending.generation
    }
}
