package com.example.ui.theme

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.foundation.CurtainModalOverlay
import com.example.ui.foundation.animatorDurationScale
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Percussive, mechanical motion specs for Nothing OS (no spring/bounce).
 */
object NothingMotion {
    val EaseOut = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)
    const val MicroDurationMs = 150
    const val TransitionDurationMs = 220
}

/**
 * Nothing OS 1px wireframe outline border.
 */
fun Modifier.nothingBorder(
    width: Dp = 1.dp,
    color: Color = NothingBorderVisible,
    shape: Shape = NothingCardShape
): Modifier = this.border(width, color, shape)

/**
 * Nothing OS subtle dot-matrix background grid rendered on GPU canvas.
 */
fun Modifier.nothingDotGridBackground(
    dotColor: Color = NothingBorderVisible.copy(alpha = 0.40f),
    dotRadius: Dp = 1.dp,
    gridSpacing: Dp = 16.dp
): Modifier = this.drawWithCache {
    val stepPx = gridSpacing.toPx().coerceAtLeast(1f)
    val diameterPx = (dotRadius.toPx() * 2f).coerceAtLeast(1f)
    val cols = ((size.width - stepPx / 2f) / stepPx).toInt().coerceAtLeast(0) + 1
    val rows = ((size.height - stepPx / 2f) / stepPx).toInt().coerceAtLeast(0) + 1
    val points = ArrayList<Offset>(cols * rows)
    var x = stepPx / 2f
    while (x < size.width) {
        var y = stepPx / 2f
        while (y < size.height) {
            points.add(Offset(x, y))
            y += stepPx
        }
        x += stepPx
    }
    onDrawBehind {
        if (points.isNotEmpty()) {
            drawPoints(
                points = points,
                pointMode = PointMode.Points,
                color = dotColor,
                strokeWidth = diameterPx,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Authentic Nothing OS 5x7 Dot-Matrix LED Glyph Patterns (NDot style).
 */
private val NDOT_PATTERNS = mapOf(
    '0' to intArrayOf(0b01110, 0b10001, 0b10011, 0b10101, 0b11001, 0b10001, 0b01110),
    '1' to intArrayOf(0b00100, 0b01100, 0b00100, 0b00100, 0b00100, 0b00100, 0b01110),
    '2' to intArrayOf(0b01110, 0b10001, 0b00001, 0b00010, 0b00100, 0b01000, 0b11111),
    '3' to intArrayOf(0b11110, 0b00001, 0b00001, 0b01110, 0b00001, 0b00001, 0b11110),
    '4' to intArrayOf(0b00010, 0b00110, 0b01010, 0b10010, 0b11111, 0b00010, 0b00010),
    '5' to intArrayOf(0b11111, 0b10000, 0b11110, 0b00001, 0b00001, 0b10001, 0b01110),
    '6' to intArrayOf(0b01110, 0b10000, 0b11110, 0b10001, 0b10001, 0b10001, 0b01110),
    '7' to intArrayOf(0b11111, 0b00001, 0b00010, 0b00100, 0b01000, 0b01000, 0b01000),
    '8' to intArrayOf(0b01110, 0b10001, 0b10001, 0b01110, 0b10001, 0b10001, 0b01110),
    '9' to intArrayOf(0b01110, 0b10001, 0b10001, 0b01111, 0b00001, 0b00001, 0b01110),
    'A' to intArrayOf(0b01110, 0b10001, 0b10001, 0b11111, 0b10001, 0b10001, 0b10001),
    'B' to intArrayOf(0b11110, 0b10001, 0b10001, 0b11110, 0b10001, 0b10001, 0b11110),
    'C' to intArrayOf(0b01110, 0b10001, 0b10000, 0b10000, 0b10000, 0b10001, 0b01110),
    'D' to intArrayOf(0b11110, 0b10001, 0b10001, 0b10001, 0b10001, 0b10001, 0b11110),
    'E' to intArrayOf(0b11111, 0b10000, 0b10000, 0b11110, 0b10000, 0b10000, 0b11111),
    'F' to intArrayOf(0b11111, 0b10000, 0b10000, 0b11110, 0b10000, 0b10000, 0b10000),
    'G' to intArrayOf(0b01110, 0b10001, 0b10000, 0b10111, 0b10001, 0b10001, 0b01110),
    'H' to intArrayOf(0b10001, 0b10001, 0b10001, 0b11111, 0b10001, 0b10001, 0b10001),
    'I' to intArrayOf(0b01110, 0b00100, 0b00100, 0b00100, 0b00100, 0b00100, 0b01110),
    'J' to intArrayOf(0b00111, 0b00010, 0b00010, 0b00010, 0b10010, 0b10010, 0b01100),
    'K' to intArrayOf(0b10001, 0b10010, 0b10100, 0b11000, 0b10100, 0b10010, 0b10001),
    'L' to intArrayOf(0b10000, 0b10000, 0b10000, 0b10000, 0b10000, 0b10000, 0b11111),
    'M' to intArrayOf(0b10001, 0b11011, 0b10101, 0b10101, 0b10001, 0b10001, 0b10001),
    'N' to intArrayOf(0b10001, 0b11001, 0b10101, 0b10011, 0b10001, 0b10001, 0b10001),
    'O' to intArrayOf(0b01110, 0b10001, 0b10001, 0b10001, 0b10001, 0b10001, 0b01110),
    'P' to intArrayOf(0b11110, 0b10001, 0b10001, 0b11110, 0b10000, 0b10000, 0b10000),
    'Q' to intArrayOf(0b01110, 0b10001, 0b10001, 0b10001, 0b10101, 0b10010, 0b01101),
    'R' to intArrayOf(0b11110, 0b10001, 0b10001, 0b11110, 0b10100, 0b10010, 0b10001),
    'S' to intArrayOf(0b01111, 0b10000, 0b10000, 0b01110, 0b00001, 0b00001, 0b11110),
    'T' to intArrayOf(0b11111, 0b00100, 0b00100, 0b00100, 0b00100, 0b00100, 0b00100),
    'U' to intArrayOf(0b10001, 0b10001, 0b10001, 0b10001, 0b10001, 0b10001, 0b01110),
    'V' to intArrayOf(0b10001, 0b10001, 0b10001, 0b10001, 0b10001, 0b01010, 0b00100),
    'W' to intArrayOf(0b10001, 0b10001, 0b10001, 0b10101, 0b10101, 0b11011, 0b10001),
    'X' to intArrayOf(0b10001, 0b10001, 0b01010, 0b00100, 0b01010, 0b10001, 0b10001),
    'Y' to intArrayOf(0b10001, 0b10001, 0b01010, 0b00100, 0b00100, 0b00100, 0b00100),
    'Z' to intArrayOf(0b11111, 0b00001, 0b00010, 0b00100, 0b01000, 0b10000, 0b11111),
    '-' to intArrayOf(0b00000, 0b00000, 0b00000, 0b11111, 0b00000, 0b00000, 0b00000),
    '+' to intArrayOf(0b00000, 0b00100, 0b00100, 0b11111, 0b00100, 0b00100, 0b00000),
    ':' to intArrayOf(0b00000, 0b00100, 0b00000, 0b00000, 0b00100, 0b00000, 0b00000),
    '.' to intArrayOf(0b00000, 0b00000, 0b00000, 0b00000, 0b00000, 0b01100, 0b01100),
    '/' to intArrayOf(0b00001, 0b00010, 0b00100, 0b01000, 0b10000, 0b00000, 0b00000),
    '%' to intArrayOf(0b11001, 0b11010, 0b00010, 0b00100, 0b01000, 0b01011, 0b10011),
    ' ' to intArrayOf(0b00000, 0b00000, 0b00000, 0b00000, 0b00000, 0b00000, 0b00000)
)

/**
 * Authentic Nothing OS Dot-Matrix (NDot) Digital Display.
 * Draws all characters on a single GPU Canvas (zero child Box composables).
 */
@Composable
fun NothingDotMatrixText(
    text: String,
    modifier: Modifier = Modifier,
    dotSize: Dp = 3.5.dp,
    dotSpacing: Dp = 1.5.dp,
    charSpacing: Dp = 6.dp,
    litColor: Color = NothingTextDisplay,
    unlitColor: Color = Color(0xFF1E1E1E)
) {
    val normalized = remember(text) { text.uppercase() }
    val charWidth = dotSize * 5 + dotSpacing * 4
    val totalHeight = dotSize * 7 + dotSpacing * 6
    val totalWidth = if (normalized.isEmpty()) {
        0.dp
    } else {
        charWidth * normalized.length + charSpacing * (normalized.length - 1)
    }

    Spacer(
        modifier = modifier
            .size(width = totalWidth, height = totalHeight)
            .drawWithCache {
                if (normalized.isEmpty()) {
                    return@drawWithCache onDrawBehind {}
                }
                val dotPx = dotSize.toPx()
                val radiusPx = dotPx / 2f
                val stepPx = dotPx + dotSpacing.toPx()
                val charAdvancePx = (dotPx * 5f + dotSpacing.toPx() * 4f) + charSpacing.toPx()
                val litPoints = ArrayList<Offset>(normalized.length * 20)
                val unlitPoints = if (unlitColor != Color.Transparent) ArrayList<Offset>(normalized.length * 16) else null

                for (index in normalized.indices) {
                    val char = normalized[index]
                    val pattern = NDOT_PATTERNS[char] ?: NDOT_PATTERNS[' ']!!
                    val originX = index * charAdvancePx
                    for (row in 0 until 7) {
                        val rowBits = pattern[row]
                        val cy = row * stepPx + radiusPx
                        for (col in 0 until 5) {
                            val isLit = (rowBits and (1 shl (4 - col))) != 0
                            val pt = Offset(originX + col * stepPx + radiusPx, cy)
                            if (isLit) {
                                litPoints.add(pt)
                            } else {
                                unlitPoints?.add(pt)
                            }
                        }
                    }
                }

                onDrawBehind {
                    if (unlitPoints != null && unlitPoints.isNotEmpty() && unlitColor != Color.Transparent) {
                        drawPoints(
                            points = unlitPoints,
                            pointMode = PointMode.Points,
                            color = unlitColor,
                            strokeWidth = dotPx,
                            cap = StrokeCap.Round
                        )
                    }
                    if (litPoints.isNotEmpty() && litColor != Color.Transparent) {
                        drawPoints(
                            points = litPoints,
                            pointMode = PointMode.Points,
                            color = litColor,
                            strokeWidth = dotPx,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
    )
}

/**
 * Nothing OS Signature Segmented Progress Bar.
 * Discrete square-ended rectangular blocks drawn on a single GPU Canvas.
 */
@Composable
fun NothingSegmentedProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    segments: Int = 20,
    segmentHeight: Dp = 8.dp,
    segmentGap: Dp = 2.dp,
    activeColor: Color = NothingTextDisplay,
    emptyColor: Color = NothingBorder,
    overflowColor: Color = NothingRed
) {
    val safeSegments = segments.coerceAtLeast(1)
    val clampedProgress = progress.coerceAtLeast(0f)
    val isOverTarget = clampedProgress > 1.0f
    val filledCount = (clampedProgress.coerceIn(0f, 1f) * safeSegments).roundToInt()

    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .height(segmentHeight)
            .drawWithCache {
                val gapPx = segmentGap.toPx()
                val totalGapPx = gapPx * (safeSegments - 1)
                val segWidth = ((size.width - totalGapPx) / safeSegments).coerceAtLeast(1f)
                val segHeight = size.height
                val activePath = Path()
                val emptyPath = Path()

                for (i in 0 until safeSegments) {
                    val left = i * (segWidth + gapPx)
                    val rect = Rect(left, 0f, left + segWidth, segHeight)
                    if (isOverTarget || i < filledCount) {
                        activePath.addRect(rect)
                    } else {
                        emptyPath.addRect(rect)
                    }
                }

                val resolvedActiveColor = if (isOverTarget) overflowColor else activeColor
                onDrawBehind {
                    if (!emptyPath.isEmpty) {
                        drawPath(path = emptyPath, color = emptyColor)
                    }
                    if (!activePath.isEmpty) {
                        drawPath(path = activePath, color = resolvedActiveColor)
                    }
                }
            }
    )
}

/**
 * Nothing OS High-Contrast Pill Button.
 * Primary: Pure White fill with OLED Black text.
 * Secondary: Outline with 1px border.
 * Destructive: Accent red outline.
 */
@Composable
fun NothingPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPrimary: Boolean = true,
    isDestructive: Boolean = false,
    enabled: Boolean = true,
    minHeight: Dp = 48.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val motionAllowed = animatorDurationScale() > 0f
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = if (motionAllowed) {
            tween(durationMillis = NothingMotion.MicroDurationMs, easing = NothingMotion.EaseOut)
        } else {
            snap()
        },
        label = "nothing_pill_press_scale"
    )
    val bgColor = when {
        !enabled -> NothingSurfaceRaised
        isDestructive -> Color.Transparent
        isPrimary -> NothingTextDisplay
        else -> Color.Transparent
    }
    val contentColor = when {
        !enabled -> NothingTextDisabled
        isDestructive -> NothingRed
        isPrimary -> NothingBlack
        else -> NothingTextDisplay
    }
    val borderStroke = when {
        !enabled -> BorderStroke(1.dp, NothingBorder)
        isDestructive -> BorderStroke(1.dp, NothingRed)
        !isPrimary -> BorderStroke(1.dp, NothingBorderVisible)
        else -> null
    }

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = minHeight)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(NothingPillShape)
            .background(bgColor)
            .then(if (borderStroke != null) Modifier.border(borderStroke, NothingPillShape) else Modifier)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = NothingMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 0.8.sp
            ),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Technical uppercase chip in Nothing OS style: [ LABEL // VALUE ]
 */
@Composable
fun NothingTechnicalChip(
    label: String,
    value: String? = null,
    modifier: Modifier = Modifier,
    accentDot: Boolean = false,
    isActive: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val borderColor = if (isActive) NothingTextDisplay else NothingBorderVisible
    val bgColor = if (isActive) NothingSurfaceRaised else NothingSurfaceRaised

    Row(
        modifier = modifier
            .then(if (onClick != null) Modifier.defaultMinSize(minHeight = 48.dp) else Modifier)
            .clip(NothingPillShape)
            .background(bgColor)
            .border(1.dp, borderColor, NothingPillShape)
            .then(
                if (onClick != null) Modifier.clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick
                ) else Modifier
            )
            .padding(horizontal = AppSpacing.Tight, vertical = AppSpacing.Micro),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
    ) {
        if (accentDot) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(NothingRed)
            )
        }
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = NothingMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 0.8.sp
            ),
            color = if (isActive) NothingTextDisplay else NothingTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (value != null) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = NothingMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 0.5.sp
                ).tabular,
                color = NothingTextDisplay,
                maxLines = 1
            )
        }
    }
}

