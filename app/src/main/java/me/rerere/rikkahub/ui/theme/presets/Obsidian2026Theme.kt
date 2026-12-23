package me.rerere.rikkahub.ui.theme.presets

import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import me.rerere.rikkahub.ui.theme.PresetTheme

val Obsidian2026ThemePreset by lazy {
    PresetTheme(
        id = "obsidian_2026",
        name = { Text("Obsidian 2026") },
        standardLight = lightScheme,
        standardDark = darkScheme,
    )
}

private val lightScheme = lightColorScheme(
    primary = Color(0xFF0891B2),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE4F4FB),
    onPrimaryContainer = Color(0xFF063B4B),
    secondary = Color(0xFF7C3AED),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF0E9FF),
    onSecondaryContainer = Color(0xFF2E1065),
    tertiary = Color(0xFF1EEFFE),
    onTertiary = Color(0xFF04172F),
    tertiaryContainer = Color(0xFFCFFAFE),
    onTertiaryContainer = Color(0xFF083344),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),
    background = Color(0xFFF4F9FD),
    onBackground = Color(0xFF0B203A),
    surface = Color(0xFFF4F9FD),
    onSurface = Color(0xFF0B203A),
    surfaceVariant = Color(0xFFE4F4FB),
    onSurfaceVariant = Color(0xFF58748F),
    outline = Color(0xFF58748F),
    outlineVariant = Color(0xFFD2E2F0),
    scrim = Color(0xFF04172F),
    inverseSurface = Color(0xFF0B203A),
    inverseOnSurface = Color(0xFFE8F4FF),
    inversePrimary = Color(0xFF67E8F9),
    surfaceDim = Color(0xFFDCE9F3),
    surfaceBright = Color(0xFFF4F9FD),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEDF5FB),
    surfaceContainer = Color(0xFFE8F2F9),
    surfaceContainerHigh = Color(0xFFE2EDF6),
    surfaceContainerHighest = Color(0xFFDCE9F3),
)

private val darkScheme = darkColorScheme(
    primary = Color(0xFF1EEFFE),
    onPrimary = Color(0xFF04172F),
    primaryContainer = Color(0xFF0B3A54),
    onPrimaryContainer = Color(0xFFB8F7FF),
    secondary = Color(0xFF8B5CF6),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF2A1B4D),
    onSecondaryContainer = Color(0xFFDCCFFF),
    tertiary = Color(0xFF0891B2),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF0B2545),
    onTertiaryContainer = Color(0xFFB8F7FF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF04172F),
    onBackground = Color(0xFFE8F4FF),
    surface = Color(0xFF0A213F),
    onSurface = Color(0xFFE8F4FF),
    surfaceVariant = Color(0xFF102C50),
    onSurfaceVariant = Color(0xFF8FB2D1),
    outline = Color(0xFF8FB2D1),
    outlineVariant = Color(0xFF275077),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFE8F4FF),
    inverseOnSurface = Color(0xFF0B203A),
    inversePrimary = Color(0xFF0891B2),
    surfaceDim = Color(0xFF04172F),
    surfaceBright = Color(0xFF0D2747),
    surfaceContainerLowest = Color(0xFF020C1B),
    surfaceContainerLow = Color(0xFF061C36),
    surfaceContainer = Color(0xFF0A213F),
    surfaceContainerHigh = Color(0xFF0F2A4C),
    surfaceContainerHighest = Color(0xFF143258),
)
