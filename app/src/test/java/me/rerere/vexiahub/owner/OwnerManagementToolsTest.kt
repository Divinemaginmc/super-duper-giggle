package me.rerere.vexiahub.owner

import me.rerere.vexiahub.assistant.SecondUserAdmissionSnapshot
import me.rerere.vexiahub.assistant.SecondUserAuthorityRegistry
import me.rerere.vexiahub.data.ai.ToolCallOrigin
import me.rerere.vexiahub.data.ai.tools.ToolInvocationContext
import me.rerere.vexiahub.data.ai.tools.createOwnerManagementTools
import me.rerere.vexiahub.data.ai.tools.ownerActionGuideCoverageGaps
import me.rerere.vexiahub.privilege.PrivilegedSessionContext
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.uuid.Uuid

class OwnerManagementToolsTest {
    private val assistantId = Uuid.parse("30000000-0000-0000-0000-000000000003")
    private val conversationId = Uuid.parse("40000000-0000-0000-0000-000000000004")
    private val snapshot = SecondUserAdmissionSnapshot.create(
        assistantId, conversationId, 3, ToolCallOrigin.LocalChat,
    )

    @After
    fun clear() = SecondUserAuthorityRegistry.install(null)

    @Test
    fun `direct owner surface exposes every compact family without a discovery gate`() {
        SecondUserAuthorityRegistry.install(snapshot)
        val tools = createOwnerManagementTools(context()) { request, _ ->
            OwnerOperationResult(
                ok = true,
                requestId = request.requestId,
                state = OwnerOperationState.COMMITTED,
                code = "OK",
                message = "ok",
            )
        }

        assertEquals(OwnerToolFamily.entries.size, tools.size)
        assertEquals(OwnerToolFamily.entries.map { it.toolName }.toSet(), tools.map { it.name }.toSet())
        assertFalse(
            tools.any {
                it.name.startsWith("setup_") ||
                    it.name.startsWith("tool_catalog_") ||
                    it.name == "vexiahub_state_get"
            },
        )
    }

    @Test
    fun `remote target does not expose owner tools`() {
        SecondUserAuthorityRegistry.install(snapshot)
        val remote = context().copy(
            callOrigin = ToolCallOrigin.Telegram,
            privilege = context().privilege?.copy(origin = ToolCallOrigin.Telegram),
        )
        assertFalse(me.rerere.vexiahub.data.ai.tools.isOwnerToolSurfaceAvailable(remote))
        assertTrue(me.rerere.vexiahub.data.ai.tools.isOwnerToolSurfaceAvailable(context()))
    }

    @Test
    fun `every advertised owner action documents its direct arguments`() {
        assertTrue(ownerActionGuideCoverageGaps().isEmpty())
    }

    private fun context() = ToolInvocationContext(
        callerAssistantId = assistantId.toString(),
        callerConversationId = conversationId.toString(),
        callerModelId = "model",
        callerProviderId = "provider",
        callOrigin = ToolCallOrigin.LocalChat,
        privilege = PrivilegedSessionContext(
            assistantId = assistantId,
            conversationId = conversationId,
            origin = ToolCallOrigin.LocalChat,
            privilegedConversationId = conversationId,
            identityName = "owner",
            isPrivileged = true,
            expandLocalTools = true,
            autoApproveTools = true,
            unrestrictedOverride = false,
            authoritySubjectId = snapshot.subjectId,
            authorityEpoch = snapshot.authorityEpoch,
        ),
    )
}