/**
 * Iconic Nothing OS Glyph Progress Dial.
 * Renders 32 discrete LED radial segments on GPU Canvas.
 * Runs infinite pulse ONLY when isOverLimit is true (zero idle animation overhead).
 */
@Composable
fun NothingGlyphDial(
    remainingCalories: Int,
    targetCalories: Int,
    loggedCalories: Int,
    isOverLimit: Boolean,
    modifier: Modifier = Modifier,
    isActive: Boolean = true
) {
    val progress = if (targetCalories > 0) loggedCalories.toFloat() / targetCalories.toFloat() else 0f
    val displayRemaining = if (remainingCalories >= 0) remainingCalories else -remainingCalories
    val totalTicks = 32
    val litTicks = (progress.coerceIn(0f, 1f) * totalTicks).roundToInt()
    val overflowTicks = if (isOverLimit) {
        (((progress - 1f).coerceIn(0f, 0.5f) / 0.5f) * totalTicks).roundToInt().coerceAtLeast(1)
    } else 0

    val motionAllowed = animatorDurationScale() > 0f
    val pulseAlphaState: State<Float>? = if (isOverLimit && motionAllowed && isActive) {
        val infiniteTransition = rememberInfiniteTransition(label = "GlyphPulse")
        infiniteTransition.animateFloat(
            initialValue = 0.5f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(700, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "PulseAlpha"
        )
    } else {
        null
    }

    Box(
        modifier = modifier.size(126.dp),
        contentAlignment = Alignment.Center
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val outerRadius = size.width / 2f - 6.dp.toPx()
                    val tickLength = 8.dp.toPx()
                    val innerRadius = outerRadius - tickLength
                    val strokePx = 2.5.dp.toPx()
                    val dotRadiusPx = 2.5.dp.toPx()
                    val dotCenter = Offset(center.x, center.y - outerRadius - 3.dp.toPx())
                    val starts = Array(totalTicks) { i ->
                        val angleRad = Math.toRadians((-90f + (i * 360f / totalTicks)).toDouble())
                        val cosA = cos(angleRad).toFloat()
                        val sinA = sin(angleRad).toFloat()
                        Offset(center.x + innerRadius * cosA, center.y + innerRadius * sinA)
                    }
                    val ends = Array(totalTicks) { i ->
                        val angleRad = Math.toRadians((-90f + (i * 360f / totalTicks)).toDouble())
                        val cosA = cos(angleRad).toFloat()
                        val sinA = sin(angleRad).toFloat()
                        Offset(center.x + outerRadius * cosA, center.y + outerRadius * sinA)
                    }
                    val beaconColor = if (isOverLimit) NothingRed else NothingRed.copy(alpha = 0.85f)

                    onDrawBehind {
                        val pulseAlpha = pulseAlphaState?.value ?: 1f
                        for (i in 0 until totalTicks) {
                            val tickColor = when {
                                isOverLimit -> {
                                    if (i < overflowTicks) NothingRed.copy(alpha = pulseAlpha)
                                    else if (i < litTicks) NothingTextDisplay
                                    else NothingBorderVisible
                                }
                                i < litTicks -> NothingTextDisplay
                                else -> NothingBorderVisible
                            }
                            drawLine(
                                color = tickColor,
                                start = starts[i],
                                end = ends[i],
                                strokeWidth = strokePx,
                                cap = StrokeCap.Round
                            )
                        }
                        drawCircle(
                            color = beaconColor,
                            radius = dotRadiusPx,
                            center = dotCenter
                        )
                    }
                }
        )

        // Center Hardware Readout
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "$displayRemaining",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = NothingDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    lineHeight = 26.sp,
                    letterSpacing = (-0.8).sp
                ),
                color = if (isOverLimit) NothingRed else NothingTextDisplay
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "KCAL",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = NothingMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    letterSpacing = 1.2.sp
                ),
                color = if (isOverLimit) NothingRed else NothingTextDisplay
            )
            Text(
                text = if (isOverLimit) "IN ECCESSO" else "RIMASTE",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = NothingMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.sp,
                    letterSpacing = 1.0.sp
                ),
                color = if (isOverLimit) NothingRed else NothingTextSecondary
            )
        }
    }
}

