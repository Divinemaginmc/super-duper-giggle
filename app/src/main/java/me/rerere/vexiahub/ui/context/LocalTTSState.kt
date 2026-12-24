package me.rerere.vexiahub.ui.context

import androidx.compose.runtime.compositionLocalOf
import me.rerere.vexiahub.ui.hooks.CustomTtsState

val LocalTTSState = compositionLocalOf<CustomTtsState> { error("Not provided yet") }
