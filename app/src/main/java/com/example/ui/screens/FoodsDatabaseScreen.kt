package com.example.ui.screens

import androidx.compose.foundation.Image
import android.util.Log
import androidx.compose.ui.graphics.graphicsLayer
import androidx.activity.compose.BackHandler
import com.example.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EggAlt
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.DinnerDining
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.Icecream
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DailyTarget
import com.example.data.MealEntry
import com.example.ui.DashboardViewModel
import com.example.ui.FoodSearchViewModel
import com.example.ui.SettingsViewModel
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.drawText
import java.util.Locale
import java.util.Calendar
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction
import com.example.data.FoodItem
import kotlinx.coroutines.launch
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import androidx.compose.material.icons.filled.Verified
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.produceState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.input.pointer.pointerInput
import com.example.ui.theme.isNeoBrutalist
import com.example.ui.theme.isBentoCraft
import com.example.ui.theme.isNothingOs
import com.example.ui.theme.NothingBlack
import com.example.ui.theme.NothingSurface
import com.example.ui.theme.NothingSurfaceRaised
import com.example.ui.theme.NothingBorder
import com.example.ui.theme.NothingBorderVisible
import com.example.ui.theme.NothingDivider
import com.example.ui.theme.NothingEmptyState
import com.example.ui.theme.NothingLoadingIndicator
import com.example.ui.theme.NothingMonoFontFamily
import com.example.ui.theme.NothingPillButton
import com.example.ui.theme.NothingScreenTopBar
import com.example.ui.theme.NothingSectionHeader
import com.example.ui.theme.NothingSegmentedControl
import com.example.ui.theme.NothingSurfaceCard
import com.example.ui.theme.NothingTextField
import com.example.ui.theme.NothingTextDisabled
import com.example.ui.theme.NothingTextSecondary
import com.example.ui.theme.NothingTextPrimary
import com.example.ui.theme.NothingTextDisplay
import com.example.ui.theme.NothingRed
import com.example.ui.theme.BentoCocoa
import com.example.ui.theme.BentoBerryPink
import com.example.ui.theme.BentoSurface
import com.example.ui.theme.BentoSurfaceContainerHigh
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.NeoBrutalAmber
import androidx.compose.foundation.BorderStroke
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val DB_FILTER_KEYS = listOf("TUTTI", "I MIEI CIBI", "RICETTE", "PREFERITI")
private val DB_FILTER_LABELS = listOf("Tutti", "Miei", "Ricette", "Preferiti")
private val DB_FILTER_OPTIONS = listOf(
    "TUTTI" to "Tutti",
    "I MIEI CIBI" to "Miei Cibi",
    "RICETTE" to "Ricette",
    "PREFERITI" to "Preferiti"
)


