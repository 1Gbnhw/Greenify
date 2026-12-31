package com.example.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.model.GreenifyVoices
import com.example.model.VoiceProfile
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldDeepest
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.EmeraldSurfaceHigh
import com.example.ui.theme.LimeElectric
import com.example.ui.theme.LimeInk
import com.example.ui.theme.LimeTextMuted
import com.example.ui.theme.LimeTextPrimary
import com.example.ui.theme.LimeTextSoft
import java.util.Locale

@Composable
fun VoiceChatOverlay(
    selectedVoice: VoiceProfile,
    isSpeaking: Boolean,
    speakingVoiceId: String?,
    isListening: Boolean,
    isGenerating: Boolean,
    transcript: String,
    modelName: String,
    onListeningChange: (Boolean, String) -> Unit,
    onSelectVoice: (String) -> Unit,
    onTestVoice: (VoiceProfile) -> Unit,
    onSendVoicePrompt: (String) -> Unit,
    onStopSpeaking: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var micNotice by remember { mutableStateOf<String?>(null) }
    var quickText by remember { mutableStateOf("") }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    DisposableEffect(speechRecognizer) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                micNotice = null
                onListeningChange(true, "Escuchando...")
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                onListeningChange(false, transcript)
            }

            override fun onError(error: Int) {
                onListeningChange(false, "")
                micNotice = "No se detectó voz. Puedes escribir abajo o volver a tocar el micrófono."
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val heard = matches?.firstOrNull().orEmpty()
                onListeningChange(false, heard)
                if (heard.isNotBlank()) {
                    onSendVoicePrompt(heard)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val heard = matches?.firstOrNull().orEmpty()
                if (heard.isNotBlank()) onListeningChange(true, heard)
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        onDispose {
            speechRecognizer?.destroy()
        }
    }

    fun startListening() {
        val recognizer = speechRecognizer
        if (recognizer == null) {
            micNotice = "El reconocimiento de voz no está disponible en este dispositivo; usa el campo de texto."
            return
        }
        onStopSpeaking()
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale("es", "ES"))
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        recognizer.startListening(intent)
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startListening()
        else micNotice = "Activa el permiso de micrófono para hablar con Greenify."
    }

    val pulse = rememberInfiniteTransition(label = "voice_orb")
    val orbScale by pulse.animateFloat(
        initialValue = 0.90f,
        targetValue = if (isListening || isSpeaking) 1.18f else 1.02f,
        animationSpec = infiniteRepeatable(
            tween(if (isListening || isSpeaking) 540 else 1800, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "orb_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF04130B), Color(0xFF092417), Color(0xFF04120A))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Chat de voz",
                        style = MaterialTheme.typography.headlineMedium,
                        color = LimeTextPrimary
                    )
                    Text(
                        text = "Voz: ${selectedVoice.name} · $modelName",
                        style = MaterialTheme.typography.labelSmall,
                        color = LimeTextSoft
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_voice_overlay_button")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar chat de voz", tint = LimeElectric)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Glowing lime breathing orb
            Box(
                modifier = Modifier
                    .size(210.dp)
                    .clickable {
                        if (isSpeaking) {
                            onStopSpeaking()
                        } else if (isListening) {
                            speechRecognizer?.stopListening()
                            onListeningChange(false, transcript)
                        } else {
                            val hasMic = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasMic) startListening()
                            else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                    .testTag("voice_orb_button"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val r = (size.minDimension / 2f) * 0.72f * orbScale
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                LimeElectric.copy(alpha = if (isListening || isSpeaking) 0.42f else 0.22f),
                                EmeraldMint.copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            center = Offset(size.width / 2, size.height / 2),
                            radius = r * 1.45f
                        ),
                        radius = r * 1.45f
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(LimeElectric, EmeraldMint.copy(alpha = 0.65f)),
                            center = Offset(size.width / 2, size.height / 2),
                            radius = r * 0.72f
                        ),
                        radius = r * 0.72f
                    )
                }
                Icon(
                    imageVector = when {
                        isSpeaking -> Icons.Rounded.VolumeUp
                        isListening -> Icons.Rounded.Stop
                        else -> Icons.Rounded.Mic
                    },
                    contentDescription = "Hablar con Greenify",
                    tint = LimeInk,
                    modifier = Modifier.size(46.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = when {
                    isListening -> "Escuchando tu voz..."
                    isGenerating -> "Pensando tranquilamente..."
                    isSpeaking -> "${selectedVoice.name} está hablando..."
                    else -> "Toca el orbe para hablar o elige una voz"
                },
                style = MaterialTheme.typography.titleMedium,
                color = LimeTextPrimary,
                textAlign = TextAlign.Center
            )
            if (transcript.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "\"$transcript\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LimeTextSoft,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            if (micNotice != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = micNotice!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = LimeElectric,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Voice selector with real "Probar" audio previews
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Voces disponibles (toca Probar)",
                    style = MaterialTheme.typography.labelLarge,
                    color = LimeTextSoft
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(horizontal = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(GreenifyVoices, key = { it.id }) { voice ->
                    val isSelected = voice.id == selectedVoice.id
                    val isPlayingThis = speakingVoiceId == voice.id && isSpeaking
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSelected) EmeraldSurfaceHigh else EmeraldSurface.copy(alpha = 0.85f),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) LimeElectric else EmeraldBorder
                        ),
                        modifier = Modifier
                            .width(142.dp)
                            .clickable { onSelectVoice(voice.id) }
                            .testTag("voice_card_${voice.id}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = voice.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isSelected) LimeElectric else LimeTextPrimary
                            )
                            Text(
                                text = voice.tone,
                                style = MaterialTheme.typography.bodySmall,
                                color = LimeTextSoft,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isPlayingThis) LimeElectric else EmeraldDeepest,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(36.dp)
                                    .clickable {
                                        if (isPlayingThis) onStopSpeaking() else onTestVoice(voice)
                                    }
                                    .testTag("test_voice_${voice.id}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingThis) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        contentDescription = "Probar voz ${voice.name}",
                                        tint = if (isPlayingThis) LimeInk else LimeElectric,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isPlayingThis) "Detener" else "Probar",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isPlayingThis) LimeInk else LimeTextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Fallback typed prompt inside voice mode
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = quickText,
                    onValueChange = { quickText = it },
                    placeholder = { Text("O escribe para escuchar la respuesta...", color = LimeTextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LimeElectric,
                        unfocusedBorderColor = EmeraldBorder,
                        focusedTextColor = LimeTextPrimary,
                        unfocusedTextColor = LimeTextPrimary,
                        focusedContainerColor = EmeraldSurface.copy(alpha = 0.85f),
                        unfocusedContainerColor = EmeraldSurface.copy(alpha = 0.7f),
                        cursorColor = LimeElectric
                    ),
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = CircleShape,
                    color = LimeElectric,
                    modifier = Modifier
                        .size(50.dp)
                        .clickable {
                            if (quickText.isNotBlank()) {
                                onSendVoicePrompt(quickText)
                                quickText = ""
                            }
                        }
                        .testTag("voice_send_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = "Enviar y hablar", tint = LimeInk)
                    }
                }
            }
        }
    }
}
