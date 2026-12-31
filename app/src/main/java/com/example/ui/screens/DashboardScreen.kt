package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.MealEntry
import com.example.ui.DashboardViewModel
import com.example.ui.SessionManager
import com.example.util.LocalPreferencesManager
import com.example.util.LocalSoundManager
import com.example.util.MealTypes
import com.example.util.StepCounterStore
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import com.example.ui.theme.FoodLabPalette
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.ui.foundation.AppleSprings
import com.example.ui.foundation.animatorDurationScale
import com.example.ui.theme.AppSpacing
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoCocoa
import com.example.ui.theme.BentoSurface
import com.example.ui.theme.NothingBorderVisible
import com.example.ui.theme.NothingInlineStatus
import com.example.ui.theme.NothingMotion
import com.example.ui.theme.NothingPillShape
import com.example.ui.theme.NothingRed
import com.example.ui.theme.NothingSurface
import com.example.ui.theme.NothingSurfaceRaised
import com.example.ui.theme.NothingTextDisplay
import com.example.ui.theme.isBentoCraft
import com.example.ui.theme.isNeoBrutalist
import com.example.ui.theme.isNothingOs
import androidx.compose.foundation.border
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class NutritionSummary(
    val calories: Int,
    val protein: Float,
    val carbs: Float,
    val fat: Float,
    val mealsByType: Map<String, List<MealEntry>>
)

private const val BASE_PAGE_INDEX = 5000
private const val TOTAL_PAGES = 10000

internal fun daysBetween(fromDate: String, toDate: String): Int {
    return try {
        java.time.temporal.ChronoUnit.DAYS.between(
            java.time.LocalDate.parse(fromDate),
            java.time.LocalDate.parse(toDate)
        ).toInt()
    } catch (_: Exception) {
        0
    }
}

private fun dateForPageIndex(pageIndex: Int, referenceDate: String): String {
    val diffDays = BASE_PAGE_INDEX - pageIndex
    return SessionManager.getPreviousDay(referenceDate, diffDays)
}

