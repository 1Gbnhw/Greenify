package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiRepository
import com.example.data.FirebaseAiRepository
import com.example.data.GreenifyNotifier
import com.example.data.VoiceEngine
import com.example.model.AttachmentItem
import com.example.model.ChatMessage
import com.example.model.GreenifyModel
import com.example.model.GreenifySection
import com.example.model.GreenifySettings
import com.example.model.GreenifyVoices
import com.example.model.MotionBlurLevel
import com.example.model.PreviewMode
import com.example.model.VoiceProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GreenifyUiState(
    val activeSection: GreenifySection = GreenifySection.CHAT,
    val selectedModel: GreenifyModel = GreenifyModel.AUTO,
    val lastResolvedModel: GreenifyModel = GreenifyModel.BROTE_FLASH,
    val messages: List<ChatMessage> = emptyList(),
    val pendingAttachments: List<AttachmentItem> = emptyList(),
    val isGenerating: Boolean = false,
    val currentThinkingSeconds: Float = 0f,
    val currentThinkingNote: String = "",
    val liveCodeLanguage: String = "html",
    val liveCodeContent: String = "",
    val showLiveCodePanel: Boolean = false,
    val previewMode: PreviewMode = PreviewMode.SPLIT,
    val settings: GreenifySettings = GreenifySettings(),
    val isLiveCloudAiConnected: Boolean = false,
    val showVoiceOverlay: Boolean = false,
    val showSettingsScreen: Boolean = false,
    val showModelSheet: Boolean = false,
    val isListeningVoice: Boolean = false,
    val voiceTranscript: String = "",
    val statusBanner: String? = null,
    val guestMessageCount: Int = 0,
    val maxGuestMessages: Int = MAX_GUEST_MESSAGES,
    val signedInUserEmail: String? = null,
    val signedInUserName: String? = null,
    val showWhatsNewDialog: Boolean = true,
    val showAuthGateDialog: Boolean = false
) {
    val isUnlimited: Boolean
        get() = !signedInUserEmail.isNullOrBlank() || !signedInUserName.isNullOrBlank()

    val hasReachedGuestLimit: Boolean
        get() = !isUnlimited && guestMessageCount >= maxGuestMessages

    val activeVoice: VoiceProfile
        get() = GreenifyVoices.firstOrNull { it.id == settings.selectedVoiceId } ?: GreenifyVoices.first()

    val effectiveModelName: String
        get() = if (selectedModel == GreenifyModel.AUTO) {
            "Auto · ${lastResolvedModel.displayName}"
        } else {
            selectedModel.displayName
        }

    val sectionMessages: List<ChatMessage>
        get() = messages.filter { it.section == activeSection }
}

const val MAX_GUEST_MESSAGES = 10

class GreenifyViewModel(application: Application) : AndroidViewModel(application) {
    private val aiRepository: AiRepository = FirebaseAiRepository(application)
    private val prefs = application.getSharedPreferences("greenify_prefs", Context.MODE_PRIVATE)
    val voiceEngine = VoiceEngine(application)
    private val firebaseAuth: FirebaseAuth = Firebase.auth

    private val _uiState = MutableStateFlow(
        GreenifyUiState(
            settings = loadSettings(),
            isLiveCloudAiConnected = aiRepository.isLiveCloudConnected,
            guestMessageCount = prefs.getInt("guest_msg_count", 0),
            signedInUserEmail = firebaseAuth.currentUser?.email,
            signedInUserName = firebaseAuth.currentUser?.displayName,
            showWhatsNewDialog = true
        )
    )
    val uiState: StateFlow<GreenifyUiState> = _uiState.asStateFlow()

    private val authStateListener = FirebaseAuth.AuthStateListener { auth ->
        val user = auth.currentUser
        _uiState.update {
            it.copy(
                signedInUserEmail = user?.email,
                signedInUserName = user?.displayName,
                showAuthGateDialog = if (user != null) false else it.showAuthGateDialog
            )
        }
    }

    private var generationJob: Job? = null
    private var timerJob: Job? = null

    init {
        GreenifyNotifier.ensureChannel(application)
        firebaseAuth.addAuthStateListener(authStateListener)
    }