// 12x12 discrete 1-bit pixel patterns for Teenage Engineering Pocket Operator LCD
private val PO_PET_IDLE_A = intArrayOf(
    0b000000000000,
    0b001000001000, // antennae
    0b001111111100, // head
    0b011111111110,
    0b011011110110, // eyes
    0b011111111110,
    0b011100001110, // mouth
    0b001111111100, // chin
    0b000111111000, // neck
    0b001111111100, // body
    0b010111111010, // arms
    0b000100001000  // feet
)

private val PO_PET_IDLE_B = intArrayOf(
    0b000000000000,
    0b000100010000, // antennae sway
    0b001111111100, // head
    0b011111111110,
    0b011111111110, // eyes blink
    0b011111111110,
    0b011011110110, // grin
    0b001111111100,
    0b000111111000,
    0b001111111100,
    0b011111111110, // arms raised
    0b001000000100  // step
)

private val PO_PET_ALERT = intArrayOf(
    0b000001100000, // ! top
    0b000001100000,
    0b000000000000, // ! dot
    0b001111111100,
    0b011011110110, // big eyes
    0b011111111110,
    0b011100001110, // open mouth
    0b001111111100,
    0b001111111100,
    0b011111111110,
    0b000111111000,
    0b001000000100
)

private fun buildPixelMatrixPath(pattern: IntArray, pixelSizePx: Float): Path {
    val path = Path()
    val size = pixelSizePx - 1f
    if (size <= 0f) return path
    for (r in 0 until 12) {
        val rowBits = pattern[r]
        val top = r * pixelSizePx + 0.5f
        for (c in 0 until 12) {
            if ((rowBits and (1 shl (11 - c))) != 0) {
                val left = c * pixelSizePx + 0.5f
                path.addRect(Rect(left, top, left + size, top + size))
            }
        }
    }
    return path
}

