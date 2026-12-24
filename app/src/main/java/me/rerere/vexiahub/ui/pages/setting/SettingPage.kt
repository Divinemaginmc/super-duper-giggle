package me.rerere.vexiahub.ui.pages.setting

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.rerere.ai.provider.ModelType
import me.rerere.hugeicons.HugeIcons
import me.rerere.hugeicons.stroke.AiMagic
import me.rerere.hugeicons.stroke.Alert01
import me.rerere.hugeicons.stroke.Tick01
import me.rerere.hugeicons.stroke.Book01
import me.rerere.hugeicons.stroke.Book03
import me.rerere.hugeicons.stroke.Bookshelf01
import me.rerere.hugeicons.stroke.Brain02
import me.rerere.hugeicons.stroke.Clapping01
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
import me.rerere.vexiahub.ui.theme.LocalDarkMode
import me.rerere.vexiahub.ui.theme.OledCard
import me.rerere.vexiahub.ui.theme.OledDestructiveButton
import me.rerere.vexiahub.ui.theme.OledIdentityBlock
import me.rerere.vexiahub.ui.theme.OledPillSelector
import me.rerere.vexiahub.ui.theme.OledRadioRow
import me.rerere.vexiahub.ui.theme.OledSectionLabel
import me.rerere.vexiahub.ui.theme.OledSliderRow
import me.rerere.vexiahub.ui.theme.OledSwitchRow
import me.rerere.vexiahub.ui.theme.OledTokens
import me.rerere.vexiahub.Screen
import me.rerere.vexiahub.data.datastore.isNotConfigured
import me.rerere.vexiahub.data.files.FilesManager
import me.rerere.vexiahub.ui.components.nav.BackButton
import me.rerere.vexiahub.ui.components.ui.CardGroup
import me.rerere.vexiahub.ui.components.ui.Select
import me.rerere.vexiahub.ui.components.ui.icons.DiscordIcon
import me.rerere.vexiahub.ui.components.ui.icons.TencentQQIcon
import me.rerere.vexiahub.ui.context.LocalNavController
import me.rerere.vexiahub.ui.context.Navigator
import me.rerere.vexiahub.ui.hooks.rememberColorMode
import me.rerere.vexiahub.ui.theme.ColorMode
import me.rerere.vexiahub.ui.theme.CustomColors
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
    val oledDark = LocalDarkMode.current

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
                    Text("Clear", color = OledTokens.Error)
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
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                    )
                },
                navigationIcon = {
                    BackButton()
                },
                actions = {
                    if (settings.developerMode) {
                        IconButton(onClick = { navController.navigate(Screen.Developer) }) {
                            Icon(HugeIcons.Developer, "Developer")
                        }
                    } else {
                        Spacer(modifier = Modifier.width(48.dp))
                    }
                },
                colors = CustomColors.topBarColors
            )
        },
        containerColor = CustomColors.topBarColors.containerColor
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = innerPadding + PaddingValues(
                horizontal = OledTokens.GutterLg,
                vertical = OledTokens.GutterXl
            ),
            verticalArrangement = Arrangement.spacedBy(OledTokens.GutterXl),
        ) {
            if (settings.isNotConfigured()) {
                item {
                    ProviderConfigWarningCard(navController)
                }
            }

            if (oledDark) {
                item("coreAgentHero") {
                    val nickname = settings.displaySetting.userNickname.ifBlank { "Vexia Agent" }
                    val initials = nickname.split(Regex("\\s+")).mapNotNull { it.firstOrNull() }.take(2)
                        .joinToString("").uppercase().ifBlank { "VX" }
                    val assistantName = settings.assistants.find { it.id == settings.assistantId }?.name
                        ?.takeIf { it.isNotBlank() } ?: "Vexia"
                    val modelChoices = settings.providers
                        .filter { it.enabled }
                        .flatMap { provider ->
                            provider.models
                                .filter { model -> model.type == ModelType.CHAT }
                                .map { model -> model to provider.name }
                        }
                        .take(3)

                    Column(verticalArrangement = Arrangement.spacedBy(OledTokens.GutterXl)) {
                        OledIdentityBlock(
                            initials = initials,
                            title = nickname,
                            subtitle = assistantName,
                            badge = "Vexia",
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(OledTokens.GutterSm)) {
                            OledSectionLabel("Default Model")
                            OledCard {
                                Column {
                                    if (modelChoices.isEmpty()) {
                                        OledRadioRow(
                                            title = "Configure a model",
                                            description = "Add a provider and model to start chatting",
                                            selected = false,
                                            onClick = { navController.navigate(Screen.SettingModels) },
                                        )
                                    } else {
                                        modelChoices.forEachIndexed { index, (model, providerName) ->
                                            if (index > 0) {
                                                Spacer(
                                                    Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = OledTokens.GutterLg)
                                                        .height(1.dp)
                                                        .background(OledTokens.Outline)
                                                )
                                            }
                                            OledRadioRow(
                                                title = model.displayName.ifBlank { model.modelId },
                                                description = providerName,
                                                selected = model.id == settings.chatModelId,
                                                onClick = {
                                                    vm.updateSettings(settings.copy(chatModelId = model.id))
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(OledTokens.GutterSm)) {
                            OledSectionLabel("Inference Parameters")
                            OledCard {
                                OledSliderRow(
                                    label = "Parallel Read-Only Tools",
                                    value = settings.maxParallelReadOnlyTools.toFloat(),
                                    valueRange = 1f..8f,
                                    onValueChange = {
                                        vm.updateSettings(settings.copy(maxParallelReadOnlyTools = it.toInt()))
                                    },
                                    formatValue = { "%.0f".format(it) },
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(OledTokens.GutterSm)) {
                            OledSectionLabel("Active Agent Skills")
                            OledCard {
                                Column {
                                    OledSwitchRow(
                                        label = "Web Search",
                                        checked = settings.enableWebSearch,
                                        onCheckedChange = { vm.updateSettings(settings.copy(enableWebSearch = it)) },
                                    )
                                    OledSwitchRow(
                                        label = "Parallel Read-Only Tools",
                                        checked = settings.parallelReadOnlyToolsEnabled,
                                        onCheckedChange = {
                                            vm.updateSettings(settings.copy(parallelReadOnlyToolsEnabled = it))
                                        },
                                    )
                                    OledSwitchRow(
                                        label = "Managed Virtual Display",
                                        checked = settings.managedVirtualDisplayEnabled,
                                        onCheckedChange = {
                                            vm.updateSettings(settings.copy(managedVirtualDisplayEnabled = it))
                                        },
                                    )
                                    OledSwitchRow(
                                        label = "Plugin Runtime",
                                        checked = settings.pluginRuntimeEnabled,
                                        onCheckedChange = {
                                            vm.updateSettings(settings.copy(pluginRuntimeEnabled = it))
                                        },
                                    )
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

                        Column(verticalArrangement = Arrangement.spacedBy(OledTokens.GutterSm)) {
                            OledSectionLabel("Interface & Device")
                            OledCard {
                                Column(
                                    modifier = Modifier.padding(OledTokens.GutterLg),
                                    verticalArrangement = Arrangement.spacedBy(OledTokens.GutterMd),
                                ) {
                                    var colorMode by rememberColorMode()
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
                                            val mode = when (selected) {
                                                0 -> ColorMode.SYSTEM
                                                1 -> ColorMode.DARK
                                                else -> ColorMode.LIGHT
                                            }
                                            colorMode = mode
                                            navController.navigate(Screen.Setting) {
                                                popUpTo(Screen.Setting) { inclusive = true }
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item("generalSettings") {
                var colorMode by rememberColorMode()
                val selectedColorModeText = when (colorMode) {
                    ColorMode.SYSTEM -> stringResource(R.string.setting_page_color_mode_system)
                    ColorMode.LIGHT -> stringResource(R.string.setting_page_color_mode_light)
                    ColorMode.DARK -> stringResource(R.string.setting_page_color_mode_dark)
                }
                CardGroup(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    title = { Text(stringResource(R.string.setting_page_general_settings)) },
                ) {
                    item(
                        leadingContent = { Icon(HugeIcons.Sun01, null) },
                        trailingContent = {
                            Select(
                                options = ColorMode.entries,
                                selectedOption = colorMode,
                                onOptionSelected = {
                                    colorMode = it
                                    navController.navigate(Screen.Setting) {
                                        popUpTo(Screen.Setting) {
                                            inclusive = true
                                        }
                                    }
                                },
                                optionToString = {
                                    when (it) {
                                        ColorMode.SYSTEM -> stringResource(R.string.setting_page_color_mode_system)
                                        ColorMode.LIGHT -> stringResource(R.string.setting_page_color_mode_light)
                                        ColorMode.DARK -> stringResource(R.string.setting_page_color_mode_dark)
                                    }
                                },
                                modifier = Modifier.width(150.dp)
                            )
                        },
                        headlineContent = { Text(stringResource(R.string.setting_page_color_mode)) },
                        supportingContent = { Text(selectedColorModeText) },
                    )
                    item(
                        onClick = { navController.navigate(Screen.SettingPreferences) },
                        leadingContent = { Icon(HugeIcons.Settings03, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_preferences_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_preferences)) },
                    )
                    item(
                        onClick = { navController.navigate(Screen.Assistant) },
                        leadingContent = { Icon(HugeIcons.LookTop, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_assistant_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_assistant)) },
                    )
                    item(
                        onClick = { navController.navigate(Screen.Extensions) },
                        leadingContent = { Icon(HugeIcons.Package, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_extensions_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_extensions)) },
                    )
                }
            }

            item("modelServices") {
                CardGroup(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    title = { Text(stringResource(R.string.setting_page_model_and_services)) },
                ) {
                    item(
                        onClick = { navController.navigate(Screen.SettingModels) },
                        leadingContent = { Icon(HugeIcons.AiMagic, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_default_model_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_default_model)) },
                    )
                    item(
                        onClick = { navController.navigate(Screen.SettingProvider) },
                        leadingContent = { Icon(HugeIcons.Brain02, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_providers_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_providers)) },
                    )
                    item(
                        onClick = { navController.navigate(Screen.SettingSearch) },
                        leadingContent = { Icon(HugeIcons.GlobalSearch, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_search_service_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_search_service)) },
                    )
                    item(
                        onClick = { navController.navigate(Screen.SettingSpeech) },
                        leadingContent = { Icon(HugeIcons.Megaphone01, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_tts_service_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_tts_service)) },
                    )
                    item(
                        onClick = { navController.navigate(Screen.SettingMcp) },
                        leadingContent = { Icon(HugeIcons.McpServer, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_mcp_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_mcp)) },
                    )
                    item(
                        onClick = { navController.navigate(Screen.SettingWeb) },
                        leadingContent = { Icon(HugeIcons.ServerStack01, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_web_server_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_web_server)) },
                    )
                    item(
                        onClick = { navController.navigate(Screen.SettingTelegram) },
                        leadingContent = { Icon(HugeIcons.Telegram, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_telegram_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_telegram)) },
                    )
                    item(
                        onClick = { navController.navigate(Screen.SettingWorkflows) },
                        leadingContent = { Icon(HugeIcons.Connect, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_workflows_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_workflows)) },
                    )
                    item(
                        onClick = { navController.navigate(Screen.SettingScheduledJobs) },
                        leadingContent = { Icon(HugeIcons.Clock02, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_scheduled_jobs_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_scheduled_jobs)) },
                    )
                    item(
                        onClick = { navController.navigate(Screen.SettingAlarm) },
                        leadingContent = { Icon(HugeIcons.Alert01, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_alarm_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_alarm)) },
                    )
                    item(
                        onClick = { navController.navigate(Screen.SettingBrowser) },
                        leadingContent = { Icon(HugeIcons.Earth, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_browser_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_browser)) },
                    )
                    item(
                        onClick = { navController.navigate(Screen.SettingTermux) },
                        leadingContent = { Icon(HugeIcons.Console, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_termux_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_termux)) },
                    )
                    item(
                        onClick = { navController.navigate(Screen.SettingDoctor) },
                        leadingContent = { Icon(HugeIcons.Wrench01, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_doctor_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_doctor)) },
                    )
                    item(
                        onClick = { navController.navigate(Screen.SettingToolApprovals) },
                        leadingContent = { Icon(HugeIcons.Tick01, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_tool_approvals_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_tool_approvals)) },
                    )
                    item(
                        onClick = { navController.navigate(Screen.SettingAccessibility) },
                        leadingContent = { Icon(HugeIcons.SmartPhone01, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_accessibility_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_accessibility)) },
                    )
                    item(
                        onClick = { navController.navigate(Screen.SettingNotifications) },
                        leadingContent = { Icon(HugeIcons.Alert01, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_notifications_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_notifications)) },
                    )
                    item(
                        onClick = { navController.navigate(Screen.SettingPermissions) },
                        leadingContent = { Icon(HugeIcons.Shield01, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_permissions_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_permissions)) },
                    )
                    item(
                        onClick = { navController.navigate(Screen.SettingSystemAssistant) },
                        leadingContent = { Icon(HugeIcons.SmartPhone01, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_system_assistant_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_system_assistant)) },
                    )
                    item(
                        onClick = { navController.navigate(agentRuntimeHomeItem.destination) },
                        leadingContent = { Icon(HugeIcons.Settings03, null) },
                        supportingContent = { Text(stringResource(agentRuntimeHomeItem.summaryRes)) },
                        headlineContent = { Text(stringResource(agentRuntimeHomeItem.titleRes)) },
                    )
                    item(
                        onClick = { navController.navigate(quickCaptureHomeItem.destination) },
                        leadingContent = { Icon(HugeIcons.ImageUpload, null) },
                        supportingContent = { Text(stringResource(quickCaptureHomeItem.summaryRes)) },
                        headlineContent = { Text(stringResource(quickCaptureHomeItem.titleRes)) },
                    )
                    item(
                        onClick = { navController.navigate(Screen.SettingEmergencyStop) },
                        leadingContent = { Icon(HugeIcons.Alert01, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_emergency_stop_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_emergency_stop)) },
                    )
                    item(
                        onClick = { navController.navigate(Screen.SettingDiagnostics) },
                        leadingContent = { Icon(HugeIcons.Shield01, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_capability_diagnostics_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_capability_diagnostics)) },
                    )
                }
            }

            item("dataSettings") {
                val storageState by produceState(-1 to 0L) {
                    value = filesManager.countChatFiles()
                }
                CardGroup(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    title = { Text(stringResource(R.string.setting_page_data_settings)) },
                ) {
                    item(
                        onClick = { navController.navigate(Screen.Backup) },
                        leadingContent = { Icon(HugeIcons.Database02, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_data_backup_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_data_backup)) },
                    )
                    item(
                        onClick = { navController.navigate(Screen.SettingFiles) },
                        leadingContent = { Icon(HugeIcons.ImageUpload, null) },
                        supportingContent = {
                            if (storageState.first == -1) {
                                Text(stringResource(R.string.calculating))
                            } else {
                                Text(
                                    stringResource(
                                        R.string.setting_page_chat_storage_desc,
                                        storageState.first,
                                        storageState.second / 1024 / 1024.0
                                    )
                                )
                            }
                        },
                        headlineContent = { Text(stringResource(R.string.setting_page_chat_storage)) },
                    )
                }
            }

            item("aboutSettings") {
                val context = LocalContext.current
                val shareText = stringResource(R.string.setting_page_share_text)
                val share = stringResource(R.string.setting_page_share)
                val noShareApp = stringResource(R.string.setting_page_no_share_app)
                CardGroup(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    title = { Text(stringResource(R.string.setting_page_about)) },
                ) {
                    item(
                        onClick = { navController.navigate(Screen.SettingAbout) },
                        leadingContent = { Icon(HugeIcons.Clapping01, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_about_desc)) },
                        trailingContent = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                var showQQGroupSheet by remember { mutableStateOf(false) }
                                IconButton(
                                    onClick = { showQQGroupSheet = true }
                                ) {
                                    Icon(
                                        imageVector = TencentQQIcon,
                                        contentDescription = "QQ",
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                if (showQQGroupSheet) {
                                    QQGroupBottomSheet(
                                        onDismiss = { showQQGroupSheet = false }
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        context.openUrl("https://discord.gg/9weBqxe5c4")
                                    }
                                ) {
                                    Icon(
                                        imageVector = DiscordIcon,
                                        contentDescription = "Discord",
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        },
                        headlineContent = { Text(stringResource(R.string.setting_page_about)) },
                    )
                    item(
                        onClick = {
                            val docUrl = if (java.util.Locale.getDefault().language == "zh") {
                                "https://docs.vexia-ai.com/zh/introduction"
                            } else {
                                "https://docs.vexia-ai.com/introduction"
                            }
                            context.openUrl(docUrl)
                        },
                        leadingContent = { Icon(HugeIcons.Book01, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_documentation_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_documentation)) },
                    )
                    item(
                        onClick = { navController.navigate(Screen.Log) },
                        leadingContent = { Icon(HugeIcons.Bookshelf01, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_request_logs_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_request_logs)) },
                    )
                    item(
                        onClick = { navController.navigate(Screen.SettingDonate) },
                        leadingContent = { Icon(HugeIcons.InLove, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_donate_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_donate)) },
                    )
                    item(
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
                        leadingContent = { Icon(HugeIcons.Share04, null) },
                        supportingContent = { Text(stringResource(R.string.setting_page_share_desc)) },
                        headlineContent = { Text(stringResource(R.string.setting_page_share)) },
                    )
                }
            }
            if (oledDark) {
                item("clearChatFiles") {
                    OledDestructiveButton(
                        text = "Clear Chat Files",
                        onClick = { confirmClearChatFiles = true },
                    )
                }
            }
        }
    }
}

@Composable
private fun ProviderConfigWarningCard(navController: Navigator) {
    Card(
        modifier = Modifier.padding(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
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
                    Icon(HugeIcons.Alert01, null)
                },
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent
                )
            )

            TextButton(
                onClick = {
                    navController.navigate(Screen.SettingProvider)
                }
            ) {
                Text(stringResource(R.string.setting_page_config))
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
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            QQ_GROUPS.forEach { group ->
                ListItem(
                    headlineContent = { Text(group.name) },
                    leadingContent = {
                        Icon(
                            imageVector = TencentQQIcon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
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