private fun pageIndexForDate(date: String, referenceDate: String): Int {
    val daysDiff = daysBetween(date, referenceDate)
    return (BASE_PAGE_INDEX - daysDiff).coerceIn(0, TOTAL_PAGES - 1)
}

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    pedometerViewModel: com.example.ui.PedometerViewModel,
    currentDate: String,
    onDateChange: (String) -> Unit,
    onNavigateToSearch: (String) -> Unit
) {
    LaunchedEffect(currentDate) { viewModel.setDate(currentDate) }
    val dailyTarget by viewModel.dailyTarget.collectAsStateWithLifecycle()
    val allTargets by viewModel.allTargets.collectAsStateWithLifecycle()
    val allMeals by viewModel.allMealsHistory.collectAsStateWithLifecycle()
    val mealsByDate by viewModel.mealsByDate.collectAsStateWithLifecycle()
    val streakCount by viewModel.streakCount.collectAsStateWithLifecycle()
    val latestWeight by viewModel.latestWeight.collectAsStateWithLifecycle()
    val favoriteFoods by viewModel.favoriteFoods.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val soundManager = LocalSoundManager.current
    val preferencesManager = LocalPreferencesManager.current
    val syncStepsEnabled by preferencesManager.syncSteps.collectAsStateWithLifecycle()
    val stepGoal by preferencesManager.stepGoal.collectAsStateWithLifecycle()
    val currentLiveSteps by pedometerViewModel.steps.collectAsStateWithLifecycle()

    val haptic = LocalHapticFeedback.current
    val today by viewModel.todayDate.collectAsStateWithLifecycle()

    var mealToEditId by rememberSaveable { mutableStateOf<Int?>(null) }
    val mealToEdit = remember(mealToEditId, allMeals) {
        mealToEditId?.let { id -> allMeals.firstOrNull { it.id == id } }
    }
    var showWeightDialog by rememberSaveable { mutableStateOf(false) }
    var showStreakCalendarDialog by rememberSaveable { mutableStateOf(false) }
    var showStepOptionsDialog by rememberSaveable { mutableStateOf(false) }
    val isNothing = MaterialTheme.isNothingOs
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    var inlineStatusMessage by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    var undoSnackbarJob by remember { mutableStateOf<Job?>(null) }

    LaunchedEffect(inlineStatusMessage) {
        if (inlineStatusMessage != null) {
            delay(1800)
            inlineStatusMessage = null
        }
    }

    var hasActivityPermission by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasActivityPermission = granted
        if (granted) {
            pedometerViewModel.startTracking()
            pedometerViewModel.refresh()
        }
    }

    val coroutineScope = rememberCoroutineScope()
    val dragDropState = rememberMealDragDropState()

    val hasActiveOverlay = dragDropState.isDragging ||
        showWeightDialog ||
        showStreakCalendarDialog ||
        showStepOptionsDialog ||
        mealToEdit != null

    // Intercept Back only when an overlay or drag is active so Android 13+ Predictive Back works at root
    BackHandler(enabled = hasActiveOverlay) {
        soundManager.playSound("click")
        when {
            dragDropState.isDragging -> dragDropState.onDragCancel()
            mealToEdit != null -> mealToEditId = null
            showWeightDialog -> showWeightDialog = false
            showStreakCalendarDialog -> showStreakCalendarDialog = false
            showStepOptionsDialog -> showStepOptionsDialog = false
        }
    }

    val onDeleteMealWithUndo: (MealEntry) -> Unit = { deletedMeal ->
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        viewModel.deleteMealEntry(deletedMeal.id)
        undoSnackbarJob?.cancel()
        undoSnackbarJob = coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = "Pasto rimosso",
                actionLabel = "Annulla",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                soundManager.playSound("click")
                viewModel.updateMealEntry(deletedMeal.copy(id = 0))
            }
        }
    }
    var lastKnownToday by remember { mutableStateOf(today) }
    val initialPage = remember { pageIndexForDate(currentDate, today) }
    val pagerState = rememberPagerState(initialPage = initialPage) { TOTAL_PAGES }

    // When the day rolls over (e.g. at midnight), keep user on today if they were on today
    LaunchedEffect(today) {
        if (today != lastKnownToday) {
            val wasOnToday = (currentDate == lastKnownToday)
            lastKnownToday = today
            if (wasOnToday) {
                onDateChange(today)
                try {
                    pagerState.scrollToPage(BASE_PAGE_INDEX)
                } catch (_: Exception) {}
            }
        }
    }

    val motionAllowed = animatorDurationScale() > 0f

    // Synchronize pager when currentDate changes externally (e.g. from top date picker)
    LaunchedEffect(currentDate, today, motionAllowed) {
        val targetPage = pageIndexForDate(currentDate, today)
        if (!pagerState.isScrollInProgress && pagerState.currentPage != targetPage) {
            try {
                if (motionAllowed) {
                    if (isNothing) {
                        pagerState.animateScrollToPage(
                            targetPage,
                            animationSpec = tween(NothingMotion.TransitionDurationMs, easing = NothingMotion.EaseOut)
                        )
                    } else {
                        pagerState.animateScrollToPage(targetPage, animationSpec = AppleSprings.DefaultFloat)
                    }
                } else {
                    pagerState.scrollToPage(targetPage)
                }
            } catch (_: Exception) {}
        }
    }

    val currentSelectedDate by rememberUpdatedState(currentDate)

    // Synchronize currentDate when pager settles on a new page
    LaunchedEffect(pagerState, today) {
        snapshotFlow { pagerState.settledPage }.collect { settledPage ->
            val pageDate = dateForPageIndex(settledPage, today)
            if (pageDate != currentSelectedDate) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                soundManager.playSound("click")
                onDateChange(pageDate)
            }
        }
    }

    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val screenHeightPx = with(density) { configuration.screenHeightDp.dp.toPx() }
    var dashboardTopLeftInRoot by remember { mutableStateOf(Offset.Zero) }
    val listStates = remember { mutableMapOf<Int, LazyListState>() }

    DisposableEffect(Unit) {
        onDispose {
            dragDropState.onDragCancel()
        }
    }

    LaunchedEffect(isNothing) {
        dragDropState.onDropListener = { meal, targetType ->
            viewModel.moveMealToType(meal, targetType)
            soundManager.playSound("click")
            if (isNothing) {
                inlineStatusMessage = "MOVED -> ${MealTypes.displayName(targetType)}"
            } else {
                android.widget.Toast.makeText(
                    context,
                    "${meal.foodName} spostato in ${MealTypes.displayName(targetType).lowercase()}",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    LaunchedEffect(dragDropState.isDragging) {
        if (!dragDropState.isDragging) return@LaunchedEffect
        while (dragDropState.isDragging) {
            val y = dragDropState.dragPosition.y - dashboardTopLeftInRoot.y
            if (y > 0f) {
                val topThreshold = 180f
                val bottomThreshold = screenHeightPx - 240f
                val activeListState = listStates[pagerState.currentPage]
                if (activeListState != null) {
                    if (y < topThreshold) {
                        val factor = ((topThreshold - y) / topThreshold).coerceIn(0f, 1f)
                        activeListState.scrollBy(-14f * factor)
                    } else if (y > bottomThreshold) {
                        val factor = ((y - bottomThreshold) / 240f).coerceIn(0f, 1f)
                        activeListState.scrollBy(14f * factor)
                    }
                }
            }
            delay(16)
        }
    }

    val headerWeightLabel = remember(latestWeight) {
        latestWeight?.let {
            String.format(Locale.ITALY, "%.1f kg", it.weightKg)
        } ?: "+ Peso"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onPlaced { coords ->
                dashboardTopLeftInRoot = coords.positionInRoot()
            }
            .background(MaterialTheme.colorScheme.background)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        FoodLabPalette.Emerald.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(900f, 220f),
                    radius = 950f
                )
            )
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        FoodLabPalette.FatCyan.copy(alpha = 0.09f),
                        Color.Transparent
                    ),
                    center = Offset(120f, 120f),
                    radius = 780f
                )
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // 1. Frameless 1C-1 Header + 5-day Pill Rail
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.Default, vertical = 2.dp)
            ) {
                HorizontalDatePicker(
                    currentDate = currentDate,
                    today = today,
                    streakCount = streakCount,
                    weightText = headerWeightLabel,
                    onWeightClick = { showWeightDialog = true },
                    onOpenStreakCalendar = { showStreakCalendarDialog = true },
                    onDateChange = { selectedDate ->
                        onDateChange(selectedDate)
                    }
                )
            }

            // 2. Interactive Real-Time Horizontal Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                userScrollEnabled = !dragDropState.isDragging,
                beyondViewportPageCount = 1
            ) { page ->
                val pageListState = rememberSaveable(page, saver = LazyListState.Saver) {
                    LazyListState()
                }
                DisposableEffect(page, pageListState) {
                    listStates[page] = pageListState
                    onDispose {
                        listStates.remove(page)
                    }
                }

                val pageDate = remember(page, today) { dateForPageIndex(page, today) }
                val isCurrentPage by remember(page, pagerState) {
                    derivedStateOf { pagerState.currentPage == page }
                }
                val pageMeals = remember(mealsByDate, pageDate) {
                    mealsByDate[pageDate].orEmpty()
                }
                val pageSummary = remember(pageMeals) {
                    NutritionSummary(
                        calories = pageMeals.sumOf { it.calories },
                        protein = pageMeals.sumOf { it.protein.toDouble() }.toFloat(),
                        carbs = pageMeals.sumOf { it.carbs.toDouble() }.toFloat(),
                        fat = pageMeals.sumOf { it.fat.toDouble() }.toFloat(),
                        mealsByType = pageMeals.groupBy { MealTypes.canonicalize(it.mealType) }
                    )
                }
                val pageTarget = remember(allTargets, pageDate) {
                    viewModel.resolveTargetForDateSync(pageDate, allTargets)
                }
                val savedStepsForPage by produceState(initialValue = 0, pageDate, syncStepsEnabled) {
                    value = if (syncStepsEnabled && pageDate != today) {
                        withContext(Dispatchers.IO) {
                            StepCounterStore.savedSteps(context, pageDate)
                        }
                    } else {
                        0
                    }
                }
                val pageSteps = if (pageDate == today) currentLiveSteps else savedStepsForPage

                val pageBurnedCalories = remember(pageSteps, latestWeight) {
                    com.example.util.NutritionCalculator.calculateCaloriesBurned(pageSteps, latestWeight?.weightKg)
                }
                val pageRemainingCalories = remember(pageTarget.targetCalories, pageSummary.calories, pageBurnedCalories) {
                    pageTarget.targetCalories - pageSummary.calories + pageBurnedCalories
                }
                val weightLabel = remember(latestWeight, isNothing) {
                    latestWeight?.let { String.format(Locale.getDefault(), "%.1f KG", it.weightKg) }
                        ?: if (isNothing) "+ PESO" else "+ Peso"
                }

                LazyColumn(
                    state = pageListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).coerceIn(-1f, 1f)
                            val absOffset = kotlin.math.abs(pageOffset)
                            val pageScale = if (isNothing) 1f else 1f - (absOffset * 0.03f)
                            scaleX = pageScale
                            scaleY = pageScale
                            alpha = 1f - (absOffset * if (isNothing) 0.25f else 0.15f)
                        },
                    contentPadding = PaddingValues(
                        start = AppSpacing.Default,
                        end = AppSpacing.Default,
                        top = AppSpacing.Tight,
                        bottom = 140.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
                ) {
                    // Unified Hero Header
                    item(key = "hero_$pageDate", contentType = "hero") {
                        UnifiedHeroHeader(
                            remainingCalories = pageRemainingCalories,
                            targetCalories = pageTarget.targetCalories,
                            loggedCalories = pageSummary.calories,
                            burnedCalories = pageBurnedCalories,
                            proteinConsumed = pageSummary.protein,
                            proteinTarget = pageTarget.targetProtein.toFloat(),
                            carbsConsumed = pageSummary.carbs,
                            carbsTarget = pageTarget.targetCarbs.toFloat(),
                            fatConsumed = pageSummary.fat,
                            fatTarget = pageTarget.targetFat.toFloat(),
                            steps = pageSteps,
                            stepsTarget = stepGoal,
                            isMascotActive = isCurrentPage,
                            weightText = weightLabel,
                            onWeightClick = { showWeightDialog = true },
                            onStepClick = {
                                if (!hasActivityPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                    permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                                } else {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    showStepOptionsDialog = true
                                }
                            }
                        )
                    }

                    // Unified Meals & Diet Log
                    item(key = "meals_$pageDate", contentType = "meals") {
                        UnifiedMealsCard(
                            mealsByType = pageSummary.mealsByType,
                            favoriteFoods = favoriteFoods,
                            dragDropState = if (isCurrentPage) dragDropState else null,
                            boundsOwner = pageDate,
                            onAddMealClick = { mealType ->
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onNavigateToSearch(mealType)
                            },
                            onMealClick = { meal -> mealToEditId = meal.id },
                            onQuickLog = { food ->
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                                val mealType = com.example.util.MealTypes.inferMealTypeFromHour(hour)
                                viewModel.quickLogFood(food, mealType)
                                if (isNothing) {
                                    inlineStatusMessage = "LOGGED: ${food.name}"
                                } else {
                                    android.widget.Toast.makeText(context, "${food.name} aggiunto", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            },
                            onDeleteMeal = onDeleteMealWithUndo
                        )
                    }
                }
            }
        }

        // 3. Floating Ghost Card during drag and settle animation
        val currentDraggedMeal = dragDropState.draggedMeal ?: dragDropState.settlingMeal
        if ((dragDropState.isDragging || dragDropState.isSettling) && currentDraggedMeal != null) {
            if (dragDropState.isDragging) {
                // Safety backdrop: tapping anywhere cancels an active stuck drag
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures(onTap = {
                                dragDropState.onDragCancel()
                            })
                        }
                )
            }

            val sourceAccentColor = mealAccentColor(dragDropState.sourceMealType ?: "")
            GhostMealCard(
                meal = currentDraggedMeal,
                dragDropState = dragDropState,
                accentColor = sourceAccentColor,
                containerOffset = dashboardTopLeftInRoot
            )
        }

        if (isNothing && inlineStatusMessage != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = AppSpacing.Tight)
                    .clip(NothingPillShape)
                    .background(NothingSurface)
                    .border(1.dp, NothingBorderVisible, NothingPillShape)
                    .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight)
            ) {
                NothingInlineStatus(
                    message = inlineStatusMessage!!,
                    isSuccess = true
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight)
        ) { snackbarData ->
            val snackbarShape = when {
                isNothing -> NothingPillShape
                isNeo -> RoundedCornerShape(10.dp)
                isBento -> RoundedCornerShape(20.dp)
                else -> RoundedCornerShape(16.dp)
            }
            val snackbarBg = when {
                isNothing -> NothingSurfaceRaised
                isNeo -> MaterialTheme.colorScheme.surface
                isBento -> BentoSurface
                else -> MaterialTheme.colorScheme.surfaceContainerHigh
            }
            val snackbarContentColor = when {
                isNothing -> NothingTextDisplay
                isNeo -> MaterialTheme.colorScheme.onSurface
                isBento -> BentoCocoa
                else -> MaterialTheme.colorScheme.onSurface
            }
            val snackbarActionColor = when {
                isNothing -> NothingRed
                isNeo -> MaterialTheme.colorScheme.onSurface
                else -> MaterialTheme.colorScheme.primary
            }
            val snackbarBorder = when {
                isNothing -> BorderStroke(1.dp, NothingBorderVisible)
                isNeo -> BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
                isBento -> BorderStroke(1.5.dp, BentoBorder)
                else -> null
            }
            Snackbar(
                shape = snackbarShape,
                containerColor = snackbarBg,
                contentColor = snackbarContentColor,
                modifier = if (snackbarBorder != null) {
                    Modifier.border(snackbarBorder.width, snackbarBorder.brush, snackbarShape)
                } else {
                    Modifier
                },
                action = {
                    snackbarData.visuals.actionLabel?.let { actionLabel ->
                        TextButton(
                            onClick = { snackbarData.performAction() },
                            colors = ButtonDefaults.textButtonColors(contentColor = snackbarActionColor)
                        ) {
                            Text(
                                text = actionLabel,
                                fontWeight = FontWeight.Bold,
                                fontFamily = if (isNothing) FontFamily.Monospace else null
                            )
                        }
                    }
                }
            ) {
                Text(
                    text = snackbarData.visuals.message,
                    fontFamily = if (isNothing) FontFamily.Monospace else null
                )
            }
        }
    }

    if (showWeightDialog) {
        LogWeightDialog(
            initialWeight = formatWeightInput(latestWeight?.weightKg),
            onDismiss = { showWeightDialog = false },
            onSave = { weight ->
                viewModel.updateWeight(weight, currentDate)
                showWeightDialog = false
            }
        )
    }

    if (showStreakCalendarDialog) {
        MonthlyStreakDialog(
            allMeals = allMeals,
            streakCount = streakCount,
            allTargets = allTargets,
            defaultTarget = dailyTarget.targetCalories,
            onDateSelected = { selectedDate ->
                showStreakCalendarDialog = false
                onDateChange(selectedDate)
            },
            onDeleteDate = { dateToDelete ->
                val deletedSnapshot = allMeals.filter { it.dateString == dateToDelete }
                viewModel.deleteMealsForDate(dateToDelete)
                if (deletedSnapshot.isNotEmpty()) {
                    showStreakCalendarDialog = false
                    undoSnackbarJob?.cancel()
                    undoSnackbarJob = coroutineScope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        val result = snackbarHostState.showSnackbar(
                            message = "Giornata svuotata",
                            actionLabel = "Annulla",
                            duration = SnackbarDuration.Short
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            soundManager.playSound("click")
                            deletedSnapshot.forEach { meal ->
                                viewModel.updateMealEntry(meal.copy(id = 0))
                            }
                        }
                    }
                }
            },
            onDismiss = { showStreakCalendarDialog = false }
        )
    }

    mealToEdit?.let { meal ->
        val isFav = favoriteFoods.any { it.id == meal.foodId }
        EditMealEntryDialog(
            meal = meal,
            isFavorite = isFav,
            onToggleFavorite = if (meal.foodId > 0) {
                { viewModel.setFoodFavorite(meal.foodId, !isFav) }
            } else null,
            onDismiss = { mealToEditId = null },
            onSave = { newGrams ->
                viewModel.updateMealQuantity(meal, newGrams)
                mealToEditId = null
            },
            onDelete = {
                onDeleteMealWithUndo(meal)
                mealToEditId = null
            }
        )
    }

    if (showStepOptionsDialog) {
        StepOptionsDialog(
            currentSteps = currentLiveSteps,
            stepGoal = stepGoal,
            onResetTodaySteps = {
                pedometerViewModel.resetTodaySteps()
            },
            onDismiss = { showStepOptionsDialog = false }
        )
    }
}