@Composable
fun FoodsDatabaseScreen(
    viewModel: com.example.ui.FoodSearchViewModel,
    onNavigateToCreateFood: () -> Unit,
    onNavigateToCreateRecipe: () -> Unit,
    onFoodSelected: (Int) -> Unit,
    onNavigateToRecipes: () -> Unit = {}
) {
    val isQueryBlank by remember(viewModel) {
        viewModel.searchQuery.map { it.isBlank() }.distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = viewModel.searchQuery.value.isBlank())
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val isSearchLoading by viewModel.isSearchLoading.collectAsStateWithLifecycle()
    val promotedFoodIds by viewModel.promotedFoodIds.collectAsStateWithLifecycle()
    val screenWidth = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp
    val isWideScreen = screenWidth >= 600

    var selectedFilter by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("TUTTI") }
    var selectedFoodId by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<Int?>(null) }

    LaunchedEffect(selectedFoodId, promotedFoodIds) {
        val currentId = selectedFoodId
        if (currentId != null && currentId < 0) {
            promotedFoodIds[currentId]?.let { selectedFoodId = it }
        }
    }

    val displayedResults by produceState<List<com.example.data.FoodItem>>(
        initialValue = if (selectedFilter == "TUTTI" && !isQueryBlank) searchResults else emptyList(),
        searchResults,
        selectedFilter,
        isQueryBlank
    ) {
        value = if (searchResults.size <= 80) {
            filterAndSortDatabaseFoods(searchResults, selectedFilter, isQueryBlank)
        } else {
            withContext(Dispatchers.Default) {
                filterAndSortDatabaseFoods(searchResults, selectedFilter, isQueryBlank)
            }
        }
    }

    if (isWideScreen) {
        // Dual Pane Layout (Tablet & Foldable)
        val resolvedSelectedId = selectedFoodId?.let { promotedFoodIds[it] ?: it }
        val selectedFromResults = remember(searchResults, resolvedSelectedId) {
            resolvedSelectedId?.let { id -> searchResults.find { it.id == id } }
        }
        val fetchedSelectedFood by androidx.compose.runtime.produceState<com.example.data.FoodItem?>(
            initialValue = null,
            resolvedSelectedId,
            selectedFromResults
        ) {
            value = selectedFromResults ?: resolvedSelectedId?.let { viewModel.getFoodById(it) }
        }
        val selectedFood = selectedFromResults ?: fetchedSelectedFood

        val isNothing = MaterialTheme.isNothingOs
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(if (isNothing) NothingBlack else MaterialTheme.colorScheme.background)
                .imePadding()
        ) {
            // Left Pane (42% width)
            Column(
                modifier = Modifier
                    .weight(0.42f)
                    .fillMaxHeight()
                    .then(if (isNothing) Modifier else Modifier.padding(16.dp))
            ) {
                if (isNothing) {
                    NothingScreenTopBar(
                        title = "Alimenti",
                        subtitle = "Database e Ricerca",
                        showLiveDot = true
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
                        FoodsListContent(
                            searchQueryFlow = viewModel.searchQuery,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            selectedFilter = selectedFilter,
                            onFilterChange = { selectedFilter = it },
                            displayedResults = displayedResults,
                            isSearchLoading = isSearchLoading,
                            onNavigateToCreateFood = onNavigateToCreateFood,
                            onNavigateToCreateRecipe = onNavigateToCreateRecipe,
                            onNavigateToRecipes = onNavigateToRecipes,
                            onToggleFavorite = viewModel::toggleFavorite,
                            selectedFoodId = selectedFoodId,
                            onFoodClick = { food -> selectedFoodId = food.id },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                } else {
                    FoodLabScreenHeader(
                        title = "Alimenti",
                        subtitle = "Database e Ricerca"
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    FoodsListContent(
                        searchQueryFlow = viewModel.searchQuery,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        selectedFilter = selectedFilter,
                        onFilterChange = { selectedFilter = it },
                        displayedResults = displayedResults,
                        isSearchLoading = isSearchLoading,
                        onNavigateToCreateFood = onNavigateToCreateFood,
                        onNavigateToCreateRecipe = onNavigateToCreateRecipe,
                        onNavigateToRecipes = onNavigateToRecipes,
                        onToggleFavorite = viewModel::toggleFavorite,
                        selectedFoodId = selectedFoodId,
                        onFoodClick = { food -> selectedFoodId = food.id },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            VerticalDivider(
                modifier = Modifier.fillMaxHeight(),
                color = if (isNothing) NothingBorderVisible else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            // Right Pane (58% width)
            Box(
                modifier = Modifier
                    .weight(0.58f)
                    .fillMaxHeight()
            ) {
                val currentDetailFood = selectedFood
                if (currentDetailFood != null) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (isNothing) {
                            NothingScreenTopBar(
                                title = currentDetailFood.name,
                                subtitle = currentDetailFood.brand.ifEmpty { "Valori nutrizionali // 100g" },
                                trailingAction = {
                                    IconButton(onClick = { viewModel.toggleFavorite(currentDetailFood) }) {
                                        Icon(
                                            imageVector = if (currentDetailFood.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = "Preferito",
                                            tint = if (currentDetailFood.isFavorite) NothingRed else NothingTextSecondary
                                        )
                                    }
                                }
                            )
                        } else {
                            FoodLabScreenHeader(
                                title = currentDetailFood.name,
                                subtitle = currentDetailFood.brand.ifEmpty { "Valori nutrizionali per porzione" },
                                modifier = Modifier.padding(16.dp),
                                trailing = {
                                    IconButton(onClick = { viewModel.toggleFavorite(currentDetailFood) }) {
                                        Icon(
                                            imageVector = if (currentDetailFood.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = "Preferito",
                                            tint = if (currentDetailFood.isFavorite) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            )
                        }
                        FoodDetailCardContent(
                            food = currentDetailFood,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                } else if (isNothing) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        NothingEmptyState(
                            title = "Seleziona un alimento",
                            description = "Seleziona un elemento dalla lista per visualizzare macronutrienti, calorie e porzioni."
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Default.Fastfood,
                                contentDescription = null,
                                modifier = Modifier.size(56.dp),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                            )
                            Text(
                                "SELEZIONA UN ALIMENTO",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "Seleziona un elemento dalla lista a sinistra per visualizzare macronutrienti, calorie e porzioni.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    } else {
        // Single Pane Layout (Compact Phones)
        val isNothing = MaterialTheme.isNothingOs
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(if (isNothing) NothingBlack else MaterialTheme.colorScheme.background)
                .imePadding()
        ) {
            if (isNothing) {
                NothingScreenTopBar(
                    title = "Alimenti",
                    subtitle = "Database // Preferiti // Ricette",
                    showLiveDot = true
                )
                Column(
                    modifier = Modifier
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp)
                        .weight(1f)
                ) {
                    FoodsListContent(
                        searchQueryFlow = viewModel.searchQuery,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        selectedFilter = selectedFilter,
                        onFilterChange = { selectedFilter = it },
                        displayedResults = displayedResults,
                        isSearchLoading = isSearchLoading,
                        onNavigateToCreateFood = onNavigateToCreateFood,
                        onNavigateToCreateRecipe = onNavigateToCreateRecipe,
                        onNavigateToRecipes = onNavigateToRecipes,
                        onToggleFavorite = viewModel::toggleFavorite,
                        selectedFoodId = null,
                        onFoodClick = { food -> onFoodSelected(food.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp)
                        .weight(1f)
                ) {
                    FoodLabScreenHeader(
                        title = "Alimenti",
                        subtitle = "Cerca, preferiti e piatti personalizzati"
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    FoodsListContent(
                        searchQueryFlow = viewModel.searchQuery,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        selectedFilter = selectedFilter,
                        onFilterChange = { selectedFilter = it },
                        displayedResults = displayedResults,
                        isSearchLoading = isSearchLoading,
                        onNavigateToCreateFood = onNavigateToCreateFood,
                        onNavigateToCreateRecipe = onNavigateToCreateRecipe,
                        onNavigateToRecipes = onNavigateToRecipes,
                        onToggleFavorite = viewModel::toggleFavorite,
                        selectedFoodId = null,
                        onFoodClick = { food -> onFoodSelected(food.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun FoodsListContent(
    searchQueryFlow: StateFlow<String>,
    onSearchQueryChange: (String) -> Unit,
    selectedFilter: String,
    onFilterChange: (String) -> Unit,
    displayedResults: List<com.example.data.FoodItem>,
    isSearchLoading: Boolean,
    onNavigateToCreateFood: () -> Unit,
    onNavigateToCreateRecipe: () -> Unit,
    onNavigateToRecipes: () -> Unit = {},
    onToggleFavorite: (com.example.data.FoodItem) -> Unit,
    selectedFoodId: Int?,
    onFoodClick: (com.example.data.FoodItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val isNothing = MaterialTheme.isNothingOs
    val listState = rememberLazyListState()

    Column(modifier = modifier) {
        if (isNothing) {
            FoodsSearchInputBar(
                searchQueryFlow = searchQueryFlow,
                onSearchQueryChange = onSearchQueryChange,
                isNothing = true,
                isNeo = false,
                isBento = false
            )

            Spacer(modifier = Modifier.height(12.dp))

            val selectedIndex = remember(selectedFilter) {
                DB_FILTER_KEYS.indexOf(selectedFilter).coerceAtLeast(0)
            }
            NothingSegmentedControl(
                options = DB_FILTER_LABELS,
                selectedIndex = selectedIndex,
                onSelect = { idx -> onFilterChange(DB_FILTER_KEYS[idx]) }
            )

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 140.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "database_header", contentType = "database_header") {
                    NothingSurfaceCard {
                        NothingSectionHeader(
                            title = "Alimenti e ricette",
                            trailingText = "${displayedResults.size} ELEMENTI"
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            NothingPillButton(
                                text = "+ Alimento",
                                onClick = onNavigateToCreateFood,
                                isPrimary = true,
                                modifier = Modifier.weight(1f)
                            )
                            NothingPillButton(
                                text = "Ricette",
                                onClick = onNavigateToRecipes,
                                isPrimary = false,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                if (isSearchLoading) {
                    item(key = "database_loading", contentType = "database_loading") {
                        NothingSurfaceCard {
                            NothingLoadingIndicator(label = "RICERCA DATABASE...")
                        }
                    }
                } else if (displayedResults.isEmpty()) {
                    item(key = "database_empty", contentType = "database_empty") {
                        NothingSurfaceCard {
                            NothingEmptyState(
                                title = "Nessun alimento trovato",
                                description = "Modifica i filtri o aggiungi un nuovo alimento."
                            )
                        }
                    }
                } else {
                    items(items = displayedResults, key = { it.id }, contentType = { "database_food" }) { food ->
                        DatabaseFoodRow(
                            food = food,
                            isSelected = selectedFoodId != null && selectedFoodId == food.id,
                            selectedBorderColor = NothingTextDisplay,
                            borderWidth = 1.5.dp,
                            onFoodClick = onFoodClick,
                            onToggleFavorite = onToggleFavorite
                        )
                    }
                }
            }
            return@Column
        }

        FoodsSearchInputBar(
            searchQueryFlow = searchQueryFlow,
            onSearchQueryChange = onSearchQueryChange,
            isNothing = false,
            isNeo = isNeo,
            isBento = isBento
        )

        Spacer(modifier = Modifier.height(12.dp))

        val containerShape = when {
            isNothing -> RoundedCornerShape(12.dp)
            isNeo -> RoundedCornerShape(10.dp)
            isBento -> RoundedCornerShape(99.dp)
            else -> RoundedCornerShape(12.dp)
        }
        val containerBg = when {
            isNothing -> NothingSurface
            isNeo -> Color.White
            isBento -> BentoSurfaceContainerHigh
            else -> MaterialTheme.colorScheme.surfaceContainerHigh
        }
        val containerBorder = when {
            isNothing -> BorderStroke(1.dp, NothingBorderVisible)
            isNeo -> BorderStroke(2.dp, Color.Black)
            isBento -> BorderStroke(1.2.dp, BentoBorder)
            else -> null
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(containerShape)
                .background(containerBg)
                .then(
                    if (containerBorder != null) Modifier.border(containerBorder.width, containerBorder.brush, containerShape)
                    else Modifier
                )
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            DB_FILTER_OPTIONS.forEach { (key, label) ->
                val isSelected = selectedFilter == key
                val pillShape = when {
                    isNothing -> RoundedCornerShape(8.dp)
                    isNeo -> RoundedCornerShape(8.dp)
                    isBento -> RoundedCornerShape(99.dp)
                    else -> RoundedCornerShape(10.dp)
                }
                val bg = if (isSelected) {
                    when {
                        isNothing -> NothingTextDisplay
                        isNeo -> NeoBrutalAmber
                        isBento -> BentoBerryPink
                        else -> MaterialTheme.colorScheme.primary
                    }
                } else Color.Transparent
                val fg = if (isSelected) {
                    when {
                        isNothing -> NothingBlack
                        isNeo -> Color.Black
                        isBento -> Color.White
                        else -> MaterialTheme.colorScheme.onPrimary
                    }
                } else if (isNothing) NothingTextSecondary else if (isBento) BentoCocoa.copy(alpha = 0.75f) else MaterialTheme.colorScheme.onSurfaceVariant

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(pillShape)
                        .background(bg)
                        .then(
                            if (isSelected && isNothing) Modifier.border(1.dp, NothingBorderVisible, pillShape)
                            else if (isSelected && isNeo) Modifier.border(1.5.dp, Color.Black, pillShape)
                            else Modifier
                        )
                        .clickable {
                            onFilterChange(key)
                        }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.sp,
                            fontFamily = if (isNothing) androidx.compose.ui.text.font.FontFamily.Monospace else null
                        ),
                        color = fg,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val primaryColor = MaterialTheme.colorScheme.primary
        // Main List
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "database_header", contentType = "database_header") {
                FoodLabSectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ALIMENTI E RICETTE", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp), color = MaterialTheme.colorScheme.onSurface)
                        Text("${displayedResults.size}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FoodLabActionButton("+ Alimento", Icons.Default.Restaurant, onNavigateToCreateFood, Modifier.weight(1f))
                        FoodLabActionButton("Ricette", Icons.AutoMirrored.Filled.MenuBook, onNavigateToRecipes, Modifier.weight(1f))
                    }
                }
            }

            if (isSearchLoading) {
                item(key = "database_loading", contentType = "database_loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(18.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            } else if (displayedResults.isEmpty()) {
                item(key = "database_empty", contentType = "database_empty") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(18.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("NESSUN ALIMENTO TROVATO", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                items(items = displayedResults, key = { it.id }, contentType = { "database_food" }) { food ->
                    DatabaseFoodRow(
                        food = food,
                        isSelected = selectedFoodId != null && selectedFoodId == food.id,
                        selectedBorderColor = primaryColor,
                        borderWidth = 2.dp,
                        onFoodClick = onFoodClick,
                        onToggleFavorite = onToggleFavorite
                    )
                }
            }
        }
    }
}

private fun filterAndSortDatabaseFoods(
    foods: List<com.example.data.FoodItem>,
    selectedFilter: String,
    isQueryBlank: Boolean
): List<com.example.data.FoodItem> {
    val filtered = if (selectedFilter == "TUTTI") {
        foods
    } else {
        foods.filter { food ->
            when (selectedFilter) {
                "I MIEI CIBI" -> food.id > 0 && food.brand != "Recipe"
                "RICETTE" -> food.brand == "Recipe"
                "PREFERITI" -> food.isFavorite
                else -> true
            }
        }
    }
    return if (isQueryBlank) {
        filtered.sortedByDescending { it.useCount }
    } else {
        filtered
    }
}

@Composable
private fun FoodsSearchInputBar(
    searchQueryFlow: StateFlow<String>,
    onSearchQueryChange: (String) -> Unit,
    isNothing: Boolean,
    isNeo: Boolean,
    isBento: Boolean
) {
    val searchQuery by searchQueryFlow.collectAsStateWithLifecycle()

    if (isNothing) {
        NothingTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = "Cerca alimento, marca, barcode...",
            isUnderlineStyle = false,
            leadingContent = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Cerca",
                    tint = NothingTextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            },
            trailingContent = if (searchQuery.isNotBlank()) {
                {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clickable { onSearchQueryChange("") },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cancella ricerca",
                            tint = NothingTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            } else null
        )
        return
    }

    val searchShape = when {
        isNeo -> RoundedCornerShape(10.dp)
        isBento -> RoundedCornerShape(99.dp)
        else -> RoundedCornerShape(18.dp)
    }
    val searchBorderColor = when {
        isBento -> BentoBorder
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    }
    val searchFocusedBorder = when {
        isBento -> BentoBerryPink
        else -> MaterialTheme.colorScheme.primary
    }
    val searchBg = when {
        isBento -> BentoSurfaceContainerHigh
        else -> MaterialTheme.colorScheme.surfaceContainer
    }

    OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        placeholder = {
            Text(
                "Cerca alimento, marca, codice a barre...",
                style = MaterialTheme.typography.bodyMedium,
                color = if (isBento) BentoCocoa.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        leadingIcon = {
            Icon(
                Icons.Default.Search,
                contentDescription = "Cerca",
                tint = if (isBento) BentoBerryPink else MaterialTheme.colorScheme.primary
            )
        },
        trailingIcon = if (searchQuery.isNotBlank()) {
            {
                IconButton(
                    onClick = { onSearchQueryChange("") },
                    modifier = Modifier.applePressEffect(pressedScale = 0.96f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cancella ricerca",
                        tint = if (isBento) BentoCocoa.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else null,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = searchFocusedBorder,
            unfocusedBorderColor = searchBorderColor,
            focusedContainerColor = searchBg,
            unfocusedContainerColor = searchBg,
            focusedTextColor = if (isBento) BentoCocoa else MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = if (isBento) BentoCocoa else MaterialTheme.colorScheme.onSurface
        ),
        shape = searchShape
    )
}

private val SelectedFoodItemShape = RoundedCornerShape(16.dp)

@Composable
private fun DatabaseFoodRow(
    food: com.example.data.FoodItem,
    isSelected: Boolean,
    selectedBorderColor: Color,
    borderWidth: androidx.compose.ui.unit.Dp,
    onFoodClick: (com.example.data.FoodItem) -> Unit,
    onToggleFavorite: (com.example.data.FoodItem) -> Unit
) {
    val onClick = remember(food) { { onFoodClick(food) } }
    val onFav = remember(food) { { onToggleFavorite(food) } }
    val rowModifier = if (isSelected) {
        Modifier
            .fillMaxWidth()
            .border(borderWidth, selectedBorderColor, SelectedFoodItemShape)
    } else {
        Modifier.fillMaxWidth()
    }
    SearchResultCard(
        food = food,
        showAddIcon = false,
        onClick = onClick,
        onToggleFavorite = onFav,
        modifier = rowModifier
    )
}


