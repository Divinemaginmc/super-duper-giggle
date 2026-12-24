package me.rerere.vexiahub.ui.pages.setting

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.rerere.ai.provider.ModelType
import me.rerere.hugeicons.HugeIcons
import me.rerere.hugeicons.stroke.AiMagic
import me.rerere.hugeicons.stroke.Alert01
import me.rerere.hugeicons.stroke.Tick01
import me.rerere.hugeicons.stroke.Book01
import me.rerere.hugeicons.stroke.Brain02
import me.rerere.hugeicons.stroke.Clapping01
import me.rerere.hugeicons.stroke.Bookshelf01
import me.rerere.hugeicons.stroke.Clock02
import me.rerere.hugeicons.stroke.Database02
import me.rerere.hugeicons.stroke.Console
import me.rerere.hugeicons.stroke.Earth
import me.rerere.hugeicons.stroke.Wrench01
import me.rerere.hugeicons.stroke.Developer
import me.rerere.hugeicons.stroke.GlobalSearch
import me.rerere.hugeicons.stroke.ImageUpload
import me.rerere.hugeicons.stroke.InLove
import me.rerere.hugeicons.stroke.LookTop
import me.rerere.hugeicons.stroke.McpServer
import me.rerere.hugeicons.stroke.Megaphone01
import me.rerere.hugeicons.stroke.Package
import me.rerere.hugeicons.stroke.Connect
import me.rerere.hugeicons.stroke.ServerStack01
import me.rerere.hugeicons.stroke.Shield01
import me.rerere.hugeicons.stroke.Telegram
import me.rerere.hugeicons.stroke.Settings03
import me.rerere.hugeicons.stroke.Share04
import me.rerere.hugeicons.stroke.SmartPhone01
import me.rerere.hugeicons.stroke.Sun01
import me.rerere.hugeicons.stroke.WavingHand01
import me.rerere.vexiahub.R
import me.rerere.vexiahub.Screen
import me.rerere.vexiahub.data.datastore.isNotConfigured
import me.rerere.vexiahub.data.files.FilesManager
import me.rerere.vexiahub.ui.components.nav.BackButton
import me.rerere.vexiahub.ui.components.ui.Select
import me.rerere.vexiahub.ui.components.ui.icons.DiscordIcon
import me.rerere.vexiahub.ui.components.ui.icons.TencentQQIcon
import me.rerere.vexiahub.ui.context.LocalNavController
import me.rerere.vexiahub.ui.context.Navigator
import me.rerere.vexiahub.ui.hooks.rememberColorMode
import me.rerere.vexiahub.ui.theme.ColorMode
import me.rerere.vexiahub.ui.theme.CoreAvatar
import me.rerere.vexiahub.ui.theme.CoreBadge
import me.rerere.vexiahub.ui.theme.CoreCard
import me.rerere.vexiahub.ui.theme.CoreDivider
import me.rerere.vexiahub.ui.theme.CoreRow
import me.rerere.vexiahub.ui.theme.CoreSectionLabel
import me.rerere.vexiahub.ui.theme.CoreTokens
import me.rerere.vexiahub.ui.theme.CustomColors
import me.rerere.vexiahub.ui.theme.OledDestructiveButton
import me.rerere.vexiahub.ui.theme.OledPillSelector
import me.rerere.vexiahub.ui.theme.OledRadioRow
import me.rerere.vexiahub.ui.theme.OledSliderRow
import me.rerere.vexiahub.ui.theme.OledSwitchRow
import me.rerere.vexiahub.utils.joinQQGroup
import me.rerere.vexiahub.utils.openUrl
import me.rerere.vexiahub.utils.plus
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun SettingPage(vm: SettingVM = koinViewModel()) {
    val navController = LocalNavController.current
    val toastContext = LocalContext.current
    val settings by vm.settings.collectAsStateWithLifecycle()
    val filesManager: FilesManager = koinInject()
    val agentRuntimeHomeItem = AgentRuntimeSettingsRoute.settingsHomeItem
    val quickCaptureHomeItem = QuickCaptureSettingsRoute.settingsHomeItem

    if (settings.launchCount > 100 && (settings.launchCount - settings.sponsorAlertDismissedAt) >= 50) {
        AlertDialog(
            onDismissRequest = {
                vm.updateSettings(settings.copy(sponsorAlertDismissedAt = settings.launchCount))
            },
            icon = { Icon(HugeIcons.WavingHand01, null) },
            title = { Text(stringResource(R.string.setting_page_sponsor_alert_title)) },
            text = { Text(stringResource(R.string.setting_page_sponsor_alert_desc)) },
            confirmButton = {
                Button(onClick = {
                    vm.updateSettings(settings.copy(sponsorAlertDismissedAt = settings.launchCount))
                    navController.navigate(Screen.SettingDonate)
                }) {
                    Text(stringResource(R.string.setting_page_sponsor_alert_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    vm.updateSettings(settings.copy(sponsorAlertDismissedAt = settings.launchCount))
                }) {
                    Text(stringResource(R.string.setting_page_sponsor_alert_dismiss))
                }
            },
        )
    }

    var confirmClearChatFiles by remember { mutableStateOf(false) }
    var colorMode by rememberColorMode()

    if (confirmClearChatFiles) {
        AlertDialog(
            onDismissRequest = { confirmClearChatFiles = false },
            title = { Text("Clear chat files") },
            text = { Text("Delete cached chat attachment files? Conversations themselves are kept.") },
            confirmButton = {
                TextButton(onClick = {
                    filesManager.deleteChatFiles(filesManager.listImageFiles().map { Uri.fromFile(it) })
                    confirmClearChatFiles = false
                    Toast.makeText(toastContext, "Chat files cleared", Toast.LENGTH_SHORT).show()
                }) {
                    Text("Clear", color = CoreTokens.Error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearChatFiles = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.settings),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp,
                        ),
                    )
                },
                navigationIcon = { BackButton() },
                actions = {
                    if (settings.developerMode) {
                        IconButton(onClick = { navController.navigate(Screen.Developer) }) {
                            Icon(HugeIcons.Developer, "Developer")
                        }
                    } else {
                        Spacer(modifier = Modifier.width(20.dp))
                    }
                },
                colors = CustomColors.topBarColors
            )
        },
        containerColor = CoreTokens.Canvas
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = innerPadding + PaddingValues(
                horizontal = CoreTokens.GutterLg,
                vertical = CoreTokens.GutterMd
            ),
            verticalArrangement = Arrangement.spacedBy(CoreTokens.GutterXl),
        ) {
            if (settings.isNotConfigured()) {
                item { ProviderConfigWarningCard(navController) }
            }

            item("coreIdentity") {
                val nickname = settings.displaySetting.userNickname.ifBlank { "Vexia Agent" }
                val initials = nickname.split(Regex("\\s+")).mapNotNull { it.firstOrNull() }.take(2)
                    .joinToString("").uppercase().ifBlank { "VX" }
                val assistantName = settings.assistants.find { it.id == settings.assistantId }?.name
                    ?.takeIf { it.isNotBlank() } ?: "Vexia"
                val models = settings.providers
                    .filter { it.enabled }
                    .flatMap { provider ->
                        provider.models
                            .filter { model -> model.type == ModelType.CHAT }
                            .map { model -> model to provider.name }
                    }
                val activeModel = models.firstOrNull { it.first.id == settings.chatModelId }

                Column(verticalArrangement = Arrangement.spacedBy(CoreTokens.GutterMd)) {
                    CoreCard {
                        Column(
                            modifier = Modifier.padding(CoreTokens.GutterLg),
                            verticalArrangement = Arrangement.spacedBy(CoreTokens.GutterLg),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(CoreTokens.GutterMd),
                            ) {
                                CoreAvatar(initials = initials)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = nickname,
                                        color = CoreTokens.Ink,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = assistantName,
                                        color = CoreTokens.Muted,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                    )
                                }
                                CoreBadge(text = "CORE", accent = true)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(CoreTokens.GutterSm),
                            ) {
                                CoreStatTile(
                                    label = "MODEL",
                                    value = activeModel?.first?.displayName?.take(18)
                                        ?.ifBlank { "Not set" } ?: "Not set",
                                    modifier = Modifier.weight(1f),
                                )
                                CoreStatTile(
                                    label = "PROVIDERS",
                                    value = "${settings.providers.count { it.enabled }} active",
                                    modifier = Modifier.weight(1f),
                                )
                                CoreStatTile(
                                    label = "TOOLS",
                                    value = if (settings.enableWebSearch) "Online" else "Local",
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }

            item("defaultModel") {
                val modelChoices = settings.providers
                    .filter { it.enabled }
                    .flatMap { provider ->
                        provider.models
                            .filter { model -> model.type == ModelType.CHAT }
                            .map { model -> model to provider.name }
                    }.take(4)
                Column(verticalArrangement = Arrangement.spacedBy(CoreTokens.GutterSm)) {
                    CoreSectionLabel("DEFAULT MODEL")
                    CoreCard {
                        if (modelChoices.isEmpty()) {
                            OledRadioRow(
                                title = "Configure a model",
                                description = "Add a provider and model to start chatting",
                                selected = false,
                                onClick = { navController.navigate(Screen.SettingModels) },
                            )
                        } else {
                            modelChoices.forEachIndexed { index, (model, providerName) ->
                                if (index > 0) CoreDivider()
                                OledRadioRow(
                                    title = model.displayName.ifBlank { model.modelId },
                                    description = providerName,
                                    selected = model.id == settings.chatModelId,
                                    onClick = { vm.updateSettings(settings.copy(chatModelId = model.id)) },
                                )
                            }
                        }
                    }
                }
            }

            item("agentControls") {
                Column(verticalArrangement = Arrangement.spacedBy(CoreTokens.GutterSm)) {
                    CoreSectionLabel("AGENT CONTROLS")
                    CoreCard {
                        OledSliderRow(
                            label = "Parallel Read-Only Tools",
                            value = settings.maxParallelReadOnlyTools.toFloat(),
                            valueRange = 1f..8f,
                            onValueChange = {
                                vm.updateSettings(settings.copy(maxParallelReadOnlyTools = it.toInt()))
                            },
                            formatValue = { "%.0f".format(it) },
                        )
                        CoreDivider()
                        OledSwitchRow(
                            label = "Web Search",
                            checked = settings.enableWebSearch,
                            onCheckedChange = { vm.updateSettings(settings.copy(enableWebSearch = it)) },
                        )
                        CoreDivider()
                        OledSwitchRow(
                            label = "Parallel Read-Only Tools",
                            checked = settings.parallelReadOnlyToolsEnabled,
                            onCheckedChange = {
                                vm.updateSettings(settings.copy(parallelReadOnlyToolsEnabled = it))
                            },
                        )
                        CoreDivider()
                        OledSwitchRow(
                            label = "Managed Virtual Display",
                            checked = settings.managedVirtualDisplayEnabled,
                            onCheckedChange = {
                                vm.updateSettings(settings.copy(managedVirtualDisplayEnabled = it))
                            },
                        )
                        CoreDivider()
                        OledSwitchRow(
                            label = "Plugin Runtime",
                            checked = settings.pluginRuntimeEnabled,
                            onCheckedChange = {
                                vm.updateSettings(settings.copy(pluginRuntimeEnabled = it))
                            },
                        )
                        CoreDivider()
                        OledSwitchRow(
                            label = "Haptic Tap Feedback",
                            checked = settings.displaySetting.enableMessageGenerationHapticEffect,
                            onCheckedChange = {
                                vm.updateSettings(
                                    settings.copy(
                                        displaySetting = settings.displaySetting.copy(
                                            enableMessageGenerationHapticEffect = it
                                        )
                                    )
                                )
                            },
                        )
                    }
                }
            }

            item("interface") {
                Column(verticalArrangement = Arrangement.spacedBy(CoreTokens.GutterSm)) {
                    CoreSectionLabel("INTERFACE & DEVICE")
                    CoreCard {
                        Column(
                            modifier = Modifier.padding(CoreTokens.GutterLg),
                            verticalArrangement = Arrangement.spacedBy(CoreTokens.GutterMd),
                        ) {
                            Text(
                                text = stringResource(R.string.setting_page_color_mode),
                                color = CoreTokens.Ink,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            OledPillSelector(
                                options = listOf(
                                    stringResource(R.string.setting_page_color_mode_system),
                                    stringResource(R.string.setting_page_color_mode_dark),
                                    stringResource(R.string.setting_page_color_mode_light),
                                ),
                                selectedIndex = when (colorMode) {
                                    ColorMode.SYSTEM -> 0
                                    ColorMode.DARK -> 1
                                    ColorMode.LIGHT -> 2
                                },
                                onSelected = { selected ->
                                    colorMode = when (selected) {
                                        0 -> ColorMode.SYSTEM
                                        1 -> ColorMode.DARK
                                        else -> ColorMode.LIGHT
                                    }
                                    navController.navigate(Screen.Setting) {
                                        popUpTo(Screen.Setting) { inclusive = true }
                                    }
                                },
                            )
                        }
                        CoreDivider()
                        CoreRow(
                            title = stringResource(R.string.setting_page_preferences),
                            subtitle = stringResource(R.string.setting_page_preferences_desc),
                            icon = { Icon(HugeIcons.Settings03, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.SettingPreferences) },
                        )
                    }
                }
            }

            item("workspaceGeneral") {
                val selectedColorModeText = when (colorMode) {
                    ColorMode.SYSTEM -> stringResource(R.string.setting_page_color_mode_system)
                    ColorMode.LIGHT -> stringResource(R.string.setting_page_color_mode_light)
                    ColorMode.DARK -> stringResource(R.string.setting_page_color_mode_dark)
                }
                Column(verticalArrangement = Arrangement.spacedBy(CoreTokens.GutterSm)) {
                    CoreSectionLabel("WORKSPACE")
                    CoreCard {
                        CoreRow(
                            title = stringResource(R.string.setting_page_color_mode),
                            subtitle = selectedColorModeText,
                            icon = { Icon(HugeIcons.Sun01, null) },
                            trailing = {
                                Select(
                                    options = ColorMode.entries,
                                    selectedOption = colorMode,
                                    onOptionSelected = {
                                        colorMode = it
                                        navController.navigate(Screen.Setting) {
                                            popUpTo(Screen.Setting) { inclusive = true }
                                        }
                                    },
                                    optionToString = {
                                        when (it) {
                                            ColorMode.SYSTEM -> stringResource(R.string.setting_page_color_mode_system)
                                            ColorMode.LIGHT -> stringResource(R.string.setting_page_color_mode_light)
                                            ColorMode.DARK -> stringResource(R.string.setting_page_color_mode_dark)
                                        }
                                    },
                                    modifier = Modifier.width(132.dp)
                                )
                            },
                        )
                        CoreDivider()
                        CoreRow(
                            title = stringResource(R.string.setting_page_assistant),
                            subtitle = stringResource(R.string.setting_page_assistant_desc),
                            icon = { Icon(HugeIcons.LookTop, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.Assistant) },
                        )
                        CoreDivider()
                        CoreRow(
                            title = stringResource(R.string.setting_page_extensions),
                            subtitle = stringResource(R.string.setting_page_extensions_desc),
                            icon = { Icon(HugeIcons.Package, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.Extensions) },
                        )
                    }
                }
            }

            item("workspaceModels") {
                Column(verticalArrangement = Arrangement.spacedBy(CoreTokens.GutterSm)) {
                    CoreSectionLabel("MODELS & SERVICES")
                    CoreCard {
                        CoreRow(
                            title = stringResource(R.string.setting_page_default_model),
                            subtitle = stringResource(R.string.setting_page_default_model_desc),
                            icon = { Icon(HugeIcons.AiMagic, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.SettingModels) },
                        )
                        CoreDivider()
                        CoreRow(
                            title = stringResource(R.string.setting_page_providers),
                            subtitle = stringResource(R.string.setting_page_providers_desc),
                            icon = { Icon(HugeIcons.Brain02, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.SettingProvider) },
                        )
                        CoreDivider()
                        CoreRow(
                            title = stringResource(R.string.setting_page_search_service),
                            subtitle = stringResource(R.string.setting_page_search_service_desc),
                            icon = { Icon(HugeIcons.GlobalSearch, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.SettingSearch) },
                        )
                        CoreDivider()
                        CoreRow(
                            title = stringResource(R.string.setting_page_tts_service),
                            subtitle = stringResource(R.string.setting_page_tts_service_desc),
                            icon = { Icon(HugeIcons.Megaphone01, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.SettingSpeech) },
                        )
                        CoreDivider()
                        CoreRow(
                            title = stringResource(R.string.setting_page_mcp),
                            subtitle = stringResource(R.string.setting_page_mcp_desc),
                            icon = { Icon(HugeIcons.McpServer, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.SettingMcp) },
                        )
                    }
                }
            }

            item("workspaceAutomation") {
                Column(verticalArrangement = Arrangement.spacedBy(CoreTokens.GutterSm)) {
                    CoreSectionLabel("AUTOMATION & CHANNELS")
                    CoreCard {
                        CoreRow(
                            title = stringResource(R.string.setting_page_web_server),
                            subtitle = stringResource(R.string.setting_page_web_server_desc),
                            icon = { Icon(HugeIcons.ServerStack01, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.SettingWeb) },
                        )
                        CoreDivider()
                        CoreRow(
                            title = stringResource(R.string.setting_page_telegram),
                            subtitle = stringResource(R.string.setting_page_telegram_desc),
                            icon = { Icon(HugeIcons.Telegram, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.SettingTelegram) },
                        )
                        CoreDivider()
                        CoreRow(
                            title = stringResource(R.string.setting_page_workflows),
                            subtitle = stringResource(R.string.setting_page_workflows_desc),
                            icon = { Icon(HugeIcons.Connect, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.SettingWorkflows) },
                        )
                        CoreDivider()
                        CoreRow(
                            title = stringResource(R.string.setting_page_scheduled_jobs),
                            subtitle = stringResource(R.string.setting_page_scheduled_jobs_desc),
                            icon = { Icon(HugeIcons.Clock02, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.SettingScheduledJobs) },
                        )
                        CoreDivider()
                        CoreRow(
                            title = stringResource(R.string.setting_page_alarm),
                            subtitle = stringResource(R.string.setting_page_alarm_desc),
                            icon = { Icon(HugeIcons.Alert01, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.SettingAlarm) },
                        )
                        CoreDivider()
                        CoreRow(
                            title = stringResource(R.string.setting_page_browser),
                            subtitle = stringResource(R.string.setting_page_browser_desc),
                            icon = { Icon(HugeIcons.Earth, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.SettingBrowser) },
                        )
                        CoreDivider()
                        CoreRow(
                            title = stringResource(R.string.setting_page_termux),
                            subtitle = stringResource(R.string.setting_page_termux_desc),
                            icon = { Icon(HugeIcons.Console, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.SettingTermux) },
                        )
                    }
                }
            }

            item("workspaceDevice") {
                Column(verticalArrangement = Arrangement.spacedBy(CoreTokens.GutterSm)) {
                    CoreSectionLabel("DEVICE & DIAGNOSTICS")
                    CoreCard {
                        CoreRow(
                            title = stringResource(R.string.setting_page_doctor),
                            subtitle = stringResource(R.string.setting_page_doctor_desc),
                            icon = { Icon(HugeIcons.Wrench01, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.SettingDoctor) },
                        )
                        CoreDivider()
                        CoreRow(
                            title = stringResource(R.string.setting_page_tool_approvals),
                            subtitle = stringResource(R.string.setting_page_tool_approvals_desc),
                            icon = { Icon(HugeIcons.Tick01, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.SettingToolApprovals) },
                        )
                        CoreDivider()
                        CoreRow(
                            title = stringResource(R.string.setting_page_accessibility),
                            subtitle = stringResource(R.string.setting_page_accessibility_desc),
                            icon = { Icon(HugeIcons.SmartPhone01, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.SettingAccessibility) },
                        )
                        CoreDivider()
                        CoreRow(
                            title = stringResource(R.string.setting_page_notifications),
                            subtitle = stringResource(R.string.setting_page_notifications_desc),
                            icon = { Icon(HugeIcons.Alert01, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.SettingNotifications) },
                        )
                        CoreDivider()
                        CoreRow(
                            title = stringResource(R.string.setting_page_permissions),
                            subtitle = stringResource(R.string.setting_page_permissions_desc),
                            icon = { Icon(HugeIcons.Shield01, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.SettingPermissions) },
                        )
                        CoreDivider()
                        CoreRow(
                            title = stringResource(R.string.setting_page_system_assistant),
                            subtitle = stringResource(R.string.setting_page_system_assistant_desc),
                            icon = { Icon(HugeIcons.SmartPhone01, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.SettingSystemAssistant) },
                        )
                        CoreDivider()
                        CoreRow(
                            title = stringResource(agentRuntimeHomeItem.titleRes),
                            subtitle = stringResource(agentRuntimeHomeItem.summaryRes),
                            icon = { Icon(HugeIcons.Settings03, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(agentRuntimeHomeItem.destination) },
                        )
                        CoreDivider()
                        CoreRow(
                            title = stringResource(quickCaptureHomeItem.titleRes),
                            subtitle = stringResource(quickCaptureHomeItem.summaryRes),
                            icon = { Icon(HugeIcons.ImageUpload, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(quickCaptureHomeItem.destination) },
                        )
                        CoreDivider()
                        CoreRow(
                            title = stringResource(R.string.setting_page_emergency_stop),
                            subtitle = stringResource(R.string.setting_page_emergency_stop_desc),
                            icon = { Icon(HugeIcons.Alert01, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.SettingEmergencyStop) },
                        )
                        CoreDivider()
                        CoreRow(
                            title = stringResource(R.string.setting_page_capability_diagnostics),
                            subtitle = stringResource(R.string.setting_page_capability_diagnostics_desc),
                            icon = { Icon(HugeIcons.Shield01, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.SettingDiagnostics) },
                        )
                    }
                }
            }

            item("dataSettings") {
                val storageState by produceState(-1 to 0L) {
                    value = filesManager.countChatFiles()
                }
                Column(verticalArrangement = Arrangement.spacedBy(CoreTokens.GutterSm)) {
                    CoreSectionLabel("DATA")
                    CoreCard {
                        CoreRow(
                            title = stringResource(R.string.setting_page_data_backup),
                            subtitle = stringResource(R.string.setting_page_data_backup_desc),
                            icon = { Icon(HugeIcons.Database02, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.Backup) },
                        )
                        CoreDivider()
                        CoreRow(
                            title = stringResource(R.string.setting_page_chat_storage),
                            subtitle = if (storageState.first == -1) {
                                stringResource(R.string.calculating)
                            } else {
                                stringResource(
                                    R.string.setting_page_chat_storage_desc,
                                    storageState.first,
                                    storageState.second / 1024 / 1024.0
                                )
                            },
                            icon = { Icon(HugeIcons.ImageUpload, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.SettingFiles) },
                        )
                    }
                }
            }

            item("aboutSettings") {
                val context = LocalContext.current
                val shareText = stringResource(R.string.setting_page_share_text)
                val share = stringResource(R.string.setting_page_share)
                val noShareApp = stringResource(R.string.setting_page_no_share_app)
                Column(verticalArrangement = Arrangement.spacedBy(CoreTokens.GutterSm)) {
                    CoreSectionLabel("ABOUT")
                    CoreCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { navController.navigate(Screen.SettingAbout) }
                                .padding(start = CoreTokens.GutterLg, end = CoreTokens.GutterSm, top = CoreTokens.GutterMd, bottom = CoreTokens.GutterMd),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(CoreTokens.GutterMd),
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(CoreTokens.Pill, androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                                    .padding(6.dp)
                            ) {
                                Icon(HugeIcons.Clapping01, null, tint = CoreTokens.Ink)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.setting_page_about),
                                    color = CoreTokens.Ink,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text(
                                    text = stringResource(R.string.setting_page_about_desc),
                                    color = CoreTokens.Muted,
                                    fontSize = 12.sp,
                                )
                            }
                            var showQQGroupSheet by remember { mutableStateOf(false) }
                            IconButton(onClick = { showQQGroupSheet = true }) {
                                Icon(TencentQQIcon, "QQ", tint = CoreTokens.Muted)
                            }
                            if (showQQGroupSheet) {
                                QQGroupBottomSheet(onDismiss = { showQQGroupSheet = false })
                            }
                            IconButton(onClick = { context.openUrl("https://discord.gg/9weBqxe5c4") }) {
                                Icon(DiscordIcon, "Discord", tint = CoreTokens.Muted)
                            }
                        }
                        CoreDivider()
                        CoreRow(
                            title = stringResource(R.string.setting_page_documentation),
                            subtitle = stringResource(R.string.setting_page_documentation_desc),
                            icon = { Icon(HugeIcons.Book01, null) },
                            trailing = { CoreChevron() },
                            onClick = {
                                val docUrl = if (java.util.Locale.getDefault().language == "zh") {
                                    "https://docs.vexia-ai.com/zh/introduction"
                                } else {
                                    "https://docs.vexia-ai.com/introduction"
                                }
                                context.openUrl(docUrl)
                            },
                        )
                        CoreDivider()
                        CoreRow(
                            title = stringResource(R.string.setting_page_request_logs),
                            subtitle = stringResource(R.string.setting_page_request_logs_desc),
                            icon = { Icon(HugeIcons.Bookshelf01, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.Log) },
                        )
                        CoreDivider()
                        CoreRow(
                            title = stringResource(R.string.setting_page_donate),
                            subtitle = stringResource(R.string.setting_page_donate_desc),
                            icon = { Icon(HugeIcons.InLove, null) },
                            trailing = { CoreChevron() },
                            onClick = { navController.navigate(Screen.SettingDonate) },
                        )
                        CoreDivider()
                        CoreRow(
                            title = stringResource(R.string.setting_page_share),
                            subtitle = stringResource(R.string.setting_page_share_desc),
                            icon = { Icon(HugeIcons.Share04, null) },
                            trailing = { CoreChevron() },
                            onClick = {
                                val intent = Intent(Intent.ACTION_SEND)
                                intent.type = "text/plain"
                                intent.putExtra(Intent.EXTRA_TEXT, shareText)
                                try {
                                    context.startActivity(Intent.createChooser(intent, share))
                                } catch (e: ActivityNotFoundException) {
                                    Toast.makeText(context, noShareApp, Toast.LENGTH_SHORT).show()
                                }
                            },
                        )
                    }
                }
            }

            item("clearChatFiles") {
                OledDestructiveButton(
                    text = "Clear Chat Files",
                    onClick = { confirmClearChatFiles = true },
                )
            }
        }
    }
}

