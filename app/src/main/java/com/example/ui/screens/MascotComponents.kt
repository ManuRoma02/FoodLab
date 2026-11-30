package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import com.example.ui.foundation.animatorDurationScale
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.NothingPocketOperatorLcd
import com.example.ui.theme.isNothingOs
import com.example.util.LocalSoundManager
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

sealed interface MascotState {
    data object Idle : MascotState
    data object OverTarget : MascotState
    data object Typing : MascotState
    data object Studying : MascotState
    data object Cooking : MascotState
    data object Party : MascotState
    data object Wave : MascotState
}

/**
 * Interactive mascot composable with drag rotation, spring bounce, and state-based animations.
 */
@Composable
fun AnimatedFoodLabMascot(
    state: MascotState = MascotState.Idle,
    modifier: Modifier = Modifier,
    isActive: Boolean = true
) {
    if (androidx.compose.material3.MaterialTheme.isNothingOs) {
        NothingPocketOperatorLcd(
            isOverLimit = state is MascotState.OverTarget,
            isTyping = state is MascotState.Typing,
            modifier = modifier,
            isActive = isActive
        )
        return
    }
    val soundManager = LocalSoundManager.current
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current
    val motionAllowed = animatorDurationScale() > 0f
    val animateIdle = motionAllowed && isActive

    // Interactive 3D Drag Rotation & Physics
    val rotX = remember { Animatable(0f) }
    val rotY = remember { Animatable(0f) }
    val tapLift = remember { Animatable(0f) }
    val tapScaleX = remember { Animatable(1f) }
    val tapScaleY = remember { Animatable(1f) }
    var tapSequence by remember { mutableIntStateOf(0) }

    LaunchedEffect(tapSequence) {
        if (tapSequence == 0) return@LaunchedEffect
        if (!motionAllowed) return@LaunchedEffect
        coroutineScope {
            val recoverySpring = spring<Float>(
                dampingRatio = 0.68f,
                stiffness = 750f
            )
            launch {
                tapLift.animateTo(-24f, tween(65, easing = FastOutSlowInEasing))
                tapLift.animateTo(0f, recoverySpring)
            }
            launch {
                // Organic jelly squash & stretch on tap
                tapScaleX.animateTo(1.18f, tween(60, easing = FastOutSlowInEasing))
                tapScaleX.animateTo(1f, recoverySpring)
            }
            launch {
                tapScaleY.animateTo(0.85f, tween(60, easing = FastOutSlowInEasing))
                tapScaleY.animateTo(1f, recoverySpring)
            }
        }
    }

    // Breathing and floating animation (only active when reduced motion is off and page is active)
    val idlePhaseState: State<Float>
    val glowPulseState: State<Float>
    if (animateIdle) {
        val motion = rememberInfiniteTransition(label = "MascotAliveMotion")
        idlePhaseState = motion.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(2800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "MascotIdlePhase"
        )
        glowPulseState = motion.animateFloat(
            initialValue = 0.25f,
            targetValue = 0.60f,
            animationSpec = infiniteRepeatable(
                animation = tween(1800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "MascotGlowPulse"
        )
    } else {
        idlePhaseState = remember { mutableFloatStateOf(0f) }
        glowPulseState = remember { mutableFloatStateOf(0.425f) }
    }

    // State Reactive Colors
    val targetPrimaryColor = when (state) {
        is MascotState.OverTarget -> Color(0xFFEF4444)
        is MascotState.Party -> Color(0xFFFFD600)
        is MascotState.Typing -> Color(0xFF38BDF8)
        is MascotState.Cooking -> Color(0xFFF97316)
        else -> Color(0xFF22C55E)
    }
    val primaryAuraColorState = animateColorAsState(
        targetValue = targetPrimaryColor,
        animationSpec = tween(if (motionAllowed) 200 else 0),
        label = "AuraColor"
    )

    // Cached unit radial gradient for contact shadow to avoid per-frame Brush allocations
    val shadowBrush = remember {
        Brush.radialGradient(
            colors = listOf(
                Color.Black.copy(alpha = 0.55f),
                Color.Black.copy(alpha = 0.18f),
                Color.Transparent
            ),
            center = Offset.Zero,
            radius = 1f
        )
    }

    // State Motion Multipliers
    val bobMultiplier = when (state) {
        is MascotState.Party -> 12f
        is MascotState.Typing -> 6f
        is MascotState.OverTarget -> 4f
        else -> 8f
    }

    val swayMultiplier = when (state) {
        is MascotState.Party -> 14f
        is MascotState.Typing -> 8f
        else -> 6f
    }

    Box(
        modifier = modifier
            .pointerInput(motionAllowed) {
                val dragRecoverySpring = spring<Float>(
                    dampingRatio = 0.72f,
                    stiffness = 750f
                )
                detectDragGestures(
                    onDragEnd = {
                        coroutineScope.launch {
                            if (motionAllowed) {
                                launch { rotX.animateTo(0f, dragRecoverySpring) }
                                launch { rotY.animateTo(0f, dragRecoverySpring) }
                            } else {
                                rotX.snapTo(0f)
                                rotY.snapTo(0f)
                            }
                        }
                    },
                    onDragCancel = {
                        coroutineScope.launch {
                            if (motionAllowed) {
                                launch { rotX.animateTo(0f, dragRecoverySpring) }
                                launch { rotY.animateTo(0f, dragRecoverySpring) }
                            } else {
                                rotX.snapTo(0f)
                                rotY.snapTo(0f)
                            }
                        }
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        coroutineScope.launch(start = CoroutineStart.UNDISPATCHED) {
                            val newRotY = (rotY.value + dragAmount.x * 0.5f).coerceIn(-40f, 40f)
                            val newRotX = (rotX.value - dragAmount.y * 0.5f).coerceIn(-35f, 35f)
                            rotY.snapTo(newRotY)
                            rotX.snapTo(newRotX)
                        }
                    }
                )
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                soundManager.playSound("power_up")
                tapSequence += 1
            }
            .semantics {
                contentDescription = "Mascot FoodLab"
            },
        contentAlignment = Alignment.Center
    ) {
        // 1. Dynamic 3D Contact Shadow
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val shadowWidth = size.width * (0.65f * tapScaleX.value)
                    val shadowHeight = size.height * 0.15f * (1f - (tapLift.value / -50f).coerceIn(0f, 0.4f))
                    val shadowOffsetX = size.width * 0.5f + (rotY.value * 0.65f)
                    val shadowOffsetY = size.height * 0.88f - (rotX.value * 0.35f)
                    val shadowAlpha = (1f - (-tapLift.value / 35f).coerceIn(0f, 0.5f))

                    withTransform({
                        translate(left = shadowOffsetX, top = shadowOffsetY)
                        scale(scaleX = shadowWidth * 0.5f, scaleY = shadowHeight * 0.5f, pivot = Offset.Zero)
                    }) {
                        drawCircle(
                            brush = shadowBrush,
                            radius = 1f,
                            center = Offset.Zero,
                            alpha = shadowAlpha
                        )
                    }
                }
        )

        // 2. Volumetric Ambient Backlight Aura (unit radial gradient cached per color)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val auraRadius = size.minDimension * 0.55f
                    var cachedColor = Color.Unspecified
                    var cachedBrush: Brush? = null

                    onDrawBehind {
                        val lightSourceX = size.width * 0.5f + (rotY.value * 1.5f)
                        val lightSourceY = size.height * 0.5f - (rotX.value * 1.5f)
                        val auraColor = primaryAuraColorState.value
                        val pulse = glowPulseState.value

                        val brush = if (auraColor == cachedColor && cachedBrush != null) {
                            cachedBrush!!
                        } else {
                            cachedColor = auraColor
                            Brush.radialGradient(
                                colors = listOf(
                                    auraColor.copy(alpha = 0.38f),
                                    auraColor.copy(alpha = 0.12f),
                                    Color.Transparent
                                ),
                                center = Offset.Zero,
                                radius = 1f
                            ).also { cachedBrush = it }
                        }

                        withTransform({
                            translate(left = lightSourceX, top = lightSourceY)
                            scale(scaleX = auraRadius, scaleY = auraRadius, pivot = Offset.Zero)
                        }) {
                            drawCircle(
                                brush = brush,
                                radius = 1f,
                                center = Offset.Zero,
                                alpha = pulse
                            )
                        }
                    }
                }
        )

        // 3. Mascot rendering with motion and tilt (GPU RenderThread only)
        Image(
            painter = painterResource(R.drawable.foodlab_mascot_duo),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val currentPhase = idlePhaseState.value
                    val idleBob = if (animateIdle) sin(currentPhase) * bobMultiplier else 0f
                    val idleBreath = if (animateIdle) 1f + sin(currentPhase * 1.5f) * 0.035f else 1f
                    val idleSway = if (animateIdle) sin(currentPhase * 0.8f) * swayMultiplier else 0f
                    val idleTiltX = if (animateIdle) cos(currentPhase) * 4f else 0f

                    // Camera perspective depth
                    cameraDistance = 12f * density.density

                    // 3D Rotations
                    rotationX = rotX.value + idleTiltX
                    rotationY = rotY.value + idleSway
                    rotationZ = (rotY.value * 0.15f) + if (animateIdle) sin(currentPhase) * 2.5f else 0f

                    // 3D Translations & Scaling
                    translationX = (rotY.value * 0.4f).dp.toPx()
                    translationY = (idleBob + tapLift.value + (rotX.value * 0.3f)).dp.toPx()
                    scaleX = idleBreath * tapScaleX.value
                    scaleY = (2f - idleBreath) * tapScaleY.value

                    transformOrigin = TransformOrigin(0.5f, 0.85f)
                }
        )
    }
}
