package com.example.ui.foundation

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.view.Gravity
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private tailrec fun Context.findHostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostActivity()
    else -> null
}

private fun readBottomInsetPx(
    view: android.view.View,
    hostRoot: android.view.View?,
    includeIme: Boolean
): Int {
    val navTypes = WindowInsetsCompat.Type.navigationBars() or WindowInsetsCompat.Type.displayCutout()
    val viewInsets = try {
        ViewCompat.getRootWindowInsets(view)
    } catch (_: Throwable) {
        null
    }
    val hostInsets = try {
        if (hostRoot != null && hostRoot !== view) {
            ViewCompat.getRootWindowInsets(hostRoot)
        } else {
            null
        }
    } catch (_: Throwable) {
        null
    }
    val viewNavBottom = viewInsets?.getInsets(navTypes)?.bottom ?: 0
    val hostNavBottom = hostInsets?.getInsets(navTypes)?.bottom ?: 0
    val navBottom = if (viewNavBottom > 0) viewNavBottom else hostNavBottom
    if (!includeIme) return navBottom

    // Prefer the view's own WindowInsetsCompat for IME so a stale host IME inset cannot
    // latch the dialog above the bottom edge after the keyboard closes.
    val imeType = WindowInsetsCompat.Type.ime()
    val imeBottom = when {
        viewInsets != null -> viewInsets.getInsets(imeType).bottom
        hostInsets != null -> hostInsets.getInsets(imeType).bottom
        else -> 0
    }
    return maxOf(navBottom, imeBottom)
}

private fun readTopInsetPx(view: android.view.View, hostRoot: android.view.View?): Int {
    val types = WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.displayCutout()
    val viewTop = try {
        ViewCompat.getRootWindowInsets(view)?.getInsets(types)?.top ?: 0
    } catch (_: Throwable) {
        0
    }
    if (viewTop > 0) return viewTop
    return try {
        if (hostRoot != null && hostRoot !== view) {
            ViewCompat.getRootWindowInsets(hostRoot)?.getInsets(types)?.top ?: 0
        } else {
            0
        }
    } catch (_: Throwable) {
        0
    }
}

private fun readHorizontalInsetsPx(
    view: android.view.View,
    hostRoot: android.view.View?
): Pair<Int, Int> {
    val types = WindowInsetsCompat.Type.navigationBars() or WindowInsetsCompat.Type.displayCutout()
    val viewInsets = try {
        ViewCompat.getRootWindowInsets(view)?.getInsets(types)
    } catch (_: Throwable) {
        null
    }
    val hostInsets = try {
        if (hostRoot != null && hostRoot !== view) {
            ViewCompat.getRootWindowInsets(hostRoot)?.getInsets(types)
        } else {
            null
        }
    } catch (_: Throwable) {
        null
    }
    val left = if ((viewInsets?.left ?: 0) > 0) viewInsets!!.left else hostInsets?.left ?: 0
    val right = if ((viewInsets?.right ?: 0) > 0) viewInsets!!.right else hostInsets?.right ?: 0
    return left to right
}

private data class SafeWindowInsets(
    val top: Dp,
    val bottom: Dp,
    val start: Dp,
    val end: Dp
)

