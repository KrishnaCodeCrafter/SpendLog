package com.example.spendlog

import android.hardware.biometrics.BiometricManager
import android.os.Build
import android.view.WindowManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.spendlog.core.security.LockPreference
import com.example.spendlog.core.security.LockPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Test-only setting seeds, restricted to an emulator; no OS credential is changed. */
@RunWith(AndroidJUnit4::class)
class AppLockGateTest {
    @get:Rule val compose = createEmptyComposeRule()
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    private fun withLockPreference(enabled: Boolean, block: (LockPreferences) -> Unit) {
        assumeTrue(Build.HARDWARE.contains("ranchu") || Build.FINGERPRINT.contains("generic") ||
            Build.MODEL.contains("sdk_gphone"))
        val store = LockPreferences(context)
        val original = runBlocking { store.preference.first() }
        assumeTrue(original == LockPreference.ENABLED || original == LockPreference.DISABLED)
        try {
            runBlocking { store.setEnabled(enabled) }
            block(store)
        } finally {
            runBlocking { store.setEnabled(original == LockPreference.ENABLED) }
        }
    }

    @Test fun enabledGateHidesNavigationAndSurvivesRecreationAndBackground() = withLockPreference(true) {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            compose.onNodeWithText("SpendLog is locked").assertIsDisplayed()
            compose.onNodeWithText("Add transaction").assertDoesNotExist()
            compose.onNodeWithText("Analytics").assertDoesNotExist()
            scenario.onActivity {
                assertTrue(it.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE != 0)
            }
            scenario.recreate()
            compose.onNodeWithText("SpendLog is locked").assertIsDisplayed()
            scenario.moveToState(Lifecycle.State.CREATED)
            scenario.moveToState(Lifecycle.State.RESUMED)
            compose.onNodeWithText("SpendLog is locked").assertIsDisplayed()
            compose.onNodeWithText("Recent activity").assertDoesNotExist()
        }
    }

    @Test fun unavailableSystemCredentialCannotEnableOrUnlock() = withLockPreference(false) { store ->
        val manager = context.getSystemService(BiometricManager::class.java)
        val allowed = BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
        // If an emulator has a real credential, don't interact with its authentication prompt.
        assumeTrue(manager == null || manager.canAuthenticate(allowed) != BiometricManager.BIOMETRIC_SUCCESS)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            compose.onNodeWithText("Settings").performClick()
            compose.onNodeWithText("Enable app lock").performClick()
            compose.onNodeWithText("Set up a secure screen lock or supported biometric in Android Settings, then try again.").assertIsDisplayed()
            assertEquals(LockPreference.DISABLED, runBlocking { store.preference.first() })
            runBlocking { store.setEnabled(true) } // seed locked state for this test only
            compose.onNodeWithText("SpendLog is locked").assertIsDisplayed()
            compose.onNodeWithText("Unlock SpendLog").performClick()
            compose.onNodeWithText("Set up a secure screen lock or supported biometric in Android Settings, then try again.").assertIsDisplayed()
            compose.onNodeWithText("Add transaction").assertDoesNotExist()
            scenario.onActivity {
                assertTrue(it.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE != 0)
            }
        }
    }
}
