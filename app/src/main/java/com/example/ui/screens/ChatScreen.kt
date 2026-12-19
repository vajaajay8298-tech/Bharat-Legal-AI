package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.speech.SpeechRecognizer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalizedStrings
import com.example.core.voice.VoiceChatManager
import com.example.core.voice.VoiceInputState
import com.example.core.voice.VoiceLocale
import com.example.ui.components.DisclaimerBanner
import com.example.ui.theme.SendBlue
import com.example.ui.theme.SendBlueOn
import com.example.ui.viewmodel.AiResponseState
import com.example.ui.viewmodel.CloudUiState
import com.example.ui.viewmodel.UiChatMessage
import com.example.ui.viewmodel.UiChatSessionSummary
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ChatScreen(
    strings: LocalizedStrings,
    currentLanguage: AppLanguage,
    currentUser: FirebaseUser?,
    messages: List<UiChatMessage>,
    sessionsState: CloudUiState<List<UiChatSessionSummary>>,
    activeSessionId: String,
    aiState: AiResponseState,
    initialPrompt: String?,
    onConsumeInitialPrompt: () -> Unit,
    autoStartVoice: Boolean = false,
    onConsumeAutoStartVoice: () -> Unit = {},
    onSelectLanguage: (AppLanguage) -> Unit,
    onSendMessage: (String) -> Unit,
    onNewChat: () -> Unit,
    onSelectSession: (String) -> Unit,
    onDeleteSession: (String) -> Unit,
    onOpenAccount: () -> Unit,
    onOpenFeedback: () -> Unit = {},
    onOpenDisclaimer: () -> Unit,
    onSignOut: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    var inputText by remember { mutableStateOf("") }
    var showPlusOptionsSheet by remember { mutableStateOf(false) }
    var showSettingsExpanded by remember { mutableStateOf(false) }
    var selectedVoiceLocale by remember { mutableStateOf(VoiceLocale.fromAppLanguage(currentLanguage)) }
    var autoSpeakReplies by remember { mutableStateOf(true) }
    var permissionDeniedBanner by remember { mutableStateOf(false) }
    var wasAwaitingVoiceReply by remember { mutableStateOf(false) }
    var lastObservedAiState by remember { mutableStateOf<AiResponseState>(aiState) }
    var knownMessageIds by remember { mutableStateOf(messages.map { it.id }.toSet()) }

    val listState = rememberLazyListState()
    val latestStrings by rememberUpdatedState(strings)
    val latestOnSendMessage by rememberUpdatedState(onSendMessage)
    val latestVoiceLocale by rememberUpdatedState(selectedVoiceLocale)
    val latestAutoSpeak by rememberUpdatedState(autoSpeakReplies)

    val voiceManager = remember(context) {
        VoiceChatManager(
            context = context,
            onFinalTranscript = { transcript ->
                permissionDeniedBanner = false
                inputText = ""
                if (latestAutoSpeak) {
                    wasAwaitingVoiceReply = true
                }
                latestOnSendMessage(transcript)
            },
            onRecognitionErrorText = { code ->
                when (code) {
                    SpeechRecognizer.ERROR_NO_MATCH -> latestStrings.voiceErrorNoMatch
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> latestStrings.voiceErrorTimeout
                    SpeechRecognizer.ERROR_NETWORK,
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> latestStrings.voiceErrorNetwork
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> latestStrings.voiceErrorBusy
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> latestStrings.voicePermissionDenied
                    SpeechRecognizer.ERROR_CLIENT -> latestStrings.voiceNotAvailable
                    else -> latestStrings.voiceErrorGeneric
                }
            },
            onTtsUnavailableText = { latestStrings.voiceTtsUnavailable },
            onTtsLanguageMissingText = { locale ->
                if (locale == VoiceLocale.GUJARATI_IN) {
                    latestStrings.voiceTtsGujaratiMissing
                } else {
                    latestStrings.voiceTtsEnglishMissing
                }
            }
        )
    }

    val voiceInputState by voiceManager.inputState.collectAsStateWithLifecycle()
    val voiceOutputState by voiceManager.outputState.collectAsStateWithLifecycle()

    DisposableEffect(voiceManager) {
        onDispose { voiceManager.destroy() }
    }

    LaunchedEffect(currentLanguage) {
        if (currentLanguage == AppLanguage.GUJARATI || currentLanguage == AppLanguage.ENGLISH) {
            selectedVoiceLocale = VoiceLocale.fromAppLanguage(currentLanguage)
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedBanner = false
            voiceManager.startListening(latestVoiceLocale)
        } else {
            permissionDeniedBanner = true
        }
    }

    val triggerVoiceToggle: () -> Unit = {
        val isListening = voiceInputState is VoiceInputState.Listening
        val isBusy = aiState is AiResponseState.Loading || aiState is AiResponseState.Streaming
        if (isListening) {
            voiceManager.stopListening()
        } else if (!isBusy) {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
                permissionDeniedBanner = false
                voiceManager.clearInputError()
                voiceManager.startListening(selectedVoiceLocale)
            } else {
                runCatching { micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }
                    .onFailure { permissionDeniedBanner = true }
            }
        }
    }

    LaunchedEffect(activeSessionId) {
        knownMessageIds = messages.map { it.id }.toSet()
        wasAwaitingVoiceReply = false
        voiceManager.stopSpeaking()
    }

    LaunchedEffect(messages, aiState) {
        val previousState = lastObservedAiState
        lastObservedAiState = aiState
        val finishedStreaming = previousState is AiResponseState.Streaming && aiState is AiResponseState.Idle
        val latestMsg = messages.lastOrNull()
        if (latestMsg != null && latestMsg.role == "model" && latestMsg.id !in knownMessageIds) {
            if ((finishedStreaming && autoSpeakReplies) || wasAwaitingVoiceReply) {
                wasAwaitingVoiceReply = false
                voiceManager.speak(latestMsg.id, latestMsg.text, selectedVoiceLocale)
            }
        }
        knownMessageIds = messages.map { it.id }.toSet()
    }

    LaunchedEffect(initialPrompt) {
        if (!initialPrompt.isNullOrBlank()) {
            val promptToRun = initialPrompt
            onConsumeInitialPrompt()
            onSendMessage(promptToRun)
        }
    }

    LaunchedEffect(autoStartVoice) {
        if (autoStartVoice) {
            onConsumeAutoStartVoice()
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
                permissionDeniedBanner = false
                voiceManager.clearInputError()
                voiceManager.startListening(latestVoiceLocale)
            } else {
                runCatching { micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }
                    .onFailure { permissionDeniedBanner = true }
            }
        }
    }

    LaunchedEffect(messages.size, aiState) {
        if (messages.isNotEmpty() || aiState is AiResponseState.Streaming) {
            val targetIdx = (messages.size - 1).coerceAtLeast(0)
            listState.animateScrollToItem(targetIdx)
        }
    }

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                drawerContentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.widthIn(max = 320.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Drawer Header with App Name + New Chat '+'
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.appTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = strings.aiChatTitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            onClick = {
                                onNewChat()
                                scope.launch { drawerState.close() }
                            },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("drawer_new_chat_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = strings.newChatLabel,
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                    // 1. સેટિંગ્સ (Settings)
                    Surface(
                        onClick = { showSettingsExpanded = !showSettingsExpanded },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("drawer_settings_item")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                                Text(
                                    text = strings.settingsTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            AnimatedVisibility(visible = showSettingsExpanded) {
                                Column(
                                    modifier = Modifier.padding(top = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = if (autoSpeakReplies) {
                                                strings.voiceAutoSpeakOnLabel
                                            } else {
                                                strings.voiceAutoSpeakOffLabel
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Switch(
                                            checked = autoSpeakReplies,
                                            onCheckedChange = {
                                                autoSpeakReplies = it
                                                if (!it) voiceManager.stopSpeaking()
                                            }
                                        )
                                    }
                                    DisclaimerBanner(
                                        shortText = strings.disclaimerShort,
                                        onReadFullDisclaimer = {
                                            scope.launch { drawerState.close() }
                                            onOpenDisclaimer()
                                        }
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        TextButton(
                                            onClick = {
                                                scope.launch { drawerState.close() }
                                                onOpenDisclaimer()
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Info,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(strings.disclaimerTitle, maxLines = 1)
                                        }
                                    }
                                    TextButton(
                                        onClick = {
                                            scope.launch { drawerState.close() }
                                            onOpenFeedback()
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Feedback,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.reportFeedback, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }

                    // 2. ભાષા (Language selector: ગુજરાતી, English, હિન્દી)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                                Text(
                                    text = strings.languageLabel,
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf(
                                    AppLanguage.GUJARATI,
                                    AppLanguage.ENGLISH,
                                    AppLanguage.HINDI
                                ).forEach { lang ->
                                    FilterChip(
                                        selected = lang == currentLanguage,
                                        onClick = { onSelectLanguage(lang) },
                                        label = { Text(lang.nativeLabel, maxLines = 1) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.tertiary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onTertiary
                                        ),
                                        modifier = Modifier.testTag("drawer_lang_${lang.code}")
                                    )
                                }
                            }
                        }
                    }

                    // 3. હિસ્ટ્રી (Chat History)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = strings.historyShortLabel,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        when (sessionsState) {
                            is CloudUiState.Loading -> {
                                CircularProgressIndicator(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .align(Alignment.Center),
                                    strokeWidth = 2.dp
                                )
                            }
                            is CloudUiState.Error -> {
                                Text(
                                    text = sessionsState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                            is CloudUiState.Success -> {
                                if (sessionsState.data.isEmpty()) {
                                    Text(
                                        text = strings.noChatHistory,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                } else {
                                    LazyColumn(
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        items(sessionsState.data, key = { it.id }) { session ->
                                            val selected = session.id == activeSessionId
                                            Surface(
                                                onClick = {
                                                    onSelectSession(session.id)
                                                    scope.launch { drawerState.close() }
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (selected) {
                                                    MaterialTheme.colorScheme.primaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                                },
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = session.title,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            fontWeight = FontWeight.Medium,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        if (session.preview.isNotBlank()) {
                                                            Text(
                                                                text = session.preview,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                    IconButton(onClick = { onDeleteSession(session.id) }) {
                                                        Icon(
                                                            imageVector = Icons.Default.DeleteOutline,
                                                            contentDescription = "Delete chat session",
                                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                    // Bottom Account Action ("Google થી સાઈન ઈન કરો" or User Profile + Sign Out)
                    if (currentUser == null) {
                        Button(
                            onClick = {
                                scope.launch { drawerState.close() }
                                onOpenAccount()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("drawer_google_sign_in_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.signInWithGoogle,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Surface(
                            onClick = {
                                scope.launch { drawerState.close() }
                                onOpenAccount()
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = currentUser.displayName ?: strings.signedInBadge,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = currentUser.email.orEmpty(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                TextButton(onClick = {
                                    scope.launch { drawerState.close() }
                                    onSignOut()
                                }) {
                                    Text(strings.signOut, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        },
        modifier = modifier
    ) {
        val isListening = voiceInputState is VoiceInputState.Listening
        val isBusy = aiState is AiResponseState.Loading || aiState is AiResponseState.Streaming

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 860.dp)
            ) {
                // Minimalist Pure Dark Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Left: Circular Menu ('=') Button with two horizontal lines
                    Surface(
                        onClick = { scope.launch { drawerState.open() } },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chat_menu_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            val lineColor = MaterialTheme.colorScheme.onSurface
                            Canvas(modifier = Modifier.size(18.dp)) {
                                val stroke = 2.2.dp.toPx()
                                drawLine(
                                    color = lineColor,
                                    start = Offset(0f, size.height * 0.32f),
                                    end = Offset(size.width, size.height * 0.32f),
                                    strokeWidth = stroke,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = lineColor,
                                    start = Offset(0f, size.height * 0.68f),
                                    end = Offset(size.width, size.height * 0.68f),
                                    strokeWidth = stroke,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }

                    // Center: Clean Minimalist Title
                    Text(
                        text = strings.aiChatTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Right: Circular Voice Chat / Live Waveform Button
                    val waveformBg by animateColorAsState(
                        targetValue = if (isListening) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        label = "waveform_bg"
                    )
                    val waveformTint by animateColorAsState(
                        targetValue = if (isListening) {
                            MaterialTheme.colorScheme.onError
                        } else {
                            MaterialTheme.colorScheme.tertiary
                        },
                        label = "waveform_tint"
                    )
                    Surface(
                        onClick = triggerVoiceToggle,
                        shape = CircleShape,
                        color = waveformBg,
                        border = BorderStroke(
                            1.dp,
                            if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("header_voice_waveform_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isListening) Icons.Default.Stop else Icons.Default.GraphicEq,
                                contentDescription = strings.voiceWaveformLabel,
                                tint = waveformTint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // Spacious Center Chat Area
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (messages.isEmpty() && aiState is AiResponseState.Idle) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 28.dp, bottom = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)),
                                    modifier = Modifier.size(58.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = strings.aiChatTitle,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = strings.suggestedPromptsTitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    strings.suggestedPrompts.forEachIndexed { idx, prompt ->
                                        Surface(
                                            onClick = { onSendMessage(prompt) },
                                            shape = RoundedCornerShape(18.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("chat_quick_prompt_$idx")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.tertiary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = prompt,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    items(messages, key = { it.id }) { msg ->
                        ChatMessageBubble(
                            message = msg,
                            citationsLabel = strings.citationsLabel,
                            isSpeaking = voiceOutputState.speakingMessageId == msg.id,
                            speakLabel = strings.voiceSpeakMessageLabel,
                            stopSpeakingLabel = strings.voiceStopSpeakingLabel,
                            onToggleSpeak = {
                                voiceManager.speak(msg.id, msg.text, selectedVoiceLocale)
                            }
                        )
                    }

                    if (aiState is AiResponseState.Loading) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth(0.75f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = strings.loadingLabel,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }

                    if (aiState is AiResponseState.Streaming) {
                        item {
                            ChatMessageBubble(
                                message = UiChatMessage(
                                    id = "streaming",
                                    role = "model",
                                    text = aiState.partialText,
                                    citations = emptyList()
                                ),
                                citationsLabel = strings.citationsLabel,
                                isSpeaking = false,
                                speakLabel = strings.voiceSpeakMessageLabel,
                                stopSpeakingLabel = strings.voiceStopSpeakingLabel,
                                onToggleSpeak = {}
                            )
                        }
                    }

                    if (aiState is AiResponseState.Error) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.ErrorOutline,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = aiState.message,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                    Button(
                                        onClick = { onSendMessage(aiState.failedPrompt) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.error,
                                            contentColor = MaterialTheme.colorScheme.onError
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.retryLabel)
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Listening / Error Strip + Rounded Pill Input Bar (flush above IME when open)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val listeningState = voiceInputState as? VoiceInputState.Listening
                    val errorState = voiceInputState as? VoiceInputState.Error
                    val ttsWarning = voiceOutputState.warningMessage

                    if (listeningState != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.error)
                                )
                                Text(
                                    text = if (listeningState.partialText.isNotBlank()) {
                                        listeningState.partialText
                                    } else {
                                        "${strings.voiceListeningLabel} (${selectedVoiceLocale.languageTag})..."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = {
                                        selectedVoiceLocale = if (selectedVoiceLocale == VoiceLocale.GUJARATI_IN) {
                                            VoiceLocale.ENGLISH_IN
                                        } else {
                                            VoiceLocale.GUJARATI_IN
                                        }
                                        voiceManager.stopListening()
                                    }
                                ) {
                                    Text(
                                        text = selectedVoiceLocale.shortLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }
                        }
                    } else if (permissionDeniedBanner || errorState != null || ttsWarning != null) {
                        val noticeText = when {
                            permissionDeniedBanner -> strings.voicePermissionDenied
                            errorState != null -> errorState.message
                            else -> ttsWarning.orEmpty()
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = noticeText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        permissionDeniedBanner = false
                                        voiceManager.clearInputError()
                                        voiceManager.clearOutputWarning()
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = strings.closeLabel,
                                        tint = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Rounded Pill Input Bar: [+]  [ Text input ]  [Mic] [Send when typing]
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(32.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Left: '+' Button (Options / New Chat / Voice Locale / Settings)
                            IconButton(
                                onClick = { showPlusOptionsSheet = true },
                                modifier = Modifier.testTag("chat_plus_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = strings.plusOptionsLabel,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // Center: Text Input Field
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 10.dp, horizontal = 4.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (inputText.isEmpty()) {
                                    Text(
                                        text = strings.aiInputPlaceholder,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = inputText,
                                    onValueChange = { inputText = it },
                                    maxLines = 4,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.tertiary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("ai_chat_input")
                                )
                            }

                            // Right: Mic Icon Button (gu-IN & en-IN SpeechRecognizer)
                            val micTint by animateColorAsState(
                                targetValue = if (isListening) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.tertiary
                                },
                                label = "pill_mic_tint"
                            )
                            IconButton(
                                onClick = triggerVoiceToggle,
                                enabled = !isBusy || isListening,
                                modifier = Modifier.testTag("ai_mic_button")
                            ) {
                                Icon(
                                    imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                                    contentDescription = if (isListening) strings.voiceStopLabel else strings.voiceStartLabel,
                                    tint = micTint
                                )
                            }

                            // Circular Blue Send ('↑') Button
                            val canSend = !isBusy && inputText.isNotBlank()
                            val sendBg by animateColorAsState(
                                targetValue = if (canSend) {
                                    SendBlue
                                } else {
                                    SendBlue.copy(alpha = 0.32f)
                                },
                                label = "send_blue_bg"
                            )
                            val sendTint by animateColorAsState(
                                targetValue = if (canSend) {
                                    SendBlueOn
                                } else {
                                    SendBlueOn.copy(alpha = 0.55f)
                                },
                                label = "send_blue_tint"
                            )
                            Surface(
                                onClick = {
                                    if (canSend) {
                                        val toSend = inputText
                                        inputText = ""
                                        onSendMessage(toSend)
                                    }
                                },
                                enabled = canSend,
                                shape = CircleShape,
                                color = sendBg,
                                modifier = Modifier
                                    .padding(end = 2.dp)
                                    .size(48.dp)
                                    .testTag("ai_send_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowUpward,
                                        contentDescription = strings.sendLabel,
                                        tint = sendTint,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPlusOptionsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPlusOptionsSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = strings.plusOptionsLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                // Voice Input Language Selector (gu-IN / en-IN)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VoiceLocale.entries.forEach { locale ->
                        FilterChip(
                            selected = selectedVoiceLocale == locale,
                            onClick = { selectedVoiceLocale = locale },
                            label = { Text("${locale.shortLabel} • ${locale.displayLabel}", maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.tertiary,
                                selectedLabelColor = MaterialTheme.colorScheme.onTertiary
                            ),
                            modifier = Modifier.testTag("voice_locale_${locale.languageTag}")
                        )
                    }
                }

                // Auto-speak toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (autoSpeakReplies) {
                                Icons.AutoMirrored.Filled.VolumeUp
                            } else {
                                Icons.AutoMirrored.Filled.VolumeOff
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = if (autoSpeakReplies) strings.voiceAutoSpeakOnLabel else strings.voiceAutoSpeakOffLabel,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Switch(
                        checked = autoSpeakReplies,
                        onCheckedChange = {
                            autoSpeakReplies = it
                            if (!it) voiceManager.stopSpeaking()
                        }
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                OutlinedButton(
                    onClick = {
                        showPlusOptionsSheet = false
                        onNewChat()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.newChatLabel)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = {
                            showPlusOptionsSheet = false
                            onOpenDisclaimer()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.disclaimerTitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    TextButton(
                        onClick = {
                            showPlusOptionsSheet = false
                            onOpenFeedback()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Feedback, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.reportFeedback, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChatMessageBubble(
    message: UiChatMessage,
    citationsLabel: String,
    isSpeaking: Boolean,
    speakLabel: String,
    stopSpeakingLabel: String,
    onToggleSpeak: () -> Unit
) {
    val isUser = message.role == "user"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = if (isUser) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.surface
            },
            contentColor = MaterialTheme.colorScheme.onSurface,
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (isUser) 20.dp else 6.dp,
                bottomEnd = if (isUser) 6.dp else 20.dp
            ),
            border = BorderStroke(
                1.dp,
                if (isUser) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
            ),
            modifier = Modifier.widthIn(max = 580.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium
                )

                if (!isUser && message.id != "streaming" && message.text.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(
                            onClick = onToggleSpeak,
                            modifier = Modifier.testTag("speak_message_button")
                        ) {
                            Icon(
                                imageVector = if (isSpeaking) {
                                    Icons.Default.StopCircle
                                } else {
                                    Icons.AutoMirrored.Filled.VolumeUp
                                },
                                contentDescription = if (isSpeaking) stopSpeakingLabel else speakLabel,
                                tint = if (isSpeaking) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.tertiary
                                },
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                if (!isUser && message.citations.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = citationsLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        val uriHandler = LocalUriHandler.current
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            message.citations.forEach { citation ->
                                val sourceUrl = Regex("https://[^\\s)\\]>]+")
                                    .find(citation)
                                    ?.value
                                    ?.trimEnd('.', ',', ';')
                                val chipModifier = if (sourceUrl != null) {
                                    Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable {
                                            runCatching { uriHandler.openUri(sourceUrl) }
                                        }
                                } else {
                                    Modifier
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = chipModifier
                                ) {
                                    Text(
                                        text = citation,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
