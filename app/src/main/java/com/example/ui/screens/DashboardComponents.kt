package com.example.ui.screens

import com.example.ui.SessionManager
import java.text.SimpleDateFormat
import kotlin.math.roundToInt
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.foundation.AppleSprings
import com.example.ui.foundation.CurtainModalOverlay
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.Animatable
import com.example.ui.foundation.animatorDurationScale
import com.example.ui.theme.FoodLabPalette
import com.example.ui.theme.FoodLabSheetHandle
import com.example.ui.theme.FoodLabMacroCapsule
import com.example.ui.theme.FoodLabCircleAddButton
import com.example.ui.theme.tintedSurfaceColor
import com.example.ui.theme.formatItalianInt
import com.example.ui.theme.AppSpacing
import com.example.ui.theme.concentricCornerRadius
import com.example.ui.theme.AppleOrange
import androidx.compose.foundation.shape.CircleShape
import com.example.ui.theme.macroColors
import com.example.ui.theme.tabular
import com.example.ui.theme.isNeoBrutalist
import com.example.ui.theme.isBentoCraft
import com.example.ui.theme.isNothingOs
import com.example.ui.theme.NothingBlack
import com.example.ui.theme.NothingSurface
import com.example.ui.theme.NothingSurfaceRaised
import com.example.ui.theme.NothingBorder
import com.example.ui.theme.NothingBorderVisible
import com.example.ui.theme.NothingTextSecondary
import com.example.ui.theme.NothingTextPrimary
import com.example.ui.theme.NothingTextDisplay
import com.example.ui.theme.NothingRed
import com.example.ui.theme.NothingSegmentedProgressBar
import com.example.ui.theme.NothingTechnicalChip
import com.example.ui.theme.NothingGlyphDial
import com.example.ui.theme.NothingPocketOperatorLcd
import com.example.ui.theme.NothingPillButton
import com.example.ui.theme.nothingDotGridBackground
import com.example.ui.theme.BentoCocoa
import com.example.ui.theme.BentoBerryPink
import com.example.ui.theme.BentoSurface
import com.example.ui.theme.BentoSurfaceContainer
import com.example.ui.theme.BentoSurfaceContainerHigh
import com.example.ui.theme.BentoTintBlush
import com.example.ui.theme.BentoTintCarb
import com.example.ui.theme.BentoTintFat
import com.example.ui.theme.BentoTintProtein
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.NeoBrutalAmber
import com.example.ui.theme.NeoBrutalBackground
import com.example.ui.theme.NeoBrutalCoral
import com.example.ui.theme.NeoBrutalCyan
import com.example.ui.theme.NeoBrutalSurface
import com.example.ui.theme.NeoBrutalSurfaceContainerHigh
import com.example.ui.theme.NeoBrutalSurfaceVariant
import com.example.ui.theme.neoHardShadow
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.onPlaced
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EggAlt
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material.icons.filled.DinnerDining
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.Icecream
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import com.example.ui.theme.AppleCornerRadiusCard
import com.example.ui.theme.NeoBrutalCornerRadiusCard
import com.example.util.LocalSoundManager
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyTarget
import com.example.data.MealEntry
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.drawText
import java.util.Locale
import java.util.Calendar
import com.example.data.FoodItem
import kotlinx.coroutines.launch
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.testTag
import com.example.util.MealTypes

private val MealEaseOut = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)
private val DayNameFormatter = ThreadLocal.withInitial { SimpleDateFormat("EEE", Locale.ITALIAN) }
private val DayNumberFormatter = ThreadLocal.withInitial { SimpleDateFormat("dd", Locale.getDefault()) }
private val ItalianStreakDateFormatter = ThreadLocal.withInitial { SimpleDateFormat("EEEE d MMMM", Locale.ITALIAN) }

@Composable
fun CompactWeightChip(
    weightText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val isNothing = MaterialTheme.isNothingOs
    val chipShape = RoundedCornerShape(999.dp)
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .applePressEffect(pressedScale = 0.97f, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .clip(chipShape)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            FoodLabPalette.Emerald.copy(alpha = 0.18f),
                            FoodLabPalette.FatCyan.copy(alpha = 0.12f)
                        )
                    )
                )
                .border(1.dp, FoodLabPalette.Emerald.copy(alpha = 0.30f), chipShape)
                .padding(horizontal = 14.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(FoodLabPalette.Emerald)
            )
            Text(
                text = weightText,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                ).tabular,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
fun FoodLabScreenHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null
) {
    val isNeo = MaterialTheme.isNeoBrutalist
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.Micro, vertical = AppSpacing.Tight),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            if (onBack != null) {
                val backShape = if (isNeo) RoundedCornerShape(8.dp) else RoundedCornerShape(12.dp)
                val backBorder = if (isNeo) BorderStroke(2.dp, MaterialTheme.colorScheme.outline) else BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                val backBg = if (isNeo) NeoBrutalSurface else MaterialTheme.colorScheme.surfaceContainerHigh

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .applePressEffect(pressedScale = 0.97f, onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .then(
                                if (isNeo) Modifier.neoHardShadow(offset = 2.5.dp, color = MaterialTheme.colorScheme.outline, cornerRadius = 8.dp)
                                else Modifier
                            )
                            .clip(backShape)
                            .background(backBg)
                            .border(backBorder.width, backBorder.brush, backShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Torna indietro",
                            tint = if (isNeo) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp).offset(x = (-1).dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(AppSpacing.Tight))
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = if (isNeo) FontWeight.Black else FontWeight.Bold,
                        letterSpacing = if (isNeo) 0.sp else (-0.3).sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isNeo) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
            }
        }
        if (trailing != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = trailing
            )
        }
    }
}

@Composable
fun BentoStickerBadge(
    text: String,
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    rotation: Float = -2.5f,
    backgroundColor: Color = BentoBerryPink,
    textColor: Color = Color.White
) {
    Surface(
        modifier = modifier
            .graphicsLayer {
                rotationZ = rotation
            }
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(99.dp),
                spotColor = BentoCocoa.copy(alpha = 0.15f)
            ),
        shape = RoundedCornerShape(99.dp),
        color = backgroundColor,
        border = BorderStroke(1.2.dp, BentoBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (icon != null) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(10.dp)
                )
            }
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.4.sp,
                    fontSize = 11.sp
                ),
                color = textColor
            )
        }
    }
}

@Composable
fun BakeryAwningStripes(
    modifier: Modifier = Modifier,
    stripeColor: Color = BentoBerryPink.copy(alpha = 0.65f),
    bgColor: Color = BentoSurfaceContainerHigh,
    stripeWidthDp: Float = 10f
) {
    Spacer(
        modifier = modifier.drawWithCache {
            val stripeWidthPx = stripeWidthDp.dp.toPx().coerceAtLeast(1f)
            val totalWidth = size.width
            val height = size.height
            val stripePath = Path()
            var x = 0f
            var drawStripe = true
            while (x < totalWidth) {
                if (drawStripe) {
                    val right = (x + stripeWidthPx).coerceAtMost(totalWidth)
                    stripePath.addRect(Rect(x, 0f, right, height))
                }
                x += stripeWidthPx
                drawStripe = !drawStripe
            }
            onDrawBehind {
                drawRect(color = bgColor)
                if (!stripePath.isEmpty) {
                    drawPath(path = stripePath, color = stripeColor)
                }
            }
        }
    )
}

@Composable
fun FoodLabSectionCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val cardShape = when {
        isNeo -> RoundedCornerShape(12.dp)
        isBento -> RoundedCornerShape(22.dp)
        else -> RoundedCornerShape(22.dp)
    }
    val cardBorder = when {
        isNeo -> BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
        isBento -> BorderStroke(1.8.dp, BentoBorder)
        else -> BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        )
    }
    val cardBg = when {
        isNeo -> NeoBrutalSurface
        isBento -> BentoSurface
        else -> MaterialTheme.colorScheme.surfaceContainer
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isNeo) Modifier.neoHardShadow(offset = 4.dp, color = MaterialTheme.colorScheme.outline, cornerRadius = 12.dp)
                else if (isBento) Modifier.shadow(
                    elevation = 4.dp,
                    shape = cardShape,
                    spotColor = BentoCocoa.copy(alpha = 0.12f),
                    ambientColor = BentoCocoa.copy(alpha = 0.08f)
                )
                else Modifier.shadow(
                    elevation = 4.dp,
                    shape = cardShape,
                    spotColor = MaterialTheme.colorScheme.scrim.copy(alpha = 0.16f),
                    ambientColor = MaterialTheme.colorScheme.scrim.copy(alpha = 0.08f)
                )
            ),
        shape = cardShape,
        colors = CardDefaults.cardColors(
            containerColor = cardBg
        ),
        border = cardBorder
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.Default),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Default),
            content = content
        )
    }
}

@Composable
fun FoodLabActionButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    danger: Boolean = false
) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val buttonShape = when {
        isNeo -> RoundedCornerShape(8.dp)
        isBento -> RoundedCornerShape(99.dp)
        else -> RoundedCornerShape(14.dp)
    }
    val borderColor = when {
        isNeo -> MaterialTheme.colorScheme.outline
        isBento -> BentoBorder
        else -> if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    }
    val borderWidth = when {
        isNeo -> 2.dp
        isBento -> 1.5.dp
        else -> 1.dp
    }
    val containerColor = when {
        isNeo -> if (danger) Color(0xFFFF8A80) else NeoBrutalAmber
        isBento -> if (danger) Color(0xFFFF8A80) else BentoBerryPink
        else -> if (danger) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = when {
        isNeo -> MaterialTheme.colorScheme.onSurface
        isBento -> Color.White
        else -> if (danger) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.primary
    }

    Button(
        onClick = onClick,
        contentPadding = PaddingValues(start = 12.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
        modifier = modifier
            .height(48.dp)
            .then(
                if (isNeo) Modifier.neoHardShadow(offset = 3.dp, color = MaterialTheme.colorScheme.outline, cornerRadius = 8.dp)
                else if (isBento) Modifier.shadow(elevation = 3.dp, shape = buttonShape, spotColor = BentoCocoa.copy(alpha = 0.15f))
                else Modifier
            )
            .applePressEffect(pressedScale = 0.97f, onClick = onClick)
            .border(borderWidth, borderColor, buttonShape),
        shape = buttonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = contentColor)
        Spacer(modifier = Modifier.width(AppSpacing.Tight))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (isNeo || isBento) FontWeight.Black else FontWeight.Bold),
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
        )
    }
}

@Composable
fun DashboardDateButton(
    contentDescription: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    icon: @Composable () -> Unit
) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val btnShape = if (isNeo) RoundedCornerShape(8.dp) else RoundedCornerShape(14.dp)
    val btnBorder = if (isNeo) BorderStroke(2.dp, MaterialTheme.colorScheme.outline) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

    Box(
        modifier = Modifier
            .size(48.dp)
            .then(
                if (isNeo) Modifier.neoHardShadow(offset = 3.dp, color = MaterialTheme.colorScheme.outline, cornerRadius = 8.dp)
                else Modifier
            )
            .applePressEffect(pressedScale = 0.97f, onClick = if (enabled) onClick else null)
            .clip(btnShape)
            .background(if (isNeo) NeoBrutalSurface else MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(btnBorder.width, btnBorder.brush, btnShape)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            icon()
        }
    }
}

@Composable
fun SmoothProgressRail(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val railShape = if (isNeo) RoundedCornerShape(4.dp) else RoundedCornerShape(99.dp)
    val railTrackBg = if (isNeo) Color(0xFFE2DBCB) else MaterialTheme.colorScheme.surfaceContainerLow
    val railBorder = if (isNeo) Modifier.border(1.dp, MaterialTheme.colorScheme.outline, railShape) else Modifier

    val motionAllowed = animatorDurationScale() > 0f
    val animProgressState = androidx.compose.animation.core.animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = if (motionAllowed) AppleSprings.DefaultFloat else snap(),
        label = "SmoothProgressRail"
    )

    Box(
        modifier = modifier
            .height(10.dp)
            .then(railBorder)
            .clip(railShape)
            .background(railTrackBg)
            .padding(if (isNeo) 0.5.dp else 1.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = animProgressState.value
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                }
                .clip(railShape)
                .background(color)
        )
    }
}

@Composable
fun NutritionMetricChip(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold).tabular, color = color)
    }
}

@Composable
fun MacroSummaryPill(
    label: String,
    consumed: Int,
    target: Int,
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = color)
            Text("${(progress * 100).coerceIn(0f, 999f).toInt()}%", style = MaterialTheme.typography.labelSmall.tabular, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        SmoothProgressRail(progress = progress, color = color, modifier = Modifier.fillMaxWidth().height(8.dp))
        Text(
            "$consumed / $target g",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold).tabular,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun WeeklyProgressCell(
    label: String,
    progress: Float,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progressColor = when {
        progress > 1f -> MaterialTheme.colorScheme.error
        progress > 0f -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    Column(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainerLow)
            .border(
                1.dp,
                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.75f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = AppSpacing.Tight, vertical = AppSpacing.Tight),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal), color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
        SmoothProgressRail(progress = progress, color = progressColor, modifier = Modifier.fillMaxWidth().height(6.dp))
    }
}

