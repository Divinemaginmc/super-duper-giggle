package me.rerere.vexiahub.ui.pages.chat

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import me.rerere.hugeicons.HugeIcons
import me.rerere.hugeicons.stroke.AiMagic
import me.rerere.hugeicons.stroke.Code
import me.rerere.hugeicons.stroke.FileView
import me.rerere.hugeicons.stroke.Idea01
import me.rerere.hugeicons.stroke.PencilEdit01
import me.rerere.hugeicons.stroke.Rocket01
import me.rerere.vexiahub.ui.theme.CoreAccentGradient
import me.rerere.vexiahub.ui.theme.CoreMark
import me.rerere.vexiahub.ui.theme.CoreTokens

private data class CoreStarter(
    val label: String,
    val prompt: String,
    val icon: ImageVector,
)

private val CoreStarters = listOf(
    CoreStarter("Write", "Write a short, clear draft about ", HugeIcons.PencilEdit01),
    CoreStarter("Brainstorm", "Brainstorm five fresh ideas for ", HugeIcons.Idea01),
    CoreStarter("Code", "Write clean Kotlin code that ", HugeIcons.Code),
    CoreStarter("Summarize", "Summarize the key points of ", HugeIcons.FileView),
    CoreStarter("Plan", "Make a step-by-step plan for ", HugeIcons.Rocket01),
)

/** Original Vexia Core welcome state for a fresh conversation. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CoreWelcome(
    onPickPrompt: (String) -> Unit,
    onOpenModelSetup: () -> Unit,
    showModelSetup: Boolean,
    modifier: Modifier = Modifier,
) {
    val accent = CoreTokens.Accent
    val violet = CoreTokens.Violet
    val ink = CoreTokens.Ink
    val muted = CoreTokens.Muted
    val outline = CoreTokens.Outline
    val pill = CoreTokens.Pill
    val gradient = CoreAccentGradient()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = CoreTokens.GutterLg, vertical = CoreTokens.GutterXl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(CoreTokens.GutterLg),
    ) {
        // Frosted squircle with a faint radial backlight behind the V emblem.
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(180.dp)) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.14f),
                            violet.copy(alpha = 0.07f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = size.width / 2f,
                    )
                )
            }
            CoreMark(diameter = 88.dp)
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(CoreTokens.GutterSm),
        ) {
            Text(
                text = buildAnnotatedString {
                    append("How can I help ")
                    withStyle(SpanStyle(brush = gradient)) { append("you today?") }
                },
                color = ink,
                fontSize = 32.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.03).em,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Ask anything. Draft, research, or build with Vexia Core.",
                color = muted,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center,
            )
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalArrangement = Arrangement.spacedBy(CoreTokens.GutterSm),
        ) {
            CoreStarters.forEach { starter ->
                val interactionSource = remember { MutableInteractionSource() }
                val pressed by interactionSource.collectIsPressedAsState()
                val chipShape = RoundedCornerShape(CoreTokens.PillRadius)
                Surface(
                    onClick = { onPickPrompt(starter.prompt) },
                    shape = chipShape,
                    color = if (pressed) accent.copy(alpha = 0.12f) else pill.copy(alpha = 0.55f),
                    contentColor = ink,
                    modifier = Modifier
                        .border(
                            1.dp,
                            if (pressed) accent.copy(alpha = 0.45f) else outline,
                            chipShape,
                        ),
                    interactionSource = interactionSource,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (pressed) accent.copy(alpha = 0.18f) else pill, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = starter.icon,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = if (pressed) accent else muted,
                            )
                        }
                        Text(
                            text = starter.label,
                            color = if (pressed) accent else ink,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }

        if (showModelSetup) {
            Surface(
                onClick = onOpenModelSetup,
                shape = RoundedCornerShape(CoreTokens.PillRadius),
                color = accent.copy(alpha = 0.12f),
                contentColor = accent,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(HugeIcons.AiMagic, null, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Set up AI",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}
