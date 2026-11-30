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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.animation.core.tween
import com.example.ui.foundation.AppleSprings
import com.example.ui.foundation.animatorDurationScale
import com.example.ui.theme.NothingBlack
import com.example.ui.theme.NothingBorderVisible
import com.example.ui.theme.NothingInlineStatus
import com.example.ui.theme.NothingMotion
import com.example.ui.theme.NothingPillShape
import com.example.ui.theme.NothingSurface
import com.example.ui.theme.isNothingOs
import androidx.compose.foundation.border
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.Dispatchers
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

    var mealToEdit by remember { mutableStateOf<MealEntry?>(null) }
    var showWeightDialog by remember { mutableStateOf(false) }
    var showStreakCalendarDialog by remember { mutableStateOf(false) }
    var showStepOptionsDialog by remember { mutableStateOf(false) }
    val isNothing = MaterialTheme.isNothingOs
    var inlineStatusMessage by remember { mutableStateOf<String?>(null) }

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

    // Predictive back handler simulation / smooth exit transition
    BackHandler(enabled = true) {
        soundManager.playSound("click")
        (context as? android.app.Activity)?.moveTaskToBack(true)
    }

    val coroutineScope = rememberCoroutineScope()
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
    val dragDropState = rememberMealDragDropState()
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onPlaced { coords ->
                dashboardTopLeftInRoot = coords.positionInRoot()
            }
            .background(if (isNothing) NothingBlack else MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // 1. Sticky Horizontal Date Picker at the top
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                HorizontalDatePicker(
                    currentDate = currentDate,
                    today = today,
                    streakCount = streakCount,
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
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 140.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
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
                            onAddMealClick = { mealType ->
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onNavigateToSearch(mealType)
                            },
                            onMealClick = { meal -> mealToEdit = meal },
                            onQuickLog = { food ->
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                                val mealType = com.example.util.MealTypes.inferMealTypeFromHour(hour)
                                viewModel.quickLogFood(food, mealType)
                                if (isNothing) {
                                    inlineStatusMessage = "LOGGED // ${food.name}"
                                } else {
                                    android.widget.Toast.makeText(context, "${food.name} registrato in ${com.example.util.MealTypes.displayName(mealType).lowercase()}", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            },
                            onDeleteMeal = { meal ->
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.deleteMealEntry(meal.id)
                            }
                        )
                    }
                }
            }
        }

        // 3. Floating Apple Ghost Card during drag
        val currentDraggedMeal = dragDropState.draggedMeal
        if (dragDropState.isDragging && currentDraggedMeal != null) {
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

            val sourceAccentColor = when (MealTypes.canonicalize(dragDropState.sourceMealType ?: "")) {
                MealTypes.BREAKFAST -> Color(0xFF22C55E)
                MealTypes.LUNCH -> Color(0xFF3B82F6)
                MealTypes.DINNER -> Color(0xFFA855F7)
                else -> Color(0xFFF59E0B)
            }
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
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 84.dp)
                    .clip(NothingPillShape)
                    .background(NothingSurface)
                    .border(1.dp, NothingBorderVisible, NothingPillShape)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                NothingInlineStatus(
                    message = inlineStatusMessage!!,
                    isSuccess = true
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
                viewModel.deleteMealsForDate(dateToDelete)
            },
            onDismiss = { showStreakCalendarDialog = false }
        )
    }

    mealToEdit?.let { meal ->
        EditMealEntryDialog(
            meal = meal,
            onDismiss = { mealToEdit = null },
            onSave = { newGrams ->
                viewModel.updateMealQuantity(meal, newGrams)
                mealToEdit = null
            },
            onDelete = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.deleteMealEntry(meal.id)
                mealToEdit = null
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