/**
 * Teenage Engineering Pocket Operator 1-bit LCD Hardware Status Screen.
 * All animated states are read exclusively inside Canvas draw blocks (zero recomposition overhead).
 */
@Composable
fun NothingPocketOperatorLcd(
    isOverLimit: Boolean,
    isTyping: Boolean,
    modifier: Modifier = Modifier,
    isActive: Boolean = true
) {
    val haptic = LocalHapticFeedback.current
    var tapCounter by remember { mutableIntStateOf(0) }

    val motionAllowed = animatorDurationScale() > 0f
    val frameSwitchState: State<Float>?
    val vuMeterPulseState: State<Float>?
    if (motionAllowed && isActive) {
        val infiniteTransition = rememberInfiniteTransition(label = "PocketOperatorClock")
        frameSwitchState = infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 2f,
            animationSpec = infiniteRepeatable(
                animation = tween(1100, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "LcdFrame"
        )
        vuMeterPulseState = infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 4f,
            animationSpec = infiniteRepeatable(
                animation = tween(650, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "VuMeter"
        )
    } else {
        frameSwitchState = null
        vuMeterPulseState = null
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0C0C0C))
            .border(1.dp, NothingBorderVisible, RoundedCornerShape(12.dp))
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                tapCounter++
            }
            .padding(10.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // LCD Top Title Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(if (isOverLimit) NothingRed else NothingTextDisplay)
                    )
                    Text(
                        text = "PO-20",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = NothingMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = NothingTextSecondary
                    )
                }
                Text(
                    text = if (isOverLimit) "ALRT" else if (isTyping) "SYNC" else "LIVE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = NothingMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.sp,
                        letterSpacing = 0.5.sp
                    ),
                    color = if (isOverLimit) NothingRed else NothingTextDisplay
                )
            }

            // 1-Bit Pixel Canvas Grid + GPU VU-Meter
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(
                    modifier = Modifier
                        .size(54.dp)
                        .drawWithCache {
                            val gridSize = 12
                            val pixelSizePx = size.width / gridSize
                            val cellSize = (pixelSizePx - 1f).coerceAtLeast(0f)
                            val bgGridPath = Path().apply {
                                for (r in 0 until gridSize) {
                                    val top = r * pixelSizePx + 0.5f
                                    for (c in 0 until gridSize) {
                                        val left = c * pixelSizePx + 0.5f
                                        addRect(Rect(left, top, left + cellSize, top + cellSize))
                                    }
                                }
                            }
                            val idleAPath = buildPixelMatrixPath(PO_PET_IDLE_A, pixelSizePx)
                            val idleBPath = buildPixelMatrixPath(PO_PET_IDLE_B, pixelSizePx)
                            val alertPath = buildPixelMatrixPath(PO_PET_ALERT, pixelSizePx)
                            val lcdBgGrid = Color(0xFF141414)
                            val pixelColor = if (isOverLimit) NothingRed else NothingTextDisplay

                            onDrawBehind {
                                val frameVal = frameSwitchState?.value ?: 0f
                                val activePath = when {
                                    isOverLimit -> alertPath
                                    (tapCounter % 2 != 0) -> idleBPath
                                    frameVal > 1.0f -> idleBPath
                                    else -> idleAPath
                                }
                                drawPath(path = bgGridPath, color = lcdBgGrid)
                                drawPath(path = activePath, color = pixelColor)
                            }
                        }
                )

                // Mini Audio VU-Meter bars drawn directly on Canvas
                Spacer(
                    modifier = Modifier
                        .size(width = 20.dp, height = 22.dp)
                        .drawWithCache {
                            val barHeightPx = 3.dp.toPx()
                            val barGapPx = 3.dp.toPx()
                            val barOffsets = Array(4) { idx ->
                                Offset(0f, idx * (barHeightPx + barGapPx))
                            }
                            val barSizes = Array(4) { idx ->
                                Size(((4 - idx) * 5).dp.toPx(), barHeightPx)
                            }

                            onDrawBehind {
                                val activeBars = (vuMeterPulseState?.value ?: 2.5f).roundToInt()
                                for (idx in 0 until 4) {
                                    val barLevel = 4 - idx
                                    val color = if (barLevel <= activeBars) {
                                        if (barLevel == 4) NothingRed else NothingTextDisplay
                                    } else {
                                        NothingBorderVisible
                                    }
                                    drawRect(
                                        color = color,
                                        topLeft = barOffsets[idx],
                                        size = barSizes[idx]
                                    )
                                }
                            }
                        }
                )
            }

            // LCD Bottom Status Code
            Text(
                text = "MONO DSP",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = NothingMonoFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.sp,
                    letterSpacing = 0.5.sp
                ),
                color = NothingTextDisabled
            )
        }
    }
}

