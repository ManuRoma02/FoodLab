package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.FoodLabCircleAddButton
import com.example.ui.theme.FoodLabMiniMacroPill
import com.example.ui.theme.FoodLabPalette
import com.example.ui.theme.formatItalianInt
import com.example.ui.theme.macroColors
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.SuspendingPointerInputModifierNode
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.SemanticsModifierNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateSemantics
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.example.Routes
import com.example.ui.foundation.AppleSprings
import com.example.ui.foundation.animatorDurationScale
import com.example.ui.foundation.appleSpring
import com.example.util.LocalSoundManager
import kotlinx.coroutines.launch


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
import com.example.ui.theme.NothingBottomNavBar
import com.example.ui.theme.NothingNavItem
import com.example.ui.theme.NothingBodyFontFamily
import com.example.ui.theme.NothingMonoFontFamily
import com.example.ui.theme.NothingTypeScale
import com.example.ui.theme.NothingTechnicalShape
import com.example.ui.theme.NothingPillShape
import com.example.ui.theme.BentoCocoa
import com.example.ui.theme.BentoBerryPink
import com.example.ui.theme.BentoSurface
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.AppSpacing
import com.example.ui.theme.concentricCornerRadius
import com.example.ui.theme.NeoBrutalAmber
import com.example.ui.theme.NeoBrutalSurface
import com.example.ui.theme.neoHardShadow
import com.example.ui.theme.neoBorder
import com.example.ui.theme.foodLabCardModifier
import com.example.ui.theme.tabular