@Composable
private fun CoreStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(CoreTokens.Pill, androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
            .padding(horizontal = CoreTokens.GutterSm, vertical = CoreTokens.GutterSm),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            color = CoreTokens.Muted,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
        Text(
            text = value,
            color = CoreTokens.Ink,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
private fun CoreChevron() {
    Text(
        text = "›",
        color = CoreTokens.Muted,
        fontSize = 18.sp,
        modifier = Modifier.padding(end = 4.dp),
    )
}

@Composable
private fun ProviderConfigWarningCard(navController: Navigator) {
    CoreCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(CoreTokens.GutterSm),
            horizontalAlignment = Alignment.End
        ) {
            ListItem(
                headlineContent = {
                    Text(stringResource(R.string.setting_page_config_api_title))
                },
                supportingContent = {
                    Text(stringResource(R.string.setting_page_config_api_desc))
                },
                leadingContent = {
                    Icon(HugeIcons.Alert01, null, tint = CoreTokens.Error)
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
            TextButton(onClick = { navController.navigate(Screen.SettingProvider) }) {
                Text(stringResource(R.string.setting_page_config), color = CoreTokens.Accent)
            }
        }
    }
}

private data class QQGroup(
    val name: String,
    val key: String,
)

private val QQ_GROUPS = listOf(
    QQGroup("VexiaHub 一群", "4POE46u9e_zoy1TkNfWdCvueR9CKFJdk"),
    QQGroup("VexiaHub 二群", "Qsm0whzbPsm1UyNpR683ulLyMZ2Pqrw0"),
    QQGroup("VexiaHub 三群", "Qc9oP-9tXioZeQEvEvI2_owWtBAIx3lS"),
)

@Composable
private fun QQGroupBottomSheet(onDismiss: () -> Unit) {
    val context = LocalContext.current
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = CoreTokens.Card) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(CoreTokens.GutterLg),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            QQ_GROUPS.forEach { group ->
                ListItem(
                    headlineContent = { Text(group.name) },
                    leadingContent = {
                        Icon(
                            imageVector = TencentQQIcon,
                            contentDescription = null,
                            tint = CoreTokens.Muted
                        )
                    },
                    modifier = Modifier.clickable {
                        context.joinQQGroup(group.key)
                        onDismiss()
                    }
                )
            }
        }
    }
}
