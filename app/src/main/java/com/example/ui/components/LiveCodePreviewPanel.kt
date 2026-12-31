package com.example.ui.components

import android.annotation.SuppressLint
import android.webkit.WebView
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.PreviewMode
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldDeepest
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.EmeraldSurfaceHigh
import com.example.ui.theme.HackerGreen
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LimeElectric
import com.example.ui.theme.LimeInk
import com.example.ui.theme.LimeTextMuted
import com.example.ui.theme.LimeTextPrimary
import com.example.ui.theme.LimeTextSoft
import kotlinx.coroutines.delay

@Composable
fun LiveCodePreviewPanel(
    code: String,
    language: String,
    isStreaming: Boolean,
    previewMode: PreviewMode,
    onPreviewModeChange: (PreviewMode) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var copiedFeedback by remember { mutableStateOf(false) }
    var reloadNonce by remember { mutableIntStateOf(0) }
    var renderedHtml by remember { mutableStateOf(code) }

    // Throttle WebView updates gently during streaming so live preview paints smoothly as code writes
    LaunchedEffect(code, isStreaming, reloadNonce) {
        if (!isStreaming) {
            renderedHtml = code
        } else {
            val safeSnapshot = if (code.contains("</body>", ignoreCase = true) || code.length > 180) {
                wrapStreamingHtmlPreview(code)
            } else {
                wrapStreamingHtmlPreview(code)
            }
            renderedHtml = safeSnapshot
            delay(280)
        }
    }

    LaunchedEffect(copiedFeedback) {
        if (copiedFeedback) {
            delay(1500)
            copiedFeedback = false
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "live_dot")
    val dotAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(620), RepeatMode.Reverse),
        label = "dot_alpha"
    )

    val lineCount = remember(code) { if (code.isEmpty()) 0 else code.count { it == '\n' } + 1 }

    Surface(
        modifier = modifier.testTag("live_code_preview_panel"),
        shape = RoundedCornerShape(22.dp),
        color = EmeraldDeepest.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, if (isStreaming) LimeElectric.copy(alpha = 0.55f) else EmeraldBorder)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header toolbar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EmeraldSurface.copy(alpha = 0.9f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            if (isStreaming) HackerGreen.copy(alpha = dotAlpha) else EmeraldMint
                        )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isStreaming) "Vista en vivo · escribiendo..." else "Vista previa lista",
                        style = MaterialTheme.typography.labelLarge,
                        color = LimeTextPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = "${language.uppercase()} · $lineCount líneas",
                        style = MaterialTheme.typography.labelSmall,
                        color = LimeTextSoft
                    )
                }

                IconButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(code))
                        copiedFeedback = true
                    },
                    modifier = Modifier.testTag("copy_code_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copiar código",
                        tint = if (copiedFeedback) LimeElectric else LimeTextSoft,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = { reloadNonce++ },
                    modifier = Modifier.testTag("refresh_preview_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Recargar vista previa",
                        tint = LimeTextSoft,
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("close_preview_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Cerrar vista previa",
                        tint = LimeTextSoft,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Segmented mode toggle (Dividido / Código / Vista previa)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EmeraldDeepest)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PreviewMode.entries.forEach { mode ->
                    val selected = previewMode == mode
                    val bg by animateColorAsState(
                        if (selected) LimeElectric else EmeraldSurfaceHigh.copy(alpha = 0.7f),
                        label = "mode_bg"
                    )
                    val fg by animateColorAsState(
                        if (selected) LimeInk else LimeTextSoft,
                        label = "mode_fg"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(bg)
                            .clickable { onPreviewModeChange(mode) }
                            .testTag("preview_mode_${mode.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (mode == PreviewMode.CODE) {
                                Icon(Icons.Rounded.Code, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
                            } else if (mode == PreviewMode.PREVIEW) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
                            }
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = fg,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Live panes
            when (previewMode) {
                PreviewMode.CODE -> {
                    LiveSyntaxCodeBox(
                        code = code,
                        isStreaming = isStreaming,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                }

                PreviewMode.PREVIEW -> {
                    LiveWebPreviewBox(
                        html = if (isStreaming) wrapStreamingHtmlPreview(renderedHtml) else renderedHtml,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                }

                PreviewMode.SPLIT -> {
                    LiveWebPreviewBox(
                        html = if (isStreaming) wrapStreamingHtmlPreview(renderedHtml) else renderedHtml,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(EmeraldBorder)
                    )
                    LiveSyntaxCodeBox(
                        code = code,
                        isStreaming = isStreaming,
                        modifier = Modifier
                            .weight(0.95f)
                            .fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveSyntaxCodeBox(
    code: String,
    isStreaming: Boolean,
    modifier: Modifier = Modifier
) {
    val vScroll = rememberScrollState()
    val hScroll = rememberScrollState()

    LaunchedEffect(code.length, isStreaming) {
        if (isStreaming) {
            vScroll.animateScrollTo(vScroll.maxValue)
        }
    }

    val highlighted = remember(code, isStreaming) {
        buildAnnotatedString {
            val lines = code.split('\n')
            lines.forEachIndexed { idx, line ->
                val trimmed = line.trimStart()
                val color = when {
                    trimmed.startsWith("<!") || trimmed.startsWith("<") -> LimeElectric
                    trimmed.startsWith("/*") || trimmed.startsWith("//") -> LimeTextMuted
                    trimmed.contains("function ") || trimmed.contains("let ") || trimmed.contains("const ") -> EmeraldMint
                    else -> LimeTextPrimary.copy(alpha = 0.92f)
                }
                withStyle(SpanStyle(color = LimeTextMuted.copy(alpha = 0.55f))) {
                    append("${(idx + 1).toString().padStart(2, '0')}  ")
                }
                withStyle(SpanStyle(color = color)) {
                    append(line)
                }
                if (idx != lines.lastIndex) append('\n')
            }
            if (isStreaming) {
                withStyle(SpanStyle(color = HackerGreen)) {
                    append(" ▌")
                }
            }
        }
    }

    Box(
        modifier = modifier
            .background(Color(0xFF030E08))
            .padding(12.dp)
    ) {
        if (code.isBlank()) {
            Text(
                text = "Esperando primeras líneas de código...",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 12.sp,
                color = LimeTextMuted,
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            Text(
                text = highlighted,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 11.5.sp,
                lineHeight = 17.sp,
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(vScroll)
                    .horizontalScroll(hScroll)
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun LiveWebPreviewBox(
    html: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(EmeraldDeepest)
            .padding(6.dp)
            .clip(RoundedCornerShape(14.dp))
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    setBackgroundColor(android.graphics.Color.parseColor("#05130C"))
                    loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
                    tag = html
                }
            },
            update = { webView ->
                if (webView.tag != html) {
                    webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
                    webView.tag = html
                }
            }
        )
    }
}

private fun wrapStreamingHtmlPreview(partial: String): String {
    if (partial.isBlank()) {
        return """
            <html><body style="margin:0;background:#05130C;color:#B9FF4A;font-family:sans-serif;display:flex;align-items:center;justify-content:center;height:100vh;">
            <div style="text-align:center;opacity:0.8;">
              <div style="font-size:13px;letter-spacing:1.2px;">CONSTRUYENDO EN VIVO...</div>
            </div></body></html>
        """.trimIndent()
    }
    if (partial.contains("</html>", ignoreCase = true)) return partial
    // Safely close incomplete tags during live streaming so WebView paints partial progress immediately
    val hasStyleOpen = partial.contains("<style", ignoreCase = true) && !partial.contains("</style>", ignoreCase = true)
    val hasScriptOpen = partial.contains("<script", ignoreCase = true) && !partial.contains("</script>", ignoreCase = true)
    val suffix = buildString {
        if (hasStyleOpen) append("</style></head><body><div style='padding:18px;color:#B9FF4A;font-family:monospace;font-size:12px;'>Aplicando estilos en vivo...</div></body></html>")
        else if (hasScriptOpen) append("</script></body></html>")
        else append("</body></html>")
    }
    return partial + suffix
}
