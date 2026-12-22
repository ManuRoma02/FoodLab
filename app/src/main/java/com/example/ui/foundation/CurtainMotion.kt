package com.example.ui.foundation

import android.app.Activity
import android.os.Build
import android.view.ViewGroup
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.launch

/**
 * Computes a reliable bottom system-bar / gesture-bar inset (plus IME when open).
 * Falls back to the host Activity's decorView rootWindowInsets when a Dialog or
 * ModalBottomSheet window reports 0dp on Android 15/16 edge-to-edge or OEM skins.
 */
@Composable
fun rememberSafeBottomInset(includeIme: Boolean = true): Dp {
    val density = LocalDensity.current
    val view = LocalView.current
    val composeInsets = if (includeIme) {
        WindowInsets.navigationBars.union(WindowInsets.ime)
    } else {
        WindowInsets.navigationBars
    }
    val composeBottom = composeInsets.asPaddingValues().calculateBottomPadding()

    val hostFallbackPx = remember(view) {
        try {
            val hostRoot = (view.context as? Activity)?.window?.decorView ?: view
            val rootInsets = ViewCompat.getRootWindowInsets(hostRoot)
            rootInsets?.getInsets(
                WindowInsetsCompat.Type.navigationBars() or WindowInsetsCompat.Type.displayCutout()
            )?.bottom ?: 0
        } catch (_: Throwable) {
            0
        }
    }
    val hostBottom = with(density) { hostFallbackPx.toDp() }
    return maxOf(composeBottom, hostBottom)
}

/**
 * Applies guaranteed bottom clearance above the Android gesture bar / 3-button navigation bar
 * (and keyboard when `includeIme = true`) plus optional extra visual breathing room.
 */
@Composable
fun Modifier.safeBottomInsetPadding(
    extra: Dp = 0.dp,
    includeIme: Boolean = true
): Modifier = this.padding(bottom = rememberSafeBottomInset(includeIme = includeIme) + extra)

@Composable
private fun rememberSafeTopInset(): Dp {
    val density = LocalDensity.current
    val view = LocalView.current
    val composeTop = WindowInsets.statusBars.union(WindowInsets.displayCutout)
        .asPaddingValues().calculateTopPadding()
    val hostTopPx = remember(view) {
        try {
            val hostRoot = (view.context as? Activity)?.window?.decorView ?: view
            ViewCompat.getRootWindowInsets(hostRoot)?.getInsets(
                WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.displayCutout()
            )?.top ?: 0
        } catch (_: Throwable) {
            0
        }
    }
    return maxOf(composeTop, with(density) { hostTopPx.toDp() })
}

/**
 * Shared curtain modal container with exact reverse-path enter/exit and 1:1 finger swipe-to-dismiss.
 *
 * - Bottom-anchored (`fromBottom = true`): enters bottom->top, exits top->bottom, drag down to dismiss.
 * - Top-anchored (`fromBottom = false`): enters top->bottom, exits bottom->top, drag up to dismiss.
 */
