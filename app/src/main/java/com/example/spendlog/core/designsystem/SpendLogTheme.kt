package com.example.spendlog.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Midnight = darkColorScheme(
    primary = Color(0xFF35D99A), onPrimary = Color(0xFF071D14),
    primaryContainer = Color(0xFF102D24), onPrimaryContainer = Color(0xFF35D99A),
    secondary = Color(0xFFA78BFA), tertiary = Color(0xFFF7B955),
    background = Color(0xFF08090C), onBackground = Color(0xFFF5F7FA),
    surface = Color(0xFF14161C), onSurface = Color(0xFFF5F7FA),
    surfaceVariant = Color(0xFF1D2028), onSurfaceVariant = Color(0xFFA8AFBE),
    outline = Color(0xFF303640), error = Color(0xFFFF667A)
)

private val Daylight = lightColorScheme(
    primary = Color(0xFF087A50), onPrimary = Color.White,
    primaryContainer = Color(0xFFE2F5EC), onPrimaryContainer = Color(0xFF087A50),
    secondary = Color(0xFF7044B9), tertiary = Color(0xFF945000),
    background = Color(0xFFF6F7FA), onBackground = Color(0xFF141922),
    surface = Color.White, onSurface = Color(0xFF141922),
    surfaceVariant = Color(0xFFEEF1F6), onSurfaceVariant = Color(0xFF596273),
    outline = Color(0xFFD5D9E0), error = Color(0xFFAA2541)
)

@Composable
fun SpendLogTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) Midnight else Daylight, content = content)
}
