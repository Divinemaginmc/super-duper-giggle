package me.rerere.vexiahub.toolcatalog

import java.io.File
import java.time.Instant
import me.rerere.ai.core.Tool
import me.rerere.ai.ui.UIMessagePart
import me.rerere.vexiahub.data.ai.InvocationSurfacePolicy
import me.rerere.vexiahub.data.ai.execution.InternalToolSecurityCatalog
import me.rerere.vexiahub.data.capability.CapabilityCatalog

/**
 * One immutable product of the ChatService/GenerationHandler tool assembly. The definitions and
 * their metadata snapshot are created together, so callers cannot accidentally expose a tool
 * which is absent from the directory or diagnostics surface.
 */
data class ToolSurface(
    val definitions: List<Tool>,
    val snapshot: ToolCatalogSnapshot,
)

/** The single bridge from assembled provider definitions to directory and audit views. */
object ToolSurfaceBuilder {
    fun build(definitions: List<Tool>): ToolSurface {
        val canonical = definitions.distinctBy(Tool::name)
        return ToolSurface(
            definitions = canonical,
            snapshot = ToolCatalogSnapshot.fromDefinitions(canonical),
        )
    }

    fun snapshot(definitions: List<Tool>): ToolCatalogSnapshot = build(definitions).snapshot

    /**
     * Source/configuration baseline used before a particular Provider turn exists. Dynamic
     * tools deliberately remain declarations in the report because their schemas arrive only at
     * runtime. The synthetic definitions never execute and exist solely to reuse the exact same
     * catalogue metadata path as a live surface.
     */
    fun staticCapabilityBaseline(): ToolSurface = build(
        staticToolNames().map { toolName ->
            val descriptor = CapabilityCatalog.byToolName(toolName)
            Tool(
                name = toolName,
                description = descriptor?.let { "VexiaHub capability ${it.id.name}." }
                    ?: "VexiaHub internal host tool.",
                execute = { emptyList<UIMessagePart>() },
            )
        },
    )

    /**
     * All built-in names that can be assembled without a user-installed MCP server or plugin.
     * This is deliberately the union of the two security registries, rather than a hand-written
     * report list. Runtime-only MCP/plugin definitions are declared separately in the exporter.
     */
    fun staticToolNames(): List<String> = buildSet {
        CapabilityCatalog.allCapabilities().forEach { addAll(it.toolNames) }
        addAll(InternalToolSecurityCatalog.ALL)
    }.sorted()
}

/** Privacy-safe Markdown exporter used for the requested developer desktop baseline. */
object ToolInventoryReport {
    const val DEFAULT_FILE_NAME = "VexiaHub_Second_User_Complete_Permissions_and_Tools.md"