@Composable
fun CurtainModalOverlay(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    fromBottom: Boolean = true,
    scrimColor: Color = Color.Black.copy(alpha = 0.56f),
    maxWidth: Dp = 480.dp,
    horizontalPadding: Dp = 16.dp,
    verticalPadding: Dp = 24.dp,
    contentAlignment: Alignment = if (fromBottom) Alignment.BottomCenter else Alignment.TopCenter,
    content: @Composable (dismissWithAnimation: () -> Unit) -> Unit
) {
    val motionAllowed = animatorDurationScale() > 0f
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val currentOnDismiss by rememberUpdatedState(onDismissRequest)
    val dir = if (fromBottom) 1f else -1f

    val slideProgress = remember { Animatable(if (motionAllowed) 0f else 1f) }
    val dragOffsetY = remember { Animatable(0f) }
    var sheetHeightPx by remember { mutableFloatStateOf(with(density) { 420.dp.toPx() }) }
    var isDismissing by remember { mutableStateOf(false) }

    val triggerDismiss: (Float) -> Unit = remember(motionAllowed, dir) {
        { initialVelocity ->
            if (!isDismissing) {
                isDismissing = true
                scope.launch {
                    if (motionAllowed) {
                        val exitTarget = sheetHeightPx.coerceAtLeast(1f) * dir
                        dragOffsetY.animateTo(
                            targetValue = exitTarget,
                            initialVelocity = initialVelocity,
                            animationSpec = tween(durationMillis = 190, easing = LinearOutSlowInEasing)
                        )
                        slideProgress.snapTo(0f)
                    } else {
                        slideProgress.snapTo(0f)
                    }
                    currentOnDismiss()
                }
            }
        }
    }

    val dismissAction = remember(triggerDismiss) { { triggerDismiss(0f) } }

    LaunchedEffect(motionAllowed) {
        if (motionAllowed) {
            slideProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 240, easing = LinearOutSlowInEasing)
            )
        } else {
            slideProgress.snapTo(1f)
        }
    }

    val scrimAlpha = (slideProgress.value * (1f - (dragOffsetY.value * dir / sheetHeightPx.coerceAtLeast(1f)).coerceIn(0f, 1f)))
        .coerceIn(0f, 1f)

    Dialog(
        onDismissRequest = dismissAction,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val dialogView = LocalView.current
        @Suppress("DEPRECATION")
        SideEffect {
            val window = (dialogView.parent as? DialogWindowProvider)?.window
            if (window != null) {
                WindowCompat.setDecorFitsSystemWindows(window, false)
                window.setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                window.statusBarColor = android.graphics.Color.TRANSPARENT
                window.navigationBarColor = android.graphics.Color.TRANSPARENT
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    window.isNavigationBarContrastEnforced = false
                    window.isStatusBarContrastEnforced = false
                }
                window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
            }
        }
        val layoutDirection = LocalLayoutDirection.current
        val cutoutPadding = WindowInsets.displayCutout.asPaddingValues()
        val safeTop = rememberSafeTopInset()
        val safeBottom = rememberSafeBottomInset(includeIme = true)
        val safeStart = cutoutPadding.calculateLeftPadding(layoutDirection)
        val safeEnd = cutoutPadding.calculateRightPadding(layoutDirection)

        BackHandler(enabled = !isDismissing, onBack = dismissAction)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(scrimColor.copy(alpha = scrimColor.alpha * scrimAlpha))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = dismissAction
                )
                .padding(
                    start = safeStart + horizontalPadding,
                    end = safeEnd + horizontalPadding,
                    top = safeTop + verticalPadding,
                    bottom = safeBottom + verticalPadding
                ),
            contentAlignment = contentAlignment
        ) {
            val maxDragThresholdPx = with(density) { 120.dp.toPx() }
            val rubberBandMaxPx = with(density) { 48.dp.toPx() }
            val rubberBandResistPx = with(density) { 140.dp.toPx() }
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .widthIn(max = maxWidth)
                    .onSizeChanged { size ->
                        if (size.height > 0) {
                            sheetHeightPx = size.height.toFloat()
                        }
                    }
                    .graphicsLayer {
                        val enterOffset = (1f - slideProgress.value) * sheetHeightPx * dir
                        translationY = enterOffset + dragOffsetY.value
                    }
                    .pointerInput(fromBottom, isDismissing) {
                        if (isDismissing) return@pointerInput
                        val velocityTracker = VelocityTracker()
                        detectVerticalDragGestures(
                            onDragStart = {
                                velocityTracker.resetTracking()
                            },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                velocityTracker.addPosition(change.uptimeMillis, change.position)
                                val next = dragOffsetY.value + dragAmount
                                val resisted = if (next * dir >= 0f) {
                                    next
                                } else {
                                    AppleSprings.rubberBand(
                                        overscroll = next,
                                        maxStretch = rubberBandMaxPx,
                                        resistance = rubberBandResistPx
                                    )
                                }
                                scope.launch { dragOffsetY.snapTo(resisted) }
                            },
                            onDragEnd = {
                                val velocityY = velocityTracker.calculateVelocity().y
                                val threshold = minOf(sheetHeightPx * 0.25f, maxDragThresholdPx)
                                val displaced = dragOffsetY.value * dir
                                val flicked = velocityY * dir > 450f
                                if (displaced > threshold || flicked) {
                                    triggerDismiss(velocityY)
                                } else {
                                    scope.launch {
                                        dragOffsetY.animateTo(
                                            targetValue = 0f,
                                            initialVelocity = velocityY,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioNoBouncy,
                                                stiffness = Spring.StiffnessMediumLow
                                            )
                                        )
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch {
                                    dragOffsetY.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                }
                            }
                        )
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                content(dismissAction)
            }
        }
    }
}

/**
 * Reusable vertical swipe-to-dismiss modifier for inline curtains and banners.
 * Follows the finger 1:1 along the dismissal edge (`fromBottom = false` pushes UP to dismiss).
 */
@Composable
fun Modifier.swipeToDismissCurtain(
    fromBottom: Boolean,
    enabled: Boolean = true,
    onDismiss: () -> Unit
): Modifier {
    if (!enabled) return this
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val dir = if (fromBottom) 1f else -1f
    val offsetY = remember { Animatable(0f) }
    var itemHeightPx by remember { mutableFloatStateOf(with(density) { 80.dp.toPx() }) }
    val thresholdPx = with(density) { 48.dp.toPx() }
    val rubberMaxPx = with(density) { 28.dp.toPx() }
    val rubberResistPx = with(density) { 100.dp.toPx() }

    return this
        .onSizeChanged { if (it.height > 0) itemHeightPx = it.height.toFloat() }
        .graphicsLayer {
            translationY = offsetY.value
            val progress = (offsetY.value * dir / itemHeightPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
            alpha = 1f - (progress * 0.45f)
        }
        .pointerInput(fromBottom) {
            val velocityTracker = VelocityTracker()
            detectVerticalDragGestures(
                onDragStart = { velocityTracker.resetTracking() },
                onVerticalDrag = { change, dragAmount ->
                    val next = offsetY.value + dragAmount
                    if (next * dir >= 0f || offsetY.value * dir > 0f) {
                        change.consume()
                        velocityTracker.addPosition(change.uptimeMillis, change.position)
                        val value = if (next * dir >= 0f) next else AppleSprings.rubberBand(next, rubberMaxPx, rubberResistPx)
                        scope.launch { offsetY.snapTo(value) }
                    }
                },
                onDragEnd = {
                    val velocityY = velocityTracker.calculateVelocity().y
                    if (offsetY.value * dir > thresholdPx || velocityY * dir > 450f) {
                        scope.launch {
                            offsetY.animateTo(
                                targetValue = itemHeightPx * dir,
                                initialVelocity = velocityY,
                                animationSpec = tween(durationMillis = 160, easing = LinearOutSlowInEasing)
                            )
                            currentOnDismiss()
                            offsetY.snapTo(0f)
                        }
                    } else {
                        scope.launch {
                            offsetY.animateTo(
                                targetValue = 0f,
                                initialVelocity = velocityY,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                        }
                    }
                },
                onDragCancel = {
                    scope.launch {
                        offsetY.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                    }
                }
            )
        }
}
