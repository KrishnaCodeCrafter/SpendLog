package com.example.spendlog

import com.example.spendlog.core.security.*
import org.junit.Assert.*
import org.junit.Test

class LockSessionTest {
    private fun session(preference: LockPreference) = LockSession().apply {
        onStart()
        preferenceChanged(preference)
    }

    private fun unlock(s: LockSession) {
        val request = requireNotNull(s.begin(AuthPurpose.UNLOCK))
        s.authenticationSucceeded(request.id)
        assertEquals(LockGate.OPEN, s.snapshot.gate)
    }

    @Test fun unknownAndUnreadablePreferencesFailClosed() {
        val s = LockSession()
        assertEquals(LockGate.CHECKING, s.snapshot.gate)
        assertTrue(s.snapshot.secureWindow)
        s.onStart()
        s.preferenceChanged(LockPreference.UNAVAILABLE)
        assertEquals(LockGate.UNAVAILABLE, s.snapshot.gate)
        assertNull(s.begin(AuthPurpose.ENABLE))
        assertNull(s.begin(AuthPurpose.UNLOCK))
        s.preferenceChanged(LockPreference.DISABLED)
        assertEquals(LockGate.OPEN, s.snapshot.gate)
        assertFalse(s.snapshot.secureWindow)
    }

    @Test fun enabledStartsLockedAndRelocksOnBackground() {
        val s = session(LockPreference.ENABLED)
        assertEquals(LockGate.LOCKED, s.snapshot.gate)
        assertTrue(s.snapshot.secureWindow)
        unlock(s)
        s.onStop()
        assertEquals(LockGate.LOCKED, s.snapshot.gate)
        s.onStart()
        assertEquals(LockGate.LOCKED, s.snapshot.gate)
        unlock(s)
        assertEquals(LockGate.LOCKED, session(LockPreference.ENABLED).snapshot.gate)
    }

    @Test fun cancellationAndStaleCallbacksCannotUnlock() {
        val s = session(LockPreference.ENABLED)
        val first = requireNotNull(s.begin(AuthPurpose.UNLOCK))
        assertNull(s.begin(AuthPurpose.UNLOCK))
        s.authenticationRejected(first.id, "Cancelled")
        assertEquals(LockGate.LOCKED, s.snapshot.gate)
        assertFalse(s.snapshot.busy)
        val second = requireNotNull(s.begin(AuthPurpose.UNLOCK))
        s.authenticationSucceeded(first.id)
        assertEquals(LockGate.LOCKED, s.snapshot.gate)
        s.authenticationSucceeded(second.id)
        assertEquals(LockGate.OPEN, s.snapshot.gate)
    }

    @Test fun successWhileStoppedIsRejected() {
        val s = session(LockPreference.ENABLED)
        val request = requireNotNull(s.begin(AuthPurpose.UNLOCK))
        s.onStop()
        s.authenticationSucceeded(request.id)
        s.onStart()
        assertEquals(LockGate.LOCKED, s.snapshot.gate)
        assertFalse(s.snapshot.busy)
    }

    @Test fun systemCredentialReturnMayAuthenticateAfterActivityStarts() {
        val s = session(LockPreference.ENABLED)
        val request = requireNotNull(s.begin(AuthPurpose.UNLOCK))
        s.onStop()
        s.onStart()
        assertEquals(LockGate.LOCKED, s.snapshot.gate)
        s.authenticationSucceeded(request.id)
        assertEquals(LockGate.OPEN, s.snapshot.gate)
    }

    @Test fun enableRequiresAuthenticationAndDurablePreferenceObservation() {
        val s = session(LockPreference.DISABLED)
        val request = requireNotNull(s.begin(AuthPurpose.ENABLE))
        assertTrue(s.snapshot.secureWindow)
        val change = requireNotNull(s.authenticationSucceeded(request.id))
        assertTrue(change.enable)
        assertEquals(LockGate.SAVING, s.snapshot.gate)
        s.preferenceWriteFinished(change, true)
        assertEquals(LockGate.SAVING, s.snapshot.gate)
        s.preferenceChanged(LockPreference.ENABLED)
        assertEquals(LockGate.OPEN, s.snapshot.gate)
        assertTrue(s.snapshot.secureWindow)
    }

    @Test fun activationWriteAfterBackgroundStaysLocked() {
        val s = session(LockPreference.DISABLED)
        val change = requireNotNull(s.authenticationSucceeded(requireNotNull(s.begin(AuthPurpose.ENABLE)).id))
        s.preferenceChanged(LockPreference.ENABLED)
        s.onStop()
        s.onStart()
        s.preferenceWriteFinished(change, true)
        assertEquals(LockGate.LOCKED, s.snapshot.gate)
    }

    @Test fun disablingRequiresFreshAuthenticationAndPersistence() {
        val s = session(LockPreference.ENABLED)
        assertNull(s.begin(AuthPurpose.DISABLE))
        unlock(s)
        val rejected = requireNotNull(s.begin(AuthPurpose.DISABLE))
        s.authenticationRejected(rejected.id, "Cancelled")
        assertEquals(LockPreference.ENABLED, s.snapshot.preference)
        val request = requireNotNull(s.begin(AuthPurpose.DISABLE))
        s.onStop()
        s.onStart()
        val change = requireNotNull(s.authenticationSucceeded(request.id))
        assertFalse(change.enable)
        assertEquals(LockGate.SAVING, s.snapshot.gate)
        s.preferenceChanged(LockPreference.DISABLED)
        assertEquals(LockGate.SAVING, s.snapshot.gate)
        s.preferenceWriteFinished(change, true)
        assertEquals(LockGate.OPEN, s.snapshot.gate)
        assertFalse(s.snapshot.secureWindow)
    }

    @Test fun failedPersistenceAndSettingChangeDoNotGrantAccess() {
        val s = session(LockPreference.DISABLED)
        val request = requireNotNull(s.begin(AuthPurpose.ENABLE))
        val change = requireNotNull(s.authenticationSucceeded(request.id))
        s.preferenceChanged(LockPreference.ENABLED)
        s.preferenceWriteFinished(change, false)
        assertEquals(LockGate.LOCKED, s.snapshot.gate)
        val next = requireNotNull(s.begin(AuthPurpose.UNLOCK))
        s.preferenceChanged(LockPreference.UNAVAILABLE)
        s.authenticationSucceeded(next.id)
        assertEquals(LockGate.UNAVAILABLE, s.snapshot.gate)
    }
}
