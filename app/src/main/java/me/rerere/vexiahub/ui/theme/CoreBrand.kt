package me.rerere.vexiahub.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Cyan-to-violet focal gradient used on the welcome headline accent. */
@Composable
fun CoreAccentGradient(): Brush {
    val cyan = CoreTokens.Cyan
    val violet = CoreTokens.Violet
    return Brush.linearGradient(listOf(cyan, violet))
}

/**
 * Original Vexia Core identity mark: a frosted squircle with a faint radial backlight,
 * hairline rim, and a crisp two-tone geometric "V".
 */
@Composable
fun CoreMark(
    modifier: Modifier = Modifier,
    diameter: Dp = 40.dp,
) {
    val accent = CoreTokens.Accent
    val violet = CoreTokens.Violet
    val ink = CoreTokens.Ink
    val shape = RoundedCornerShape(diameter * 0.28f)
    Box(
        modifier = modifier
            .size(diameter)
            .shadow(
                elevation = 12.dp,
                shape = shape,
                ambientColor = accent.copy(alpha = 0.18f),
                spotColor = violet.copy(alpha = 0.14f),
            )
            .clip(shape)
            .background(CoreTokens.Pill.copy(alpha = 0.62f))
            .border(1.dp, CoreTokens.Outline, shape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Faint radial backlight inside the frosted squircle
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.22f),
                        violet.copy(alpha = 0.10f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.32f, h * 0.26f),
                    radius = maxOf(w, h) * 0.85f,
                )
            )
            val stroke = (w * 0.075f).coerceAtLeast(1.5f)
            drawLine(
                color = accent,
                start = Offset(w * 0.24f, h * 0.28f),
                end = Offset(w * 0.50f, h * 0.76f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = ink,
                start = Offset(w * 0.50f, h * 0.76f),
                end = Offset(w * 0.76f, h * 0.28f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = violet.copy(alpha = 0.85f),
                radius = stroke * 0.7f,
                center = Offset(w * 0.50f, h * 0.20f),
            )
        }
    }
}
