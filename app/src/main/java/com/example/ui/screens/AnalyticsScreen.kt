package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import com.example.ui.foundation.AppleSprings
import com.example.ui.foundation.animatorDurationScale
import com.example.ui.foundation.safeBottomInsetPadding
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.WeightLog
import com.example.ui.AnalyticsConsistencyDay
import com.example.ui.AnalyticsDayData
import com.example.ui.AnalyticsViewModel
import com.example.ui.SessionManager
import com.example.ui.theme.*
import com.example.util.LocalPreferencesManager
import com.example.util.LocalSoundManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.roundToInt

private enum class ChartMetricMode(val label: String) {
    CALORIES("Calorie"),
    PROTEIN("Proteine"),
    CARBS("Carbo"),
    FAT("Grassi")
}

private val HORIZON_OPTIONS = listOf(7 to "7 Giorni", 14 to "14 Giorni", 30 to "30 Giorni")

@Composable
private fun AnalyticsCard(
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    borderStroke: BorderStroke? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val isNothing = MaterialTheme.isNothingOs
    val cardShape = when {
        isNothing -> RoundedCornerShape(NothingCornerRadiusCard)
        isNeo -> RoundedCornerShape(NeoBrutalCornerRadiusCard)
        isBento -> RoundedCornerShape(BentoCraftCornerRadiusCard)
        else -> RoundedCornerShape(22.dp)
    }
    val cardBorder = when {
        isNothing -> BorderStroke(1.dp, NothingBorderVisible)
        isNeo -> BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
        isBento -> BorderStroke(1.8.dp, BentoBorder)
        else -> borderStroke ?: BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    }
    val cardBg = when {
        isNothing -> NothingSurface
        isNeo -> NeoBrutalSurface
        isBento -> BentoSurface
        else -> containerColor ?: FoodLabPalette.CardDark
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isNothing) Modifier
                else if (isNeo) Modifier.neoHardShadow(offset = 3.5.dp, color = Color.Black, cornerRadius = 12.dp)
                else if (isBento) Modifier.shadow(
                    elevation = 4.dp,
                    shape = cardShape,
                    spotColor = BentoCocoa.copy(alpha = 0.12f),
                    ambientColor = BentoCocoa.copy(alpha = 0.08f)
                )
                else Modifier
            ),
        shape = cardShape,
        border = cardBorder,
        colors = CardDefaults.cardColors(containerColor = cardBg),
        content = content
    )
}

