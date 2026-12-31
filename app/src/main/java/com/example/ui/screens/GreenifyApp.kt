package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AttachmentItem
import com.example.model.GreenifySection
import com.example.ui.components.AttachmentChip
import com.example.ui.components.BrandLeafDot
import com.example.ui.components.ChatMessageCard
import com.example.ui.components.GreenifySettingsScreen
import com.example.ui.components.LiveCodePreviewPanel
import com.example.ui.components.ModelPickerBottomSheet
import com.example.ui.components.MotionBlurSurface
import com.example.ui.components.RecentUpdateDialog
import com.example.ui.components.AuthLimitDialog
import com.example.ui.components.SectionDynamicBackground
import com.example.ui.components.VoiceChatOverlay
import com.example.ui.components.rememberMotionBlurController
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldBorderSubtle
import com.example.ui.theme.EmeraldDeepest
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.EmeraldSurfaceHigh
import com.example.ui.theme.LimeElectric
import com.example.ui.theme.LimeInk
import com.example.ui.theme.LimeTextMuted
import com.example.ui.theme.LimeTextPrimary
import com.example.ui.theme.LimeTextSoft
import com.example.viewmodel.GreenifyUiState
import com.example.viewmodel.GreenifyViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun GreenifyApp(viewModel: GreenifyViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.voiceEngine.isSpeaking.collectAsStateWithLifecycle()
    val speakingVoiceId by viewModel.voiceEngine.activeVoiceId.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val motionBlur = rememberMotionBlurController()
    var inputText by remember { mutableStateOf("") }
    var pendingPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var pendingVideoUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCameraIsVideo by remember { mutableStateOf(false) }

    // Camera photo capture launcher (zero broad storage permissions)
    val takePictureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { ok ->
        if (ok && pendingPhotoUri != null) {
            viewModel.addAttachment(
                AttachmentItem(
                    name = "Foto_${System.currentTimeMillis() % 10000}.jpg",
                    mimeType = "image/jpeg",
                    sizeLabel = "Cámara",
                    uriString = pendingPhotoUri.toString(),
                    isImage = true
                )
            )
        }
    }

    // Camera video capture launcher
    val captureVideoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CaptureVideo()
    ) { ok ->
        if (ok && pendingVideoUri != null) {
            viewModel.addAttachment(
                AttachmentItem(
                    name = "Video_${System.currentTimeMillis() % 10000}.mp4",
                    mimeType = "video/mp4",
                    sizeLabel = "Video",
                    uriString = pendingVideoUri.toString(),
                    isVideo = true
                )
            )
        }
    }

    fun launchCameraCapture(isVideo: Boolean) {
        val dir = File(context.cacheDir, "captures").apply { mkdirs() }
        val file = File(dir, if (isVideo) "greenify_video.mp4" else "greenify_photo.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        if (isVideo) {
            pendingVideoUri = uri
            captureVideoLauncher.launch(uri)
        } else {
            pendingPhotoUri = uri
            takePictureLauncher.launch(uri)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchCameraCapture(pendingCameraIsVideo)
    }

    fun triggerCamera(isVideo: Boolean) {
        pendingCameraIsVideo = isVideo
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) launchCameraCapture(isVideo)
        else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
    }

    // Zero-permission Android Photo Picker for Gallery
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val mime = context.contentResolver.getType(uri) ?: "image/*"
            val name = queryDisplayName(context, uri) ?: "Media_${System.currentTimeMillis() % 10000}"
            viewModel.addAttachment(
                AttachmentItem(
                    name = name,
                    mimeType = mime,
                    sizeLabel = "Galería",
                    uriString = uri.toString(),
                    isImage = mime.startsWith("image"),
                    isVideo = mime.startsWith("video")
                )
            )
        }
    }

    // Zero-permission SAF Document Picker for Files
    val fileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val mime = context.contentResolver.getType(uri) ?: "application/octet-stream"
            val name = queryDisplayName(context, uri) ?: "Archivo"
            viewModel.addAttachment(
                AttachmentItem(
                    name = name,
                    mimeType = mime,
                    sizeLabel = "Archivo",
                    uriString = uri.toString()
                )
            )
        }
    }

    LaunchedEffect(state.statusBanner) {
        if (state.statusBanner != null) {
            delay(2800)
            viewModel.clearBanner()
        }
    }

    val onSwitchSection: (GreenifySection) -> Unit = { section ->
        motionBlur.triggerTransitionBurst(state.settings.motionBlurLevel.multiplier)
        viewModel.selectSection(section)
        scope.launch { drawerState.close() }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideScreen = maxWidth >= 840.dp

            val mainWorkspace: @Composable () -> Unit = {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Section-specific animated dynamic background (Matrix hacker rain, arcade grid, etc.)
                    SectionDynamicBackground(section = state.activeSection)

                    // Velocity-driven motion blur container
                    MotionBlurSurface(
                        controller = motionBlur,
                        level = state.settings.motionBlurLevel
                    ) {
                        Scaffold(
                            containerColor = Color.Transparent,
                            contentWindowInsets = WindowInsets(0, 0, 0, 0)
                        ) { _ ->
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .statusBarsPadding()
                                    .navigationBarsPadding()
                                    .imePadding()
                            ) {
                                // Top bar
                                GreenifyTopBar(
                                    state = state,
                                    showDrawerButton = !isWideScreen,
                                    onOpenDrawer = { scope.launch { drawerState.open() } },
                                    onOpenModelSheet = { viewModel.setShowModelSheet(true) },
                                    onOpenVoice = { viewModel.setShowVoiceOverlay(true) },
                                    onTogglePreview = { viewModel.toggleLiveCodePanel(!state.showLiveCodePanel) },
                                    onOpenSettings = { viewModel.setShowSettingsScreen(true) },
                                    onClearChat = { viewModel.clearCurrentSectionChat() }
                                )

                                // Main body: side-by-side on wide screens/PC, stacked live panel on mobile
                                if (isWideScreen && state.showLiveCodePanel) {
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        ChatWorkspaceColumn(
                                            state = state,
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight(),
                                            onQuickPrompt = { prompt -> viewModel.sendMessage(prompt) },
                                            onOpenCamera = { isVid -> triggerCamera(isVid) },
                                            onOpenGallery = {
                                                galleryLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                                )
                                            },
                                            onOpenFiles = { fileLauncher.launch(arrayOf("*/*")) },
                                            onReadAloud = { text -> viewModel.readMessageAloud(text) },
                                            onOpenLivePreview = { viewModel.toggleLiveCodePanel(true) }
                                        )
                                        LiveCodePreviewPanel(
                                            code = state.liveCodeContent,
                                            language = state.liveCodeLanguage,
                                            isStreaming = state.isGenerating,
                                            previewMode = state.previewMode,
                                            onPreviewModeChange = { viewModel.setPreviewMode(it) },
                                            onClose = { viewModel.toggleLiveCodePanel(false) },
                                            modifier = Modifier
                                                .weight(1.05f)
                                                .fillMaxHeight()
                                                .padding(vertical = 8.dp)
                                        )
                                    }
                                } else {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                    ) {
                                        ChatWorkspaceColumn(
                                            state = state,
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxWidth(),
                                            onQuickPrompt = { prompt -> viewModel.sendMessage(prompt) },
                                            onOpenCamera = { isVid -> triggerCamera(isVid) },
                                            onOpenGallery = {
                                                galleryLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                                )
                                            },
                                            onOpenFiles = { fileLauncher.launch(arrayOf("*/*")) },
                                            onReadAloud = { text -> viewModel.readMessageAloud(text) },
                                            onOpenLivePreview = { viewModel.toggleLiveCodePanel(true) }
                                        )

                                        AnimatedVisibility(
                                            visible = state.showLiveCodePanel,
                                            enter = slideInVertically { it / 2 } + fadeIn(spring(stiffness = Spring.StiffnessMediumLow)),
                                            exit = slideOutVertically { it / 2 } + fadeOut()
                                        ) {
                                            LiveCodePreviewPanel(
                                                code = state.liveCodeContent,
                                                language = state.liveCodeLanguage,
                                                isStreaming = state.isGenerating,
                                                previewMode = state.previewMode,
                                                onPreviewModeChange = { viewModel.setPreviewMode(it) },
                                                onClose = { viewModel.toggleLiveCodePanel(false) },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 270.dp, max = 360.dp)
                                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                // Status toast pill
                                AnimatedVisibility(visible = state.statusBanner != null) {
                                    state.statusBanner?.let { banner ->
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(99.dp),
                                                color = EmeraldSurfaceHigh,
                                                border = BorderStroke(1.dp, LimeElectric.copy(alpha = 0.4f))
                                            ) {
                                                Text(
                                                    text = banner,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = LimeElectric,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                // Minimalist composer bar + active model footer
                                GreenifyComposerBar(
                                    text = inputText,
                                    onTextChange = { inputText = it },
                                    placeholder = state.activeSection.placeholder,
                                    attachments = state.pendingAttachments,
                                    isGenerating = state.isGenerating,
                                    effectiveModelName = state.effectiveModelName,
                                    isUnlimited = state.isUnlimited,
                                    guestMessageCount = state.guestMessageCount,
                                    maxGuestMessages = state.maxGuestMessages,
                                    onRemoveAttachment = { viewModel.removeAttachment(it) },
                                    onOpenGallery = {
                                        galleryLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                        )
                                    },
                                    onOpenVoice = { viewModel.setShowVoiceOverlay(true) },
                                    onOpenModelSheet = { viewModel.setShowModelSheet(true) },
                                    onOpenAuthGate = { viewModel.setShowAuthGateDialog(true) },
                                    onSend = {
                                        if (state.hasReachedGuestLimit) {
                                            viewModel.setShowAuthGateDialog(true)
                                        } else {
                                            viewModel.sendMessage(inputText)
                                            inputText = ""
                                        }
                                    },
                                    onStop = { viewModel.stopGeneration() }
                                )
                            }
                        }
                    }
                }
            }

            if (isWideScreen) {
                Row(modifier = Modifier.fillMaxSize()) {
                    GreenifySidebarContent(
                        state = state,
                        onSelectSection = onSwitchSection,
                        onOpenModelSheet = { viewModel.setShowModelSheet(true) },
                        onOpenSettings = { viewModel.setShowSettingsScreen(true) },
                        modifier = Modifier
                            .width(260.dp)
                            .fillMaxHeight()
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        mainWorkspace()
                    }
                }
            } else {
                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        ModalDrawerSheet(
                            drawerContainerColor = EmeraldDeepest.copy(alpha = 0.97f),
                            drawerContentColor = LimeTextPrimary,
                            modifier = Modifier.width(290.dp)
                        ) {
                            GreenifySidebarContent(
                                state = state,
                                onSelectSection = onSwitchSection,
                                onOpenModelSheet = { viewModel.setShowModelSheet(true) },
                                onOpenSettings = {
                                    scope.launch { drawerState.close() }
                                    viewModel.setShowSettingsScreen(true)
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                ) {
                    mainWorkspace()
                }
            }
        }

        // Settings full screen overlay
        AnimatedVisibility(
            visible = state.showSettingsScreen,
            enter = fadeIn(tween(220)) + slideInVertically { it / 16 },
            exit = fadeOut(tween(180))
        ) {
            GreenifySettingsScreen(
                settings = state.settings,
                isSpeaking = isSpeaking,
                speakingVoiceId = speakingVoiceId,
                isLiveCloudAiConnected = state.isLiveCloudAiConnected,
                isUnlimited = state.isUnlimited,
                guestMessageCount = state.guestMessageCount,
                maxGuestMessages = state.maxGuestMessages,
                signedInUserEmail = state.signedInUserEmail,
                signedInUserName = state.signedInUserName,
                onOpenSignIn = { viewModel.setShowAuthGateDialog(true) },
                onBack = { viewModel.setShowSettingsScreen(false) },
                onUpdateBlur = { viewModel.updateMotionBlur(it) },
                onSelectVoice = { viewModel.selectVoice(it) },
                onTestVoice = { viewModel.testVoice(it) },
                onStopVoice = { viewModel.voiceEngine.stop() },
                onToggleNotifications = { viewModel.setNotificationsEnabled(it) },
                onChangeThreshold = { viewModel.setNotificationThreshold(it) },
                onSendTestNotification = { viewModel.sendTestNotification() },
                onToggleAutoSpeak = { viewModel.setAutoSpeak(it) },
                onToggleThinkingTimer = { viewModel.setShowThinkingTimer(it) }
            )
        }

        // Dedicated voice chat studio overlay
        AnimatedVisibility(
            visible = state.showVoiceOverlay,
            enter = fadeIn(tween(240)),
            exit = fadeOut(tween(200))
        ) {
            VoiceChatOverlay(
                selectedVoice = state.activeVoice,
                isSpeaking = isSpeaking,
                speakingVoiceId = speakingVoiceId,
                isListening = state.isListeningVoice,
                isGenerating = state.isGenerating,
                transcript = state.voiceTranscript,
                modelName = state.effectiveModelName,
                onListeningChange = { listening, heard -> viewModel.setVoiceListening(listening, heard) },
                onSelectVoice = { viewModel.selectVoice(it) },
                onTestVoice = { viewModel.testVoice(it) },
                onSendVoicePrompt = { prompt -> viewModel.sendMessage(prompt, speakReplyOverride = true) },
                onStopSpeaking = { viewModel.voiceEngine.stop() },
                onDismiss = { viewModel.setShowVoiceOverlay(false) }
            )
        }

        // Model selector bottom sheet
        if (state.showModelSheet) {
            ModelPickerBottomSheet(
                selectedModel = state.selectedModel,
                resolvedAutoModel = state.lastResolvedModel,
                onSelectModel = { viewModel.selectModel(it) },
                onDismiss = { viewModel.setShowModelSheet(false) }
            )
        }

        // Launch popup for recent update
        if (state.showWhatsNewDialog) {
            RecentUpdateDialog(
                onDismiss = { viewModel.dismissWhatsNewDialog() }
            )
        }

        // Sign-in gate dialog (shown automatically at 10 messages or when tapping account chip)
        if (state.showAuthGateDialog && !state.isUnlimited) {
            AuthLimitDialog(
                reachedLimit = state.hasReachedGuestLimit,
                messageCount = state.guestMessageCount,
                maxMessages = state.maxGuestMessages,
                onAuthSuccess = { viewModel.onAuthSucceeded() },
                onDismiss = { viewModel.setShowAuthGateDialog(false) }
            )
        }
    }
}