@Composable
fun BottomNavBar(
    currentRoute: String?,
    onNavigateToRoute: (String) -> Unit,
    modifier: Modifier = Modifier,
    selectedPageFraction: Float? = null,
    selectedPageFractionProvider: (() -> Float)? = null
) {
    val soundManager = LocalSoundManager.current
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val isNothing = MaterialTheme.isNothingOs
    val selectedIndex = when {
        currentRoute == Routes.Dashboard -> 0
        currentRoute == Routes.FoodsDatabase ||
                currentRoute?.startsWith("foods_database_detail") == true ||
                currentRoute == Routes.CreateFood -> 1
        currentRoute == Routes.Stats || currentRoute == Routes.Analytics -> 2
        currentRoute == Routes.Settings -> 3
        else -> 0
    }

    if (isNothing) {
        NothingBottomNavBar(
            items = listOf(
                NothingNavItem(
                    id = "home",
                    label = "HOME",
                    selected = selectedIndex == 0,
                    onClick = {
                        soundManager.playSound("click")
                        onNavigateToRoute(Routes.Dashboard)
                    }
                ),
                NothingNavItem(
                    id = "db",
                    label = "DB",
                    selected = selectedIndex == 1,
                    onClick = {
                        soundManager.playSound("click")
                        onNavigateToRoute(Routes.FoodsDatabase)
                    }
                ),
                NothingNavItem(
                    id = "stats",
                    label = "STATS",
                    selected = selectedIndex == 2,
                    onClick = {
                        soundManager.playSound("click")
                        onNavigateToRoute(Routes.Stats)
                    }
                ),
                NothingNavItem(
                    id = "cfg",
                    label = "CFG",
                    selected = selectedIndex == 3,
                    onClick = {
                        soundManager.playSound("click")
                        onNavigateToRoute(Routes.Settings)
                    }
                )
            ),
            modifier = modifier
        )
        return
    }

    val navShape = RoundedCornerShape(999.dp)
    val navColor = Color(0xEB1A1E1E)
    val navBorder = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isNothing) Modifier
                    else if (isNeo) Modifier.neoHardShadow(offset = 5.dp, color = MaterialTheme.colorScheme.outline, cornerRadius = 14.dp)
                    else if (isBento) Modifier.shadow(
                        elevation = 8.dp,
                        shape = navShape,
                        spotColor = BentoCocoa.copy(alpha = 0.16f),
                        ambientColor = BentoCocoa.copy(alpha = 0.08f)
                    )
                    else Modifier.shadow(
                        elevation = 16.dp,
                        shape = navShape,
                        spotColor = MaterialTheme.colorScheme.scrim.copy(alpha = 0.40f),
                        ambientColor = MaterialTheme.colorScheme.scrim.copy(alpha = 0.25f)
                    )
                ),
            shape = navShape,
            color = navColor,
            border = navBorder
        ) {
            val motionAllowed = animatorDurationScale() > 0f
            var containerWidthPx by remember { mutableIntStateOf(0) }
            val animatedIndexState = animateFloatAsState(
                targetValue = selectedIndex.toFloat(),
                animationSpec = when {
                    !motionAllowed -> snap()
                    isNothing -> tween(durationMillis = 110, easing = FastOutSlowInEasing)
                    else -> AppleSprings.SnappyFloat
                },
                label = "nav_sliding_indicator_index"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .padding(horizontal = AppSpacing.Tight, vertical = AppSpacing.Micro)
                    .onSizeChanged { containerWidthPx = it.width }
            ) {
                // Sliding active pill behind the navigation items on GPU RenderThread
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.25f)
                        .fillMaxHeight()
                        .align(Alignment.CenterStart)
                        .graphicsLayer {
                            val liveIdx = selectedPageFractionProvider?.invoke()
                                ?: selectedPageFraction
                                ?: animatedIndexState.value
                            translationX = liveIdx * (containerWidthPx / 4f)
                        }
                        .padding(horizontal = AppSpacing.Micro, vertical = AppSpacing.Micro),
                    contentAlignment = Alignment.Center
                ) {
                    if (isNothing) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(999.dp))
                                .background(NothingSurfaceRaised)
                                .border(1.dp, NothingBorderVisible, RoundedCornerShape(999.dp))
                        )
                    } else if (isNeo) {
                        val pillRadius = concentricCornerRadius(14.dp, AppSpacing.Tight, 2.5.dp)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(pillRadius))
                                .background(NeoBrutalAmber)
                                .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(pillRadius))
                        )
                    } else if (isBento) {
                        val pillRadius = concentricCornerRadius(26.dp, AppSpacing.Tight, 2.dp)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(pillRadius))
                                .background(BentoBerryPink)
                                .border(1.5.dp, BentoBorder, RoundedCornerShape(pillRadius))
                        )
                    } else {
                        // Sleek 1C-1 emerald-tinted sliding pill
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(999.dp))
                                .background(FoodLabPalette.Emerald.copy(alpha = 0.14f))
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NavBarItem(
                        icon = Icons.Default.DateRange,
                        label = "Diario",
                        isSelected = selectedIndex == 0,
                        modifier = Modifier.weight(1f)
                    ) {
                        soundManager.playSound("click")
                        onNavigateToRoute(Routes.Dashboard)
                    }
                    NavBarItem(
                        icon = Icons.Default.Restaurant,
                        label = "Alimenti",
                        isSelected = selectedIndex == 1,
                        modifier = Modifier.weight(1f)
                    ) {
                        soundManager.playSound("click")
                        onNavigateToRoute(Routes.FoodsDatabase)
                    }
                    NavBarItem(
                        icon = Icons.Default.BarChart,
                        label = "Progressi",
                        isSelected = selectedIndex == 2,
                        modifier = Modifier.weight(1f)
                    ) {
                        soundManager.playSound("click")
                        onNavigateToRoute(Routes.Stats)
                    }
                    NavBarItem(
                        icon = Icons.Default.Settings,
                        label = "Impostazioni",
                        isSelected = selectedIndex == 3,
                        modifier = Modifier.weight(1f)
                    ) {
                        soundManager.playSound("click")
                        onNavigateToRoute(Routes.Settings)
                    }
                }
            }
        }
    }
}

/**
 * Backward-compatible NavController overload that delegates to the hoisted [BottomNavBar].
 */
@Composable
fun BottomNavBar(
    navController: NavController,
    currentRoute: String?,
    modifier: Modifier = Modifier
) {
    BottomNavBar(
        currentRoute = currentRoute,
        onNavigateToRoute = { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        },
        modifier = modifier
    )
}

