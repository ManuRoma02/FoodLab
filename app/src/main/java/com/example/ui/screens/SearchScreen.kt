package com.example.ui.screens

import android.content.Context
import android.util.Log
import androidx.compose.animation.core.*
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import com.example.ui.foundation.AppleSprings
import com.example.ui.foundation.CurtainModalOverlay
import com.example.ui.foundation.rememberSafeBottomInset
import com.example.ui.foundation.safeBottomInsetPadding
import com.example.ui.foundation.animatorDurationScale
import com.example.ui.foundation.rememberAppleHaptics
import com.example.ui.foundation.swipeToDismissCurtain
import com.example.ui.theme.AppSpacing
import com.example.ui.theme.NeoBrutalCornerRadiusCard
import com.example.ui.theme.NeoBrutalSurface
import com.example.ui.theme.NothingBlack
import com.example.ui.theme.NothingBorderVisible
import com.example.ui.theme.NothingEmptyState
import com.example.ui.theme.NothingLoadingIndicator
import com.example.ui.theme.NothingModalScrim
import com.example.ui.theme.NothingMonoFontFamily
import com.example.ui.theme.NothingPillButton
import com.example.ui.theme.NothingRed
import com.example.ui.theme.NothingScreenTopBar
import com.example.ui.theme.NothingSurface
import com.example.ui.theme.NothingSurfaceRaised
import com.example.ui.theme.NothingTextDisplay
import com.example.ui.theme.NothingTextSecondary
import com.example.ui.theme.NothingTextField
import com.example.ui.theme.FoodLabBackButton
import com.example.ui.theme.FoodLabCircleAddButton
import com.example.ui.theme.FoodLabMiniMacroPill
import com.example.ui.theme.FoodLabPalette
import com.example.ui.theme.concentricCornerRadius
import com.example.ui.theme.foodLabCardBorder
import com.example.ui.theme.formatItalianInt
import com.example.ui.theme.isNeoBrutalist
import com.example.ui.theme.isNothingOs
import com.example.ui.theme.neoHardShadow
import com.example.ui.theme.tabular
import com.example.ui.theme.tintedBorderStroke
import com.example.ui.theme.tintedSurfaceColor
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val SCREEN_TAG = "SearchScreen"
private val SEARCH_FILTER_OPTIONS = listOf("TUTTI", "PREFERITI", "I MIEI CIBI", "RICETTE", "COMBINAZIONI")

