package com.example.ui.screens

import android.content.Context
import android.util.Log
import androidx.compose.animation.core.*
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import com.example.ui.foundation.AppleSprings
import com.example.ui.foundation.animatorDurationScale
import com.example.ui.foundation.rememberAppleHaptics
import com.example.ui.theme.AppleOrange
import com.example.ui.theme.AppleBlue
import com.example.ui.theme.AppleGreen
import com.example.ui.theme.AppleRed
import com.example.ui.theme.NothingBlack
import com.example.ui.theme.NothingBorder
import com.example.ui.theme.NothingBorderVisible
import com.example.ui.theme.NothingCornerRadiusCard
import com.example.ui.theme.NothingCornerRadiusCompact
import com.example.ui.theme.NothingEmptyState
import com.example.ui.theme.NothingLoadingIndicator
import com.example.ui.theme.NothingMonoFontFamily
import com.example.ui.theme.NothingPillButton
import com.example.ui.theme.NothingRed
import com.example.ui.theme.NothingScreenTopBar
import com.example.ui.theme.NothingSegmentedControl
import com.example.ui.theme.NothingSurface
import com.example.ui.theme.NothingSurfaceRaised
import com.example.ui.theme.NothingTextDisplay
import com.example.ui.theme.NothingTextPrimary
import com.example.ui.theme.NothingTextSecondary
import com.example.ui.theme.NothingTextField
import com.example.ui.theme.isNeoBrutalist
import com.example.ui.theme.isNothingOs
import com.example.ui.theme.neoHardShadow
import androidx.compose.foundation.Image
import com.example.R
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.DashboardViewModel
import com.example.ui.FoodSearchViewModel
import com.example.ui.PedometerViewModel
import com.example.util.*
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.barcode.common.Barcode
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import com.example.ui.GeminiFoodScanViewModel
import com.example.ui.GeminiScanUiState
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val SCREEN_TAG = "SearchScreen"
private val EaseOut = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)
private val SEARCH_FILTER_OPTIONS = listOf("TUTTI", "PREFERITI", "I MIEI CIBI", "RICETTE", "COMBINAZIONI")