@Composable
fun FoodLabNavigationRail(
    currentRoute: String?,
    onNavigateToRoute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val soundManager = LocalSoundManager.current
    val isNothing = MaterialTheme.isNothingOs
    if (isNothing) {
        val selectedIndex = when {
            currentRoute == Routes.Dashboard -> 0
            currentRoute == Routes.FoodsDatabase ||
                    currentRoute?.startsWith("foods_database_detail") == true ||
                    currentRoute == Routes.CreateFood -> 1
            currentRoute == Routes.Stats || currentRoute == Routes.Analytics -> 2
            currentRoute == Routes.Settings -> 3
            else -> 0
        }
        val items = listOf(
            "HOME" to Routes.Dashboard,
            "DB" to Routes.FoodsDatabase,
            "STATS" to Routes.Stats,
            "CFG" to Routes.Settings
        )
        Row(modifier = modifier) {
            Column(
                modifier = Modifier
                    .width(84.dp)
                    .fillMaxHeight()
                    .background(NothingBlack)
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start))
                    .padding(vertical = AppSpacing.Medium, horizontal = AppSpacing.Tight),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
            ) {
                items.forEachIndexed { idx, (label, route) ->
                    val selected = idx == selectedIndex
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(NothingTechnicalShape)
                            .then(
                                if (selected) Modifier
                                    .background(NothingSurfaceRaised)
                                    .border(1.dp, NothingBorderVisible, NothingTechnicalShape)
                                else Modifier
                            )
                            .clickable {
                                soundManager.playSound("click")
                                onNavigateToRoute(route)
                            }
                            .padding(vertical = AppSpacing.Tight, horizontal = AppSpacing.Micro),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
                    ) {
                        Text(
                            text = if (selected) "[$label]" else label,
                            style = NothingTypeScale.Label.copy(fontSize = 11.sp),
                            color = if (selected) NothingTextDisplay else NothingTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(if (selected) NothingRed else Color.Transparent)
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(NothingBorder)
            )
        }
        return
    }
    val railFontScale = LocalDensity.current.fontScale
    val railLabelStyle = if (railFontScale >= 1.5f) {
        MaterialTheme.typography.labelSmall.copy(
            fontSize = 9.sp,
            lineHeight = 11.sp,
            letterSpacing = (-0.3).sp
        )
    } else {
        MaterialTheme.typography.labelSmall
    }
    NavigationRail(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start)),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Spacer(modifier = Modifier.height(AppSpacing.Default))
        NavigationRailItem(
            icon = { Icon(Icons.Default.DateRange, contentDescription = "Diario") },
            label = { Text("Diario", style = railLabelStyle, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
            selected = currentRoute == Routes.Dashboard,
            onClick = {
                soundManager.playSound("click")
                onNavigateToRoute(Routes.Dashboard)
            }
        )
        Spacer(modifier = Modifier.height(AppSpacing.Tight))
        NavigationRailItem(
            icon = { Icon(Icons.Default.Restaurant, contentDescription = "Alimenti") },
            label = { Text("Alimenti", style = railLabelStyle, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
            selected = currentRoute == Routes.FoodsDatabase || currentRoute?.startsWith("foods_database_detail") == true || currentRoute == Routes.CreateFood,
            onClick = {
                soundManager.playSound("click")
                onNavigateToRoute(Routes.FoodsDatabase)
            }
        )
        Spacer(modifier = Modifier.height(AppSpacing.Tight))
        NavigationRailItem(
            icon = { Icon(Icons.Default.BarChart, contentDescription = "Progressi") },
            label = { Text("Progressi", style = railLabelStyle, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
            selected = currentRoute == Routes.Stats || currentRoute == Routes.Analytics,
            onClick = {
                soundManager.playSound("click")
                onNavigateToRoute(Routes.Stats)
            }
        )
        Spacer(modifier = Modifier.height(AppSpacing.Tight))
        NavigationRailItem(
            icon = { Icon(Icons.Default.Settings, contentDescription = "Impostazioni") },
            label = { Text("Impostazioni", style = railLabelStyle, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
            selected = currentRoute == Routes.Settings,
            onClick = {
                soundManager.playSound("click")
                onNavigateToRoute(Routes.Settings)
            }
        )
    }
}

/**
 * Backward-compatible NavController overload that delegates to the hoisted [FoodLabNavigationRail].
 */
@Composable
fun FoodLabNavigationRail(
    navController: NavController,
    currentRoute: String?,
    modifier: Modifier = Modifier
) {
    FoodLabNavigationRail(
        currentRoute = currentRoute,
        onNavigateToRoute = { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        },
        modifier = modifier
    )
}

@Composable
fun NavBarItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val isNothing = MaterialTheme.isNothingOs
    val primaryColor = when {
        isNothing -> NothingTextDisplay
        isNeo -> Color.Black
        isBento -> Color.White
        else -> FoodLabPalette.Emerald
    }
    val unselectedColor = when {
        isNothing -> NothingTextSecondary
        isNeo -> MaterialTheme.colorScheme.onSurfaceVariant
        isBento -> BentoCocoa.copy(alpha = 0.85f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
    }

    val motionAllowed = animatorDurationScale() > 0f
    val instant = !motionAllowed || isNothing
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) primaryColor else unselectedColor,
        animationSpec = if (instant) snap() else tween(90),
        label = "nav_item_color"
    )
    val iconScaleState = animateFloatAsState(
        targetValue = if (isSelected) 1.06f else 1.0f,
        animationSpec = if (instant) snap() else tween(90),
        label = "nav_icon_scale"
    )

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 56.dp, minHeight = 48.dp)
            .clip(if (isNeo) RoundedCornerShape(10.dp) else RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = AppSpacing.Micro, vertical = AppSpacing.Micro),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier
                    .size(22.dp)
                    .graphicsLayer {
                        val s = iconScaleState.value
                        scaleX = s
                        scaleY = s
                    }
            )
            Spacer(modifier = Modifier.height(AppSpacing.Micro))
            val fontScale = LocalDensity.current.fontScale
            val labelBaseStyle = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                lineHeight = 13.sp,
                letterSpacing = if (isNothing) {
                    if (fontScale >= 1.5f) 0.2.sp else 1.0.sp
                } else {
                    if (fontScale >= 1.5f) (-0.2).sp else 0.2.sp
                },
                fontFamily = if (isNothing) androidx.compose.ui.text.font.FontFamily.Monospace else null
            )
            val activeFontWeight = if (isNothing || isNeo) FontWeight.Black else FontWeight.SemiBold
            val inactiveFontWeight = if (isNeo) FontWeight.Bold else FontWeight.Normal
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = label,
                    style = labelBaseStyle.copy(
                        fontWeight = if (isNothing || isNeo) FontWeight.Black else FontWeight.Bold
                    ),
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier
                        .alpha(0f)
                        .clearAndSetSemantics { }
                )
                Text(
                    text = label,
                    style = labelBaseStyle.copy(
                        fontWeight = if (isSelected) activeFontWeight else inactiveFontWeight
                    ),
                    color = contentColor,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isNothing && isSelected) {
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(NothingRed)
                )
            }
        }
    }
}

