package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import androidx.compose.ui.unit.dp
import com.example.ui.foundation.AppleSprings
import com.example.ui.foundation.animatorDurationScale
import com.example.ui.theme.isNothingOs
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.AppDatabase
import com.example.ui.DashboardViewModel
import com.example.ui.FoodSearchViewModel
import com.example.ui.SessionManager
import com.example.ui.SettingsViewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.util.LocalPreferencesManager
import com.example.util.LocalSoundManager
import com.example.util.MealTypes
import com.example.util.PreferencesManager
import com.example.util.NotificationScheduler
import com.example.util.SoundManager
import com.example.util.ThemeSkin
import com.example.util.WidgetUpdater
import java.util.Date

object Routes {
    const val Onboarding = "onboarding"
    const val Dashboard = "dashboard"
    const val Search = "search/{mealType}"
    const val FoodsDatabase = "foods_database"
    const val CreateFood = "create_food"
    const val CreateRecipe = "create_recipe"
    const val FoodDetail = "food_detail/{foodId}/{mealType}"
    const val FoodsDatabaseDetail = "foods_database_detail/{foodId}"
    const val Analytics = "analytics"
    const val Stats = "stats"
    const val Recipes = "recipes"
    const val Shopping = "shopping"
    const val Settings = "settings"
    
    fun createSearchRoute(mealType: String) = "search/$mealType"
    fun createFoodDetailRoute(id: Int, mealType: String) = "food_detail/$id/$mealType"
    fun createFoodsDatabaseDetailRoute(id: Int) = "foods_database_detail/$id"
    fun createCreateFoodRoute(barcode: String = "", initialName: String = ""): String {
        val params = mutableListOf<String>()
        if (barcode.isNotBlank()) params.add("barcode=${barcode.trim()}")
        if (initialName.isNotBlank()) params.add("initialName=" + java.net.URLEncoder.encode(initialName.trim(), "UTF-8"))
        return if (params.isNotEmpty()) "create_food?" + params.joinToString("&") else "create_food"
    }
}

private fun isTopLevelRoute(route: String?): Boolean {
    val baseRoute = route?.substringBefore("/")?.substringBefore("?") ?: return false
    return when (baseRoute) {
        Routes.Dashboard,
        Routes.FoodsDatabase,
        Routes.Analytics,
        Routes.Stats,
        Routes.Settings -> true
        else -> false
    }
}

private fun getRouteIndex(route: String?): Int {
    val baseRoute = route?.substringBefore("/")?.substringBefore("?") ?: return 0
    return when (baseRoute) {
        Routes.Dashboard -> 0
        Routes.FoodsDatabase -> 1
        Routes.Analytics, Routes.Stats -> 2
        Routes.Settings -> 3
        else -> 0
    }
}

private fun shouldShowBottomBar(route: String?): Boolean {
    val routeBase = route?.substringBefore("/{")
    return when (route) {
        null -> false
        Routes.Search,
        Routes.Onboarding,
        Routes.CreateFood,
        Routes.CreateRecipe,
        Routes.FoodDetail,
        Routes.FoodsDatabaseDetail -> false
        else -> routeBase !in setOf("search", "food_detail", "foods_database_detail")
    }
}

class MainActivity : ComponentActivity() {

    companion object {
        var hasShownInitialLoading = false
    }
    
