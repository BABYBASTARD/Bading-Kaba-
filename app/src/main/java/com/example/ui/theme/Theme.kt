package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val VanityDarkColorScheme =
  darkColorScheme(
    primary = HotPink,
    onPrimary = TextPrimary,
    primaryContainer = VelvetPurpleMid,
    onPrimaryContainer = TextPrimary,
    secondary = ElectricMagenta,
    onSecondary = TextPrimary,
    tertiary = NeonCyan,
    onTertiary = ObsidianMirror,
    background = ObsidianMirror,
    onBackground = TextPrimary,
    surface = VelvetPurpleSurface,
    onSurface = TextPrimary,
    surfaceVariant = VelvetPurpleDeep,
    onSurfaceVariant = TextSecondary,
    outline = HotPinkGlow,
  )

@Composable
fun BadingKabaTheme(content: @Composable () -> Unit) {
  MaterialTheme(colorScheme = VanityDarkColorScheme, typography = Typography, content = content)
}