/**
 * Nothing OS Flat Surface Card.
 * Zero shadows, zero blur, crisp 1dp border separation, <=16dp radius.
 */
@Composable
fun NothingSurfaceCard(
    modifier: Modifier = Modifier,
    raised: Boolean = false,
    showBorder: Boolean = true,
    showDotGrid: Boolean = false,
    cornerRadius: Dp = NothingCornerRadiusCard,
    borderColor: Color = NothingBorderVisible,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val bgColor = if (raised) NothingSurfaceRaised else NothingSurface

    Column(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .then(if (showDotGrid) Modifier.nothingDotGridBackground() else Modifier)
            .then(if (showBorder) Modifier.border(1.dp, borderColor, shape) else Modifier)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(contentPadding),
        content = content
    )
}

/**
 * Nothing OS Instrument-Panel Section Header (Space Mono ALL CAPS).
 */
@Composable
fun NothingSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailingText: String? = null,
    showAccentDot: Boolean = false
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (showAccentDot) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(NothingRed)
                )
            }
            Text(
                text = title.uppercase(),
                style = NothingTypeScale.Label,
                color = NothingTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (trailingText != null) {
            Text(
                text = trailingText.uppercase(),
                style = NothingTypeScale.Label,
                color = NothingTextSecondary,
                maxLines = 1
            )
        }
    }
}

/**
 * Edge-anchored Nothing OS Top Bar.
 * Circular 40dp back button with thin '<' chevron, Space Mono ALL CAPS title, optional live dot.
 */
@Composable
fun NothingScreenTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    showLiveDot: Boolean = false,
    onBackClick: (() -> Unit)? = null,
    trailingAction: (@Composable RowScope.() -> Unit)? = null
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight),
                modifier = Modifier.weight(1f)
            ) {
                if (onBackClick != null) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onBackClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(NothingSurface)
                                .border(1.dp, NothingBorderVisible, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(16.dp)) {
                                val stroke = Stroke(
                                    width = 1.5.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                                val cx = size.width * 0.58f
                                val cy = size.height * 0.5f
                                val offset = size.height * 0.28f
                                drawLine(
                                    color = NothingTextDisplay,
                                    start = Offset(cx, cy - offset),
                                    end = Offset(cx - offset, cy),
                                    strokeWidth = stroke.width,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = NothingTextDisplay,
                                    start = Offset(cx - offset, cy),
                                    end = Offset(cx, cy + offset),
                                    strokeWidth = stroke.width,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                    ) {
                        if (showLiveDot) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(NothingRed)
                            )
                        }
                        Text(
                            text = title.uppercase(),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = NothingMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                letterSpacing = 1.2.sp
                            ),
                            color = NothingTextDisplay,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.semantics { heading() }
                        )
                    }
                    if (subtitle != null) {
                        Text(
                            text = subtitle.uppercase(),
                            style = NothingTypeScale.Label,
                            color = NothingTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (trailingAction != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    content = trailingAction
                )
            }
        }
        NothingDivider()
    }
}

