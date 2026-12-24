package me.rerere.vexiahub.ui.context

import androidx.compose.runtime.staticCompositionLocalOf
import me.rerere.vexiahub.data.datastore.Settings

val LocalSettings = staticCompositionLocalOf<Settings> {
    error("No SettingsStore provided")
}
