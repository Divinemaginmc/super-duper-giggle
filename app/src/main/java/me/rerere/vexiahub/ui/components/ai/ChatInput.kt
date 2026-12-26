package me.rerere.vexiahub.ui.components.ai

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.content.MediaType
import androidx.compose.foundation.content.ReceiveContentListener
import androidx.compose.foundation.content.consume
import androidx.compose.foundation.content.contentReceiver
import androidx.compose.foundation.content.hasMediaType
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.dokar.sonner.ToastType
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.blurEffect
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.blur.materials.HazeMaterials
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.collectLatest
import me.rerere.ai.provider.Model
import me.rerere.ai.provider.ModelAbility
import me.rerere.ai.provider.ModelType
import me.rerere.asr.ASRStatus
import me.rerere.hugeicons.HugeIcons
import me.rerere.hugeicons.stroke.Add01
import me.rerere.hugeicons.stroke.ArrowUp02
import me.rerere.hugeicons.stroke.Cancel01
import me.rerere.hugeicons.stroke.FullScreen
import me.rerere.hugeicons.stroke.Mic01
import me.rerere.hugeicons.stroke.Zap
import me.rerere.vexiahub.R
import me.rerere.vexiahub.ui.theme.CoreTokens
import me.rerere.vexiahub.data.datastore.Settings
import me.rerere.vexiahub.data.datastore.getCurrentAssistant
import me.rerere.vexiahub.data.datastore.getCurrentChatModel
import me.rerere.vexiahub.data.datastore.getQuickMessagesOfAssistant
import me.rerere.vexiahub.data.files.FilesManager
import me.rerere.vexiahub.data.model.Assistant
import me.rerere.vexiahub.data.model.QuickMessage
import me.rerere.vexiahub.ui.components.ai.completion.ChatCompletionContext
import me.rerere.vexiahub.ui.components.ai.completion.ChatCompletionItem
import me.rerere.vexiahub.ui.components.ai.completion.ChatCompletionList
import me.rerere.vexiahub.ui.components.ai.completion.ChatCompletionProvider
import me.rerere.vexiahub.ui.components.ui.KeepScreenOn
import me.rerere.vexiahub.ui.components.ui.permission.PermissionManager
import me.rerere.vexiahub.ui.components.ui.permission.PermissionRecordAudio
import me.rerere.vexiahub.ui.components.ui.permission.rememberPermissionState
import me.rerere.vexiahub.ui.context.LocalASRState
import me.rerere.vexiahub.ui.context.LocalSettings
import me.rerere.vexiahub.ui.context.LocalToaster
import me.rerere.vexiahub.ui.hooks.ChatInputState
import me.rerere.vexiahub.utils.SoundEffectPlayer
import org.koin.compose.koinInject
import kotlin.time.Duration.Companion.seconds

internal enum class ChatInputPrimaryAction {
    SEND,
    STOP,
}

internal fun resolveChatInputPrimaryAction(
    loading: Boolean,
    inputIsEmpty: Boolean,
): ChatInputPrimaryAction =
    if (loading && inputIsEmpty) ChatInputPrimaryAction.STOP else ChatInputPrimaryAction.SEND