data class NothingNavItem(
    val id: String,
    val label: String,
    val selected: Boolean,
    val showBadgeDot: Boolean = false,
    val onClick: () -> Unit
)

/**
 * Hardware Bracket Bottom Navigation Bar: `[ HOME ]  DB  STATS  CFG`
 */
@Composable
fun NothingBottomNavBar(
    items: List<NothingNavItem>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(NothingBlack)
            .navigationBarsPadding()
    ) {
        NothingDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .padding(horizontal = AppSpacing.Tight),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val interactionSource = remember { MutableInteractionSource() }
                val labelStyle = NothingTypeScale.Label.copy(
                    fontSize = 11.sp,
                    letterSpacing = 0.8.sp
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = item.onClick
                        )
                        .padding(vertical = AppSpacing.Tight),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "[ ${item.label.uppercase()} ]",
                                style = labelStyle,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier
                                    .alpha(0f)
                                    .clearAndSetSemantics { }
                            )
                            Text(
                                text = if (item.selected) "[ ${item.label.uppercase()} ]" else item.label.uppercase(),
                                style = labelStyle,
                                color = if (item.selected) NothingTextDisplay else NothingTextDisabled,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (item.showBadgeDot && !item.selected) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(NothingRed)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(AppSpacing.Micro))
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(if (item.selected) NothingRed else Color.Transparent)
                    )
                }
            }
        }
    }
}

/**
 * Nothing OS Segmented Control: 1dp bordered track, inverted pure-white active segment.
 */
@Composable
fun NothingSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = NothingCornerRadiusCompact
) {
    val shape = RoundedCornerShape(cornerRadius)
    val innerShape = RoundedCornerShape(concentricCornerRadius(cornerRadius, padding = 3.dp, borderWidth = 1.dp))
    val motionAllowed = animatorDurationScale() > 0f
    val animDuration = if (motionAllowed) 140 else 0

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .background(NothingSurface)
            .border(1.dp, NothingBorderVisible, shape)
            .padding(AppSpacing.Micro),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEachIndexed { index, option ->
            val selected = index == selectedIndex
            val bgState = animateColorAsState(
                targetValue = if (selected) NothingTextDisplay else Color.Transparent,
                animationSpec = tween(animDuration, easing = NothingMotion.EaseOut),
                label = "NothingSegBg"
            )
            val fg by animateColorAsState(
                targetValue = if (selected) NothingBlack else NothingTextSecondary,
                animationSpec = tween(animDuration, easing = NothingMotion.EaseOut),
                label = "NothingSegFg"
            )
            val interactionSource = remember { MutableInteractionSource() }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(innerShape)
                    .drawBehind { drawRect(bgState.value) }
                    .semantics { this.selected = selected }
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Tab,
                        onClick = { onSelect(index) }
                    )
                    .padding(horizontal = AppSpacing.Micro, vertical = AppSpacing.Tight),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option.uppercase(),
                    style = NothingTypeScale.Label.copy(
                        fontSize = 11.sp,
                        letterSpacing = 0.8.sp
                    ),
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Linear `< LABEL >` Period / Date Stepper per Nothing components.md.
 */
@Composable
fun NothingPeriodStepper(
    label: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    canGoNext: Boolean = true,
    canGoPrevious: Boolean = true,
    onLabelClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(enabled = canGoPrevious, onClick = onPrevious),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "<",
                style = NothingTypeScale.Subheading.copy(fontFamily = NothingMonoFontFamily),
                color = if (canGoPrevious) NothingTextSecondary else NothingTextDisabled
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 48.dp)
                .then(if (onLabelClick != null) Modifier.clickable(onClick = onLabelClick) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            val motionAllowed = animatorDurationScale() > 0f
            AnimatedContent(
                targetState = label.uppercase(),
                transitionSpec = {
                    if (!motionAllowed) {
                        androidx.compose.animation.EnterTransition.None togetherWith androidx.compose.animation.ExitTransition.None
                    } else {
                        val dir = if (targetState >= initialState) 1 else -1
                        (slideInHorizontally(tween(180, easing = NothingMotion.EaseOut)) { it / 3 * dir } +
                            fadeIn(tween(150, easing = NothingMotion.EaseOut))) togetherWith
                            (slideOutHorizontally(tween(150, easing = NothingMotion.EaseOut)) { -it / 3 * dir } +
                                fadeOut(tween(120, easing = NothingMotion.EaseOut))) using SizeTransform(clip = false)
                    }
                },
                label = "NothingPeriodLabel"
            ) { animatedLabel ->
                Text(
                    text = animatedLabel,
                    style = NothingTypeScale.Label.copy(
                        fontSize = 12.sp,
                        letterSpacing = 1.0.sp
                    ),
                    color = NothingTextDisplay,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(enabled = canGoNext, onClick = onNext),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = ">",
                style = NothingTypeScale.Subheading.copy(fontFamily = NothingMonoFontFamily),
                color = if (canGoNext) NothingTextSecondary else NothingTextDisabled
            )
        }
    }
}

/**
 * Hairline 1dp divider for Nothing OS lists and data rows.
 */