private val ApplePressDownSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = 800f
)

private val ApplePressUpSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = 600f
)

fun Modifier.applePressEffect(
    pressedScale: Float = 0.97f,
    onClick: (() -> Unit)? = null
): Modifier = this then ApplePressElement(pressedScale = pressedScale, onClick = onClick)

private data class ApplePressElement(
    val pressedScale: Float,
    val onClick: (() -> Unit)?
) : ModifierNodeElement<ApplePressNode>() {
    override fun create(): ApplePressNode = ApplePressNode(pressedScale, onClick)

    override fun update(node: ApplePressNode) {
        node.update(pressedScale, onClick)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "applePressEffect"
        properties["pressedScale"] = pressedScale
        properties["hasOnClick"] = onClick != null
    }
}

private class ApplePressNode(
    private var pressedScale: Float,
    private var onClick: (() -> Unit)?
) : DelegatingNode(),
    LayoutModifierNode,
    SemanticsModifierNode,
    CompositionLocalConsumerModifierNode {

    private val scale = Animatable(1.0f)
    private var lastPressed = false
    private var animJob: kotlinx.coroutines.Job? = null

    private val pointerInputNode = delegate(
        SuspendingPointerInputModifierNode {
            if (onClick != null) {
                detectTapGestures(
                    onPress = {
                        setPressed(true)
                        tryAwaitRelease()
                        setPressed(false)
                    },
                    onTap = {
                        currentValueOf(LocalHapticFeedback)
                            .performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onClick?.invoke()
                    }
                )
            } else {
                awaitPointerEventScope {
                    try {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Final)
                            val down = event.changes.firstOrNull { it.pressed }
                            if (down != null) {
                                val isScroll = event.changes.any { it.isConsumed }
                                setPressed(!isScroll)
                            } else {
                                setPressed(false)
                            }
                        }
                    } finally {
                        setPressed(false)
                    }
                }
            }
        }
    )

    private fun isMotionAllowed(): Boolean {
        if (!isAttached) return false
        return try {
            com.example.ui.foundation.MotionGateCache.currentScale(currentValueOf(LocalContext)) > 0f
        } catch (_: Throwable) {
            true
        }
    }

    private fun setPressed(pressed: Boolean) {
        if (lastPressed == pressed) return
        lastPressed = pressed
        if (!isAttached) return
        animJob?.cancel()
        val motionAllowed = isMotionAllowed()
        animJob = coroutineScope.launch {
            val target = if (pressed) pressedScale else 1.0f
            val spec = when {
                !motionAllowed -> snap()
                pressed -> ApplePressDownSpring
                else -> ApplePressUpSpring
            }
            scale.animateTo(targetValue = target, animationSpec = spec)
        }
    }

    fun update(newPressedScale: Float, newOnClick: (() -> Unit)?) {
        val modeChanged = (onClick == null) != (newOnClick == null)
        pressedScale = newPressedScale
        onClick = newOnClick
        if (modeChanged) {
            pointerInputNode.resetPointerInputHandler()
            invalidateSemantics()
        }
    }

    override fun onDetach() {
        lastPressed = false
        animJob?.cancel()
        animJob = null
        super.onDetach()
    }

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0) {
                val s = scale.value
                scaleX = s
                scaleY = s
            }
        }
    }

    override fun SemanticsPropertyReceiver.applySemantics() {
        val clickHandler = onClick
        if (clickHandler != null) {
            role = Role.Button
            onClick {
                currentValueOf(LocalHapticFeedback)
                    .performHapticFeedback(HapticFeedbackType.TextHandleMove)
                clickHandler()
                true
            }
        }
    }
}