@Composable
private fun rememberSafeWindowInsets(
    includeTop: Boolean,
    includeIme: Boolean
): SafeWindowInsets {
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val view = LocalView.current
    val hostRoot = remember(view) { view.context.findHostActivity()?.window?.decorView }
    val composeTop = if (includeTop) {
        WindowInsets.statusBars.union(WindowInsets.displayCutout)
            .asPaddingValues().calculateTopPadding()
    } else {
        0.dp
    }
    val composeBottom = (if (includeIme) {
        WindowInsets.navigationBars.union(WindowInsets.ime)
    } else {
        WindowInsets.navigationBars
    }).asPaddingValues().calculateBottomPadding()
    val composeHorizontal = WindowInsets.navigationBars.union(WindowInsets.displayCutout).asPaddingValues()
    val composeLeft = composeHorizontal.calculateLeftPadding(layoutDirection)
    val composeRight = composeHorizontal.calculateRightPadding(layoutDirection)

    var liveTopPx by remember(view, includeTop) {
        mutableIntStateOf(if (includeTop) readTopInsetPx(view, hostRoot) else 0)
    }
    var liveBottomPx by remember(view, includeIme) {
        mutableIntStateOf(readBottomInsetPx(view, hostRoot, includeIme))
    }
    var liveHorizontalPx by remember(view) {
        mutableStateOf(readHorizontalInsetsPx(view, hostRoot))
    }

    DisposableEffect(view, hostRoot, includeTop, includeIme) {
        val update = {
            if (includeTop) {
                val nextTop = readTopInsetPx(view, hostRoot)
                if (nextTop != liveTopPx) liveTopPx = nextTop
            }
            val nextBottom = readBottomInsetPx(view, hostRoot, includeIme)
            if (nextBottom != liveBottomPx) liveBottomPx = nextBottom
            val nextHorizontal = readHorizontalInsetsPx(view, hostRoot)
            if (nextHorizontal != liveHorizontalPx) liveHorizontalPx = nextHorizontal
        }
        val listener = ViewTreeObserver.OnGlobalLayoutListener { update() }
        val viewObserver = view.viewTreeObserver
        if (viewObserver.isAlive) viewObserver.addOnGlobalLayoutListener(listener)
        val externalHost = hostRoot?.takeIf { it !== view }
        val hostObserver = externalHost?.viewTreeObserver
        if (hostObserver != null && hostObserver.isAlive) hostObserver.addOnGlobalLayoutListener(listener)
        update()
        onDispose {
            if (view.viewTreeObserver.isAlive) {
                view.viewTreeObserver.removeOnGlobalLayoutListener(listener)
            }
            if (externalHost != null && externalHost.viewTreeObserver.isAlive) {
                externalHost.viewTreeObserver.removeOnGlobalLayoutListener(listener)
            }
        }
    }

    val top = if (includeTop) maxOf(composeTop, with(density) { liveTopPx.toDp() }) else 0.dp
    val bottom = maxOf(composeBottom, with(density) { liveBottomPx.toDp() })
    val left = maxOf(composeLeft, with(density) { liveHorizontalPx.first.toDp() })
    val right = maxOf(composeRight, with(density) { liveHorizontalPx.second.toDp() })
    val start = if (layoutDirection == LayoutDirection.Rtl) right else left
    val end = if (layoutDirection == LayoutDirection.Rtl) left else right
    return SafeWindowInsets(top = top, bottom = bottom, start = start, end = end)
}

/**
 * Computes a live, reliable bottom system-bar / gesture-bar inset (plus IME when open).
 * Falls back to the host Activity's decorView rootWindowInsets when a Dialog or
 * ModalBottomSheet window reports 0dp on Android 15/16 edge-to-edge or OEM skins.
 */
@Composable
fun rememberSafeBottomInset(includeIme: Boolean = true): Dp =
    rememberSafeWindowInsets(includeTop = false, includeIme = includeIme).bottom

/**
 * Applies guaranteed bottom clearance above the Android gesture bar / 3-button navigation bar
 * (and keyboard when `includeIme = true`) plus optional extra visual breathing room.
 */
