package com.example.spendlog

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.core.view.WindowCompat
import com.example.spendlog.core.preferences.AppearancePreferences
import com.example.spendlog.feature.shell.SpendLogApp
import com.example.spendlog.feature.shell.LockGateScreen
import com.example.spendlog.core.security.*
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import java.io.IOException
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var appearance: AppearancePreferences
    @Inject lateinit var lockPreferences: LockPreferences

    private val session = LockSession()
    private var lockUi by mutableStateOf(session.snapshot)
    private lateinit var authenticator: DeviceAuthenticator

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        authenticator = DeviceAuthenticator(this)
        // Protect all first-launch/unknown frames until the lock preference resolves.
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        enableEdgeToEdge()
        lifecycleScope.launch {
            lockPreferences.preference.collect {
                session.preferenceChanged(it)
                refreshLock()
            }
        }
        setContent {
            val dark by appearance.darkMode.collectAsStateWithLifecycle(initialValue = true)
            val scope = rememberCoroutineScope()
            var appearanceError by remember { mutableStateOf(false) }
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
            if (lockUi.gate != LockGate.OPEN) {
                LockGateScreen(dark, lockUi) { authenticate(AuthPurpose.UNLOCK) }
            } else {
                SpendLogApp(dark = dark, appearanceError = appearanceError, onDarkChanged = { selection ->
                scope.launch {
                    try {
                        appearance.setDarkMode(selection)
                        appearanceError = false
                    } catch (_: IOException) {
                        appearanceError = true
                    }
                }
                }, lockEnabled = lockUi.preference == LockPreference.ENABLED,
                    lockBusy = lockUi.busy, lockError = lockUi.message,
                    onLockChange = { enable -> authenticate(if (enable) AuthPurpose.ENABLE else AuthPurpose.DISABLE) })
            }
        }
    }

    override fun onStart() {
        super.onStart()
        session.onStart()
        refreshLock()
    }

    override fun onStop() {
        session.onStop()
        refreshLock()
        super.onStop()
    }

    override fun onDestroy() {
        if (::authenticator.isInitialized) authenticator.cancel()
        super.onDestroy()
    }

    private fun refreshLock() {
        lockUi = session.snapshot
        if (lockUi.secureWindow) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        else window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
    }

    private fun authenticate(purpose: AuthPurpose) {
        val request = session.begin(purpose) ?: return
        refreshLock()
        authenticator.authenticate(request, onSuccess = { id ->
            val change = session.authenticationSucceeded(id)
            refreshLock()
            if (change != null) lifecycleScope.launch {
                try {
                    lockPreferences.setEnabled(change.enable)
                    session.preferenceWriteFinished(change, true)
                } catch (_: IOException) {
                    session.preferenceWriteFinished(change, false)
                }
                refreshLock()
            }
        }, onError = { id, reason ->
            session.authenticationRejected(id, reason)
            refreshLock()
        })
    }
}
