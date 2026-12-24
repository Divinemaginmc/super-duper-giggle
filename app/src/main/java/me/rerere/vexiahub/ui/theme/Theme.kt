package me.rerere.vexiahub.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import kotlinx.serialization.Serializable
import me.rerere.vexiahub.ui.theme.OledAmbientAccent
import me.rerere.vexiahub.ui.theme.OledAmbientGlow
import me.rerere.vexiahub.ui.theme.OledTokens
import me.rerere.vexiahub.ui.theme.ProvideOledAmbient
import me.rerere.vexiahub.ui.hooks.rememberAmoledDarkMode
import me.rerere.vexiahub.ui.hooks.rememberCurrentColorMode
import me.rerere.vexiahub.ui.hooks.rememberUserSettingsState

private val ExtendLightColors = lightExtendColors()
private val ExtendDarkColors = darkExtendColors()
val LocalExtendColors = compositionLocalOf { ExtendLightColors }

val LocalDarkMode = compositionLocalOf { false }


@Serializable
enum class ColorMode {
    SYSTEM,
    LIGHT,
    DARK
}

@Composable
fun VexiahubTheme(
    colorMode: ColorMode = rememberCurrentColorMode(),
    content: @Composable () -> Unit
) {
    val settings by rememberUserSettingsState()

    val darkTheme = when (colorMode) {
        ColorMode.SYSTEM -> isSystemInDarkTheme()
        ColorMode.LIGHT -> false
        ColorMode.DARK -> true
    }
    val amoledDarkMode by rememberAmoledDarkMode()

    val colorScheme = when {
        settings.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> {
            val theme = findThemeById(settings.themeId, settings.customThemes)
                ?: findPresetTheme(settings.themeId)
            theme.getColorScheme(dark = darkTheme)
        }
    }
    val colorSchemeConverted = remember(darkTheme, amoledDarkMode, colorScheme) {
        if (darkTheme && amoledDarkMode) {
            colorScheme.copy(
                background = OledTokens.Surface,
                surface = OledTokens.Surface,
                surfaceDim = OledTokens.Surface,
                surfaceBright = OledTokens.SurfaceElevated,
                surfaceContainerLowest = OledTokens.Surface,
                surfaceContainerLow = OledTokens.Surface,
                surfaceContainer = OledTokens.SurfaceElevated,
                surfaceContainerHigh = OledTokens.SurfaceElevated,
                surfaceContainerHighest = OledTokens.SurfacePill,
                outline = OledTokens.Outline,
                outlineVariant = OledTokens.OutlineStrong,
                primary = OledTokens.Primary,
                onPrimary = OledTokens.OnPrimary,
                onSurfaceVariant = OledTokens.OnSurfaceMuted,
            )
        } else {
            colorScheme
        }
    }
    val extendColors = if (darkTheme) ExtendDarkColors else ExtendLightColors

    // 更新状态栏图标颜色
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    val oledAmbient = if (settings.dynamicColor) OledAmbientAccent.CYAN else OledAmbientAccent.VIOLET

    CompositionLocalProvider(
        LocalDarkMode provides darkTheme,
        LocalExtendColors provides extendColors,
        LocalOverscrollFactory provides null
    ) {
        ProvideOledAmbient(oledAmbient) {
            MaterialExpressiveTheme(
                colorScheme = colorSchemeConverted,
                typography = Typography,
                motionScheme = MotionScheme.expressive()
            ) {
                if (darkTheme) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        OledAmbientGlow(oledAmbient, modifier = Modifier.matchParentSize())
                        content()
                    }
                } else {
                    content()
                }
            }
        }
    }
}

val MaterialTheme.extendColors
    @Composable
    @ReadOnlyComposable
    get() = LocalExtendColors.current
