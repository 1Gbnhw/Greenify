package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AttachmentItem
import com.example.model.ChatMessage
import com.example.model.cleanProse
import com.example.ui.theme.CoralAlert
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
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatMessageCard(
    message: ChatMessage,
    showThinkingTimer: Boolean,
    liveTimerSeconds: Float,
    onReadAloud: (String) -> Unit,
    onOpenLivePreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedThinking by remember { mutableStateOf(false) }

    if (message.isUser) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.End
        ) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = 20.dp,
                    topEnd = 6.dp,
                    bottomStart = 20.dp,
                    bottomEnd = 20.dp
                ),
                color = EmeraldSurfaceHigh.copy(alpha = 0.90f),
                border = BorderStroke(1.dp, LimeElectric.copy(alpha = 0.28f)),
                modifier = Modifier.widthIn(max = 310.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 15.dp, vertical = 11.dp)) {
                    if (message.attachments.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            message.attachments.forEach { att ->
                                AttachmentChip(item = att, onRemove = null)
                            }
                        }
                    }
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = LimeTextPrimary
                    )
                }
            }
        }
    } else {
        val displaySeconds = if (message.isStreaming) liveTimerSeconds else message.thinkingDurationSec
        val pulse = rememberInfiniteTransition(label = "stream_pulse")
        val dotAlpha by pulse.animateFloat(
            initialValue = 0.35f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
            label = "stream_alpha"
        )

        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            // Minimalist Claude-style model + elapsed time header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(LimeElectric.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = LimeElectric.copy(alpha = if (message.isStreaming) dotAlpha else 1f),
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = if (message.wasAutoRouted) {
                        "${message.modelUsed.displayName} (Auto)"
                    } else {
                        message.modelUsed.displayName
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = LimeElectric
                )
                if (showThinkingTimer) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = EmeraldSurface.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, EmeraldBorderSubtle),
                        modifier = Modifier.clickable(enabled = message.thinkingSummary.isNotBlank()) {
                            expandedThinking = !expandedThinking
                        }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = if (message.isStreaming) {
                                    "Trabajando · ${String.format(Locale.US, "%.1f", displaySeconds)}s"
                                } else {
                                    "Trabajó ${String.format(Locale.US, "%.1f", displaySeconds)}s"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = LimeTextSoft
                            )
                            if (message.thinkingSummary.isNotBlank()) {
                                Icon(
                                    imageVector = if (expandedThinking) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = "Ver proceso",
                                    tint = LimeTextSoft,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = expandedThinking && message.thinkingSummary.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldDeepest.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, EmeraldBorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Text(
                        text = cleanProse(message.thinkingSummary),
                        style = MaterialTheme.typography.bodySmall,
                        color = LimeTextSoft,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Real error surface (transparent propagation of App Check, quota, or network errors)
            if (!message.errorMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CoralAlert.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, CoralAlert.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = message.errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CoralAlert,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            // Real generated image from Firebase AI Logic
            if (message.generatedBitmap != null) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, LimeElectric.copy(alpha = 0.35f)),
                    color = EmeraldDeepest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    Image(
                        bitmap = message.generatedBitmap.asImageBitmap(),
                        contentDescription = "Imagen generada por Greenify",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp)
                            .clip(RoundedCornerShape(18.dp))
                    )
                }
            }

            // Calm, spacious, asterisk-free prose body
            if (message.text.isNotBlank()) {
                Text(
                    text = cleanProse(message.text),
                    style = MaterialTheme.typography.bodyLarge,
                    color = LimeTextPrimary,
                    modifier = Modifier.padding(start = 2.dp, end = 6.dp)
                )
            } else if (message.isStreaming) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = EmeraldMint.copy(alpha = dotAlpha),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Elaborando respuesta con calma...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LimeTextSoft
                    )
                }
            }

            // Live code preview trigger pill when message generates code
            if (!message.liveCodeContent.isNullOrEmpty() || (message.isStreaming && message.liveCodeLanguage != null)) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmeraldSurface.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, LimeElectric.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .clickable { onOpenLivePreview() }
                        .testTag("open_live_preview_chip")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Code,
                            contentDescription = null,
                            tint = LimeElectric,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (message.isStreaming) "Ver código y vista previa en vivo" else "Abrir vista previa interactiva",
                            style = MaterialTheme.typography.labelLarge,
                            color = LimeTextPrimary
                        )
                    }
                }
            }

            // Clean web sources row
            if (message.sources.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    message.sources.forEach { src ->
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = EmeraldSurface.copy(alpha = 0.78f),
                            border = BorderStroke(1.dp, EmeraldBorder)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Language,
                                    contentDescription = null,
                                    tint = EmeraldMint,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = src,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LimeTextSoft,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Quiet footer actions (speak aloud + preview notice pill)
            if (!message.isStreaming && message.text.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = { onReadAloud(message.text) },
                        modifier = Modifier.testTag("read_aloud_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = "Escuchar respuesta",
                            tint = LimeTextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (message.isPreviewPlaceholder) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = EmeraldDeepest.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, EmeraldBorderSubtle)
                        ) {
                            Text(
                                text = "Muestra local · requiere Firebase IA",
                                style = MaterialTheme.typography.labelSmall,
                                color = LimeTextMuted,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AttachmentChip(
    item: AttachmentItem,
    onRemove: (() -> Unit)?
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = EmeraldDeepest.copy(alpha = 0.8f),
        border = BorderStroke(1.dp, LimeElectric.copy(alpha = 0.35f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 10.dp, end = if (onRemove != null) 4.dp else 10.dp, top = 5.dp, bottom = 5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AttachFile,
                contentDescription = null,
                tint = LimeElectric,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = item.name,
                style = MaterialTheme.typography.labelSmall,
                color = LimeTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 150.dp)
            )
            if (onRemove != null) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Quitar adjunto",
                    tint = LimeTextSoft,
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .size(16.dp)
                        .clickable { onRemove() }
                )
            }
        }
    }
}

@Composable
fun BrandLeafDot(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(LimeElectric)
    )
}