    fun renderCompiledBaseline(generatedAt: Instant = Instant.now()): String {
        val baseline = ToolSurfaceBuilder.staticCapabilityBaseline().snapshot
        val entries = baseline.entries
        val capabilityCount = entries.mapNotNull { it.capabilityId }.distinct().size
        val internalCount = entries.count { it.source.name == "INTERNAL" }
        return buildString {
            appendLine("# VexiaHub Second User: Complete Permissions and Tools Inventory")
            appendLine()
            appendLine("Generated at: $generatedAt")
            appendLine("Scope: code and configuration baseline; no device data, ADB, keys, chats, paths, commands, or tool output were read.")
            appendLine()
            appendLine("## Second User autonomous execution boundaries")
            appendLine()
            appendLine("- Only a globally ACTIVE Second User, an unlocked device, and an allowed entry point:" +
                InvocationSurfacePolicy.CONFIRMED_LOCAL_SECOND_USER.joinToString { it.name })
            appendLine("- Even if the above conditions are met, Emergency Stop, HARDLINE, system permissions, foreground/lock-screen conditions, capability availability, and approval rules still apply.")
            appendLine("- Telegram, Web, MCP, external Intents, direct pet interaction, and automatic pet handoff do not inherit Second User identity.")
            appendLine()
            appendLine("## Statistics")
            appendLine()
            appendLine("- Classified capabilities: $capabilityCount")
            appendLine("- Total built-in static tool names: ${entries.size} (CapabilityCatalog and controlled host tools)")
            appendLine("- Dynamic external tool sources: MCP and plugins; Provider, Workspace, Termux, SSH, and Shizuku are conditionally injected via built-in names.")
            appendLine()
            appendLine("## Permissions and Tools")
            appendLine()
            appendLine("| Category | Tool | Risk | Approval | Allowed Entry | Prerequisites |")
            appendLine("|---|---|---|---|---|---|")
            entries.forEach { entry ->
                append('|').append(entry.categoryPath)
                append('|').append(entry.toolName)
                append('|').append(entry.risk?.name ?: "UNKNOWN")
                append('|').append(entry.approval.name)
                append('|').append(entry.allowedOrigins.joinToString { it.name })
                append('|').append(entry.requirements.joinToString())
                appendLine("|")
            }
            appendLine()
            appendLine("## Complete static inventory metadata")
            appendLine()
            appendLine("- Built-in static tool names: ${entries.size}")
            appendLine("- Capability groups: $capabilityCount; controlled internal host tools: $internalCount")
            appendLine("- `currently_injectable` means this definition is present in the captured tool surface. Runtime permission, unlock, bridge, approval, HARDLINE and Emergency Stop checks still apply.")
            appendLine()
            appendLine("| Category | Tool | Source | Risk | Approval | currently_injectable | Allowed origins | Requirements |")
            appendLine("|---|---|---|---|---|---|---|---|")
            entries.forEach { entry ->
                append('|').append(entry.categoryPath)
                append('|').append(entry.toolName)
                append('|').append(entry.source.name)
                append('|').append(entry.risk?.name ?: "UNKNOWN")
                append('|').append(entry.approval.name)
                append('|').append(entry.currentlyInjectable)
                append('|').append(entry.allowedOrigins.joinToString { it.name })
                append('|').append(entry.requirements.joinToString())
                appendLine("|")
            }
            appendLine()
            appendLine("## Dynamic definition declarations")
            appendLine()
            appendLine("- MCP: runtime `mcp__*` names; external and untrusted; every call needs approval; never auto-learned.")
            appendLine("- Plugin: runtime `plugin__*` names; external and untrusted; every call needs approval; never auto-learned.")
            appendLine("- Skill: fixed `use_skill` / `skill_get_content` entries; installed skill content changes, but it is not an arbitrary extra tool schema.")
            appendLine("- Workspace, Termux, SSH and Shizuku use built-in names above. Their actual injection still depends on bridge reachability, unlock state, origin policy and capability readiness.")
            appendLine()
            appendLine("## Dynamic Tool Sources")
            appendLine()
            appendLine("- MCP: runtime namespace `mcp__*`, externally defined, untrusted, approval required every time; catalog browsing only, no automatic learning.")
            appendLine("- Plugin: runtime namespace `plugin__*`, externally defined, untrusted, approval required every time; catalog browsing only, no automatic learning.")
            appendLine("- Workspace, Shizuku, and structured privileged tools: assembled only when the corresponding bridge, unlock, and entry policy conditions are met.")
            appendLine()
            appendLine("## Completeness Rules")
            appendLine()
            appendLine("The Provider's actual tool surface, Tool Catalog, and diagnostics must come from the same ToolSurfaceBuilder snapshot; if a new tool has no catalog entry or dynamic source declaration, coverage tests must fail.")
        }
    }

    fun writeDesktopBaseline(
        desktop: File = File(System.getProperty("user.home"), "Desktop"),
    ): File {
        val target = File(desktop, DEFAULT_FILE_NAME)
        target.parentFile?.mkdirs()
        target.writeText(renderCompiledBaseline())
        return target
    }
}