internal fun shouldConfirmMealSwipeDelete(
    draggedOffsetPx: Float,
    rowWidthPx: Float,
    minFraction: Float = 0.45f
): Boolean {
    if (!draggedOffsetPx.isFinite() || !rowWidthPx.isFinite() || rowWidthPx <= 0f) return false
    return draggedOffsetPx <= -(rowWidthPx * minFraction)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealItemRow(
    meal: MealEntry,
    accentColor: Color,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    dragDropState: MealDragDropState? = null,
    boundsOwner: Any? = null,
    textColor: Color? = null,
    secondaryTextColor: Color? = null,
    rowBackgroundColor: Color? = null,
    macroContentColor: Color? = null,
    macroContainerColor: Color? = null,
    macroBorderColor: Color? = null
) {
    val haptic = LocalHapticFeedback.current
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val isNothing = MaterialTheme.isNothingOs
    val effectiveTextColor = textColor ?: if (isBento) BentoCocoa else MaterialTheme.colorScheme.onSurface
    val effectiveSecondaryColor = secondaryTextColor ?: if (isBento) BentoCocoa.copy(alpha = 0.70f) else MaterialTheme.colorScheme.onSurfaceVariant
    val effectiveRowBg = rowBackgroundColor ?: when {
        isBento -> BentoSurface
        isNothing -> NothingSurface
        isNeo -> MaterialTheme.colorScheme.surfaceContainer
        else -> FoodLabPalette.CardDark
    }
    var itemCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var rowWidthPx by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    val currentMeal by rememberUpdatedState(meal)
    val isBeingDragged by remember(dragDropState, meal.id) {
        derivedStateOf { dragDropState?.isDragging == true && dragDropState.draggedMeal?.id == meal.id }
    }
    val isAnyDragging by remember(dragDropState) {
        derivedStateOf { dragDropState?.isDragging == true }
    }

    val swipeStateHolder = remember { arrayOfNulls<SwipeToDismissBoxState>(1) }
    val dismissState = rememberSwipeToDismissBoxState(
        positionalThreshold = { totalDistance -> totalDistance * 0.55f },
        confirmValueChange = { dismissValue ->
            if (dismissValue == SwipeToDismissBoxValue.EndToStart) {
                val state = swipeStateHolder[0]
                val draggedPx = state?.let {
                    try { it.requireOffset() } catch (_: Exception) { 0f }
                } ?: 0f
                if (shouldConfirmMealSwipeDelete(draggedPx, rowWidthPx)) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onDelete()
                    true
                } else {
                    false
                }
            } else {
                false
            }
        }
    )
    androidx.compose.runtime.SideEffect { swipeStateHolder[0] = dismissState }

    val isArmedToDelete by remember {
        derivedStateOf {
            val draggedPx = try { dismissState.requireOffset() } catch (_: Exception) { 0f }
            shouldConfirmMealSwipeDelete(draggedPx, rowWidthPx)
        }
    }
    LaunchedEffect(isArmedToDelete) {
        if (isArmedToDelete) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = !isBeingDragged && !isAnyDragging,
        modifier = modifier.fillMaxWidth(),
        backgroundContent = {
            val isSwipingLeft = dismissState.dismissDirection == SwipeToDismissBoxValue.EndToStart ||
                dismissState.targetValue == SwipeToDismissBoxValue.EndToStart
            val color = when {
                isArmedToDelete -> MaterialTheme.colorScheme.errorContainer
                isSwipingLeft -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                else -> Color.Transparent
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(color)
                    .padding(horizontal = AppSpacing.Default),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (isSwipingLeft) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Elimina pasto",
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.graphicsLayer {
                            val s = if (isArmedToDelete) 1.12f else 0.86f
                            scaleX = s
                            scaleY = s
                            alpha = if (isArmedToDelete) 1f else 0.65f
                        }
                    )
                }
            }
        },
        content = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .graphicsLayer {
                        alpha = if (isBeingDragged) 0.30f else 1.0f
                    }
                    .background(effectiveRowBg)
                    .onPlaced { coords ->
                        itemCoordinates = coords
                        if (coords.size.width > 0) {
                            rowWidthPx = coords.size.width.toFloat()
                        }
                    }
                    .then(
                        if (dragDropState != null) {
                            Modifier.pointerInput(meal.id) {
                                try {
                                    val velocityTracker = VelocityTracker()
                                    detectDragGesturesAfterLongPress(
                                        onDragStart = { localOffset ->
                                            if (dismissState.currentValue != SwipeToDismissBoxValue.Settled ||
                                                dismissState.targetValue != SwipeToDismissBoxValue.Settled) {
                                                return@detectDragGesturesAfterLongPress
                                            }
                                            velocityTracker.resetTracking()
                                            itemCoordinates?.let { coords ->
                                                val rootTopLeft = coords.positionInRoot()
                                                val touchInRoot = rootTopLeft + localOffset
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                dragDropState.onDragStart(
                                                    meal = currentMeal,
                                                    sourceMealType = currentMeal.mealType,
                                                    itemTopLeftInRoot = rootTopLeft,
                                                    itemWidthPx = coords.size.width.toFloat(),
                                                    itemHeightPx = coords.size.height.toFloat(),
                                                    touchPositionInRoot = touchInRoot,
                                                    owner = boundsOwner
                                                )
                                            }
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            velocityTracker.addPosition(change.uptimeMillis, change.position)
                                            val coords = itemCoordinates
                                            if (coords != null && coords.isAttached) {
                                                dragDropState.onDragTo(coords.localToRoot(change.position))
                                            } else {
                                                dragDropState.onDrag(dragAmount)
                                            }
                                        },
                                        onDragEnd = {
                                            val v = velocityTracker.calculateVelocity()
                                            dragDropState.onDragEnd(velocity = Offset(v.x, v.y)) { droppedMeal, targetType ->
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                dragDropState.onDropListener?.invoke(droppedMeal, targetType)
                                            }
                                        },
                                        onDragCancel = {
                                            velocityTracker.resetTracking()
                                            dragDropState.onDragCancel()
                                        }
                                    )
                                } finally {
                                    if (dragDropState.isDragging && dragDropState.draggedMeal?.id == currentMeal.id) {
                                        dragDropState.onDragCancel()
                                    }
                                }
                            }
                        } else {
                            Modifier
                        }
                    )
                    .applePressEffect(pressedScale = 0.985f, onClick = onClick)
                    .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(28.dp)
                            .background(accentColor, RoundedCornerShape(99.dp))
                    )
                    Spacer(modifier = Modifier.width(AppSpacing.Tight))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                meal.foodName,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = effectiveTextColor,
                                maxLines = 2,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Text(
                                " (${meal.quantityGrams}g)",
                                style = MaterialTheme.typography.labelSmall.tabular,
                                color = effectiveSecondaryColor
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MacroBadge(
                                label = "C",
                                value = "${meal.carbs.roundToInt()}g",
                                color = MaterialTheme.macroColors.carbs,
                                contentColor = macroContentColor,
                                containerColor = macroContainerColor,
                                borderColor = macroBorderColor
                            )
                            MacroBadge(
                                label = "P",
                                value = "${meal.protein.roundToInt()}g",
                                color = MaterialTheme.macroColors.protein,
                                contentColor = macroContentColor,
                                containerColor = macroContainerColor,
                                borderColor = macroBorderColor
                            )
                            MacroBadge(
                                label = "F",
                                value = "${meal.fat.roundToInt()}g",
                                color = MaterialTheme.macroColors.fat,
                                contentColor = macroContentColor,
                                containerColor = macroContainerColor,
                                borderColor = macroBorderColor
                            )
                        }
                    }
                }
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.padding(start = AppSpacing.Tight)
                ) {
                    Text(
                        "${meal.calories}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp).tabular,
                        color = effectiveTextColor
                    )
                    Text(
                        "KCAL",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
                        color = if (isBento && textColor != null) secondaryTextColor ?: textColor else accentColor
                    )
                }
            }
        }
    )
}