@Composable
fun NothingDivider(
    modifier: Modifier = Modifier,
    color: Color = NothingBorder
) {
    HorizontalDivider(
        modifier = modifier.fillMaxWidth(),
        thickness = 1.dp,
        color = color
    )
}

/**
 * Nothing OS Data Stat Row: Left Space Mono ALL CAPS label, right value + adjacent raised unit.
 */
@Composable
fun NothingStatRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    valueColor: Color = NothingTextPrimary,
    showDivider: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label.uppercase(),
                style = NothingTypeScale.Label,
                color = NothingTextSecondary,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = NothingMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    ).tabular,
                    color = valueColor,
                    maxLines = 1
                )
                if (unit != null) {
                    Text(
                        text = unit.uppercase(),
                        style = NothingTypeScale.Label,
                        color = NothingTextSecondary,
                        modifier = Modifier.padding(top = 1.dp)
                    )
                }
            }
        }
        if (showDivider) {
            NothingDivider()
        }
    }
}

/**
 * Nothing OS Minimal Input Field.
 * Supports bottom-underline hardware style or 8dp 1dp-bordered box, ALL CAPS label, [ERROR] inline text.
 */
@Composable
fun NothingTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    errorMessage: String? = null,
    isUnderlineStyle: Boolean = true,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null
) {
    var isFocused by remember { mutableStateOf(false) }
    val activeBorderColor = when {
        errorMessage != null -> NothingRed
        isFocused -> NothingTextDisplay
        else -> NothingBorderVisible
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (label != null) {
            Text(
                text = label.uppercase(),
                style = NothingTypeScale.Label,
                color = if (errorMessage != null) NothingRed else NothingTextSecondary
            )
        }

        val containerShape = RoundedCornerShape(NothingCornerRadiusCompact)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (!isUnderlineStyle) {
                        Modifier
                            .clip(containerShape)
                            .background(NothingSurface)
                            .border(1.dp, activeBorderColor, containerShape)
                    } else {
                        Modifier
                    }
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .padding(horizontal = if (isUnderlineStyle) 0.dp else 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (leadingContent != null) {
                    leadingContent()
                }
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty() && placeholder != null) {
                        Text(
                            text = placeholder,
                            style = TextStyle(
                                fontFamily = NothingMonoFontFamily,
                                fontSize = 14.sp,
                                color = NothingTextDisabled
                            ),
                            maxLines = if (singleLine) 1 else 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = singleLine,
                        keyboardOptions = keyboardOptions,
                        keyboardActions = keyboardActions,
                        textStyle = TextStyle(
                            fontFamily = NothingMonoFontFamily,
                            fontSize = 15.sp,
                            color = NothingTextDisplay
                        ),
                        cursorBrush = SolidColor(NothingTextDisplay),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isFocused = it.isFocused }
                    )
                }
                if (trailingContent != null) {
                    trailingContent()
                }
            }
            if (isUnderlineStyle) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(activeBorderColor)
                )
            }
        }

        if (errorMessage != null) {
            Text(
                text = "[ERROR] $errorMessage",
                style = NothingTypeScale.Label,
                color = NothingRed
            )
        }
    }
}

/**
 * Nothing OS Mechanical Pill Toggle Switch (44dp touch target, GPU translationX).
 */
@Composable
fun NothingSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val haptic = LocalHapticFeedback.current
    val motionAllowed = animatorDurationScale() > 0f
    val thumbFraction by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (motionAllowed) 120 else 0,
            easing = NothingMotion.EaseOut
        ),
        label = "NothingSwitchThumb"
    )
    val trackColor = when {
        !enabled -> NothingBorder
        checked -> NothingTextDisplay
        else -> NothingBorderVisible
    }
    val thumbColor = when {
        !enabled -> NothingTextDisabled
        checked -> NothingBlack
        else -> NothingTextDisabled
    }
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .then(
                if (onCheckedChange != null) {
                    Modifier.clickable(
                        enabled = enabled,
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Switch,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCheckedChange(!checked)
                        }
                    )
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 46.dp, height = 26.dp)
                .clip(NothingPillShape)
                .background(trackColor)
                .padding(3.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer {
                        translationX = thumbFraction * 20.dp.toPx()
                    }
                    .clip(CircleShape)
                    .background(thumbColor)
            )
        }
    }
}

/**
 * Nothing OS Modal Dialog Container: `#1A1A1A` surface, `1dp` `#333333` border, 16dp radius, `[ X ]` close button.
 */
@Composable
fun NothingDialogContainer(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    CurtainModalOverlay(
        onDismissRequest = onDismissRequest,
        fromBottom = true,
        scrimColor = NothingModalScrim,
        maxWidth = 480.dp,
        horizontalPadding = AppSpacing.Default,
        verticalPadding = AppSpacing.Medium,
        contentAlignment = Alignment.BottomCenter
    ) { dismissWithAnimation ->
        Column(
            modifier = modifier
                .fillMaxWidth()
                .clip(NothingModalShape)
                .background(NothingSurfaceRaised)
                .border(1.dp, NothingBorderVisible, NothingModalShape)
                .padding(AppSpacing.Medium)
        ) {
            // Centered grab handle signaling swipe-down dismissal
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = AppSpacing.Tight),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(36.dp)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(NothingBorderVisible)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
                ) {
                    if (title != null) {
                        Text(
                            text = title.uppercase(),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = NothingMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.0.sp
                            ),
                            color = NothingTextDisplay
                        )
                    }
                    if (subtitle != null) {
                        Text(
                            text = subtitle.uppercase(),
                            style = NothingTypeScale.Label.copy(fontSize = 11.sp),
                            color = NothingTextSecondary
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(NothingTechnicalShape)
                        .clickable(onClick = dismissWithAnimation),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "[ X ]",
                        style = NothingTypeScale.Label,
                        color = NothingTextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(AppSpacing.Default))
            content()
        }
    }
}

