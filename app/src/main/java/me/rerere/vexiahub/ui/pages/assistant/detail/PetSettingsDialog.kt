package me.rerere.vexiahub.ui.pages.assistant.detail

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.math.roundToInt
import me.rerere.vexiahub.data.model.Assistant
import me.rerere.vexiahub.pet.PetHandoffMode
import me.rerere.vexiahub.pet.assets.AndroidPetImageProbe
import me.rerere.vexiahub.pet.assets.CodexPetPackageImporter
import me.rerere.vexiahub.pet.assets.CodexPetManifest
import me.rerere.vexiahub.pet.assets.PetPackageException
import me.rerere.vexiahub.pet.overlay.DesktopPetService
import me.rerere.vexiahub.ui.components.ui.Select

@Composable
fun PetSettingsDialog(
    assistant: Assistant,
    onDismiss: () -> Unit,
    onUpdate: (Assistant, afterUpdate: () -> Unit) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var draft by remember(assistant) { mutableStateOf(assistant) }
    var status by remember { mutableStateOf<String?>(null) }
    var replacementUri by remember { mutableStateOf<Uri?>(null) }
    var showProfileEditor by remember { mutableStateOf(false) }
    var forceRendererReload by remember { mutableStateOf(false) }
    var installedPets by remember { mutableStateOf<List<CodexPetManifest>>(emptyList()) }

    suspend fun refreshInstalledPets() {
        installedPets = withContext(Dispatchers.IO) {
            listInstalledPetManifests(context.filesDir.resolve("pets"))
        }
    }

    LaunchedEffect(Unit) {
        refreshInstalledPets()
    }

    fun importPackage(uri: Uri, replace: Boolean) {
        scope.launch {
            status = "Validating resource pack..."
            val result = runCatching {
                context.contentResolver.openInputStream(uri).use { input ->
                    requireNotNull(input)
                    CodexPetPackageImporter(
                        petsRoot = context.filesDir.resolve("pets"),
                        imageProbe = AndroidPetImageProbe,
                    ).import(input, replaceExisting = replace)
                }
            }
            result.onSuccess { installed ->
                draft = draft.copy(petPackageId = installed.manifest.id)
                forceRendererReload = forceRendererReload || replace
                refreshInstalledPets()
                status = "Imported ${installed.manifest.displayName}"
                replacementUri = null
            }.onFailure { error ->
                if (error is PetPackageException && error.code == "pet_id_exists" && !replace) {
                    replacementUri = uri
                    status = "A pet with the same ID already exists; replace it?"
                } else {
                    status = (error as? PetPackageException)?.code ?: "Import failed"
                }
            }
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { importPackage(it, false) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Second User desktop pet") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (draft.privilegedConversationId == null) {
                    Text("Configure a fixed Second User session for this assistant first.", color = MaterialTheme.colorScheme.error)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text("Enable desktop pet")
                        Text("Auto-hide when locked or screen off", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = draft.petEnabled,
                        enabled = draft.privilegedConversationId != null,
                        onCheckedChange = { draft = draft.copy(petEnabled = it) },
                    )
                }
                Text("Pet persona", style = MaterialTheme.typography.labelLarge)
                if (installedPets.isNotEmpty()) {
                    val selectedManifest = installedPets.firstOrNull { manifest ->
                        manifest.id == draft.petPackageId
                    } ?: CodexPetManifest(
                        id = draft.petPackageId.orEmpty(),
                        displayName = draft.petPackageId ?: "Select a desktop pet",
                    )
                    Select(
                        options = installedPets,
                        selectedOption = selectedManifest,
                        onOptionSelected = { manifest ->
                            if (draft.petPackageId != manifest.id) {
                                draft = draft.copy(petPackageId = manifest.id)
                                forceRendererReload = true
                                status = "Selected ${manifest.displayName}; switches immediately on save"
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        optionToString = { manifest -> manifest.displayName },
                    )
                    Text(
                        "Tap the current character to see the remaining ${installedPets.size} installed desktop pets",
                        style = MaterialTheme.typography.bodySmall,
                    )
                } else {
                    Text("Pet resource pack not installed yet", style = MaterialTheme.typography.bodySmall)
                }
                Button(
                    onClick = {
                        picker.launch(arrayOf("application/zip", "application/octet-stream"))
                    },
                ) {
                    Text("Import a new .codex-pet.zip")
                }
                if (draft.petPackageId != null) {
                    TextButton(onClick = { showProfileEditor = true }) {
                        Text("Edit safe visual actions")
                    }
                }
                Text("Pet size ${(draft.petScale.coerceIn(0.05f, 2.0f) * 100).roundToInt()}%")
                Slider(
                    value = draft.petScale.coerceIn(0.05f, 2.0f),
                    onValueChange = { draft = draft.copy(petScale = it) },
                    valueRange = 0.05f..2.0f,
                    steps = 38,
                )
                Text("Scales down proportionally when it exceeds the available screen area", style = MaterialTheme.typography.bodySmall)
                Text("Animation speed ${draft.petAnimationFps.coerceIn(4, 12)} fps")
                Slider(
                    value = draft.petAnimationFps.coerceIn(4, 12).toFloat(),
                    onValueChange = { draft = draft.copy(petAnimationFps = it.roundToInt()) },
                    valueRange = 4f..12f,
                    steps = 7,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text("Idle action pool")
                        Text("Off by default; plays randomly only when the screen is on, truly idle, and not in power-saving/low-battery mode", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = draft.petIdlePoolEnabled,
                        onCheckedChange = { draft = draft.copy(petIdlePoolEnabled = it) },
                    )
                }
                OutlinedTextField(
                    value = draft.petSupplement.orEmpty(),
                    onValueChange = { draft = draft.copy(petSupplement = it.take(2_000)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Pet supplementary persona") },
                    maxLines = 4,
                )
                Text("Touch-zone calibration: head ${(draft.petHeadBoundary * 100).toInt()}%")
                Slider(
                    value = draft.petHeadBoundary,
                    onValueChange = { value ->
                        draft = draft.copy(
                            petHeadBoundary = value,
                            petBodyBoundary = draft.petBodyBoundary.coerceAtLeast(value + 0.1f),
                        )
                    },
                    valueRange = 0.15f..0.55f,
                )
                Text("Body ends at ${(draft.petBodyBoundary * 100).toInt()}%; below is the feet region")
                Slider(
                    value = draft.petBodyBoundary,
                    onValueChange = { draft = draft.copy(petBodyBoundary = it) },
                    valueRange = (draft.petHeadBoundary + 0.1f)..0.95f,
                )
                Text("Handoff mode", style = MaterialTheme.typography.labelLarge)
                PetHandoffMode.entries.forEach { mode ->
                    val label = when (mode) {
                        PetHandoffMode.CONFIRM -> "Confirm before handoff (default)"
                        PetHandoffMode.AUTO -> "Automatic low-priority handoff (at most once every 30 minutes; all tools re-approved)"
                        PetHandoffMode.SUGGEST_ONLY -> "Notify only, do not hand off"
                    }
                    TextButton(onClick = { draft = draft.copy(petHandoffMode = mode.name) }) {
                        Text((if (draft.petHandoffMode == mode.name) "● " else "○ ") + label)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Attempt recovery on startup (off by default)")
                    Switch(
                        checked = draft.petBootRestoreEnabled,
                        onCheckedChange = { draft = draft.copy(petBootRestoreEnabled = it) },
                    )
                }
                if (!Settings.canDrawOverlays(context)) {
                    TextButton(onClick = {
                        context.startActivity(
                            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")),
                        )
                    }) { Text("Grant overlay permission") }
                }
                status?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                replacementUri?.let { uri ->
                    Row {
                        TextButton(onClick = { importPackage(uri, true) }) { Text("Confirm replacement") }
                        TextButton(onClick = { replacementUri = null; status = null }) { Text("Cancel") }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val saved = draft.copy(
                    petScale = draft.petScale.coerceIn(0.05f, 2.0f),
                    petAnimationFps = draft.petAnimationFps.coerceIn(4, 12),
                )
                val appContext = context.applicationContext
                onUpdate(saved) {
                    if (saved.petEnabled) {
                        if (forceRendererReload) {
                            DesktopPetService.reload(appContext)
                        } else {
                            DesktopPetService.start(appContext)
                        }
                    } else {
                        DesktopPetService.stop(appContext)
                    }
                }
                onDismiss()
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
    draft.petPackageId?.takeIf { showProfileEditor }?.let { packageId ->
        PetVisualProfileEditorDialog(
            packageId = packageId,
            onDismiss = { showProfileEditor = false },
        )
    }
}

internal fun listInstalledPetManifests(petsRoot: File): List<CodexPetManifest> {
    val json = Json { ignoreUnknownKeys = true }
    return petsRoot.listFiles().orEmpty()
        .asSequence()
        .filter { directory -> directory.isDirectory && !directory.name.startsWith(".") }
        .mapNotNull { directory ->
            runCatching {
                json.decodeFromString<CodexPetManifest>(
                    File(directory, "pet.json").readText(Charsets.UTF_8),
                )
            }.getOrNull()
        }
        .sortedBy { manifest -> manifest.displayName.lowercase() }
        .toList()
}