@Composable
fun QuickFavoritesRow(
    favoriteFoods: List<FoodItem>,
    onQuickLog: (FoodItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (favoriteFoods.isEmpty()) return

    val haptic = LocalHapticFeedback.current
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val isNothing = MaterialTheme.isNothingOs
    val soundManager = LocalSoundManager.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight),
            modifier = Modifier.padding(horizontal = AppSpacing.Micro)
        ) {
            Icon(
                Icons.Default.Favorite,
                contentDescription = null,
                tint = if (isNothing) NothingRed else if (isBento) BentoBerryPink else MaterialTheme.colorScheme.error,
                modifier = Modifier.size(16.dp)
            )
            Text(
                if (isNothing) "PREFERITI RAPIDI" else "QUICK FAVORITES",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontFamily = if (isNothing) androidx.compose.ui.text.font.FontFamily.Monospace else null,
                    letterSpacing = if (isNothing) 1.0.sp else 0.sp
                ),
                color = if (isNothing) NothingTextDisplay else if (isBento) BentoCocoa else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.semantics { heading() }
            )
            if (isBento) {
                BentoStickerBadge(
                    text = "Favorites",
                    icon = Icons.Default.Cookie,
                    backgroundColor = BentoSurfaceContainerHigh,
                    textColor = BentoCocoa
                )
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(favoriteFoods, key = { it.id }, contentType = { "favorite_food" }) { food ->
                val servingGrams = if (food.defaultServingSize > 0) food.defaultServingSize else 100
                val cals = food.caloriesPer100g * servingGrams / 100
                val favShape = when {
                    isNothing -> RoundedCornerShape(999.dp)
                    isBento -> RoundedCornerShape(99.dp)
                    else -> RoundedCornerShape(22.dp)
                }
                val favBorder = when {
                    isNothing -> BorderStroke(1.dp, NothingBorderVisible)
                    isBento -> BorderStroke(1.2.dp, BentoBorder)
                    else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                }
                val favBg = when {
                    isNothing -> NothingSurfaceRaised
                    isBento -> BentoSurface
                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                }

                Surface(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .then(
                            if (isNothing) Modifier
                            else if (isBento) Modifier.shadow(elevation = 2.dp, shape = favShape, spotColor = BentoCocoa.copy(alpha = 0.12f))
                            else Modifier
                        )
                        .applePressEffect(pressedScale = 0.97f) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            soundManager.playSound("power_up")
                            onQuickLog(food)
                        },
                    shape = favShape,
                    color = favBg,
                    border = favBorder
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Quick add ${food.name}",
                            tint = if (isNothing) NothingRed else if (isBento) BentoBerryPink else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            food.name,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isNothing || isBento) FontWeight.Bold else FontWeight.SemiBold,
                                fontFamily = if (isNothing) androidx.compose.ui.text.font.FontFamily.Monospace else null
                            ),
                            color = if (isNothing) NothingTextPrimary else if (isBento) BentoCocoa else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            if (isNothing) "[ ${cals} KCAL ]" else "${cals} kcal",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isNothing || isBento) FontWeight.Medium else FontWeight.Normal,
                                fontFamily = if (isNothing) androidx.compose.ui.text.font.FontFamily.Monospace else null
                            ).tabular,
                            color = if (isNothing) NothingTextSecondary else if (isBento) BentoBerryPink else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedMacroLineChart(title: String, data: List<Float>, labels: List<String>, color: Color, suffix: String = "", onClick: () -> Unit = {}) {
    val maxVal = data.maxOrNull()?.let { if (it > 0) it else 100f } ?: 100f
    val textMeasurer = androidx.compose.ui.text.rememberTextMeasurer()
    val valueStyle = MaterialTheme.typography.labelSmall.copy(color = color, fontWeight = FontWeight.Bold)
    val reveal = remember(data) { androidx.compose.animation.core.Animatable(0f) }
    val motionAllowed = animatorDurationScale() > 0f
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    val surfaceColor = MaterialTheme.colorScheme.surface

    LaunchedEffect(data, motionAllowed) {
        if (!motionAllowed) {
            reveal.snapTo(1f)
        } else {
            reveal.snapTo(0f)
            reveal.animateTo(
                targetValue = 1f,
                animationSpec = AppleSprings.DefaultFloat
            )
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clickable { onClick() }
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f), RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
        ) {
            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(AppSpacing.Default)
                    .drawWithCache {
                        val pCount = data.size
                        val topMargin = 12.dp.toPx()
                        val bottomMargin = 18.dp.toPx()
                        val availableHeight = size.height - topMargin - bottomMargin
                        val stepX = if (pCount > 1) size.width / (pCount - 1) else size.width / 2f
                        val points = if (pCount > 0) {
                            List(pCount) { idx ->
                                val ratio = if (maxVal > 0f) data[idx] / maxVal else 0f
                                val x = if (pCount > 1) idx * stepX else size.width / 2f
                                val y = size.height - bottomMargin - (ratio * availableHeight)
                                Offset(x, y)
                            }
                        } else emptyList()

                        val areaPath = Path()
                        val gridStrokePx = 1.dp.toPx()
                        val lineStrokePx = 3.dp.toPx()
                        val outerDotPx = 5.dp.toPx()
                        val innerDotPx = 2.dp.toPx()
                        val gridColor = outlineColor.copy(alpha = 0.15f)
                        val lineColor = color.copy(alpha = 0.82f)
                        val areaBrush = Brush.verticalGradient(
                            colors = listOf(color.copy(alpha = 0.28f), color.copy(alpha = 0.02f))
                        )
                        val chipBgColor = surfaceColor.copy(alpha = 0.92f)
                        val chipCorner = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        val visibleLabelStep = when {
                            pCount <= 4 -> 1
                            pCount <= 8 -> 2
                            else -> kotlin.math.ceil(pCount / 4f).toInt().coerceAtLeast(2)
                        }
                        val chipPaddingX = 5.dp.toPx()
                        val chipPaddingY = 3.dp.toPx()
                        val minChipX = 2.dp.toPx()
                        val minChipY = 2.dp.toPx()
                        val chipGap = 8.dp.toPx()
                        val labelsByIndex = points.mapIndexed { index, pt ->
                            val shouldLabel = index == 0 || index == points.lastIndex || index % visibleLabelStep == 0
                            if (!shouldLabel) null
                            else {
                                val vText = if (suffix.isNotBlank()) "${data[index].toInt()}$suffix" else data[index].toInt().toString()
                                val measuredText = textMeasurer.measure(text = vText, style = valueStyle)
                                val chipWidth = measuredText.size.width + chipPaddingX * 2f
                                val chipHeight = measuredText.size.height + chipPaddingY * 2f
                                val preferredY = pt.y - chipHeight - chipGap
                                val chipX = (pt.x - chipWidth / 2f).coerceIn(minChipX, (size.width - chipWidth - minChipX).coerceAtLeast(minChipX))
                                val chipY = preferredY.coerceIn(minChipY, (size.height - bottomMargin - chipHeight - minChipY).coerceAtLeast(minChipY))
                                Triple(measuredText, Offset(chipX, chipY), Size(chipWidth, chipHeight))
                            }
                        }

                        onDrawBehind {
                            if (pCount == 0) return@onDrawBehind

                            for (i in 0 until 4) {
                                val y = topMargin + (availableHeight / 3f) * i
                                drawLine(
                                    color = gridColor,
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = gridStrokePx
                                )
                            }

                            val revealPoints = ((pCount - 1) * reveal.value).coerceAtLeast(0f)
                            val wholeSegments = revealPoints.toInt().coerceAtMost((pCount - 1).coerceAtLeast(0))
                            val partial = revealPoints - wholeSegments

                            if (pCount > 1) {
                                for (i in 0 until wholeSegments) {
                                    drawLine(
                                        color = lineColor,
                                        start = points[i],
                                        end = points[i + 1],
                                        strokeWidth = lineStrokePx,
                                        cap = StrokeCap.Round
                                    )
                                }
                                if (wholeSegments < pCount - 1 && partial > 0f) {
                                    val start = points[wholeSegments]
                                    val end = points[wholeSegments + 1]
                                    val partialPoint = Offset(
                                        x = start.x + (end.x - start.x) * partial,
                                        y = start.y + (end.y - start.y) * partial
                                    )
                                    drawLine(
                                        color = lineColor,
                                        start = start,
                                        end = partialPoint,
                                        strokeWidth = lineStrokePx,
                                        cap = StrokeCap.Round
                                    )
                                }
                            }

                            areaPath.rewind()
                            if (pCount == 1) {
                                areaPath.moveTo(points[0].x, size.height - bottomMargin)
                                areaPath.lineTo(points[0].x, points[0].y)
                                areaPath.lineTo(points[0].x + 1f, points[0].y)
                                areaPath.lineTo(points[0].x + 1f, size.height - bottomMargin)
                                areaPath.close()
                            } else {
                                areaPath.moveTo(points[0].x, size.height - bottomMargin)
                                areaPath.lineTo(points[0].x, points[0].y)
                                for (i in 1..wholeSegments) {
                                    areaPath.lineTo(points[i].x, points[i].y)
                                }
                                val endX = if (wholeSegments < pCount - 1 && partial > 0f) {
                                    val start = points[wholeSegments]
                                    val end = points[wholeSegments + 1]
                                    val partialX = start.x + (end.x - start.x) * partial
                                    val partialY = start.y + (end.y - start.y) * partial
                                    areaPath.lineTo(partialX, partialY)
                                    partialX
                                } else {
                                    points[minOf(wholeSegments, points.lastIndex)].x
                                }
                                areaPath.lineTo(endX, size.height - bottomMargin)
                                areaPath.close()
                            }

                            drawPath(path = areaPath, brush = areaBrush)

                            val visiblePointsCount = (wholeSegments + 1).coerceAtMost(points.size)
                            for (index in 0 until visiblePointsCount) {
                                val pt = points[index]
                                drawCircle(color = color, radius = outerDotPx, center = pt)
                                drawCircle(color = surfaceColor, radius = innerDotPx, center = pt)

                                val labelData = labelsByIndex[index] ?: continue
                                val (measuredText, chipTopLeft, chipSize) = labelData
                                drawRoundRect(
                                    color = chipBgColor,
                                    topLeft = chipTopLeft,
                                    size = chipSize,
                                    cornerRadius = chipCorner
                                )
                                drawText(
                                    textLayoutResult = measuredText,
                                    topLeft = Offset(
                                        x = chipTopLeft.x + chipPaddingX,
                                        y = chipTopLeft.y + chipPaddingY
                                    )
                                )
                            }
                        }
                    }
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val labelStep = when {
                labels.size <= 5 -> 1
                labels.size <= 9 -> 2
                else -> kotlin.math.ceil(labels.size / 5f).toInt().coerceAtLeast(2)
            }
            labels.forEachIndexed { index, label ->
                Text(
                    text = if (index == 0 || index == labels.lastIndex || index % labelStep == 0) label.takeLast(2) else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}


@Composable
fun HorizontalDatePicker(
    currentDate: String,
    today: String,
    streakCount: Int,
    weightText: String = "",
    onWeightClick: () -> Unit = {},
    onOpenStreakCalendar: () -> Unit = {},
    onDateChange: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val dateItems = remember(currentDate) {
        val pivot = SessionManager.parseDateString(currentDate)
        val cal = Calendar.getInstance()
        val nameFmt = DayNameFormatter.get()!!
        val numFmt = DayNumberFormatter.get()!!
        (-2..2).map { offset ->
            cal.time = pivot
            cal.add(Calendar.DAY_OF_YEAR, offset)
            val d = cal.time
            Triple(
                SessionManager.formatDate(d),
                nameFmt.format(d).replaceFirstChar { it.uppercase() }.take(3),
                numFmt.format(d).trimStart('0').ifEmpty { "0" }
            )
        }
    }
    val headerDateLabel = remember(currentDate) {
        try {
            val d = SessionManager.parseDateString(currentDate)
            val fmt = SimpleDateFormat("EEEE d", Locale.ITALIAN)
            fmt.format(d).replaceFirstChar { it.uppercase() }
        } catch (_: Exception) {
            currentDate
        }
    }
    val titleText = if (currentDate == today) "Oggi" else headerDateLabel
    val fontScale = LocalDensity.current.fontScale

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Compact single-row Header: Oggi + Streak pill | Emerald Weight Chip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .padding(end = AppSpacing.Tight)
                    .applePressEffect(pressedScale = 0.98f, onClick = onOpenStreakCalendar),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 28.sp,
                        lineHeight = 32.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.6).sp
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (streakCount > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(FoodLabPalette.CarbsAmber.copy(alpha = 0.16f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = "Streak",
                            tint = FoodLabPalette.CarbsAmber,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${streakCount}g",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            ).tabular,
                            color = FoodLabPalette.CarbsAmber,
                            maxLines = 1
                        )
                    }
                }
            }

            if (weightText.isNotBlank()) {
                CompactWeightChip(weightText = weightText, onClick = onWeightClick)
            }
        }

        // Frameless 5-Day Pill Rail (compact height, crisp white active pill + emerald dot)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            dateItems.forEach { (date, dayName, dayNumber) ->
                val isSelected = date == currentDate
                val isToday = date == today
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .applePressEffect(pressedScale = 0.96f) { onDateChange(date) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                when {
                                    isSelected -> Color.White
                                    isToday -> Color.White.copy(alpha = 0.08f)
                                    else -> Color.Transparent
                                }
                            )
                            .padding(horizontal = 2.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val pillColor = if (isSelected) Color.Black else Color(0xFF8E8E93)
                        val pillWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                        if (fontScale >= 1.5f) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = dayName,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        lineHeight = 11.sp,
                                        fontWeight = pillWeight
                                    ),
                                    color = pillColor,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = dayNumber,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = 12.sp,
                                        lineHeight = 13.sp,
                                        fontWeight = pillWeight
                                    ).tabular,
                                    color = pillColor,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Text(
                                text = "$dayName $dayNumber",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 12.sp,
                                    fontWeight = pillWeight
                                ).tabular,
                                color = pillColor,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) FoodLabPalette.Emerald else Color.Transparent)
                    )
                }
            }
        }
    }
}

@Composable
fun AppleCalorieMacroRings(
    calorieProgress: Float,
    proteinProgress: Float,
    carbsProgress: Float,
    fatProgress: Float,
    calorieColor: Color = MaterialTheme.macroColors.calories,
    proteinColor: Color = Color(0xFF22C55E),
    carbsColor: Color = Color(0xFFF59E0B),
    fatColor: Color = Color(0xFF06B6D4),
    modifier: Modifier = Modifier,
    strokeWidth: androidx.compose.ui.unit.Dp = 7.dp,
    ringGap: androidx.compose.ui.unit.Dp = 3.dp,
    centerContent: (@Composable () -> Unit)? = null
) {
    val motionAllowed = animatorDurationScale() > 0f
    val ringSpec = if (motionAllowed) AppleSprings.DefaultFloat else snap()
    val animCalorieState = androidx.compose.animation.core.animateFloatAsState(
        targetValue = calorieProgress.coerceIn(0f, 1f),
        animationSpec = ringSpec,
        label = "animCalorieRing"
    )
    val animProteinState = androidx.compose.animation.core.animateFloatAsState(
        targetValue = proteinProgress.coerceIn(0f, 1f),
        animationSpec = ringSpec,
        label = "animProteinRing"
    )
    val animCarbsState = androidx.compose.animation.core.animateFloatAsState(
        targetValue = carbsProgress.coerceIn(0f, 1f),
        animationSpec = ringSpec,
        label = "animCarbsRing"
    )
    val animFatState = androidx.compose.animation.core.animateFloatAsState(
        targetValue = fatProgress.coerceIn(0f, 1f),
        animationSpec = ringSpec,
        label = "animFatRing"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val strokePx = strokeWidth.toPx()
                    val gapPx = ringGap.toPx()
                    val step = strokePx + gapPx
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val baseRadius = (minOf(size.width, size.height) / 2f) - strokePx / 2f
                    val stroke = Stroke(width = strokePx, cap = StrokeCap.Round)
                    val ringRadii = floatArrayOf(
                        baseRadius,
                        baseRadius - step,
                        baseRadius - 2f * step,
                        baseRadius - 3f * step
                    )
                    val ringColors = arrayOf(calorieColor, proteinColor, carbsColor, fatColor)
                    val ringTrackColors = Array(4) { idx -> ringColors[idx].copy(alpha = 0.16f) }
                    val ringTopLefts = Array(4) { idx ->
                        val r = ringRadii[idx]
                        Offset(center.x - r, center.y - r)
                    }
                    val ringSizes = Array(4) { idx ->
                        val d = ringRadii[idx] * 2f
                        Size(d, d)
                    }
                    val minRadius = strokePx / 2f

                    onDrawBehind {
                        val progresses = floatArrayOf(
                            animCalorieState.value,
                            animProteinState.value,
                            animCarbsState.value,
                            animFatState.value
                        )
                        for (idx in 0 until 4) {
                            val radius = ringRadii[idx]
                            if (radius > minRadius) {
                                drawCircle(
                                    color = ringTrackColors[idx],
                                    radius = radius,
                                    center = center,
                                    style = stroke
                                )
                                val p = progresses[idx]
                                if (p > 0.005f) {
                                    drawArc(
                                        color = ringColors[idx],
                                        startAngle = -90f,
                                        sweepAngle = p * 360f,
                                        useCenter = false,
                                        topLeft = ringTopLefts[idx],
                                        size = ringSizes[idx],
                                        style = stroke
                                    )
                                }
                            }
                        }
                    }
                }
        )
        centerContent?.invoke()
    }
}

@Composable
private fun AppleMacroMetricLine(
    dotColor: Color,
    label: String,
    consumed: Int,
    target: Int
) {
    val progress = if (target > 0) (consumed.toFloat() / target).coerceIn(0f, 1f) else 0f
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(dotColor)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "${consumed}g / ${target}g",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium).tabular,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        SmoothProgressRail(
            progress = progress,
            color = dotColor,
            modifier = Modifier.fillMaxWidth().height(5.dp)
        )
    }
}

@Composable
private fun BentoMacroCell(
    label: String,
    consumed: Int,
    target: Int,
    color: Color,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    val progress = if (target > 0) (consumed.toFloat() / target).coerceIn(0f, 1f) else 0f

    Card(
        modifier = modifier
            .shadow(
                elevation = 3.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = BentoCocoa.copy(alpha = 0.08f)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(1.5.dp, BentoBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.Tight, vertical = AppSpacing.Tight),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(color)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    color = BentoCocoa,
                    maxLines = 1
                )
            }

            Text(
                text = "${consumed}g / ${target}g",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                ).tabular,
                color = BentoCocoa.copy(alpha = 0.85f),
                maxLines = 1
            )

            SmoothProgressRail(
                progress = progress,
                color = color,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
            )
        }
    }
}

