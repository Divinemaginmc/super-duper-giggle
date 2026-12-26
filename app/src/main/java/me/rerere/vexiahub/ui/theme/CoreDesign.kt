package me.rerere.vexiahub.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * Vexia Core — original design system for both OLED dark and crisp light.
 * Replaces the legacy stacked pastel-card layout with a compact, hairline-outlined,
 * typography-first interface and dynamic ambient lighting accents.
 */
object CoreTokens {
    // Light mode (crisp alabaster + hairline graphite)
    val LightCanvas = Color(0xFFF8FAFC)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceElevated = Color(0xFFF1F5F9)
    val LightSurfacePill = Color(0xFFE6ECF5)
    val LightOnSurface = Color(0xFF0B0D12)
    val LightOnSurfaceMuted = Color(0xFF5A6270)
    val LightOutline = Color(0x140B0D12)   // rgba(11,13,18,0.08)
    val LightOutlineStrong = Color(0x240B0D12)
    val LightPrimary = Color(0xFF0B0D12)
    val LightOnPrimary = Color(0xFFFFFFFF)
    val LightAccent = Color(0xFF00A8C6)
    val LightError = Color(0xFFD93829)
    val LightSuccess = Color(0xFF059669)

    val ShadowAmbient = Color(0x33000000)
    val ShadowSpot = Color(0x1A000000)

    val CardRadius = 16.dp
    val PillRadius = 999.dp
    val GutterXs = 4.dp
    val GutterSm = 8.dp
    val GutterMd = 14.dp
    val GutterLg = 18.dp
    val GutterXl = 24.dp

    /** Electric cyan / soft violet focal accents. */
    val Cyan = Color(0xFF00E5FF)
    val Violet = Color(0xFF8B5CF6)

    val Canvas: Color @Composable get() = if (LocalDarkMode.current) OledTokens.Surface else LightCanvas

    val Card: Color @Composable get() = if (LocalDarkMode.current) OledTokens.SurfaceElevated else LightSurface

    val Pill: Color @Composable get() = if (LocalDarkMode.current) OledTokens.SurfacePill else LightSurfacePill

    /** Distinctly lifted composer surface, matching the ChatGPT pill contrast. */
    val Composer: Color @Composable get() = if (LocalDarkMode.current) OledTokens.SurfaceHover else Color(0xFFEDF1F7)

    val Elevated: Color @Composable get() = if (LocalDarkMode.current) OledTokens.SurfaceElevated else LightSurfaceElevated

    val Ink: Color @Composable get() = if (LocalDarkMode.current) OledTokens.OnSurface else LightOnSurface

    val Muted: Color @Composable get() = if (LocalDarkMode.current) OledTokens.OnSurfaceMuted else LightOnSurfaceMuted

    val Outline: Color @Composable get() = if (LocalDarkMode.current) OledTokens.Outline else LightOutline

    val OutlineStrong: Color @Composable get() = if (LocalDarkMode.current) OledTokens.OutlineStrong else LightOutlineStrong

    val Primary: Color @Composable get() = if (LocalDarkMode.current) OledTokens.Primary else LightPrimary

    val OnPrimary: Color @Composable get() = if (LocalDarkMode.current) OledTokens.OnPrimary else LightOnPrimary

    val Accent: Color @Composable get() = if (LocalDarkMode.current) OledTokens.ElectricCyan else LightAccent

    val VioletAccent: Color @Composable get() = Violet

    val Error: Color @Composable get() = if (LocalDarkMode.current) OledTokens.Error else LightError

    val Success: Color @Composable get() = if (LocalDarkMode.current) OledTokens.Success else LightSuccess
}

/** Compact hairline-outlined container shared by every Core surface. */
@Composable
fun CoreCard(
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

/** Uppercase-less compact section eyebrow. */
@Composable
fun CoreSectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = CoreTokens.GutterXs, vertical = CoreTokens.GutterSm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = text,
            color = CoreTokens.Muted,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.02.em,
            maxLines = 1,
        )
        trailing?.invoke()
    }
}

/** 1dp divider used between grouped Core rows. */
@Composable
fun CoreDivider(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = CoreTokens.GutterLg)
            .height(1.dp)
            .background(CoreTokens.Outline),
    )
}

/** Compact navigation/settings row: icon tile, title + optional subtitle, trailing slot. */
@Composable
fun CoreRow(
    title: String,
    subtitle: String? = null,
    icon: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .background(if (selected) CoreTokens.Pill else Color.Transparent)
            .padding(horizontal = CoreTokens.GutterLg, vertical = CoreTokens.GutterMd),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(CoreTokens.GutterMd),
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CoreTokens.Pill)
                    .border(1.dp, CoreTokens.Outline, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                icon()
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = CoreTokens.Ink,
                fontSize = 15.sp,
                lineHeight = 21.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    color = CoreTokens.Muted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (trailing != null) {
            Box(contentAlignment = Alignment.Center) {
                trailing()
            }
        }
    }
}

/** Monochrome status badge pill. */
@Composable
fun CoreBadge(
    text: String,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
) {
    Text(
        text = text,
        modifier = modifier
            .clip(RoundedCornerShape(CoreTokens.PillRadius))
            .background(if (accent) CoreTokens.Accent.copy(alpha = 0.14f) else CoreTokens.Pill)
            .border(
                1.dp,
                if (accent) CoreTokens.Accent.copy(alpha = 0.4f) else CoreTokens.Outline,
                RoundedCornerShape(CoreTokens.PillRadius),
            )
            .padding(horizontal = CoreTokens.GutterSm, vertical = CoreTokens.GutterXs),
        color = if (accent) CoreTokens.Accent else CoreTokens.Muted,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
    )
}

/** Avatar tile with initials and ambient ring. */
@Composable
fun CoreAvatar(
    initials: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(40.dp)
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
}
