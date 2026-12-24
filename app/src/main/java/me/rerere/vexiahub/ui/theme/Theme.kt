package me.rerere.vexiahub.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import kotlinx.serialization.Serializable
import me.rerere.vexiahub.ui.theme.OledAmbientAccent
import me.rerere.vexiahub.ui.theme.OledAmbientGlow
import me.rerere.vexiahub.ui.theme.OledTokens
import me.rerere.vexiahub.ui.theme.ProvideOledAmbient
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

/** Original Vexia Core dark scheme: true-black OLED canvas with vibrant ambient accents. */
private val CoreDarkScheme = darkColorScheme(
    primary = OledTokens.Primary,
    onPrimary = OledTokens.OnPrimary,
    primaryContainer = OledTokens.SurfacePill,
    onPrimaryContainer = OledTokens.OnSurfacePill,
    secondary = OledTokens.ElectricCyan,
    onSecondary = OledTokens.OnPrimary,
    secondaryContainer = OledTokens.SurfacePill,
    onSecondaryContainer = OledTokens.OnSurfacePill,
    tertiary = OledTokens.NeonViolet,
    onTertiary = OledTokens.OnPrimary,
    tertiaryContainer = OledTokens.SurfaceElevated,
    onTertiaryContainer = OledTokens.OnSurfacePill,
    error = OledTokens.Error,
    onError = OledTokens.OnError,
    errorContainer = OledTokens.SurfaceElevated,
    onErrorContainer = OledTokens.Error,
    background = OledTokens.Surface,
    onBackground = OledTokens.OnSurface,
    surface = OledTokens.Surface,
    onSurface = OledTokens.OnSurface,
    surfaceVariant = OledTokens.SurfaceElevated,
    onSurfaceVariant = OledTokens.OnSurfaceMuted,
    surfaceDim = OledTokens.Surface,
    surfaceBright = OledTokens.SurfaceElevated,
    surfaceContainerLowest = OledTokens.Surface,
    surfaceContainerLow = OledTokens.Surface,
    surfaceContainer = OledTokens.SurfaceElevated,
    surfaceContainerHigh = OledTokens.SurfaceElevated,
    surfaceContainerHighest = OledTokens.SurfacePill,
    outline = OledTokens.Outline,
    outlineVariant = OledTokens.OutlineStrong,
    inverseSurface = OledTokens.OnSurfacePill,
    inverseOnSurface = OledTokens.OnPrimary,
    inversePrimary = OledTokens.OnPrimary,
    scrim = Color.Black,
)

/** Original Vexia Core light scheme: crisp monochrome surfaces with hairline borders. */
private val CoreLightScheme = lightColorScheme(
    primary = CoreTokens.LightPrimary,
    onPrimary = CoreTokens.LightOnPrimary,
    primaryContainer = CoreTokens.LightSurfacePill,
    onPrimaryContainer = CoreTokens.LightOnSurface,
    secondary = CoreTokens.LightAccent,
    onSecondary = CoreTokens.LightOnPrimary,
    secondaryContainer = CoreTokens.LightSurfaceElevated,
    onSecondaryContainer = CoreTokens.LightOnSurface,
    tertiary = Color(0xFF6D28D9),
    onTertiary = CoreTokens.LightOnPrimary,
    tertiaryContainer = CoreTokens.LightSurfaceElevated,
    onTertiaryContainer = CoreTokens.LightOnSurface,
    error = CoreTokens.LightError,
    onError = Color.White,
    errorContainer = Color(0xFFFDECE9),
    onErrorContainer = CoreTokens.LightError,
    background = CoreTokens.LightCanvas,
    onBackground = CoreTokens.LightOnSurface,
    surface = CoreTokens.LightCanvas,
    onSurface = CoreTokens.LightOnSurface,
    surfaceVariant = CoreTokens.LightSurfaceElevated,
    onSurfaceVariant = CoreTokens.LightOnSurfaceMuted,
    surfaceDim = CoreTokens.LightSurfaceElevated,
    surfaceBright = CoreTokens.LightSurface,
    surfaceContainerLowest = CoreTokens.LightSurface,
    surfaceContainerLow = CoreTokens.LightSurface,
    surfaceContainer = CoreTokens.LightSurface,
    surfaceContainerHigh = CoreTokens.LightSurfaceElevated,
    surfaceContainerHighest = CoreTokens.LightSurfacePill,
    outline = CoreTokens.LightOutline,
    outlineVariant = CoreTokens.LightOutlineStrong,
    inverseSurface = CoreTokens.LightOnSurface,
    inverseOnSurface = CoreTokens.LightOnPrimary,
    inversePrimary = CoreTokens.LightOnPrimary,
    scrim = Color(0x66000000),
)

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

    val colorScheme: ColorScheme = when {
        settings.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> CoreDarkScheme
        else -> CoreLightScheme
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
                colorScheme = colorScheme,
                typography = Typography,
                motionScheme = MotionScheme.expressive()
            ) {
                if (darkTheme) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        OledAmbientGlow(oledAmbient, modifier = Modifier.fillMaxSize())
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