@Composable
fun CompactStepChip(
    steps: Int,
    stepsTarget: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isNothing = MaterialTheme.isNothingOs
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val chipShape = when {
        isNeo -> RoundedCornerShape(8.dp)
        else -> RoundedCornerShape(99.dp)
    }
    val chipBorder = when {
        isNothing -> BorderStroke(1.dp, NothingBorderVisible)
        isNeo -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
        isBento -> BorderStroke(1.5.dp, BentoBorder)
        else -> null
    }
    val chipBg = when {
        isNothing -> NothingSurfaceRaised
        isNeo -> NeoBrutalSurface
        isBento -> BentoSurfaceContainerHigh
        else -> MaterialTheme.colorScheme.surfaceContainer
    }
    val iconTint = when {
        isNothing -> NothingRed
        isNeo -> MaterialTheme.colorScheme.onSurface
        isBento -> BentoBerryPink
        else -> MaterialTheme.colorScheme.primary
    }
    val textColor = when {
        isNothing -> NothingTextDisplay
        isNeo -> MaterialTheme.colorScheme.onSurface
        isBento -> BentoCocoa
        else -> MaterialTheme.colorScheme.onSurface
    }

    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .then(
                if (isNeo) Modifier.neoHardShadow(offset = 3.dp, color = MaterialTheme.colorScheme.outline, cornerRadius = 8.dp)
                else Modifier
            )
            .applePressEffect(pressedScale = 0.97f, onClick = onClick)
            .clip(chipShape)
            .background(chipBg)
            .then(
                if (chipBorder != null) Modifier.border(chipBorder.width, chipBorder.brush, chipShape)
                else Modifier
            )
            .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
            contentDescription = "Passi",
            tint = iconTint,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = "$steps",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFamily = if (isNothing) androidx.compose.ui.text.font.FontFamily.Monospace else null
            ).tabular,
            color = textColor
        )
    }
}

@Composable
private fun BentoHeroHeader(
    remainingCalories: Int,
    targetCalories: Int,
    loggedCalories: Int,
    burnedCalories: Int,
    proteinConsumed: Float,
    proteinTarget: Float,
    carbsConsumed: Float,
    carbsTarget: Float,
    fatConsumed: Float,
    fatTarget: Float,
    steps: Int,
    stepsTarget: Int,
    isMascotTyping: Boolean,
    isMascotActive: Boolean = true,
    weightText: String,
    onWeightClick: () -> Unit,
    onStepClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { testTag = "dashboard_hero_card" },
        verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
    ) {
        // Unified Bento Calorie Hero Card (warm BentoSurface with BentoBorder)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 6.dp,
                    shape = RoundedCornerShape(24.dp),
                    spotColor = BentoCocoa.copy(alpha = 0.12f),
                    ambientColor = BentoCocoa.copy(alpha = 0.08f)
                ),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = BentoSurface),
            border = BorderStroke(2.dp, BentoBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppSpacing.Default),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
            ) {
                // Top status bar inside hero card: Badge on left, Compact Steps & Weight Chips on right
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(if (remainingCalories < 0) MaterialTheme.colorScheme.error else BentoBerryPink)
                            .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight)
                    ) {
                        Text(
                            text = if (remainingCalories >= 0) "RIMASTE" else "IN ECCESSO",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                letterSpacing = 0.6.sp
                            ),
                            color = Color.White
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CompactStepChip(
                            steps = steps,
                            stepsTarget = stepsTarget,
                            onClick = onStepClick
                        )
                        CompactWeightChip(
                            weightText = weightText,
                            onClick = onWeightClick
                        )
                    }
                }

                // Middle Section: Calories & Breakdown on Left, Mascot organic on Right
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                        ) {
                            Text(
                                text = if (remainingCalories >= 0) "$remainingCalories" else "${-remainingCalories}",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 40.sp,
                                    letterSpacing = (-1.5).sp
                                ).tabular,
                                color = BentoCocoa
                            )
                            Text(
                                text = "KCAL",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                ),
                                color = BentoBerryPink,
                                modifier = Modifier.padding(bottom = AppSpacing.Micro)
                            )
                        }

                        Text(
                            text = "Obiettivo $targetCalories kcal • Consumate $loggedCalories • Bruciate $burnedCalories",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, lineHeight = 14.sp).tabular,
                            color = BentoCocoa.copy(alpha = 0.70f)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Compact macro distribution indicator
                        MacroDistributionBar(
                            carbs = carbsConsumed,
                            protein = proteinConsumed,
                            fat = fatConsumed,
                            modifier = Modifier.fillMaxWidth().padding(end = 12.dp)
                        )
                    }

                    // Mascot living organically on the surface (no ugly container box!)
                    AnimatedFoodLabMascot(
                        state = when {
                            remainingCalories < 0 -> MascotState.OverTarget
                            isMascotTyping -> MascotState.Typing
                            else -> MascotState.Idle
                        },
                        isActive = isMascotActive,
                        modifier = Modifier
                            .size(80.dp)
                            .padding(start = 4.dp)
                    )
                }
            }
        }

        // Bento Row 2: 3 Separate Macro Bento Pillar Cards (Carbs, Protein, Fat)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BentoMacroCell(
                label = "Carboidrati",
                consumed = carbsConsumed.roundToInt(),
                target = carbsTarget.roundToInt(),
                color = MaterialTheme.macroColors.carbs,
                bgColor = BentoTintCarb,
                modifier = Modifier.weight(1f)
            )

            BentoMacroCell(
                label = "Proteine",
                consumed = proteinConsumed.roundToInt(),
                target = proteinTarget.roundToInt(),
                color = MaterialTheme.macroColors.protein,
                bgColor = BentoTintProtein,
                modifier = Modifier.weight(1f)
            )

            BentoMacroCell(
                label = "Grassi",
                consumed = fatConsumed.roundToInt(),
                target = fatTarget.roundToInt(),
                color = MaterialTheme.macroColors.fat,
                bgColor = BentoTintFat,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun NothingMacroPillar(
    label: String,
    code: String,
    consumed: Int,
    target: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val progress = if (target > 0) consumed.toFloat() / target.toFloat() else 0f
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(NothingSurface)
            .border(1.dp, NothingBorderVisible, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 0.8.sp
                    ),
                    color = NothingTextSecondary
                )
                Text(
                    text = code,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        fontWeight = FontWeight.Normal,
                        fontSize = 11.sp
                    ),
                    color = NothingTextSecondary
                )
            }
            Text(
                text = "${consumed}g / ${target}g",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 0.2.sp
                ).tabular,
                color = accentColor
            )
            // 8-segment mini bar
            NothingSegmentedProgressBar(
                progress = progress,
                segments = 8,
                segmentHeight = 4.dp,
                segmentGap = 1.5.dp,
                activeColor = accentColor,
                emptyColor = NothingBorder,
                overflowColor = NothingRed
            )
        }
    }
}

@Composable
private fun NothingHeroHeader(
    remainingCalories: Int,
    targetCalories: Int,
    loggedCalories: Int,
    burnedCalories: Int,
    proteinConsumed: Float,
    proteinTarget: Float,
    carbsConsumed: Float,
    carbsTarget: Float,
    fatConsumed: Float,
    fatTarget: Float,
    steps: Int,
    stepsTarget: Int,
    isMascotTyping: Boolean,
    isMascotActive: Boolean = true,
    weightText: String,
    onWeightClick: () -> Unit,
    onStepClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val isOverLimit = remainingCalories < 0
    val displayRemaining = if (remainingCalories >= 0) remainingCalories else -remainingCalories
    val progress = if (targetCalories > 0) loggedCalories.toFloat() / targetCalories.toFloat() else 0f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { testTag = "dashboard_hero_card" },
        verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
    ) {
        // Main Nothing Industrial Instrument Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, NothingBorderVisible, RoundedCornerShape(14.dp)),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = NothingSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .nothingDotGridBackground(dotColor = NothingBorderVisible.copy(alpha = 0.25f))
                    .padding(AppSpacing.Default),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
            ) {
                // Top Instrument Bar: Status / System telemetry + Step & Weight Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (isOverLimit) NothingRed else NothingTextDisplay)
                        )
                        Text(
                            text = "SYS // CALORIE.MATRIX",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 1.0.sp
                            ),
                            color = NothingTextSecondary
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NothingTechnicalChip(
                            label = "PASSI",
                            value = "$steps",
                            onClick = {
                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                onStepClick()
                            }
                        )
                        NothingTechnicalChip(
                            label = "PESO",
                            value = weightText,
                            onClick = {
                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                onWeightClick()
                            }
                        )
                    }
                }

                // Primary Display: Circular Glyph Dial (Left) + Teenage Engineering Pocket Operator LCD (Right)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NothingGlyphDial(
                        remainingCalories = remainingCalories,
                        targetCalories = targetCalories,
                        loggedCalories = loggedCalories,
                        isOverLimit = isOverLimit,
                        isActive = isMascotActive
                    )

                    NothingPocketOperatorLcd(
                        isOverLimit = isOverLimit,
                        isTyping = isMascotTyping,
                        isActive = isMascotActive,
                        modifier = Modifier.weight(1f, fill = false).padding(start = 12.dp)
                    )
                }

                Text(
                    text = "GOAL $targetCalories · LOGGED $loggedCalories · BURNED -$burnedCalories",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        fontSize = 11.sp,
                        letterSpacing = 0.8.sp
                    ).tabular,
                    color = NothingTextSecondary
                )

                // Nothing Signature Segmented Progress Bar (discrete LED segments with 2px gaps)
                NothingSegmentedProgressBar(
                    progress = progress,
                    segments = 24,
                    segmentHeight = 8.dp,
                    segmentGap = 2.dp,
                    activeColor = NothingTextDisplay,
                    emptyColor = NothingBorder,
                    overflowColor = NothingRed
                )
            }
        }

        // Row of 3 Macro Pillar Cards (Space Mono uppercase, segmented indicators)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NothingMacroPillar(
                label = "Proteine",
                code = "P",
                consumed = proteinConsumed.roundToInt(),
                target = proteinTarget.roundToInt(),
                accentColor = NothingRed,
                modifier = Modifier.weight(1f)
            )
            NothingMacroPillar(
                label = "Carboidrati",
                code = "C",
                consumed = carbsConsumed.roundToInt(),
                target = carbsTarget.roundToInt(),
                accentColor = NothingTextDisplay,
                modifier = Modifier.weight(1f)
            )
            NothingMacroPillar(
                label = "Grassi",
                code = "F",
                consumed = fatConsumed.roundToInt(),
                target = fatTarget.roundToInt(),
                accentColor = NothingTextSecondary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun NeoBrutalMacroCard(
    label: String,
    tag: String,
    consumed: Float,
    target: Float,
    bannerColor: Color,
    bannerTextColor: Color,
    modifier: Modifier = Modifier
) {
    val progress = (consumed / target.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val cardShape = RoundedCornerShape(10.dp)
    
    Column(
        modifier = modifier
            .neoHardShadow(offset = 4.dp, color = MaterialTheme.colorScheme.outline, cornerRadius = 10.dp)
            .clip(cardShape)
            .background(NeoBrutalSurface)
            .border(2.5.dp, MaterialTheme.colorScheme.outline, cardShape)
    ) {
        // Top solid banner with tag
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(bannerColor)
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = tag,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp,
                    letterSpacing = 0.5.sp
                ),
                color = bannerTextColor
            )
        }
        
        // Divider line under banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(MaterialTheme.colorScheme.outline)
        )
        
        // Body with numbers & chunky stepped meter
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "${consumed.roundToInt()}g",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp
                ).tabular,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "/ ${target.roundToInt()}g",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                ).tabular,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            // 4 Chunky Stepped Blocks Meter
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                for (i in 0 until 4) {
                    val isFilled = progress >= (i * 0.25f + 0.05f)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .background(if (isFilled) bannerColor else Color(0xFFE5DEC9))
                            .border(1.dp, MaterialTheme.colorScheme.outline)
                    )
                }
            }
        }
    }
}