@Composable
fun ImprovedTagButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val isNothing = MaterialTheme.isNothingOs
    if (isNothing) {
        val borderColor = if (isSelected) NothingTextDisplay else NothingBorderVisible
        val bgColor = if (isSelected) NothingSurfaceRaised else Color.Transparent
        Box(
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .clip(NothingPillShape)
                .background(bgColor)
                .border(1.dp, borderColor, NothingPillShape)
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text.uppercase(),
                style = NothingTypeScale.Caption.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    letterSpacing = 0.8.sp
                ),
                color = if (isSelected) NothingTextDisplay else NothingTextSecondary,
                maxLines = 1
            )
        }
        return
    }
    val targetBg = when {
        isNeo -> if (isSelected) NeoBrutalAmber else Color.White
        isBento -> if (isSelected) BentoBerryPink else BentoSurface
        else -> if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer
    }
    val targetText = when {
        isNeo -> Color.Black
        isBento -> if (isSelected) Color.White else BentoCocoa
        else -> if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
    }
    val targetBorder = when {
        isNeo -> Color.Black
        isBento -> if (isSelected) BentoBorder else BentoBorder.copy(alpha = 0.35f)
        else -> if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    }

    val tagShape = when {
        isNeo -> RoundedCornerShape(8.dp)
        isBento -> RoundedCornerShape(99.dp)
        else -> RoundedCornerShape(14.dp)
    }
    val borderWidth = if (isNeo || isBento) 1.8.dp else 1.dp

    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .then(
                if (isNeo) Modifier.neoHardShadow(offset = 3.dp, color = Color.Black, cornerRadius = 8.dp)
                else if (isBento) Modifier.shadow(elevation = 2.dp, shape = tagShape, spotColor = BentoCocoa.copy(alpha = 0.12f))
                else Modifier
            )
            .applePressEffect(pressedScale = 0.97f, onClick = onClick)
            .clip(tagShape)
            .background(targetBg)
            .border(borderWidth, targetBorder, tagShape)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isNeo || isBento) FontWeight.Black else FontWeight.Bold,
                letterSpacing = 0.3.sp
            ),
            color = targetText
        )
    }
}