    private fun loadSettings(): GreenifySettings {
        val blurName = prefs.getString("blur_level", MotionBlurLevel.DYNAMIC.name)
        val blur = runCatching { MotionBlurLevel.valueOf(blurName ?: "") }
            .getOrDefault(MotionBlurLevel.DYNAMIC)
        return GreenifySettings(
            notificationsEnabled = prefs.getBoolean("notif_enabled", false),
            longResponseThresholdSec = prefs.getInt("notif_threshold", 4),
            motionBlurLevel = blur,
            selectedVoiceId = prefs.getString("voice_id", "selva") ?: "selva",
            autoSpeakReplies = prefs.getBoolean("auto_speak", false),
            calmTypographyEnabled = prefs.getBoolean("calm_typo", true),
            showThinkingTimer = prefs.getBoolean("show_timer", true)
        )
    }

    private fun saveSettings(settings: GreenifySettings) {
        prefs.edit()
            .putBoolean("notif_enabled", settings.notificationsEnabled)
            .putInt("notif_threshold", settings.longResponseThresholdSec)
            .putString("blur_level", settings.motionBlurLevel.name)
            .putString("voice_id", settings.selectedVoiceId)
            .putBoolean("auto_speak", settings.autoSpeakReplies)
            .putBoolean("calm_typo", settings.calmTypographyEnabled)
            .putBoolean("show_timer", settings.showThinkingTimer)
            .apply()
    }

    fun selectSection(section: GreenifySection) {
        val shouldOpenCode = section == GreenifySection.CODING ||
            section == GreenifySection.GAMES ||
            section == GreenifySection.APPS
        val resolved = if (_uiState.value.selectedModel == GreenifyModel.AUTO) {
            GreenifyModel.resolveAuto(section, "")
        } else {
            _uiState.value.selectedModel
        }
        _uiState.update {
            it.copy(
                activeSection = section,
                lastResolvedModel = resolved,
                showLiveCodePanel = shouldOpenCode && it.liveCodeContent.isNotEmpty(),
                showSettingsScreen = false
            )
        }
    }

    fun selectModel(model: GreenifyModel) {
        val resolved = if (model == GreenifyModel.AUTO) {
            GreenifyModel.resolveAuto(_uiState.value.activeSection, "")
        } else {
            model
        }
        _uiState.update {
            it.copy(
                selectedModel = model,
                lastResolvedModel = resolved,
                showModelSheet = false
            )
        }
    }

    fun setShowModelSheet(show: Boolean) {
        _uiState.update { it.copy(showModelSheet = show) }
    }

    fun setShowSettingsScreen(show: Boolean) {
        _uiState.update { it.copy(showSettingsScreen = show) }
    }

    fun dismissWhatsNewDialog() {
        _uiState.update { it.copy(showWhatsNewDialog = false) }
    }

    fun setShowAuthGateDialog(show: Boolean) {
        _uiState.update { it.copy(showAuthGateDialog = show) }
    }

    fun onAuthSucceeded() {
        val user = firebaseAuth.currentUser
        _uiState.update {
            it.copy(
                signedInUserEmail = user?.email,
                signedInUserName = user?.displayName,
                showAuthGateDialog = false,
                statusBanner = "Cuenta conectada · Mensajes ilimitados"
            )
        }
    }

    private fun incrementGuestCount() {
        if (_uiState.value.isUnlimited) return
        val next = (_uiState.value.guestMessageCount + 1).coerceAtMost(MAX_GUEST_MESSAGES)
        prefs.edit().putInt("guest_msg_count", next).apply()
        _uiState.update {
            it.copy(
                guestMessageCount = next,
                showAuthGateDialog = if (next >= MAX_GUEST_MESSAGES) true else it.showAuthGateDialog
            )
        }
    }

    fun setShowVoiceOverlay(show: Boolean) {
        if (!show) {
            voiceEngine.stop()
        }
        _uiState.update { it.copy(showVoiceOverlay = show, isListeningVoice = false) }
    }

    fun setVoiceListening(listening: Boolean, transcript: String = _uiState.value.voiceTranscript) {
        _uiState.update { it.copy(isListeningVoice = listening, voiceTranscript = transcript) }
    }

