package me.rerere.vexiahub.pet

import android.content.Context
import kotlinx.coroutines.flow.first
import me.rerere.vexiahub.data.datastore.SettingsStore
import me.rerere.vexiahub.data.db.dao.PetDialogueDao
import me.rerere.vexiahub.pet.behavior.PetActionTraceStore
import me.rerere.vexiahub.pet.behavior.PetRuntimeDiagnosticSnapshot
import me.rerere.vexiahub.pet.behavior.PetRuntimeDiagnostics
import me.rerere.vexiahub.pet.resolvePetOverlaySelection

data class PetDiagnosticSnapshot(
    val overCapacitySessions: Int,
    val expiredPendingHandoffs: Int,
    val pendingSummaries: Int,
    val missingPackages: List<String>,
    val truncatedPersonas: List<String>,
    val actionTraceCount: Int,
    val rejectedActionCount: Int,
    val globalSelectionConfigured: Boolean,
    val runtimeDiagnostics: PetRuntimeDiagnosticSnapshot,
)

class PetDiagnostics(
    private val context: Context,
    private val dao: PetDialogueDao,
    private val settingsStore: SettingsStore,
    private val summaryScheduler: PetSummaryScheduler,
    private val actionTraceStore: PetActionTraceStore? = null,
    private val runtimeDiagnosticsStore: PetRuntimeDiagnostics? = null,
) {
    suspend fun inspect(): PetDiagnosticSnapshot {
        val settings = settingsStore.settingsFlow.first { !it.init }
        val selection = settings.resolvePetOverlaySelection()
        val enabled = selection?.let { listOf(it.assistant) }.orEmpty()
        val traces = actionTraceStore?.traces?.value.orEmpty()
        return PetDiagnosticSnapshot(
            overCapacitySessions = dao.countOverCapacitySessions(),
            expiredPendingHandoffs = dao.countExpiredPendingHandoffs(System.currentTimeMillis()),
            pendingSummaries = dao.getPendingSummaries(1_000).size,
            missingPackages = enabled.filter { assistant ->
                assistant.petPackageId?.let { !context.filesDir.resolve("pets/$it/pet.json").isFile } ?: true
            }.map { it.name.ifBlank { it.id.toString() } },
            truncatedPersonas = enabled.filter { PetPersonaSource.buildProjection(it).truncated }
                .map { it.name.ifBlank { it.id.toString() } },
            actionTraceCount = traces.size,
            rejectedActionCount = traces.count { !it.accepted },
            globalSelectionConfigured = selection != null,
            runtimeDiagnostics = runtimeDiagnosticsStore?.snapshot?.value ?: PetRuntimeDiagnosticSnapshot(),
        )
    }

    suspend fun repair(): Int {
        val expired = dao.expireHandoffs(System.currentTimeMillis())
        val pending = dao.getPendingSummaries(100)
        pending.forEach { summaryScheduler.schedule(it.sessionId) }
        return expired + pending.size
    }
}
