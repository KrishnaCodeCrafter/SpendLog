package com.example.spendlog.feature.shell

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.spendlog.core.designsystem.SpendLogTheme
import com.example.spendlog.core.security.LockGate
import com.example.spendlog.core.security.LockSnapshot

@Composable
fun LockGateScreen(dark: Boolean, state: LockSnapshot, onUnlock: () -> Unit) {
    SpendLogTheme(dark) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Box(Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(Modifier.fillMaxWidth().widthIn(max = 420.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("SpendLog", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                    when (state.gate) {
                        LockGate.CHECKING, LockGate.SAVING -> {
                            CircularProgressIndicator()
                            Text(if (state.gate == LockGate.CHECKING) "Checking application lock" else "Saving application lock")
                        }
                        LockGate.UNAVAILABLE -> {
                            Text("Application lock unavailable", style = MaterialTheme.typography.titleLarge)
                            Text("Security settings could not be read. Close and reopen SpendLog to retry. Financial screens remain inaccessible.")
                        }
                        LockGate.LOCKED -> {
                            Text("SpendLog is locked", style = MaterialTheme.typography.titleLarge)
                            Text("Use your device PIN, pattern, password or supported biometric to unlock.")
                            Button(onClick = onUnlock, enabled = !state.busy, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                                Text(if (state.busy) "Authenticating…" else "Unlock SpendLog")
                            }
                            state.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        }
                        LockGate.OPEN -> Unit
                    }
                }
            }
        }
    }
}
