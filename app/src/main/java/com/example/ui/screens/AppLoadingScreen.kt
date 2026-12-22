package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import com.example.ui.foundation.AppleSprings
import com.example.ui.foundation.animatorDurationScale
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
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
import com.example.ui.theme.AppSpacing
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private const val DEG_TO_RAD = (PI / 180.0).toFloat()

/**
 * Startup loading animation displaying nutrient orbits and progress indicator.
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

    // Lifecycles: Entrance & Exit Animators
    val entranceScale = remember { Animatable(if (isNothing || !motionAllowed) 1f else 0.94f) }
    val entranceAlpha = remember { Animatable(if (!motionAllowed) 1f else 0f) }
    val exitScale = remember { Animatable(1f) }
    val exitAlpha = remember { Animatable(1f) }

    // Progress, Quantum Convergence & Bloom Animators
    val progress = remember { Animatable(0f) }
    val orbitRadiusMultiplier = remember { Animatable(1f) }
    val bloomAlpha = remember { Animatable(0f) }
    var isExiting by remember { mutableStateOf(false) }

    // Ensure onLoadingComplete is called exactly once
    val currentOnLoadingComplete by rememberUpdatedState(onLoadingComplete)
    var completedCalled by remember { mutableStateOf(false) }
    val completeOnce = remember {
        {
            if (!completedCalled) {
                completedCalled = true
                currentOnLoadingComplete()
            }
        }
    }

    // Master Timeline Sequencing Pipeline (<520ms total; >400ms for callback-update invariant; instant skip when reduced motion is active)
    LaunchedEffect(isNothing, motionAllowed) {
        if (!motionAllowed) {
            progress.snapTo(1f)
            completeOnce()
            return@LaunchedEffect
        }

        val safetyTimeoutJob = launch {
            delay(750)
            completeOnce()
        }

        try {
            if (isNothing) {
                // Mechanical percussive boot sequence (80ms fade in + 350ms segmented fill + 75ms fade out)
                launch {
                    entranceAlpha.animateTo(1f, AppleSprings.nothingEnterTween(80))
                }
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
                )
                isExiting = true
                exitAlpha.animateTo(0f, AppleSprings.nothingExitTween(75))
            } else {
                // Phase 1 & 2 (0 - 360ms): Crisp overlapped entrance + progress fill
                launch {
                    entranceScale.animateTo(1f, animationSpec = AppleSprings.SnappyFloat)
                }
                launch {
                    entranceAlpha.animateTo(1f, animationSpec = tween(90, easing = FastOutSlowInEasing))
                }
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
                )

                // Phase 3 (360 - 425ms): Quantum lock convergence
                try {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                } catch (_: Exception) {}

                launch {
                    orbitRadiusMultiplier.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 65, easing = FastOutSlowInEasing)
                    )
                }
                launch {
                    bloomAlpha.animateTo(
                        targetValue = 0.6f,
                        animationSpec = tween(durationMillis = 35, easing = LinearOutSlowInEasing)
                    )
                    bloomAlpha.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 40, easing = LinearOutSlowInEasing)
                    )
                }
                delay(65)

                // Phase 4 (425 - 500ms): Fast optical exit (disables infinite loops)
                isExiting = true
                launch {
                    exitScale.animateTo(
                        targetValue = 1.04f,
                        animationSpec = tween(durationMillis = 75, easing = AppleSprings.EaseOut)
                    )
                }
                exitAlpha.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 75, easing = AppleSprings.EaseOut)
                )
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
        // Nothing OS: flat OLED dot-matrix mechanical boot sequence without floating/glowing gradients
        Box(
            modifier = modifier
                .fillMaxSize()
                .testTag("quantum_loading_root")
                .background(NothingBlack)
                .nothingDotGridBackground()
                .graphicsLayer {
                    alpha = exitAlpha.value * entranceAlpha.value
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

                // Mechanical 16-segment progress bar rendered purely on Canvas
                Canvas(
                    modifier = Modifier
                        .width(192.dp)
                        .height(8.dp)
                ) {
                    val segments = 16
                    val gapPx = 2.dp.toPx()
                    val segWidth = (size.width - gapPx * (segments - 1)) / segments
                    val filledCount = (progress.value.coerceIn(0f, 1f) * segments).roundToInt()
                    for (i in 0 until segments) {
                        val color = when {
                            i == filledCount - 1 && filledCount < segments -> NothingRed
                            i < filledCount -> NothingTextDisplay
                            else -> NothingBorder
                        }
                        drawRect(
                            color = color,
                            topLeft = Offset(i * (segWidth + gapPx), 0f),
                            size = Size(segWidth, size.height)
                        )
                    }
                }
            }
        }
        return
    }

    // Continuous rotation animation: strictly disabled when exiting or reduced motion is active
    val runInfiniteOrbits = motionAllowed && !isExiting
    val tState: State<Float>
    val proteinOrbitAngleState: State<Float>
    val carbOrbitAngleState: State<Float>
    val fatOrbitAngleState: State<Float>

    if (runInfiniteOrbits) {
        val infiniteTransition = rememberInfiniteTransition(label = "quantum_engine")
        tState = infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(2800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "core_t"
        )
        proteinOrbitAngleState = infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(2400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "protein_angle"
        )
        carbOrbitAngleState = infiniteTransition.animateFloat(
            initialValue = 360f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = tween(2800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "carb_angle"
        )
        fatOrbitAngleState = infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(2000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "fat_angle"
        )
    } else {
        tState = remember { mutableFloatStateOf(0f) }
        proteinOrbitAngleState = remember { mutableFloatStateOf(0f) }
        carbOrbitAngleState = remember { mutableFloatStateOf(360f) }
        fatOrbitAngleState = remember { mutableFloatStateOf(0f) }
    }

    val macroColors = MaterialTheme.macroColors
    val macroProtein = macroColors.protein
    val macroCarb = macroColors.carbs
    val macroFat = macroColors.fat
    val bgColor = MaterialTheme.colorScheme.background
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant
    val progressBarBg = MaterialTheme.colorScheme.surfaceContainerHigh

    // Cached stroke and brush objects to eliminate draw allocations
    val orbitStroke = remember(density) {
        Stroke(width = density.run { 1.5.dp.toPx() })
    }
    val cometStroke = remember(density) {
        Stroke(width = density.run { 2.2.dp.toPx() }, cap = StrokeCap.Round)
    }

    val glowRadiusPx = remember(density) { density.run { 140.dp.toPx() } }
    val bloomRadiusPx = remember(density) { density.run { 130.dp.toPx() } }
    val photonGlowRadiusPx = remember(density) { density.run { 8.5.dp.toPx() } }
    val photonCoreRadiusPx = remember(density) { density.run { 2.6.dp.toPx() } }
    val bobAmpPx = remember(density) { density.run { 4.dp.toPx() } }
    val sparkRadiiPx = remember(density) { FloatArray(4) { idx -> density.run { (2.2f - (idx + 1) * 0.35f).dp.toPx() } } }
    val orbitRadiiPx = remember(density) {
        floatArrayOf(
            density.run { 100.dp.toPx() }, density.run { 38.dp.toPx() },
            density.run { 90.dp.toPx() }, density.run { 34.dp.toPx() },
            density.run { 110.dp.toPx() }, density.run { 30.dp.toPx() }
        )
    }

    val ambientGlowBrush = remember(density, macroProtein, macroFat) {
        Brush.radialGradient(
            colors = listOf(
                macroProtein.copy(alpha = 0.15f),
                macroFat.copy(alpha = 0.08f),
                Color.Transparent
            ),
            center = Offset.Zero,
            radius = density.run { 140.dp.toPx() }
        )
    }

    val bloomBrush = remember(density, macroProtein, macroFat) {
        Brush.radialGradient(
            colors = listOf(
                Color.White,
                macroProtein.copy(alpha = 0.70f),
                macroFat.copy(alpha = 0.30f),
                Color.Transparent
            ),
            center = Offset.Zero,
            radius = density.run { 130.dp.toPx() }
        )
    }

    val proteinPhotonBrush = remember(density, macroProtein) {
        Brush.radialGradient(
            colors = listOf(
                Color.White,
                macroProtein.copy(alpha = 0.85f),
                Color.Transparent
            ),
            center = Offset.Zero,
            radius = density.run { 8.5.dp.toPx() }
        )
    }

    val carbPhotonBrush = remember(density, macroCarb) {
        Brush.radialGradient(
            colors = listOf(
                Color.White,
                macroCarb.copy(alpha = 0.85f),
                Color.Transparent
            ),
            center = Offset.Zero,
            radius = density.run { 8.5.dp.toPx() }
        )
    }

    val fatPhotonBrush = remember(density, macroFat) {
        Brush.radialGradient(
            colors = listOf(
                Color.White,
                macroFat.copy(alpha = 0.85f),
                Color.Transparent
            ),
            center = Offset.Zero,
            radius = density.run { 8.5.dp.toPx() }
        )
    }

    val progressBarBrush = remember(macroProtein, macroFat, macroCarb) {
        Brush.horizontalGradient(listOf(macroProtein, macroFat, macroCarb))
    }

    // Root Container running GPU transforms
    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("quantum_loading_root")
            .background(bgColor)
            .graphicsLayer {
                val scale = exitScale.value * entranceScale.value
                scaleX = scale
                scaleY = scale
                alpha = exitAlpha.value * entranceAlpha.value
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = AppSpacing.Medium)
        ) {
            // Core & 3D Quantum Orbit System
            Box(
                modifier = Modifier.size(280.dp),
                contentAlignment = Alignment.Center
            ) {
                // Background Glow, Orbits and Bloom Flash
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val coreBobPx = (sin(tState.value) * bobAmpPx)
                    val centerOffset = Offset(size.width / 2f, size.height / 2f + coreBobPx)
                    val mult = orbitRadiusMultiplier.value

                    // 1. Volumetric Ambient Backlight
                    withTransform({
                        translate(centerOffset.x, centerOffset.y)
                    }) {
                        drawCircle(
                            brush = ambientGlowBrush,
                            radius = glowRadiusPx,
                            center = Offset.Zero,
                            alpha = 0.85f
                        )
                    }

                    // Helper to render an inclined quantum orbit
                    fun drawQuantumOrbit(
                        color: Color,
                        photonBrush: Brush,
                        inclinationDeg: Float,
                        rxBasePx: Float,
                        ryBasePx: Float,
                        particleAngleDeg: Float,
                        trailLengthDeg: Float = 50f
                    ) {
                        val rx = rxBasePx * mult
                        val ry = ryBasePx * mult
                        if (rx <= 0.5f || ry <= 0.5f) return

                        withTransform({
                            rotate(degrees = inclinationDeg, pivot = centerOffset)
                        }) {
                            val topLeft = Offset(centerOffset.x - rx, centerOffset.y - ry)
                            val ovalSize = Size(rx * 2f, ry * 2f)

                            // Base Elliptical Track
                            drawOval(
                                color = color.copy(alpha = 0.32f * mult),
                                topLeft = topLeft,
                                size = ovalSize,
                                style = orbitStroke
                            )

                            // Comet Trail Arc
                            val arcStart = particleAngleDeg - trailLengthDeg
                            drawArc(
                                color = color.copy(alpha = 0.65f * mult),
                                startAngle = arcStart,
                                sweepAngle = trailLengthDeg,
                                useCenter = false,
                                topLeft = topLeft,
                                size = ovalSize,
                                style = cometStroke
                            )

                            // Orbiting Photon Head
                            val rad = particleAngleDeg * DEG_TO_RAD
                            val headX = centerOffset.x + rx * cos(rad)
                            val headY = centerOffset.y + ry * sin(rad)
                            val headPos = Offset(headX, headY)

                            withTransform({
                                translate(headX, headY)
                            }) {
                                drawCircle(
                                    brush = photonBrush,
                                    center = Offset.Zero,
                                    radius = photonGlowRadiusPx,
                                    alpha = mult
                                )
                            }

                            drawCircle(
                                color = Color.White.copy(alpha = mult),
                                center = headPos,
                                radius = photonCoreRadiusPx
                            )

                            // Trailing Comet Sparks
                            for (i in 0 until 4) {
                                val sparkRad = (particleAngleDeg - ((i + 1) * 10f)) * DEG_TO_RAD
                                val sparkX = centerOffset.x + rx * cos(sparkRad)
                                val sparkY = centerOffset.y + ry * sin(sparkRad)
                                val sparkAlpha = (0.40f - i * 0.10f).coerceAtLeast(0f) * mult
                                drawCircle(
                                    color = color.copy(alpha = sparkAlpha),
                                    center = Offset(sparkX, sparkY),
                                    radius = sparkRadiiPx[i]
                                )
                            }
                        }
                    }

                    // 2. Three 3D Quantum Nutrient Orbits
                    // Protein: +35°, rx 100.dp, ry 38.dp
                    drawQuantumOrbit(
                        color = macroProtein,
                        photonBrush = proteinPhotonBrush,
                        inclinationDeg = 35f,
                        rxBasePx = orbitRadiiPx[0],
                        ryBasePx = orbitRadiiPx[1],
                        particleAngleDeg = proteinOrbitAngleState.value + progress.value * 180f
                    )

                    // Carb: -40°, rx 90.dp, ry 34.dp
                    drawQuantumOrbit(
                        color = macroCarb,
                        photonBrush = carbPhotonBrush,
                        inclinationDeg = -40f,
                        rxBasePx = orbitRadiiPx[2],
                        ryBasePx = orbitRadiiPx[3],
                        particleAngleDeg = carbOrbitAngleState.value - progress.value * 180f
                    )

                    // Fat: 0° equatorial, rx 110.dp, ry 30.dp
                    drawQuantumOrbit(
                        color = macroFat,
                        photonBrush = fatPhotonBrush,
                        inclinationDeg = 0f,
                        rxBasePx = orbitRadiiPx[4],
                        ryBasePx = orbitRadiiPx[5],
                        particleAngleDeg = fatOrbitAngleState.value + progress.value * 240f
                    )

                    // 3. Convergence Bloom Flash
                    if (bloomAlpha.value > 0.001f) {
                        withTransform({
                            translate(centerOffset.x, centerOffset.y)
                        }) {
                            drawCircle(
                                brush = bloomBrush,
                                center = Offset.Zero,
                                radius = bloomRadiusPx,
                                alpha = bloomAlpha.value
                            )
                        }
                    }
                }

                // Central Core Floating Symbol
                Image(
                    painter = painterResource(id = R.drawable.foodlab_launcher_symbol),
                    contentDescription = "FoodLab logo",
                    modifier = Modifier
                        .size(72.dp)
                        .graphicsLayer {
                            translationY = sin(tState.value) * bobAmpPx
                        },
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(AppSpacing.Medium))

            // Minimalist Apple-style Typography
            Text(
                text = "FOODLAB",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    letterSpacing = 2.sp,
                    lineBreak = LineBreak.Heading
                ),
                color = textPrimary
            )

            Spacer(modifier = Modifier.height(AppSpacing.Tight))

            Text(
                text = "CARICAMENTO",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.5.sp,
                    lineBreak = LineBreak.Heading
                ),
                color = textSecondary
            )

            Spacer(modifier = Modifier.height(AppSpacing.Medium))

            // Slim Gradient Progress Bar / Pill
            Box(
                modifier = Modifier
                    .width(180.dp)
                    .height(AppSpacing.Micro)
                    .clip(RoundedCornerShape(99.dp))
                    .background(progressBarBg.copy(alpha = 0.5f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = progress.value.coerceIn(0f, 1f)
                            transformOrigin = TransformOrigin(0f, 0.5f)
                        }
                        .background(progressBarBrush)
                )
            }
        }
    }
}
