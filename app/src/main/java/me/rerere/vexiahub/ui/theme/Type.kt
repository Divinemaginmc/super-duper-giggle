package me.rerere.vexiahub.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import me.rerere.vexiahub.R

/**
 * Original Vexia Core typography.
 * Explicitly pins the ROND/WONK variation axes to 0 so the interface never inherits
 * a device-level quirky or handwritten system font.
 */
@OptIn(ExperimentalTextApi::class)
private fun coreFont(weight: FontWeight) = Font(
    resId = R.font.google_sans_flex,
    weight = weight,
    variationSettings = FontVariation.Settings(
        FontVariation.weight(weight.weight),
        FontVariation.width(100f),
        FontVariation.grade(0),
        FontVariation.Setting("ROND", 0f),
        FontVariation.Setting("WONK", 0f),
    ),
)

@OptIn(ExperimentalTextApi::class)
val VexiaSans = FontFamily(
    coreFont(FontWeight.Normal),
    coreFont(FontWeight.Medium),
    coreFont(FontWeight.SemiBold),
    coreFont(FontWeight.Bold),
)

@OptIn(ExperimentalTextApi::class)
val JetbrainsMono = FontFamily(
    Font(
        resId = R.font.jetbrains_mono,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(FontWeight.Normal.weight),
        )
    )
)

private fun TextStyle.core(): TextStyle = copy(fontFamily = VexiaSans)

val Typography = Typography().let { base ->
    base.copy(
        displayLarge = base.displayLarge.core(),
        displayMedium = base.displayMedium.core(),
        displaySmall = base.displaySmall.core(),
        headlineLarge = base.headlineLarge.core(),
        headlineMedium = base.headlineMedium.core(),
        headlineSmall = base.headlineSmall.core(),
        titleLarge = base.titleLarge.core(),
        titleMedium = base.titleMedium.core(),
        titleSmall = base.titleSmall.core(),
        bodyLarge = base.bodyLarge.core(),
        bodyMedium = base.bodyMedium.core(),
        bodySmall = base.bodySmall.core(),
        labelLarge = base.labelLarge.core(),
        labelMedium = base.labelMedium.core(),
        labelSmall = base.labelSmall.core(),
    )
}
