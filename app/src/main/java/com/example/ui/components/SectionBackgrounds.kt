package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import com.example.model.GreenifySection
import com.example.ui.theme.ArcadeLime
import com.example.ui.theme.ArcadeTeal
import com.example.ui.theme.CinemaSage
import com.example.ui.theme.EmeraldBackground
import com.example.ui.theme.EmeraldDeepest
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.HackerGreen
import com.example.ui.theme.LimeElectric
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun SectionDynamicBackground(
    section: GreenifySection,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "bg_loop")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bg_phase"
    )
    val fastPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bg_fast_phase"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(EmeraldDeepest)
    ) {
        Crossfade(
            targetState = section,
            animationSpec = tween(durationMillis = 520),
            label = "section_bg_crossfade"
        ) { target ->
            when (target) {
                GreenifySection.CODING -> HackerMatrixBackground(fastPhase)
                GreenifySection.GAMES -> ArcadeGridBackground(phase, fastPhase)
                GreenifySection.CAMERA -> CameraViewfinderBackground(phase)
                GreenifySection.GALLERY -> BokehGalleryBackground(phase)
                GreenifySection.FILES -> LedgerFilesBackground(phase)
                GreenifySection.IMAGE_CREATOR -> AuroraImageCreatorBackground(phase)
                GreenifySection.VIDEO_CREATOR -> CinemaVideoBackground(phase)
                GreenifySection.WEB_SEARCH -> RadarWebBackground(phase)
                GreenifySection.APPS -> BlueprintAppsBackground(phase)
                GreenifySection.CHAT -> BotanicalChatBackground(phase)
            }
        }
        // Subtle radial scrim so lime text always stays crisp and restful
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            EmeraldDeepest.copy(alpha = 0.34f),
                            Color.Transparent,
                            EmeraldDeepest.copy(alpha = 0.56f)
                        )
                    )
                )
        )
    }
}

@Composable
private fun BotanicalChatBackground(phase: Float) {
    val spores = remember {
        val rng = Random(42)
        List(28) {
            Triple(rng.nextFloat(), rng.nextFloat(), 0.35f + rng.nextFloat() * 0.9f)
        }
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF0E3422), EmeraldBackground, EmeraldDeepest),
                center = Offset(
                    size.width * (0.28f + 0.16f * sin(phase * 2f * PI).toFloat()),
                    size.height * 0.25f
                ),
                radius = size.maxDimension * 0.9f
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(LimeElectric.copy(alpha = 0.12f), Color.Transparent),
                center = Offset(
                    size.width * (0.78f - 0.12f * cos(phase * 2f * PI).toFloat()),
                    size.height * (0.68f + 0.06f * sin(phase * 2f * PI).toFloat())
                ),
                radius = size.minDimension * 0.65f
            ),
            radius = size.minDimension * 0.65f,
            center = Offset(
                size.width * (0.78f - 0.12f * cos(phase * 2f * PI).toFloat()),
                size.height * (0.68f + 0.06f * sin(phase * 2f * PI).toFloat())
            )
        )
        spores.forEachIndexed { idx, (xNorm, yNorm, speed) ->
            val x = (xNorm + 0.03f * sin(phase * 2f * PI * speed + idx).toFloat()) * size.width
            val y = ((yNorm - phase * speed * 0.25f) % 1f + 1f) % 1f * size.height
            val alpha = 0.08f + 0.14f * (0.5f + 0.5f * sin(phase * 4f * PI + idx).toFloat())
            drawCircle(
                color = LimeElectric.copy(alpha = alpha),
                radius = (2f + (idx % 4) * 1.4f),
                center = Offset(x, y)
            )
        }
    }
}

private data class MatrixColumn(
    val xFraction: Float,
    val speed: Float,
    val offset: Float,
    val length: Int,
    val seed: Int
)

