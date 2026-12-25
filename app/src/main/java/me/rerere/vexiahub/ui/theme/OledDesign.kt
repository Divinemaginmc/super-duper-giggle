package me.rerere.vexiahub.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * Core Agent OLED design tokens (Stitch "Settings & Chat" specification).
 * True-black canvas, elevated charcoal cards, hairline outlines, monochrome primary,
 * and three dynamic ambient lighting accents.
 */
object OledTokens {
    val Primary = Color(0xFFF4F6FA)
    val OnPrimary = Color(0xFF090A0F)
    val Surface = Color(0xFF090A0F)
    val OnSurface = Color(0xFFF4F6FA)
    val SurfaceElevated = Color(0xFF12141D)
    val OnSurfaceElevated = Color(0xFFF4F6FA)
    val SurfacePill = Color(0xFF1A1D29)
    val OnSurfacePill = Color(0xFFF4F6FA)
    val SurfaceHover = Color(0xFF232735)
    val OnSurfaceMuted = Color(0xFF8B93A7)
    val OnSurfaceSubtle = Color(0xFF6B7387)
    val Outline = Color(0x14FFFFFF)       // rgba(255,255,255,0.08)
    val OutlineStrong = Color(0x24FFFFFF) // rgba(255,255,255,0.14)
    val Success = Color(0xFF34D399)
    val OnSuccess = Color(0xFF000000)
    val Error = Color(0xFFFF897D)
    val OnError = Color(0xFF410002)
    val SyntaxKeyword = Color(0xFFC084FC)
    val SyntaxFunction = Color(0xFF60A5FA)
    val SyntaxString = Color(0xFF34D399)
    val SyntaxNumber = Color(0xFFFBBF24)
    val SyntaxComment = Color(0xFF8E9192)
    val ElectricCyan = Color(0xFF00E5FF)
    val NeonViolet = Color(0xFF8B5CF6)
    val CoralGold = Color(0xFFFF6B4A)

    val CardRadius = 16.dp
    val PillRadius = 999.dp
    val GutterXs = 4.dp
    val GutterSm = 8.dp
    val GutterMd = 14.dp
    val GutterLg = 18.dp
    val GutterXl = 24.dp
}

enum class OledAmbientAccent(val color: Color) {
    CYAN(OledTokens.ElectricCyan),
    VIOLET(OledTokens.NeonViolet),
    CORAL(OledTokens.CoralGold),
}

val LocalOledAmbientAccent = compositionLocalOf { OledAmbientAccent.CYAN }

/** Subtle dynamic ambient lighting behind the OLED canvas. */
@Composable
fun OledAmbientGlow(
    accent: OledAmbientAccent,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width
                val h = size.height
                val primary = if (accent == OledAmbientAccent.VIOLET) {
                    OledTokens.NeonViolet
                } else {
                    OledTokens.ElectricCyan
                }
                val topLeft = Brush.radialGradient(
                    colors = listOf(primary.copy(alpha = 0.10f), Color.Transparent),
                    center = Offset(w * 0.12f, -h * 0.04f),
                    radius = maxOf(w, h) * 0.55f,
                )
                val topRight = Brush.radialGradient(
                    colors = listOf(OledTokens.NeonViolet.copy(alpha = 0.09f), Color.Transparent),
                    center = Offset(w * 0.92f, h * 0.03f),
                    radius = maxOf(w, h) * 0.5f,
                )
                onDrawBehind {
                    if (w > 0f && h > 0f) {
                        drawRect(topLeft)
                        drawRect(topRight)
                    }
                }
            }
    )
}

/** Stitch section label: compact, medium weight, muted. */
@Composable
fun OledSectionLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier.padding(horizontal = OledTokens.GutterXs),
        color = CoreTokens.Muted,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.02.em,
    )
}

/** Elevated charcoal surface with a single hairline outline. */
@Composable
fun OledCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(14.dp, RoundedCornerShape(CoreTokens.CardRadius), ambientColor = CoreTokens.ShadowAmbient, spotColor = CoreTokens.ShadowSpot)
            .border(1.dp, CoreTokens.Outline, RoundedCornerShape(CoreTokens.CardRadius))
            .clip(RoundedCornerShape(CoreTokens.CardRadius)),
        color = CoreTokens.Card,
        contentColor = CoreTokens.Ink,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

