package me.rerere.vexiahub

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VexiaHubAppProcessTest {
    @Test
    fun `voice interactor process is classified as lightweight`() {
        assertTrue(
            isVoiceInteractorProcess(
                packageName = "me.rerere.vexiahub",
                processName = "me.rerere.vexiahub:voice_interactor",
            ),
        )
    }

    @Test
    fun `main and unrelated processes are not classified as voice interactor`() {
        assertFalse(isVoiceInteractorProcess("me.rerere.vexiahub", "me.rerere.vexiahub"))
        assertFalse(isVoiceInteractorProcess("me.rerere.vexiahub", "me.rerere.vexiahub:web"))
        assertFalse(isVoiceInteractorProcess("me.rerere.vexiahub", null))
    }

    @Test
    fun `plugin runtime process is classified as lightweight`() {
        assertTrue(
            isPluginRuntimeProcess(
                packageName = "me.rerere.vexiahub",
                processName = "me.rerere.vexiahub:plugin_runtime",
            )
        )
        assertFalse(isPluginRuntimeProcess("me.rerere.vexiahub", "me.rerere.vexiahub"))
        assertFalse(isPluginRuntimeProcess("me.rerere.vexiahub", "me.rerere.vexiahub:web"))
    }
}