@Composable
private fun HackerMatrixBackground(fastPhase: Float) {
    val glyphs = remember { "01アイウエオカキクケコサシスセソ{}[]<>/\\#*=+GREENIFY".toCharArray() }
    val columns = remember {
        val rng = Random(1337)
        List(26) { i ->
            MatrixColumn(
                xFraction = (i + 0.25f) / 26f,
                speed = 0.7f + rng.nextFloat() * 1.45f,
                offset = rng.nextFloat(),
                length = 9 + rng.nextInt(14),
                seed = rng.nextInt(9999)
            )
        }
    }
    val paint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.MONOSPACE
            textSize = 34f
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF020C06), Color(0xFF04140B), Color(0xFF010804))
            )
        )
        // Subtle green cyber scanline ambience
        val step = 36f
        val rows = (size.height / step).toInt() + 2
        columns.forEach { col ->
            val x = col.xFraction * size.width
            val headPos = ((fastPhase * col.speed + col.offset) % 1.4f) - 0.2f
            val headRow = (headPos * rows).toInt()
            for (t in 0 until col.length) {
                val r = headRow - t
                if (r < 0 || r > rows) continue
                val y = r * step
                val glyphIndex = ((r * 17 + col.seed + (fastPhase * 12).toInt()) and 0x7FFF) % glyphs.size
                val ch = glyphs[glyphIndex].toString()
                val tailRatio = 1f - (t.toFloat() / col.length.toFloat())
                val color = if (t == 0) {
                    Color(0xFFE6FF9A).copy(alpha = 0.72f)
                } else if (t < 3) {
                    HackerGreen.copy(alpha = 0.42f * tailRatio)
                } else {
                    EmeraldMint.copy(alpha = 0.28f * tailRatio)
                }
                paint.color = android.graphics.Color.argb(
                    (color.alpha * 255).toInt(),
                    (color.red * 255).toInt(),
                    (color.green * 255).toInt(),
                    (color.blue * 255).toInt()
                )
                drawContext.canvas.nativeCanvas.drawText(ch, x, y, paint)
            }
        }
        // Subtle horizontal CRT lines
        var lineY = 0f
        while (lineY < size.height) {
            drawLine(
                color = HackerGreen.copy(alpha = 0.025f),
                start = Offset(0f, lineY),
                end = Offset(size.width, lineY),
                strokeWidth = 1f
            )
            lineY += 12f
        }
    }
}

@Composable
private fun ArcadeGridBackground(phase: Float, fastPhase: Float) {
    val stars = remember {
        val rng = Random(2026)
        List(30) { Triple(rng.nextFloat(), rng.nextFloat() * 0.56f, 1.5f + rng.nextFloat() * 3f) }
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        val horizonY = size.height * 0.52f
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF041510), Color(0xFF0A2A1C), Color(0xFF061B12))
            )
        )
        // Retro sun / portal glow behind horizon
        val sunCenter = Offset(size.width * 0.5f, horizonY)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    ArcadeLime.copy(alpha = 0.30f),
                    ArcadeTeal.copy(alpha = 0.14f),
                    Color.Transparent
                ),
                center = sunCenter,
                radius = size.minDimension * 0.45f
            ),
            radius = size.minDimension * 0.45f,
            center = sunCenter
        )
        // Floating pixel diamonds
        stars.forEachIndexed { idx, (xn, yn, sz) ->
            val sx = xn * size.width
            val sy = yn * size.height + sin(phase * 2f * PI + idx).toFloat() * 10f
            val alpha = 0.18f + 0.28f * (0.5f + 0.5f * cos(fastPhase * 2f * PI + idx).toFloat())
            val path = Path().apply {
                moveTo(sx, sy - sz * 2f)
                lineTo(sx + sz * 1.4f, sy)
                lineTo(sx, sy + sz * 2f)
                lineTo(sx - sz * 1.4f, sy)
                close()
            }
            drawPath(
                path = path,
                color = (if (idx % 2 == 0) ArcadeLime else ArcadeTeal).copy(alpha = alpha)
            )
        }
        // Perspective arcade floor grid
        val gridBottom = size.height + 40f
        val verticalLines = 14
        for (i in -verticalLines / 2..verticalLines / 2) {
            val topX = size.width * 0.5f + i * (size.width * 0.045f)
            val botX = size.width * 0.5f + i * (size.width * 0.22f)
            drawLine(
                color = ArcadeLime.copy(alpha = 0.20f),
                start = Offset(topX, horizonY),
                end = Offset(botX, gridBottom),
                strokeWidth = 1.6f
            )
        }
        val horizontalLines = 10
        for (j in 0 until horizontalLines) {
            val t = ((j.toFloat() / horizontalLines) + fastPhase * 0.2f) % 1f
            val eased = t * t
            val y = horizonY + eased * (gridBottom - horizonY)
            drawLine(
                color = ArcadeTeal.copy(alpha = 0.10f + eased * 0.26f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.2f + eased * 1.5f
            )
        }
        // Horizon razor line
        drawLine(
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, ArcadeLime.copy(alpha = 0.55f), Color.Transparent)
            ),
            start = Offset(0f, horizonY),
            end = Offset(size.width, horizonY),
            strokeWidth = 2.5f
        )
    }
}