/** Stitch identity block: initials avatar, two-line identity, trailing badge. */
@Composable
fun OledIdentityBlock(
    initials: String,
    title: String,
    subtitle: String,
    badge: String,
    modifier: Modifier = Modifier,
) {
    OledCard(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(OledTokens.GutterLg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(OledTokens.GutterMd),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(CoreTokens.Pill)
                    .border(1.dp, CoreTokens.Outline, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = initials,
                    color = CoreTokens.Ink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = CoreTokens.Ink,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    color = CoreTokens.Muted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = badge,
                color = CoreTokens.Ink,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(CoreTokens.PillRadius))
                    .background(CoreTokens.Pill)
                    .border(1.dp, CoreTokens.Outline, RoundedCornerShape(CoreTokens.PillRadius))
                    .padding(horizontal = OledTokens.GutterSm, vertical = OledTokens.GutterXs),
            )
        }
    }
}

/** Stitch radio row for model selection. */
@Composable
fun OledRadioRow(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(if (selected) CoreTokens.Pill else Color.Transparent)
            .padding(OledTokens.GutterLg),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(OledTokens.GutterMd),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = CoreTokens.Ink,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = description,
                color = CoreTokens.Muted,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        RadioButton(
            selected = selected,
            onClick = onClick,
        )
    }
}

/** Stitch segmented pill selector (32k / 128k / 256k). */
@Composable
fun OledPillSelector(
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(OledTokens.PillRadius))
            .background(CoreTokens.Pill)
            .border(1.dp, CoreTokens.Outline, RoundedCornerShape(CoreTokens.PillRadius))
            .padding(OledTokens.GutterXs),
        horizontalArrangement = Arrangement.spacedBy(OledTokens.GutterXs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEachIndexed { index, label ->
            val active = index == selectedIndex
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(OledTokens.PillRadius))
                    .background(if (active) CoreTokens.Primary else Color.Transparent)
                    .clickable { onSelected(index) }
                    .padding(horizontal = OledTokens.GutterMd, vertical = OledTokens.GutterXs),
            ) {
                Text(
                    text = label,
                    color = if (active) CoreTokens.OnPrimary else CoreTokens.Muted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

/** Stitch toggle row with white active switch and black thumb. */
@Composable
fun OledSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(OledTokens.GutterLg),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(OledTokens.GutterMd),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = CoreTokens.Ink,
                fontSize = 15.sp,
                lineHeight = 23.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (description != null) {
                Text(
                    text = description,
                    color = CoreTokens.Muted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

/** Stitch inference parameter slider with monospaced value readout. */
@Composable
fun OledSliderRow(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    modifier: Modifier = Modifier,
    formatValue: (Float) -> String = { "%.1f".format(it) },
) {
    var current by remember(value) { mutableFloatStateOf(value) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(OledTokens.GutterLg),
        verticalArrangement = Arrangement.spacedBy(OledTokens.GutterSm),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = label, color = CoreTokens.Ink, fontSize = 15.sp)
            Text(
                text = formatValue(current),
                color = CoreTokens.Ink,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            )
        }
        Slider(
            value = current,
            onValueChange = { current = it },
            onValueChangeFinished = { onValueChange(current) },
            valueRange = valueRange,
        )
    }
}

/** Isolated destructive action at the bottom of settings. */
@Composable
fun OledDestructiveButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(OledTokens.CardRadius))
            .background(CoreTokens.Card)
            .border(1.dp, CoreTokens.Outline, RoundedCornerShape(CoreTokens.CardRadius))
            .clickable(onClick = onClick)
            .padding(horizontal = OledTokens.GutterLg, vertical = OledTokens.GutterMd),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = CoreTokens.Error,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

/** Provides the OLED ambient accent to descendant composables. */
@Composable
fun ProvideOledAmbient(
    accent: OledAmbientAccent,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalOledAmbientAccent provides accent, content = content)
}
