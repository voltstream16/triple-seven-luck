package com.povquci2.kilrar.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CircuitScheme = darkColorScheme(
    primary = NeonMagenta,
    onPrimary = TextPrimary,
    primaryContainer = NeonMagentaDeep,
    onPrimaryContainer = TextPrimary,
    secondary = NeonCyan,
    onSecondary = CircuitBase,
    secondaryContainer = CircuitDeep,
    onSecondaryContainer = TextPrimary,
    tertiary = CircuitGold,
    onTertiary = CircuitBase,
    tertiaryContainer = CircuitLine,
    onTertiaryContainer = CircuitGold,
    background = CircuitBase,
    onBackground = TextPrimary,
    surface = CircuitRaised,
    onSurface = TextPrimary,
    surfaceVariant = CircuitLine,
    onSurfaceVariant = TextSecondary,
    outline = TextMuted,
    outlineVariant = CircuitLine,
    error = NeonMagenta,
    onError = TextPrimary
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CircuitScheme,
        typography = CircuitTypography,
        content = content
    )
}
