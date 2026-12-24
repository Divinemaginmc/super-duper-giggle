package me.rerere.vexiahub.ui.pages.setting

import me.rerere.vexiahub.R
import me.rerere.vexiahub.Screen
import org.junit.Assert.assertEquals
import org.junit.Test

class AgentRuntimeSettingsRouteTest {
    @Test
    fun `settings home item targets the registered agent runtime screen`() {
        val homeItem = AgentRuntimeSettingsRoute.settingsHomeItem

        assertEquals(Screen.SettingAgentRuntime, AgentRuntimeSettingsRoute.screen)
        assertEquals(AgentRuntimeSettingsRoute.screen, homeItem.destination)
        assertEquals(R.string.agent_runtime_title, homeItem.titleRes)
        assertEquals(R.string.agent_runtime_summary, homeItem.summaryRes)
    }
}