@Composable
private fun NeoBrutalStatChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val chipShape = RoundedCornerShape(6.dp)
    Column(
        modifier = modifier
            .clip(chipShape)
            .background(NeoBrutalSurfaceVariant)
            .border(1.5.dp, MaterialTheme.colorScheme.outline, chipShape)
            .padding(vertical = 4.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 0.3.sp
            ),
            color = Color(0xFF444444)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Black,
                fontSize = 11.sp
            ).tabular,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun NeoBrutalHeroHeader(
    remainingCalories: Int,
    targetCalories: Int,
    loggedCalories: Int,
    burnedCalories: Int,
    proteinConsumed: Float,
    proteinTarget: Float,
    carbsConsumed: Float,
    carbsTarget: Float,
    fatConsumed: Float,
    fatTarget: Float,
    steps: Int,
    stepsTarget: Int,
    isMascotTyping: Boolean,
    isMascotActive: Boolean = true,
    weightText: String,
    onWeightClick: () -> Unit,
    onStepClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { testTag = "dashboard_hero_card" },
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Top Ribbon: Angled Sticker Tag on Left, Steps & Weight on Right
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .graphicsLayer { rotationZ = -1.5f }
                    .neoHardShadow(offset = 3.dp, color = MaterialTheme.colorScheme.outline, cornerRadius = 6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(NeoBrutalAmber)
                    .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "⚡ TARGET DEL GIORNO",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        letterSpacing = 0.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompactStepChip(
                    steps = steps,
                    stepsTarget = stepsTarget,
                    onClick = onStepClick
                )
                CompactWeightChip(
                    weightText = weightText,
                    onClick = onWeightClick
                )
            }
        }

        // 2. High-Impact Asymmetric Calorie Billboard
        val billboardShape = RoundedCornerShape(14.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .neoHardShadow(offset = 6.dp, color = MaterialTheme.colorScheme.outline, cornerRadius = 14.dp)
                .clip(billboardShape)
                .background(NeoBrutalSurface)
                .border(3.dp, MaterialTheme.colorScheme.outline, billboardShape)
                .padding(AppSpacing.Default)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                        ) {
                            Text(
                                text = if (remainingCalories >= 0) "$remainingCalories" else "${-remainingCalories}",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 44.sp,
                                    letterSpacing = (-1.5).sp
                                ).tabular,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "KCAL",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp
                                ),
                                color = if (remainingCalories < 0) NeoBrutalCoral else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(bottom = AppSpacing.Micro)
                            )
                        }

                        // Raw Brutalist Stamp Badge
                        val innerBillboardRadius = concentricCornerRadius(14.dp, AppSpacing.Default, 3.dp)
                        val stampShape = RoundedCornerShape(innerBillboardRadius)
                        Box(
                            modifier = Modifier
                                .clip(stampShape)
                                .background(if (remainingCalories >= 0) NeoBrutalCoral else MaterialTheme.colorScheme.outline)
                                .border(1.5.dp, MaterialTheme.colorScheme.outline, stampShape)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = if (remainingCalories >= 0) "KCAL RIMASTE" else "IN ECCESSO",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.5.sp
                                ),
                                color = Color.White
                            )
                        }
                    }

                    // Mascot framed inside a playful brutalist polaroid/stamp
                    val mascotRadius = concentricCornerRadius(14.dp, AppSpacing.Default, 3.dp)
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .neoHardShadow(offset = 3.dp, color = MaterialTheme.colorScheme.outline, cornerRadius = mascotRadius)
                            .clip(RoundedCornerShape(mascotRadius))
                            .background(NeoBrutalAmber.copy(alpha = 0.35f))
                            .border(2.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(mascotRadius)),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedFoodLabMascot(
                            state = when {
                                remainingCalories < 0 -> MascotState.OverTarget
                                isMascotTyping -> MascotState.Typing
                                else -> MascotState.Idle
                            },
                            isActive = isMascotActive,
                            modifier = Modifier.size(68.dp)
                        )
                    }
                }

                // Chunky Segmented Brutalist Progress Bar
                val progressFraction = (loggedCalories.toFloat() / targetCalories.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                val barShape = RoundedCornerShape(6.dp)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(16.dp)
                            .clip(barShape)
                            .background(NeoBrutalSurfaceContainerHigh)
                            .border(2.dp, MaterialTheme.colorScheme.outline, barShape)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressFraction)
                                .fillMaxHeight()
                                .background(if (remainingCalories < 0) NeoBrutalCoral else NeoBrutalAmber)
                        )
                    }

                    // Bottom Telemetry Chips in a Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                    ) {
                        NeoBrutalStatChip("OBIETTIVO", "$targetCalories", Modifier.weight(1f))
                        NeoBrutalStatChip("ASSUNTE", "$loggedCalories", Modifier.weight(1f))
                        NeoBrutalStatChip("BRUCIATE", "+$burnedCalories", Modifier.weight(1f))
                    }
                }
            }
        }

        // 3. Row of 3 Standalone Brutalist Macro Punch-Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NeoBrutalMacroCard(
                label = "Proteine",
                tag = "PROTEINE",
                consumed = proteinConsumed,
                target = proteinTarget,
                bannerColor = NeoBrutalCoral,
                bannerTextColor = Color.White,
                modifier = Modifier.weight(1f)
            )
            NeoBrutalMacroCard(
                label = "Carboidrati",
                tag = "CARBOIDRATI",
                consumed = carbsConsumed,
                target = carbsTarget,
                bannerColor = NeoBrutalAmber,
                bannerTextColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            NeoBrutalMacroCard(
                label = "Grassi",
                tag = "GRASSI",
                consumed = fatConsumed,
                target = fatTarget,
                bannerColor = NeoBrutalCyan,
                bannerTextColor = Color.White,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun UnifiedHeroHeader(
    remainingCalories: Int,
    targetCalories: Int,
    loggedCalories: Int,
    burnedCalories: Int,
    proteinConsumed: Float,
    proteinTarget: Float,
    carbsConsumed: Float,
    carbsTarget: Float,
    fatConsumed: Float,
    fatTarget: Float,
    steps: Int,
    stepsTarget: Int = 10000,
    isMascotTyping: Boolean = false,
    isMascotActive: Boolean = true,
    weightText: String,
    onWeightClick: () -> Unit,
    onStepClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isNothing = MaterialTheme.isNothingOs
    if (isNothing) {
        NothingHeroHeader(
            remainingCalories = remainingCalories,
            targetCalories = targetCalories,
            loggedCalories = loggedCalories,
            burnedCalories = burnedCalories,
            proteinConsumed = proteinConsumed,
            proteinTarget = proteinTarget,
            carbsConsumed = carbsConsumed,
            carbsTarget = carbsTarget,
            fatConsumed = fatConsumed,
            fatTarget = fatTarget,
            steps = steps,
            stepsTarget = stepsTarget,
            isMascotTyping = isMascotTyping,
            isMascotActive = isMascotActive,
            weightText = weightText,
            onWeightClick = onWeightClick,
            onStepClick = onStepClick,
            modifier = modifier
        )
        return
    }

    val isBento = MaterialTheme.isBentoCraft
    if (isBento) {
        BentoHeroHeader(
            remainingCalories = remainingCalories,
            targetCalories = targetCalories,
            loggedCalories = loggedCalories,
            burnedCalories = burnedCalories,
            proteinConsumed = proteinConsumed,
            proteinTarget = proteinTarget,
            carbsConsumed = carbsConsumed,
            carbsTarget = carbsTarget,
            fatConsumed = fatConsumed,
            fatTarget = fatTarget,
            steps = steps,
            stepsTarget = stepsTarget,
            isMascotTyping = isMascotTyping,
            isMascotActive = isMascotActive,
            weightText = weightText,
            onWeightClick = onWeightClick,
            onStepClick = onStepClick,
            modifier = modifier
        )
        return
    }

    val isNeo = MaterialTheme.isNeoBrutalist
    if (isNeo) {
        NeoBrutalHeroHeader(
            remainingCalories = remainingCalories,
            targetCalories = targetCalories,
            loggedCalories = loggedCalories,
            burnedCalories = burnedCalories,
            proteinConsumed = proteinConsumed,
            proteinTarget = proteinTarget,
            carbsConsumed = carbsConsumed,
            carbsTarget = carbsTarget,
            fatConsumed = fatConsumed,
            fatTarget = fatTarget,
            steps = steps,
            stepsTarget = stepsTarget,
            isMascotTyping = isMascotTyping,
            isMascotActive = isMascotActive,
            weightText = weightText,
            onWeightClick = onWeightClick,
            onStepClick = onStepClick,
            modifier = modifier
        )
        return
    }
    val isOverTarget = remainingCalories < 0
    val displayCalories = if (isOverTarget) -remainingCalories else remainingCalories
    val displayCaloriesText = formatItalianInt(displayCalories)
    val fontScale = LocalDensity.current.fontScale
    val baseCalSp = if (displayCaloriesText.length >= 5) 30f else 38f
    val calFontSizeSp = if (fontScale > 1.25f) {
        (baseCalSp * 1.15f / fontScale).coerceAtLeast(16.5f)
    } else {
        baseCalSp
    }
    val totalBudget = (targetCalories + burnedCalories).coerceAtLeast(1)
    val remainingFraction = (remainingCalories.toFloat() / totalBudget.toFloat()).coerceIn(0f, 1f)
    val stepsGoalReached = stepsTarget > 0 && steps >= stepsTarget
    val stepsProgress = (steps.toFloat() / stepsTarget.coerceAtLeast(1)).coerceIn(0f, 1f)
    val heroCardShape = RoundedCornerShape(26.dp)
    val stepsCardShape = RoundedCornerShape(20.dp)
    val heroBorderColor = if (isOverTarget) MaterialTheme.colorScheme.error.copy(alpha = 0.40f) else FoodLabPalette.Emerald.copy(alpha = 0.24f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { testTag = "dashboard_hero_card" },
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Pixel-faithful 1C-1 Emerald Aura Hero Card (free-floating mascot, zero container!)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(heroCardShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF1E2622),
                            Color(0xFF131717)
                        )
                    )
                )
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            (if (isOverTarget) MaterialTheme.colorScheme.error else FoodLabPalette.Emerald).copy(alpha = 0.18f),
                            Color.Transparent
                        ),
                        center = Offset(780f, 150f),
                        radius = 420f
                    )
                )
                .border(1.dp, heroBorderColor, heroCardShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChronographTickRing(
                        progress = remainingFraction,
                        isOverTarget = isOverTarget,
                        modifier = Modifier.size(78.dp)
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = displayCaloriesText,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = calFontSizeSp.sp,
                                lineHeight = (calFontSizeSp + 2f).sp,
                                letterSpacing = (-1.0).sp
                            ).tabular,
                            color = if (isOverTarget) MaterialTheme.colorScheme.error else Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isOverTarget) "kcal in eccesso" else "kcal rimaste",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp
                            ),
                            color = if (isOverTarget) MaterialTheme.colorScheme.error.copy(alpha = 0.9f) else Color(0xFFC7E8D2),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // FoodLab Mascot floating completely FREE with ZERO container box!
                    AnimatedFoodLabMascot(
                        state = when {
                            isOverTarget -> MascotState.OverTarget
                            isMascotTyping -> MascotState.Typing
                            else -> MascotState.Idle
                        },
                        isActive = isMascotActive,
                        modifier = Modifier.size(92.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color.White.copy(alpha = 0.10f))
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Prese (prominent mini-stat, replacing redundant Obiettivo)
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Text(
                                text = "Prese",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = Color(0xFFB4B8BC),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${formatItalianInt(loggedCalories)} kcal",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                ).tabular,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(FoodLabPalette.Blue.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = FoodLabPalette.Blue,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    // Bruciate (prominent mini-stat)
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(FoodLabPalette.CarbsAmber.copy(alpha = 0.10f))
                            .border(1.dp, FoodLabPalette.CarbsAmber.copy(alpha = 0.24f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Text(
                                text = "Bruciate",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = Color(0xFFE8CFA0),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${formatItalianInt(burnedCalories)} kcal",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                ).tabular,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(FoodLabPalette.CarbsAmber.copy(alpha = 0.20f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = FoodLabPalette.CarbsAmber,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Three 1C-1 Liquid-Glass Macro Capsules
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FoodLabMacroCapsule(
                label = "Proteine",
                valueText = "${proteinConsumed.roundToInt()}g",
                targetText = "di ${proteinTarget.roundToInt()}g",
                progress = proteinConsumed / proteinTarget.coerceAtLeast(1f),
                accentColor = MaterialTheme.macroColors.protein,
                modifier = Modifier.weight(1f)
            )
            FoodLabMacroCapsule(
                label = "Carboidrati",
                valueText = "${carbsConsumed.roundToInt()}g",
                targetText = "di ${carbsTarget.roundToInt()}g",
                progress = carbsConsumed / carbsTarget.coerceAtLeast(1f),
                accentColor = MaterialTheme.macroColors.carbs,
                modifier = Modifier.weight(1f)
            )
            FoodLabMacroCapsule(
                label = "Grassi",
                valueText = "${fatConsumed.roundToInt()}g",
                targetText = "di ${fatTarget.roundToInt()}g",
                progress = fatConsumed / fatTarget.coerceAtLeast(1f),
                accentColor = MaterialTheme.macroColors.fat,
                modifier = Modifier.weight(1f)
            )
        }

        // 3. Slim Tinted Steps Row (1C-1 blue→emerald aura & bar)
        val stepsContainerModifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .applePressEffect(pressedScale = 0.97f, onClick = onStepClick)
            .clip(stepsCardShape)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        FoodLabPalette.Blue.copy(alpha = 0.14f),
                        FoodLabPalette.Emerald.copy(alpha = 0.10f)
                    )
                )
            )
            .border(1.dp, FoodLabPalette.Emerald.copy(alpha = 0.22f), stepsCardShape)
            .padding(horizontal = 16.dp, vertical = 10.dp)

        if (fontScale >= 1.4f) {
            Column(
                modifier = stepsContainerModifier,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.DirectionsWalk,
                            contentDescription = "Passi",
                            tint = FoodLabPalette.Emerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Passi",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${formatItalianInt(steps)} / ${formatItalianInt(stepsTarget)}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 13.sp
                        ).tabular,
                        color = Color(0xFFC7D4E0),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                ) {
                    if (stepsProgress > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(stepsProgress)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(99.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(FoodLabPalette.Blue, FoodLabPalette.Emerald)
                                    )
                                )
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = stepsContainerModifier,
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.DirectionsWalk,
                        contentDescription = "Passi",
                        tint = FoodLabPalette.Emerald,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Passi",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${formatItalianInt(steps)} / ${formatItalianInt(stepsTarget)}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 13.sp
                        ).tabular,
                        color = Color(0xFFC7D4E0),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .width(96.dp)
                        .height(8.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                ) {
                    if (stepsProgress > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(stepsProgress)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(99.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(FoodLabPalette.Blue, FoodLabPalette.Emerald)
                                    )
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChronographTickRing(
    progress: Float,
    isOverTarget: Boolean,
    modifier: Modifier = Modifier
) {
    val motionAllowed = animatorDurationScale() > 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = if (motionAllowed) AppleSprings.DefaultFloat else snap(),
        label = "chronoTickProgress"
    )
    val arcColor = if (isOverTarget) MaterialTheme.colorScheme.error else MaterialTheme.macroColors.calories
    val tickColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
    val pctText = if (isOverTarget) "!" else "${(progress.coerceIn(0f, 1f) * 100f).roundToInt()}%"

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val strokePx = 6.dp.toPx()
                    val tickInnerPad = strokePx / 2f
                    val radius = (minOf(size.width, size.height) / 2f) - strokePx / 2f
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val tickOuter = radius + tickInnerPad * 0.6f
                    val tickInner = radius - tickInnerPad * 0.65f
                    val arcStroke = Stroke(width = strokePx, cap = StrokeCap.Round)
                    val topLeft = Offset(cx - radius, cy - radius)
                    val arcSize = Size(radius * 2f, radius * 2f)
                    val tickCount = 36

                    onDrawBehind {
                        for (i in 0 until tickCount) {
                            val angleRad = Math.toRadians((i * (360.0 / tickCount)) - 90.0)
                            val cosA = kotlin.math.cos(angleRad).toFloat()
                            val sinA = kotlin.math.sin(angleRad).toFloat()
                            drawLine(
                                color = tickColor,
                                start = Offset(cx + tickInner * cosA, cy + tickInner * sinA),
                                end = Offset(cx + tickOuter * cosA, cy + tickOuter * sinA),
                                strokeWidth = 1.6.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                        if (animatedProgress > 0.005f) {
                            drawArc(
                                brush = if (isOverTarget) {
                                    Brush.linearGradient(listOf(arcColor, arcColor))
                                } else {
                                    Brush.linearGradient(listOf(Color.White, Color.White, Color(0xFF7EE2A0)))
                                },
                                startAngle = -90f,
                                sweepAngle = 360f * animatedProgress,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = arcStroke
                            )
                        }
                    }
                }
        )
        Text(
            text = pctText,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            ).tabular,
            color = if (isOverTarget) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun MacroCapsuleTile(
    label: String,
    consumed: Int,
    target: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val capsuleShape = RoundedCornerShape(18.dp)
    val baseSurface = MaterialTheme.colorScheme.surfaceContainerLow
    val tintedSurface = remember(accentColor, baseSurface) {
        accentColor.copy(alpha = 0.09f).compositeOver(baseSurface)
    }
    val progress = (consumed.toFloat() / target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = modifier
            .clip(capsuleShape)
            .background(tintedSurface)
            .border(1.dp, accentColor.copy(alpha = 0.28f), capsuleShape)
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = "${consumed}g",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    lineHeight = 21.sp
                ).tabular,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = "${consumed}g / ${target}g",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    lineHeight = 13.sp
                ).tabular,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
        SmoothProgressRail(
            progress = progress,
            color = accentColor,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
        )
    }
}

private data class MealCategoryInfo(
    val typeKey: String,
    val title: String,
    val icon: ImageVector,
    val accentColor: Color
)

private val DEFAULT_MEAL_CATEGORIES = listOf(
    MealCategoryInfo(MealTypes.BREAKFAST, "Colazione", Icons.Default.EggAlt, Color(0xFF22C55E)),
    MealCategoryInfo(MealTypes.LUNCH, "Pranzo", Icons.Default.LunchDining, Color(0xFF3B82F6)),
    MealCategoryInfo(MealTypes.DINNER, "Cena", Icons.Default.DinnerDining, Color(0xFFA855F7)),
    MealCategoryInfo(MealTypes.SNACK, "Snack", Icons.Default.Icecream, Color(0xFFF59E0B))
)

private data class BentoMealTheme(
    val mealBg: Color,
    val itemTextColor: Color,
    val itemSecondaryColor: Color,
    val dividerColor: Color,
    val macroContentColor: Color,
    val macroContainerColor: Color?,
    val macroBorderColor: Color?,
    val emptyTextColor: Color,
    val emptyIconColor: Color,
    val addBtnBg: Color,
    val addBtnTint: Color,
    val headerIconBg: Color,
    val headerIconTint: Color,
    val badge: @Composable () -> Unit
)

@Composable
private fun NothingMealsCard(
    mealsByType: Map<String, List<MealEntry>>,
    favoriteFoods: List<FoodItem> = emptyList(),
    onAddMealClick: (String) -> Unit,
    onMealClick: (MealEntry) -> Unit,
    onQuickLog: ((FoodItem) -> Unit)? = null,
    onDeleteMeal: ((MealEntry) -> Unit)? = null,
    modifier: Modifier = Modifier,
    dragDropState: MealDragDropState? = null,
    boundsOwner: Any? = null
) {
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
    ) {
        // Section Header: PASTI DI OGGI + Red signal LED
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.Micro),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(NothingRed)
                )
                Text(
                    text = "PASTI DI OGGI",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    ),
                    color = NothingTextDisplay,
                    modifier = Modifier.semantics { heading() }
                )
            }
            Text(
                text = "PASTI",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    fontSize = 11.sp,
                    letterSpacing = 0.8.sp
                ),
                color = NothingTextSecondary
            )
        }

        // Quick Favorites in Nothing OS pill style
        if (favoriteFoods.isNotEmpty() && onQuickLog != null) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(favoriteFoods, key = { it.id }, contentType = { "nothing_favorite_food" }) { food ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(NothingSurfaceRaised)
                            .border(1.dp, NothingBorderVisible, RoundedCornerShape(999.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onQuickLog(food)
                            }
                            .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(NothingRed)
                        )
                        Text(
                            text = food.name.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = NothingTextDisplay
                        )
                        val cals = food.caloriesPer100g * (if (food.defaultServingSize > 0) food.defaultServingSize else 100) / 100
                        Text(
                            text = "${cals}K",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                fontSize = 11.sp
                            ).tabular,
                            color = NothingTextSecondary
                        )
                    }
                }
            }
        }

        // 4 Hardware Audio Channels
        DEFAULT_MEAL_CATEGORIES.forEach { (typeKey, title, icon, _) ->
            val meals = mealsByType[typeKey] ?: emptyList()
            val totalCals = meals.sumOf { it.calories }
            val mealIndexCode = when (typeKey) {
                MealTypes.BREAKFAST -> "01 // "
                MealTypes.LUNCH -> "02 // "
                MealTypes.DINNER -> "03 // "
                else -> "04 // "
            }

            if (dragDropState != null) {
                DisposableEffect(typeKey, boundsOwner) {
                    onDispose {
                        dragDropState.unregisterMealBounds(typeKey, boundsOwner)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NothingSurface)
                    .border(1.dp, NothingBorderVisible, RoundedCornerShape(14.dp))
                    .nothingDotGridBackground(dotColor = NothingBorderVisible.copy(alpha = 0.18f))
                    .onPlaced { coords ->
                        dragDropState?.registerMealBounds(typeKey, coords.boundsInRoot(), boundsOwner)
                    }
                    .padding(AppSpacing.Default)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    // Channel Strip Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = mealIndexCode,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (meals.isNotEmpty()) NothingRed else NothingTextSecondary
                            )
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(NothingSurfaceRaised)
                                    .border(1.dp, NothingBorderVisible, RoundedCornerShape(99.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = title,
                                    tint = if (meals.isNotEmpty()) NothingTextDisplay else NothingTextSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                    fontSize = 14.sp
                                ),
                                color = NothingTextDisplay
                            )
                            if (meals.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(NothingRed)
                                )
                                Text(
                                    text = "(${meals.size})",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                        fontSize = 11.sp
                                    ).tabular,
                                    color = NothingTextSecondary
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                        ) {
                            Text(
                                text = if (meals.isNotEmpty()) "$totalCals KCAL" else "0 KCAL",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                    fontSize = 12.sp
                                ).tabular,
                                color = if (meals.isNotEmpty()) NothingTextDisplay else NothingTextSecondary
                            )

                            NothingPillButton(
                                text = "+ AGGIUNGI",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onAddMealClick(typeKey)
                                },
                                isPrimary = true
                            )
                        }
                    }

                    // Mini 14-Segment LED VU-Meter
                    if (meals.isNotEmpty()) {
                        NothingSegmentedProgressBar(
                            progress = (totalCals / 700f).coerceIn(0f, 1f),
                            segments = 14,
                            segmentHeight = 4.dp,
                            segmentGap = 2.dp,
                            activeColor = NothingTextDisplay,
                            emptyColor = NothingBorder,
                            overflowColor = NothingRed
                        )
                    }

                    // Content: Meal items or technical wireframe empty slot
                    if (meals.isNotEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                        ) {
                            meals.forEach { meal ->
                                key(meal.id) {
                                    Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(NothingSurfaceRaised)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onMealClick(meal)
                                        }
                                        .padding(horizontal = AppSpacing.Tight, vertical = AppSpacing.Tight),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .clip(CircleShape)
                                                    .background(NothingRed)
                                            )
                                            Text(
                                                text = meal.foodName,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp
                                                ),
                                                color = NothingTextDisplay,
                                                maxLines = 1,
                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                        }
                                        Text(
                                            text = "P: ${meal.protein.roundToInt()}g  C: ${meal.carbs.roundToInt()}g  F: ${meal.fat.roundToInt()}g",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                                fontSize = 11.sp
                                            ).tabular,
                                            color = NothingTextSecondary
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                                    ) {
                                        Text(
                                            text = "${meal.quantityGrams}g · ${meal.calories} kcal",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            ).tabular,
                                            color = NothingTextDisplay
                                        )
                                        if (onDeleteMeal != null) {
                                            IconButton(
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    onDeleteMeal(meal)
                                                },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Rimuovi",
                                                    tint = NothingTextSecondary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                }
                            }
                        }
                    } else {
                        // Technical wireframe empty slot
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, NothingBorder, RoundedCornerShape(8.dp))
                                .padding(vertical = AppSpacing.Tight),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "-- NESSUN ALIMENTO REGISTRATO --",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.5.sp
                                ),
                                color = NothingTextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UnifiedMealsCard(
    mealsByType: Map<String, List<MealEntry>>,
    favoriteFoods: List<FoodItem> = emptyList(),
    onAddMealClick: (String) -> Unit,
    onMealClick: (MealEntry) -> Unit,
    onQuickLog: ((FoodItem) -> Unit)? = null,
    onDeleteMeal: ((MealEntry) -> Unit)? = null,
    modifier: Modifier = Modifier,
    dragDropState: MealDragDropState? = null,
    boundsOwner: Any? = null
) {
    val haptic = LocalHapticFeedback.current
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val isNothing = MaterialTheme.isNothingOs

    if (isNothing) {
        NothingMealsCard(
            mealsByType = mealsByType,
            favoriteFoods = favoriteFoods,
            onAddMealClick = onAddMealClick,
            onMealClick = onMealClick,
            onQuickLog = onQuickLog,
            onDeleteMeal = onDeleteMeal,
            modifier = modifier,
            dragDropState = dragDropState,
            boundsOwner = boundsOwner
        )
        return
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.Micro),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
            ) {
                if (isNothing) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(NothingRed)
                    )
                }
                Text(
                    "Pasti di oggi",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = if (isNothing) 1.2.sp else (-0.2).sp,
                        fontFamily = if (isNothing) androidx.compose.ui.text.font.FontFamily.Monospace else null
                    ),
                    color = if (isNothing) NothingTextDisplay else if (isBento) BentoCocoa else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() }
                )
            }
        }

        if (favoriteFoods.isNotEmpty() && onQuickLog != null) {
            QuickFavoritesRow(
                favoriteFoods = favoriteFoods,
                onQuickLog = onQuickLog
            )
        }

        val motionAllowed = animatorDurationScale() > 0f
        DEFAULT_MEAL_CATEGORIES.forEach { (typeKey, title, icon, accentColor) ->
            val meals = mealsByType[typeKey] ?: emptyList()
            val totalCals = meals.sumOf { it.calories }
            val isHoveredTarget by remember(dragDropState, typeKey) {
                derivedStateOf {
                    dragDropState?.hoveredMealType == typeKey && dragDropState.sourceMealType != typeKey
                }
            }

            val bentoStyle = if (isBento) {
                when (typeKey) {
                    MealTypes.BREAKFAST -> BentoMealTheme(
                        mealBg = BentoSurface,
                        itemTextColor = BentoCocoa,
                        itemSecondaryColor = BentoCocoa.copy(alpha = 0.70f),
                        dividerColor = BentoBorder.copy(alpha = 0.12f),
                        macroContentColor = BentoCocoa,
                        macroContainerColor = null,
                        macroBorderColor = null,
                        emptyTextColor = BentoCocoa.copy(alpha = 0.75f),
                        emptyIconColor = BentoBerryPink,
                        addBtnBg = BentoBerryPink,
                        addBtnTint = Color.White,
                        headerIconBg = BentoSurfaceContainerHigh,
                        headerIconTint = BentoCocoa,
                        badge = { BentoStickerBadge("Small Batch", icon = Icons.Default.Cookie, backgroundColor = BentoSurfaceContainerHigh, textColor = BentoCocoa) }
                    )
                    MealTypes.LUNCH -> BentoMealTheme(
                        mealBg = BentoCocoa,
                        itemTextColor = Color.White,
                        itemSecondaryColor = BentoSurfaceContainer.copy(alpha = 0.85f),
                        dividerColor = Color.White.copy(alpha = 0.15f),
                        macroContentColor = Color.White,
                        macroContainerColor = Color.White.copy(alpha = 0.16f),
                        macroBorderColor = Color.White.copy(alpha = 0.25f),
                        emptyTextColor = Color.White.copy(alpha = 0.85f),
                        emptyIconColor = BentoBerryPink,
                        addBtnBg = BentoBerryPink,
                        addBtnTint = Color.White,
                        headerIconBg = BentoCocoa,
                        headerIconTint = Color.White,
                        badge = { BentoStickerBadge("100% Real", icon = Icons.Default.EggAlt, backgroundColor = BentoBerryPink, textColor = Color.White) }
                    )
                    MealTypes.DINNER -> BentoMealTheme(
                        mealBg = BentoBerryPink,
                        itemTextColor = Color.White,
                        itemSecondaryColor = BentoTintBlush.copy(alpha = 0.88f),
                        dividerColor = Color.White.copy(alpha = 0.20f),
                        macroContentColor = Color.White,
                        macroContainerColor = Color.White.copy(alpha = 0.18f),
                        macroBorderColor = Color.White.copy(alpha = 0.30f),
                        emptyTextColor = Color.White.copy(alpha = 0.90f),
                        emptyIconColor = Color.White,
                        addBtnBg = BentoCocoa,
                        addBtnTint = Color.White,
                        headerIconBg = BentoBerryPink,
                        headerIconTint = Color.White,
                        badge = { BentoStickerBadge("Heart-Made", icon = Icons.Default.Favorite, backgroundColor = BentoCocoa, textColor = Color.White) }
                    )
                    else -> BentoMealTheme(
                        mealBg = BentoCocoa,
                        itemTextColor = Color.White,
                        itemSecondaryColor = BentoSurfaceContainer.copy(alpha = 0.85f),
                        dividerColor = Color.White.copy(alpha = 0.15f),
                        macroContentColor = Color.White,
                        macroContainerColor = Color.White.copy(alpha = 0.16f),
                        macroBorderColor = Color.White.copy(alpha = 0.25f),
                        emptyTextColor = Color.White.copy(alpha = 0.85f),
                        emptyIconColor = BentoBerryPink,
                        addBtnBg = BentoBerryPink,
                        addBtnTint = Color.White,
                        headerIconBg = BentoCocoa,
                        headerIconTint = Color.White,
                        badge = { BentoStickerBadge("Handcrafted", icon = Icons.Default.Icecream, backgroundColor = BentoBerryPink, textColor = Color.White) }
                    )
                }
            } else null

            val hoverScaleState = animateFloatAsState(
                targetValue = if (isHoveredTarget && motionAllowed) 1.02f else 1f,
                animationSpec = if (motionAllowed) AppleSprings.SnappyFloat else snap(),
                label = "targetMealHoverScale"
            )

            if (dragDropState != null) {
                DisposableEffect(typeKey, boundsOwner) {
                    onDispose {
                        dragDropState.unregisterMealBounds(typeKey, boundsOwner)
                    }
                }
            }

            val mealCardShape = RoundedCornerShape(22.dp)
            val mealAccent = when (typeKey) {
                MealTypes.BREAKFAST -> FoodLabPalette.CarbsAmber
                MealTypes.LUNCH -> FoodLabPalette.Blue
                MealTypes.DINNER -> FoodLabPalette.Purple
                else -> FoodLabPalette.Emerald
            }
            val mealBgBrush = if (meals.isNotEmpty()) {
                Brush.horizontalGradient(
                    listOf(
                        mealAccent.copy(alpha = 0.14f).compositeOver(Color(0xFF181A1C)),
                        Color(0xFF181A1C)
                    )
                )
            } else {
                Brush.horizontalGradient(listOf(Color(0xFF181A1C), Color(0xFF181A1C)))
            }
            val effectiveBorderColor = when {
                isHoveredTarget -> mealAccent
                meals.isNotEmpty() -> mealAccent.copy(alpha = 0.28f)
                else -> Color.White.copy(alpha = 0.08f)
            }
            val mealSubtitle = if (meals.isNotEmpty()) {
                meals.joinToString(" · ") { it.foodName }
            } else {
                "Aggiungi pasto"
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val s = hoverScaleState.value
                        scaleX = s
                        scaleY = s
                    }
                    .onPlaced { coordinates ->
                        dragDropState?.registerMealBounds(typeKey, coordinates.boundsInRoot(), boundsOwner)
                    }
                    .clip(mealCardShape)
                    .background(mealBgBrush)
                    .border(1.dp, effectiveBorderColor, mealCardShape)
            ) {
                // Single unified 1C-1 Meal Card Header Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .applePressEffect(pressedScale = 0.98f) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onAddMealClick(typeKey)
                        }
                        .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(mealAccent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = mealAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            ),
                            color = Color.White,
                            maxLines = 1
                        )
                        Text(
                            text = mealSubtitle,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = Color(0xFFB4B8BC),
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }
                    if (meals.isNotEmpty()) {
                        Text(
                            text = "$totalCals",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            ).tabular,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                    FoodLabCircleAddButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onAddMealClick(typeKey)
                        },
                        accentColor = mealAccent,
                        filled = meals.isNotEmpty(),
                        contentDescription = "Aggiungi a $title"
                    )
                }

                if (meals.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .height(1.dp)
                            .background(Color.White.copy(alpha = 0.07f))
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        meals.forEachIndexed { index, meal ->
                            key(meal.id) {
                                var isDeleted by remember(meal.id) { mutableStateOf(false) }
                                AnimatedVisibility(
                                    visible = !isDeleted,
                                    enter = if (motionAllowed) {
                                        fadeIn(tween(180, easing = MealEaseOut)) + scaleIn(
                                            initialScale = 0.95f,
                                            transformOrigin = TransformOrigin(0.5f, 0.5f),
                                            animationSpec = AppleSprings.SnappyFloat
                                        )
                                    } else {
                                        EnterTransition.None
                                    },
                                    exit = if (motionAllowed) {
                                        fadeOut(tween(120, easing = MealEaseOut)) + scaleOut(
                                            targetScale = 0.95f,
                                            transformOrigin = TransformOrigin(0.5f, 0.5f),
                                            animationSpec = AppleSprings.SnappyFloat
                                        )
                                    } else {
                                        ExitTransition.None
                                    }
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        MealItemRow(
                                            meal = meal,
                                            accentColor = mealAccent,
                                            onClick = { onMealClick(meal) },
                                            onDelete = {
                                                isDeleted = true
                                                onDeleteMeal?.invoke(meal)
                                            },
                                            dragDropState = dragDropState,
                                            boundsOwner = boundsOwner,
                                            textColor = Color.White,
                                            secondaryTextColor = Color(0xFFB4B8BC),
                                            rowBackgroundColor = FoodLabPalette.CardDark
                                        )
                                        if (index < meals.lastIndex) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp)
                                                    .height(1.dp)
                                                    .background(Color.White.copy(alpha = 0.05f))
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}



internal fun buildAlignedStreakCalendarCells(todayStr: String): List<String?> {
    val last28Days = (27 downTo 0).map { daysAgo ->
        SessionManager.getPreviousDay(todayStr, daysAgo)
    }
    val leadingEmptyCount = try {
        java.time.LocalDate.parse(last28Days.first()).dayOfWeek.value - 1
    } catch (_: Exception) {
        0
    }
    val trailingEmptyCount = (7 - (leadingEmptyCount + last28Days.size) % 7) % 7
    return List(leadingEmptyCount) { null } + last28Days + List(trailingEmptyCount) { null }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MonthlyStreakDialog(
    allMeals: List<MealEntry>,
    streakCount: Int,
    allTargets: List<DailyTarget> = emptyList(),
    defaultTarget: Int = 2000,
    onDateSelected: ((String) -> Unit)? = null,
    onDeleteDate: ((String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val soundManager = LocalSoundManager.current
    val haptic = LocalHapticFeedback.current
    val todayStr = remember { SessionManager.formatDate(java.util.Date()) }
    var selectedDate by rememberSaveable { mutableStateOf(todayStr) }
    var showConfirmClearDialog by rememberSaveable { mutableStateOf(false) }

    val isNothing = MaterialTheme.isNothingOs
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val inTargetColor = MaterialTheme.macroColors.protein
    val nearTargetColor = MaterialTheme.macroColors.carbs
    val overTargetColor = MaterialTheme.colorScheme.error

    val dialogOuterRadius = when {
        isNothing -> 16.dp
        isNeo -> 14.dp
        isBento -> 26.dp
        else -> 24.dp
    }
    val dialogBorderWidth = when {
        isNothing -> 1.dp
        isNeo -> 2.dp
        isBento -> 1.8.dp
        else -> 1.dp
    }
    val dialogShape = RoundedCornerShape(dialogOuterRadius)
    val dialogBorder = when {
        isNothing -> BorderStroke(dialogBorderWidth, NothingBorderVisible)
        isNeo -> BorderStroke(dialogBorderWidth, MaterialTheme.colorScheme.outline)
        isBento -> BorderStroke(dialogBorderWidth, BentoBorder)
        else -> BorderStroke(dialogBorderWidth, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    }
    val dialogBg = when {
        isNothing -> NothingSurface
        isNeo -> NeoBrutalSurface
        isBento -> BentoSurface
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val innerSectionRadius = concentricCornerRadius(dialogOuterRadius, AppSpacing.Default, dialogBorderWidth)
    val innerIconRadius = concentricCornerRadius(innerSectionRadius, AppSpacing.Default)

    val formattedDateLabel = remember(selectedDate) {
        try {
            val d = SessionManager.parseDateString(selectedDate)
            val sdf = ItalianStreakDateFormatter.get()!!
            sdf.format(d).replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ITALIAN) else it.toString() }
        } catch (_: Exception) {
            selectedDate
        }
    }

    // Last 28 days aligned to LUN..DOM columns
    val calendarCells = remember(todayStr) {
        buildAlignedStreakCalendarCells(todayStr)
    }
    val mealsByDate = remember(allMeals) {
        allMeals.groupBy { it.dateString }
    }
    val cellStatsByDate = remember(mealsByDate, allTargets, defaultTarget, calendarCells) {
        calendarCells.filterNotNull().associateWith { date ->
            val totalCals = mealsByDate[date]?.sumOf { it.calories } ?: 0
            val dayTarget = resolveCalendarDayTarget(date, allTargets, defaultTarget)
            totalCals to dayTarget
        }
    }
    val cellDescriptionsByDate = remember(cellStatsByDate) {
        val sdf = ItalianStreakDateFormatter.get()!!
        cellStatsByDate.mapValues { (date, stats) ->
            val (totalCals, dayTarget) = stats
            val dateLabel = try {
                sdf.format(SessionManager.parseDateString(date))
            } catch (_: Exception) {
                date
            }
            val status = when {
                totalCals <= 0 -> "nessun pasto registrato"
                totalCals <= dayTarget -> "${formatItalianInt(totalCals)} kcal, in target"
                totalCals <= dayTarget + 200 -> "${formatItalianInt(totalCals)} kcal, poco oltre"
                else -> "${formatItalianInt(totalCals)} kcal, oltre target"
            }
            "$dateLabel: $status"
        }
    }

    CurtainModalOverlay(
        onDismissRequest = onDismiss,
        fromBottom = true,
        contentAlignment = Alignment.Center
    ) { dismissWithAnimation ->
        BackHandler(enabled = showConfirmClearDialog) {
            showConfirmClearDialog = false
        }
        if (showConfirmClearDialog) {
            val confirmShape = RoundedCornerShape(
                if (isNeo) NeoBrutalCornerRadiusCard else AppleCornerRadiusCard
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(confirmShape)
                    .background(FoodLabPalette.CardElevated)
                    .border(1.dp, FoodLabPalette.BorderSoft, confirmShape)
                    .verticalScroll(rememberScrollState())
                    .padding(AppSpacing.Medium),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
            ) {
                Text(
                    text = "Svuotare giornata?",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = "Vuoi davvero eliminare tutti i pasti registrati per $formattedDateLabel? Il giorno tornerà non registrato (0 kcal).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight, Alignment.End),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    TextButton(
                        onClick = { showConfirmClearDialog = false },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Annulla")
                    }
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            soundManager.playSound("click")
                            showConfirmClearDialog = false
                            onDeleteDate?.invoke(selectedDate)
                        },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Text("Elimina", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(dialogBorder.width, dialogBorder.brush, dialogShape),
            shape = dialogShape,
            colors = CardDefaults.cardColors(containerColor = FoodLabPalette.CardElevated, contentColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(AppSpacing.Default),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
            ) {
                // 1. Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                    ) {
                        Text(
                            "Calendario Streak",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.semantics { heading() }
                        )
                    }
                    IconButton(
                        onClick = dismissWithAnimation,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Chiudi", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                // 2. Flame Streak Hero Banner
                val bannerShape = RoundedCornerShape(innerSectionRadius)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(bannerShape)
                        .background(nearTargetColor.copy(alpha = 0.12f))
                        .border(1.dp, nearTargetColor.copy(alpha = 0.35f), bannerShape)
                        .padding(AppSpacing.Default)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(innerIconRadius))
                                .background(nearTargetColor.copy(alpha = 0.20f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = nearTargetColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                "Streak: $streakCount ${if (streakCount == 1) "Giorno" else "Giorni"} Consecutivi!",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold).tabular,
                                color = nearTargetColor
                            )
                            Text(
                                "Tocca un giorno sul calendario per visualizzare il resoconto completo.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // 3. Calendar Grid
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Weekday headers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("LUN", "MAR", "MER", "GIO", "VEN", "SAB", "DOM").forEach { dayHeader ->
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    dayHeader,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Weeks x 7 Days Grid aligned to LUN..DOM
                    calendarCells.chunked(7).forEach { rowDates ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            rowDates.forEach { date ->
                                if (date == null) {
                                    Spacer(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                    )
                                } else {
                                    val (totalCals, dayTarget) = cellStatsByDate[date] ?: (0 to defaultTarget)
                                    val isLogged = totalCals > 0
                                    val isSelected = date == selectedDate
                                    val dayNumber = date.takeLast(2).toIntOrNull()?.toString() ?: date.takeLast(2)

                                    val (cellTextColor, cellBgColor, cellBorderColor) = when {
                                        !isLogged -> Triple(
                                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.35f),
                                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                                        )
                                        totalCals <= dayTarget -> Triple(
                                            inTargetColor,
                                            inTargetColor.copy(alpha = 0.20f),
                                            inTargetColor.copy(alpha = 0.80f)
                                        )
                                        totalCals <= dayTarget + 200 -> Triple(
                                            nearTargetColor,
                                            nearTargetColor.copy(alpha = 0.20f),
                                            nearTargetColor.copy(alpha = 0.80f)
                                        )
                                        else -> Triple(
                                            overTargetColor,
                                            overTargetColor.copy(alpha = 0.20f),
                                            overTargetColor.copy(alpha = 0.80f)
                                        )
                                    }

                                    val cellDesc = cellDescriptionsByDate[date] ?: date
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(cellBgColor)
                                            .border(
                                                width = if (isSelected) 2.dp else 1.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else cellBorderColor,
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .semantics { contentDescription = cellDesc }
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                soundManager.playSound("click")
                                                selectedDate = date
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = dayNumber,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = if (isSelected || isLogged) FontWeight.Bold else FontWeight.Medium
                                                ).tabular,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else cellTextColor
                                            )
                                            if (isLogged) {
                                                Box(
                                                    modifier = Modifier
                                                        .padding(top = 2.dp)
                                                        .size(4.dp)
                                                        .clip(RoundedCornerShape(2.dp))
                                                        .background(if (isSelected) MaterialTheme.colorScheme.primary else cellTextColor)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Color Legend
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LegendItem(color = inTargetColor, label = "In target")
                    LegendItem(color = nearTargetColor, label = "Poco oltre")
                    LegendItem(color = overTargetColor, label = "Tanto oltre")
                    LegendItem(color = MaterialTheme.colorScheme.outlineVariant, label = "Vuoto")
                }

                // 5. Selected Day Detailed Summary Card
                val selMeals = mealsByDate[selectedDate] ?: emptyList()
                val selCalories = selMeals.sumOf { it.calories }
                val selProtein = selMeals.fold(0f) { acc, m -> acc + m.protein }
                val selCarbs = selMeals.fold(0f) { acc, m -> acc + m.carbs }
                val selFat = selMeals.fold(0f) { acc, m -> acc + m.fat }
                val selTarget = resolveCalendarDayTarget(selectedDate, allTargets, defaultTarget)
                val selIsLogged = selCalories > 0

                val summaryCardShape = RoundedCornerShape(innerSectionRadius)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                            summaryCardShape
                        ),
                    shape = summaryCardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(
                        modifier = Modifier.padding(AppSpacing.Default),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = AppSpacing.Tight)
                            ) {
                                Text(
                                    formattedDateLabel,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    if (selectedDate == todayStr) "Oggi" else "Storico giornaliero",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // Status Chip
                            val (badgeText, badgeColor, badgeBg) = when {
                                !selIsLogged -> Triple(
                                    "NON REGISTRATO",
                                    MaterialTheme.colorScheme.onSurfaceVariant,
                                    MaterialTheme.colorScheme.surfaceContainerHighest
                                )
                                selCalories <= selTarget -> Triple(
                                    "IN TARGET",
                                    inTargetColor,
                                    inTargetColor.copy(alpha = 0.15f)
                                )
                                selCalories <= selTarget + 200 -> Triple(
                                    "+${selCalories - selTarget} KCAL",
                                    nearTargetColor,
                                    nearTargetColor.copy(alpha = 0.15f)
                                )
                                else -> Triple(
                                    "+${selCalories - selTarget} KCAL OVER",
                                    overTargetColor,
                                    overTargetColor.copy(alpha = 0.15f)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(badgeBg)
                                    .border(1.dp, badgeColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = AppSpacing.Tight, vertical = AppSpacing.Micro)
                            ) {
                                Text(
                                    badgeText,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold).tabular,
                                    color = badgeColor
                                )
                            }
                        }

                        if (selIsLogged) {
                            // Calorie Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Calorie Consumate:",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "$selCalories / $selTarget kcal",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold).tabular,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            // Macro Pills
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                            ) {
                                MiniNutrientChip("Carboidrati", "${selCarbs.roundToInt()}g", MaterialTheme.macroColors.carbs, Modifier.weight(1f))
                                MiniNutrientChip("Proteine", "${selProtein.roundToInt()}g", MaterialTheme.macroColors.protein, Modifier.weight(1f))
                                MiniNutrientChip("Grassi", "${selFat.roundToInt()}g", MaterialTheme.macroColors.fat, Modifier.weight(1f))
                            }

                            // Grouped Meals Breakdown
                            val mealsByType = selMeals.groupBy { MealTypes.canonicalize(it.mealType) }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    "Pasti Registrati (${selMeals.size}):",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                mealsByType.forEach { (type, typeMeals) ->
                                    val cals = typeMeals.sumOf { it.calories }
                                    val names = typeMeals.joinToString(", ") { it.foodName }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(
                                            "• ${MealTypes.displayName(type).uppercase(Locale.ITALIAN)}: $names",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 2
                                        )
                                        Spacer(modifier = Modifier.width(AppSpacing.Tight))
                                        Text(
                                            "$cals kcal",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold).tabular,
                                            color = mealAccentColor(type)
                                        )
                                    }
                                }
                            }
                        } else {
                            Text(
                                "Nessun pasto inserito in questo giorno.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (onDeleteDate != null && selIsLogged) {
                            OutlinedButton(
                                onClick = { showConfirmClearDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "SVUOTA GIORNATA",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }

                        if (onDateSelected != null && selectedDate != todayStr) {
                            Button(
                                onClick = { onDateSelected(selectedDate) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            ) {
                                Text("VAI A QUESTO GIORNO", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }

                // 6. Action Button
                Button(
                    onClick = dismissWithAnimation,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(innerSectionRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Text("CHIUDI", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

fun mealAccentColor(mealType: String): Color = when (com.example.util.MealTypes.canonicalize(mealType)) {
    com.example.util.MealTypes.BREAKFAST -> Color(0xFF22C55E)
    com.example.util.MealTypes.LUNCH -> Color(0xFF3B82F6)
    com.example.util.MealTypes.SNACK -> Color(0xFFF59E0B)
    com.example.util.MealTypes.DINNER -> Color(0xFFA855F7)
    else -> Color(0xFF22C55E)
}

fun mealIcon(mealType: String): ImageVector = when (com.example.util.MealTypes.canonicalize(mealType)) {
    com.example.util.MealTypes.BREAKFAST -> Icons.Default.EggAlt
    com.example.util.MealTypes.LUNCH -> Icons.Default.LunchDining
    com.example.util.MealTypes.SNACK -> Icons.Default.Icecream
    com.example.util.MealTypes.DINNER -> Icons.Default.DinnerDining
    else -> Icons.Default.Restaurant
}

@Composable
fun MacroPreviewCard(
    calories: Int,
    protein: Float,
    carbs: Float,
    fat: Float,
    accent: Color,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val cardShape = if (isNeo) RoundedCornerShape(12.dp) else RoundedCornerShape(22.dp)
    val cardBorder = if (isNeo) BorderStroke(2.dp, MaterialTheme.colorScheme.outline) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    val cardBg = if (isNeo) NeoBrutalSurface else MaterialTheme.colorScheme.surfaceContainer

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isNeo) Modifier.neoHardShadow(offset = 4.dp, color = MaterialTheme.colorScheme.outline, cornerRadius = 12.dp)
                else Modifier
            )
            .clip(cardShape)
            .background(cardBg)
            .border(cardBorder.width, cardBorder.brush, cardShape)
            .padding(AppSpacing.Default),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
            Column {
                Text("MACRONUTRIENTI", style = MaterialTheme.typography.titleSmall.copy(fontWeight = if (isNeo) FontWeight.Black else FontWeight.Bold, letterSpacing = 0.3.sp), color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("$calories kcal", style = MaterialTheme.typography.titleSmall.copy(fontWeight = if (isNeo) FontWeight.Black else FontWeight.Bold).tabular, color = accent)
        }
        MacroDistributionBar(carbs = carbs, protein = protein, fat = fat)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NutrientPill("Carboidrati", carbs, MaterialTheme.macroColors.carbs, Modifier.weight(1f))
            NutrientPill("Proteine", protein, MaterialTheme.macroColors.protein, Modifier.weight(1f))
            NutrientPill("Grassi", fat, MaterialTheme.macroColors.fat, Modifier.weight(1f))
        }
    }
}

@Composable
fun MacroDistributionBar(
    carbs: Float,
    protein: Float,
    fat: Float,
    modifier: Modifier = Modifier
) {
    val motionAllowed = animatorDurationScale() > 0f
    val animSpec = if (motionAllowed) AppleSprings.DefaultFloat else snap()
    val animCarbsState = androidx.compose.animation.core.animateFloatAsState(
        targetValue = carbs.coerceAtLeast(0f),
        animationSpec = animSpec,
        label = "animCarbs"
    )
    val animProteinState = androidx.compose.animation.core.animateFloatAsState(
        targetValue = protein.coerceAtLeast(0f),
        animationSpec = animSpec,
        label = "animProtein"
    )
    val animFatState = androidx.compose.animation.core.animateFloatAsState(
        targetValue = fat.coerceAtLeast(0f),
        animationSpec = animSpec,
        label = "animFat"
    )
    val trackBg = MaterialTheme.colorScheme.surfaceContainerHighest
    val emptyBg = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    val carbsColor = MaterialTheme.macroColors.carbs
    val proteinColor = MaterialTheme.macroColors.protein
    val fatColor = MaterialTheme.macroColors.fat

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(99.dp))
            .background(trackBg)
    ) {
        val c = animCarbsState.value
        val p = animProteinState.value
        val f = animFatState.value
        val total = (c + p + f).coerceAtLeast(0f)
        if (total <= 0f) {
            drawRect(color = emptyBg)
        } else {
            val width = size.width
            val height = size.height
            val carbsW = (c / total) * width
            val proteinW = (p / total) * width
            val fatW = (width - carbsW - proteinW).coerceAtLeast(0f)
            if (carbsW > 0f) {
                drawRect(
                    color = carbsColor,
                    topLeft = Offset.Zero,
                    size = Size(carbsW, height)
                )
            }
            if (proteinW > 0f) {
                drawRect(
                    color = proteinColor,
                    topLeft = Offset(carbsW, 0f),
                    size = Size(proteinW, height)
                )
            }
            if (fatW > 0f && f > 0f) {
                drawRect(
                    color = fatColor,
                    topLeft = Offset(carbsW + proteinW, 0f),
                    size = Size(fatW, height)
                )
            }
        }
    }
}

@Composable
fun NutrientPill(label: String, value: Float, color: Color, modifier: Modifier = Modifier) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val pillShape = if (isNeo) RoundedCornerShape(8.dp) else RoundedCornerShape(16.dp)
    val pillBorder = if (isNeo) BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline) else BorderStroke(1.dp, color.copy(alpha = 0.35f))
    val pillBg = if (isNeo) color.copy(alpha = 0.22f) else color.copy(alpha = 0.12f)

    Column(
        modifier = modifier
            .background(pillBg, pillShape)
            .border(pillBorder.width, pillBorder.brush, pillShape)
            .padding(horizontal = 4.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            String.format(java.util.Locale.getDefault(), "%.1fg", value),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (isNeo) FontWeight.Black else FontWeight.Bold).tabular,
            color = if (isNeo) MaterialTheme.colorScheme.onSurface else color,
            maxLines = 1,
            softWrap = false
        )
        Text(
            label.uppercase(java.util.Locale.getDefault()),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = if (isNeo) FontWeight.Bold else FontWeight.SemiBold),
            color = if (isNeo) Color(0xFF333333) else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color)
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MiniNutrientChip(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
            .padding(vertical = AppSpacing.Micro, horizontal = AppSpacing.Tight),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold).tabular, color = color)
            Text(label.take(4).uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun resolveCalendarDayTarget(date: String, targets: List<com.example.data.DailyTarget>, defaultTarget: Int = 2000): Int {
    return com.example.util.TargetResolver.resolveTargetCalories(date, targets, defaultTarget)
}
