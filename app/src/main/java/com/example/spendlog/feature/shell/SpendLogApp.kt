package com.example.spendlog.feature.shell

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.example.spendlog.core.designsystem.SpendLogTheme

internal enum class Destination(val title: String, val symbol: String) {
    HOME("Home", "⌂"), HISTORY("History", "≡"), ADD("Add", "+"),
    ANALYTICS("Analytics", "▥"), BUDGETS("Budgets", "◷"),
    ACCOUNTS("Accounts", "▤"), SETTINGS("Settings", "⚙")
}

private val tabs = listOf(Destination.HOME, Destination.HISTORY, Destination.ADD,
    Destination.ANALYTICS, Destination.BUDGETS)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpendLogApp(
    dark: Boolean,
    appearanceError: Boolean,
    onDarkChanged: (Boolean) -> Unit,
    lockEnabled: Boolean = false,
    lockBusy: Boolean = false,
    lockError: String? = null,
    onLockChange: (Boolean) -> Unit = {},
    onAppearanceChanged: (Boolean) -> Unit = {}
) {
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val destination = Destination.entries.firstOrNull { it.name == entry?.destination?.route }
        ?: Destination.HOME
    SideEffect { onAppearanceChanged(dark) }
    fun navigate(target: Destination) {
        if (target == destination) return
        navController.navigate(target.name) {
            launchSingleTop = true
            if (target in tabs && target != Destination.ADD) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                restoreState = true
            }
        }
    }
    SpendLogTheme(dark) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Row(
                    Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (destination == Destination.HOME) "SpendLog" else destination.title,
                        style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f))
                    TextButton(onClick = { navigate(Destination.SETTINGS) }) { Text("Settings") }
                }
            },
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = destination == tab, onClick = { navigate(tab) },
                            icon = { Text(tab.symbol, style = MaterialTheme.typography.titleLarge) },
                            label = { Text(tab.title) }, alwaysShowLabel = true
                        )
                    }
                }
            }
        ) { padding ->
            NavHost(navController, startDestination = Destination.HOME.name,
                modifier = Modifier.fillMaxSize().padding(padding)) {
                Destination.entries.forEach { route ->
                    composable(route.name) {
                        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            when (route) {
                    Destination.HOME -> {
                        Text("Your money, in focus", style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold)
                        Panel("Total balance", "—", "Create an account to see your balance.")
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(Modifier.weight(1f)) { Panel("This month", "—", "Expenses") }
                            Box(Modifier.weight(1f)) { Panel("Daily average", "—", "No spending yet") }
                        }
                        Button(onClick = { navigate(Destination.ADD) }, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text("Add transaction") }
                        OutlinedButton(onClick = { navigate(Destination.ACCOUNTS) }, modifier = Modifier.fillMaxWidth()) { Text("View accounts") }
                        Panel("Recent activity", "No transactions yet", "Your activity will appear here.")
                    }
                    Destination.HISTORY -> Panel("Transactions", "No transactions yet", "Your expenses, income and transfers will appear here after the ledger is connected.")
                    Destination.ADD -> {
                        var kind by rememberSaveable { mutableStateOf("Expense") }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Expense", "Income", "Transfer").forEach { type ->
                                FilterChip(selected = kind == type, onClick = { kind = type }, label = { Text(type) })
                            }
                        }
                        Panel(kind, "₹ —", "Transaction entry and calculator unlock when the local ledger is implemented.")
                        Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) { Text("Save transaction") }
                    }
                    Destination.ANALYTICS -> {
                        var period by rememberSaveable { mutableStateOf("Month") }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Week", "Month", "Year").forEach { name ->
                                FilterChip(selected = period == name, onClick = { period = name }, label = { Text(name) })
                            }
                        }
                        Panel("$period overview", "—", "No recorded expenses in this period.")
                        Panel("Average daily expense", "—", "Calculated from recorded expenses and elapsed calendar days once available.")
                        Panel("Category breakdown", "No data", "Spending categories will appear here.")
                    }
                    Destination.BUDGETS -> Panel("Budgets", "No budgets yet", "Overall and category budgets will be available after ledger integration.")
                    Destination.ACCOUNTS -> Panel("Accounts", "No accounts yet", "Cash, bank and card account management is planned for the ledger milestone.")
                    Destination.SETTINGS -> {
                        Card(shape = RoundedCornerShape(24.dp)) {
                            Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("AMOLED dark", style = MaterialTheme.typography.titleMedium)
                                    Text(if (dark) "Midnight Ledger" else "Light mode", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(checked = dark, onCheckedChange = onDarkChanged)
                            }
                        }
                        if (appearanceError) {
                            Text("Could not save appearance. Please try again.", color = MaterialTheme.colorScheme.error)
                        }
                        Card(shape = RoundedCornerShape(24.dp)) {
                            Column(Modifier.fillMaxWidth().padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Application lock", style = MaterialTheme.typography.titleMedium)
                                Text(if (lockEnabled) "Enabled · locks when you leave the app" else "Disabled · optional device authentication",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                                OutlinedButton(onClick = { onLockChange(!lockEnabled) }, enabled = !lockBusy,
                                    modifier = Modifier.fillMaxWidth()) {
                                    Text(if (lockEnabled) "Disable app lock" else "Enable app lock")
                                }
                                lockError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                            }
                        }
                        Panel("Privacy", "Offline by design", "No login or server. Encrypted ledger foundation; transaction storage arrives in T04.")
                    }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Panel(label: String, value: String, detail: String) {
    Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(detail, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