@Composable
fun ChatInput(
    state: ChatInputState,
    loading: Boolean,
    settings: Settings,
    hazeState: HazeState,
    enableSearch: Boolean,
    onToggleSearch: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    completionProviders: List<ChatCompletionProvider> = emptyList(),
    onUpdateChatModel: (Model) -> Unit,
    onUpdateAssistant: (Assistant) -> Unit,
    onUpdateSearchService: (Int) -> Unit,
    onMoreClick: () -> Unit,
    onCancelClick: () -> Unit,
    onSendClick: () -> Unit,
    onLongSendClick: () -> Unit,
) {
    val toaster = LocalToaster.current
    val assistant = settings.getCurrentAssistant()
    val hazeTintColor = CoreTokens.Elevated
    val inputHazeStyle = HazeMaterials.thin(containerColor = hazeTintColor)

    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    fun sendMessage() {
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
        when (resolveChatInputPrimaryAction(loading, state.isEmpty())) {
            ChatInputPrimaryAction.SEND -> onSendClick()
            ChatInputPrimaryAction.STOP -> onCancelClick()
        }
    }

    fun sendMessageWithoutAnswer() {
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
        when (resolveChatInputPrimaryAction(loading, state.isEmpty())) {
            ChatInputPrimaryAction.SEND -> onLongSendClick()
            ChatInputPrimaryAction.STOP -> onCancelClick()
        }
    }

    val asr = LocalASRState.current
    val asrState by asr.state.collectAsState()
    val hapticFeedback = LocalHapticFeedback.current
    val soundEffectPlayer: SoundEffectPlayer = koinInject()
    LaunchedEffect(Unit) {
        soundEffectPlayer.preload(R.raw.asr_start, R.raw.asr_stop)
    }
    val asrPermission = rememberPermissionState(PermissionRecordAudio)
    PermissionManager(permissionState = asrPermission)
    var asrBaseText by remember { mutableStateOf("") }
    LaunchedEffect(asrState.status) {
        when (asrState.status) {
            ASRStatus.Listening -> {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                soundEffectPlayer.play(R.raw.asr_start)
            }

            ASRStatus.Stopping -> {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.GestureEnd)
                soundEffectPlayer.play(R.raw.asr_stop)
            }

            else -> {}
        }
    }
    LaunchedEffect(asrState.errorMessage) {
        asrState.errorMessage?.takeIf { it.isNotBlank() }?.let { message ->
            toaster.show(message = message, type = ToastType.Error)
        }
    }

    val quickMessages = remember(settings.quickMessages, assistant.quickMessageIds) {
        settings.getQuickMessagesOfAssistant(assistant)
    }
    var composerFocused by remember { mutableStateOf(false) }

    fun toggleAsr() {
        when (asrState.status) {
            ASRStatus.Listening -> asr.stop()
            ASRStatus.Idle, ASRStatus.Error -> {
                if (!asrPermission.allRequiredPermissionsGranted) {
                    asrPermission.requestPermissions()
                } else {
                    asrBaseText = state.textContent.text.toString()
                    asr.start { transcript ->
                        val spacer = if (asrBaseText.isBlank() || transcript.isBlank()) "" else " "
                        state.setMessageText(asrBaseText + spacer + transcript)
                    }
                }
            }

            ASRStatus.Connecting, ASRStatus.Stopping -> {}
        }
    }

    val pillShape = RoundedCornerShape(CoreTokens.PillRadius)
    val pillColor = CoreTokens.Composer
    val outlineColor = CoreTokens.Outline
    val ink = CoreTokens.Ink
    val muted = CoreTokens.Muted
    val toolShape = RoundedCornerShape(CoreTokens.PillRadius)
    val toolColor = CoreTokens.Pill

    Surface(
        color = Color.Transparent,
    ) {
        Column(
            modifier = modifier
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (state.messageContent.isNotEmpty()) {
                MediaFileInputRow(state = state)
            }

            // Tools stay one tap away when composing, without cluttering the pill itself.
            AnimatedVisibility(
                visible = composerFocused,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ModelSelector(
                        modelId = assistant.chatModelId ?: settings.chatModelId,
                        providers = settings.providers,
                        onSelect = { onUpdateChatModel(it) },
                        type = ModelType.CHAT,
                        onlyIcon = true,
                        modifier = Modifier.size(36.dp).clip(toolShape).background(toolColor),
                    )

                    val enableSearchMsg = stringResource(R.string.web_search_enabled)
                    val disableSearchMsg = stringResource(R.string.web_search_disabled)
                    SearchPickerButton(
                        enableSearch = enableSearch,
                        settings = settings,
                        onToggleSearch = { enabled ->
                            onToggleSearch(enabled)
                            toaster.show(
                                message = if (enabled) enableSearchMsg else disableSearchMsg,
                                duration = 1.seconds,
                                type = if (enabled) ToastType.Success else ToastType.Normal,
                            )
                        },
                        onUpdateSearchService = onUpdateSearchService,
                        model = settings.getCurrentChatModel(),
                        modifier = Modifier.clip(toolShape).background(toolColor),
                    )

                    val currentModel = settings.getCurrentChatModel()
                    if (currentModel?.abilities?.contains(ModelAbility.REASONING) == true) {
                        ReasoningButton(
                            reasoningLevel = assistant.reasoningLevel,
                            onUpdateReasoningLevel = {
                                onUpdateAssistant(assistant.copy(reasoningLevel = it))
                            },
                            onlyIcon = true,
                            modifier = Modifier.clip(toolShape).background(toolColor),
                        )
                    }

                    if (quickMessages.isNotEmpty()) {
                        QuickMessageButton(
                            quickMessages = quickMessages,
                            state = state,
                            modifier = Modifier.size(36.dp).clip(toolShape).background(toolColor),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .shadow(
                            elevation = 6.dp,
                            shape = pillShape,
                            ambientColor = CoreTokens.ShadowAmbient,
                            spotColor = CoreTokens.ShadowSpot,
                        )
                        .clip(pillShape)
                        .then(
                            if (settings.displaySetting.enableBlurEffect) Modifier.hazeEffect(
                                state = hazeState
                            ) {
                                blurEffect {
                                    style = inputHazeStyle
                                }
                            }
                            else Modifier
                        ),
                    shape = pillShape,
                    tonalElevation = 0.dp,
                    border = BorderStroke(1.dp, outlineColor),
                    color = if (settings.displaySetting.enableBlurEffect) Color.Transparent else pillColor,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        // Plain "+" trigger for files and attachments
                        IconButton(
                            onClick = onMoreClick,
                            modifier = Modifier.size(40.dp),
                        ) {
                            Icon(
                                imageVector = HugeIcons.Add01,
                                contentDescription = stringResource(R.string.more_options),
                                modifier = Modifier.size(21.dp),
                                tint = ink.copy(alpha = 0.92f),
                            )
                        }

                        TextInputRow(
                            state = state,
                            completionProviders = completionProviders,
                            onSendMessage = { sendMessage() },
                            onFocusChange = { composerFocused = it },
                            modifier = Modifier.weight(1f),
                        )

                        AnimatedVisibility(
                            visible = loading || !state.isEmpty(),
                            enter = fadeIn() + scaleIn(),
                            exit = fadeOut() + scaleOut(),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("chat_send_button")
                                    .clip(CircleShape)
                                    .combinedClickable(
                                        enabled = loading || !state.isEmpty(),
                                        onClick = { sendMessage() },
                                        onLongClick = { sendMessageWithoutAnswer() }
                                    )
                            ) {
                                val containerColor = when {
                                    loading -> CoreTokens.Error.copy(alpha = 0.2f)
                                    else -> CoreTokens.Accent
                                }
                                val contentColor = when {
                                    loading -> CoreTokens.Error
                                    else -> CoreTokens.OnPrimary
                                }
                                Surface(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .then(
                                            if (!loading && !state.isEmpty()) Modifier.shadow(
                                                elevation = 8.dp,
                                                shape = CircleShape,
                                                ambientColor = CoreTokens.Accent.copy(alpha = 0.45f),
                                                spotColor = CoreTokens.Accent.copy(alpha = 0.30f),
                                            )
                                            else Modifier
                                        ),
                                    shape = CircleShape,
                                    color = containerColor,
                                    content = {})
                                if (loading) {
                                    KeepScreenOn()
                                    Icon(
                                        imageVector = if (state.isEmpty()) HugeIcons.Cancel01 else HugeIcons.ArrowUp02,
                                        contentDescription = stringResource(
                                            if (state.isEmpty()) R.string.stop else R.string.send
                                        ),
                                        tint = contentColor,
                                        modifier = Modifier.size(19.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = HugeIcons.ArrowUp02,
                                        contentDescription = stringResource(R.string.send),
                                        tint = contentColor,
                                        modifier = Modifier.size(19.dp),
                                    )
                                }
                            }
                        }

                        // Outline mic at rest, matching the ChatGPT composer balance
                        AnimatedVisibility(
                            visible = !loading && state.isEmpty() && !asrState.isRecording && (asrState.isAvailable),
                            enter = fadeIn(),
                            exit = fadeOut(),
                        ) {
                            IconButton(
                                onClick = { toggleAsr() },
                                modifier = Modifier.size(40.dp),
                            ) {
                                Icon(
                                    imageVector = HugeIcons.Mic01,
                                    contentDescription = stringResource(R.string.asr_button_content_description),
                                    modifier = Modifier.size(22.dp),
                                    tint = ink,
                                )
                            }
                        }
                    }
                }

                // Separate filled voice-mode control, matching the compact pill composer
                if (asrState.isAvailable || asrState.isRecording) {
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(
                                elevation = 8.dp,
                                shape = CircleShape,
                                ambientColor = CoreTokens.Accent.copy(alpha = 0.35f),
                                spotColor = CoreTokens.Accent.copy(alpha = 0.25f),
                            ),
                        shape = CircleShape,
                        color = CoreTokens.Accent,
                        contentColor = CoreTokens.OnPrimary,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            CompositionLocalProvider(LocalContentColor provides CoreTokens.OnPrimary) {
                                AsrButton(
                                    state = asrState,
                                    onClick = { toggleAsr() },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TextInputRow(
    state: ChatInputState,
    completionProviders: List<ChatCompletionProvider>,
    onSendMessage: () -> Unit,
    onFocusChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val settings = LocalSettings.current
    val filesManager: FilesManager = koinInject()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (state.isEditing()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CoreTokens.Pill,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = stringResource(R.string.editing))
                    Spacer(Modifier.weight(1f))
                    Icon(
                        imageVector = HugeIcons.Cancel01,
                        contentDescription = stringResource(R.string.cancel_edit),
                        modifier = Modifier.clickable { state.clearInput() }
                    )
                }
            }
        }

        var isFullScreen by remember { mutableStateOf(false) }
        var isFocused by remember { mutableStateOf(false) }
        var completionList by remember { mutableStateOf<ChatCompletionList?>(null) }
        val receiveContentListener = remember(
            settings.displaySetting.pasteLongTextAsFile, settings.displaySetting.pasteLongTextThreshold
        ) {
            ReceiveContentListener { transferableContent ->
                when {
                    transferableContent.hasMediaType(MediaType.Image) -> {
                        transferableContent.consume { item ->
                            val uri = item.uri
                            if (uri != null) {
                                state.addImages(
                                    filesManager.createChatFilesByContents(
                                        listOf(uri)
                                    )
                                )
                            }
                            uri != null
                        }
                    }

                    settings.displaySetting.pasteLongTextAsFile && transferableContent.hasMediaType(MediaType.Text) -> {
                        transferableContent.consume { item ->
                            val text = item.text?.toString()
                            if (text != null && text.length > settings.displaySetting.pasteLongTextThreshold) {
                                val document = filesManager.createChatTextFile(text)
                                state.addFiles(listOf(document))
                                true
                            } else {
                                false
                            }
                        }
                    }

                    else -> transferableContent
                }
            }
        }

        LaunchedEffect(completionProviders, isFocused) {
            if (!isFocused || completionProviders.isEmpty()) {
                completionList = null
                return@LaunchedEffect
            }

            snapshotFlow {
                ChatCompletionContext(
                    text = state.textContent.text.toString(),
                    selection = state.textContent.selection,
                )
            }.collectLatest { context ->
                val lists = completionProviders.mapNotNull { provider ->
                    try {
                        provider.complete(context)
                            ?.takeIf { it.items.isNotEmpty() }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        null
                    }
                }
                val primary = lists.firstOrNull()
                completionList = primary?.let { list ->
                    val mergedItems = lists
                        .filter { it.replacementRange == list.replacementRange }
                        .flatMap { it.items }
                        .distinctBy { it.label to it.insertText }
                        .sortedWith(
                            compareByDescending<ChatCompletionItem> { it.sortScore }
                                .thenBy { it.label.length }
                                .thenBy { it.label.lowercase() }
                        )
                        .take(8)
                    list.copy(items = mergedItems)
                }
            }
        }

        completionList?.takeIf { it.items.isNotEmpty() }?.let { list ->
            CompletionPopup(
                completionList = list,
                onItemClick = { item ->
                    state.applyCompletion(list.replacementRange, item)
                    completionList = null
                },
            )
        }

        TextField(
            state = state.textContent,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("chat_input")
                .contentReceiver(receiveContentListener)
                .onFocusChanged {
                    isFocused = it.isFocused
                    onFocusChange(it.isFocused)
                },
            shape = RoundedCornerShape(20.dp),
            placeholder = {
                Text(
                    text = "Ask anything",
                    color = CoreTokens.Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
            lineLimits = TextFieldLineLimits.MultiLine(maxHeightInLines = 5),
            keyboardOptions = KeyboardOptions(
                imeAction = if (settings.displaySetting.sendOnEnter) ImeAction.Send else ImeAction.Default
            ),
            onKeyboardAction = {
                if (settings.displaySetting.sendOnEnter && !state.isEmpty()) {
                    onSendMessage()
                }
            },
            colors = TextFieldDefaults.colors(
                unfocusedTextColor = CoreTokens.Ink,
                focusedTextColor = CoreTokens.Ink,
                unfocusedPlaceholderColor = CoreTokens.Muted,
                focusedPlaceholderColor = CoreTokens.Muted,
                unfocusedIndicatorColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
            ),
            trailingIcon = {
                if (isFocused && state.textContent.text.contains('\n')) {
                    IconButton(
                        onClick = {
                            isFullScreen = !isFullScreen
                        }
                    ) {
                        Icon(HugeIcons.FullScreen, null, tint = CoreTokens.Muted)
                    }
                }
            },
        )
        if (isFullScreen) {
            FullScreenEditor(state = state) {
                isFullScreen = false
            }
        }
    }
}

@Composable
private fun CompletionPopup(
    completionList: ChatCompletionList,
    onItemClick: (ChatCompletionItem) -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 280.dp),
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, CoreTokens.Outline),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
        ) {
            items(
                items = completionList.items,
                key = { item -> "${item.label}:${item.insertText}" },
            ) { item ->
                Surface(
                    onClick = { onItemClick(item) },
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.Transparent,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        item.icon?.let { icon ->
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            item.detail?.let { detail ->
                                Text(
                                    text = detail,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun ChatInputState.applyCompletion(
    replacementRange: TextRange,
    item: ChatCompletionItem,
) {
    val textLength = textContent.text.length
    val start = replacementRange.min.coerceIn(0, textLength)
    val end = replacementRange.max.coerceIn(start, textLength)
    textContent.edit {
        replace(start, end, item.insertText)
        selection = TextRange(start + item.insertText.length)
    }
}

@Composable
private fun QuickMessageButton(
    quickMessages: List<QuickMessage>,
    state: ChatInputState,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    IconButton(
        onClick = {
            expanded = !expanded
        },
        modifier = modifier,
    ) {
        Icon(HugeIcons.Zap, null)
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .widthIn(min = 200.dp)
                .width(IntrinsicSize.Min)
        ) {
            quickMessages.forEach { quickMessage ->
                Surface(
                    onClick = {
                        state.appendText(quickMessage.content)
                        expanded = false
                    },
                    color = Color.Transparent,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Text(
                            text = quickMessage.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = quickMessage.content,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FullScreenEditor(
    state: ChatInputState, onDone: () -> Unit
) {
    BasicAlertDialog(
        onDismissRequest = {
            onDone()
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false, decorFitsSystemWindows = false
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding(),
            verticalArrangement = Arrangement.Bottom
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 800.dp)
                    .fillMaxHeight(0.9f),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(8.dp)
                        .fillMaxSize(),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row {
                        TextButton(
                            onClick = {
                                onDone()
                            }) {
                            Text(stringResource(R.string.chat_page_save))
                        }
                    }
                    TextField(
                        state = state.textContent,
                        modifier = Modifier
                            .padding(bottom = 2.dp)
                            .fillMaxSize(),
                        shape = RoundedCornerShape(32.dp),
                        placeholder = {
                            Text(stringResource(R.string.chat_input_placeholder))
                        },
                        colors = TextFieldDefaults.colors().copy(
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                        ),
                    )
                }
            }
        }
    }
}
