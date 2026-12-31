package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MealEntry
import com.example.ui.foundation.AppleSprings
import com.example.ui.foundation.animatorDurationScale
import com.example.ui.theme.AppSpacing
import com.example.ui.theme.foodLabCardShape
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoCocoa
import com.example.ui.theme.BentoSurface
import com.example.ui.theme.NothingRed
import com.example.ui.theme.NothingSurfaceRaised
import com.example.ui.theme.NothingTextDisplay
import com.example.ui.theme.NothingTextSecondary
import com.example.ui.theme.isBentoCraft
import com.example.ui.theme.isNeoBrutalist
import com.example.ui.theme.isNothingOs
import com.example.ui.theme.macroColors
import com.example.ui.theme.neoHardShadow
import com.example.ui.theme.tabular
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Stable
class MealDragDropState {
    var isDragging by mutableStateOf(false)
        private set

    var isSettling by mutableStateOf(false)
        private set

    var wasDropped by mutableStateOf(false)
        private set

    var draggedMeal by mutableStateOf<MealEntry?>(null)
        private set

    var settlingMeal by mutableStateOf<MealEntry?>(null)
        private set

    var sourceMealType by mutableStateOf<String?>(null)
        private set

    var draggedOwner by mutableStateOf<Any?>(null)
        private set

    var dragPosition by mutableStateOf(Offset.Zero)
        private set

    var startItemTopLeftInRoot by mutableStateOf(Offset.Zero)
        private set

    var fingerGrabOffset by mutableStateOf(Offset.Zero)
        private set

    var lastDragVelocity by mutableStateOf(Offset.Zero)
        private set

    var itemWidthPx by mutableStateOf(0f)
        private set

    var itemHeightPx by mutableStateOf(0f)
        private set

    var hoveredMealType by mutableStateOf<String?>(null)
        private set

    private val boundsByOwnerAndType = mutableStateMapOf<Pair<Any?, String>, Rect>()
    val targetBoundsMap = mutableStateMapOf<String, Rect>()
    private val targetOwnersMap = mutableMapOf<String, Any?>()

    fun registerMealBounds(mealType: String, bounds: Rect, owner: Any? = null) {
        boundsByOwnerAndType[owner to mealType] = bounds
        targetBoundsMap[mealType] = bounds
        targetOwnersMap[mealType] = owner
    }

    fun unregisterMealBounds(mealType: String, owner: Any? = null) {
        if (owner == null) {
            val keysToRemove = boundsByOwnerAndType.keys.filter { it.second == mealType }
            keysToRemove.forEach { boundsByOwnerAndType.remove(it) }
            targetBoundsMap.remove(mealType)
            targetOwnersMap.remove(mealType)
        } else {
            boundsByOwnerAndType.remove(owner to mealType)
            if (targetOwnersMap[mealType] == owner) {
                val fallback = boundsByOwnerAndType.entries.lastOrNull { it.key.second == mealType }
                if (fallback != null) {
                    targetBoundsMap[mealType] = fallback.value
                    targetOwnersMap[mealType] = fallback.key.first
                } else {
                    targetBoundsMap.remove(mealType)
                    targetOwnersMap.remove(mealType)
                }
            }
        }
    }

    fun onDragStart(
        meal: MealEntry,
        sourceMealType: String,
        itemTopLeftInRoot: Offset,
        itemWidthPx: Float,
        itemHeightPx: Float,
        touchPositionInRoot: Offset,
        owner: Any? = null
    ) {
        this.isSettling = false
        this.wasDropped = false
        this.settlingMeal = null
        this.draggedMeal = meal
        this.sourceMealType = sourceMealType
        this.draggedOwner = owner
        this.itemWidthPx = itemWidthPx
        this.itemHeightPx = itemHeightPx
        this.startItemTopLeftInRoot = itemTopLeftInRoot
        this.fingerGrabOffset = touchPositionInRoot - itemTopLeftInRoot
        this.dragPosition = touchPositionInRoot
        this.lastDragVelocity = Offset.Zero
        this.isDragging = true
        updateHoveredMeal(touchPositionInRoot)
    }

    fun onDrag(dragAmount: Offset) {
        dragPosition += dragAmount
        updateHoveredMeal(dragPosition)
    }

    fun onDragTo(positionInRoot: Offset) {
        dragPosition = positionInRoot
        updateHoveredMeal(dragPosition)
    }