    private val _intentFlow = kotlinx.coroutines.flow.MutableStateFlow<Intent?>(null)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        _intentFlow.value = intent
    }

    private fun enableHighRefreshRate() {
        try {
            val activeDisplay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                display
            } else {
                @Suppress("DEPRECATION")
                windowManager.defaultDisplay
            } ?: return
            val currentMode = activeDisplay.mode
            val bestMode = activeDisplay.supportedModes
                .filter {
                    it.physicalWidth == currentMode.physicalWidth &&
                        it.physicalHeight == currentMode.physicalHeight
                }
                .maxByOrNull { it.refreshRate }
                ?: return
            if (bestMode.modeId != currentMode.modeId || bestMode.refreshRate > 60f) {
                val params = window.attributes
                params.preferredDisplayModeId = bestMode.modeId
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    params.preferredRefreshRate = bestMode.refreshRate
                }
                window.attributes = params
            }
        } catch (_: Throwable) {
            // Best-effort refresh-rate hint; ignore on restricted displays.
        }
    }

    override fun onResume() {
        super.onResume()
        val appContext = applicationContext
        lifecycleScope.launch(Dispatchers.IO) {
            WidgetUpdater.updateAllWidgets(appContext)
        }
    }

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _intentFlow.value = intent
        
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }
        window.decorView.isVerticalScrollBarEnabled = false
        enableHighRefreshRate()
        window.decorView.post { enableHighRefreshRate() }
        setContent {
            val context = LocalContext.current
            val soundManager = remember { SoundManager(context) }
            val preferencesManager = remember { PreferencesManager.getInstance(context) }
            val currentThemeSkin by preferencesManager.themeSkin.collectAsStateWithLifecycle()
            val hasCompletedOnboarding by preferencesManager.hasCompletedOnboarding.collectAsStateWithLifecycle()
            
            DisposableEffect(Unit) {
                onDispose {
                    soundManager.release()
                }
            }

            CompositionLocalProvider(
                LocalSoundManager provides soundManager,
                LocalPreferencesManager provides preferencesManager
            ) {
                MyApplicationTheme(themeSkin = currentThemeSkin) {
                    val navController = rememberNavController()
                    val dashboardViewModel: DashboardViewModel = viewModel()
                    val foodSearchViewModel: FoodSearchViewModel = viewModel()
                    val pedometerViewModel: com.example.ui.PedometerViewModel = viewModel()
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentRoute = navBackStackEntry?.destination?.route
                    val showBottomBar = shouldShowBottomBar(currentRoute)
                    val isWideScreen = LocalConfiguration.current.screenWidthDp >= 600
                    
                    val todayDate by dashboardViewModel.todayDate.collectAsStateWithLifecycle()
                    val currentDateState = rememberSaveable { mutableStateOf(todayDate) }
                    val currentDate = currentDateState.value

                    val previousToday = remember { mutableStateOf(todayDate) }
                    LaunchedEffect(todayDate) {
                        if (currentDateState.value == previousToday.value) {
                            currentDateState.value = todayDate
                        }
                        previousToday.value = todayDate
                    }

                    DisposableEffect(context, dashboardViewModel) {
                        val receiver = object : android.content.BroadcastReceiver() {
                            override fun onReceive(c: android.content.Context?, intent: Intent?) {
                                dashboardViewModel.refreshToday()
                                val newToday = SessionManager.formatDate(Date())
                                if (currentDateState.value == previousToday.value) {
                                    currentDateState.value = newToday
                                }
                                previousToday.value = newToday
                            }
                        }
                        val filter = android.content.IntentFilter().apply {
                            addAction(Intent.ACTION_DATE_CHANGED)
                            addAction(Intent.ACTION_TIME_CHANGED)
                            addAction(Intent.ACTION_TIMEZONE_CHANGED)
                        }
                        context.registerReceiver(receiver, filter)
                        val lifecycleObserver = androidx.lifecycle.LifecycleEventObserver { _, event ->
                            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                                dashboardViewModel.refreshToday()
                            }
                        }
                        lifecycle.addObserver(lifecycleObserver)
                        onDispose {
                            lifecycle.removeObserver(lifecycleObserver)
                            try { context.unregisterReceiver(receiver) } catch (_: Exception) {}
                        }
                    }
                    
                    val currentIntent by _intentFlow.collectAsStateWithLifecycle()

                    DisposableEffect(pedometerViewModel) {
                        lifecycle.addObserver(pedometerViewModel)
                        onDispose { lifecycle.removeObserver(pedometerViewModel) }
                    }

                    val activityPermissionLauncher = rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestPermission()
                    ) { granted ->
                        if (granted) {
                            pedometerViewModel.startTracking()
                        }
                    }

                    val notificationPermissionLauncher = rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestPermission()
                    ) { granted ->
                        preferencesManager.setNotificationsEnabled(granted)
                        val appContext = context.applicationContext
                        lifecycleScope.launch(Dispatchers.IO) {
                            NotificationScheduler.scheduleReminders(appContext, granted)
                        }
                    }

                    LaunchedEffect(hasCompletedOnboarding) {
                        if (!hasCompletedOnboarding) return@LaunchedEffect
                        if (preferencesManager.syncSteps.value && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) {
                                activityPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                            }
                        }
                        if (preferencesManager.notificationsEnabled.value && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                    }
                    
                    LaunchedEffect(currentIntent) {
                        currentIntent?.let { intentObj ->
                            if (intentObj.action == "WIDGET_ADD_FOOD") {
                                currentDateState.value = SessionManager.formatDate(Date())
                                val rawMealType = intentObj.getStringExtra("MEAL_TYPE")
                                val mealType = if (rawMealType.isNullOrBlank()) {
                                    MealTypes.inferMealTypeFromHour(
                                        java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
                                    )
                                } else {
                                    MealTypes.canonicalize(rawMealType)
                                }
                                navController.navigate(Routes.createSearchRoute(mealType)) {
                                    popUpTo(Routes.Dashboard) { inclusive = false }
                                    launchSingleTop = true
                                }
                            }
                            _intentFlow.value = null
                        }
                    }

                    val haptic = LocalHapticFeedback.current
                    val density = LocalDensity.current
                    val isNothingOs = MaterialTheme.isNothingOs
                    val motionAllowed = animatorDurationScale() > 0f
                    val topLevelRoutes = remember {
                        listOf(
                            Routes.Dashboard,
                            Routes.FoodsDatabase,
                            Routes.Stats,
                            Routes.Settings
                        )
                    }
                    val navigateToTopLevel: (String) -> Unit = remember(navController) {
                        { route ->
                            navController.navigate(route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                    val coroutineScope = rememberCoroutineScope()
                    val dragAnimatable = remember { Animatable(0f) }

                    LaunchedEffect(currentRoute) {
                        if (dragAnimatable.value != 0f) {
                            dragAnimatable.snapTo(0f)
                        }
                    }

                    val canSwipeScreens = currentRoute != null && currentRoute != Routes.Dashboard && isTopLevelRoute(currentRoute)
                    val swipeModifier = if (canSwipeScreens) {
                        Modifier
                            .graphicsLayer {
                                translationX = dragAnimatable.value
                            }
                            .pointerInput(currentRoute, isNothingOs, motionAllowed) {
                                val thresholdPx = with(density) { 56.dp.toPx() }
                                val edgeMarginPx = with(density) { 32.dp.toPx() }
                                val flingVelocityThresholdPx = with(density) { 400.dp.toPx() }
                                val screenWidthPx = size.width.toFloat()
                                val exitTween = tween<Float>(
                                    durationMillis = if (isNothingOs) 80 else 100,
                                    easing = AppleSprings.EaseOut
                                )
                                val snapBackSpec = if (isNothingOs) {
                                    AppleSprings.nothingEnterTween<Float>(120)
                                } else {
                                    AppleSprings.SnappyFloat
                                }
                                val velocityTracker = VelocityTracker()
                                var ignoreEdgeDrag = false
                                detectHorizontalDragGestures(
                                    onDragStart = { startOffset ->
                                        ignoreEdgeDrag = startOffset.x < edgeMarginPx || startOffset.x > (screenWidthPx - edgeMarginPx)
                                        velocityTracker.resetTracking()
                                    },
                                    onDragEnd = {
                                        if (ignoreEdgeDrag) {
                                            ignoreEdgeDrag = false
                                            return@detectHorizontalDragGestures
                                        }
                                        val currentIdx = getRouteIndex(currentRoute)
                                        val offset = dragAnimatable.value
                                        val velocityX = velocityTracker.calculateVelocity().x
                                        val shouldGoPrev = (offset > thresholdPx || (velocityX > flingVelocityThresholdPx && offset > 0f)) && currentIdx > 0
                                        val shouldGoNext = (offset < -thresholdPx || (velocityX < -flingVelocityThresholdPx && offset < 0f)) && currentIdx < topLevelRoutes.size - 1
                                        if (shouldGoPrev) {
                                            // Swiped right -> let NavHost execute a single clean directional transition
                                            soundManager.playSound("click")
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            coroutineScope.launch(start = CoroutineStart.UNDISPATCHED) {
                                                dragAnimatable.snapTo(0f)
                                            }
                                            navigateToTopLevel(topLevelRoutes[currentIdx - 1])
                                        } else if (shouldGoNext) {
                                            // Swiped left -> let NavHost execute a single clean directional transition
                                            soundManager.playSound("click")
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            coroutineScope.launch(start = CoroutineStart.UNDISPATCHED) {
                                                dragAnimatable.snapTo(0f)
                                            }
                                            navigateToTopLevel(topLevelRoutes[currentIdx + 1])
                                        } else {
                                            coroutineScope.launch {
                                                if (motionAllowed) {
                                                    dragAnimatable.animateTo(0f, snapBackSpec, initialVelocity = velocityX)
                                                } else {
                                                    dragAnimatable.snapTo(0f)
                                                }
                                            }
                                        }
                                    },
                                    onDragCancel = {
                                        ignoreEdgeDrag = false
                                        velocityTracker.resetTracking()
                                        coroutineScope.launch {
                                            if (motionAllowed) {
                                                dragAnimatable.animateTo(0f, snapBackSpec)
                                            } else {
                                                dragAnimatable.snapTo(0f)
                                            }
                                        }
                                    },
                                    onHorizontalDrag = { change, dragAmount ->
                                        if (ignoreEdgeDrag) return@detectHorizontalDragGestures
                                        change.consume()
                                        velocityTracker.addPointerInputChange(change)
                                        coroutineScope.launch(start = CoroutineStart.UNDISPATCHED) {
                                            val currentIdx = getRouteIndex(currentRoute)
                                            val newOffset = dragAnimatable.value + dragAmount
                                            val maxStretchPx = with(density) { 64.dp.toPx() }
                                            val resistancePx = with(density) { 150.dp.toPx() }
                                            // Asymptotic rubber-band resistance at boundaries
                                            val resistedOffset = when {
                                                currentIdx == 0 && newOffset > 0 -> AppleSprings.rubberBand(newOffset, maxStretch = maxStretchPx, resistance = resistancePx)
                                                currentIdx == topLevelRoutes.size - 1 && newOffset < 0 -> AppleSprings.rubberBand(newOffset, maxStretch = maxStretchPx, resistance = resistancePx)
                                                else -> newOffset
                                            }
                                            dragAnimatable.snapTo(resistedOffset)
                                        }
                                    }
                                )
                            }
                    } else {
                        Modifier
                    }

                    var isAppReady by rememberSaveable { mutableStateOf(hasCompletedOnboarding || hasShownInitialLoading) }

                    Box(modifier = Modifier.fillMaxSize()) {
                        if (isWideScreen && showBottomBar) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.background)
                            ) {
                                FoodLabNavigationRail(navController = navController, currentRoute = currentRoute)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.End))
                                        .then(swipeModifier)
                                ) {
                                    FoodLabNavHost(
                                        navController = navController,
                                        dashboardViewModel = dashboardViewModel,
                                        foodSearchViewModel = foodSearchViewModel,
                                        pedometerViewModel = pedometerViewModel,
                                        currentDate = currentDate,
                                        onDateChange = { currentDateState.value = it },
                                        hasCompletedOnboarding = hasCompletedOnboarding,
                                        motionAllowed = motionAllowed
                                    )
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.background)
                                    .then(swipeModifier)
                            ) {
                                FoodLabNavHost(
                                    navController = navController,
                                    dashboardViewModel = dashboardViewModel,
                                    foodSearchViewModel = foodSearchViewModel,
                                    pedometerViewModel = pedometerViewModel,
                                    currentDate = currentDate,
                                    onDateChange = { currentDateState.value = it },
                                    hasCompletedOnboarding = hasCompletedOnboarding,
                                    motionAllowed = motionAllowed,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                                )
                                if (showBottomBar && !isWideScreen) {
                                    BottomNavBar(
                                        currentRoute = currentRoute,
                                        onNavigateToRoute = navigateToTopLevel,
                                        modifier = Modifier.align(Alignment.BottomCenter)
                                    )
                                }
                            }
                        }

                        if (!isAppReady) {
                            AppLoadingScreen(
                                onLoadingComplete = {
                                    hasShownInitialLoading = true
                                    isAppReady = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FoodLabNavHost(
    navController: NavHostController,
    dashboardViewModel: DashboardViewModel,
    foodSearchViewModel: FoodSearchViewModel,
    pedometerViewModel: com.example.ui.PedometerViewModel,
    currentDate: String,
    onDateChange: (String) -> Unit,
    hasCompletedOnboarding: Boolean,
    motionAllowed: Boolean,
    modifier: Modifier = Modifier
) {
    val isNothingOs = MaterialTheme.isNothingOs
    val initialStartDestination = remember {
        if (hasCompletedOnboarding) Routes.Dashboard else Routes.Onboarding
    }

    NavHost(
        navController = navController,
        startDestination = initialStartDestination,
        modifier = modifier,
        enterTransition = {
            if (!motionAllowed) {
                EnterTransition.None
            } else if (isNothingOs) {
                fadeIn(animationSpec = tween(120, easing = FastOutSlowInEasing))
            } else {
                val initialRoute = initialState.destination.route
                val targetRoute = targetState.destination.route
                val bothTopLevel = isTopLevelRoute(initialRoute) && isTopLevelRoute(targetRoute)
                if (bothTopLevel) {
                    val initialIdx = getRouteIndex(initialRoute)
                    val targetIdx = getRouteIndex(targetRoute)
                    val dir = if (targetIdx >= initialIdx) 1 else -1
                    slideInHorizontally(
                        initialOffsetX = { fullWidth -> fullWidth * dir },
                        animationSpec = tween(200, easing = FastOutSlowInEasing)
                    ) + fadeIn(animationSpec = tween(160, easing = FastOutSlowInEasing))
                } else {
                    fadeIn(animationSpec = tween(140, easing = FastOutSlowInEasing)) +
                        slideInHorizontally(
                            initialOffsetX = { fullWidth -> (fullWidth * 0.16f).toInt() },
                            animationSpec = tween(150, easing = FastOutSlowInEasing)
                        )
                }
            }
        },
        exitTransition = {
            if (!motionAllowed) {
                ExitTransition.None
            } else if (isNothingOs) {
                fadeOut(animationSpec = tween(80, easing = AppleSprings.EaseOut))
            } else {
                val initialRoute = initialState.destination.route
                val targetRoute = targetState.destination.route
                val bothTopLevel = isTopLevelRoute(initialRoute) && isTopLevelRoute(targetRoute)
                if (bothTopLevel) {
                    val initialIdx = getRouteIndex(initialRoute)
                    val targetIdx = getRouteIndex(targetRoute)
                    val dir = if (targetIdx >= initialIdx) -1 else 1
                    slideOutHorizontally(
                        targetOffsetX = { fullWidth -> fullWidth * dir },
                        animationSpec = tween(160, easing = AppleSprings.EaseOut)
                    ) + fadeOut(animationSpec = tween(140, easing = AppleSprings.EaseOut))
                } else {
                    fadeOut(animationSpec = tween(95, easing = AppleSprings.EaseOut)) +
                        slideOutHorizontally(
                            targetOffsetX = { fullWidth -> (-fullWidth * 0.12f).toInt() },
                            animationSpec = tween(100, easing = AppleSprings.EaseOut)
                        )
                }
            }
        },
        popEnterTransition = {
            if (!motionAllowed) {
                EnterTransition.None
            } else if (isNothingOs) {
                fadeIn(animationSpec = tween(120, easing = FastOutSlowInEasing))
            } else {
                val initialRoute = initialState.destination.route
                val targetRoute = targetState.destination.route
                val bothTopLevel = isTopLevelRoute(initialRoute) && isTopLevelRoute(targetRoute)
                if (bothTopLevel) {
                    val initialIdx = getRouteIndex(initialRoute)
                    val targetIdx = getRouteIndex(targetRoute)
                    val dir = if (targetIdx >= initialIdx) 1 else -1
                    slideInHorizontally(
                        initialOffsetX = { fullWidth -> fullWidth * dir },
                        animationSpec = tween(200, easing = FastOutSlowInEasing)
                    ) + fadeIn(animationSpec = tween(160, easing = FastOutSlowInEasing))
                } else {
                    fadeIn(animationSpec = tween(140, easing = FastOutSlowInEasing)) +
                        slideInHorizontally(
                            initialOffsetX = { fullWidth -> (-fullWidth * 0.12f).toInt() },
                            animationSpec = tween(150, easing = FastOutSlowInEasing)
                        )
                }
            }
        },
        popExitTransition = {
            if (!motionAllowed) {
                ExitTransition.None
            } else if (isNothingOs) {
                fadeOut(animationSpec = tween(80, easing = AppleSprings.EaseOut))
            } else {
                val initialRoute = initialState.destination.route
                val targetRoute = targetState.destination.route
                val bothTopLevel = isTopLevelRoute(initialRoute) && isTopLevelRoute(targetRoute)
                if (bothTopLevel) {
                    val initialIdx = getRouteIndex(initialRoute)
                    val targetIdx = getRouteIndex(targetRoute)
                    val dir = if (targetIdx >= initialIdx) -1 else 1
                    slideOutHorizontally(
                        targetOffsetX = { fullWidth -> fullWidth * dir },
                        animationSpec = tween(160, easing = AppleSprings.EaseOut)
                    ) + fadeOut(animationSpec = tween(140, easing = AppleSprings.EaseOut))
                } else {
                    fadeOut(animationSpec = tween(95, easing = AppleSprings.EaseOut)) +
                        slideOutHorizontally(
                            targetOffsetX = { fullWidth -> (fullWidth * 0.16f).toInt() },
                            animationSpec = tween(100, easing = AppleSprings.EaseOut)
                        )
                }
            }
        }
    ) {
        composable(Routes.Onboarding) {
            OnboardingScreen(
                onFinishOnboarding = {
                    navController.navigate(Routes.Dashboard) {
                        popUpTo(Routes.Onboarding) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(Routes.Dashboard) {
            DashboardScreen(
                viewModel = dashboardViewModel,
                pedometerViewModel = pedometerViewModel,
                currentDate = currentDate,
                onDateChange = onDateChange,
                onNavigateToSearch = { mealType -> navController.navigate(Routes.createSearchRoute(mealType)) }
            )
        }
        composable(
            route = Routes.Search,
            arguments = listOf(navArgument("mealType") { type = NavType.StringType })
        ) { backStackEntry ->
            val mealType = MealTypes.canonicalize(backStackEntry.arguments?.getString("mealType"))
            SearchScreen(
                viewModel = foodSearchViewModel,
                dashboardViewModel = dashboardViewModel,
                pedometerViewModel = pedometerViewModel,
                mealType = mealType,
                currentDate = currentDate,
                onNavigateBack = { navController.popBackStack() },
                onFoodSelected = { foodId ->
                    navController.navigate(Routes.createFoodDetailRoute(foodId, mealType))
                },
                onNavigateToCreateFood = { barcode, initialName ->
                    navController.navigate(Routes.createCreateFoodRoute(barcode, initialName))
                },
                onNavigateToCreateRecipe = {
                    navController.navigate(Routes.CreateRecipe)
                }
            )
        }
        composable(
            route = "create_food?barcode={barcode}&initialName={initialName}",
            arguments = listOf(
                navArgument("barcode") {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument("initialName") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val barcode = backStackEntry.arguments?.getString("barcode") ?: ""
            val rawName = backStackEntry.arguments?.getString("initialName") ?: ""
            val initialName = try {
                java.net.URLDecoder.decode(rawName, "UTF-8")
            } catch (_: Exception) {
                rawName
            }
            CreateFoodScreen(
                viewModel = foodSearchViewModel,
                onNavigateBack = { navController.popBackStack() },
                initialBarcode = barcode,
                initialName = initialName
            )
        }
        composable(Routes.CreateRecipe) {
            CreateRecipeScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.FoodDetail,
            arguments = listOf(
                navArgument("foodId") { type = NavType.IntType },
                navArgument("mealType") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val foodId = backStackEntry.arguments?.getInt("foodId") ?: 0
            val mealType = MealTypes.canonicalize(backStackEntry.arguments?.getString("mealType"))
            FoodDetailScreen(
                viewModel = foodSearchViewModel,
                dashboardViewModel = dashboardViewModel,
                pedometerViewModel = pedometerViewModel,
                foodId = foodId,
                currentDate = currentDate,
                mealType = mealType,
                onNavigateBack = { navController.popBackStack() },
                onMealLogged = {
                    navController.popBackStack(Routes.Dashboard, inclusive = false)
                }
            )
        }
        composable(Routes.FoodsDatabase) {
            FoodsDatabaseScreen(
                viewModel = foodSearchViewModel,
                onNavigateToCreateFood = { navController.navigate(Routes.CreateFood) },
                onNavigateToCreateRecipe = { navController.navigate(Routes.CreateRecipe) },
                onNavigateToRecipes = { navController.navigate(Routes.Recipes) },
                onFoodSelected = { foodId ->
                    navController.navigate(Routes.createFoodsDatabaseDetailRoute(foodId))
                }
            )
        }
        composable(
            route = Routes.FoodsDatabaseDetail,
            arguments = listOf(navArgument("foodId") { type = NavType.IntType })
        ) { backStackEntry ->
            val foodId = backStackEntry.arguments?.getInt("foodId") ?: 0
            val mealType = remember { MealTypes.inferMealTypeFromHour(java.time.LocalTime.now().hour) }
            FoodDatabaseDetailScreen(
                viewModel = foodSearchViewModel,
                foodId = foodId,
                onNavigateBack = { navController.popBackStack() },
                onLogFood = { id ->
                    navController.navigate(Routes.createFoodDetailRoute(id, mealType))
                }
            )
        }
        composable(Routes.Analytics) {
            AnalyticsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Routes.Stats) {
            AnalyticsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Routes.Recipes) {
            RecipesScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCreateRecipe = { navController.navigate(Routes.CreateRecipe) }
            )
        }
        composable(Routes.Settings) {
            val settingsViewModel: SettingsViewModel = viewModel()
            SettingsScreen(
                viewModel = settingsViewModel,
                onNavigateToOnboarding = { navController.navigate(Routes.Onboarding) }
            )
        }
    }
}