@Composable
private fun AppleHighlightTile(
    title: String,
    primaryValue: String,
    subtitle: String,
    icon: ImageVector,
    iconBg: Color,
    modifier: Modifier = Modifier,
    bentoBg: Color? = null,
    bentoTextColor: Color? = null,
    bentoSubtitleColor: Color? = null,
    bentoIconTint: Color? = null,
    bentoIconBoxBg: Color? = null,
    tintAccent: Color? = null
) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val isNothing = MaterialTheme.isNothingOs
    val shape = when {
        isNothing -> RoundedCornerShape(NothingCornerRadiusMedium)
        isNeo -> RoundedCornerShape(AppleCornerRadiusSmall)
        isBento -> RoundedCornerShape(AppleCornerRadiusMedium)
        else -> RoundedCornerShape(20.dp)
    }
    val border = when {
        isNothing -> BorderStroke(1.dp, NothingBorderVisible)
        isNeo -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
        isBento -> BorderStroke(1.5.dp, BentoBorder)
        else -> tintAccent?.let { tintedBorderStroke(it, 0.26f) } ?: BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    }
    val bg = when {
        isNothing -> NothingSurfaceRaised
        isNeo -> NeoBrutalSurface
        isBento -> bentoBg ?: BentoSurface
        else -> tintAccent?.let { tintedSurfaceColor(it, FoodLabPalette.CardDark, 0.10f) } ?: FoodLabPalette.CardDark
    }

    Box(
        modifier = modifier
            .then(
                if (isNothing) Modifier
                else if (isNeo) Modifier.neoHardShadow(offset = 2.5.dp, color = Color.Black, cornerRadius = AppleCornerRadiusSmall)
                else if (isBento) Modifier.shadow(elevation = 3.dp, shape = shape, spotColor = BentoCocoa.copy(alpha = 0.12f))
                else Modifier
            )
            .clip(shape)
            .background(bg)
            .then(if (border != null) Modifier.border(border.width, border.brush, shape) else Modifier)
            .padding(AppSpacing.Default)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isNeo || isBento) FontWeight.Black else FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        fontSize = 11.sp
                    ),
                    color = if (isBento) (bentoSubtitleColor ?: BentoCocoa.copy(alpha = 0.7f)) else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box(
                    modifier = Modifier
                        .size(AppSpacing.Medium)
                        .clip(if (isBento) RoundedCornerShape(99.dp) else RoundedCornerShape(concentricCornerRadius(AppleCornerRadiusMedium, AppSpacing.Tight)))
                        .background(if (isBento) (bentoIconBoxBg ?: BentoSurfaceContainerHigh) else iconBg.copy(alpha = 0.18f))
                        .then(if (isBento) Modifier.border(1.dp, BentoBorder, RoundedCornerShape(99.dp)) else Modifier),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isBento) (bentoIconTint ?: BentoBerryPink) else iconBg,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Text(
                text = primaryValue,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                ).tabular,
                color = if (isBento) (bentoTextColor ?: BentoCocoa) else MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                ).tabular,
                color = if (isBento) (bentoSubtitleColor ?: BentoCocoa.copy(alpha = 0.75f)) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun chartVisibility(visible: Boolean, content: @Composable () -> Unit) {
    val motionAllowed = animatorDurationScale() > 0f
    val enterFade = fadeIn(tween(150, easing = AppleSprings.EaseOut))
    val exitFade = fadeOut(tween(100, easing = AppleSprings.EaseOut))
    AnimatedVisibility(
        visible = visible,
        enter = if (motionAllowed) {
            enterFade + scaleIn(
                initialScale = 0.95f,
                transformOrigin = TransformOrigin(0.5f, 0f),
                animationSpec = AppleSprings.SheetFloat
            )
        } else {
            EnterTransition.None
        },
        exit = if (motionAllowed) {
            exitFade + scaleOut(
                targetScale = 0.95f,
                transformOrigin = TransformOrigin(0.5f, 0f),
                animationSpec = AppleSprings.SheetFloat
            )
        } else {
            ExitTransition.None
        },
        content = { content() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel = viewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val soundManager = LocalSoundManager.current
    val prefsManager = LocalPreferencesManager.current
    val isNeo = MaterialTheme.isNeoBrutalist
    val isNothing = MaterialTheme.isNothingOs

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Visibility toggles
    val showCalorieDeficit by prefsManager.showCalorieDeficit.collectAsStateWithLifecycle()
    val showCalorieChart by prefsManager.showCalorieChart.collectAsStateWithLifecycle()
    val showMacroBreakdown by prefsManager.showMacroBreakdown.collectAsStateWithLifecycle()
    val showWeightChart by prefsManager.showWeightChart.collectAsStateWithLifecycle()
    val showStepsChart by prefsManager.showStepsChart.collectAsStateWithLifecycle()
    val showStreakCard by prefsManager.showStreakCard.collectAsStateWithLifecycle()
    val stepGoal by prefsManager.stepGoal.collectAsStateWithLifecycle()

    var showCustomizationSheet by rememberSaveable { mutableStateOf(false) }
    var showLogWeightDialog by rememberSaveable { mutableStateOf(false) }

    val selectedHorizonDays = uiState.horizonDays
    val todayStr = uiState.todayStr
    var todaySteps by remember { mutableIntStateOf(0) }
    LaunchedEffect(todayStr) {
        if (todayStr.isNotEmpty()) {
            todaySteps = withContext(Dispatchers.IO) {
                com.example.util.StepCounterStore.savedSteps(context, todayStr)
            }
        }
    }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    DisposableEffect(lifecycleOwner, context) {
        val prefs = context.getSharedPreferences("pedometer_prefs", android.content.Context.MODE_PRIVATE)
        val refreshSteps = {
            viewModel.refreshToday()
            coroutineScope.launch(Dispatchers.IO) {
                val currentToday = SessionManager.formatDate(java.util.Date())
                todaySteps = com.example.util.StepCounterStore.savedSteps(context, currentToday)
            }
        }
        val prefListener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            refreshSteps()
        }
        prefs.registerOnSharedPreferenceChangeListener(prefListener)
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                refreshSteps()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            prefs.unregisterOnSharedPreferenceChangeListener(prefListener)
        }
    }

    val dailyIntakes = uiState.dailyIntakes
    val hasLoggedDays = uiState.hasLoggedDays
    val defaultTargetCalories = uiState.defaultTargetCalories
    val defaultTargetProtein = uiState.defaultTargetProtein
    val defaultTargetCarbs = uiState.defaultTargetCarbs
    val defaultTargetFat = uiState.defaultTargetFat
    val avgIntake = uiState.avgIntake
    val avgTarget = uiState.avgTarget
    val netDifference = uiState.netDifference
    val avgDifference = uiState.avgDifference
    val avgProtein = uiState.avgProtein
    val avgCarbs = uiState.avgCarbs
    val avgFat = uiState.avgFat
    val todayProtein = uiState.todayProtein
    val todayCarbs = uiState.todayCarbs
    val todayFat = uiState.todayFat
    val sortedWeights = uiState.sortedWeights
    val latestWeight = uiState.latestWeight

    // Dialog & Sheets
    if (showLogWeightDialog) {
        val initialWeightStr = if (latestWeight > 0f) String.format(Locale.US, "%.1f", latestWeight) else ""
        LogWeightDialog(
            initialWeight = initialWeightStr,
            onDismiss = { showLogWeightDialog = false },
            onSave = { weight ->
                viewModel.insertWeight(weight, todayStr)
                showLogWeightDialog = false
            }
        )
    }

    if (showCustomizationSheet) {
        CustomizationBottomSheet(
            onDismiss = { showCustomizationSheet = false },
            prefsManager = prefsManager
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isNothing) NothingBlack else MaterialTheme.colorScheme.background)
    ) {
        // Unified Header
        if (isNothing) {
            NothingScreenTopBar(
                title = "Statistiche",
                subtitle = "ANALYTICS",
                showLiveDot = true,
                trailingAction = {
                    Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
                        NothingPillButton(
                            text = "PESO",
                            onClick = {
                                soundManager.playSound("click")
                                showLogWeightDialog = true
                            },
                            isPrimary = false,
                            minHeight = AppSpacing.Macro
                        )
                        NothingPillButton(
                            text = "MODULI",
                            onClick = {
                                soundManager.playSound("click")
                                showCustomizationSheet = true
                            },
                            isPrimary = false,
                            minHeight = AppSpacing.Macro
                        )
                    }
                }
            )
        } else {
        FoodLabScreenHeader(
            title = "Statistiche",
            subtitle = "Panoramica andamento e progressi",
            modifier = Modifier.padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
            onBack = null,
            trailing = {
                val isBento = MaterialTheme.isBentoCraft
                val buttonShape = when {
                    isNeo -> RoundedCornerShape(AppSpacing.Tight)
                    isBento -> RoundedCornerShape(99.dp)
                    else -> RoundedCornerShape(14.dp)
                }
                val buttonBorder = when {
                    isNeo -> BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
                    isBento -> BorderStroke(1.5.dp, BentoBorder)
                    else -> BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                }
                val buttonBg = when {
                    isNeo -> NeoBrutalSurface
                    isBento -> BentoSurfaceContainerHigh
                    else -> FoodLabPalette.CardElevated
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    Box(
                        modifier = Modifier
                            .size(AppSpacing.Macro)
                            .then(
                                if (isNeo) Modifier.neoHardShadow(offset = 2.5.dp, color = Color.Black, cornerRadius = AppSpacing.Tight)
                                else if (isBento) Modifier.shadow(elevation = 2.dp, shape = buttonShape, spotColor = BentoCocoa.copy(alpha = 0.12f))
                                else Modifier
                            )
                            .clip(buttonShape)
                            .background(buttonBg)
                            .then(if (buttonBorder != null) Modifier.border(buttonBorder.width, buttonBorder.brush, buttonShape) else Modifier)
                            .applePressEffect(pressedScale = 0.97f) {
                                soundManager.playSound("click")
                                showLogWeightDialog = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MonitorWeight,
                            contentDescription = "Registra Peso",
                            tint = if (isBento) BentoBerryPink else FoodLabPalette.Emerald,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(AppSpacing.Macro)
                            .then(
                                if (isNeo) Modifier.neoHardShadow(offset = 2.5.dp, color = Color.Black, cornerRadius = AppSpacing.Tight)
                                else if (isBento) Modifier.shadow(elevation = 2.dp, shape = buttonShape, spotColor = BentoCocoa.copy(alpha = 0.12f))
                                else Modifier
                            )
                            .clip(buttonShape)
                            .background(buttonBg)
                            .then(if (buttonBorder != null) Modifier.border(buttonBorder.width, buttonBorder.brush, buttonShape) else Modifier)
                            .applePressEffect(pressedScale = 0.97f) {
                                soundManager.playSound("click")
                                showCustomizationSheet = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Personalizza",
                            tint = if (isBento) BentoCocoa else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        )
        }

        // Scrollable Body
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Micro),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
        ) {
            val isBento = MaterialTheme.isBentoCraft
            val motionAllowed = animatorDurationScale() > 0f
            val pickerRadius = if (isNeo) AppleCornerRadiusSmall else 999.dp
            val pickerShape = when {
                isNeo -> RoundedCornerShape(pickerRadius)
                isBento -> RoundedCornerShape(99.dp)
                else -> RoundedCornerShape(999.dp)
            }
            val pickerInnerRadius = if (isNeo) concentricCornerRadius(pickerRadius, padding = AppSpacing.Micro) else 999.dp
            val pickerBg = if (isBento) BentoSurfaceContainerHigh else FoodLabPalette.CardLow
            val pickerBorder = if (isBento) BorderStroke(1.2.dp, BentoBorder) else if (!isNeo) BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)) else null

            // Timeframe Segmented Picker (7G | 14G | 30G)
            if (isNothing) {
                NothingSegmentedControl(
                    options = listOf("7 GIORNI", "14 GIORNI", "30 GIORNI"),
                    selectedIndex = when (selectedHorizonDays) {
                        7 -> 0
                        14 -> 1
                        else -> 2
                    },
                    onSelect = { idx ->
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        soundManager.playSound("click")
                        viewModel.setHorizonDays(
                            when (idx) {
                                0 -> 7
                                1 -> 14
                                else -> 30
                            }
                        )
                    },
                    modifier = Modifier.defaultMinSize(minHeight = AppSpacing.Macro)
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(pickerShape)
                        .background(pickerBg)
                        .then(if (pickerBorder != null) Modifier.border(pickerBorder.width, pickerBorder.brush, pickerShape) else Modifier)
                        .padding(AppSpacing.Micro),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
                ) {
                    HORIZON_OPTIONS.forEach { (days, label) ->
                        val isSelected = selectedHorizonDays == days
                        val pillShape = if (isBento) RoundedCornerShape(99.dp) else RoundedCornerShape(pickerInnerRadius)
                        val pillBg = if (isSelected) {
                            when {
                                isNeo -> NeoBrutalAmber
                                isBento -> BentoBerryPink
                                else -> Color.White
                            }
                        } else Color.Transparent
                        val pillFg = if (isSelected) {
                            when {
                                isNeo -> Color.Black
                                isBento -> Color.White
                                else -> Color.Black
                            }
                        } else if (isBento) BentoCocoa.copy(alpha = 0.7f) else FoodLabPalette.TextMuted

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = AppSpacing.Macro)
                                .clip(pillShape)
                                .background(pillBg)
                                .then(
                                    if (isSelected && isNeo) Modifier.border(1.5.dp, MaterialTheme.colorScheme.outline, pillShape)
                                    else Modifier
                                )
                                .semantics {
                                    role = Role.Tab
                                    selected = isSelected
                                }
                                .applePressEffect(pressedScale = 0.97f) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    soundManager.playSound("click")
                                    viewModel.setHorizonDays(days)
                                }
                                .padding(vertical = AppSpacing.Tight),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold).tabular,
                                color = pillFg
                            )
                        }
                    }
                }
            }

            // ==========================================
            // 1. APPLE HIGHLIGHTS BENTO (2x2 Grid)
            // ==========================================
            AnimatedContent(
                targetState = selectedHorizonDays,
                transitionSpec = {
                    if (!motionAllowed) {
                        EnterTransition.None togetherWith ExitTransition.None
                    } else {
                        val direction = if (targetState >= initialState) 1 else -1
                        (slideInHorizontally(
                            animationSpec = tween(180, easing = AppleSprings.EaseOut),
                            initialOffsetX = { width -> direction * (width / 12) }
                        ) + fadeIn(tween(180, easing = AppleSprings.EaseOut)))
                            .togetherWith(
                                slideOutHorizontally(
                                    animationSpec = tween(120, easing = AppleSprings.EaseOut),
                                    targetOffsetX = { width -> -direction * (width / 12) }
                                ) + fadeOut(tween(120, easing = AppleSprings.EaseOut))
                            )
                            .using(SizeTransform(clip = false))
                    }
                },
                label = "highlights_timeframe_transition"
            ) { _ ->
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    val calorieDiffLabel = if (!hasLoggedDays) {
                        "Nessun dato"
                    } else if (avgDifference != 0) {
                        if (avgDifference > 0) "-${formatItalianInt(avgDifference)} vs target" else "+${formatItalianInt(-avgDifference)} vs target"
                    } else "A target"
                    AppleHighlightTile(
                        title = "Media Calorie",
                        primaryValue = if (hasLoggedDays) "${formatItalianInt(avgIntake)} kcal" else "-- kcal",
                        subtitle = if (hasLoggedDays) "Target: ${formatItalianInt(avgTarget)} ($calorieDiffLabel)" else "Nessun giorno registrato",
                        icon = Icons.Default.LocalFireDepartment,
                        iconBg = MaterialTheme.macroColors.calories,
                        modifier = Modifier.weight(1f),
                        bentoBg = BentoSurface,
                        bentoTextColor = BentoCocoa,
                        bentoSubtitleColor = BentoCocoa.copy(alpha = 0.70f),
                        bentoIconTint = BentoBerryPink,
                        bentoIconBoxBg = BentoSurfaceContainerHigh
                    )

                    val netLabel = if (!hasLoggedDays) {
                        "-- kcal"
                    } else if (netDifference >= 0) {
                        "-${formatItalianInt(netDifference)} kcal"
                    } else {
                        "+${formatItalianInt(-netDifference)} kcal"
                    }
                    val estKg = kotlin.math.abs(netDifference) / 7700f
                    val estKgStr = String.format(Locale.ITALY, "%.1f", estKg)
                    val netSubtitle = when {
                        !hasLoggedDays -> "Nessun giorno registrato"
                        netDifference > 0 -> "Deficit (~$estKgStr kg)"
                        netDifference < 0 -> "Surplus (~$estKgStr kg)"
                        else -> "In pareggio"
                    }
                    AppleHighlightTile(
                        title = "Bilancio Periodo",
                        primaryValue = netLabel,
                        subtitle = netSubtitle,
                        icon = if (netDifference >= 0) Icons.AutoMirrored.Filled.TrendingDown else Icons.AutoMirrored.Filled.TrendingUp,
                        iconBg = if (!hasLoggedDays) FoodLabPalette.TextMuted else (if (netDifference >= 0) FoodLabPalette.ProteinGreen else FoodLabPalette.CarbsAmber),
                        modifier = Modifier.weight(1f),
                        bentoBg = BentoCocoa,
                        bentoTextColor = Color.White,
                        bentoSubtitleColor = BentoSurfaceContainer.copy(alpha = 0.85f),
                        bentoIconTint = Color.White,
                        bentoIconBoxBg = BentoBerryPink,
                        tintAccent = when {
                            !hasLoggedDays -> null
                            netDifference >= 0 -> FoodLabPalette.ProteinGreen
                            else -> FoodLabPalette.CarbsAmber
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    val stepPct = if (stepGoal > 0) ((todaySteps.toFloat() / stepGoal) * 100).roundToInt() else 0
                    AppleHighlightTile(
                        title = "Passi Oggi",
                        primaryValue = "$todaySteps",
                        subtitle = "$stepPct% dell'obiettivo ($stepGoal)",
                        icon = Icons.AutoMirrored.Filled.DirectionsWalk,
                        iconBg = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f),
                        bentoBg = BentoBerryPink,
                        bentoTextColor = Color.White,
                        bentoSubtitleColor = BentoTintBlush.copy(alpha = 0.90f),
                        bentoIconTint = Color.White,
                        bentoIconBoxBg = BentoCocoa
                    )

                    val weightSubtitle = if (latestWeight > 0f) {
                        "Target: 70.0 kg"
                    } else "Nessun dato registrato"
                    AppleHighlightTile(
                        title = "Peso Attuale",
                        primaryValue = if (latestWeight > 0f) "$latestWeight kg" else "-- kg",
                        subtitle = weightSubtitle,
                        icon = Icons.Default.MonitorWeight,
                        iconBg = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .weight(1f)
                            .applePressEffect(pressedScale = 0.97f) {
                                soundManager.playSound("click")
                                showLogWeightDialog = true
                            },
                        bentoBg = BentoSurface,
                        bentoTextColor = BentoCocoa,
                        bentoSubtitleColor = BentoCocoa.copy(alpha = 0.70f),
                        bentoIconTint = BentoBerryPink,
                        bentoIconBoxBg = BentoSurfaceContainerHigh
                    )
                }
            }
            }

            // ==========================================
            // 2. UNIFIED INTERACTIVE CHART (Calories & Macros)
            // ==========================================
            chartVisibility(visible = showCalorieChart) {
                UnifiedIntakeExplorerCard(
                    dailyIntakes = dailyIntakes,
                    targetCalories = defaultTargetCalories,
                    targetProtein = defaultTargetProtein,
                    targetCarbs = defaultTargetCarbs,
                    targetFat = defaultTargetFat
                )
            }

            // ==========================================
            // 3. MACRO DISTRIBUTION & DAILY AVERAGES
            // ==========================================
            chartVisibility(visible = showMacroBreakdown) {
                MacroDistributionCard(
                    avgProtein = avgProtein,
                    avgCarbs = avgCarbs,
                    avgFat = avgFat,
                    todayProtein = todayProtein,
                    todayCarbs = todayCarbs,
                    todayFat = todayFat,
                    targetProtein = defaultTargetProtein,
                    targetCarbs = defaultTargetCarbs,
                    targetFat = defaultTargetFat
                )
            }

            // ==========================================
            // 4. MEAL CONSISTENCY & STREAK
            // ==========================================
            chartVisibility(visible = showStreakCard) {
                ConsistencyStreakCard(
                    last7Days = uiState.last7DaysConsistency,
                    loggedCount = uiState.loggedConsistencyCount
                )
            }

            // ==========================================
            // 5. WEIGHT PROGRESSION (Apple Health Curve)
            // ==========================================
            chartVisibility(visible = showWeightChart) {
                AppleWeightProgressionCard(
                    sortedWeights = sortedWeights,
                    targetWeightKg = 70.0f,
                    onLogWeightClick = { showLogWeightDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(140.dp))
        }
    }
}

