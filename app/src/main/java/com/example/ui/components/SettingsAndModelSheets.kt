package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.GreenifyNotifier
import com.example.data.signOutFromGreenify
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.example.model.GreenifyModel
import com.example.model.GreenifySettings
import com.example.model.GreenifyVoices
import com.example.model.MotionBlurLevel
import com.example.model.VoiceProfile
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldDeepest
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.EmeraldSurfaceHigh
import com.example.ui.theme.LimeElectric
import com.example.ui.theme.LimeInk
import com.example.ui.theme.LimeTextPrimary
import com.example.ui.theme.LimeTextSoft

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModelPickerBottomSheet(
    selectedModel: GreenifyModel,
    resolvedAutoModel: GreenifyModel,
    onSelectModel: (GreenifyModel) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = EmeraldSurface,
        contentColor = LimeTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Modelos de Greenify",
                        style = MaterialTheme.typography.headlineMedium,
                        color = LimeTextPrimary
                    )
                    Text(
                        text = "Todos gratuitos y sin límites de chat",
                        style = MaterialTheme.typography.bodySmall,
                        color = LimeTextSoft
                    )
                }
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = LimeElectric.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, LimeElectric.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "GRATIS",
                        style = MaterialTheme.typography.labelSmall,
                        color = LimeElectric,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(GreenifyModel.entries) { model ->
                    val isSelected = model == selectedModel
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) EmeraldSurfaceHigh else EmeraldDeepest.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, if (isSelected) LimeElectric else EmeraldBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectModel(model) }
                            .testTag("model_option_${model.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) LimeElectric else EmeraldSurfaceHigh),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = if (isSelected) LimeInk else LimeElectric,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = model.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isSelected) LimeElectric else LimeTextPrimary
                                    )
                                    Text(
                                        text = model.speedLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldMint
                                    )
                                }
                                Text(
                                    text = if (model == GreenifyModel.AUTO) {
                                        "${model.description} · Ahora: ${resolvedAutoModel.displayName}"
                                    } else {
                                        model.description
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LimeTextSoft
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Seleccionado",
                                    tint = LimeElectric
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
fun GreenifySettingsScreen(
    settings: GreenifySettings,
    isSpeaking: Boolean,
    speakingVoiceId: String?,
    isLiveCloudAiConnected: Boolean,
    isUnlimited: Boolean,
    guestMessageCount: Int,
    maxGuestMessages: Int,
    signedInUserEmail: String?,
    signedInUserName: String?,
    onOpenSignIn: () -> Unit,
    onBack: () -> Unit,
    onUpdateBlur: (MotionBlurLevel) -> Unit,
    onSelectVoice: (String) -> Unit,
    onTestVoice: (VoiceProfile) -> Unit,
    onStopVoice: () -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onChangeThreshold: (Int) -> Unit,
    onSendTestNotification: () -> Unit,
    onToggleAutoSpeak: (Boolean) -> Unit,
    onToggleThinkingTimer: (Boolean) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        onToggleNotifications(granted)
        if (granted) onSendTestNotification()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EmeraldDeepest)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Volver",
                        tint = LimeElectric
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Configuración",
                    style = MaterialTheme.typography.headlineMedium,
                    color = LimeTextPrimary
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Account & message limit card
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = EmeraldSurface,
                        border = BorderStroke(1.dp, if (isUnlimited) LimeElectric.copy(alpha = 0.45f) else EmeraldBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = if (isUnlimited) "Cuenta conectada · Ilimitado" else "Modo invitado ($guestMessageCount / $maxGuestMessages mensajes)",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isUnlimited) LimeElectric else LimeTextPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (isUnlimited) {
                                    signedInUserEmail ?: signedInUserName ?: "Sesión activa con Google"
                                } else {
                                    "Inicia sesión con Google (Gmail) para chatear sin límites."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = LimeTextSoft
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            if (isUnlimited) {
                                Button(
                                    onClick = {
                                        signOutFromGreenify(credentialManager = credentialManager, scope = scope)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldSurfaceHigh,
                                        contentColor = LimeTextPrimary
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("settings_sign_out_button")
                                ) {
                                    Text("Cerrar sesión")
                                }
                            } else {
                                Button(
                                    onClick = onOpenSignIn,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = LimeElectric,
                                        contentColor = LimeInk
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("settings_sign_in_button")
                                ) {
                                    Text("Iniciar sesión con Google")
                                }
                            }
                        }
                    }
                }

                // Multiplatform + cloud status card
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = EmeraldSurface,
                        border = BorderStroke(1.dp, EmeraldBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Devices, contentDescription = null, tint = LimeElectric)
                                Text(
                                    text = "Compatible con PC · Android · iOS",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = LimeTextPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (isLiveCloudAiConnected) {
                                    "IA en la nube conectada mediante Firebase AI Logic."
                                } else {
                                    "Actualmente en modo vista previa local con respuestas de muestra. Activa Firebase AI Logic para conectar los modelos en vivo."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = LimeTextSoft
                            )
                        }
                    }
                }

                // Motion blur controls
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = EmeraldSurface,
                        border = BorderStroke(1.dp, EmeraldBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.BlurOn, contentDescription = null, tint = LimeElectric)
                                Text(
                                    text = "Desenfoque por movimiento",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = LimeTextPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MotionBlurLevel.entries.forEach { level ->
                                    val selected = settings.motionBlurLevel == level
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) LimeElectric else EmeraldSurfaceHigh,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                            .clickable { onUpdateBlur(level) }
                                            .testTag("blur_level_${level.name.lowercase()}")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = level.label,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) LimeInk else LimeTextPrimary
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = settings.motionBlurLevel.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = LimeTextSoft
                            )
                        }
                    }
                }

                // Notifications for long responses
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = EmeraldSurface,
                        border = BorderStroke(1.dp, EmeraldBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = LimeElectric)
                                    Column {
                                        Text(
                                            text = "Notificar respuestas largas",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = LimeTextPrimary
                                        )
                                        Text(
                                            text = "Te avisa si Greenify tarda más de ${settings.longResponseThresholdSec}s",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = LimeTextSoft
                                        )
                                    }
                                }
                                Switch(
                                    checked = settings.notificationsEnabled,
                                    onCheckedChange = { enable ->
                                        if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !GreenifyNotifier.hasPermission(context)) {
                                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            onToggleNotifications(enable)
                                        }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = LimeInk,
                                        checkedTrackColor = LimeElectric
                                    ),
                                    modifier = Modifier.testTag("notifications_switch")
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Slider(
                                value = settings.longResponseThresholdSec.toFloat(),
                                onValueChange = { onChangeThreshold(it.toInt()) },
                                valueRange = 2f..20f,
                                colors = SliderDefaults.colors(
                                    thumbColor = LimeElectric,
                                    activeTrackColor = LimeElectric
                                )
                            )
                            Button(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !GreenifyNotifier.hasPermission(context)) {
                                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        onSendTestNotification()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldSurfaceHigh,
                                    contentColor = LimeElectric
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("test_notification_button")
                            ) {
                                Text("Probar notificación")
                            }
                        }
                    }
                }

                // Voice studio with voice tests
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = EmeraldSurface,
                        border = BorderStroke(1.dp, EmeraldBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = LimeElectric)
                                Text(
                                    text = "Voces y pruebas de audio",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = LimeTextPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            GreenifyVoices.forEach { voice ->
                                val selected = voice.id == settings.selectedVoiceId
                                val playing = speakingVoiceId == voice.id && isSpeaking
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) EmeraldSurfaceHigh else EmeraldDeepest.copy(alpha = 0.6f))
                                        .clickable { onSelectVoice(voice.id) }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = voice.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (selected) LimeElectric else LimeTextPrimary
                                        )
                                        Text(
                                            text = voice.tone,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = LimeTextSoft
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (playing) LimeElectric else EmeraldSurface,
                                        modifier = Modifier
                                            .clickable {
                                                if (playing) onStopVoice() else onTestVoice(voice)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = if (playing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                                contentDescription = "Probar ${voice.name}",
                                                tint = if (playing) LimeInk else LimeElectric,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (playing) "Parar" else "Probar",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (playing) LimeInk else LimeTextPrimary
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Leer respuestas en voz alta automáticamente",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = LimeTextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = settings.autoSpeakReplies,
                                    onCheckedChange = onToggleAutoSpeak,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = LimeInk,
                                        checkedTrackColor = LimeElectric
                                    )
                                )
                            }
                        }
                    }
                }

                // Calm experience toggle
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = EmeraldSurface,
                        border = BorderStroke(1.dp, EmeraldBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Timer, contentDescription = null, tint = LimeElectric)
                                Column {
                                    Text(
                                        text = "Temporizador de trabajo (estilo Claude)",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = LimeTextPrimary
                                    )
                                    Text(
                                        text = "Muestra cuántos segundos estuvo pensando Greenify",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LimeTextSoft
                                    )
                                }
                            }
                            Switch(
                                checked = settings.showThinkingTimer,
                                onCheckedChange = onToggleThinkingTimer,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = LimeInk,
                                    checkedTrackColor = LimeElectric
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
