package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.snapshotFlow
import kotlin.math.abs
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

internal fun shouldShowBottomBar(route: String?): Boolean {
    val routeBase = route?.substringBefore("/")?.substringBefore("?") ?: return false
    return routeBase !in setOf(
        Routes.Search.substringBefore("/"),
        Routes.Onboarding,
        Routes.CreateFood,
        Routes.CreateRecipe,
        "food_detail",
        "foods_database_detail"
    )
}

class MainActivity : ComponentActivity() {

    companion object {
        var hasShownInitialLoading = false
    }
    
    private val _intentFlow = kotlinx.coroutines.flow.MutableStateFlow<Intent?>(null)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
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
        if (savedInstanceState == null) {
            if (intent?.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_LAUNCHER)) {
                hasShownInitialLoading = false
            }
            _intentFlow.value = intent
        }
        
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
                        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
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

                    val notificationPermissionLauncher = rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestPermission()
                    ) { granted ->
                        preferencesManager.setNotificationsEnabled(granted)
                        val appContext = context.applicationContext
                        lifecycleScope.launch(Dispatchers.IO) {
                            NotificationScheduler.scheduleReminders(appContext, granted)
                        }
                    }

                    val requestNotificationPermissionIfNeeded = remember(context, preferencesManager) {
                        {
                            if (preferencesManager.notificationsEnabled.value && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            }
                        }
                    }

                    val activityPermissionLauncher = rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestPermission()
                    ) { granted ->
                        if (granted) {
                            pedometerViewModel.startTracking()
                        }
                        requestNotificationPermissionIfNeeded()
                    }

                    LaunchedEffect(hasCompletedOnboarding) {
                        if (!hasCompletedOnboarding) return@LaunchedEffect
                        val needsActivityPermission =
                            preferencesManager.syncSteps.value &&
                                Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED
                        if (needsActivityPermission) {
                            activityPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                        } else {
                            requestNotificationPermissionIfNeeded()
                        }
                    }
                    
                    LaunchedEffect(currentIntent, hasCompletedOnboarding) {
                        currentIntent?.let { intentObj ->
                            if (intentObj.action == "WIDGET_ADD_FOOD") {
                                hasShownInitialLoading = true
                                if (hasCompletedOnboarding) {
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
                                intentObj.action = null
                                this@MainActivity.intent?.action = null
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
                    val tabPagerState = rememberPagerState(initialPage = 0, pageCount = { topLevelRoutes.size })
                    val coroutineScope = rememberCoroutineScope()
                    val lastSettledTab = remember { androidx.compose.runtime.mutableIntStateOf(0) }
                    val suppressSettledToken = remember { java.util.concurrent.atomic.AtomicInteger(0) }
                    var pendingTabIndex by remember { mutableStateOf<Int?>(null) }

                    LaunchedEffect(tabPagerState) {
                        snapshotFlow { tabPagerState.settledPage }.collect { settled ->
                            if (settled != lastSettledTab.intValue) {
                                lastSettledTab.intValue = settled
                                if (suppressSettledToken.getAndSet(0) == 0) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    soundManager.playSound("click")
                                }
                            }
                        }
                    }

                    LaunchedEffect(currentRoute, pendingTabIndex) {
                        val target = pendingTabIndex ?: return@LaunchedEffect
                        if (currentRoute == Routes.Dashboard) {
                            if (tabPagerState.currentPage != target) {
                                val token = suppressSettledToken.incrementAndGet()
                                try {
                                    tabPagerState.scrollToPage(target)
                                } finally {
                                    if (tabPagerState.settledPage == lastSettledTab.intValue) {
                                        suppressSettledToken.compareAndSet(token, 0)
                                    }
                                }
                            }
                            pendingTabIndex = null
                        }
                    }

                    BackHandler(enabled = currentRoute == Routes.Dashboard && tabPagerState.currentPage > 0) {
                        coroutineScope.launch {
                            if (motionAllowed) {
                                tabPagerState.animateScrollToPage(0, animationSpec = AppleSprings.DefaultFloat)
                            } else {
                                tabPagerState.scrollToPage(0)
                            }
                        }
                    }

                    val navigateToTopLevel: (String) -> Unit = remember(navController, tabPagerState, motionAllowed) {
                        { route ->
                            val targetIdx = getRouteIndex(route).coerceIn(0, topLevelRoutes.lastIndex)
                            if (navController.currentDestination?.route != Routes.Dashboard) {
                                pendingTabIndex = targetIdx
                                navController.popBackStack(Routes.Dashboard, inclusive = false)
                            } else if (tabPagerState.currentPage != targetIdx) {
                                val token = suppressSettledToken.incrementAndGet()
                                coroutineScope.launch {
                                    try {
                                        if (motionAllowed) {
                                            tabPagerState.animateScrollToPage(
                                                targetIdx,
                                                animationSpec = AppleSprings.DefaultFloat
                                            )
                                        } else {
                                            tabPagerState.scrollToPage(targetIdx)
                                        }
                                    } finally {
                                        if (tabPagerState.settledPage == lastSettledTab.intValue) {
                                            suppressSettledToken.compareAndSet(token, 0)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    val activeNavRoute = if (currentRoute == Routes.Dashboard) {
                        topLevelRoutes.getOrElse(tabPagerState.currentPage) { Routes.Dashboard }
                    } else {
                        currentRoute
                    }
                    val livePageFractionProvider: (() -> Float)? = if (currentRoute == Routes.Dashboard) {
                        {
                            (tabPagerState.currentPage + tabPagerState.currentPageOffsetFraction)
                                .coerceIn(0f, (topLevelRoutes.size - 1).toFloat())
                        }
                    } else {
                        null
                    }
                    val swipeModifier = Modifier

                    val isWidgetAddFoodLaunch = currentIntent?.action == "WIDGET_ADD_FOOD"
                    var isAppReady by remember {
                        mutableStateOf(
                            hasShownInitialLoading || isWidgetAddFoodLaunch
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(swipeModifier)
                        ) {
                            if (isWideScreen && showBottomBar) {
                                FoodLabNavigationRail(
                                    currentRoute = activeNavRoute,
                                    onNavigateToRoute = navigateToTopLevel
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            ) {
                                val navHostInsets = if (isWideScreen && showBottomBar) {
                                    WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.End)
                                } else {
                                    WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                                }
                                FoodLabNavHost(
                                    navController = navController,
                                    dashboardViewModel = dashboardViewModel,
                                    foodSearchViewModel = foodSearchViewModel,
                                    pedometerViewModel = pedometerViewModel,
                                    tabPagerState = tabPagerState,
                                    currentDate = currentDate,
                                    onDateChange = { currentDateState.value = it },
                                    hasCompletedOnboarding = hasCompletedOnboarding,
                                    motionAllowed = motionAllowed,
                                    isAppReady = isAppReady,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .windowInsetsPadding(navHostInsets)
                                )
                                if (showBottomBar && !isWideScreen) {
                                    BottomNavBar(
                                        currentRoute = activeNavRoute,
                                        onNavigateToRoute = navigateToTopLevel,
                                        selectedPageFractionProvider = livePageFractionProvider,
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
    tabPagerState: PagerState,
    currentDate: String,
    onDateChange: (String) -> Unit,
    hasCompletedOnboarding: Boolean,
    motionAllowed: Boolean,
    isAppReady: Boolean = true,
    modifier: Modifier = Modifier
) {
    val isNothingOs = MaterialTheme.isNothingOs
    val pagerScope = rememberCoroutineScope()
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
            HorizontalPager(
                state = tabPagerState,
                beyondViewportPageCount = if (isAppReady) 1 else 0,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            if (motionAllowed) {
                                val pageOffset = ((tabPagerState.currentPage - page) + tabPagerState.currentPageOffsetFraction).coerceIn(-1f, 1f)
                                val absOffset = abs(pageOffset)
                                val pageScale = 1f - (absOffset * 0.03f)
                                scaleX = pageScale
                                scaleY = pageScale
                                alpha = 1f - (absOffset * 0.15f)
                            }
                        }
                ) {
                    when (page) {
                        0 -> DashboardScreen(
                            viewModel = dashboardViewModel,
                            pedometerViewModel = pedometerViewModel,
                            currentDate = currentDate,
                            onDateChange = onDateChange,
                            onNavigateToSearch = { mealType -> navController.navigate(Routes.createSearchRoute(mealType)) }
                        )
                        1 -> FoodsDatabaseScreen(
                            viewModel = foodSearchViewModel,
                            onNavigateToCreateFood = { navController.navigate(Routes.CreateFood) },
                            onNavigateToCreateRecipe = { navController.navigate(Routes.CreateRecipe) },
                            onNavigateToRecipes = { navController.navigate(Routes.Recipes) },
                            onFoodSelected = { foodId ->
                                navController.navigate(Routes.createFoodsDatabaseDetailRoute(foodId))
                            }
                        )
                        2 -> AnalyticsScreen(
                            onNavigateBack = {
                                pagerScope.launch {
                                    if (motionAllowed) {
                                        tabPagerState.animateScrollToPage(0, animationSpec = AppleSprings.DefaultFloat)
                                    } else {
                                        tabPagerState.scrollToPage(0)
                                    }
                                }
                            }
                        )
                        else -> {
                            val settingsViewModel: SettingsViewModel = viewModel()
                            SettingsScreen(
                                viewModel = settingsViewModel,
                                onNavigateToOnboarding = { navController.navigate(Routes.Onboarding) }
                            )
                        }
                    }
                }
            }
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