    fun setPreviewMode(mode: PreviewMode) {
        _uiState.update { it.copy(previewMode = mode) }
    }

    fun toggleLiveCodePanel(visible: Boolean) {
        _uiState.update { it.copy(showLiveCodePanel = visible) }
    }

    fun addAttachment(item: AttachmentItem) {
        _uiState.update {
            it.copy(
                pendingAttachments = it.pendingAttachments + item,
                statusBanner = "Adjunto listo: ${item.name}"
            )
        }
    }

    fun removeAttachment(id: String) {
        _uiState.update {
            it.copy(pendingAttachments = it.pendingAttachments.filterNot { att -> att.id == id })
        }
    }

    fun clearBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    fun clearCurrentSectionChat() {
        val current = _uiState.value.activeSection
        generationJob?.cancel()
        timerJob?.cancel()
        _uiState.update {
            it.copy(
                messages = it.messages.filterNot { msg -> msg.section == current },
                isGenerating = false,
                currentThinkingSeconds = 0f,
                liveCodeContent = if (current == GreenifySection.CODING || current == GreenifySection.GAMES || current == GreenifySection.APPS) "" else it.liveCodeContent,
                showLiveCodePanel = false
            )
        }
    }

    fun updateMotionBlur(level: MotionBlurLevel) {
        updateSettings { it.copy(motionBlurLevel = level) }
    }

    fun selectVoice(voiceId: String) {
        updateSettings { it.copy(selectedVoiceId = voiceId) }
    }

    fun testVoice(profile: VoiceProfile) {
        selectVoice(profile.id)
        voiceEngine.speak(profile.samplePhrase, profile)
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        updateSettings { it.copy(notificationsEnabled = enabled) }
    }

    fun setNotificationThreshold(seconds: Int) {
        updateSettings { it.copy(longResponseThresholdSec = seconds.coerceIn(2, 30)) }
    }

    fun setAutoSpeak(enabled: Boolean) {
        updateSettings { it.copy(autoSpeakReplies = enabled) }
    }

    fun setShowThinkingTimer(enabled: Boolean) {
        updateSettings { it.copy(showThinkingTimer = enabled) }
    }

    fun sendTestNotification() {
        GreenifyNotifier.notifyResponseReady(
            getApplication(),
            "Greenify · Listo",
            "Las notificaciones para respuestas largas están activas."
        )
        _uiState.update { it.copy(statusBanner = "Notificación de prueba enviada") }
    }

    private fun updateSettings(transform: (GreenifySettings) -> GreenifySettings) {
        val updated = transform(_uiState.value.settings)
        saveSettings(updated)
        _uiState.update { it.copy(settings = updated) }
    }

