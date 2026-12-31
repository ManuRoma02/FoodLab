package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.foundation.AppleSprings
import com.example.ui.foundation.animatorDurationScale
import com.example.ui.theme.AppSpacing
import com.example.ui.theme.FoodLabPalette
import com.example.ui.theme.NothingBlack
import com.example.ui.theme.NothingBorder
import com.example.ui.theme.NothingRed
import com.example.ui.theme.NothingTextDisplay
import com.example.ui.theme.NothingTextSecondary
import com.example.ui.theme.isNothingOs
import com.example.ui.theme.macroColors
import com.example.ui.theme.nothingDotGridBackground
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

// Master icon (1024px) sprite ratios for Slime (584x619) & Ghost (320x331)
private const val SLIME_W_DP = 160f
private const val SLIME_H_DP = 169.6f
private const val GHOST_W_DP = 87.7f
private const val GHOST_H_DP = 90.7f
private const val GHOST_REL_X_DP = 60.3f
private const val GHOST_REL_Y_DP = -77.8f

// Choreography timeline (seconds) — GPU-driven via a single Animatable clock
private const val TOTAL_DURATION_SEC = 1.82f
private const val TOTAL_DURATION_MS = 1820
private const val IMPACT_TIME_SEC = 0.34f
private const val EXIT_START_SEC = 1.54f

private fun seg(t: Float, t0: Float, t1: Float): Float =
    ((t - t0) / (t1 - t0)).coerceIn(0f, 1f)

private fun easeInCubic(x: Float): Float = x * x * x
private fun easeOutCubic(x: Float): Float {
    val inv = 1f - x
    return 1f - inv * inv * inv
}
private fun easeOutQuint(x: Float): Float {
    val inv = 1f - x
    return 1f - inv * inv * inv * inv * inv
}
private fun lerpF(a: Float, b: Float, u: Float): Float = a + (b - a) * u

private fun springSettle(x: Float, decay: Float = 5.4f, freq: Float = 7.6f): Float {
    val c = x.coerceIn(0f, 1f)
    if (c == 0f || c == 1f) return c
    return 1f - exp(-decay * c) * cos(freq * c)
}

private data class BioBubbleSpec(
    val offsetX: Float,
    val offsetY: Float,
    val radiusDp: Float,
    val startSec: Float,
    val durationSec: Float,
    val colorIndex: Int
)

private val BIO_BUBBLES = listOf(
    BioBubbleSpec(-82f, -18f, 3.4f, 0.35f, 1.05f, 0),
    BioBubbleSpec(88f, -12f, 2.8f, 0.39f, 1.15f, 2),
    BioBubbleSpec(-62f, -78f, 2.4f, 0.44f, 1.20f, 0),
    BioBubbleSpec(68f, -86f, 3.1f, 0.41f, 1.10f, 1),
    BioBubbleSpec(-96f, -54f, 2.1f, 0.48f, 1.15f, 0),
    BioBubbleSpec(26f, -104f, 2.3f, 0.52f, 1.05f, 2),
    BioBubbleSpec(-18f, -96f, 2.6f, 0.56f, 1.00f, 1),
    BioBubbleSpec(98f, -64f, 2.0f, 0.58f, 1.05f, 2)
)

/**
 * Startup loading animation ("Bio-Core Alive") featuring the real FoodLab
 * Slime & Ghost mascots animated independently on GPU layers, exiting smoothly
 * to reveal the existing Home screen untouched.
 */