    private fun updateHoveredMeal(position: Offset) {
        val candidates = when {
            draggedOwner != null ->
                boundsByOwnerAndType.entries.filter { it.key.first == draggedOwner }
            draggedMeal?.dateString != null && boundsByOwnerAndType.keys.any { it.first == draggedMeal?.dateString } ->
                boundsByOwnerAndType.entries.filter { it.key.first == draggedMeal?.dateString }
            boundsByOwnerAndType.keys.any { it.first == null } ->
                boundsByOwnerAndType.entries.filter { it.key.first == null }
            else -> emptyList()
        }
        val hit = candidates.firstOrNull { (_, rect) ->
            rect.contains(position)
        }?.key?.second

        hoveredMealType = if (hit != null && hit != sourceMealType) {
            hit
        } else {
            null
        }
    }

    var onDropListener: ((meal: MealEntry, targetMealType: String) -> Unit)? = null

    fun onDragEnd(
        velocity: Offset = Offset.Zero,
        onDrop: ((meal: MealEntry, targetMealType: String) -> Unit)? = null
    ) {
        this.lastDragVelocity = velocity
        val target = hoveredMealType
        val meal = draggedMeal
        val dropped = target != null && meal != null && target != sourceMealType
        if (dropped) {
            onDrop?.invoke(meal!!, target!!) ?: onDropListener?.invoke(meal!!, target!!)
        }
        if (meal != null) {
            isDragging = false
            draggedMeal = null
            hoveredMealType = null
            settlingMeal = meal
            wasDropped = dropped
            isSettling = true
        } else {
            reset()
        }
    }

    fun onDragCancel() {
        val meal = draggedMeal
        if (meal != null) {
            isDragging = false
            draggedMeal = null
            hoveredMealType = null
            settlingMeal = meal
            wasDropped = false
            isSettling = true
        } else {
            reset()
        }
    }

    fun completeSettle() {
        reset()
    }

    private fun reset() {
        isDragging = false
        isSettling = false
        wasDropped = false
        draggedMeal = null
        settlingMeal = null
        sourceMealType = null
        draggedOwner = null
        hoveredMealType = null
        dragPosition = Offset.Zero
        startItemTopLeftInRoot = Offset.Zero
        fingerGrabOffset = Offset.Zero
        lastDragVelocity = Offset.Zero
    }
}

@Composable
fun rememberMealDragDropState(): MealDragDropState {
    return remember { MealDragDropState() }
}

