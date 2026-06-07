package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = GoldAccent,
    onPrimary = DeepCharcoal,
    primaryContainer = SurfaceCharcoal,
    onPrimaryContainer = GoldLight,
    secondary = GoldLight,
    onSecondary = DeepCharcoal,
    secondaryContainer = SurfaceCharcoal,
    onSecondaryContainer = TextPrimary,
    tertiary = GoldDark,
    onTertiary = DeepCharcoal,
    background = DeepCharcoal,
    onBackground = TextPrimary,
    surface = SurfaceCharcoal,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCharcoal,
    onSurfaceVariant = TextSecondary,
    outline = CardBorderCharcoal,
    error = ErrorRed,
    onError = DeepCharcoal
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force premium dark charcoal theme for "Pro" utility
    dynamicColor: Boolean = false, // Disable dynamic content-based colors to preserve Gold branding
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
