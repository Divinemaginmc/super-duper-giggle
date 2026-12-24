package me.rerere.vexiahub.ui.context

import androidx.compose.runtime.compositionLocalOf
import me.rerere.vexiahub.ui.hooks.CustomAsrState

val LocalASRState = compositionLocalOf<CustomAsrState> { error("Not provided yet") }