@Composable
fun AppLoadingScreen(
    onLoadingComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val isNothing = MaterialTheme.isNothingOs
    val motionAllowed = animatorDurationScale() > 0f

    val clockSec = remember { Animatable(0f) }
    val nothingProgress = remember { Animatable(0f) }
    val nothingAlpha = remember { Animatable(if (!motionAllowed) 1f else 0f) }

    val currentOnLoadingComplete by rememberUpdatedState(onLoadingComplete)
    val completedCalled = remember { AtomicBoolean(false) }
    val completeOnce = remember {
        {
            if (completedCalled.compareAndSet(false, true)) {
                currentOnLoadingComplete()
            }
        }
    }

    LaunchedEffect(isNothing, motionAllowed) {
        if (!motionAllowed) {
            clockSec.snapTo(1.35f)
            nothingProgress.snapTo(1f)
            delay(420)
            completeOnce()
            return@LaunchedEffect
        }

        withFrameNanos {}

        val safetyTimeoutJob = launch {
            delay(3200)
            completeOnce()
        }

        try {
            if (isNothing) {
                launch {
                    nothingAlpha.animateTo(1f, AppleSprings.nothingEnterTween(80))
                }
                nothingProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
                )
                nothingAlpha.animateTo(0f, AppleSprings.nothingExitTween(75))
            } else {
                // Single linear time driver — all motion evaluated inside graphicsLayer/Canvas
                // so zero recompositions occur during the entire launch sequence.
                val hapticJob = launch {
                    delay((IMPACT_TIME_SEC * 1000f).toLong())
                    try {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    } catch (_: Exception) {}
                }
                clockSec.animateTo(
                    targetValue = TOTAL_DURATION_SEC,
                    animationSpec = tween(
                        durationMillis = TOTAL_DURATION_MS,
                        easing = LinearEasing
                    )
                )
                hapticJob.cancel()
            }

            safetyTimeoutJob.cancel()
            completeOnce()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            completeOnce()
        }
    }

    if (isNothing) {
        // Nothing OS dormant dot-matrix boot sequence
        Box(
            modifier = modifier
                .fillMaxSize()
                .testTag("quantum_loading_root")
                .background(NothingBlack)
                .nothingDotGridBackground()
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                        }
                    }
                }
                .graphicsLayer {
                    alpha = nothingAlpha.value
                },
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = AppSpacing.Medium)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(NothingRed)
                    )
                    Text(
                        text = "FOODLAB",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            letterSpacing = 3.sp,
                            lineBreak = LineBreak.Heading
                        ),
                        color = NothingTextDisplay
                    )
                }

                Spacer(modifier = Modifier.height(AppSpacing.Tight))

                Text(
                    text = "[BOOTING...]",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        letterSpacing = 2.sp,
                        lineBreak = LineBreak.Heading
                    ),
                    color = NothingTextSecondary
                )

                Spacer(modifier = Modifier.height(AppSpacing.Medium))

                Canvas(
                    modifier = Modifier
                        .width(192.dp)
                        .height(8.dp)
                ) {
                    val segments = 16
                    val gapPx = 2.dp.toPx()
                    val segWidth = (size.width - gapPx * (segments - 1)) / segments
                    val filledCount = (nothingProgress.value.coerceIn(0f, 1f) * segments).roundToInt()
                    for (i in 0 until segments) {
                        val color = if (i < filledCount) NothingRed else NothingBorder
                        drawRect(
                            color = color,
                            topLeft = Offset(x = i * (segWidth + gapPx), y = 0f),
                            size = Size(width = segWidth, height = size.height)
                        )
                    }
                }
            }
        }
        return
    }

    // Midnight OLED + Bio-Luminescent Emerald Aura stage palette
    val macros = MaterialTheme.macroColors
    val emeraldGlow = Color(0xFF4ADE80)
    val mintSoft = Color(0xFF86EFAC)
    val proteinColor = macros.protein
    val carbColor = macros.carbs
    val fatColor = macros.fat
    val bubbleColors = remember(emeraldGlow, carbColor, fatColor) {
        listOf(emeraldGlow, carbColor, fatColor)
    }

    val stageBgBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF060A0D),
                Color(0xFF081410),
                Color(0xFF06090C)
            )
        )
    }

    val dropHeightPx = remember(density) { with(density) { 86.dp.toPx() } }
    val slimeHalfHPx = remember(density) { with(density) { (SLIME_H_DP * 0.5f).dp.toPx() } }
    val ghostRelXPx = remember(density) { with(density) { GHOST_REL_X_DP.dp.toPx() } }
    val ghostRelYPx = remember(density) { with(density) { GHOST_REL_Y_DP.dp.toPx() } }
    val ghostSwoopStartXPx = remember(density) { with(density) { 96.dp.toPx() } }
    val ghostSwoopStartYPx = remember(density) { with(density) { -58.dp.toPx() } }
    val ghostSwoopCtrlXPx = remember(density) { with(density) { 34.dp.toPx() } }
    val ghostSwoopCtrlYPx = remember(density) { with(density) { 36.dp.toPx() } }
    val ghostFloatAmpPx = remember(density) { with(density) { 5.dp.toPx() } }
    val wordmarkOffsetPx = remember(density) { with(density) { 148.dp.toPx() } }
    val wordmarkRisePx = remember(density) { with(density) { 18.dp.toPx() } }
    val exitShiftPx = remember(density) { with(density) { -22.dp.toPx() } }
    val bubbleRisePx = remember(density) { with(density) { 42.dp.toPx() } }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("quantum_loading_root")
            .background(stageBgBrush)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                    }
                }
            }
            .graphicsLayer {
                val exitU = easeOutCubic(seg(clockSec.value, EXIT_START_SEC, TOTAL_DURATION_SEC))
                alpha = 1f - exitU
                val s = lerpF(1f, 1.035f, exitU)
                scaleX = s
                scaleY = s
                translationY = exitShiftPx * exitU
            },
        contentAlignment = Alignment.Center
    ) {
        // Living bioluminescent emerald spotlight + floor shadow + ripples + macro bubbles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val t = clockSec.value
            val breath = 0.92f + 0.08f * sin(t * 3.0f)
            val centerX = size.width * 0.5f
            val stageCenterY = size.height * 0.44f
            val floorY = stageCenterY + slimeHalfHPx - 6.dp.toPx()

            // Emerald aura pool behind Slime (visible from frame 1 — zero black frame!)
            val spotU = easeOutCubic(seg(t, 0f, 0.45f))
            val auraRadius = size.minDimension * 0.62f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        FoodLabPalette.Emerald.copy(alpha = 0.30f * lerpF(0.65f, 1.0f, spotU) * breath),
                        Color(0xFF0E5A36).copy(alpha = 0.16f * lerpF(0.65f, 1.0f, spotU) * breath),
                        Color.Transparent
                    ),
                    center = Offset(centerX, stageCenterY),
                    radius = auraRadius
                ),
                center = Offset(centerX, stageCenterY),
                radius = auraRadius
            )

            // Secondary cool cyan whisper behind Ghost perch
            val ghostHaloU = seg(t, 0.40f, 0.98f)
            if (ghostHaloU > 0.01f) {
                val gx = centerX + ghostRelXPx
                val gy = stageCenterY + ghostRelYPx
                val gRad = 110.dp.toPx()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            fatColor.copy(alpha = 0.20f * ghostHaloU),
                            Color.Transparent
                        ),
                        center = Offset(gx, gy),
                        radius = gRad
                    ),
                    center = Offset(gx, gy),
                    radius = gRad
                )
            }

            // Grounded contact shadow (expands as Slime lands & squashes)
            val dropU = seg(t, 0.04f, IMPACT_TIME_SEC)
            val sqX = if (t < IMPACT_TIME_SEC) {
                lerpF(0.92f, 0.90f, dropU)
            } else {
                val dt = t - IMPACT_TIME_SEC
                1f + 0.20f * exp(-5.4f * dt) * cos(14.5f * dt)
            }
            val shRx = 72.dp.toPx() * sqX * lerpF(0.62f, 1.0f, dropU)
            val shRy = shRx * 0.18f
            drawOval(
                color = Color(0xFF02110A).copy(alpha = 0.65f * lerpF(0.25f, 1f, dropU)),
                topLeft = Offset(centerX - shRx, floorY - shRy),
                size = Size(shRx * 2f, shRy * 2f)
            )

            // Two expanding emerald shockwave ripples on impact
            val rippleSpecs = listOf(
                Triple(0.33f, 128.dp.toPx(), emeraldGlow),
                Triple(0.43f, 162.dp.toPx(), mintSoft)
            )
            for ((delaySec, maxRx, col) in rippleSpecs) {
                val ru = seg(t, delaySec, delaySec + 0.72f)
                if (ru > 0f && ru < 1f) {
                    val eu = easeOutCubic(ru)
                    val rx = lerpF(24.dp.toPx(), maxRx, eu)
                    val ry = rx * 0.24f
                    val alpha = (1f - eu) * (1f - eu) * 0.72f
                    val strokePx = lerpF(2.8f, 0.9f, eu).dp.toPx()
                    drawOval(
                        color = col.copy(alpha = alpha),
                        topLeft = Offset(centerX - rx, floorY - ry),
                        size = Size(rx * 2f, ry * 2f),
                        style = Stroke(width = strokePx)
                    )
                }
            }

            // Floating macro energy bubbles drifting upward after impact
            for (spec in BIO_BUBBLES) {
                val bu = seg(t, spec.startSec, spec.startSec + spec.durationSec)
                if (bu > 0f && bu < 1f) {
                    val eu = easeOutCubic(bu)
                    val px = centerX + spec.offsetX.dp.toPx() * (0.76f + 0.30f * eu) +
                        sin(t * 3.5f + spec.offsetX) * 3.5.dp.toPx()
                    val py = floorY + spec.offsetY.dp.toPx() - eu * bubbleRisePx
                    val a = sin(bu * PI.toFloat())
                    val rPx = spec.radiusDp.dp.toPx()
                    val col = bubbleColors[spec.colorIndex]
                    drawCircle(
                        color = col.copy(alpha = 0.28f * a),
                        radius = rPx * 2.2f,
                        center = Offset(px, py)
                    )
                    drawCircle(
                        color = col.copy(alpha = 0.88f * a),
                        radius = rPx,
                        center = Offset(px, py)
                    )
                }
            }
        }

        // Animated Real Mascots & Brand Wordmark stacked cleanly
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    // Align mascot center vertically at 44% height for ideal visual balance
                    translationY = -size.height * 0.06f
                },
            contentAlignment = Alignment.Center
        ) {
            // 1. REAL Bio-Slime (drop -> juicy bottom-anchored jelly squash & stretch -> gentle breathe)
            Image(
                painter = painterResource(id = R.drawable.foodlab_mascot_slime),
                contentDescription = "FoodLab mascot",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(width = SLIME_W_DP.dp, height = SLIME_H_DP.dp)
                    .graphicsLayer {
                        val t = clockSec.value
                        val dropU = seg(t, 0.02f, IMPACT_TIME_SEC)
                        alpha = lerpF(0.45f, 1f, seg(t, 0f, 0.14f))
                        transformOrigin = TransformOrigin(0.5f, 1f)

                        if (t < IMPACT_TIME_SEC) {
                            translationY = -dropHeightPx * (1f - easeInCubic(dropU))
                            scaleX = lerpF(0.92f, 0.90f, dropU)
                            scaleY = lerpF(1.08f, 1.12f, dropU)
                        } else {
                            translationY = 0f
                            val dt = t - IMPACT_TIME_SEC
                            val imp = exp(-5.4f * dt) * cos(14.5f * dt)
                            val breathe = sin((t - 0.9f) * 3.0f) * 0.018f * seg(t, 0.8f, 1.3f)
                            scaleX = (1f + 0.20f * imp) * (1f - breathe * 0.6f)
                            scaleY = (1f - 0.19f * imp) * (1f + breathe)
                        }
                    }
            )

            // 2. REAL Companion Ghost (curved Bezier swoop -> playful tilt -> weightless float)
            Image(
                painter = painterResource(id = R.drawable.foodlab_mascot_ghost),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(width = GHOST_W_DP.dp, height = GHOST_H_DP.dp)
                    .graphicsLayer {
                        val t = clockSec.value
                        val swoopU = seg(t, 0.36f, 0.94f)
                        if (swoopU <= 0.005f) {
                            alpha = 0f
                        } else {
                            val eu = easeOutQuint(swoopU)
                            val inv = 1f - eu
                            val ox = inv * inv * ghostSwoopStartXPx + 2f * inv * eu * ghostSwoopCtrlXPx
                            val oy = inv * inv * ghostSwoopStartYPx + 2f * inv * eu * ghostSwoopCtrlYPx
                            val floatY = sin((t - 0.7f) * 3.4f) * ghostFloatAmpPx * seg(t, 0.72f, 1.12f)

                            translationX = ghostRelXPx + ox
                            translationY = ghostRelYPx + oy + floatY
                            rotationZ = lerpF(-18f, 0f, springSettle(swoopU, 5.0f, 7.0f)) +
                                sin(t * 2.6f) * 2.2f * seg(t, 0.9f, 1.3f)
                            val s = lerpF(0.68f, 1f, springSettle(swoopU, 5.5f, 7.8f))
                            scaleX = s
                            scaleY = s
                            alpha = (swoopU * 2.6f).coerceIn(0f, 1f)
                        }
                    }
            )

            // 3. Brand Wordmark + subtle tagline + macro triad dots beneath Duo
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .graphicsLayer {
                        val t = clockSec.value
                        val enterU = easeOutCubic(seg(t, 0.72f, 1.18f))
                        alpha = enterU
                        translationY = wordmarkOffsetPx + (1f - enterU) * wordmarkRisePx
                    }
            ) {
                Text(
                    text = "FoodLab",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        letterSpacing = (-0.8).sp,
                        lineBreak = LineBreak.Heading
                    ),
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "diario nutrizionale",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        letterSpacing = 0.4.sp
                    ),
                    color = Color(0xFFB6E8CA)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(proteinColor, carbColor, fatColor).forEachIndexed { index, dotColor ->
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .graphicsLayer {
                                    val du = seg(
                                        clockSec.value,
                                        0.94f + index * 0.06f,
                                        1.20f + index * 0.06f
                                    )
                                    alpha = du
                                    val s = lerpF(0.6f, 1f, du)
                                    scaleX = s
                                    scaleY = s
                                }
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }
            }
        }
    }
}