@Composable
fun MacroBadge(
    label: String,
    value: String,
    color: Color,
    contentColor: Color? = null,
    containerColor: Color? = null,
    borderColor: Color? = null
) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val isNothing = MaterialTheme.isNothingOs
    val badgeShape = when {
        isNothing -> RoundedCornerShape(4.dp)
        isNeo -> RoundedCornerShape(6.dp)
        isBento -> RoundedCornerShape(99.dp)
        else -> RoundedCornerShape(8.dp)
    }
    val bgColor = containerColor ?: when {
        isNothing -> NothingSurfaceRaised
        isNeo -> color.copy(alpha = 0.25f)
        isBento -> color.copy(alpha = 0.16f)
        else -> color.copy(alpha = 0.12f)
    }
    val borderStroke = when {
        borderColor != null -> BorderStroke(1.2.dp, borderColor)
        isNothing -> BorderStroke(1.dp, NothingBorderVisible)
        isNeo -> BorderStroke(1.5.dp, Color.Black)
        else -> null
    }

    Surface(
        shape = badgeShape,
        color = bgColor,
        border = borderStroke
    ) {
        Row(
            modifier = Modifier.padding(horizontal = AppSpacing.Tight, vertical = AppSpacing.Micro),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${label.uppercase()} ",
                style = if (isNothing) NothingTypeScale.Label.copy(fontSize = 11.sp) else MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Black
                ),
                color = contentColor ?: when {
                    isNothing -> NothingTextSecondary
                    isNeo -> Color.Black
                    isBento -> BentoCocoa
                    else -> color
                }
            )
            Text(
                text = if (isNothing) value.uppercase() else value,
                style = (if (isNothing) NothingTypeScale.Label.copy(fontSize = 11.sp) else MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isNeo || isBento) FontWeight.ExtraBold else FontWeight.SemiBold
                )).tabular,
                color = contentColor ?: when {
                    isNothing -> NothingTextDisplay
                    isNeo -> Color.Black
                    isBento -> BentoCocoa
                    else -> MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SearchResultCard(
    food: com.example.data.FoodItem,
    showAddIcon: Boolean = true,
    onClick: () -> Unit,
    onToggleFavorite: (() -> Unit)? = null,
    onAddClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val isNothing = MaterialTheme.isNothingOs
    val isMidnight = !isNothing && !isNeo && !isBento
    val cardShape = when {
        isNothing -> RoundedCornerShape(14.dp)
        isNeo -> RoundedCornerShape(12.dp)
        isBento -> RoundedCornerShape(20.dp)
        else -> RoundedCornerShape(20.dp)
    }
    val cardBorder = when {
        isNothing -> BorderStroke(1.dp, NothingBorderVisible)
        isNeo -> BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
        isBento -> null
        else -> BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    }
    val cardBg = when {
        isNothing -> NothingSurface
        isNeo -> MaterialTheme.colorScheme.surface
        isBento -> BentoSurface
        else -> FoodLabPalette.CardDark
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isNothing) Modifier
                else if (isNeo) Modifier.neoHardShadow(offset = 4.dp, color = MaterialTheme.colorScheme.outline, cornerRadius = 12.dp)
                else if (isBento) Modifier.shadow(
                    elevation = 4.dp,
                    shape = cardShape,
                    spotColor = BentoCocoa.copy(alpha = 0.12f),
                    ambientColor = BentoCocoa.copy(alpha = 0.08f)
                )
                else Modifier
            )
            .applePressEffect(pressedScale = 0.97f, onClick = onClick),
        shape = cardShape,
        colors = CardDefaults.cardColors(
            containerColor = cardBg
        ),
        border = cardBorder
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f, fill = false)) {
                Text(
                    text = food.name,
                    style = when {
                        isNothing -> NothingTypeScale.Body.copy(
                            fontWeight = FontWeight.Medium,
                            lineBreak = LineBreak.Heading
                        )
                        else -> MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (isBento) FontWeight.Bold else FontWeight.SemiBold,
                            letterSpacing = (-0.2).sp,
                            lineBreak = LineBreak.Heading
                        )
                    },
                    color = when {
                        isNothing -> NothingTextDisplay
                        isBento -> BentoCocoa
                        else -> MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (food.brand.isNotBlank()) {
                    Text(
                        text = if (isNothing) food.brand.uppercase() else food.brand,
                        style = if (isNothing) NothingTypeScale.Label.copy(fontSize = 11.sp) else MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.2.sp),
                        color = when {
                            isNothing -> NothingTextSecondary
                            isBento -> BentoCocoa.copy(alpha = 0.7f)
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    if (isMidnight) {
                        Text(
                            text = "${formatItalianInt(food.caloriesPer100g)} kcal/100g",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.1).sp
                            ).tabular,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        // Line 1: Calories
                        val calShape = when {
                            isNothing -> NothingTechnicalShape
                            isNeo -> RoundedCornerShape(6.dp)
                            isBento -> RoundedCornerShape(99.dp)
                            else -> RoundedCornerShape(8.dp)
                        }
                        val calColor = when {
                            isNothing -> NothingSurfaceRaised
                            isNeo -> NeoBrutalAmber
                            isBento -> BentoBerryPink.copy(alpha = 0.15f)
                            else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        }
                        val calBorder = when {
                            isNothing -> BorderStroke(1.dp, NothingBorderVisible)
                            isNeo -> BorderStroke(1.5.dp, Color.Black)
                            else -> null
                        }
                        val calTextColor = when {
                            isNothing -> NothingTextDisplay
                            isNeo -> Color.Black
                            isBento -> BentoBerryPink
                            else -> MaterialTheme.colorScheme.primary
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = calShape,
                                color = calColor,
                                border = calBorder
                            ) {
                                Text(
                                    text = if (isNothing) "${food.caloriesPer100g} KCAL/100G" else "${food.caloriesPer100g} kcal/100g",
                                    style = (if (isNothing) NothingTypeScale.Label else MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isNeo || isBento) FontWeight.Black else FontWeight.ExtraBold,
                                        letterSpacing = (-0.1).sp
                                    )).tabular,
                                    color = calTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    // Line 2: Macros
                    if (isMidnight) {
                        val pRounded = kotlin.math.round(food.proteinPer100g * 10f) / 10f
                        val cRounded = kotlin.math.round(food.carbsPer100g * 10f) / 10f
                        val fRounded = kotlin.math.round(food.fatPer100g * 10f) / 10f
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FoodLabMiniMacroPill(
                                text = "P ${if (pRounded % 1f == 0f) pRounded.toInt().toString() else String.format(java.util.Locale.ITALY, "%.1f", pRounded)}g",
                                accentColor = FoodLabPalette.ProteinGreen
                            )
                            FoodLabMiniMacroPill(
                                text = "C ${if (cRounded % 1f == 0f) cRounded.toInt().toString() else String.format(java.util.Locale.ITALY, "%.1f", cRounded)}g",
                                accentColor = FoodLabPalette.CarbsAmber
                            )
                            FoodLabMiniMacroPill(
                                text = "F ${if (fRounded % 1f == 0f) fRounded.toInt().toString() else String.format(java.util.Locale.ITALY, "%.1f", fRounded)}g",
                                accentColor = FoodLabPalette.FatCyan
                            )
                        }
                    } else {
                        // Line 2: Carbs, Protein & Fats (C -> P -> F)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MacroBadge(label = "C", value = "${food.carbsPer100g}g", color = MaterialTheme.macroColors.carbs)
                            MacroBadge(label = "P", value = "${food.proteinPer100g}g", color = MaterialTheme.macroColors.protein)
                            MacroBadge(label = "F", value = "${food.fatPer100g}g", color = MaterialTheme.macroColors.fat)
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onToggleFavorite != null) {
                    val motionAllowed = animatorDurationScale() > 0f && !isNothing
                    val heartScaleState = animateFloatAsState(
                        targetValue = if (food.isFavorite && !isNothing) 1.25f else 1.0f,
                        animationSpec = if (motionAllowed) AppleSprings.SnappyFloat else snap(),
                        label = "fav_pop"
                    )
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = if (isNothing) Modifier else Modifier.applePressEffect(pressedScale = 0.96f)
                    ) {
                        Icon(
                            imageVector = if (food.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Preferito",
                            tint = when {
                                isNothing -> if (food.isFavorite) NothingRed else NothingTextSecondary
                                food.isFavorite -> if (isBento) BentoBerryPink else MaterialTheme.colorScheme.error
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.graphicsLayer {
                                val s = heartScaleState.value
                                scaleX = s
                                scaleY = s
                            }
                        )
                    }
                }
                if (showAddIcon && onAddClick != null) {
                    if (isMidnight) {
                        FoodLabCircleAddButton(
                            onClick = onAddClick,
                            accentColor = FoodLabPalette.Blue,
                            contentDescription = "Aggiungi ${food.name}"
                        )
                    } else {
                        IconButton(
                            onClick = onAddClick,
                            modifier = if (isNothing) Modifier else Modifier.applePressEffect(pressedScale = 0.96f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Aggiungi",
                                tint = when {
                                    isNothing -> NothingTextDisplay
                                    isBento -> BentoBerryPink
                                    else -> MaterialTheme.colorScheme.primary
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

fun calorieOverTargetColor(overCalories: Int, fallback: Color): Color {
    if (overCalories <= 0) return fallback
    val progress = (overCalories / 700f).coerceIn(0f, 1f)
    return androidx.compose.ui.graphics.lerp(Color(0xFFFDE68A), Color(0xFFEF4444), progress)
}
