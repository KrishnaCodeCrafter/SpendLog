package com.example.spendlog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.core.view.WindowCompat
import com.example.spendlog.core.preferences.AppearancePreferences
import com.example.spendlog.feature.shell.SpendLogApp
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var appearance: AppearancePreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val dark by appearance.darkMode.collectAsStateWithLifecycle(initialValue = true)
            val scope = rememberCoroutineScope()
            var appearanceError by remember { mutableStateOf(false) }
            SpendLogApp(dark = dark, appearanceError = appearanceError, onDarkChanged = { selection ->
                scope.launch {
                    try {
                        appearance.setDarkMode(selection)
                        appearanceError = false
                    } catch (_: IOException) {
                        appearanceError = true
                    }
                }
            }) { dark ->
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
        }
    }
}