@Composable
private fun CameraViewfinderBackground(phase: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF0E2C1E), EmeraldDeepest),
                center = Offset(size.width * 0.5f, size.height * 0.44f),
                radius = size.maxDimension * 0.8f
            )
        )
        val cx = size.width * 0.5f
        val cy = size.height * 0.44f
        val pulseR = size.minDimension * (0.20f + 0.03f * sin(phase * 2f * PI).toFloat())
        drawCircle(
            color = LimeElectric.copy(alpha = 0.14f),
            radius = pulseR,
            center = Offset(cx, cy),
            style = Stroke(width = 2f)
        )
        drawCircle(
            color = EmeraldMint.copy(alpha = 0.08f),
            radius = pulseR * 1.45f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.5f)
        )
        // Corner brackets
        val padX = size.width * 0.09f
        val padY = size.height * 0.16f
        val arm = 36f
        val bracketColor = LimeElectric.copy(alpha = 0.22f)
        // TL
        drawLine(bracketColor, Offset(padX, padY), Offset(padX + arm, padY), 3f)
        drawLine(bracketColor, Offset(padX, padY), Offset(padX, padY + arm), 3f)
        // TR
        drawLine(bracketColor, Offset(size.width - padX, padY), Offset(size.width - padX - arm, padY), 3f)
        drawLine(bracketColor, Offset(size.width - padX, padY), Offset(size.width - padX, padY + arm), 3f)
        // BL
        drawLine(bracketColor, Offset(padX, size.height - padY), Offset(padX + arm, size.height - padY), 3f)
        drawLine(bracketColor, Offset(padX, size.height - padY), Offset(padX, size.height - padY - arm), 3f)
        // BR
        drawLine(bracketColor, Offset(size.width - padX, size.height - padY), Offset(size.width - padX - arm, size.height - padY), 3f)
        drawLine(bracketColor, Offset(size.width - padX, size.height - padY), Offset(size.width - padX, size.height - padY - arm), 3f)
    }
}

@Composable
private fun BokehGalleryBackground(phase: Float) {
    val orbs = remember {
        listOf(
            Triple(0.2f, 0.25f, 0.30f),
            Triple(0.8f, 0.32f, 0.24f),
            Triple(0.35f, 0.72f, 0.34f),
            Triple(0.75f, 0.78f, 0.22f)
        )
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(EmeraldBackground)
        orbs.forEachIndexed { idx, (xn, yn, rn) ->
            val cx = (xn + 0.06f * sin(phase * 2f * PI + idx * 1.4f).toFloat()) * size.width
            val cy = (yn + 0.05f * cos(phase * 2f * PI + idx).toFloat()) * size.height
            val rad = rn * size.minDimension
            val tint = if (idx % 2 == 0) LimeElectric else EmeraldMint
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tint.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = rad
                ),
                radius = rad,
                center = Offset(cx, cy)
            )
        }
    }
}

@Composable
private fun LedgerFilesBackground(phase: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(Color(0xFF06160E))
        val spacing = 54f
        var x = 0f
        while (x < size.width) {
            drawLine(EmeraldMint.copy(alpha = 0.055f), Offset(x, 0f), Offset(x, size.height), 1f)
            x += spacing
        }
        var y = 0f
        while (y < size.height) {
            drawLine(LimeElectric.copy(alpha = 0.045f), Offset(0f, y), Offset(size.width, y), 1f)
            y += spacing
        }
        val scanY = ((phase * 1.2f) % 1f) * size.height
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, LimeElectric.copy(alpha = 0.11f), Color.Transparent),
                startY = scanY - 70f,
                endY = scanY + 70f
            ),
            topLeft = Offset(0f, scanY - 70f),
            size = Size(size.width, 140f)
        )
    }
}