@Composable
fun GhostMealCard(
    meal: MealEntry,
    dragDropState: MealDragDropState,
    accentColor: Color,
    containerOffset: Offset = Offset.Zero,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val motionAllowed = animatorDurationScale() > 0f
    val isNothing = MaterialTheme.isNothingOs
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft

    val cardShape = foodLabCardShape()
    val cardBorder = when {
        isNothing -> BorderStroke(1.dp, NothingRed)
        isNeo -> BorderStroke(2.5.dp, MaterialTheme.colorScheme.outline)
        isBento -> BorderStroke(2.dp, BentoBorder)
        else -> BorderStroke(1.5.dp, accentColor.copy(alpha = 0.90f))
    }
    val cardBg = when {
        isNothing -> NothingSurfaceRaised
        isNeo -> MaterialTheme.colorScheme.surface
        isBento -> BentoSurface
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val primaryTextColor = when {
        isNothing -> NothingTextDisplay
        isNeo -> MaterialTheme.colorScheme.onSurface
        isBento -> BentoCocoa
        else -> MaterialTheme.colorScheme.onSurface
    }
    val secondaryTextColor = when {
        isNothing -> NothingTextSecondary
        isNeo -> MaterialTheme.colorScheme.onSurfaceVariant
        isBento -> BentoCocoa.copy(alpha = 0.7f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val effectiveAccent = if (isNothing) NothingRed else accentColor

    val targetWidth = if (dragDropState.itemWidthPx > 0f) {
        with(density) { dragDropState.itemWidthPx.toDp() }
    } else {
        320.dp
    }

    val scaleAnim = remember(meal.id) { Animatable(1.04f) }
    val alphaAnim = remember(meal.id) { Animatable(0.95f) }
    val offsetAnim = remember(meal.id) { Animatable(Offset.Zero, Offset.VectorConverter) }

    LaunchedEffect(dragDropState.isDragging, dragDropState.isSettling, meal.id, motionAllowed) {
        if (dragDropState.isDragging) {
            val currentTopLeft = dragDropState.dragPosition - containerOffset - dragDropState.fingerGrabOffset
            offsetAnim.snapTo(currentTopLeft)
            if (motionAllowed) {
                coroutineScope {
                    launch { scaleAnim.animateTo(1.04f, AppleSprings.SnappyFloat) }
                    launch { alphaAnim.animateTo(0.95f, tween(120)) }
                }
            } else {
                scaleAnim.snapTo(1.04f)
                alphaAnim.snapTo(0.95f)
            }
        } else if (dragDropState.isSettling) {
            if (!motionAllowed) {
                dragDropState.completeSettle()
            } else {
                val currentTopLeft = dragDropState.dragPosition - containerOffset - dragDropState.fingerGrabOffset
                offsetAnim.snapTo(currentTopLeft)
                coroutineScope {
                    if (dragDropState.wasDropped) {
                        launch { scaleAnim.animateTo(0.92f, AppleSprings.SnappyFloat) }
                        launch { alphaAnim.animateTo(0f, tween(160)) }
                    } else {
                        val returnTopLeft = dragDropState.startItemTopLeftInRoot - containerOffset
                        launch {
                            offsetAnim.animateTo(
                                returnTopLeft,
                                spring(dampingRatio = 0.92f, stiffness = 950f),
                                initialVelocity = dragDropState.lastDragVelocity
                            )
                        }
                        launch { scaleAnim.animateTo(1f, AppleSprings.SnappyFloat) }
                        launch { alphaAnim.animateTo(0f, tween(200)) }
                    }
                }
                dragDropState.completeSettle()
            }
        }
    }

    val shadowModifier = when {
        isNothing -> Modifier
        isNeo -> Modifier.neoHardShadow(offset = 5.dp, color = MaterialTheme.colorScheme.outline, cornerRadius = 12.dp)
        isBento -> Modifier.shadow(
            elevation = 12.dp,
            shape = cardShape,
            spotColor = BentoCocoa.copy(alpha = 0.22f),
            ambientColor = BentoCocoa.copy(alpha = 0.12f)
        )
        else -> Modifier.shadow(
            elevation = 16.dp,
            shape = cardShape,
            spotColor = MaterialTheme.colorScheme.scrim.copy(alpha = 0.40f),
            ambientColor = MaterialTheme.colorScheme.scrim.copy(alpha = 0.20f)
        )
    }

    Box(
        modifier = modifier
            .width(targetWidth)
            .graphicsLayer {
                val topLeft = if (dragDropState.isDragging) {
                    dragDropState.dragPosition - containerOffset - dragDropState.fingerGrabOffset
                } else {
                    offsetAnim.value
                }
                translationX = topLeft.x
                translationY = topLeft.y
                scaleX = scaleAnim.value
                scaleY = scaleAnim.value
                alpha = alphaAnim.value
            }
            .then(shadowModifier)
            .border(cardBorder.width, cardBorder.brush, cardShape)
            .background(cardBg, cardShape)
            .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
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
                        .height(32.dp)
                        .background(effectiveAccent, RoundedCornerShape(99.dp))
                )
                Spacer(modifier = Modifier.width(AppSpacing.Tight))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = meal.foodName,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = if (isNothing) FontFamily.Monospace else null
                            ),
                            color = primaryTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Text(
                            text = " (${meal.quantityGrams}g)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = if (isNothing) FontFamily.Monospace else null
                            ).tabular,
                            color = secondaryTextColor
                        )
                    }
                    // Macro order: Carboidrati -> Proteine -> Grassi
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MacroBadge(
                            label = "C",
                            value = "${meal.carbs.roundToInt()}g",
                            color = MaterialTheme.macroColors.carbs
                        )
                        MacroBadge(
                            label = "P",
                            value = "${meal.protein.roundToInt()}g",
                            color = MaterialTheme.macroColors.protein
                        )
                        MacroBadge(
                            label = "F",
                            value = "${meal.fat.roundToInt()}g",
                            color = MaterialTheme.macroColors.fat
                        )
                    }
                }
            }
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.padding(start = AppSpacing.Tight)
            ) {
                Text(
                    text = "${meal.calories}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.3).sp,
                        fontFamily = if (isNothing) FontFamily.Monospace else null
                    ).tabular,
                    color = primaryTextColor
                )
                Text(
                    text = "KCAL",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        fontFamily = if (isNothing) FontFamily.Monospace else null
                    ),
                    color = effectiveAccent
                )
            }
        }
    }
}
