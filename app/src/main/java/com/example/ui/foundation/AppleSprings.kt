package com.example.ui.foundation

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

/**
 * Crisp high-responsiveness Apple physics spring curve.
 * Damping ratio = 0.86f (snappy deceleration, zero sluggish tail).
 * Stiffness = 650f (immediate tactile response).
 */
fun <T> appleSpring(
    dampingRatio: Float = 0.86f,
    stiffness: Float = 650f,
    visibilityThreshold: T? = null
): SpringSpec<T> = spring(
    dampingRatio = dampingRatio,
    stiffness = stiffness,
    visibilityThreshold = visibilityThreshold
)

object AppleSprings {
    // Standard UI Spring Spec
    val DefaultFloat: SpringSpec<Float> = appleSpring(dampingRatio = 0.86f, stiffness = 650f)
    val DefaultDp: SpringSpec<Dp> = appleSpring(dampingRatio = 0.86f, stiffness = 650f)
    val DefaultColor: SpringSpec<Color> = appleSpring(dampingRatio = 1.0f, stiffness = 650f)
    val DefaultOffset: SpringSpec<IntOffset> = appleSpring(dampingRatio = 0.86f, stiffness = 650f)
    val DefaultSize: SpringSpec<IntSize> = appleSpring(dampingRatio = 0.86f, stiffness = 650f)

    // Snappy Micro-interactions
    val SnappyFloat: SpringSpec<Float> = appleSpring(dampingRatio = 0.92f, stiffness = 950f)
    val SnappyDp: SpringSpec<Dp> = appleSpring(dampingRatio = 0.92f, stiffness = 950f)

    // Critically Damped (1.0 damping, zero overshoot)
    val CriticallyDampedFloat: SpringSpec<Float> = appleSpring(dampingRatio = 1.0f, stiffness = 700f)
    val CriticallyDampedDp: SpringSpec<Dp> = appleSpring(dampingRatio = 1.0f, stiffness = 700f)

    // Sheet and Modal entry
    val SheetFloat: SpringSpec<Float> = appleSpring(dampingRatio = 0.88f, stiffness = 600f)
    val SheetOffset: SpringSpec<IntOffset> = appleSpring(dampingRatio = 0.88f, stiffness = 600f)

    // Nothing OS mechanical / percussive specs (no bouncy springs)
    val NothingEnterEasing: Easing = FastOutSlowInEasing
    val NothingExitEasing: Easing = FastOutLinearInEasing

    fun <T> nothingEnterTween(durationMillis: Int = 140): TweenSpec<T> =
        tween(durationMillis = durationMillis, easing = NothingEnterEasing)

    fun <T> nothingExitTween(durationMillis: Int = 90): TweenSpec<T> =
        tween(durationMillis = durationMillis, easing = NothingExitEasing)

    val NothingEnterFloat: TweenSpec<Float> = nothingEnterTween(140)
    val NothingExitFloat: TweenSpec<Float> = nothingExitTween(90)
    val NothingEnterOffset: TweenSpec<IntOffset> = nothingEnterTween(140)
    val NothingExitOffset: TweenSpec<IntOffset> = nothingExitTween(90)
}