@Composable
fun Modifier.safeBottomInsetPadding(
    extra: Dp = 0.dp,
    includeIme: Boolean = true
): Modifier = this.padding(bottom = rememberSafeBottomInset(includeIme = includeIme) + extra)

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
    val isCenteredPopup = contentAlignment == Alignment.Center
    val motionAllowed = animatorDurationScale() > 0f
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val currentOnDismiss by rememberUpdatedState(onDismissRequest)
    val dir = if (fromBottom) 1f else -1f

    val slideProgress = remember { Animatable(if (motionAllowed) 0f else 1f) }
    val dragOffsetPx = remember { mutableFloatStateOf(0f) }
    var settleJob by remember { mutableStateOf<Job?>(null) }
    var sheetHeightPx by remember { mutableFloatStateOf(with(density) { 420.dp.toPx() }) }
    var isDismissing by remember { mutableStateOf(false) }

    val triggerDismiss: (Float) -> Unit = remember(motionAllowed, dir, isCenteredPopup) {
        { initialVelocity ->
            if (!isDismissing) {
                isDismissing = true
                settleJob?.cancel()
                scope.launch {
                    if (motionAllowed) {
                        if (isCenteredPopup) {
                            slideProgress.animateTo(
                                targetValue = 0f,
                                animationSpec = tween(durationMillis = 145, easing = FastOutLinearInEasing)
                            )
                        } else {
                            val exitTarget = sheetHeightPx.coerceAtLeast(1f) * dir
                            animate(
                                initialValue = dragOffsetPx.floatValue,
                                targetValue = exitTarget,
                                initialVelocity = initialVelocity,
                                animationSpec = tween(durationMillis = 155, easing = LinearOutSlowInEasing)
                            ) { value, _ ->
                                dragOffsetPx.floatValue = value
                            }
                            slideProgress.snapTo(0f)
                        }
                    } else {
                        slideProgress.snapTo(0f)
                    }
                    currentOnDismiss()
                }
            }
        }
    }

    val settleToZero: (Float) -> Unit = remember {
        { initialVelocity ->
            if (!isDismissing) {
                settleJob?.cancel()
                val start = dragOffsetPx.floatValue
                if (start != 0f) {
                    settleJob = scope.launch {
                        animate(
                            initialValue = start,
                            targetValue = 0f,
                            initialVelocity = initialVelocity,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) { value, _ ->
                            dragOffsetPx.floatValue = value
                        }
                    }
                }
            }
        }
    }

    val dismissAction = remember(triggerDismiss) { { triggerDismiss(0f) } }

    LaunchedEffect(motionAllowed, isCenteredPopup) {
        if (motionAllowed) {
            slideProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = if (isCenteredPopup) 220 else 240,
                    easing = if (isCenteredPopup) FastOutSlowInEasing else LinearOutSlowInEasing
                )
            )
        } else {
            slideProgress.snapTo(1f)
        }
    }

    val scrimAlpha = (slideProgress.value * (1f - (dragOffsetPx.floatValue * dir / sheetHeightPx.coerceAtLeast(1f)).coerceIn(0f, 1f)))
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
                window.setGravity(Gravity.FILL)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    window.attributes = window.attributes.apply {
                        layoutInDisplayCutoutMode =
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                            } else {
                                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                            }
                    }
                }
                window.statusBarColor = android.graphics.Color.TRANSPARENT
                window.navigationBarColor = android.graphics.Color.TRANSPARENT
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    window.isNavigationBarContrastEnforced = false
                    window.isStatusBarContrastEnforced = false
                }
                window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
            }
        }
        val safeInsets = rememberSafeWindowInsets(includeTop = true, includeIme = true)
        val safeTop = safeInsets.top
        val safeBottom = safeInsets.bottom
        val safeStart = safeInsets.start
        val safeEnd = safeInsets.end

        BackHandler(enabled = !isDismissing, onBack = dismissAction)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(scrimColor.copy(alpha = scrimColor.alpha * scrimAlpha))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClickLabel = "Chiudi",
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
            val availableHeight = maxHeight
            val maxDragThresholdPx = with(density) { 120.dp.toPx() }
            val dismissNestedScroll = remember(dir, maxDragThresholdPx, isDismissing) {
                object : NestedScrollConnection {
                    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                        if (isDismissing || source != NestedScrollSource.UserInput) return Offset.Zero
                        val current = dragOffsetPx.floatValue
                        if (current * dir > 0f && available.y * dir < 0f) {
                            settleJob?.cancel()
                            val next = if ((current + available.y) * dir <= 0f) 0f else current + available.y
                            dragOffsetPx.floatValue = next
                            return Offset(0f, next - current)
                        }
                        return Offset.Zero
                    }

                    override fun onPostScroll(
                        consumed: Offset,
                        available: Offset,
                        source: NestedScrollSource
                    ): Offset {
                        if (isDismissing || source != NestedScrollSource.UserInput || available.y == 0f) {
                            return Offset.Zero
                        }
                        // Only absorb overscroll in the dismissal direction; leave opposite overscroll unconsumed.
                        if (available.y * dir > 0f) {
                            settleJob?.cancel()
                            dragOffsetPx.floatValue += available.y
                            return Offset(0f, available.y)
                        }
                        return Offset.Zero
                    }

                    override suspend fun onPreFling(available: Velocity): Velocity {
                        if (isDismissing || dragOffsetPx.floatValue * dir <= 0f) return Velocity.Zero
                        val threshold = minOf(sheetHeightPx * 0.25f, maxDragThresholdPx)
                        val displaced = dragOffsetPx.floatValue * dir
                        val flicked = available.y * dir > 450f
                        if (displaced > threshold || flicked) {
                            triggerDismiss(available.y)
                        } else {
                            settleToZero(available.y)
                        }
                        return available
                    }
                }
            }
            val dragDismissModifier = if (isCenteredPopup) {
                Modifier
            } else {
                Modifier
                    .nestedScroll(dismissNestedScroll)
                    .pointerInput(fromBottom, isDismissing) {
                        if (isDismissing) return@pointerInput
                        val velocityTracker = VelocityTracker()
                        detectVerticalDragGestures(
                            onDragStart = {
                                velocityTracker.resetTracking()
                            },
                            onVerticalDrag = { change, dragAmount ->
                                val current = dragOffsetPx.floatValue
                                val next = current + dragAmount
                                // Never consume opposite-direction overscroll.
                                if (next * dir >= 0f || current * dir > 0f) {
                                    change.consume()
                                    settleJob?.cancel()
                                    velocityTracker.addPosition(change.uptimeMillis, change.position)
                                    dragOffsetPx.floatValue = if (next * dir >= 0f) next else 0f
                                }
                            },
                            onDragEnd = {
                                val velocityY = velocityTracker.calculateVelocity().y
                                val threshold = minOf(sheetHeightPx * 0.25f, maxDragThresholdPx)
                                val displaced = dragOffsetPx.floatValue * dir
                                val flicked = velocityY * dir > 450f && displaced >= 0f
                                if (displaced > threshold || flicked) {
                                    triggerDismiss(velocityY)
                                } else {
                                    settleToZero(velocityY)
                                }
                            },
                            onDragCancel = {
                                settleToZero(0f)
                            }
                        )
                    }
            }
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .widthIn(max = maxWidth)
                    .heightIn(max = availableHeight)
                    .onSizeChanged { size ->
                        if (size.height > 0) {
                            sheetHeightPx = size.height.toFloat()
                        }
                    }
                    .graphicsLayer {
                        if (isCenteredPopup) {
                            val p = slideProgress.value
                            val s = 0.93f + (0.07f * p)
                            scaleX = s
                            scaleY = s
                            alpha = p
                        } else {
                            val enterOffset = (1f - slideProgress.value) * sheetHeightPx * dir
                            translationY = enterOffset + dragOffsetPx.floatValue
                        }
                    }
                    .then(dragDismissModifier)
                    .pointerInput(Unit) {
                        detectTapGestures { }
                    }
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
    val motionAllowed = animatorDurationScale() > 0f
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val dir = if (fromBottom) 1f else -1f
    val offsetY = remember { Animatable(0f) }
    var snapJob by remember { mutableStateOf<Job?>(null) }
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
        .pointerInput(fromBottom, motionAllowed) {
            val velocityTracker = VelocityTracker()
            detectVerticalDragGestures(
                onDragStart = {
                    snapJob?.cancel()
                    velocityTracker.resetTracking()
                },
                onVerticalDrag = { change, dragAmount ->
                    val next = offsetY.value + dragAmount
                    if (next * dir >= 0f || offsetY.value * dir > 0f) {
                        change.consume()
                        snapJob?.cancel()
                        velocityTracker.addPosition(change.uptimeMillis, change.position)
                        val value = if (next * dir >= 0f) next else AppleSprings.rubberBand(next, rubberMaxPx, rubberResistPx)
                        snapJob = scope.launch { offsetY.snapTo(value) }
                    }
                },
                onDragEnd = {
                    snapJob?.cancel()
                    val velocityY = velocityTracker.calculateVelocity().y
                    if (offsetY.value * dir > thresholdPx || velocityY * dir > 450f) {
                        snapJob = scope.launch {
                            if (motionAllowed) {
                                offsetY.animateTo(
                                    targetValue = itemHeightPx * dir,
                                    initialVelocity = velocityY,
                                    animationSpec = tween(durationMillis = 155, easing = LinearOutSlowInEasing)
                                )
                            } else {
                                offsetY.snapTo(itemHeightPx * dir)
                            }
                            currentOnDismiss()
                            offsetY.snapTo(0f)
                        }
                    } else {
                        snapJob = scope.launch {
                            if (motionAllowed) {
                                offsetY.animateTo(
                                    targetValue = 0f,
                                    initialVelocity = velocityY,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            } else {
                                offsetY.snapTo(0f)
                            }
                        }
                    }
                },
                onDragCancel = {
                    snapJob?.cancel()
                    snapJob = scope.launch {
                        if (motionAllowed) {
                            offsetY.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                        } else {
                            offsetY.snapTo(0f)
                        }
                    }
                }
            )
        }
}
