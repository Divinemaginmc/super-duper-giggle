package me.rerere.vexiahub.di

import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import me.rerere.vexiahub.plugin.containsApprovedModelTool
import me.rerere.highlight.Highlighter
import me.rerere.vexiahub.AppScope
import me.rerere.vexiahub.data.ai.AgentSafetySettings
import me.rerere.vexiahub.data.ai.AILoggingManager
import me.rerere.vexiahub.data.ai.ToolExecutionGate
import me.rerere.vexiahub.data.ai.tools.LocalTools
import me.rerere.vexiahub.data.ai.tools.local.BiometricResultBuffer
import me.rerere.vexiahub.data.ai.tools.local.CameraResultBuffer
import me.rerere.vexiahub.data.event.AppEventBus
import me.rerere.vexiahub.data.ai.tools.local.InteractiveToolStreamer
import me.rerere.vexiahub.data.repository.ScheduledJobRepository
import me.rerere.vexiahub.data.repository.SshHostRepository
import me.rerere.vexiahub.data.repository.TelegramChatRepository
import me.rerere.vexiahub.data.notifications.NotificationListenerPreferences
import me.rerere.vexiahub.data.telegram.TelegramBotClient
import me.rerere.vexiahub.data.telegram.TelegramBotPreferences
import me.rerere.vexiahub.data.telegram.TelegramCredentialResolver
import me.rerere.vexiahub.service.ChatService
import me.rerere.vexiahub.service.CronJobScheduler
import me.rerere.vexiahub.utils.EmojiData
import me.rerere.vexiahub.utils.EmojiUtils
import me.rerere.vexiahub.utils.JsonInstant
import me.rerere.vexiahub.utils.SoundEffectPlayer
import me.rerere.vexiahub.utils.UpdateChecker
import me.rerere.vexiahub.web.WebServerManager
import me.rerere.tts.provider.TTSManager
import org.koin.dsl.module