    fun sendMessage(rawPrompt: String, speakReplyOverride: Boolean = false) {
        val prompt = rawPrompt.trim()
        val attachments = _uiState.value.pendingAttachments
        if (prompt.isEmpty() && attachments.isEmpty()) return

        if (_uiState.value.hasReachedGuestLimit) {
            _uiState.update { it.copy(showAuthGateDialog = true) }
            return
        }

        incrementGuestCount()

        val effectivePrompt = prompt.ifEmpty { "Analiza el archivo adjunto." }
        val section = _uiState.value.activeSection
        val wasAuto = _uiState.value.selectedModel == GreenifyModel.AUTO
        val resolvedModel = if (wasAuto) {
            GreenifyModel.resolveAuto(section, effectivePrompt)
        } else {
            _uiState.value.selectedModel
        }

        val userMsg = ChatMessage(
            isUser = true,
            text = effectivePrompt,
            section = section,
            modelUsed = resolvedModel,
            wasAutoRouted = wasAuto,
            attachments = attachments
        )
        val assistantMsgId = java.util.UUID.randomUUID().toString()
        val assistantMsg = ChatMessage(
            id = assistantMsgId,
            isUser = false,
            text = "",
            section = section,
            modelUsed = resolvedModel,
            wasAutoRouted = wasAuto,
            isStreaming = true,
            isPreviewPlaceholder = !aiRepository.isLiveCloudConnected
        )

        generationJob?.cancel()
        timerJob?.cancel()
        voiceEngine.stop()

        val startMs = System.currentTimeMillis()
        _uiState.update {
            it.copy(
                messages = it.messages + userMsg + assistantMsg,
                pendingAttachments = emptyList(),
                lastResolvedModel = resolvedModel,
                isGenerating = true,
                currentThinkingSeconds = 0f,
                currentThinkingNote = "Preparando ${resolvedModel.displayName}...",
                liveCodeContent = "",
                showLiveCodePanel = section == GreenifySection.CODING || section == GreenifySection.GAMES || section == GreenifySection.APPS
            )
        }

        timerJob = viewModelScope.launch {
            while (true) {
                delay(100)
                val elapsed = (System.currentTimeMillis() - startMs) / 1000f
                _uiState.update { it.copy(currentThinkingSeconds = elapsed) }
            }
        }

        generationJob = viewModelScope.launch {
            try {
                var finalText = ""
                aiRepository.streamResponse(effectivePrompt, section, resolvedModel, attachments)
                    .collect { chunk ->
                        val elapsed = (System.currentTimeMillis() - startMs) / 1000f
                        finalText = chunk.textSoFar
                        _uiState.update { state ->
                            val updatedMessages = state.messages.map { msg ->
                                if (msg.id == assistantMsgId) {
                                    msg.copy(
                                        text = chunk.textSoFar,
                                        thinkingDurationSec = elapsed,
                                        thinkingSummary = chunk.thinkingSummary,
                                        isStreaming = !chunk.isDone,
                                        liveCodeLanguage = chunk.codeLanguage,
                                        liveCodeContent = chunk.codeSoFar,
                                        sources = chunk.sources,
                                        generatedBitmap = chunk.generatedBitmap ?: msg.generatedBitmap,
                                        errorMessage = chunk.errorMessage,
                                        isPreviewPlaceholder = chunk.isPreviewPlaceholder
                                    )
                                } else msg
                            }
                            state.copy(
                                messages = updatedMessages,
                                currentThinkingNote = chunk.thinkingSummary,
                                liveCodeLanguage = chunk.codeLanguage ?: state.liveCodeLanguage,
                                liveCodeContent = chunk.codeSoFar ?: state.liveCodeContent,
                                showLiveCodePanel = if (chunk.codeSoFar != null) true else state.showLiveCodePanel
                            )
                        }
                    }
                timerJob?.cancel()
                val totalSec = (System.currentTimeMillis() - startMs) / 1000f
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        currentThinkingSeconds = totalSec
                    )
                }

                // Count the AI reply toward the 10-message guest limit
                if (!_uiState.value.isUnlimited) {
                    incrementGuestCount()
                }

                // Trigger notification if enabled and response took >= threshold
                val cfg = _uiState.value.settings
                if (cfg.notificationsEnabled && totalSec >= cfg.longResponseThresholdSec) {
                    GreenifyNotifier.notifyResponseReady(
                        getApplication(),
                        "Greenify · ${resolvedModel.displayName} terminó (${String.format("%.1f", totalSec)}s)",
                        finalText
                    )
                }

                if ((speakReplyOverride || cfg.autoSpeakReplies || _uiState.value.showVoiceOverlay) && finalText.isNotBlank()) {
                    voiceEngine.speak(finalText, _uiState.value.activeVoice)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                timerJob?.cancel()
                _uiState.update { state ->
                    state.copy(
                        isGenerating = false,
                        statusBanner = e.localizedMessage ?: "No se pudo completar la respuesta"
                    )
                }
            }
        }
    }

    fun stopGeneration() {
        generationJob?.cancel()
        timerJob?.cancel()
        _uiState.update { state ->
            state.copy(
                isGenerating = false,
                messages = state.messages.map {
                    if (it.isStreaming) it.copy(isStreaming = false) else it
                }
            )
        }
    }

    fun readMessageAloud(text: String) {
        voiceEngine.speak(text, _uiState.value.activeVoice)
    }

    override fun onCleared() {
        firebaseAuth.removeAuthStateListener(authStateListener)
        voiceEngine.release()
        super.onCleared()
    }
}