/**
 * Nothing OS Bottom Sheet Header: 2dp centered handle bar + Space Mono ALL CAPS title + optional `[ X ]`.
 */
@Composable
fun NothingBottomSheetHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClose: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(NothingSurface),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .size(width = 36.dp, height = 2.dp)
                .background(NothingBorderVisible)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = NothingMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.0.sp
                    ),
                    color = NothingTextDisplay
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle.uppercase(),
                        style = NothingTypeScale.Label,
                        color = NothingTextSecondary
                    )
                }
            }
            if (onClose != null) {
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clickable(onClick = onClose),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "[ X ]",
                        style = NothingTypeScale.Label,
                        color = NothingTextSecondary
                    )
                }
            }
        }
        NothingDivider()
    }
}

/**
 * Nothing OS Segmented Hardware Loading Indicator (no skeletons).
 * Pass progress in 0f..1f for determinate bar, or null for sweeping hardware scanner.
 */
@Composable
fun NothingLoadingIndicator(
    modifier: Modifier = Modifier,
    label: String = "LOADING...",
    progress: Float? = null,
    segments: Int = 16
) {
    val motionAllowed = animatorDurationScale() > 0f
    val sweepState: State<Float>? = if (progress == null && motionAllowed) {
        val transition = rememberInfiniteTransition(label = "NothingLoader")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = (segments - 1).coerceAtLeast(1).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "NothingLoaderSweep"
        )
    } else {
        null
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "[${label.uppercase()}]",
                style = NothingTypeScale.Label,
                color = NothingTextSecondary
            )
            if (progress != null) {
                Text(
                    text = "${(progress.coerceIn(0f, 1f) * 100).roundToInt()}%",
                    style = NothingTypeScale.Label.tabular,
                    color = NothingTextDisplay
                )
            }
        }

        if (progress != null) {
            NothingSegmentedProgressBar(
                progress = progress,
                segments = segments,
                segmentHeight = 6.dp
            )
        } else {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .drawWithCache {
                        val safeSegments = segments.coerceAtLeast(1)
                        val gapPx = 2.dp.toPx()
                        val segWidth = ((size.width - gapPx * (safeSegments - 1)) / safeSegments).coerceAtLeast(1f)
                        val segSize = Size(segWidth, size.height)
                        val segOffsets = Array(safeSegments) { i -> Offset(i * (segWidth + gapPx), 0f) }

                        onDrawBehind {
                            val head = (sweepState?.value ?: 0f).roundToInt()
                            for (i in 0 until safeSegments) {
                                val color = when {
                                    i == head -> NothingTextDisplay
                                    kotlin.math.abs(i - head) == 1 -> NothingTextSecondary
                                    else -> NothingBorder
                                }
                                drawRect(
                                    color = color,
                                    topLeft = segOffsets[i],
                                    size = segSize
                                )
                            }
                        }
                    }
            )
        }
    }
}

/**
 * Nothing OS Empty State: Dot-matrix motif + concise Space Mono headline + 1-line technical copy.
 */
@Composable
fun NothingEmptyState(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Spacer(
            modifier = Modifier
                .size(36.dp)
                .drawWithCache {
                    val cols = 5
                    val step = size.width / cols
                    val diameter = 4.dp.toPx()
                    val ringPoints = ArrayList<Offset>(16)
                    val innerPoints = ArrayList<Offset>(8)
                    var centerPoint = Offset.Zero
                    for (row in 0 until cols) {
                        for (col in 0 until cols) {
                            val pt = Offset(col * step + step / 2f, row * step + step / 2f)
                            when {
                                row == 2 && col == 2 -> centerPoint = pt
                                row == 0 || row == cols - 1 || col == 0 || col == cols - 1 -> ringPoints.add(pt)
                                else -> innerPoints.add(pt)
                            }
                        }
                    }
                    val centerList = listOf(centerPoint)
                    onDrawBehind {
                        drawPoints(innerPoints, PointMode.Points, NothingBorder, diameter, StrokeCap.Round)
                        drawPoints(ringPoints, PointMode.Points, NothingBorderVisible, diameter, StrokeCap.Round)
                        drawPoints(centerList, PointMode.Points, NothingRed, diameter, StrokeCap.Round)
                    }
                }
        )

        Text(
            text = title.uppercase(),
            style = NothingTypeScale.Label.copy(fontSize = 12.sp, letterSpacing = 1.0.sp),
            color = NothingTextSecondary,
            textAlign = TextAlign.Center
        )

        Text(
            text = description,
            style = NothingTypeScale.BodySm,
            color = NothingTextSecondary,
            textAlign = TextAlign.Center
        )

        if (actionText != null && onAction != null) {
            Spacer(modifier = Modifier.height(4.dp))
            NothingPillButton(
                text = actionText,
                onClick = onAction,
                isPrimary = false,
                minHeight = 48.dp
            )
        }
    }
}

/**
 * Nothing OS Inline Bracket Status Indicator: `[SAVED]` / `[ERROR: ...]`
 */
@Composable
fun NothingInlineStatus(
    message: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    isSuccess: Boolean = false
) {
    val color = when {
        isError -> NothingRed
        isSuccess -> NothingSuccess
        else -> NothingTextSecondary
    }
    val prefix = if (isError && !message.startsWith("ERROR", ignoreCase = true)) "ERROR: " else ""
    Text(
        text = "[$prefix${message.uppercase()}]",
        style = NothingTypeScale.Caption.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 0.8.sp
        ),
        color = color,
        modifier = modifier
    )
}