@Composable
private fun GreenifyTopBar(
    state: GreenifyUiState,
    showDrawerButton: Boolean,
    onOpenDrawer: () -> Unit,
    onOpenModelSheet: () -> Unit,
    onOpenVoice: () -> Unit,
    onTogglePreview: () -> Unit,
    onOpenSettings: () -> Unit,
    onClearChat: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showDrawerButton) {
            IconButton(
                onClick = onOpenDrawer,
                modifier = Modifier.testTag("open_sections_drawer_button")
            ) {
                Icon(Icons.Rounded.Menu, contentDescription = "Secciones", tint = LimeElectric)
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BrandLeafDot()
                Text(
                    text = if (state.activeSection == GreenifySection.CHAT) "Greenify" else state.activeSection.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = LimeTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = state.effectiveModelName,
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldMint,
                modifier = Modifier
                    .clickable { onOpenModelSheet() }
                    .testTag("top_model_chip"),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (state.liveCodeContent.isNotEmpty() ||
            state.activeSection == GreenifySection.CODING ||
            state.activeSection == GreenifySection.GAMES ||
            state.activeSection == GreenifySection.APPS
        ) {
            IconButton(
                onClick = onTogglePreview,
                modifier = Modifier.testTag("toggle_code_preview_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Code,
                    contentDescription = "Vista previa de código",
                    tint = if (state.showLiveCodePanel) LimeElectric else LimeTextSoft
                )
            }
        }
        IconButton(
            onClick = onOpenVoice,
            modifier = Modifier.testTag("open_voice_chat_button")
        ) {
            Icon(Icons.Rounded.GraphicEq, contentDescription = "Chat de voz", tint = LimeElectric)
        }
        if (state.sectionMessages.isNotEmpty()) {
            IconButton(
                onClick = onClearChat,
                modifier = Modifier.testTag("clear_section_chat_button")
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Limpiar chat", tint = LimeTextSoft)
            }
        }
        IconButton(
            onClick = onOpenSettings,
            modifier = Modifier.testTag("open_settings_button")
        ) {
            Icon(Icons.Rounded.Settings, contentDescription = "Configuración", tint = LimeTextSoft)
        }
    }
}

@Composable
private fun GreenifySidebarContent(
    state: GreenifyUiState,
    onSelectSection: (GreenifySection) -> Unit,
    onOpenModelSheet: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(EmeraldDeepest.copy(alpha = 0.96f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(LimeElectric),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = LimeInk, modifier = Modifier.size(19.dp))
            }
            Column {
                Text(
                    text = "Greenify",
                    style = MaterialTheme.typography.headlineMedium,
                    color = LimeTextPrimary
                )
                Text(
                    text = "Gratis · Sin límites",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldMint
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = EmeraldBorderSubtle)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(GreenifySection.entries, key = { it.id }) { section ->
                val selected = section == state.activeSection
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) EmeraldSurfaceHigh else Color.Transparent,
                    border = if (selected) BorderStroke(1.dp, LimeElectric.copy(alpha = 0.4f)) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectSection(section) }
                        .testTag("section_item_${section.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (selected) section.selectedIcon else section.icon,
                            contentDescription = null,
                            tint = if (selected) LimeElectric else LimeTextSoft,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = section.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (selected) LimeElectric else LimeTextPrimary
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = EmeraldBorderSubtle)
        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = EmeraldSurface.copy(alpha = 0.8f),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenSettings() }
                .testTag("sidebar_settings_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Settings, contentDescription = null, tint = LimeTextSoft, modifier = Modifier.size(19.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text("Configuración", style = MaterialTheme.typography.titleSmall, color = LimeTextPrimary)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Active model name ALWAYS shown last in the sections list as requested
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = LimeElectric.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, LimeElectric.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenModelSheet() }
                .testTag("sidebar_active_model_badge")
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Text(
                    text = "MODELO EN USO",
                    style = MaterialTheme.typography.labelSmall,
                    color = LimeTextMuted
                )
                Text(
                    text = state.effectiveModelName,
                    style = MaterialTheme.typography.labelLarge,
                    color = LimeElectric,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ChatWorkspaceColumn(
    state: GreenifyUiState,
    modifier: Modifier = Modifier,
    onQuickPrompt: (String) -> Unit,
    onOpenCamera: (Boolean) -> Unit,
    onOpenGallery: () -> Unit,
    onOpenFiles: () -> Unit,
    onReadAloud: (String) -> Unit,
    onOpenLivePreview: () -> Unit
) {
    val listState = rememberLazyListState()
    val sectionMessages = state.sectionMessages

    LaunchedEffect(sectionMessages.size, state.isGenerating) {
        if (sectionMessages.isNotEmpty()) {
            listState.animateScrollToItem(sectionMessages.lastIndex)
        }
    }

    AnimatedContent(
        targetState = state.activeSection,
        transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
        label = "section_content_transition",
        modifier = modifier
    ) { section ->
        val msgs = state.messages.filter { it.section == section }
        if (msgs.isEmpty()) {
            // Calm minimalist empty state centered in emerald canvas
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                contentPadding = PaddingValues(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(EmeraldSurface.copy(alpha = 0.88f))
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = section.selectedIcon,
                            contentDescription = null,
                            tint = LimeElectric,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (section == GreenifySection.CHAT) "¿En qué te ayudo hoy?" else section.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = LimeTextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = section.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = LimeTextSoft,
                        textAlign = TextAlign.Center
                    )

                    if (!state.isLiveCloudAiConnected) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = EmeraldDeepest.copy(alpha = 0.78f),
                            border = BorderStroke(1.dp, EmeraldBorder)
                        ) {
                            Text(
                                text = "Modo vista previa · respuestas de muestra hasta activar Firebase IA",
                                style = MaterialTheme.typography.labelSmall,
                                color = LimeTextSoft,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // Dedicated hardware action buttons for Camera / Gallery / Files sections
                    if (section == GreenifySection.CAMERA || section == GreenifySection.GALLERY || section == GreenifySection.FILES) {
                        Spacer(modifier = Modifier.height(20.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            when (section) {
                                GreenifySection.CAMERA -> {
                                    ActionTileButton("Tomar foto", Icons.Rounded.CameraAlt, "take_photo_button") {
                                        onOpenCamera(false)
                                    }
                                    ActionTileButton("Grabar video", Icons.Rounded.Videocam, "record_video_button") {
                                        onOpenCamera(true)
                                    }
                                }
                                GreenifySection.GALLERY -> {
                                    ActionTileButton("Abrir galería", Icons.Rounded.PhotoLibrary, "open_gallery_button") {
                                        onOpenGallery()
                                    }
                                }
                                GreenifySection.FILES -> {
                                    ActionTileButton("Elegir archivo", Icons.Rounded.FolderOpen, "open_file_button") {
                                        onOpenFiles()
                                    }
                                }
                                else -> {}
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.widthIn(max = 560.dp)
                    ) {
                        section.quickPrompts.forEachIndexed { idx, prompt ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = EmeraldSurface.copy(alpha = 0.78f),
                                border = BorderStroke(1.dp, EmeraldBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onQuickPrompt(prompt) }
                                    .testTag("quick_prompt_$idx")
                            ) {
                                Text(
                                    text = prompt,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = LimeTextPrimary,
                                    modifier = Modifier.padding(horizontal = 15.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 14.dp)
            ) {
                items(msgs, key = { it.id }) { msg ->
                    ChatMessageCard(
                        message = msg,
                        showThinkingTimer = state.settings.showThinkingTimer,
                        liveTimerSeconds = state.currentThinkingSeconds,
                        onReadAloud = onReadAloud,
                        onOpenLivePreview = onOpenLivePreview
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionTileButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = LimeElectric,
        modifier = Modifier
            .clickable { onClick() }
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = LimeInk, modifier = Modifier.size(19.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = LimeInk)
        }
    }
}

@Composable
private fun GreenifyComposerBar(
    text: String,
    onTextChange: (String) -> Unit,
    placeholder: String,
    attachments: List<AttachmentItem>,
    isGenerating: Boolean,
    effectiveModelName: String,
    isUnlimited: Boolean,
    guestMessageCount: Int,
    maxGuestMessages: Int,
    onRemoveAttachment: (String) -> Unit,
    onOpenGallery: () -> Unit,
    onOpenVoice: () -> Unit,
    onOpenModelSheet: () -> Unit,
    onOpenAuthGate: () -> Unit,
    onSend: () -> Unit,
    onStop: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(EmeraldDeepest.copy(alpha = 0.72f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (attachments.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
            ) {
                items(attachments, key = { it.id }) { att ->
                    AttachmentChip(item = att, onRemove = { onRemoveAttachment(att.id) })
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = EmeraldSurface.copy(alpha = 0.90f),
            border = BorderStroke(1.dp, EmeraldBorder),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onOpenGallery,
                    modifier = Modifier.testTag("composer_gallery_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoLibrary,
                        contentDescription = "Adjuntar desde galería",
                        tint = LimeTextSoft,
                        modifier = Modifier.size(20.dp)
                    )
                }

                OutlinedTextField(
                    value = text,
                    onValueChange = onTextChange,
                    placeholder = {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = LimeTextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedTextColor = LimeTextPrimary,
                        unfocusedTextColor = LimeTextPrimary,
                        cursorColor = LimeElectric
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { if (!isGenerating) onSend() }),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("composer_text_input")
                )

                IconButton(
                    onClick = onOpenVoice,
                    modifier = Modifier.testTag("composer_voice_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = "Chat de voz",
                        tint = LimeElectric,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = if (isGenerating) EmeraldSurfaceHigh else LimeElectric,
                    modifier = Modifier
                        .size(48.dp)
                        .clickable {
                            if (isGenerating) onStop() else onSend()
                        }
                        .testTag("composer_send_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isGenerating) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.Send,
                            contentDescription = if (isGenerating) "Detener" else "Enviar",
                            tint = if (isGenerating) LimeElectric else LimeInk,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = effectiveModelName,
                style = MaterialTheme.typography.labelSmall,
                color = LimeTextMuted,
                modifier = Modifier
                    .clickable { onOpenModelSheet() }
                    .testTag("footer_active_model_label")
            )
            Text(
                text = "·",
                style = MaterialTheme.typography.labelSmall,
                color = LimeTextMuted
            )
            Text(
                text = if (isUnlimited) {
                    "Ilimitado"
                } else {
                    "$guestMessageCount/$maxGuestMessages gratis"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (!isUnlimited && guestMessageCount >= maxGuestMessages) LimeElectric else EmeraldMint,
                modifier = Modifier
                    .clickable { if (!isUnlimited) onOpenAuthGate() }
                    .testTag("footer_message_counter_label")
            )
        }
    }
}

private fun queryDisplayName(context: android.content.Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
    }.getOrNull()
}