val appModule = module {
    single<Json> { JsonInstant }
    single<me.rerere.vexiahub.diagnostics.agenttiming.AgentTimingClock> {
        me.rerere.vexiahub.diagnostics.agenttiming.AndroidAgentTimingClock
    }
    single {
        me.rerere.vexiahub.diagnostics.agenttiming.AgentTimingStore(clock = get())
    }
    single {
        Highlighter(get())
    }

    single {
        AppEventBus()
    }

    single { CameraResultBuffer() }
    single { BiometricResultBuffer() }
    // Phase 25 — NFC reader-mode + SAF directory-picker Activity bridges, and the SAF
    // tree-grant store backing the ExternalStorage tools.
    single { me.rerere.vexiahub.data.ai.tools.local.NfcResultBuffer() }
    single { me.rerere.vexiahub.data.ai.tools.local.SafPickerResultBuffer() }
    single { me.rerere.vexiahub.data.storage.StorageVolumeGrantStore(get()) }

    single { ScheduledJobRepository(get<me.rerere.vexiahub.data.db.AppDatabase>().scheduledJobDao()) }
    single { me.rerere.vexiahub.data.repository.ScheduledJobRunRepository(get<me.rerere.vexiahub.data.db.AppDatabase>().scheduledJobRunDao()) }
    single {
        me.rerere.vexiahub.service.DirectModeActionRunner(
            toolRuntime = get(),
            toolStartableResolver = get(),
            preflight = get(),
        )
    }
    single { CronJobScheduler(get(), get()) }
    single {
        me.rerere.vexiahub.automation.AutomationControlFacade(
            scheduledJobs = get(),
            scheduledJobRuns = get(),
            cronScheduler = get(),
            alarms = get(),
            alarmScheduler = get(),
        )
    }
    single { SshHostRepository(get<me.rerere.vexiahub.data.db.AppDatabase>().sshHostDao()) }
    single { TelegramChatRepository(get<me.rerere.vexiahub.data.db.AppDatabase>().telegramChatDao()) }
    single { TelegramBotPreferences(get()) }
    single { me.rerere.vexiahub.browser.BrowserPreferences(get()) }
    single { me.rerere.vexiahub.data.preferences.TermuxPreferences(get()) }
    single<me.rerere.vexiahub.data.ai.tools.local.TermuxSessionEmergencyController> {
        me.rerere.vexiahub.data.ai.tools.local.AndroidTermuxSessionEmergencyController(get())
    }
    single<me.rerere.vexiahub.data.phone.PhoneCallPreferences> {
        me.rerere.vexiahub.data.phone.DataStorePhoneCallPreferences(get())
    }
    single<me.rerere.vexiahub.data.phone.PhoneCallPlatform> {
        me.rerere.vexiahub.data.phone.AndroidPhoneCallPlatform(get())
    }
    single<me.rerere.vexiahub.data.phone.PhoneCallController> {
        me.rerere.vexiahub.data.phone.DefaultPhoneCallController(get(), get())
    }
    single<me.rerere.vexiahub.data.packageinstaller.ApkInstallController> {
        me.rerere.vexiahub.data.packageinstaller.AndroidApkInstallController(get())
    }
    // Pass 3: Telegram-bound screenshot streamer for headless browser mode. Bound to the
    // [BrowserScreenshotStreamer] interface so [BrowserController.streamScreenshotIfHeadless]
    // can resolve it lazily via Koin without taking a constructor dep — avoids a cycle
    // through TelegramBotClient → TelegramBotPreferences → ... → LocalTools → controller.
    single<me.rerere.vexiahub.browser.BrowserScreenshotStreamer> {
        me.rerere.vexiahub.data.telegram.TelegramBrowserScreenshotStreamer(get(), get(), get())
    }
    // Interactive-tool post-action screenshot streamer for headless mode (Telegram bot /
    // cron / sub-agent). Resolves lazily inside each interactive tool's execute lambda so
    // there's no DI cycle through LocalTools → ChatService → ... → TelegramBotClient.
    single<InteractiveToolStreamer> {
        me.rerere.vexiahub.data.telegram.TelegramInteractiveToolStreamer(get(), get(), get(), get())
    }
    single { me.rerere.vexiahub.data.preferences.ToolApprovalPreferences(get()) }
    single { TelegramCredentialResolver(get(), get()) }
    single { TelegramBotClient { runCatching { kotlinx.coroutines.runBlocking { get<TelegramCredentialResolver>().currentToken() } }.getOrDefault("") } }
    // Phase 24 — Telegram long-poll stall tracker. Shared singleton: TelegramBotService's
    // poll loop calls markUpdate() on every getUpdates; the in-service stall checker and
    // DoctorChecks read it. No cross-dependencies, so no DI-cycle risk.
    single { me.rerere.vexiahub.data.telegram.TelegramPollStallTracker() }
    single { NotificationListenerPreferences(get()) }

    // Phase 13: External Automation Intent API
    single { me.rerere.vexiahub.automation.ExternalAutomationConfig(get()) }
    single {
        me.rerere.vexiahub.automation.ExternalAutomationDispatcher(
            context = get(),
            config = get(),
            chatService = get(),
            conversationRepo = get(),
            settingsStore = get(),
            appScope = get(),
            // Phase 24 — unified AgentRun ledger writer.
            agentRunRepo = get(),
        )
    }

    // Phase 14: Reliability bundle
    single { me.rerere.vexiahub.reliability.GitHubReleaseChecker(get()) }
    single { me.rerere.vexiahub.reliability.BugReportBuilder(get()) }

    // Phase 11: Sub-agents
    single { me.rerere.vexiahub.subagent.SubAgentRegistry() }
    single { me.rerere.vexiahub.subagent.SubAgentExecutionProfileRegistry() }
    single {
        me.rerere.vexiahub.subagent.SubAgentEngine(
            registry = get(),
            executionProfileRegistry = get(),
            // chatService is resolved lazily inside SubAgentEngine to break the
            // ChatService→LocalTools→SubAgentEngine→ChatService cycle. See SubAgentEngine kdoc.
            conversationRepo = get(),
            settingsStore = get(),
            appScope = get(),
            // Phase 24 — unified AgentRun ledger writer. No DI cycle: AgentRunRepository
            // depends only on its DAO.
            agentRunRepo = get(),
        )
    }

    // Phase 16: Skill URL-import
    single {
        me.rerere.vexiahub.skills.SkillUrlImporter(
            skillManager = get<me.rerere.vexiahub.data.files.SkillManager>(),
        )
    }

    // Phase 19B: Skill isolation tester. Eager construction is safe here — ChatService
    // doesn't reach back into SkillTestRunner anywhere, so no DI cycle.
    single {
        me.rerere.vexiahub.skills.SkillTestRunner(
            chatService = get(),
            skillManager = get(),
            conversationRepo = get(),
            settingsStore = get(),
            filesManager = get(),
        )
    }

    // Phase 18: JS skills (run_js + secrets store)
    single { me.rerere.vexiahub.skills.js.JsSkillRunner(get()) }
    single { me.rerere.vexiahub.skills.js.SkillSecretsStore(get()) }

    // Phase 12: Workflows
    single {
        val safetySettings = get<AgentSafetySettings>()
        me.rerere.vexiahub.workflow.execution.WorkflowEmergencyController(
            persistedEmergencyStop = safetySettings::isEmergencyStop,
        )
    }
    single<me.rerere.vexiahub.research.ResearchChildGateway> {
        me.rerere.vexiahub.research.SubAgentResearchChildGateway(get(), get())
    }
    single<me.rerere.vexiahub.research.ResearchCompletionNotifier> {
        me.rerere.vexiahub.research.ChatResearchCompletionNotifier()
    }
    single {
        me.rerere.vexiahub.research.ResearchCoordinator(
            childGateway = get(),
            scope = get<AppScope>(),
            completionNotifier = get(),
        )
    }
    single<me.rerere.vexiahub.setup.SetupConfigurationStore> {
        me.rerere.vexiahub.setup.SettingsStoreSetupConfigurationStore(get())
    }
    single<me.rerere.vexiahub.setup.SetupResourceCatalog> {
        me.rerere.vexiahub.setup.RepositorySetupResourceCatalog(
            workspaceRepository = get(),
            skillManager = get(),
        )
    }
    single<me.rerere.vexiahub.setup.SetupTransactionBackend> {
        me.rerere.vexiahub.setup.SettingsSetupTransactionBackend(
            configurationStore = get(),
            resources = get(),
        )
    }
    single<me.rerere.vexiahub.setup.SetupAuditLedger> {
        me.rerere.vexiahub.setup.AgentRunSetupAuditLedger(get())
    }
    single {
        me.rerere.vexiahub.setup.SetupTransactionCoordinator(
            backend = get(),
            auditLedger = get(),
        )
    }
    single {
        me.rerere.vexiahub.workflow.repository.WorkflowRepository(
            workflowDao = get<me.rerere.vexiahub.data.db.AppDatabase>().workflowDao(),
            workflowRunDao = get<me.rerere.vexiahub.data.db.AppDatabase>().workflowRunDao(),
        )
    }
    single { me.rerere.vexiahub.workflow.condition.ContextProvider(get()) }
    single {
        me.rerere.vexiahub.workflow.execution.WorkflowActionRunner(
            toolRuntime = get(),
            toolStartableResolver = get(),
            preflight = get(),
        )
    }
    single {
        me.rerere.vexiahub.workflow.execution.WorkflowEngine(
            repository = get(),
            settingsStore = get(),
            contextProvider = get(),
            actionRunner = get(),
            emergencyController = get(),
        ).also { engine ->
            // Bridge for the repo to notify the engine on delete so the engine's per-workflow
            // lock map doesn't leak. Lazy because both singletons have to exist first.
            get<me.rerere.vexiahub.workflow.repository.WorkflowRepository>().bindEngine(engine)
        }
    }
    single {
        me.rerere.vexiahub.workflow.trigger.TriggerRegistry(
            context = get(),
            appScope = get(),
            workflowRepository = get(),
        )
    }

    single { me.rerere.vexiahub.data.keyboard.KeyboardApiClient(get()) }

    single { me.rerere.vexiahub.assistant.SystemAssistantRoleController(get()) }
    single { me.rerere.vexiahub.security.SecondUserSecretVault(get()) }
    single { me.rerere.vexiahub.security.RuntimeSecretRedactor() }
    single {
        me.rerere.vexiahub.security.SecretPlaintextSessionManager(
            context = get(),
            settingsStore = get(),
            vault = get(),
            safetySettings = get(),
            redactor = get(),
            appScope = get(),
        )
    }
    single { me.rerere.vexiahub.security.SecretEgressGuard(get()) }
    single {
        me.rerere.vexiahub.security.EphemeralToolResultStore(
            egressGuard = get<me.rerere.vexiahub.security.SecretEgressGuard>(),
        ).also { store ->
            get<me.rerere.vexiahub.security.SecretPlaintextSessionManager>()
                .addCloseListener(store::clear)
        }
    }
    single {
        me.rerere.vexiahub.owner.OwnerLocalServiceSupervisor(
            dao = get<me.rerere.vexiahub.data.db.AppDatabase>().hostLocalServiceDao(),
            manager = get(),
            safety = get(),
            httpClient = get(),
            scope = get(),
            specStore = get(),
            termux = get(),
        )
    }
    single { me.rerere.vexiahub.security.SecondUserLegacySecretMigration(get(), get(), get()) }
    single { me.rerere.vexiahub.security.StrongBiometricAuthenticator(get(), get()) }
    single { me.rerere.vexiahub.owner.OwnerServiceSpecStore(get()) }
    single {
        me.rerere.vexiahub.owner.OwnerTermuxServiceLauncher(
            context = get(),
            factory = get(),
            coordinator = get(),
        )
    }
    single {
        me.rerere.vexiahub.assistant.SecondUserAuthorityService(
            settingsStore = get(),
            conversations = me.rerere.vexiahub.assistant.SecondUserAuthorityConversationReader { id ->
                get<me.rerere.vexiahub.data.db.AppDatabase>().conversationDao()
                    .getAssistantIdByConversationId(id.toString())
                    ?.let { raw -> runCatching { kotlin.uuid.Uuid.parse(raw) }.getOrNull() }
            },
            appScope = get(),
        )
    }
    single { me.rerere.vexiahub.assistant.AppStartDestinationResolver(get()) }
    single {
        val settingsStore = get<me.rerere.vexiahub.data.datastore.SettingsStore>()
        val conversationRepository = get<me.rerere.vexiahub.data.repository.ConversationRepository>()
        me.rerere.vexiahub.assistant.SecondUserTargetResolver(
            settingsReader = me.rerere.vexiahub.assistant.SecondUserTargetSettingsReader {
                settingsStore.settingsFlow.first { settings -> !settings.init }
            },
            conversationReader = me.rerere.vexiahub.assistant.SecondUserTargetConversationReader { conversationId ->
                conversationRepository.getAssistantIdOfConversation(conversationId)
            },
            conversationTitleReader = me.rerere.vexiahub.assistant.SecondUserTargetConversationTitleReader {
                    conversationId ->
                conversationRepository.getConversationById(conversationId)?.title
            },
            authorityService = get(),
        )
    }
    single {
        val settingsStore = get<me.rerere.vexiahub.data.datastore.SettingsStore>()
        me.rerere.vexiahub.quickcapture.QuickCaptureTargetResolver(
            settingsReader = me.rerere.vexiahub.quickcapture.QuickCaptureSettingsReader {
                settingsStore.settingsFlow.first { settings -> !settings.init }
            },
            secondUserResolver = get(),
        )
    }
    single<me.rerere.vexiahub.quickcapture.QuickCaptureAccessState> {
        me.rerere.vexiahub.quickcapture.AndroidQuickCaptureAccessState(get())
    }
    single<me.rerere.vexiahub.quickcapture.QuickCaptureNavigator> {
        me.rerere.vexiahub.quickcapture.AndroidQuickCaptureNavigator(get())
    }
    single { me.rerere.vexiahub.quickcapture.ScreenCaptureManager() }
    single {
        val database = get<me.rerere.vexiahub.data.db.AppDatabase>()
        me.rerere.vexiahub.quickcapture.QuickCaptureFileCleaner(
            filesManager = get(),
            conversationDao = database.conversationDao(),
            messageNodeDao = database.messageNodeDao(),
            pendingCommandDao = database.pendingChatCommandDao(),
        )
    }
    single {
        me.rerere.vexiahub.quickcapture.QuickCaptureCoordinator(
            context = get(),
            settingsStore = get(),
            targetResolver = get(),
            captureManager = get(),
            filesManager = get(),
            chatService = get(),
            safetySettings = get(),
            accessState = get(),
            navigator = get(),
            parentScope = get(),
        )
    }
    single<me.rerere.vexiahub.assistant.SystemAssistantChatBackend> {
        me.rerere.vexiahub.assistant.ChatServiceSystemAssistantBackend(get())
    }
    single<me.rerere.vexiahub.assistant.SystemAssistantAccessState> {
        me.rerere.vexiahub.assistant.AndroidSystemAssistantAccessState(get())
    }
    single<me.rerere.vexiahub.assistant.SystemAssistantEmergencyStopState> {
        me.rerere.vexiahub.assistant.AndroidSystemAssistantEmergencyStopState(get())
    }
    single<me.rerere.vexiahub.assistant.SecondUserPresentationSource> {
        me.rerere.vexiahub.assistant.DefaultSecondUserPresentationSource(
            chatService = get(),
            executionRepository = get(),
            approvalDao = get(),
            subAgentRegistry = get(),
            safetySettings = get(),
            probeScheduler = get(),
        )
    }
    single<me.rerere.vexiahub.assistant.SystemAssistantSessionControllerFactory> {
        me.rerere.vexiahub.assistant.DefaultSystemAssistantSessionControllerFactory(
            targetResolver = get(),
            chatBackend = get(),
            accessState = get(),
            emergencyStopState = get(),
            parentScope = get<AppScope>(),
            presentationSource = get(),
        )
    }
    single {
        me.rerere.vexiahub.assistant.AndroidSystemAssistantSessionAdapter(
            context = get(),
            controllerFactory = get(),
        )
    }

    single { me.rerere.vexiahub.privilege.ShizukuBridgeManager(get()) }
    single<me.rerere.vexiahub.privilege.PrivilegedPackageMetadataReader> {
        me.rerere.vexiahub.privilege.AndroidPrivilegedPackageMetadataReader(get())
    }
    single<me.rerere.vexiahub.privilege.PrivilegedRuntimeStatusProvider> {
        me.rerere.vexiahub.privilege.AndroidPrivilegedRuntimeStatusProvider(
            context = get(),
            bridge = get<me.rerere.vexiahub.privilege.ShizukuBridgeManager>(),
            workspaceProcessManager = get(),
        )
    }
    single {
        val safetySettings = get<AgentSafetySettings>()
        me.rerere.vexiahub.privilege.StructuredPrivilegedCommandExecutor(
            bridge = get<me.rerere.vexiahub.privilege.ShizukuBridgeManager>(),
            scope = get<AppScope>(),
            packageMetadataReader = get(),
            runtimeStatusProvider = get(),
            protectedPackages = me.rerere.vexiahub.privilege.defaultStructuredProtectedPackages(get()),
            criticalSystemPackages =
                me.rerere.vexiahub.privilege.defaultStructuredCriticalSystemPackages(get()),
            isEmergencyStopActive = safetySettings::isEmergencyStop,
        )
    }
    single {
        me.rerere.vexiahub.diagnostics.RuntimeDiagnosticsProvider(
            context = get(),
            settingsStore = get(),
            conversationRepository = get(),
            safetySettings = get(),
            shizukuBridgeManager = get(),
            workspaceProcessManager = get(),
            keyboardApiClient = get(),
            contextDiagnosticsStore = get(),
            displayAutomationRuntime = get(),
            managedExecutionCoordinator = get(),
            pluginRegistryStore = get(),
            toolSecurityDescriptorResolver = get(),
            toolExecutionPolicyResolver = get(),
            executionConsistencyDoctor = get(),
            toolCatalogDiagnostics = get(),
            reverseGeocodeRuntimeDiagnostics = get(),
        )
    }
    single {
        me.rerere.vexiahub.data.ai.tools.local.AndroidGnssObservationSource(get())
    }
    single<me.rerere.vexiahub.data.ai.tools.local.AndroidGeocoderClient> {
        me.rerere.vexiahub.data.ai.tools.local.PlatformAndroidGeocoderClient(get())
    }
    single { me.rerere.vexiahub.data.ai.tools.local.ReverseGeocodeCache() }
    single { me.rerere.vexiahub.data.ai.tools.local.ReverseGeocodeDiagnosticsStore() }
    single {
        me.rerere.vexiahub.data.ai.tools.local.ReverseGeocodeHttpClient(
            baseClient = get(),
        )
    }
    single {
        me.rerere.vexiahub.data.ai.tools.local.ReverseGeocodeRuntimeDiagnosticsSource(
            androidClient = get(),
            cache = get(),
            diagnostics = get(),
        )
    }
    single<me.rerere.vexiahub.data.ai.tools.local.ReverseGeocodeCoordinator> {
        me.rerere.vexiahub.data.ai.tools.local.ReverseGeocodeCoordinatorImpl(
            androidBackend = me.rerere.vexiahub.data.ai.tools.local.AndroidReverseGeocoder(get()),
            cache = get(),
            diagnostics = get(),
            settingsStore = get(),
            vault = get(),
            http = get(),
        )
    }
    single {
        me.rerere.vexiahub.data.ai.tools.local.ReverseGeocodeProviderTestGateway(get())
    }
    single {
        me.rerere.vexiahub.data.ai.tools.local.ReverseGeocodeToolProvider(get())
    }

    single {
        LocalTools(
            context = get(),
            eventBus = get(),
            cameraResultBuffer = get(),
            biometricResultBuffer = get(),
            scheduledJobRepository = get(),
            scheduledJobRunRepository = get(),
            cronJobScheduler = get(),
            settingsStore = get(),
            sshHostRepository = get(),
            telegramBotPreferences = get(),
            telegramBotClient = get(),
            notificationListenerPreferences = get(),
            mcpManager = get(),
            externalAutomationConfig = get(),
            gitHubReleaseChecker = get(),
            bugReportBuilder = get(),
            subAgentEngine = get(),
            subAgentRegistry = get(),
            researchCoordinator = get(),
            conversationRepo = get(),
            workflowRepository = get(),
            workflowEngine = get(),
            skillUrlImporter = get(),
            skillManager = get(),
            jsSkillRunner = get(),
            skillSecretsStore = get(),
            browserPreferences = get(),
            termuxPreferences = get(),
            interactiveToolStreamer = get(),
            nfcResultBuffer = get(),
            safPickerResultBuffer = get(),
            storageVolumeGrantStore = get(),
            okHttpClient = get(),
            keyboardApiClient = get(),
            shizukuBridgeManager = get(),
            phoneCallController = get(),
            apkInstallController = get(),
            managedExecutionCoordinator = get(),
            displayAutomationRuntime = get(),
            capabilityGrantRepository = get(),
            workspaceRepository = get(),
            workspaceProcessManager = get(),
            termuxSessionEmergencyController = get(),
            executionTokenProvider = get(),
            cancellationCoordinator = get(),
            petDiaryToolProvider = get(),
            dreamIntrospectionToolProvider = get(),
            persistentTtsLibrary = get(),
            ttsLibraryToolProvider = get(),
            reverseGeocodeToolProvider = get(),
        )
    }

    single {
        UpdateChecker(get())
    }

    single {
        AppScope()
    }

    single<EmojiData> {
        EmojiUtils.loadEmoji(get())
    }

    single {
        TTSManager(get())
    }

    single {
        me.rerere.vexiahub.tts.PersistentTtsLibrary(
            context = get(),
            settingsStore = get(),
            ttsManager = get(),
            appScope = get(),
            secretVault = get(),
        )
    }
    single { me.rerere.vexiahub.tts.TtsLibraryToolProvider(get()) }

    single {
        SoundEffectPlayer(get())
    }

    single {
        AILoggingManager(get(), get())
    }

    // P0: Agent safety and security gate
    single { AgentSafetySettings(context = get()) }
    single {
        ToolExecutionGate(
            context = get(),
            safetySettings = get(),
            capabilityPolicyEngine = get(),
        )
    }
    single<me.rerere.vexiahub.data.ai.execution.ToolRunPreflight> {
        me.rerere.vexiahub.data.ai.execution.DefaultToolRunPreflight(get())
    }
    // P0 Plugin Runtime Lite. The registry and package root are app-private; its installation
    // marker deliberately lives under noBackupFilesDir so restored plugins always require a new
    // review before their tools or hooks can run.
    single<me.rerere.vexiahub.plugin.PluginRegistryStore> {
        val context = get<android.content.Context>()
        me.rerere.vexiahub.plugin.FilePluginRegistryStore(
            root = me.rerere.vexiahub.plugin.PluginRuntimePaths.root(context),
            markerDirectory = me.rerere.vexiahub.plugin.PluginRuntimePaths
                .installationMarkerDirectory(context),
        )
    }
    single<me.rerere.vexiahub.plugin.PluginNetworkGateway> {
        me.rerere.vexiahub.plugin.AndroidPluginNetworkGateway(get())
    }
    single {
        val context = get<android.content.Context>()
        me.rerere.vexiahub.plugin.PluginHostRpcGateway(
            storageRoot = me.rerere.vexiahub.plugin.PluginRuntimePaths.storageRoot(context),
            networkGateway = get(),
        )
    }
    single<me.rerere.vexiahub.plugin.PluginRuntimeTransport> {
        me.rerere.vexiahub.plugin.AndroidPluginRuntimeTransport(
            context = get(),
            hostRpcGateway = get(),
        )
    }
    single { me.rerere.vexiahub.plugin.PluginAuditStore() }
    single {
        val settingsStore = get<me.rerere.vexiahub.data.datastore.SettingsStore>()
        me.rerere.vexiahub.plugin.PluginRuntimeCoordinator(
            registry = get(),
            transport = get(),
            hostRpcGateway = get(),
            isRuntimeEnabled = { settingsStore.settingsFlow.value.pluginRuntimeEnabled },
            auditStore = get(),
        )
    }
    single<me.rerere.vexiahub.plugin.PluginInvocationRunner> { get<me.rerere.vexiahub.plugin.PluginRuntimeCoordinator>() }
    single {
        val context = get<android.content.Context>()
        me.rerere.vexiahub.plugin.PluginPackageInstaller(
            root = me.rerere.vexiahub.plugin.PluginRuntimePaths.root(context),
            registry = get(),
        )
    }
    single {
        me.rerere.vexiahub.plugin.PluginBuiltInExampleInstaller(
            context = get(),
            installer = get(),
        )
    }
    single {
        val settingsStore = get<me.rerere.vexiahub.data.datastore.SettingsStore>()
        me.rerere.vexiahub.plugin.PluginHookBridge(
            registry = get(),
            invoker = get(),
            isRuntimeEnabled = { settingsStore.settingsFlow.value.pluginRuntimeEnabled },
            enabledPluginsForAssistant = { assistantId ->
                settingsStore.settingsFlow.value.assistants
                    .firstOrNull { it.id.toString() == assistantId }
                    ?.enabledPluginIds
                    .orEmpty()
            },
        )
    }
    single {
        val settingsStore = get<me.rerere.vexiahub.data.datastore.SettingsStore>()
        me.rerere.vexiahub.plugin.PluginToolCatalog(
            registry = get(),
            invoker = get(),
            isRuntimeEnabled = { settingsStore.settingsFlow.value.pluginRuntimeEnabled },
            executionScope = get<me.rerere.vexiahub.AppScope>(),
        )
    }
    // P0 ToolRuntime: every production tool call goes through the shared policy,
    // descriptor and cancellation seam.  These are deliberately registered here
    // rather than constructed by GenerationHandler so Fast Path and future callers
    // can resolve the same runtime without creating a second policy boundary.
    single<me.rerere.vexiahub.data.ai.execution.ToolExecutionPolicyResolver> {
        me.rerere.vexiahub.data.ai.execution.DefaultToolExecutionPolicyResolver()
    }
    single {
        me.rerere.vexiahub.data.ai.execution.ToolExecutionBatchCoordinator(
            me.rerere.vexiahub.data.ai.execution.ToolExecutionBatchPlanner(get()),
        )
    }
    single<me.rerere.vexiahub.data.ai.execution.ToolSecurityDescriptorResolver> {
        val registry = get<me.rerere.vexiahub.plugin.PluginRegistryStore>()
        me.rerere.vexiahub.data.ai.execution.DefaultToolSecurityDescriptorResolver(
            pluginToolKnown = { toolName -> registry.containsApprovedModelTool(toolName) },
        )
    }
    single<me.rerere.vexiahub.execution.ManagedExecutionLedger> {
        me.rerere.vexiahub.execution.AtomicFileManagedExecutionLedger(get())
    }
    single<me.rerere.vexiahub.execution.ExecutionTokenProvider> {
        me.rerere.vexiahub.execution.AndroidKeystoreExecutionTokenProvider()
    }
    single<me.rerere.vexiahub.owner.OwnerOperationFingerprinter> {
        me.rerere.vexiahub.owner.KeystoreOwnerOperationFingerprinter(get())
    }
    single<me.rerere.vexiahub.execution.TermuxManagedSupervisor> {
        me.rerere.vexiahub.execution.AndroidTermuxManagedSupervisor(get())
    }
    single {
        me.rerere.vexiahub.execution.WorkspaceManagedProcessStarter(
            manager = get(),
            registration = get(),
            scope = get<me.rerere.vexiahub.AppScope>(),
        )
    }
    single {
        me.rerere.vexiahub.execution.WorkspaceProcessStartableFactory(
            starter = get(),
            workspaceRepository = get(),
            scope = get<me.rerere.vexiahub.AppScope>(),
        )
    }
    single {
        me.rerere.vexiahub.execution.TermuxManagedStartableFactory(
            supervisor = get(),
            ledger = get(),
            tokenProvider = get(),
            scope = get<me.rerere.vexiahub.AppScope>(),
            registration = get(),
        )
    }
    single {
        me.rerere.vexiahub.execution.LinuxManagedStartableFactory(
            appContext = get(),
            termuxFactory = get(),
            workspaceRepository = get(),
            settingsStore = get(),
            scope = get<me.rerere.vexiahub.AppScope>(),
            workspaceStarter = get(),
        )
    }
    single {
        me.rerere.vexiahub.execution.SshUnmanagedExecutionRegistry(
            scope = get<me.rerere.vexiahub.AppScope>(),
        )
    }
    single {
        me.rerere.vexiahub.execution.SshManagedStartableFactory(
            context = get(),
            repository = get(),
            scope = get<me.rerere.vexiahub.AppScope>(),
            ledger = get(),
            tokenProvider = get(),
            registration = get(),
            unmanagedRegistry = get(),
        )
    }
    single<me.rerere.vexiahub.data.ai.execution.ToolStartableResolver> {
        me.rerere.vexiahub.data.ai.execution.DefaultToolStartableResolver(
            termuxFactory = get(),
            sshFactory = get(),
            linuxFactory = get(),
            workspaceFactory = get(),
        )
    }
    single<me.rerere.vexiahub.data.ai.execution.ToolRuntime> {
        val pluginHooks = get<me.rerere.vexiahub.plugin.PluginHookBridge>()
        me.rerere.vexiahub.data.ai.execution.DefaultToolRuntime(
            policyResolver = get(),
            securityDescriptorResolver = get(),
            criticalSink = get(),
            trackingHealth = get(),
            interceptors = listOf(pluginHooks),
            observers = listOf(pluginHooks),
        )
    }
    single<me.rerere.vexiahub.execution.ManagedExecutionCoordinator> {
        val ledger = get<me.rerere.vexiahub.execution.ManagedExecutionLedger>()
        val tokenProvider = get<me.rerere.vexiahub.execution.ExecutionTokenProvider>()
        me.rerere.vexiahub.execution.DefaultManagedExecutionCoordinator(
            adapters = listOf(
                me.rerere.vexiahub.execution.WorkspaceManagedExecutionAdapter(
                    me.rerere.vexiahub.execution.WorkspaceProcessManagerPort(get()),
                ),
                me.rerere.vexiahub.execution.TermuxManagedExecutionAdapter(
                    ledger = ledger,
                    supervisor = get(),
                    tokenProvider = tokenProvider,
                ),
                me.rerere.vexiahub.execution.SshManagedExecutionAdapter(
                    ledger = ledger,
                    supervisor = me.rerere.vexiahub.execution.AndroidSshManagedSupervisor(get()),
                    profileResolver = me.rerere.vexiahub.execution
                        .RepositorySshSavedConnectionResolver(get()),
                    tokenProvider = tokenProvider,
                    unmanagedRegistry = get(),
                ),
            ),
        )
    }
    single<me.rerere.vexiahub.display.PrivilegedDisplayBridgePort> {
        me.rerere.vexiahub.privilege.ShizukuDisplayBridgePort(
            get<me.rerere.vexiahub.privilege.ShizukuBridgeManager>(),
        )
    }
    single<me.rerere.vexiahub.display.DisplayPublicCapabilityProbe> {
        me.rerere.vexiahub.display.AndroidDisplayPublicCapabilityProbe()
    }
    // A missing Shizuku bridge or an unavailable public adapter fails closed inside this
    // provisioner. It never fabricates Display 0 or remaps an operation to the primary phone.
    single<me.rerere.vexiahub.display.DisplayAutomationRuntime> {
        me.rerere.vexiahub.display.DefaultDisplayAutomationRuntime(
            me.rerere.vexiahub.display.ShizukuDisplayProvisioner(
                bridge = get(),
                publicCapabilityProbe = get(),
            ),
        )
    }
    // P0 Context Broker. The broker is opt-in per assistant and rejects every remote,
    // keyguard, and sub-agent surface before a platform reader can inspect device state.
    single<me.rerere.vexiahub.context.VisionDescriptionClient> {
        me.rerere.vexiahub.context.ProviderVisionDescriptionClient(get(), get())
    }
    single { me.rerere.vexiahub.context.ContextDiagnosticsStore() }
    single<me.rerere.vexiahub.context.ContextBroker> {
        val accessibilityReader = me.rerere.vexiahub.context.AndroidAccessibilityContextReader(get())
        val visionClient = get<me.rerere.vexiahub.context.VisionDescriptionClient>()
        me.rerere.vexiahub.context.DefaultContextBroker(
            readers = mapOf(
                me.rerere.vexiahub.context.ContextSource.FOREGROUND_WINDOW to accessibilityReader,
                me.rerere.vexiahub.context.ContextSource.UI_TREE to accessibilityReader,
                me.rerere.vexiahub.context.ContextSource.DEVICE_STATUS to
                    me.rerere.vexiahub.context.AndroidDeviceStatusContextReader(get()),
                me.rerere.vexiahub.context.ContextSource.OCR_FALLBACK to
                    me.rerere.vexiahub.context.AndroidOcrContextReader(get(), visionClient),
                me.rerere.vexiahub.context.ContextSource.USAGE_STATS to
                    me.rerere.vexiahub.context.AndroidUsageStatsContextReader(get()),
                me.rerere.vexiahub.context.ContextSource.NOTIFICATIONS to
                    me.rerere.vexiahub.context.AndroidNotificationContextReader(),
            ),
        )
    }
    single {
        me.rerere.vexiahub.data.ai.EmergencyStopCoordinator(
            safetySettings = get(),
            externalPrivilegeBridge = get<me.rerere.vexiahub.privilege.ShizukuBridgeManager>(),
            workspaceProcessManager = get(),
            workspaceRepository = get(),
            chatService = get(),
            termuxSessionController = get(),
            subAgentRegistry = get(),
            researchCoordinator = get(),
            workflowEmergencyController = get(),
            managedExecutionCoordinator = get(),
            displayAutomationRuntime = get(),
            executionProbeScheduler = get(),
            executionRepository = get(),
        )
    }

    // Phase 22A: Local-LLM on-device providers
    single { me.rerere.locallm.LocalRuntimePreferences(get()) }
    single { me.rerere.locallm.litert.LiteRtRuntime(get()) }

    single {
        ChatService(
            context = get(),
            appScope = get(),
            settingsStore = get(),
            conversationRepo = get(),
            memoryRepository = get(),
            memoryRetrievalDiagnostics = get(),
            agentTimingStore = get(),
            memoryV2Coordinator = get(),
            dreamExperienceIngestor = get(),
            generationHandler = get(),
            templateTransformer = get(),
            providerManager = get(),
            localTools = get(),
            mcpManager = get(),
            filesManager = get(),
            skillManager = get(),
            toolApprovalPreferences = get(),
            capabilityGrantRepository = get(),
            workspaceRepository = get(),
            workflowRepository = get(),
            conversationDeletionPolicy = get(),
            secondUserSecretVault = get(),
            durableCommandQueue = get(),
            secondUserApprovalLifecycle = get(),
            toolExecutionGate = get(),
            toolRuntime = get(),
            pluginToolCatalog = get(),
            pluginHookBridge = get(),
            pluginRegistryStore = get(),
            pluginPackageInstaller = get(),
            agentSafetySettings = get(),
            shizukuBridgeManager = get(),
            workspaceProcessManager = get(),
            structuredPrivilegedCommandExecutor = get(),
            subAgentExecutionProfileRegistry = get(),
            setupTransactionCoordinator = get(),
            displayAutomationRuntime = get(),
            toolExperienceRepository = get(),
            toolShortcutRepository = get(),
            secondUserAuthorityService = get(),
            hostOperationDao = get<me.rerere.vexiahub.data.db.AppDatabase>().hostOperationDao(),
            secretPlaintextSessions = get(),
            ephemeralToolResults = get(),
            runtimeSecretRedactor = get(),
            assistantRemovalService = get(),
            persistentTtsLibrary = get(),
            workspaceManagedProcessStarter = get(),
            hostLocalServiceDao = get<me.rerere.vexiahub.data.db.AppDatabase>().hostLocalServiceDao(),
            ownerHttpClient = get(),
            workflowActionRunner = get(),
            automationControlFacade = get(),
            doctorChecks = get(),
            executionConsistencyDoctor = get(),
            ownerLocalServiceSupervisor = get(),
            agentRunRepository = get(),
            ownerServiceSpecStore = get(),
            ownerTermuxServiceLauncher = get(),
            ownerOperationFingerprinter = get(),
            localBackupFacade = get(),
            petDialogueRepository = get(),
            telegramBotPreferences = get(),
            telegramCredentialResolver = get(),
            reverseGeocodeProviderTestGateway = get(),
            dreamReviewRepository = get(),
            commandAdmissionAuthority = get(),
            commandAdmissionAuthorityAdapter = get(),
            waitingApprovalAuthority = get(),
            finalConversationAuthority = get(),
            executionMessageAuthorityBinder = get(),
        )
    }
    single {
        me.rerere.vexiahub.assistant.SecondUserAuthorityRevocationCoordinator(
            authority = get(),
            queue = get(),
            grants = get(),
            approvalDao = get(),
            approvalLifecycle = get(),
            conversations = get(),
            executions = get(),
            cancellation = get(),
            chatService = get(),
            toolExperiences = get(),
            toolShortcuts = get(),
        )
    }

    single {
        WebServerManager(
            context = get(),
            appScope = get(),
            chatService = get(),
            conversationRepo = get(),
            settingsStore = get(),
            filesManager = get()
        )
    }

    single {
        me.rerere.vexiahub.ui.pages.setting.doctor.DoctorChecks(
            context = get(),
            settingsStore = get(),
            telegramPrefs = get(),
            workflowRepository = get(),
            scheduledJobRepository = get(),
            scheduledJobRunRepository = get(),
            conversationRepository = get(),
            database = get(),
            // Pass 3: surface the browser write-tools-enabled INFO row + profile-dir AutoFix.
            browserPreferences = get(),
            // Phase 25: surface the SAF granted-directories live count.
            storageVolumeGrantStore = get(),
            // LiteRT accelerator status row in the Doctor: shows the persisted backend
            // decision so a silent GPU -> CPU fallback is visible.
            localRuntimePreferences = get(),
            runtimeDiagnosticsProvider = get(),
            workspaceRepository = get(),
            capabilityGrantRepository = get(),
            executionConsistencyDoctor = get(),
            petDiagnostics = get(),
        )
    }
}
