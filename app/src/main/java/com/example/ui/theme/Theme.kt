package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val Reset90ColorScheme = darkColorScheme(
    primary = InkPrimary,
    onPrimary = ObsidianBackground,
    primaryContainer = ObsidianSurfaceHigh,
    onPrimaryContainer = InkPrimary,
    secondary = StoicSage,
    onSecondary = ObsidianBackground,
    secondaryContainer = StoicSageSurface,
    onSecondaryContainer = InkPrimary,
    tertiary = StoicAmber,
    onTertiary = ObsidianBackground,
    tertiaryContainer = StoicAmberSurface,
    onTertiaryContainer = InkPrimary,
    background = ObsidianBackground,
    onBackground = InkPrimary,
    surface = ObsidianSurface,
    onSurface = InkPrimary,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceElevated,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    surfaceContainerHighest = ObsidianBorder,
    outline = ObsidianBorder,
    outlineVariant = ObsidianBorderStrong,
    error = StoicRust,
    onError = ObsidianBackground,
    errorContainer = StoicRustSurface,
    onErrorContainer = InkPrimary,
)

private val Reset90Shapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun Reset90Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Reset90ColorScheme,
        typography = Reset90Typography,
        shapes = Reset90Shapes,
        content = content,
    )
}
