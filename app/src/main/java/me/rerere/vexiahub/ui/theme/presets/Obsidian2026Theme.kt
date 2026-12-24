package me.rerere.vexiahub.ui.theme.presets

import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import me.rerere.vexiahub.ui.theme.OledTokens
import me.rerere.vexiahub.ui.theme.PresetTheme

val Obsidian2026ThemePreset by lazy {
    PresetTheme(
        id = "obsidian_2026",
        name = { Text("Obsidian OLED") },
        standardLight = lightScheme,
        standardDark = darkScheme,
    )
}

private val lightScheme = lightColorScheme(
    primary = Color(0xFF09090B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE4E4E7),
    onPrimaryContainer = Color(0xFF18181B),
    secondary = Color(0xFF52525B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF4F4F5),
    onSecondaryContainer = Color(0xFF27272A),
    tertiary = Color(0xFF00A8B5),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCFFAFE),
    onTertiaryContainer = Color(0xFF083344),
    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
    background = OledTokens.Surface,
    onBackground = OledTokens.OnSurface,
    surface = OledTokens.Surface,
    onSurface = OledTokens.OnSurface,
    surfaceVariant = Color(0xFFF4F4F5),
    onSurfaceVariant = Color(0xFF71717A),
    outline = Color(0xFFE4E4E7),
    outlineVariant = Color(0xFFD4D4D8),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF18181B),
    inverseOnSurface = Color(0xFFFAFAFA),
    inversePrimary = Color(0xFFA1A1AA),
    surfaceDim = Color(0xFFE4E4E7),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAFAFA),
    surfaceContainer = Color(0xFFF4F4F5),
    surfaceContainerHigh = Color(0xFFE4E4E7),
    surfaceContainerHighest = Color(0xFFD4D4D8),
)

private val darkScheme = darkColorScheme(
    primary = OledTokens.Primary,
    onPrimary = OledTokens.OnPrimary,
    primaryContainer = OledTokens.SurfacePill,
    onPrimaryContainer = OledTokens.OnSurfacePill,
    secondary = OledTokens.NeonViolet,
    onSecondary = OledTokens.OnSurfacePill,
    secondaryContainer = Color(0xFF2A1042),
    onSecondaryContainer = Color(0xFFF3E8FF),
    tertiary = OledTokens.ElectricCyan,
    onTertiary = Color(0xFF000000),
    tertiaryContainer = Color(0xFF083344),
    onTertiaryContainer = Color(0xFFCFFAFE),
    error = OledTokens.Error,
    onError = OledTokens.OnError,
    errorContainer = Color(0xFF410002),
    onErrorContainer = OledTokens.Error,
    background = OledTokens.Surface,
    onBackground = OledTokens.OnSurface,
    surface = OledTokens.Surface,
    onSurface = OledTokens.OnSurface,
    surfaceVariant = OledTokens.SurfacePill,
    onSurfaceVariant = OledTokens.OnSurfaceMuted,
    outline = OledTokens.Outline,
    outlineVariant = OledTokens.OutlineStrong,
    scrim = Color(0xFF000000),
    inverseSurface = OledTokens.OnSurface,
    inverseOnSurface = OledTokens.Surface,
    inversePrimary = OledTokens.SurfaceHover,
    surfaceDim = OledTokens.Surface,
    surfaceBright = OledTokens.SurfaceHover,
    surfaceContainerLowest = OledTokens.Surface,
    surfaceContainerLow = OledTokens.Surface,
    surfaceContainer = OledTokens.SurfaceElevated,
    surfaceContainerHigh = OledTokens.SurfaceElevated,
    surfaceContainerHighest = OledTokens.SurfacePill,
)
