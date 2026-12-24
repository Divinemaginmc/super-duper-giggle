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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Original Vexia Core identity mark: a hairline-outlined tile with a soft ambient
 * wash and a crisp two-tone geometric "V". Used in the top bar, drawer, and hero.
 */
@Composable
fun CoreMark(
    modifier: Modifier = Modifier,
    diameter: Dp = 40.dp,
) {
    val accent = CoreTokens.Accent
    val violet = OledTokens.NeonViolet
    val ink = CoreTokens.Ink
    val shape = RoundedCornerShape(diameter * 0.30f)
    Box(
        modifier = modifier
            .size(diameter)
            .clip(shape)
            .background(CoreTokens.Pill)
            .border(1.dp, accent.copy(alpha = 0.45f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.30f),
                        violet.copy(alpha = 0.14f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.35f, h * 0.22f),
                    radius = maxOf(w, h) * 0.9f,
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
                color = accent.copy(alpha = 0.9f),
                radius = stroke * 0.75f,
                center = Offset(w * 0.50f, h * 0.20f),
            )
        }
    }
}