@Composable
private fun SearchDisclosure(
    visible: Boolean,
    content: @Composable () -> Unit
) {
    val motionAllowed = animatorDurationScale() > 0f
    val enterFade = fadeIn(tween(120, easing = EaseOut))
    val exitFade = fadeOut(tween(80, easing = EaseOut))
    AnimatedVisibility(
        visible = visible,
        enter = if (motionAllowed) {
            enterFade + scaleIn(
                initialScale = 0.95f,
                transformOrigin = TransformOrigin(0.5f, 0f),
                animationSpec = AppleSprings.SnappyFloat
            )
        } else {
            EnterTransition.None
        },
        exit = if (motionAllowed) {
            exitFade + scaleOut(
                targetScale = 0.95f,
                transformOrigin = TransformOrigin(0.5f, 0f),
                animationSpec = AppleSprings.SnappyFloat
            )
        } else {
            ExitTransition.None
        },
        content = { content() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: FoodSearchViewModel,
    dashboardViewModel: DashboardViewModel,
    pedometerViewModel: PedometerViewModel,
    mealType: String,
    currentDate: String,
    onNavigateBack: () -> Unit,
    onFoodSelected: (Int) -> Unit,
    onNavigateToCreateFood: (String, String) -> Unit,
    onNavigateToCreateRecipe: () -> Unit,
    geminiScanViewModel: GeminiFoodScanViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val soundManager = LocalSoundManager.current
    val isQueryBlank by remember(viewModel) {
        viewModel.searchQuery.map { it.isBlank() }.distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = viewModel.searchQuery.value.isBlank())
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val isSearchLoading by viewModel.isSearchLoading.collectAsStateWithLifecycle()
    val searchError by viewModel.searchError.collectAsStateWithLifecycle()
    val isOffline by viewModel.isOffline.collectAsStateWithLifecycle()
    val templates by viewModel.allTemplates.collectAsStateWithLifecycle()
    val loggedMeals by remember(viewModel, currentDate) {
        viewModel.getLoggedMealsForDate(currentDate)
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    val mealsInThisCategory = remember(loggedMeals, mealType) {
        val canon = MealTypes.canonicalize(mealType)
        loggedMeals.filter { MealTypes.canonicalize(it.mealType) == canon }
    }
    val totalCategoryCalories = remember(mealsInThisCategory) { mealsInThisCategory.sumOf { it.calories } }

    var showSaveTemplateDialog by remember { mutableStateOf(false) }
    var templateNameInput by remember { mutableStateOf("") }
    var mealToEdit by remember { mutableStateOf<MealEntry?>(null) }
    var isLoggedMealsExpanded by remember { mutableStateOf(false) }
    val appleHaptics = rememberAppleHaptics()
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var showScannerDialog by remember { mutableStateOf(false) }
    var manualBarcodeQuery by remember { mutableStateOf("") }
    var scanLoading by remember { mutableStateOf(false) }
    var scanError by remember { mutableStateOf<String?>(null) }
    var selectedFilter by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("TUTTI") }

    val geminiScanUiState by geminiScanViewModel.uiState.collectAsStateWithLifecycle()
    var showMediaSourcePicker by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { selectedUri ->
            geminiScanViewModel.analyzeImageUri(selectedUri)
        }
    }

    val cameraCaptureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        bitmap?.let {
            geminiScanViewModel.analyzeBitmap(it)
        }
    }

    BackHandler(enabled = geminiScanUiState !is GeminiScanUiState.Idle) {
        geminiScanViewModel.resetState()
    }
    BackHandler(enabled = mealToEdit != null) { mealToEdit = null }
    BackHandler(enabled = showScannerDialog) {
        showScannerDialog = false
        scanLoading = false
        scanError = null
    }

    fun lookupBarcode(code: String) {
        val clean = code.trim()
        if (clean.isBlank()) return
        scanLoading = true
        scanError = null
        scope.launch {
            val result = viewModel.fetchProductByBarcode(clean)
            scanLoading = false
            when (result) {
                is BarcodeLookupResult.Success -> {
                    soundManager.playSound("power_up")
                    showScannerDialog = false
                    onFoodSelected(result.food.id)
                }
                BarcodeLookupResult.NotFound -> {
                    soundManager.playSound("error")
                    manualBarcodeQuery = clean
                    scanError = "Nessun alimento trovato per il codice: $clean. Puoi cercarlo per nome o crearlo manualmente."
                    showScannerDialog = true
                }
                is BarcodeLookupResult.NetworkError -> {
                    soundManager.playSound("error")
                    manualBarcodeQuery = clean
                    scanError = result.message
                    showScannerDialog = true
                }
            }
        }
    }

    fun startCameraScan() {
        try {
            val options = GmsBarcodeScannerOptions.Builder()
                .setBarcodeFormats(
                    Barcode.FORMAT_QR_CODE,
                    Barcode.FORMAT_EAN_13,
                    Barcode.FORMAT_EAN_8,
                    Barcode.FORMAT_UPC_A,
                    Barcode.FORMAT_UPC_E,
                    Barcode.FORMAT_CODE_128
                )
                .enableAutoZoom()
                .build()
            val scanner = GmsBarcodeScanning.getClient(context, options)
            scanner.startScan()
                .addOnSuccessListener { barcode ->
                    val rawValue = barcode.rawValue
                    if (!rawValue.isNullOrBlank()) {
                        lookupBarcode(rawValue)
                    }
                }
                .addOnFailureListener { e ->
                    Log.w(SCREEN_TAG, "GMS barcode scan failed or cancelled", e)
                    val message = e.message.orEmpty()
                    if (message.contains("cancel", ignoreCase = true) || message.contains("16", ignoreCase = true)) {
                        // User cancelled scan normally, do not display error dialog
                    } else {
                        scanError = "Scansione con fotocamera non disponibile. Puoi inserire il codice a barre manualmente qui sotto."
                        showScannerDialog = true
                    }
                }
        } catch (e: Exception) {
            Log.w(SCREEN_TAG, "GMS scanner initiation failed", e)
            scanError = "Scansione non supportata su questo dispositivo. Inserisci il codice a barre manualmente."
            showScannerDialog = true
        }
    }

    val isNothing = MaterialTheme.isNothingOs
    Column(modifier = Modifier.fillMaxSize().background(if (isNothing) NothingBlack else MaterialTheme.colorScheme.background).imePadding()) {
        Column(modifier = Modifier.padding(if (isNothing) 0.dp else 16.dp).weight(1f)) {
            if (isNothing) {
                NothingScreenTopBar(
                    title = "Aggiungi Alimento",
                    subtitle = "TARGET // ${MealTypes.displayName(mealType).uppercase()}",
                    showLiveDot = true,
                    onBackClick = onNavigateBack
                )
            } else {
                FoodLabScreenHeader(
                    title = "Aggiungi alimento",
                    subtitle = "Aggiunta a ${MealTypes.displayName(mealType)}",
                    onBack = onNavigateBack
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .then(if (isNothing) Modifier.padding(horizontal = 16.dp) else Modifier)
            ) {
            Spacer(modifier = Modifier.height(if (isNothing) 12.dp else 16.dp))

            // Search Input (isolated so keystrokes never recompose the food list)
            SearchQueryInputBar(
                searchQueryFlow = viewModel.searchQuery,
                isNothing = isNothing,
                onQueryChange = viewModel::updateSearchQuery,
                onClearClick = {
                    appleHaptics.tactileClick()
                    viewModel.updateSearchQuery("")
                },
                onScanDishClick = {
                    appleHaptics.tactileClick()
                    showMediaSourcePicker = true
                },
                onScanBarcodeClick = {
                    appleHaptics.tactileClick()
                    scanError = null
                    startCameraScan()
                }
            )

            // Graceful Non-blocking Offline Banner
            SearchDisclosure(visible = isOffline || searchError != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .border(0.5.dp, AppleOrange.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                    shape = RoundedCornerShape(14.dp),
                    color = AppleOrange.copy(alpha = 0.12f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.WifiOff,
                                contentDescription = "Offline",
                                tint = AppleOrange,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Offline: mostrati i cibi salvati in locale",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        TextButton(
                            onClick = {
                                appleHaptics.tactileClick()
                                viewModel.retryOnlineSearch()
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Riprova",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = AppleOrange
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Compact Segmented Control
            val filterOptions = SEARCH_FILTER_OPTIONS
            if (isNothing) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    filterOptions.forEach { filter ->
                        val isSelected = selectedFilter == filter
                        val displayLabel = when (filter) {
                            "TUTTI" -> "TUTTI"
                            "PREFERITI" -> "PREF."
                            "I MIEI CIBI" -> "MIEI"
                            "RICETTE" -> "RICETTE"
                            "COMBINAZIONI" -> "COMBO"
                            else -> filter
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (isSelected) NothingTextDisplay else NothingSurfaceRaised)
                                .border(1.dp, if (isSelected) NothingTextDisplay else NothingBorderVisible, RoundedCornerShape(999.dp))
                                .clickable {
                                    appleHaptics.selectionTick()
                                    selectedFilter = filter
                                }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = displayLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = NothingMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = if (isSelected) NothingBlack else NothingTextSecondary
                            )
                        }
                    }
                }
            } else {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.6f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        filterOptions.forEach { filter ->
                            val isSelected = selectedFilter == filter
                            val displayLabel = when(filter) {
                                "TUTTI" -> "Tutti"
                                "PREFERITI" -> "Preferiti"
                                "I MIEI CIBI" -> "Miei Cibi"
                                "RICETTE" -> "Ricette"
                                "COMBINAZIONI" -> "Combo"
                                else -> filter
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.surface
                                        else Color.Transparent
                                    )
                                    .border(
                                        width = if (isSelected) 0.5.dp else 0.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f) else Color.Transparent,
                                        shape = RoundedCornerShape(9.dp)
                                    )
                                    .applePressEffect(pressedScale = 0.96f) {
                                        appleHaptics.selectionTick()
                                        selectedFilter = filter
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = displayLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 11.sp
                                    ),
                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val displayedResults by produceState<List<FoodItem>>(
                initialValue = searchResults,
                searchResults,
                selectedFilter
            ) {
                value = if (selectedFilter == "TUTTI" || selectedFilter == "COMBINAZIONI") {
                    searchResults
                } else if (searchResults.size <= 100) {
                    filterSearchFoods(searchResults, selectedFilter)
                } else {
                    withContext(Dispatchers.Default) {
                        filterSearchFoods(searchResults, selectedFilter)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isQueryBlank) "RECENTI E PREFERITI" else "${displayedResults.size} RISULTATI",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isQueryBlank) "Subito disponibili" else "Ordinati per pertinenza",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val animateSkeleton = animatorDurationScale() > 0f && !MaterialTheme.isNothingOs
            val skeletonAlphaState = if (isSearchLoading && selectedFilter != "COMBINAZIONI" && animateSkeleton) {
                val infiniteTransition = rememberInfiniteTransition(label = "skeletonPulse")
                infiniteTransition.animateFloat(
                    initialValue = 0.3f,
                    targetValue = 0.75f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(750, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "skeletonAlpha"
                )
            } else {
                null
            }

            val listState = rememberLazyListState()

            // Main Single Scrollable Area
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Compact Collapsible Already Logged Section
                if (mealsInThisCategory.isNotEmpty()) {
                    item(key = "logged_meals_card", contentType = "logged_meals_card") {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .applePressEffect(pressedScale = 0.99f) {
                                    appleHaptics.tactileClick()
                                    isLoggedMealsExpanded = !isLoggedMealsExpanded
                                }
                                .border(
                                    0.5.dp,
                                    mealAccentColor(mealType).copy(alpha = 0.35f),
                                    RoundedCornerShape(16.dp)
                                ),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(4.dp)
                                                .height(18.dp)
                                                .background(mealAccentColor(mealType), RoundedCornerShape(99.dp))
                                        )
                                        Text(
                                            text = "${MealTypes.displayName(mealType)}: ${mealsInThisCategory.size} alimenti (${totalCategoryCalories} kcal)",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = if (isLoggedMealsExpanded) "Nascondi" else "Mostra",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = mealAccentColor(mealType)
                                        )
                                        Icon(
                                            imageVector = if (isLoggedMealsExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                            contentDescription = if (isLoggedMealsExpanded) "Nascondi" else "Mostra",
                                            tint = mealAccentColor(mealType),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                SearchDisclosure(visible = isLoggedMealsExpanded) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        mealsInThisCategory.forEach { meal ->
                                            val accent = mealAccentColor(mealType)
                                            Surface(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f), RoundedCornerShape(14.dp)),
                                                shape = RoundedCornerShape(14.dp),
                                                color = MaterialTheme.colorScheme.surfaceContainer
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable { mealToEdit = meal }
                                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(
                                                        modifier = Modifier.weight(1f),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .width(3.dp)
                                                                .height(30.dp)
                                                                .background(accent, RoundedCornerShape(16.dp))
                                                        )
                                                        Spacer(modifier = Modifier.width(10.dp))
                                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                            Text(
                                                                text = meal.foodName, 
                                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), 
                                                                color = MaterialTheme.colorScheme.onSurface,
                                                                maxLines = 1,
                                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                                            )
                                                            Text(
                                                                text = "${meal.quantityGrams}g  •  ${meal.calories} kcal  •  P: ${meal.protein.toInt()}g C: ${meal.carbs.toInt()}g F: ${meal.fat.toInt()}g", 
                                                                style = MaterialTheme.typography.labelSmall, 
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                    }
                                                    IconButton(
                                                        onClick = { 
                                                            soundManager.playSound("click")
                                                            mealToEdit = meal 
                                                        },
                                                        modifier = Modifier.size(36.dp)
                                                    ) {
                                                        Icon(
                                                            Icons.Default.Edit, 
                                                            contentDescription = "Edit quantity", 
                                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.size(16.dp)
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

                // Results Container Header
                item(key = "results_header", contentType = "results_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isQueryBlank) "RECENTI E PREFERITI" else "RISULTATI RICERCA",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${displayedResults.size}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (selectedFilter == "COMBINAZIONI") {
                    if (mealsInThisCategory.isNotEmpty()) {
                        item(key = "save_combination_btn", contentType = "save_combination_btn") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                                    .border(1.dp, MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                    .clickable {
                                        soundManager.playSound("click")
                                        templateNameInput = "Combinazione ${MealTypes.displayName(mealType)} ${templates.size + 1}"
                                        showSaveTemplateDialog = true
                                    }
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Default.AddCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "SALVA ${MealTypes.displayName(mealType).uppercase()} COME COMBINAZIONE",
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    if (templates.isEmpty()) {
                        item(key = "empty_combinations", contentType = "empty_combinations") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(18.dp))
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        "NESSUNA COMBINAZIONE SALVATA",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                    if (mealsInThisCategory.isEmpty()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            "Aggiungi degli alimenti per salvarli insieme come combinazione rapida.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        items(
                            items = templates,
                            key = { it.template.id },
                            contentType = { "combination_template" }
                        ) { templateWithItems ->
                            val t = templateWithItems.template
                            val servings = t.servings.coerceAtLeast(1)
                            val templateFoodList = templateWithItems.items
                            val perServingTotalCals = templateFoodList.sumOf {
                                (it.caloriesPer100g * (it.quantityGrams / servings).coerceIn(1, 5_000)) / 100
                            }
                            
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), RoundedCornerShape(18.dp)),
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(t.name, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
                                            val portionSuffix = if (servings > 1) " (1/$servings porz.)" else ""
                                            Text("${templateFoodList.size} alimenti$portionSuffix  •  $perServingTotalCals kcal", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            IconButton(onClick = {
                                                soundManager.playSound("error")
                                                viewModel.deleteTemplate(t.id)
                                            }, modifier = Modifier.size(48.dp)) {
                                                Icon(Icons.Default.Delete, contentDescription = "Elimina combinazione", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                            }
                                            Button(
                                                onClick = {
                                                    soundManager.playSound("coin")
                                                    viewModel.logTemplate(templateWithItems, currentDate, mealType)
                                                },
                                                shape = RoundedCornerShape(16.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer)
                                            ) {
                                                Text("AGGIUNGI", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        templateFoodList.forEach { item ->
                                            val qty = (item.quantityGrams / servings).coerceIn(1, 5_000)
                                            val cals = (item.caloriesPer100g * qty) / 100
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text("• ${item.foodName} (${qty}g)", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("$cals kcal", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    if (isSearchLoading) {
                        if (isNothing) {
                            item(key = "nothing_loading", contentType = "nothing_loading") {
                                NothingLoadingIndicator(
                                    label = "SEARCHING CATALOG...",
                                    segments = 18,
                                    modifier = Modifier.padding(vertical = 24.dp)
                                )
                            }
                        } else {
                            items(
                                count = 3,
                                key = { index -> "skeleton_$index" },
                                contentType = { "skeleton_card" }
                            ) {
                                SkeletonSearchCard(
                                    alphaProvider = { skeletonAlphaState?.value ?: 0.55f }
                                )
                            }
                        }
                    }

                    if (displayedResults.isEmpty() && !isSearchLoading) {
                        item(key = "search_empty_state", contentType = "search_empty_state") {
                            val currentQueryText by viewModel.searchQuery.collectAsStateWithLifecycle()
                            val trimmed = currentQueryText.trim()
                            val isBarcode = trimmed.isNotEmpty() && trimmed.all { it.isDigit() }
                            val barcodeParam = if (isBarcode) trimmed else ""
                            val nameParam = if (!isBarcode) trimmed else ""
                            if (isNothing) {
                                NothingEmptyState(
                                    title = if (currentQueryText.isBlank()) "CATALOGO VUOTO" else "NESSUN RISULTATO",
                                    description = if (currentQueryText.isBlank()) "Nessun alimento salvato." else "Nessun alimento trovato per \"$currentQueryText\".",
                                    actionText = "CREA ALIMENTO",
                                    onAction = { onNavigateToCreateFood(barcodeParam, nameParam) }
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(16.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                        .padding(32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Image(
                                            painter = androidx.compose.ui.res.painterResource(R.drawable.foodlab_mascot_duo),
                                            contentDescription = null,
                                            modifier = Modifier.size(72.dp)
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        Text(
                                            if (currentQueryText.isBlank()) "Nessun alimento salvato" else "Nessun risultato trovato per \"$currentQueryText\".",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        Button(
                                            onClick = { onNavigateToCreateFood(barcodeParam, nameParam) },
                                            shape = RoundedCornerShape(14.dp)
                                        ) {
                                            Text("CREA ALIMENTO")
                                        }
                                    }
                                }
                            }
                        }
                    } else if (displayedResults.isNotEmpty()) {
                        items(items = displayedResults, key = { it.id }, contentType = { "search_food" }) { food ->
                            SearchFoodRow(
                                food = food,
                                currentDate = currentDate,
                                mealType = mealType,
                                context = context,
                                haptic = haptic,
                                soundManager = soundManager,
                                onFoodSelected = onFoodSelected,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onQuickLog = viewModel::quickLogFood
                            )
                        }

                        // Quick create action footer at bottom of results
                        if (selectedFilter != "COMBINAZIONI") {
                            item(key = "bottom_quick_create", contentType = "bottom_quick_create") {
                                if (isNothing) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        NothingPillButton(
                                            text = "+ ALIMENTO",
                                            onClick = {
                                                appleHaptics.tactileClick()
                                                val trimmed = viewModel.searchQuery.value.trim()
                                                val isBarcode = trimmed.isNotEmpty() && trimmed.all { it.isDigit() }
                                                val barcodeParam = if (isBarcode) trimmed else ""
                                                val nameParam = if (!isBarcode) trimmed else ""
                                                onNavigateToCreateFood(barcodeParam, nameParam)
                                            },
                                            isPrimary = false,
                                            modifier = Modifier.weight(1f),
                                            minHeight = 44.dp
                                        )
                                        NothingPillButton(
                                            text = "+ RICETTA",
                                            onClick = {
                                                appleHaptics.tactileClick()
                                                onNavigateToCreateRecipe()
                                            },
                                            isPrimary = false,
                                            modifier = Modifier.weight(1f),
                                            minHeight = 44.dp
                                        )
                                    }
                                } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(14.dp))
                                            .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                            .applePressEffect(pressedScale = 0.98f) {
                                                appleHaptics.tactileClick()
                                                val trimmed = viewModel.searchQuery.value.trim()
                                                val isBarcode = trimmed.isNotEmpty() && trimmed.all { it.isDigit() }
                                                val barcodeParam = if (isBarcode) trimmed else ""
                                                val nameParam = if (!isBarcode) trimmed else ""
                                                onNavigateToCreateFood(barcodeParam, nameParam)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                Icons.Default.Restaurant,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                "+ Nuovo Alimento",
                                                color = MaterialTheme.colorScheme.primary,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(14.dp))
                                            .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                            .applePressEffect(pressedScale = 0.98f) {
                                                appleHaptics.tactileClick()
                                                onNavigateToCreateRecipe()
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                Icons.Default.Cookie,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                "+ Ricetta",
                                                color = MaterialTheme.colorScheme.primary,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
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
    }

    mealToEdit?.let { meal ->
        EditMealEntryDialog(
            meal = meal,
            onDismiss = { mealToEdit = null },
            onSave = { newGrams ->
                dashboardViewModel.updateMealQuantity(meal, newGrams)
                viewModel.updateMealQuantity(meal, newGrams)
                android.widget.Toast.makeText(context, "Quantità aggiornata a ${newGrams}g", android.widget.Toast.LENGTH_SHORT).show()
                mealToEdit = null
            },
            onDelete = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                dashboardViewModel.deleteMealEntry(meal.id)
                viewModel.deleteMeal(meal.id)
                android.widget.Toast.makeText(context, "${meal.foodName} rimosso", android.widget.Toast.LENGTH_SHORT).show()
                mealToEdit = null
            }
        )
    }

    if (showSaveTemplateDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showSaveTemplateDialog = false }) {
            if (isNothing) {
                com.example.ui.theme.NothingDialogContainer(
                    onDismissRequest = { showSaveTemplateDialog = false },
                    title = "SALVA COMBINAZIONE",
                    subtitle = "${mealsInThisCategory.size} ALIMENTI // ${MealTypes.displayName(mealType).uppercase()}"
                ) {
                    NothingTextField(
                        value = templateNameInput,
                        onValueChange = { templateNameInput = it },
                        label = "NOME COMBINAZIONE",
                        placeholder = "es. ${MealTypes.displayName(mealType)} preferita"
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NothingPillButton(
                            text = "ANNULLA",
                            onClick = { showSaveTemplateDialog = false },
                            isPrimary = false,
                            modifier = Modifier.weight(1f),
                            minHeight = 44.dp
                        )
                        NothingPillButton(
                            text = "SALVA",
                            onClick = {
                                if (templateNameInput.isNotBlank()) {
                                    soundManager.playSound("coin")
                                    viewModel.saveMealGroupAsTemplate(templateNameInput.trim(), mealsInThisCategory)
                                    showSaveTemplateDialog = false
                                    templateNameInput = ""
                                }
                            },
                            isPrimary = true,
                            modifier = Modifier.weight(1f),
                            minHeight = 44.dp
                        )
                    }
                }
                return@Dialog
            }

            val isNeo = MaterialTheme.isNeoBrutalist
            val dialogShape = if (isNeo) RoundedCornerShape(12.dp) else RoundedCornerShape(16.dp)
            val dialogBorder = if (isNeo) BorderStroke(2.dp, Color.Black) else null
            val dialogBg = if (isNeo) Color.White else MaterialTheme.colorScheme.surfaceContainer

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .then(
                        if (isNeo) Modifier.neoHardShadow(offset = 5.dp, color = Color.Black, cornerRadius = 12.dp)
                        else Modifier
                    ),
                shape = dialogShape,
                colors = CardDefaults.cardColors(containerColor = dialogBg),
                border = dialogBorder
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("SALVA COME COMBINAZIONE", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text("Salva questi ${mealsInThisCategory.size} alimenti di ${MealTypes.displayName(mealType)} come combinazione rapida.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    
                    OutlinedTextField(
                        value = templateNameInput,
                        onValueChange = { templateNameInput = it },
                        label = { Text("NOME COMBINAZIONE") },
                        placeholder = { Text("es. ${MealTypes.displayName(mealType)} preferita") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { showSaveTemplateDialog = false },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("ANNULLA")
                        }
                        Button(
                            onClick = {
                                if (templateNameInput.isNotBlank()) {
                                    soundManager.playSound("coin")
                                    viewModel.saveMealGroupAsTemplate(templateNameInput.trim(), mealsInThisCategory)
                                    showSaveTemplateDialog = false
                                    templateNameInput = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("SALVA")
                        }
                    }
                }
            }
        }
    }

    if (scanLoading) {
        androidx.compose.ui.window.Dialog(onDismissRequest = {}) {
            if (isNothing) {
                com.example.ui.theme.NothingSurfaceCard(showDotGrid = true) {
                    NothingLoadingIndicator(
                        label = "SCANNING BARCODE...",
                        segments = 16
                    )
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Text(
                            "Ricerca alimento da codice a barre...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }

    if (showScannerDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showScannerDialog = false }) {
            if (isNothing) {
                com.example.ui.theme.NothingDialogContainer(
                    onDismissRequest = { showScannerDialog = false },
                    title = "CODICE A BARRE",
                    subtitle = "EAN // UPC LOOKUP"
                ) {
                    if (scanError != null) {
                        Text(
                            text = "[ERROR] ${scanError.orEmpty()}",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = NothingMonoFontFamily),
                            color = NothingRed
                        )
                    }
                    NothingTextField(
                        value = manualBarcodeQuery,
                        onValueChange = { input -> manualBarcodeQuery = input.filter { it.isDigit() }.take(32) },
                        label = "CODICE A BARRE",
                        placeholder = "8001234567890",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Search)
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NothingPillButton(
                            text = "CAMERA",
                            onClick = {
                                showScannerDialog = false
                                startCameraScan()
                            },
                            isPrimary = false,
                            modifier = Modifier.weight(1f),
                            minHeight = 44.dp
                        )
                        NothingPillButton(
                            text = "CERCA",
                            onClick = { if (manualBarcodeQuery.isNotBlank()) lookupBarcode(manualBarcodeQuery) },
                            enabled = manualBarcodeQuery.isNotBlank(),
                            isPrimary = true,
                            modifier = Modifier.weight(1f),
                            minHeight = 44.dp
                        )
                    }
                    NothingPillButton(
                        text = "+ CREA MANUALMENTE",
                        onClick = {
                            showScannerDialog = false
                            val isBarcode = manualBarcodeQuery.isNotBlank() && manualBarcodeQuery.all { it.isDigit() }
                            val barcodeParam = if (isBarcode) manualBarcodeQuery.trim() else ""
                            val nameParam = if (!isBarcode) manualBarcodeQuery.trim() else ""
                            onNavigateToCreateFood(barcodeParam, nameParam)
                        },
                        isPrimary = false,
                        modifier = Modifier.fillMaxWidth(),
                        minHeight = 40.dp
                    )
                }
                return@Dialog
            }

            val isNeo = MaterialTheme.isNeoBrutalist
            val scannerShape = if (isNeo) RoundedCornerShape(12.dp) else RoundedCornerShape(20.dp)
            val scannerBorder = if (isNeo) BorderStroke(2.dp, Color.Black) else null
            val scannerBg = if (isNeo) Color.White else MaterialTheme.colorScheme.surfaceContainer

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .then(
                        if (isNeo) Modifier.neoHardShadow(offset = 5.dp, color = Color.Black, cornerRadius = 12.dp)
                        else Modifier
                    ),
                shape = scannerShape,
                colors = CardDefaults.cardColors(containerColor = scannerBg),
                border = scannerBorder
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "CODICE A BARRE",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        IconButton(onClick = { showScannerDialog = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Chiudi", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    if (scanError != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = scanError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Text(
                        "Digita o incolla il codice a barre per cercarlo nel database:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = manualBarcodeQuery,
                        onValueChange = { input ->
                            manualBarcodeQuery = input.filter { it.isDigit() }.take(32)
                        },
                        label = { Text("Codice a barre (EAN / UPC)") },
                        placeholder = { Text("es. 8001234567890") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Search),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                showScannerDialog = false
                                startCameraScan()
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Fotocamera", style = MaterialTheme.typography.labelMedium)
                        }

                        Button(
                            onClick = {
                                if (manualBarcodeQuery.isNotBlank()) {
                                    lookupBarcode(manualBarcodeQuery)
                                }
                            },
                            enabled = manualBarcodeQuery.isNotBlank(),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Cerca", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }

                    TextButton(
                        onClick = {
                            showScannerDialog = false
                            val isBarcode = manualBarcodeQuery.isNotBlank() && manualBarcodeQuery.all { it.isDigit() }
                            val barcodeParam = if (isBarcode) manualBarcodeQuery.trim() else ""
                            val nameParam = if (!isBarcode) manualBarcodeQuery.trim() else ""
                            onNavigateToCreateFood(barcodeParam, nameParam)
                        },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            "+ Crea nuovo alimento manualmente",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }

    if (showMediaSourcePicker) {
        ModalBottomSheet(
            onDismissRequest = { showMediaSourcePicker = false },
            shape = RoundedCornerShape(topStart = if (isNothing) 16.dp else 24.dp, topEnd = if (isNothing) 16.dp else 24.dp),
            containerColor = if (isNothing) NothingSurface else MaterialTheme.colorScheme.surfaceContainerHigh,
            scrimColor = if (isNothing) Color(0xCC000000) else BottomSheetDefaults.ScrimColor
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isNothing) {
                    com.example.ui.theme.NothingBottomSheetHeader(
                        title = "SCANSIONA PIATTO",
                        subtitle = "SELEZIONA SORGENTE IMMAGINE",
                        onClose = { showMediaSourcePicker = false }
                    )
                    NothingPillButton(
                        text = "SCATTA FOTO CON FOTOCAMERA",
                        onClick = {
                            appleHaptics.tactileClick()
                            showMediaSourcePicker = false
                            cameraCaptureLauncher.launch(null)
                        },
                        isPrimary = true,
                        modifier = Modifier.fillMaxWidth(),
                        minHeight = 48.dp
                    )
                    NothingPillButton(
                        text = "SCEGLI DA GALLERIA",
                        onClick = {
                            appleHaptics.tactileClick()
                            showMediaSourcePicker = false
                            photoPickerLauncher.launch(
                                androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        isPrimary = false,
                        modifier = Modifier.fillMaxWidth(),
                        minHeight = 48.dp
                    )
                } else {
                Text(
                    text = "Scansiona piatto",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Scatta una foto o sceglila dalla galleria per stimare calorie e macronutrienti.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(4.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            appleHaptics.tactileClick()
                            showMediaSourcePicker = false
                            cameraCaptureLauncher.launch(null)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text("Scatta foto con fotocamera", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                            Text("Fotografa il piatto direttamente", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            appleHaptics.tactileClick()
                            showMediaSourcePicker = false
                            photoPickerLauncher.launch(
                                androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = null,
                            tint = Color(0xFF818CF8)
                        )
                        Column {
                            Text("Scegli da galleria", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                            Text("Seleziona una foto recente", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                }
            }
        }
    }

    GeminiFoodScanSheet(
        uiState = geminiScanUiState,
        currentMealType = mealType,
        currentDate = currentDate,
        onAdjustGrams = { grams ->
            geminiScanViewModel.updateAdjustedGrams(grams)
        },
        onConfirmMeal = { result, grams, targetMeal, date ->
            geminiScanViewModel.confirmAndLogMeal(result, grams, targetMeal, date)
            soundManager.playSound("power_up")
            appleHaptics.tactileClick()
        },
        onRetry = {
            geminiScanViewModel.retryLastScan()
        },
        onDismiss = {
            geminiScanViewModel.resetState()
        }
    )
}

@Composable
private fun SkeletonSearchCard(alphaProvider: () -> Float) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .graphicsLayer { alpha = alphaProvider() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(16.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.3f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f))
                )
            }
        }
    }
}

private fun filterSearchFoods(foods: List<FoodItem>, selectedFilter: String): List<FoodItem> {
    if (selectedFilter == "TUTTI" || selectedFilter == "COMBINAZIONI") return foods
    return foods.filter { food ->
        when (selectedFilter) {
            "I MIEI CIBI" -> food.id > 0 && food.brand != "Recipe"
            "RICETTE" -> food.brand == "Recipe"
            "PREFERITI" -> food.isFavorite
            else -> true
        }
    }
}

@Composable
private fun SearchQueryInputBar(
    searchQueryFlow: StateFlow<String>,
    isNothing: Boolean,
    onQueryChange: (String) -> Unit,
    onClearClick: () -> Unit,
    onScanDishClick: () -> Unit,
    onScanBarcodeClick: () -> Unit
) {
    val searchQuery by searchQueryFlow.collectAsStateWithLifecycle()
    val hasQuery = searchQuery.isNotBlank()

    if (isNothing) {
        NothingTextField(
            value = searchQuery,
            onValueChange = onQueryChange,
            label = "CERCA ALIMENTO",
            placeholder = "Nome, marca o codice a barre...",
            isUnderlineStyle = false,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            leadingContent = {
                Icon(
                    Icons.Default.Search,
                    contentDescription = "Cerca",
                    tint = NothingTextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            },
            trailingContent = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (hasQuery) {
                        IconButton(
                            onClick = onClearClick,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Cancella ricerca", tint = NothingTextSecondary, modifier = Modifier.size(16.dp))
                        }
                    }
                    IconButton(
                        onClick = onScanDishClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "Scansiona piatto", tint = NothingTextDisplay, modifier = Modifier.size(16.dp))
                    }
                    IconButton(
                        onClick = onScanBarcodeClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = "Scansiona codice a barre", tint = NothingRed, modifier = Modifier.size(16.dp))
                    }
                }
            }
        )
    } else {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Cerca alimento, marca, codice a barre...", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cerca", tint = MaterialTheme.colorScheme.primary) },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (hasQuery) {
                        IconButton(
                            onClick = onClearClick,
                            modifier = Modifier.applePressEffect(pressedScale = 0.96f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cancella ricerca",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(
                        onClick = onScanDishClick,
                        modifier = Modifier.applePressEffect(pressedScale = 0.96f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Scansiona piatto",
                            tint = Color(0xFF818CF8)
                        )
                    }
                    IconButton(
                        onClick = onScanBarcodeClick,
                        modifier = Modifier.applePressEffect(pressedScale = 0.96f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Scansiona codice a barre",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
            ),
            shape = RoundedCornerShape(18.dp)
        )
    }
}

@Composable
private fun SearchFoodRow(
    food: FoodItem,
    currentDate: String,
    mealType: String,
    context: Context,
    haptic: HapticFeedback,
    soundManager: SoundManager,
    onFoodSelected: (Int) -> Unit,
    onToggleFavorite: (FoodItem) -> Unit,
    onQuickLog: (FoodItem, String, String) -> Unit
) {
    val onClick = remember(food.id) {
        {
            soundManager.playSound("click")
            onFoodSelected(food.id)
        }
    }
    val onFav = remember(food) {
        { onToggleFavorite(food) }
    }
    val onAdd = remember(food, currentDate, mealType) {
        {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            soundManager.playSound("coin")
            onQuickLog(food, currentDate, mealType)
            android.widget.Toast.makeText(context, "${food.name} aggiunto a ${mealType.lowercase()}", android.widget.Toast.LENGTH_SHORT).show()
        }
    }
    SearchResultCard(
        food = food,
        showAddIcon = true,
        onClick = onClick,
        onToggleFavorite = onFav,
        onAddClick = onAdd
    )
}