@Composable
private fun SearchDisclosure(
    visible: Boolean,
    content: @Composable () -> Unit
) {
    val motionAllowed = animatorDurationScale() > 0f
    val enterFade = fadeIn(tween(120, easing = AppleSprings.EaseOut))
    val exitFade = fadeOut(tween(80, easing = AppleSprings.EaseOut))
    AnimatedVisibility(
        visible = visible,
        enter = if (motionAllowed) {
            expandVertically(
                animationSpec = AppleSprings.DefaultSize,
                expandFrom = Alignment.Top
            ) + enterFade + scaleIn(
                initialScale = 0.97f,
                transformOrigin = TransformOrigin(0.5f, 0f),
                animationSpec = AppleSprings.SnappyFloat
            )
        } else {
            EnterTransition.None
        },
        exit = if (motionAllowed) {
            shrinkVertically(
                animationSpec = AppleSprings.DefaultSize,
                shrinkTowards = Alignment.Top
            ) + exitFade + scaleOut(
                targetScale = 0.97f,
                transformOrigin = TransformOrigin(0.5f, 0f),
                animationSpec = AppleSprings.SnappyFloat
            )
        } else {
            ExitTransition.None
        },
        content = { content() }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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
    val favoriteFoods by dashboardViewModel.favoriteFoods.collectAsStateWithLifecycle()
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
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingDeleteTemplateIds by remember { mutableStateOf<Set<Int>>(emptySet()) }
    val latestPendingDeleteIds by rememberUpdatedState(pendingDeleteTemplateIds)
    DisposableEffect(Unit) {
        onDispose {
            latestPendingDeleteIds.forEach { templateId ->
                viewModel.deleteTemplate(templateId)
            }
        }
    }
    var showScannerDialog by remember { mutableStateOf(false) }
    var manualBarcodeQuery by remember { mutableStateOf("") }
    var scanLoading by remember { mutableStateOf(false) }
    var scanError by remember { mutableStateOf<String?>(null) }
    var barcodeLookupJob by remember { mutableStateOf<Job?>(null) }
    var isSearchBannerDismissed by remember(isOffline, searchError) { mutableStateOf(false) }
    var selectedFilter by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("TUTTI") }

    LaunchedEffect(selectedFilter) {
        viewModel.setLocalOnlyFilter(selectedFilter != "TUTTI")
    }

    val geminiScanUiState by geminiScanViewModel.uiState.collectAsStateWithLifecycle()
    var showMediaSourcePicker by remember { mutableStateOf(false) }
    var wasSavingGeminiMeal by remember { mutableStateOf(false) }

    LaunchedEffect(geminiScanUiState) {
        when (val state = geminiScanUiState) {
            is GeminiScanUiState.Success -> {
                if (state.isSaving) wasSavingGeminiMeal = true
            }
            is GeminiScanUiState.Idle -> {
                if (wasSavingGeminiMeal) {
                    wasSavingGeminiMeal = false
                    soundManager.playSound("power_up")
                    appleHaptics.tactileClick()
                }
            }
            is GeminiScanUiState.Error -> {
                wasSavingGeminiMeal = false
            }
            else -> Unit
        }
    }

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
        wasSavingGeminiMeal = false
        geminiScanViewModel.resetState()
    }
    BackHandler(enabled = mealToEdit != null) { mealToEdit = null }
    BackHandler(enabled = showScannerDialog) {
        barcodeLookupJob?.cancel()
        barcodeLookupJob = null
        showScannerDialog = false
        scanLoading = false
        scanError = null
    }

    fun lookupBarcode(code: String) {
        val clean = code.trim()
        if (clean.isBlank()) return
        barcodeLookupJob?.cancel()
        scanLoading = true
        scanError = null
        barcodeLookupJob = scope.launch {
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
        launchGmsBarcodeScan(
            context = context,
            tag = SCREEN_TAG,
            onBarcode = { rawValue -> lookupBarcode(rawValue) },
            onError = { message ->
                scanError = message
                showScannerDialog = true
            }
        )
    }

    LaunchedEffect(Unit) {
        prefetchBarcodeScannerModule(context, SCREEN_TAG)
    }

    val isNothing = MaterialTheme.isNothingOs
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isNothing) NothingBlack else MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(if (isNothing) 0.dp else AppSpacing.Default).weight(1f)) {
            if (isNothing) {
                NothingScreenTopBar(
                    title = "Aggiungi Alimento",
                    subtitle = "TARGET: ${MealTypes.displayName(mealType).uppercase()}",
                    showLiveDot = true,
                    onBackClick = onNavigateBack
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = AppSpacing.Micro),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    FoodLabBackButton(onClick = onNavigateBack)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Aggiungi alimento",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.3).sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = "Aggiunta a ${MealTypes.displayName(mealType)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = FoodLabPalette.TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .then(if (isNothing) Modifier.padding(horizontal = AppSpacing.Default) else Modifier)
            ) {
            Spacer(modifier = Modifier.height(if (isNothing) AppSpacing.Tight else AppSpacing.Default))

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

            if (!isNothing) {
                Spacer(modifier = Modifier.height(AppSpacing.Tight))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    val actionShape = RoundedCornerShape(999.dp)
                    val barcodeBorder = tintedBorderStroke(FoodLabPalette.Blue, 0.30f)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(actionShape)
                            .background(tintedSurfaceColor(FoodLabPalette.Blue, FoodLabPalette.CardDark, 0.14f))
                            .border(barcodeBorder.width, barcodeBorder.brush, actionShape)
                            .applePressEffect(pressedScale = 0.96f) {
                                appleHaptics.tactileClick()
                                scanError = null
                                startCameraScan()
                            }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = null,
                                tint = FoodLabPalette.Blue,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Barcode",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = FoodLabPalette.Blue,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    val photoBorder = tintedBorderStroke(FoodLabPalette.Purple, 0.30f)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(actionShape)
                            .background(tintedSurfaceColor(FoodLabPalette.Purple, FoodLabPalette.CardDark, 0.14f))
                            .border(photoBorder.width, photoBorder.brush, actionShape)
                            .applePressEffect(pressedScale = 0.96f) {
                                appleHaptics.tactileClick()
                                showMediaSourcePicker = true
                            }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = FoodLabPalette.Purple,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Foto AI",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = FoodLabPalette.Purple,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    val createBorder = tintedBorderStroke(FoodLabPalette.ProteinGreen, 0.30f)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(actionShape)
                            .background(tintedSurfaceColor(FoodLabPalette.ProteinGreen, FoodLabPalette.CardDark, 0.14f))
                            .border(createBorder.width, createBorder.brush, actionShape)
                            .applePressEffect(pressedScale = 0.96f) {
                                appleHaptics.tactileClick()
                                val trimmed = viewModel.searchQuery.value.trim()
                                val isBarcode = trimmed.isNotEmpty() && trimmed.all { it.isDigit() }
                                onNavigateToCreateFood(if (isBarcode) trimmed else "", if (!isBarcode) trimmed else "")
                            }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = FoodLabPalette.ProteinGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Crea",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = FoodLabPalette.ProteinGreen,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Graceful Non-blocking Offline / Error Banner (swipe up to dismiss)
            val hasSearchError = searchError != null
            val isRemoteNoticeOnly = hasSearchError && !isOffline
            val compactRemoteBanner = isRemoteNoticeOnly && searchResults.isNotEmpty()
            val bannerAccent = if (isOffline) FoodLabPalette.CarbsAmber else FoodLabPalette.TextMuted
            val bannerMessage = when {
                hasSearchError -> searchError ?: "Ricerca online temporaneamente non disponibile. Mostrati i risultati locali."
                else -> "Sei offline: mostrati i cibi salvati in locale."
            }
            SearchDisclosure(visible = (isOffline || hasSearchError) && !isSearchBannerDismissed) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = AppSpacing.Tight)
                        .swipeToDismissCurtain(
                            fromBottom = false,
                            enabled = true,
                            onDismiss = { isSearchBannerDismissed = true }
                        )
                        .border(
                            0.5.dp,
                            bannerAccent.copy(alpha = if (isOffline) 0.4f else 0.28f),
                            RoundedCornerShape(14.dp)
                        ),
                    shape = RoundedCornerShape(14.dp),
                    color = bannerAccent.copy(alpha = if (isOffline) 0.12f else 0.08f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = AppSpacing.Default,
                                vertical = if (compactRemoteBanner) AppSpacing.Micro else AppSpacing.Tight
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                        ) {
                            Icon(
                                imageVector = if (isOffline) Icons.Default.WifiOff else Icons.Default.CloudOff,
                                contentDescription = if (isOffline) "Offline" else "Avviso ricerca online",
                                tint = bannerAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = bannerMessage,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isOffline) FontWeight.Medium else FontWeight.Normal
                                ),
                                color = if (isOffline) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = if (compactRemoteBanner) 1 else 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (!isQueryBlank) {
                            TextButton(
                                onClick = {
                                    appleHaptics.tactileClick()
                                    isSearchBannerDismissed = false
                                    viewModel.retryOnlineSearch()
                                },
                                contentPadding = PaddingValues(horizontal = AppSpacing.Tight, vertical = AppSpacing.Micro)
                            ) {
                                Text(
                                    text = "Riprova",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isOffline) bannerAccent else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(AppSpacing.Tight))

            // Compact Segmented Control
            val filterOptions = SEARCH_FILTER_OPTIONS
            if (isNothing) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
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
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (isSelected) NothingTextDisplay else NothingSurfaceRaised)
                                .border(1.dp, if (isSelected) NothingTextDisplay else NothingBorderVisible, RoundedCornerShape(999.dp))
                                .applePressEffect(pressedScale = 0.97f) {
                                    appleHaptics.selectionTick()
                                    selectedFilter = filter
                                }
                                .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = displayLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = NothingMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = if (isSelected) NothingBlack else NothingTextSecondary
                            )
                        }
                    }
                }
            } else {
                val filterTrackShape = RoundedCornerShape(999.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(filterTrackShape)
                        .background(FoodLabPalette.CardLow)
                        .border(1.dp, Color.White.copy(alpha = 0.08f), filterTrackShape)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .padding(AppSpacing.Micro),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
                    ) {
                        filterOptions.forEach { filter ->
                            val isSelected = selectedFilter == filter
                            val displayLabel = when (filter) {
                                "TUTTI" -> "Tutti"
                                "PREFERITI" -> "Preferiti"
                                "I MIEI CIBI" -> "Miei"
                                "RICETTE" -> "Ricette"
                                "COMBINAZIONI" -> "Combo"
                                else -> filter
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (isSelected) Color.White else Color.Transparent)
                                    .applePressEffect(pressedScale = 0.96f) {
                                        appleHaptics.selectionTick()
                                        selectedFilter = filter
                                    }
                                    .padding(horizontal = AppSpacing.Micro),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = displayLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 11.sp
                                    ),
                                    color = if (isSelected) Color.Black else FoodLabPalette.TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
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
                    text = if (isQueryBlank) "Recenti e preferiti" else "${displayedResults.size} risultati",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp).tabular,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = when {
                        isSearchLoading && displayedResults.isNotEmpty() -> "Aggiornamento…"
                        isQueryBlank -> "Subito disponibili"
                        else -> "Ordinati per pertinenza"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSearchLoading && displayedResults.isNotEmpty()) FoodLabPalette.Emerald else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val animateSkeleton = animatorDurationScale() > 0f && !MaterialTheme.isNothingOs
            val skeletonAlphaState = if (
                isSearchLoading &&
                selectedFilter != "COMBINAZIONI" &&
                animateSkeleton &&
                displayedResults.isEmpty()
            ) {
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
            val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
            val safeNavBottomInset = rememberSafeBottomInset(includeIme = false)
            val listBottomInset = if (isImeVisible) 0.dp else safeNavBottomInset
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = listBottomInset + AppSpacing.Medium),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
            ) {
                // Compact Collapsible Already Logged Section
                if (mealsInThisCategory.isNotEmpty()) {
                    item(key = "logged_meals_card", contentType = "logged_meals_card") {
                        val loggedCardShape = RoundedCornerShape(
                            if (MaterialTheme.isNeoBrutalist) NeoBrutalCornerRadiusCard else 20.dp
                        )
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .applePressEffect(pressedScale = 0.99f) {
                                    appleHaptics.tactileClick()
                                    isLoggedMealsExpanded = !isLoggedMealsExpanded
                                }
                                .border(
                                    1.dp,
                                    mealAccentColor(mealType).copy(alpha = 0.30f),
                                    loggedCardShape
                                ),
                            shape = loggedCardShape,
                            color = FoodLabPalette.CardDark
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(4.dp)
                                                .height(18.dp)
                                                .background(mealAccentColor(mealType), RoundedCornerShape(99.dp))
                                        )
                                        Text(
                                            text = "${MealTypes.displayName(mealType)}: ${mealsInThisCategory.size} alimenti (${formatItalianInt(totalCategoryCalories)} kcal)",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold).tabular,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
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
                                            .padding(top = AppSpacing.Tight),
                                        verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                                    ) {
                                        mealsInThisCategory.forEach { meal ->
                                            val accent = mealAccentColor(mealType)
                                            Surface(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .applePressEffect(pressedScale = 0.97f) {
                                                        appleHaptics.tactileClick()
                                                        mealToEdit = meal
                                                    },
                                                shape = RoundedCornerShape(16.dp),
                                                color = FoodLabPalette.CardElevated,
                                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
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
                                                                .width(3.dp)
                                                                .height(30.dp)
                                                                .background(accent, RoundedCornerShape(16.dp))
                                                        )
                                                        Spacer(modifier = Modifier.width(AppSpacing.Tight))
                                                        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro)) {
                                                            Text(
                                                                text = meal.foodName,
                                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                                color = MaterialTheme.colorScheme.onSurface,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            Text(
                                                                text = "${meal.quantityGrams} g • ${formatItalianInt(meal.calories)} kcal",
                                                                style = MaterialTheme.typography.labelSmall.tabular,
                                                                color = FoodLabPalette.TextMuted
                                                            )
                                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                                FoodLabMiniMacroPill(text = "P ${meal.protein.toInt()}g", accentColor = FoodLabPalette.ProteinGreen)
                                                                FoodLabMiniMacroPill(text = "C ${meal.carbs.toInt()}g", accentColor = FoodLabPalette.CarbsAmber)
                                                                FoodLabMiniMacroPill(text = "F ${meal.fat.toInt()}g", accentColor = FoodLabPalette.FatCyan)
                                                            }
                                                        }
                                                    }
                                                    IconButton(
                                                        onClick = {
                                                            soundManager.playSound("click")
                                                            mealToEdit = meal
                                                        },
                                                        modifier = Modifier.size(48.dp)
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

                if (selectedFilter == "COMBINAZIONI") {
                    val visibleTemplates = templates.filterNot { it.template.id in pendingDeleteTemplateIds }
                    if (mealsInThisCategory.isNotEmpty()) {
                        item(key = "save_combination_btn", contentType = "save_combination_btn") {
                            val comboPillShape = RoundedCornerShape(999.dp)
                            val comboPillBorder = tintedBorderStroke(FoodLabPalette.Emerald, 0.30f)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(comboPillShape)
                                    .background(tintedSurfaceColor(FoodLabPalette.Emerald, FoodLabPalette.CardLow, 0.14f))
                                    .border(comboPillBorder.width, comboPillBorder.brush, comboPillShape)
                                    .applePressEffect(pressedScale = 0.97f) {
                                        soundManager.playSound("click")
                                        templateNameInput = "Combinazione ${MealTypes.displayName(mealType)} ${visibleTemplates.size + 1}"
                                        showSaveTemplateDialog = true
                                    }
                                    .padding(AppSpacing.Default),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Default.AddCircle,
                                        contentDescription = null,
                                        tint = FoodLabPalette.Emerald,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(AppSpacing.Tight))
                                    Text(
                                        "Salva ${MealTypes.displayName(mealType)} come combinazione",
                                        color = FoodLabPalette.Emerald,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    if (visibleTemplates.isEmpty()) {
                        item(key = "empty_combinations", contentType = "empty_combinations") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(FoodLabPalette.CardDark, RoundedCornerShape(22.dp))
                                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)), RoundedCornerShape(22.dp))
                                    .padding(AppSpacing.Section),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        "Nessuna combinazione salvata",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    if (mealsInThisCategory.isEmpty()) {
                                        Spacer(modifier = Modifier.height(AppSpacing.Tight))
                                        Text(
                                            "Aggiungi degli alimenti per salvarli insieme come combinazione rapida.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        items(
                            items = visibleTemplates,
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
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                color = FoodLabPalette.CardDark,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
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
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(t.name, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
                                            val portionSuffix = if (servings > 1) " (1/$servings porz.)" else ""
                                            Text("${templateFoodList.size} alimenti$portionSuffix  •  $perServingTotalCals kcal", style = MaterialTheme.typography.labelSmall.tabular, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro)) {
                                            IconButton(onClick = {
                                                soundManager.playSound("error")
                                                val deletedId = t.id
                                                pendingDeleteTemplateIds = pendingDeleteTemplateIds + deletedId
                                                scope.launch {
                                                    snackbarHostState.currentSnackbarData?.dismiss()
                                                    val result = snackbarHostState.showSnackbar(
                                                        message = "Combinazione \"${t.name}\" eliminata",
                                                        actionLabel = "Annulla",
                                                        withDismissAction = true,
                                                        duration = SnackbarDuration.Short
                                                    )
                                                    if (result == SnackbarResult.ActionPerformed) {
                                                        pendingDeleteTemplateIds = pendingDeleteTemplateIds - deletedId
                                                    } else if (deletedId in pendingDeleteTemplateIds) {
                                                        pendingDeleteTemplateIds = pendingDeleteTemplateIds - deletedId
                                                        viewModel.deleteTemplate(deletedId)
                                                    }
                                                }
                                            }, modifier = Modifier.size(48.dp)) {
                                                Icon(Icons.Default.Delete, contentDescription = "Elimina combinazione", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                            }
                                            val lastTemplateLogMs = remember(t.id) { mutableLongStateOf(0L) }
                                            Button(
                                                onClick = {
                                                    val now = android.os.SystemClock.elapsedRealtime()
                                                    if (now - lastTemplateLogMs.longValue >= 650L) {
                                                        lastTemplateLogMs.longValue = now
                                                        soundManager.playSound("coin")
                                                        viewModel.logTemplate(templateWithItems, currentDate, mealType)
                                                    }
                                                },
                                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                                shape = RoundedCornerShape(999.dp),
                                                border = tintedBorderStroke(FoodLabPalette.Emerald, 0.30f),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = tintedSurfaceColor(FoodLabPalette.Emerald, FoodLabPalette.CardLow, 0.14f),
                                                    contentColor = FoodLabPalette.Emerald
                                                )
                                            ) {
                                                Text("Aggiungi", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(AppSpacing.Micro))

                                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro)) {
                                        templateFoodList.forEach { item ->
                                            val qty = (item.quantityGrams / servings).coerceIn(1, 5_000)
                                            val cals = (item.caloriesPer100g * qty) / 100
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text("• ${item.foodName} (${qty}g)", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall.tabular, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Spacer(modifier = Modifier.width(AppSpacing.Tight))
                                                Text("$cals kcal", style = MaterialTheme.typography.bodySmall.tabular, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    if (isSearchLoading && displayedResults.isEmpty()) {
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
                                        .background(FoodLabPalette.CardLow, RoundedCornerShape(22.dp))
                                        .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)), RoundedCornerShape(22.dp))
                                        .padding(AppSpacing.Section),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Image(
                                            painter = androidx.compose.ui.res.painterResource(R.drawable.foodlab_mascot_duo),
                                            contentDescription = null,
                                            modifier = Modifier.size(72.dp)
                                        )
                                        Spacer(Modifier.height(AppSpacing.Default))
                                        Text(
                                            if (currentQueryText.isBlank()) "Nessun alimento salvato" else "Nessun risultato trovato per \"$currentQueryText\".",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(Modifier.height(AppSpacing.Default))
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
                                            .padding(vertical = AppSpacing.Tight),
                                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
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
                                            minHeight = 48.dp
                                        )
                                        NothingPillButton(
                                            text = "+ RICETTA",
                                            onClick = {
                                                appleHaptics.tactileClick()
                                                onNavigateToCreateRecipe()
                                            },
                                            isPrimary = false,
                                            modifier = Modifier.weight(1f),
                                            minHeight = 48.dp
                                        )
                                    }
                                } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = AppSpacing.Tight),
                                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(tintedSurfaceColor(FoodLabPalette.ProteinGreen, FoodLabPalette.CardDark, 0.12f))
                                            .border(1.dp, FoodLabPalette.ProteinGreen.copy(alpha = 0.28f), RoundedCornerShape(999.dp))
                                            .applePressEffect(pressedScale = 0.98f) {
                                                appleHaptics.tactileClick()
                                                val trimmed = viewModel.searchQuery.value.trim()
                                                val isBarcode = trimmed.isNotEmpty() && trimmed.all { it.isDigit() }
                                                val barcodeParam = if (isBarcode) trimmed else ""
                                                val nameParam = if (!isBarcode) trimmed else ""
                                                onNavigateToCreateFood(barcodeParam, nameParam)
                                            }
                                            .padding(horizontal = AppSpacing.Tight),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                Icons.Default.Restaurant,
                                                contentDescription = null,
                                                tint = FoodLabPalette.ProteinGreen,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(AppSpacing.Tight))
                                            Text(
                                                "+ Nuovo Alimento",
                                                color = FoodLabPalette.ProteinGreen,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(tintedSurfaceColor(FoodLabPalette.Blue, FoodLabPalette.CardDark, 0.12f))
                                            .border(1.dp, FoodLabPalette.Blue.copy(alpha = 0.28f), RoundedCornerShape(999.dp))
                                            .applePressEffect(pressedScale = 0.98f) {
                                                appleHaptics.tactileClick()
                                                onNavigateToCreateRecipe()
                                            }
                                            .padding(horizontal = AppSpacing.Tight),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                Icons.Default.Cookie,
                                                contentDescription = null,
                                                tint = FoodLabPalette.Blue,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(AppSpacing.Tight))
                                            Text(
                                                "+ Ricetta",
                                                color = FoodLabPalette.Blue,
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
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight)
        )
    }

    mealToEdit?.let { meal ->
        val isFav = favoriteFoods.any { it.id == meal.foodId }
        EditMealEntryDialog(
            meal = meal,
            isFavorite = isFav,
            onToggleFavorite = if (meal.foodId > 0) {
                { dashboardViewModel.setFoodFavorite(meal.foodId, !isFav) }
            } else null,
            onDismiss = { mealToEdit = null },
            onSave = { newGrams ->
                dashboardViewModel.updateMealQuantity(meal, newGrams)
                viewModel.updateMealQuantity(meal, newGrams)
                android.widget.Toast.makeText(context, "Aggiornato a ${newGrams}g", android.widget.Toast.LENGTH_SHORT).show()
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
        if (isNothing) {
            com.example.ui.theme.NothingDialogContainer(
                onDismissRequest = { showSaveTemplateDialog = false },
                title = "SALVA COMBINAZIONE",
                subtitle = "${mealsInThisCategory.size} ALIMENTI · ${MealTypes.displayName(mealType).uppercase()}"
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    NothingTextField(
                        value = templateNameInput,
                        onValueChange = { templateNameInput = it },
                        label = "NOME COMBINAZIONE",
                        placeholder = "es. ${MealTypes.displayName(mealType)} preferita"
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
                        NothingPillButton(
                            text = "ANNULLA",
                            onClick = { showSaveTemplateDialog = false },
                            isPrimary = false,
                            modifier = Modifier.weight(1f),
                            minHeight = 48.dp
                        )
                        NothingPillButton(
                            text = "SALVA COMBO",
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
                            minHeight = 48.dp
                        )
                    }
                }
            }
        } else {
            CurtainModalOverlay(
                onDismissRequest = { showSaveTemplateDialog = false },
                fromBottom = true,
                contentAlignment = Alignment.Center
            ) { dismissWithAnimation ->
                val isNeo = MaterialTheme.isNeoBrutalist
                val dialogOuterRadius = if (isNeo) NeoBrutalCornerRadiusCard else 24.dp
                val dialogShape = RoundedCornerShape(dialogOuterRadius)
                val dialogBorder = if (isNeo) BorderStroke(2.dp, MaterialTheme.colorScheme.outline) else BorderStroke(1.dp, Color.White.copy(alpha = 0.10f))
                val dialogBg = if (isNeo) NeoBrutalSurface else FoodLabPalette.CardElevated

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = dialogShape,
                    colors = CardDefaults.cardColors(containerColor = dialogBg, contentColor = Color.White),
                    border = dialogBorder
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(AppSpacing.Medium),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
                    ) {
                        Text(
                            "Salva come combinazione",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isNeo) MaterialTheme.colorScheme.primary else Color.White,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text("Salva questi ${mealsInThisCategory.size} alimenti di ${MealTypes.displayName(mealType)} come combinazione rapida.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        
                        var templateNameTouched by remember { mutableStateOf(false) }
                        val submitTemplate = {
                            templateNameTouched = true
                            if (templateNameInput.isNotBlank()) {
                                soundManager.playSound("coin")
                                viewModel.saveMealGroupAsTemplate(templateNameInput.trim(), mealsInThisCategory)
                                templateNameInput = ""
                                dismissWithAnimation()
                            }
                        }

                        OutlinedTextField(
                            value = templateNameInput,
                            onValueChange = {
                                templateNameInput = it
                                templateNameTouched = true
                            },
                            label = { Text("Nome combinazione") },
                            placeholder = { Text("es. ${MealTypes.displayName(mealType)} preferita") },
                            isError = templateNameTouched && templateNameInput.isBlank(),
                            supportingText = if (templateNameTouched && templateNameInput.isBlank()) {
                                { Text("Inserisci un nome per la combinazione") }
                            } else null,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { submitTemplate() }),
                            modifier = Modifier.fillMaxWidth()
                        )

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight, Alignment.End),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                        ) {
                            Button(
                                onClick = dismissWithAnimation,
                                colors = ButtonDefaults.buttonColors(containerColor = FoodLabPalette.CardDark, contentColor = FoodLabPalette.TextMuted),
                                modifier = Modifier.defaultMinSize(minWidth = 104.dp, minHeight = 48.dp),
                                shape = RoundedCornerShape(999.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Text("Annulla", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Button(
                                onClick = submitTemplate,
                                enabled = templateNameInput.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FoodLabPalette.Emerald,
                                    contentColor = Color.Black,
                                    disabledContainerColor = FoodLabPalette.CardLow,
                                    disabledContentColor = FoodLabPalette.TextMuted
                                ),
                                modifier = Modifier.defaultMinSize(minWidth = 104.dp, minHeight = 48.dp),
                                shape = RoundedCornerShape(999.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Text("Salva", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }

    if (scanLoading) {
        CurtainModalOverlay(
            onDismissRequest = {
                barcodeLookupJob?.cancel()
                barcodeLookupJob = null
                scanLoading = false
            },
            fromBottom = true
        ) { dismissWithAnimation ->
            if (isNothing) {
                com.example.ui.theme.NothingSurfaceCard(
                    modifier = Modifier.fillMaxWidth(),
                    showDotGrid = true
                ) {
                    NothingLoadingIndicator(
                        label = "SCANNING BARCODE...",
                        segments = 16
                    )
                    Spacer(modifier = Modifier.height(AppSpacing.Tight))
                    NothingPillButton(
                        text = "ANNULLA",
                        onClick = {
                            barcodeLookupJob?.cancel()
                            barcodeLookupJob = null
                            dismissWithAnimation()
                        },
                        isPrimary = false,
                        modifier = Modifier.fillMaxWidth(),
                        minHeight = 48.dp
                    )
                }
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = foodLabCardBorder()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(AppSpacing.Medium),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Default)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 3.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro)) {
                                Text(
                                    "Ricerca codice a barre",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    "Verifica nel database locale e online...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerLow
                        )
                        TextButton(
                            onClick = {
                                barcodeLookupJob?.cancel()
                                barcodeLookupJob = null
                                dismissWithAnimation()
                            },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text("Annulla", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }

    if (showScannerDialog) {
        if (isNothing) {
            com.example.ui.theme.NothingDialogContainer(
                onDismissRequest = {
                    showScannerDialog = false
                    scanError = null
                },
                title = "CODICE A BARRE",
                subtitle = "EAN / UPC"
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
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
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = {
                            if (manualBarcodeQuery.isNotBlank()) lookupBarcode(manualBarcodeQuery)
                        })
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
                        NothingPillButton(
                            text = "CAMERA",
                            onClick = {
                                showScannerDialog = false
                                scanError = null
                                startCameraScan()
                            },
                            isPrimary = false,
                            modifier = Modifier.weight(1f),
                            minHeight = 48.dp
                        )
                        NothingPillButton(
                            text = if (scanError != null) "RIPROVA" else "CERCA",
                            onClick = { if (manualBarcodeQuery.isNotBlank()) lookupBarcode(manualBarcodeQuery) },
                            enabled = manualBarcodeQuery.isNotBlank(),
                            isPrimary = true,
                            modifier = Modifier.weight(1f),
                            minHeight = 48.dp
                        )
                    }
                    NothingPillButton(
                        text = "+ CREA MANUALMENTE",
                        onClick = {
                            showScannerDialog = false
                            scanError = null
                            val isBarcode = manualBarcodeQuery.isNotBlank() && manualBarcodeQuery.all { it.isDigit() }
                            val barcodeParam = if (isBarcode) manualBarcodeQuery.trim() else ""
                            val nameParam = if (!isBarcode) manualBarcodeQuery.trim() else ""
                            onNavigateToCreateFood(barcodeParam, nameParam)
                        },
                        isPrimary = false,
                        modifier = Modifier.fillMaxWidth(),
                        minHeight = 48.dp
                    )
                }
            }
        } else {
            CurtainModalOverlay(
                onDismissRequest = {
                    showScannerDialog = false
                    scanError = null
                },
                fromBottom = true,
                contentAlignment = Alignment.Center
            ) { dismissWithAnimation ->
                val isNeo = MaterialTheme.isNeoBrutalist
                val scannerOuterRadius = if (isNeo) NeoBrutalCornerRadiusCard else 20.dp
                val scannerInnerRadius = concentricCornerRadius(scannerOuterRadius, AppSpacing.Default, if (isNeo) 2.dp else 0.dp)
                val scannerShape = RoundedCornerShape(scannerOuterRadius)
                val scannerBorder = if (isNeo) BorderStroke(2.dp, MaterialTheme.colorScheme.outline) else null
                val scannerBg = if (isNeo) NeoBrutalSurface else MaterialTheme.colorScheme.surfaceContainerHigh

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = FoodLabPalette.CardElevated, contentColor = Color.White),
                    border = BorderStroke(1.dp, FoodLabPalette.BorderSoft)
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(AppSpacing.Medium),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Codice a barre",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.semantics { heading() }
                            )
                            IconButton(onClick = dismissWithAnimation, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Chiudi", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        if (scanError != null) {
                            Surface(
                                shape = RoundedCornerShape(scannerInnerRadius),
                                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = scanError.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(AppSpacing.Default)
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
                            keyboardActions = KeyboardActions(onSearch = {
                                if (manualBarcodeQuery.isNotBlank()) lookupBarcode(manualBarcodeQuery)
                            }),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(scannerInnerRadius)
                        )

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    showScannerDialog = false
                                    scanError = null
                                    startCameraScan()
                                },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                shape = RoundedCornerShape(scannerInnerRadius),
                                border = BorderStroke(1.dp, FoodLabPalette.BorderSoft),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(AppSpacing.Tight))
                                Text(
                                    "Fotocamera",
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Button(
                                onClick = {
                                    if (manualBarcodeQuery.isNotBlank()) {
                                        lookupBarcode(manualBarcodeQuery)
                                    }
                                },
                                enabled = manualBarcodeQuery.isNotBlank(),
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                shape = RoundedCornerShape(scannerInnerRadius),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FoodLabPalette.Emerald,
                                    contentColor = Color.Black,
                                    disabledContainerColor = FoodLabPalette.CardLow,
                                    disabledContentColor = FoodLabPalette.TextMuted
                                )
                            ) {
                                Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(AppSpacing.Tight))
                                Text(
                                    if (scanError != null) "Riprova" else "Cerca",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        TextButton(
                            onClick = {
                                showScannerDialog = false
                                scanError = null
                                val isBarcode = manualBarcodeQuery.isNotBlank() && manualBarcodeQuery.all { it.isDigit() }
                                val barcodeParam = if (isBarcode) manualBarcodeQuery.trim() else ""
                                val nameParam = if (!isBarcode) manualBarcodeQuery.trim() else ""
                                onNavigateToCreateFood(barcodeParam, nameParam)
                            },
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .defaultMinSize(minHeight = 48.dp)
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
    }

    if (showMediaSourcePicker) {
        ModalBottomSheet(
            onDismissRequest = { showMediaSourcePicker = false },
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
            shape = RoundedCornerShape(topStart = if (isNothing) 16.dp else 28.dp, topEnd = if (isNothing) 16.dp else 28.dp),
            containerColor = if (isNothing) NothingSurface else FoodLabPalette.CardElevated,
            contentColor = if (isNothing) NothingTextDisplay else Color.White,
            scrimColor = if (isNothing) NothingModalScrim else BottomSheetDefaults.ScrimColor,
            dragHandle = {
                Box(modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)) {
                    com.example.ui.theme.FoodLabSheetHandle()
                }
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .safeBottomInsetPadding(extra = AppSpacing.Medium, includeIme = false)
                    .padding(horizontal = AppSpacing.Medium),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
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
                    border = foodLabCardBorder(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .applePressEffect(pressedScale = 0.97f) {
                            appleHaptics.tactileClick()
                            showMediaSourcePicker = false
                            cameraCaptureLauncher.launch(null)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(AppSpacing.Default),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Default)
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
                    border = foodLabCardBorder(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .applePressEffect(pressedScale = 0.97f) {
                            appleHaptics.tactileClick()
                            showMediaSourcePicker = false
                            photoPickerLauncher.launch(
                                androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(AppSpacing.Default),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Default)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary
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
            wasSavingGeminiMeal = true
            geminiScanViewModel.confirmAndLogMeal(result, grams, targetMeal, date)
        },
        onRetry = {
            geminiScanViewModel.retryLastScan()
        },
        onDismiss = {
            wasSavingGeminiMeal = false
            geminiScanViewModel.resetState()
        }
    )
}

@Composable
private fun SkeletonSearchCard(alphaProvider: () -> Float) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = AppSpacing.Micro)
            .graphicsLayer { alpha = alphaProvider() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = FoodLabPalette.CardDark
        ),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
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
            Spacer(modifier = Modifier.width(AppSpacing.Default))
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
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val onSearchSubmitted: () -> Unit = {
        focusManager.clearFocus()
        keyboardController?.hide()
    }

    if (isNothing) {
        NothingTextField(
            value = searchQuery,
            onValueChange = onQueryChange,
            label = "CERCA ALIMENTO",
            placeholder = "Nome, marca o codice a barre...",
            isUnderlineStyle = false,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearchSubmitted() }),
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
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Cancella ricerca", tint = NothingTextSecondary, modifier = Modifier.size(18.dp))
                        }
                    }
                    IconButton(
                        onClick = onScanDishClick,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "Scansiona piatto", tint = NothingTextDisplay, modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                        onClick = onScanBarcodeClick,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = "Scansiona codice a barre", tint = NothingRed, modifier = Modifier.size(18.dp))
                    }
                }
            }
        )
    } else {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    "Cerca alimento, marca, codice a barre...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = FoodLabPalette.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(
                    Icons.Default.Search,
                    contentDescription = "Cerca",
                    tint = Color.White.copy(alpha = 0.72f)
                )
            },
            trailingIcon = if (hasQuery) {
                {
                    IconButton(
                        onClick = onClearClick,
                        modifier = Modifier
                            .size(48.dp)
                            .applePressEffect(pressedScale = 0.96f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cancella ricerca",
                            tint = FoodLabPalette.TextMuted
                        )
                    }
                }
            } else null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearchSubmitted() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = FoodLabPalette.Blue,
                unfocusedBorderColor = FoodLabPalette.BorderSoft,
                focusedContainerColor = FoodLabPalette.CardElevated,
                unfocusedContainerColor = FoodLabPalette.CardElevated,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = FoodLabPalette.Blue
            ),
            shape = RoundedCornerShape(999.dp)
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
    val lastLogTimeMs = remember(food.id) { mutableLongStateOf(0L) }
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
            val now = android.os.SystemClock.elapsedRealtime()
            if (now - lastLogTimeMs.longValue >= 650L) {
                lastLogTimeMs.longValue = now
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                soundManager.playSound("coin")
                onQuickLog(food, currentDate, mealType)
                android.widget.Toast.makeText(context, "${food.name} aggiunto", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }
    if (MaterialTheme.isNothingOs || MaterialTheme.isNeoBrutalist) {
        SearchResultCard(
            food = food,
            showAddIcon = true,
            onClick = onClick,
            onToggleFavorite = onFav,
            onAddClick = onAdd
        )
        return
    }

    val cardShape = RoundedCornerShape(20.dp)
    val cardBg = if (food.isFavorite) {
        tintedSurfaceColor(FoodLabPalette.ProteinGreen, FoodLabPalette.CardDark, 0.09f)
    } else {
        FoodLabPalette.CardDark
    }
    val cardBorder = if (food.isFavorite) {
        tintedBorderStroke(FoodLabPalette.ProteinGreen, 0.26f, 1.dp)
    } else {
        BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(cardBg)
            .border(cardBorder.width, cardBorder.brush, cardShape)
            .applePressEffect(pressedScale = 0.98f, onClick = onClick)
            .padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = food.name,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.2).sp
                ),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (food.brand.isNotBlank()) {
                Text(
                    text = food.brand,
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.1.sp),
                    color = FoodLabPalette.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 2.dp)
            ) {
                FoodLabMiniMacroPill(
                    text = "P ${formatSearchMacro(food.proteinPer100g)}g",
                    accentColor = FoodLabPalette.ProteinGreen
                )
                FoodLabMiniMacroPill(
                    text = "C ${formatSearchMacro(food.carbsPer100g)}g",
                    accentColor = FoodLabPalette.CarbsAmber
                )
                FoodLabMiniMacroPill(
                    text = "F ${formatSearchMacro(food.fatPer100g)}g",
                    accentColor = FoodLabPalette.FatCyan
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatItalianInt(food.caloriesPer100g),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    lineHeight = 20.sp
                ).tabular,
                color = Color.White,
                maxLines = 1
            )
            Text(
                text = "kcal",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = FoodLabPalette.TextMuted,
                maxLines = 1
            )
        }

        IconButton(
            onClick = onFav,
            modifier = Modifier
                .size(48.dp)
                .applePressEffect(pressedScale = 0.94f)
        ) {
            Icon(
                imageVector = if (food.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = if (food.isFavorite) "Rimuovi dai preferiti" else "Aggiungi ai preferiti",
                tint = if (food.isFavorite) FoodLabPalette.ProteinGreen else FoodLabPalette.TextMuted,
                modifier = Modifier.size(19.dp)
            )
        }

        FoodLabCircleAddButton(
            onClick = onAdd,
            accentColor = FoodLabPalette.Blue,
            contentDescription = "Aggiungi ${food.name}"
        )
    }
}

private fun formatSearchMacro(value: Float): String {
    val rounded = kotlin.math.round(value * 10f) / 10f
    return if (rounded % 1f == 0f) rounded.toInt().toString() else String.format(Locale.ITALY, "%.1f", rounded)
}