@Composable
private fun UnifiedIntakeExplorerCard(
    dailyIntakes: List<AnalyticsDayData>,
    targetCalories: Int,
    targetProtein: Int,
    targetCarbs: Int,
    targetFat: Int
) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val motionAllowed = animatorDurationScale() > 0f
    var selectedMetric by remember { mutableStateOf(ChartMetricMode.CALORIES) }
    var selectedDayIndex by remember { mutableStateOf<Int?>(null) }

    AnalyticsCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.Default),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
        ) {
            // Header Row: Title & Subtitle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Andamento Nutrizionale",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = if (isNeo) FontWeight.Black else FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        "Tocca una barra per i dettagli",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Sub-Metric Segmented Selector (Calorie | Proteine | Carbo | Grassi) - Fully Responsive
            val metricOuterRadius = if (isNeo) AppSpacing.Tight else 999.dp
            val metricInnerRadius = if (isNeo) concentricCornerRadius(AppSpacing.Tight, padding = AppSpacing.Micro) else 999.dp
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(metricOuterRadius))
                    .background(if (isNeo) MaterialTheme.colorScheme.surfaceContainerHigh else FoodLabPalette.CardLow)
                    .then(
                        if (!isNeo) Modifier.border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(metricOuterRadius))
                        else Modifier
                    )
                    .padding(AppSpacing.Micro),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
            ) {
                ChartMetricMode.values().forEach { mode ->
                    val isSel = mode == selectedMetric
                    val bg = if (isSel) {
                        if (isNeo) NeoBrutalAmber else Color.White
                    } else Color.Transparent
                    val fg = if (isSel) {
                        if (isNeo) Color.Black else Color.Black
                    } else FoodLabPalette.TextMuted

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = AppSpacing.Macro)
                            .clip(RoundedCornerShape(metricInnerRadius))
                            .background(bg)
                            .then(
                                if (isSel && isNeo) Modifier.border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(metricInnerRadius))
                                else Modifier
                            )
                            .semantics {
                                role = Role.Tab
                                selected = isSel
                            }
                            .applePressEffect(pressedScale = 0.97f) {
                                selectedMetric = mode
                                selectedDayIndex = null
                            }
                            .padding(vertical = AppSpacing.Tight),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = fg,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // Target & Selected Day Info Banner
            val inspectedDay = selectedDayIndex?.let { dailyIntakes.getOrNull(it) } ?: dailyIntakes.lastOrNull()
            val (_, targetVal, _, metricColor) = when (selectedMetric) {
                ChartMetricMode.CALORIES -> Quad(
                    inspectedDay?.intake?.toFloat() ?: 0f,
                    (inspectedDay?.target ?: targetCalories).toFloat(),
                    "kcal",
                    MaterialTheme.macroColors.calories
                )
                ChartMetricMode.PROTEIN -> Quad(
                    inspectedDay?.protein ?: 0f,
                    targetProtein.toFloat(),
                    "g",
                    MaterialTheme.macroColors.protein
                )
                ChartMetricMode.CARBS -> Quad(
                    inspectedDay?.carbs ?: 0f,
                    targetCarbs.toFloat(),
                    "g",
                    MaterialTheme.macroColors.carbs
                )
                ChartMetricMode.FAT -> Quad(
                    inspectedDay?.fat ?: 0f,
                    targetFat.toFloat(),
                    "g",
                    MaterialTheme.macroColors.fat
                )
            }

            Surface(
                color = if (isNeo) NeoBrutalSurface else FoodLabPalette.CardLow,
                shape = if (isNeo) RoundedCornerShape(AppSpacing.Tight) else RoundedCornerShape(14.dp),
                border = if (isNeo) BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline) else BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = selectedMetric,
                    transitionSpec = {
                        if (!motionAllowed) {
                            EnterTransition.None togetherWith ExitTransition.None
                        } else {
                            val direction = if (targetState.ordinal >= initialState.ordinal) 1 else -1
                            (slideInHorizontally(
                                animationSpec = tween(160, easing = AppleSprings.EaseOut),
                                initialOffsetX = { width -> direction * (width / 10) }
                            ) + fadeIn(tween(160, easing = AppleSprings.EaseOut)))
                                .togetherWith(
                                    slideOutHorizontally(
                                        animationSpec = tween(100, easing = AppleSprings.EaseOut),
                                        targetOffsetX = { width -> -direction * (width / 10) }
                                    ) + fadeOut(tween(100, easing = AppleSprings.EaseOut))
                                )
                                .using(SizeTransform(clip = false))
                        }
                    },
                    label = "chart_metric_banner_transition"
                ) { metricMode ->
                    val (bannerVal, bannerTarget, bannerUnit, bannerColor) = when (metricMode) {
                        ChartMetricMode.CALORIES -> Quad(
                            inspectedDay?.intake?.toFloat() ?: 0f,
                            (inspectedDay?.target ?: targetCalories).toFloat(),
                            "kcal",
                            MaterialTheme.macroColors.calories
                        )
                        ChartMetricMode.PROTEIN -> Quad(
                            inspectedDay?.protein ?: 0f,
                            targetProtein.toFloat(),
                            "g",
                            MaterialTheme.macroColors.protein
                        )
                        ChartMetricMode.CARBS -> Quad(
                            inspectedDay?.carbs ?: 0f,
                            targetCarbs.toFloat(),
                            "g",
                            MaterialTheme.macroColors.carbs
                        )
                        ChartMetricMode.FAT -> Quad(
                            inspectedDay?.fat ?: 0f,
                            targetFat.toFloat(),
                            "g",
                            MaterialTheme.macroColors.fat
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro / 2)) {
                            Text(
                                text = inspectedDay?.let { "${it.dayLabel} · ${it.date.takeLast(5)}" } ?: "Oggi",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold).tabular,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            val delta = bannerVal - bannerTarget
                            val deltaStr = if (delta >= 0) "+${delta.roundToInt()}" else "${delta.roundToInt()}"
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
                            ) {
                                Text(
                                    text = "${bannerVal.roundToInt()} $bannerUnit",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold).tabular,
                                    color = bannerColor
                                )
                                Text(
                                    text = "($deltaStr vs target)",
                                    style = MaterialTheme.typography.labelSmall.tabular,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            shape = RoundedCornerShape(AppSpacing.Tight)
                        ) {
                            Text(
                                text = "Target ${bannerTarget.roundToInt()} $bannerUnit",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                ).tabular,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = AppSpacing.Tight, vertical = AppSpacing.Micro)
                            )
                        }
                    }
                }
            }

            // Interactive Bar Chart (cached draw allocations)
            val textMeasurer = rememberTextMeasurer()
            val onSurface = MaterialTheme.colorScheme.onSurface
            val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
            val itemCount = dailyIntakes.size.coerceAtLeast(1)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .pointerInput(dailyIntakes, selectedMetric) {
                        detectTapGestures { offset ->
                            val stepX = size.width / itemCount
                            val idx = (offset.x / stepX).toInt().coerceIn(0, itemCount - 1)
                            selectedDayIndex = idx
                        }
                    }
                    .drawWithCache {
                        val canvasWidth = size.width
                        val canvasHeight = size.height
                        val bottomLabelHeight = 22.dp.toPx()
                        val topLabelHeight = 16.dp.toPx()
                        val chartHeight = canvasHeight - bottomLabelHeight - topLabelHeight

                        val maxVal = maxOf(
                            targetVal * 1.25f,
                            (dailyIntakes.maxOfOrNull {
                                when (selectedMetric) {
                                    ChartMetricMode.CALORIES -> maxOf(it.intake.toFloat(), it.target.toFloat())
                                    ChartMetricMode.PROTEIN -> it.protein
                                    ChartMetricMode.CARBS -> it.carbs
                                    ChartMetricMode.FAT -> it.fat
                                }
                            } ?: targetVal) * 1.15f
                        ).coerceAtLeast(10f)

                        val stepX = canvasWidth / itemCount
                        val barWidth = (stepX * 0.50f).coerceIn(12.dp.toPx(), 32.dp.toPx())
                        val barCornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                        val baselineCornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                        val targetY = topLabelHeight + chartHeight * (1f - (targetVal / maxVal))
                        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
                        val targetStrokeWidth = 1.5.dp.toPx()
                        val neoStroke = Stroke(width = 1.5.dp.toPx())
                        val minBarHeight = 4.dp.toPx()
                        val baselineHeight = 3.dp.toPx()
                        val labelY = canvasHeight - bottomLabelHeight + 4.dp.toPx()
                        val targetLineColor = onSurfaceVariant.copy(alpha = 0.5f)
                        val selectedTrackColor = onSurfaceVariant.copy(alpha = 0.22f)
                        val defaultTrackColor = onSurfaceVariant.copy(alpha = 0.08f)
                        val selectedBarColor = if (isNeo) NeoBrutalAmber else metricColor
                        val defaultBarColor = metricColor.copy(alpha = 0.85f)
                        val baselineColor = onSurfaceVariant.copy(alpha = 0.20f)
                        val labelLayouts = Array(dailyIntakes.size) { index ->
                            val dayData = dailyIntakes[index]
                            val dayLabel = dayData.dayLabel.ifEmpty { dayData.date.takeLast(2) }
                            val isSelected = selectedDayIndex == index
                            textMeasurer.measure(
                                text = dayLabel,
                                style = TextStyle(
                                    fontSize = 11.sp,
                                    color = if (isSelected) onSurface else onSurfaceVariant,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ).tabular
                            )
                        }

                        onDrawBehind {
                            drawLine(
                                color = targetLineColor,
                                start = Offset(0f, targetY),
                                end = Offset(canvasWidth, targetY),
                                strokeWidth = targetStrokeWidth,
                                pathEffect = dashEffect
                            )

                            for (index in dailyIntakes.indices) {
                                val dayData = dailyIntakes[index]
                                val centerX = stepX * index + stepX / 2f
                                val dayValue = when (selectedMetric) {
                                    ChartMetricMode.CALORIES -> dayData.intake.toFloat()
                                    ChartMetricMode.PROTEIN -> dayData.protein
                                    ChartMetricMode.CARBS -> dayData.carbs
                                    ChartMetricMode.FAT -> dayData.fat
                                }
                                val isSelected = selectedDayIndex == index

                                drawRoundRect(
                                    color = if (isSelected) selectedTrackColor else defaultTrackColor,
                                    topLeft = Offset(centerX - barWidth / 2f, topLabelHeight),
                                    size = Size(barWidth, chartHeight),
                                    cornerRadius = barCornerRadius
                                )

                                if (dayValue > 0f) {
                                    val barHeight = ((dayValue / maxVal) * chartHeight).coerceIn(minBarHeight, chartHeight)
                                    val barTopY = topLabelHeight + (chartHeight - barHeight)

                                    drawRoundRect(
                                        color = if (isSelected) selectedBarColor else defaultBarColor,
                                        topLeft = Offset(centerX - barWidth / 2f, barTopY),
                                        size = Size(barWidth, barHeight),
                                        cornerRadius = barCornerRadius
                                    )

                                    if (isNeo) {
                                        drawRoundRect(
                                            color = Color.Black,
                                            topLeft = Offset(centerX - barWidth / 2f, barTopY),
                                            size = Size(barWidth, barHeight),
                                            cornerRadius = barCornerRadius,
                                            style = neoStroke
                                        )
                                    }
                                } else {
                                    drawRoundRect(
                                        color = baselineColor,
                                        topLeft = Offset(centerX - barWidth / 2f, topLabelHeight + chartHeight - baselineHeight),
                                        size = Size(barWidth, baselineHeight),
                                        cornerRadius = baselineCornerRadius
                                    )
                                }

                                val labelLayout = labelLayouts[index]
                                drawText(
                                    textLayoutResult = labelLayout,
                                    topLeft = Offset(centerX - labelLayout.size.width / 2f, labelY)
                                )
                            }
                        }
                    }
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun MacroDistributionCard(
    avgProtein: Float,
    avgCarbs: Float,
    avgFat: Float,
    todayProtein: Float,
    todayCarbs: Float,
    todayFat: Float,
    targetProtein: Int,
    targetCarbs: Int,
    targetFat: Int
) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val proteinCals = todayProtein * 4f
    val carbsCals = todayCarbs * 4f
    val fatCals = todayFat * 9f
    val totalCals = (proteinCals + carbsCals + fatCals).coerceAtLeast(1f)

    val proteinPct = (proteinCals / totalCals * 100).toInt()
    val carbsPct = (carbsCals / totalCals * 100).toInt()
    val fatPct = (fatCals / totalCals * 100).toInt()

    AnalyticsCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.Default),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Distribuzione Macronutrienti",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (isNeo) FontWeight.Black else FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    "Oggi vs Media",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Proportional Ratio Bar
            if (todayProtein > 0f || todayCarbs > 0f || todayFat > 0f) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(AppSpacing.Default)
                        .clip(RoundedCornerShape(AppSpacing.Tight))
                        .background(if (isNeo) MaterialTheme.colorScheme.surfaceContainerHigh else Color.White.copy(alpha = 0.12f)),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
                ) {
                    Box(modifier = Modifier.weight(carbsPct.coerceAtLeast(1).toFloat()).fillMaxHeight().background(MaterialTheme.macroColors.carbs))
                    Box(modifier = Modifier.weight(proteinPct.coerceAtLeast(1).toFloat()).fillMaxHeight().background(MaterialTheme.macroColors.protein))
                    Box(modifier = Modifier.weight(fatPct.coerceAtLeast(1).toFloat()).fillMaxHeight().background(MaterialTheme.macroColors.fat))
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(AppSpacing.Default)
                        .clip(RoundedCornerShape(AppSpacing.Tight))
                        .background(if (isNeo) MaterialTheme.colorScheme.surfaceContainerHigh else Color.White.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Nessun pasto registrato oggi",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 3 Macro Detail Columns - Equal Responsive Width
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MacroStatColumn(
                    name = "Carboidrati",
                    pct = "$carbsPct%",
                    today = "${todayCarbs.roundToInt()}g",
                    avg = "Media: ${avgCarbs.roundToInt()}g",
                    target = "Target: ${targetCarbs}g",
                    color = MaterialTheme.macroColors.carbs,
                    modifier = Modifier.weight(1f)
                )
                MacroStatColumn(
                    name = "Proteine",
                    pct = "$proteinPct%",
                    today = "${todayProtein.roundToInt()}g",
                    avg = "Media: ${avgProtein.roundToInt()}g",
                    target = "Target: ${targetProtein}g",
                    color = MaterialTheme.macroColors.protein,
                    modifier = Modifier.weight(1f)
                )
                MacroStatColumn(
                    name = "Grassi",
                    pct = "$fatPct%",
                    today = "${todayFat.roundToInt()}g",
                    avg = "Media: ${avgFat.roundToInt()}g",
                    target = "Target: ${targetFat}g",
                    color = MaterialTheme.macroColors.fat,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MacroStatColumn(
    name: String,
    pct: String,
    today: String,
    avg: String,
    target: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
        ) {
            Box(modifier = Modifier.size(AppSpacing.Tight).clip(CircleShape).background(color))
            Text(
                name,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            today,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold).tabular,
            color = color,
            maxLines = 1
        )
        Text(
            pct,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp).tabular,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            avg,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp).tabular,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ConsistencyStreakCard(
    last7Days: List<AnalyticsConsistencyDay>,
    loggedCount: Int
) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val isNothing = MaterialTheme.isNothingOs
    val streakSuccessColor = FoodLabPalette.ProteinGreen
    val streakWarnColor = FoodLabPalette.CarbsAmber
    val streakAccent = if (loggedCount >= 5) streakSuccessColor else streakWarnColor

    AnalyticsCard(
        containerColor = tintedSurfaceColor(streakAccent, FoodLabPalette.CardDark, 0.09f),
        borderStroke = tintedBorderStroke(streakAccent, 0.24f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.Default),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Costanza Pasti Settimanale",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = if (isNeo) FontWeight.Black else FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        "$loggedCount su 7 giorni registrati",
                        style = MaterialTheme.typography.labelSmall.tabular,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    color = (if (loggedCount >= 5) streakSuccessColor else streakWarnColor).copy(alpha = 0.15f),
                    shape = RoundedCornerShape(AppSpacing.Tight)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = AppSpacing.Tight, vertical = AppSpacing.Micro),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
                    ) {
                        Text(
                            text = if (loggedCount >= 5) "🔥 In Costanza" else "⚡ Da Migliorare",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (loggedCount >= 5) streakSuccessColor else streakWarnColor
                        )
                    }
                }
            }

            // 7 Days Pill Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                last7Days.forEach { day ->
                    val isLogged = day.mealCount > 0
                    val dayLabel = day.dayLabel

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(AppSpacing.Section)
                                .clip(CircleShape)
                                .background(
                                    if (isLogged) streakSuccessColor else MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                                .then(
                                    if (isNeo) Modifier.border(1.5.dp, Color.Black, CircleShape) else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isLogged) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    tint = if (isNothing) NothingBlack else Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Text("-", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text(
                            dayLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp).tabular,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppleWeightProgressionCard(
    sortedWeights: List<WeightLog>,
    targetWeightKg: Float = 70.0f,
    onLogWeightClick: () -> Unit
) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val primaryAccent = MaterialTheme.colorScheme.primary
    val targetAccent = MaterialTheme.colorScheme.tertiary
    val dotCenterColor = MaterialTheme.colorScheme.surface

    AnalyticsCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.Default),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Progressione Peso Corporeo",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = if (isNeo) FontWeight.Black else FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.semantics { heading() }
                    )
                    sortedWeights.lastOrNull()?.let { last ->
                        val diff = last.weightKg - targetWeightKg
                        val diffStr = if (diff > 0) "+%.1f kg vs target".format(diff) else "%.1f kg vs target".format(diff)
                        Text(
                            text = "Ultimo: ${last.weightKg} kg ($diffStr)",
                            style = MaterialTheme.typography.labelSmall.tabular,
                            color = primaryAccent
                        )
                    }
                }

                Button(
                    onClick = onLogWeightClick,
                    shape = RoundedCornerShape(AppSpacing.Tight),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isNeo) NeoBrutalAmber else primaryAccent,
                        contentColor = if (isNeo) Color.Black else MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = AppSpacing.Macro)
                        .applePressEffect(pressedScale = 0.97f),
                    contentPadding = PaddingValues(horizontal = AppSpacing.Default, vertical = AppSpacing.Micro)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(AppSpacing.Micro))
                    Text("Registra", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                }
            }

            if (sortedWeights.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(AppleCornerRadiusSmall))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Nessuna pesata registrata. Premi '+ Registra' per iniziare.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                val textMeasurer = rememberTextMeasurer()
                val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
                val fillPath = remember { Path() }
                val linePath = remember { Path() }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .drawWithCache {
                            val canvasWidth = size.width
                            val canvasHeight = size.height
                            val paddingX = AppSpacing.Medium.toPx()
                            val paddingTop = AppSpacing.Medium.toPx()
                            val paddingBottom = AppSpacing.Medium.toPx()
                            val chartHeight = canvasHeight - paddingTop - paddingBottom
                            val chartWidth = canvasWidth - 2 * paddingX

                            var minWeightVal = targetWeightKg
                            var maxWeightVal = targetWeightKg
                            for (idx in sortedWeights.indices) {
                                val w = sortedWeights[idx].weightKg
                                if (w < minWeightVal) minWeightVal = w
                                if (w > maxWeightVal) maxWeightVal = w
                            }
                            val minW = minWeightVal - 1.5f
                            val maxW = maxWeightVal + 1.5f
                            val rangeW = (maxW - minW).coerceAtLeast(0.5f)

                            val targetY = paddingTop + chartHeight * (1f - (targetWeightKg - minW) / rangeW)
                            val targetColor = targetAccent.copy(alpha = 0.6f)
                            val targetStrokeWidth = 1.5.dp.toPx()
                            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                            val lineStroke = Stroke(width = 3.dp.toPx())
                            val outerRadius = 4.5.dp.toPx()
                            val innerRadius = 2.dp.toPx()
                            val labelGap = AppSpacing.Micro.toPx()
                            val fillBrush = Brush.verticalGradient(
                                colors = listOf(primaryAccent.copy(alpha = 0.35f), primaryAccent.copy(alpha = 0.03f)),
                                startY = paddingTop,
                                endY = paddingTop + chartHeight
                            )

                            val count = sortedWeights.size
                            val points = Array(count) { idx ->
                                val ratioX = if (count > 1) idx.toFloat() / (count - 1) else 0.5f
                                val x = paddingX + ratioX * chartWidth
                                val y = paddingTop + chartHeight * (1f - (sortedWeights[idx].weightKg - minW) / rangeW)
                                Offset(x, y)
                            }

                            fillPath.rewind()
                            linePath.rewind()
                            if (points.isNotEmpty()) {
                                val firstPt = points[0]
                                val lastPt = points[count - 1]
                                fillPath.moveTo(firstPt.x, paddingTop + chartHeight)
                                for (i in points.indices) {
                                    fillPath.lineTo(points[i].x, points[i].y)
                                }
                                fillPath.lineTo(lastPt.x, paddingTop + chartHeight)
                                fillPath.close()

                                linePath.moveTo(firstPt.x, firstPt.y)
                                for (i in points.indices) {
                                    linePath.lineTo(points[i].x, points[i].y)
                                }
                            }

                            val labelStyle = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = onSurfaceVariant).tabular
                            val labelLayouts = Array(count) { i ->
                                if (i == 0 || i == count - 1 || count <= 5) {
                                    textMeasurer.measure("${sortedWeights[i].weightKg}", labelStyle)
                                } else {
                                    null
                                }
                            }

                            onDrawBehind {
                                drawLine(
                                    color = targetColor,
                                    start = Offset(0f, targetY),
                                    end = Offset(canvasWidth, targetY),
                                    strokeWidth = targetStrokeWidth,
                                    pathEffect = dashEffect
                                )

                                if (points.isNotEmpty()) {
                                    drawPath(path = fillPath, brush = fillBrush)
                                    drawPath(path = linePath, color = primaryAccent, style = lineStroke)

                                    for (i in points.indices) {
                                        val pt = points[i]
                                        drawCircle(color = primaryAccent, radius = outerRadius, center = pt)
                                        drawCircle(color = dotCenterColor, radius = innerRadius, center = pt)
                                        val l = labelLayouts[i]
                                        if (l != null) {
                                            drawText(
                                                l,
                                                topLeft = Offset(
                                                    pt.x - l.size.width / 2f,
                                                    (pt.y - l.size.height - labelGap).coerceAtLeast(0f)
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomizationBottomSheet(
    onDismiss: () -> Unit,
    prefsManager: com.example.util.PreferencesManager
) {
    val showCalorieChart by prefsManager.showCalorieChart.collectAsStateWithLifecycle()
    val showMacroBreakdown by prefsManager.showMacroBreakdown.collectAsStateWithLifecycle()
    val showWeightChart by prefsManager.showWeightChart.collectAsStateWithLifecycle()
    val showStreakCard by prefsManager.showStreakCard.collectAsStateWithLifecycle()

    val isNothing = MaterialTheme.isNothingOs
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = if (isNothing) NothingSurface else FoodLabPalette.CardElevated,
        contentColor = if (isNothing) NothingTextDisplay else Color.White,
        scrimColor = if (isNothing) NothingModalScrim else BottomSheetDefaults.ScrimColor,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        dragHandle = {
            if (isNothing) {
                BottomSheetDefaults.DragHandle()
            } else {
                Box(modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)) {
                    FoodLabSheetHandle()
                }
            }
        },
        shape = RoundedCornerShape(topStart = if (isNothing) NothingCornerRadiusModal else AppleCornerRadiusCard, topEnd = if (isNothing) NothingCornerRadiusModal else AppleCornerRadiusCard)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .safeBottomInsetPadding(extra = AppSpacing.Default, includeIme = true)
                .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
        ) {
            if (isNothing) {
                NothingBottomSheetHeader(
                    title = "MODULI STATISTICHE",
                    subtitle = "VISIBILITÀ CARD",
                    onClose = onDismiss
                )
            } else {
                Text(
                    "Personalizza Statistiche",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    "Attiva o disattiva i moduli visibili nella schermata.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val items = listOf(
                Triple("Grafico Nutrizionale", "show_calorie_chart", showCalorieChart),
                Triple("Ripartizione Macro", "show_macro_breakdown", showMacroBreakdown),
                Triple("Progressione Peso", "show_weight_chart", showWeightChart),
                Triple("Costanza & Pasti", "show_streak_card", showStreakCard)
            )

            items.forEach { (label, key, checked) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = AppSpacing.Macro)
                        .clip(RoundedCornerShape(if (isNothing) NothingCornerRadiusCompact else AppleCornerRadiusSmall))
                        .background(if (isNothing) NothingSurfaceRaised else FoodLabPalette.CardLow)
                        .border(
                            1.dp,
                            if (isNothing) NothingBorderVisible else Color.White.copy(alpha = 0.08f),
                            RoundedCornerShape(if (isNothing) NothingCornerRadiusCompact else AppleCornerRadiusSmall)
                        )
                        .toggleable(
                            value = checked,
                            role = Role.Switch,
                            onValueChange = { prefsManager.setCardVisibility(key, it) }
                        )
                        .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (isNothing) label.uppercase() else label,
                        style = if (isNothing) NothingTypeScale.Label.copy(color = NothingTextDisplay) else MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isNothing) NothingTextDisplay else Color.White
                    )
                    if (isNothing) {
                        NothingSwitch(
                            checked = checked,
                            onCheckedChange = null
                        )
                    } else {
                        Switch(
                            checked = checked,
                            onCheckedChange = null,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = FoodLabPalette.Emerald,
                                uncheckedThumbColor = Color(0xFFD1D1D6),
                                uncheckedTrackColor = Color(0xFF2C2C2E),
                                uncheckedBorderColor = Color.White.copy(alpha = 0.16f)
                            ),
                            modifier = Modifier.defaultMinSize(minWidth = AppSpacing.Macro, minHeight = AppSpacing.Macro)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(AppSpacing.Default))
        }
    }
}
