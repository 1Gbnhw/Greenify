package com.example.ui.components

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.example.model.MotionBlurLevel
import com.example.ui.theme.EmeraldDeepest
import com.example.ui.theme.LimeElectric
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot

/**
 * Velocity-driven motion blur engine:
 * - Slow gestures -> gentle dreamy blur (1-3 dp)
 * - Fast/abrupt movement -> intense full-screen blur (up to 22 dp)
 * - Stops moving -> snaps back to crisp clarity smoothly and briskly
 */
@Stable
class MotionBlurController(
    private val scope: CoroutineScope
) {
    private val blurAnim = Animatable(0f)
    private var decayJob: Job? = null
    var lastIntensity by mutableFloatStateOf(0f)
        private set

    val currentBlurDp: Float
        get() = blurAnim.value

    fun pulseVelocity(speedPxPerDelta: Float, multiplier: Float) {
        if (multiplier <= 0f) {
            if (blurAnim.value != 0f) {
                scope.launch { blurAnim.snapTo(0f) }
            }
            return
        }
        // Piecewise curve: soft noticeable blur at gentle speed, full screen blur at abrupt speed
        val target = when {
            speedPxPerDelta < 3f -> 0f
            speedPxPerDelta < 22f -> ((speedPxPerDelta - 3f) / 19f) * 3.8f
            else -> (3.8f + ((speedPxPerDelta - 22f) / 70f) * 18.2f).coerceAtMost(22f)
        } * multiplier

        lastIntensity = (target / 22f).coerceIn(0f, 1f)

        if (target >= blurAnim.value) {
            decayJob?.cancel()
            scope.launch {
                blurAnim.animateTo(
                    targetValue = target,
                    animationSpec = tween(durationMillis = 65, easing = FastOutSlowInEasing)
                )
            }
        }
        scheduleQuickClear()
    }

    fun pulseFling(velocityPxPerSec: Float, multiplier: Float) {
        if (multiplier <= 0f) return
        val normalized = (velocityPxPerSec / 180f).coerceAtMost(120f)
        pulseVelocity(normalized, multiplier)
    }

    fun triggerTransitionBurst(multiplier: Float) {
        if (multiplier <= 0f) return
        decayJob?.cancel()
        scope.launch {
            blurAnim.animateTo(9f * multiplier, tween(90))
            blurAnim.animateTo(0f, tween(210, easing = FastOutSlowInEasing))
        }
    }

    private fun scheduleQuickClear() {
        decayJob?.cancel()
        decayJob = scope.launch {
            delay(55)
            blurAnim.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
            )
            lastIntensity = 0f
        }
    }
}

@Composable
fun rememberMotionBlurController(): MotionBlurController {
    val scope = rememberCoroutineScope()
    return remember { MotionBlurController(scope) }
}

@Composable
fun MotionBlurSurface(
    controller: MotionBlurController,
    level: MotionBlurLevel,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val multiplier = level.multiplier
    val nestedConnection = remember(controller, multiplier) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val mag = hypot(available.x, available.y)
                if (mag > 1.5f) {
                    controller.pulseVelocity(mag * 1.15f, multiplier)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                val mag = hypot(consumed.x, consumed.y) + hypot(available.x, available.y) * 0.5f
                if (mag > 2f) {
                    controller.pulseVelocity(mag * 1.1f, multiplier)
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                val mag = abs(consumed.y) + abs(consumed.x) + abs(available.y) * 0.5f
                if (mag > 300f) {
                    controller.pulseFling(mag, multiplier)
                }
                return Velocity.Zero
            }
        }
    }

    val blurRadius = controller.currentBlurDp
    val normalizedBlur = (blurRadius / 22f).coerceIn(0f, 1f)
    val scaleFactor = 1f + normalizedBlur * 0.025f

    Box(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(nestedConnection)
            .pointerInput(controller, multiplier) {
                if (multiplier <= 0f) return@pointerInput
                awaitPointerEventScope {
                    var lastPos: Offset? = null
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull()
                        if (change != null && change.pressed) {
                            val prev = lastPos
                            if (prev != null) {
                                val delta = hypot(
                                    change.position.x - prev.x,
                                    change.position.y - prev.y
                                )
                                if (delta > 1.5f) {
                                    controller.pulseVelocity(delta * 1.35f, multiplier)
                                }
                            }
                            lastPos = change.position
                        } else {
                            lastPos = null
                        }
                    }
                }
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scaleFactor
                    scaleY = scaleFactor
                }
                .then(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurRadius > 0.2f) {
                        Modifier.blur(blurRadius.dp)
                    } else {
                        Modifier
                    }
                ),
            content = content
        )

        // Subtle atmospheric depth veil during fast motion (enhances blur feel + fallback on API < 31)
        if (normalizedBlur > 0.04f) {
            val veilAlpha = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                normalizedBlur * 0.16f
            } else {
                normalizedBlur * 0.42f
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                LimeElectric.copy(alpha = veilAlpha * 0.30f),
                                EmeraldDeepest.copy(alpha = veilAlpha)
                            )
                        )
                    )
            )
        }
    }
}
