package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SentinelColorScheme = darkColorScheme(
    primary = SentinelPrimary,
    onPrimary = SentinelSecondary,
    secondary = SentinelSecondary,
    onSecondary = SentinelPrimary,
    tertiary = SentinelTertiary,
    onTertiary = SentinelTextPrimary,
    background = SentinelDarkBg,
    onBackground = SentinelTextPrimary,
    surface = SentinelSurface,
    onSurface = SentinelTextPrimary,
    surfaceVariant = SentinelCard,
    onSurfaceVariant = SentinelTextSecondary,
    outline = SentinelBorder,
    error = SentinelCritical
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SentinelColorScheme,
        typography = Typography,
        content = content
    )
}