@Composable
private fun AuroraImageCreatorBackground(phase: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(Color(0xFF05150E))
        for (band in 0..2) {
            val offsetPhase = phase * 2f * PI + band * 2.1f
            val path = Path().apply {
                val baseY = size.height * (0.28f + band * 0.22f)
                moveTo(0f, baseY)
                var x = 0f
                while (x <= size.width + 40f) {
                    val y = baseY + sin(x * 0.008f + offsetPhase).toFloat() * 58f
                    lineTo(x, y)
                    x += 36f
                }
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            val color = when (band) {
                0 -> LimeElectric.copy(alpha = 0.08f)
                1 -> EmeraldMint.copy(alpha = 0.10f)
                else -> CinemaSage.copy(alpha = 0.07f)
            }
            drawPath(path = path, color = color)
        }
    }
}

@Composable
private fun CinemaVideoBackground(phase: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(Color(0xFF06160D))
        // Subtle moving filmstrip side tracks
        val holeSize = Size(18f, 26f)
        val gap = 52f
        val shift = (phase * gap * 6f) % gap
        var y = -gap + shift
        while (y < size.height + gap) {
            drawRoundRect(
                color = CinemaSage.copy(alpha = 0.10f),
                topLeft = Offset(14f, y),
                size = holeSize,
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = CinemaSage.copy(alpha = 0.10f),
                topLeft = Offset(size.width - 32f, y),
                size = holeSize,
                cornerRadius = CornerRadius(4f, 4f)
            )
            y += gap
        }
        // Soft sweeping anamorphic flare
        val flareY = size.height * (0.34f + 0.08f * sin(phase * 2f * PI).toFloat())
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, LimeElectric.copy(alpha = 0.08f), Color.Transparent),
                startY = flareY - 80f,
                endY = flareY + 80f
            ),
            topLeft = Offset(0f, flareY - 80f),
            size = Size(size.width, 160f)
        )
    }
}

@Composable
private fun RadarWebBackground(phase: Float) {
    val nodes = remember {
        listOf(
            Offset(0.20f, 0.24f),
            Offset(0.76f, 0.22f),
            Offset(0.50f, 0.42f),
            Offset(0.24f, 0.66f),
            Offset(0.80f, 0.62f)
        )
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(Color(0xFF051711))
        val center = Offset(size.width * 0.5f, size.height * 0.42f)
        for (i in 0..2) {
            val rNorm = (phase + i * 0.33f) % 1f
            drawCircle(
                color = EmeraldMint.copy(alpha = (1f - rNorm) * 0.22f),
                radius = rNorm * size.maxDimension * 0.62f,
                center = center,
                style = Stroke(width = 2f)
            )
        }
        val pts = nodes.map { Offset(it.x * size.width, it.y * size.height) }
        pts.forEachIndexed { idx, p ->
            val next = pts[(idx + 1) % pts.size]
            drawLine(LimeElectric.copy(alpha = 0.12f), p, next, strokeWidth = 1.5f)
            drawLine(EmeraldMint.copy(alpha = 0.10f), center, p, strokeWidth = 1f)
            drawCircle(LimeElectric.copy(alpha = 0.30f), radius = 5.5f, center = p)
        }
    }
}

@Composable
private fun BlueprintAppsBackground(phase: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(Color(0xFF061A13))
        val step = 46f
        var x = step / 2f
        while (x < size.width) {
            var y = step / 2f
            while (y < size.height) {
                drawCircle(
                    color = LimeElectric.copy(alpha = 0.08f),
                    radius = 1.8f,
                    center = Offset(x, y)
                )
                y += step
            }
            x += step
        }
        val floatY = sin(phase * 2f * PI).toFloat() * 14f
        // Desktop wireframe
        drawRoundRect(
            color = EmeraldMint.copy(alpha = 0.11f),
            topLeft = Offset(size.width * 0.14f, size.height * 0.18f + floatY),
            size = Size(size.width * 0.56f, size.height * 0.20f),
            cornerRadius = CornerRadius(20f, 20f),
            style = Stroke(width = 2f)
        )
        // Mobile wireframe
        drawRoundRect(
            color = LimeElectric.copy(alpha = 0.13f),
            topLeft = Offset(size.width * 0.62f, size.height * 0.44f - floatY * 0.8f),
            size = Size(size.width * 0.24f, size.height * 0.24f),
            cornerRadius = CornerRadius(24f, 24f),
            style = Stroke(width = 2f)
        )
    }
}
