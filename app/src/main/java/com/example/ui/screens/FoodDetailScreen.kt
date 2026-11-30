package com.example.ui.screens

import kotlin.math.roundToInt
import androidx.compose.foundation.Image
import android.util.Log
import androidx.compose.ui.graphics.graphicsLayer
import androidx.activity.compose.BackHandler
import com.example.R
import com.example.ui.theme.macroColors
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.Icecream
import androidx.compose.material.icons.filled.Favorite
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
import com.example.util.MealTypes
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import androidx.compose.material.icons.filled.Verified
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.produceState
import androidx.compose.foundation.horizontalScroll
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
import com.example.ui.theme.NothingBlack
import com.example.ui.theme.NothingBorder
import com.example.ui.theme.NothingBorderVisible
import com.example.ui.theme.NothingDivider
import com.example.ui.theme.NothingEmptyState
import com.example.ui.theme.NothingInlineStatus
import com.example.ui.theme.NothingLoadingIndicator
import com.example.ui.theme.NothingMonoFontFamily
import com.example.ui.theme.NothingPillButton
import com.example.ui.theme.NothingRed
import com.example.ui.theme.NothingScreenTopBar
import com.example.ui.theme.NothingSectionHeader
import com.example.ui.theme.NothingSegmentedProgressBar
import com.example.ui.theme.NothingStatRow
import com.example.ui.theme.NothingSuccess
import com.example.ui.theme.NothingSurfaceCard
import com.example.ui.theme.NothingSurfaceRaised
import com.example.ui.theme.NothingTechnicalChip
import com.example.ui.theme.NothingTechnicalShape
import com.example.ui.theme.NothingTextDisplay
import com.example.ui.theme.NothingTextPrimary
import com.example.ui.theme.NothingTextSecondary
import com.example.ui.theme.NothingTypeScale
import com.example.ui.theme.NothingTextField
import com.example.ui.theme.isNothingOs

private val GRAM_QUICK_PRESETS = listOf(50f, 80f, 100f, 150f, 200f)
private val PORTION_QUICK_PRESETS = listOf(0.5f, 1f, 1.5f, 2f)

private data class FoodDetailLoadState(
    val food: FoodItem? = null,
    val portions: List<com.example.data.FoodPortion> = emptyList(),
    val isLoading: Boolean = true
)

@Composable
fun FoodDetailScreen(
    viewModel: FoodSearchViewModel,
    dashboardViewModel: com.example.ui.DashboardViewModel,
    pedometerViewModel: com.example.ui.PedometerViewModel,
    foodId: Int,
    currentDate: String,
    mealType: String,
    onNavigateBack: () -> Unit,
    onMealLogged: () -> Unit = onNavigateBack
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val soundManager = com.example.util.LocalSoundManager.current
    val dailyTarget by dashboardViewModel.dailyTarget.collectAsStateWithLifecycle()
    val dailyMeals by dashboardViewModel.dailyMeals.collectAsStateWithLifecycle()
    val latestWeight by dashboardViewModel.latestWeight.collectAsStateWithLifecycle()

    val liveSteps by pedometerViewModel.steps.collectAsStateWithLifecycle()
    val preferencesManager = com.example.util.LocalPreferencesManager.current
    val syncStepsEnabled by preferencesManager.syncSteps.collectAsStateWithLifecycle()
    val isDateToday = remember(currentDate) { com.example.ui.SessionManager.isToday(currentDate) }
    val savedStepsForDate by produceState(
        initialValue = 0,
        isDateToday,
        currentDate,
        syncStepsEnabled
    ) {
        value = if (!isDateToday && syncStepsEnabled) {
            withContext(Dispatchers.IO) {
                com.example.util.StepCounterStore.savedSteps(context, currentDate)
            }
        } else {
            0
        }
    }
    val steps = if (isDateToday) liveSteps else savedStepsForDate
    
    val caloriesBurned = remember(steps, latestWeight) {
        com.example.util.NutritionCalculator.calculateCaloriesBurned(steps, latestWeight?.weightKg)
    }
    LaunchedEffect(currentDate) {
        dashboardViewModel.setDate(currentDate)
    }

    val consumedCalories = remember(dailyMeals) { dailyMeals.sumOf { it.calories } }
    val remainingCalories = remember(dailyTarget.targetCalories, consumedCalories, caloriesBurned) { dailyTarget.targetCalories - consumedCalories + caloriesBurned }
    val mealsForCurrentCategory = remember(dailyMeals, mealType) {
        val canon = MealTypes.canonicalize(mealType)
        dailyMeals.filter { MealTypes.canonicalize(it.mealType) == canon }
    }
    val currentMealCalories = remember(mealsForCurrentCategory) { mealsForCurrentCategory.sumOf { it.calories } }

    val detailState by produceState(
        initialValue = FoodDetailLoadState(),
        foodId
    ) {
        value = withContext(Dispatchers.IO) {
            coroutineScope {
                val foodDeferred = async { viewModel.getFoodById(foodId) }
                val portionsDeferred = async { viewModel.getPortionsForFood(foodId) }
                FoodDetailLoadState(
                    food = foodDeferred.await(),
                    portions = portionsDeferred.await(),
                    isLoading = false
                )
            }
        }
    }
    val isFoodLoading = detailState.isLoading
    val food = detailState.food
    val portions = detailState.portions

    val selectablePortions = remember(food, portions) {
        val list = mutableListOf<com.example.data.FoodPortion>()
        list.add(com.example.data.FoodPortion(id = -1, foodId = foodId, name = "Grammi", weightGrams = 1.0f))
        food?.let { f ->
            if (f.defaultServingSize > 0 && f.defaultServingSize != 1) {
                list.add(com.example.data.FoodPortion(id = -2, foodId = foodId, name = "Porzione (${f.defaultServingSize}g)", weightGrams = f.defaultServingSize.toFloat()))
            }
        }
        list.addAll(portions)
        list
    }

    var selectedPortion by remember(selectablePortions) {
        val customPortion = selectablePortions.firstOrNull { it.id >= 0 || (it.name != "Grammi" && it.name != "Gram" && !it.name.startsWith("Porzione") && !it.name.startsWith("Serving")) }
        val servingPortion = selectablePortions.firstOrNull { it.id == -2 }
        mutableStateOf(customPortion ?: servingPortion ?: selectablePortions.first())
    }

    val isGramsPortion = selectedPortion.name == "Grammi" || selectedPortion.name == "Gram"
    var quantity by remember(selectedPortion) {
        mutableFloatStateOf(if (isGramsPortion) 100f else 1f)
    }
    var quantityText by remember(selectedPortion) {
        mutableStateOf(if (isGramsPortion) "100" else "1")
    }

    fun updateQuantity(newVal: Float) {
        quantity = newVal
        quantityText = if (newVal == newVal.toInt().toFloat()) "${newVal.toInt()}" else String.format(Locale.US, "%.2f", newVal)
    }

    val currentFood = food
    val isNothing = MaterialTheme.isNothingOs

    if (currentFood == null) {
        if (isNothing) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(NothingBlack)
            ) {
                if (isFoodLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        NothingLoadingIndicator(label = "CARICAMENTO ALIMENTO...")
                    }
                } else {
                    NothingScreenTopBar(
                        title = "Dettagli alimento",
                        subtitle = "Errore recupero dati",
                        onBackClick = onNavigateBack
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        NothingEmptyState(
                            title = "Dettagli non disponibili",
                            description = "Risultato online scaduto o non trovato. Torna indietro e riprova.",
                            actionText = "Torna alla ricerca",
                            onAction = onNavigateBack
                        )
                    }
                }
            }
            return
        }
        Column(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (isFoodLoading) {
                CircularProgressIndicator()
                Spacer(Modifier.height(12.dp))
                Text("Caricamento alimento…", style = MaterialTheme.typography.bodyMedium)
            } else {
                Image(
                    painter = androidx.compose.ui.res.painterResource(R.drawable.foodlab_mascot_duo),
                    contentDescription = null,
                    modifier = Modifier.size(88.dp)
                )
                Spacer(Modifier.height(16.dp))
                Text("Dettagli alimento non disponibili", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(8.dp))
                Text("Questo può accadere se un risultato online è scaduto. Torna indietro e cerca di nuovo.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                Spacer(Modifier.height(16.dp))
                Button(onClick = onNavigateBack, modifier = Modifier.heightIn(min = 48.dp)) { Text("TORNA ALLA RICERCA") }
            }
        }
        return
    }

    val totalGrams = quantity * selectedPortion.weightGrams
    val finalGrams = totalGrams.roundToInt().coerceIn(1, 5_000)
    val nutrition = remember(finalGrams, currentFood) {
        com.example.util.NutritionCalculator.fromPer100g(
            quantityGrams = finalGrams,
            caloriesPer100g = currentFood.caloriesPer100g,
            proteinPer100g = currentFood.proteinPer100g,
            carbsPer100g = currentFood.carbsPer100g,
            fatPer100g = currentFood.fatPer100g
        )
    }
    val currentCalories = nutrition.calories
    val currentPro = nutrition.protein
    val currentCarbs = nutrition.carbs
    val currentFat = nutrition.fat
    val carbsFormatted = remember(currentCarbs) { String.format(Locale.US, "%.1f", currentCarbs) }
    val proFormatted = remember(currentPro) { String.format(Locale.US, "%.1f", currentPro) }
    val fatFormatted = remember(currentFat) { String.format(Locale.US, "%.1f", currentFat) }
    val mealDisplayName = remember(mealType) { MealTypes.displayName(mealType) }
    val mealDisplayUpper = remember(mealDisplayName) { mealDisplayName.uppercase(Locale.getDefault()) }
    val mealDisplayLower = remember(mealDisplayName) { mealDisplayName.lowercase(Locale.getDefault()) }
    val mealAccent = mealAccentColor(mealType)

    if (isNothing) {
        val overAfterLog = (currentCalories - remainingCalories).coerceAtLeast(0)
        val macroPalette = MaterialTheme.macroColors
        val totalMacroG = (currentCarbs + currentPro + currentFat).coerceAtLeast(1f)
        val isGramPortion = selectedPortion.name == "Grammi" || selectedPortion.name == "Gram"
        val maxRange = if (isGramPortion) 1000f.coerceAtLeast(quantity) else 20f.coerceAtLeast(quantity)
        val stepSize = if (isGramPortion) 10f else 0.5f

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NothingBlack)
                .imePadding()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                NothingScreenTopBar(
                    title = "Registra alimento",
                    subtitle = "Pasto // ${MealTypes.displayName(mealType)}",
                    showLiveDot = overAfterLog > 0,
                    onBackClick = onNavigateBack
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    NothingSurfaceCard(showDotGrid = true) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NothingTechnicalChip(
                                label = MealTypes.displayName(mealType),
                                accentDot = overAfterLog > 0,
                                isActive = true
                            )
                            if (currentMealCalories > 0) {
                                Text(
                                    text = "GIÀ IN PASTO: $currentMealCalories KCAL",
                                    style = NothingTypeScale.Label.copy(fontSize = 10.sp),
                                    color = NothingTextSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = currentFood.name,
                            style = NothingTypeScale.Heading,
                            color = NothingTextDisplay
                        )
                        if (currentFood.brand.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = currentFood.brand.uppercase(),
                                style = NothingTypeScale.Label,
                                color = NothingTextSecondary
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "$currentCalories",
                                style = NothingTypeScale.DisplayLg,
                                color = if (overAfterLog > 0) NothingRed else NothingTextDisplay
                            )
                            Text(
                                text = "KCAL",
                                style = NothingTypeScale.Label,
                                color = if (overAfterLog > 0) NothingRed else NothingTextSecondary,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        NothingInlineStatus(
                            message = if (overAfterLog > 0) "+$overAfterLog KCAL OLTRE OBIETTIVO" else "$remainingCalories KCAL DISPONIBILI OGGI",
                            isError = overAfterLog > 0,
                            isSuccess = overAfterLog == 0
                        )
                    }

                    NothingSurfaceCard {
                        NothingSectionHeader(
                            title = "Macronutrienti porzione",
                            trailingText = "${finalGrams}G"
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("CARBOIDRATI", style = NothingTypeScale.Label, color = NothingTextSecondary)
                                    Text("$carbsFormatted G", style = NothingTypeScale.Label, color = macroPalette.carbs)
                                }
                                NothingSegmentedProgressBar(
                                    progress = (currentCarbs / totalMacroG).coerceIn(0f, 1f),
                                    segments = 20,
                                    segmentHeight = 6.dp,
                                    activeColor = macroPalette.carbs,
                                    emptyColor = NothingBorder
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("PROTEINE", style = NothingTypeScale.Label, color = NothingTextSecondary)
                                    Text("$proFormatted G", style = NothingTypeScale.Label, color = NothingSuccess)
                                }
                                NothingSegmentedProgressBar(
                                    progress = (currentPro / totalMacroG).coerceIn(0f, 1f),
                                    segments = 20,
                                    segmentHeight = 6.dp,
                                    activeColor = NothingSuccess,
                                    emptyColor = NothingBorder
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("GRASSI", style = NothingTypeScale.Label, color = NothingTextSecondary)
                                    Text("$fatFormatted G", style = NothingTypeScale.Label, color = macroPalette.fat)
                                }
                                NothingSegmentedProgressBar(
                                    progress = (currentFat / totalMacroG).coerceIn(0f, 1f),
                                    segments = 20,
                                    segmentHeight = 6.dp,
                                    activeColor = macroPalette.fat,
                                    emptyColor = NothingBorder
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        NothingDivider()
                        NothingStatRow(
                            label = "Calorie",
                            value = "$currentCalories",
                            unit = "KCAL",
                            valueColor = if (overAfterLog > 0) NothingRed else NothingTextDisplay
                        )
                        NothingStatRow(
                            label = "Carboidrati",
                            value = carbsFormatted,
                            unit = "G"
                        )
                        NothingStatRow(
                            label = "Proteine",
                            value = proFormatted,
                            unit = "G",
                            valueColor = NothingSuccess
                        )
                        NothingStatRow(
                            label = "Grassi",
                            value = fatFormatted,
                            unit = "G",
                            showDivider = false
                        )
                    }

                    NothingSurfaceCard {
                        NothingSectionHeader(
                            title = "Porzione e quantità",
                            trailingText = if (isGramPortion) "${quantity.toInt()} G" else "${totalGrams.toInt()} G"
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            selectablePortions.forEach { portion ->
                                val isSelected = selectedPortion == portion
                                NothingTechnicalChip(
                                    label = portion.name,
                                    isActive = isSelected,
                                    accentDot = isSelected,
                                    onClick = {
                                        selectedPortion = portion
                                        soundManager.playRandomSelect()
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        NothingTextField(
                            value = quantityText,
                            onValueChange = { newValue ->
                                val replaced = newValue.replace(',', '.')
                                val sb = StringBuilder()
                                var dotCount = 0
                                for (ch in replaced) {
                                    if (ch.isDigit()) {
                                        sb.append(ch)
                                    } else if (ch == '.' && dotCount == 0) {
                                        sb.append('.')
                                        dotCount++
                                    }
                                }
                                val sanitized = sb.toString().take(6)
                                quantityText = sanitized
                                val parsed = sanitized.toFloatOrNull()?.takeIf { it.isFinite() }
                                if (parsed != null && parsed > 0f) {
                                    quantity = parsed.coerceIn(0.1f, 5000f)
                                } else if (sanitized.isEmpty()) {
                                    quantity = 0f
                                }
                            },
                            label = "Quantità (${if (isGramPortion) "g" else "porzioni"})",
                            isUnderlineStyle = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        val quickPresets = if (isGramPortion) GRAM_QUICK_PRESETS else PORTION_QUICK_PRESETS
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                        ) {
                            quickPresets.forEach { p ->
                                val isCurrent = quantity == p
                                val label = if (isGramPortion) "${p.toInt()}G" else "${if (p == p.toInt().toFloat()) "${p.toInt()}" else "$p"}X"
                                NothingTechnicalChip(
                                    label = label,
                                    isActive = isCurrent,
                                    onClick = { updateQuantity(p) }
                                )
                            }
                            if (isGramPortion) {
                                NothingTechnicalChip(
                                    label = "+25G",
                                    onClick = { updateQuantity((quantity + 25f).coerceAtMost(5000f)) }
                                )
                                NothingTechnicalChip(
                                    label = "+50G",
                                    onClick = { updateQuantity((quantity + 50f).coerceAtMost(5000f)) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(NothingTechnicalShape)
                                    .background(NothingSurfaceRaised)
                                    .border(1.dp, NothingBorderVisible, NothingTechnicalShape)
                                    .clickable {
                                        val minQty = if (isGramPortion) 1f else 0.1f
                                        updateQuantity((quantity - stepSize).coerceAtLeast(minQty))
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "-",
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = NothingMonoFontFamily, fontWeight = FontWeight.Bold),
                                    color = NothingTextDisplay
                                )
                            }

                            Slider(
                                value = quantity.coerceIn(0f, maxRange),
                                onValueChange = { raw ->
                                    val snapped = if (isGramPortion) {
                                        ((raw / 5f).roundToInt() * 5f).coerceIn(1f, maxRange)
                                    } else {
                                        ((raw * 2f).roundToInt() / 2f).coerceIn(0.5f, maxRange)
                                    }
                                    updateQuantity(snapped)
                                },
                                valueRange = 0f..maxRange,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 8.dp),
                                colors = SliderDefaults.colors(
                                    thumbColor = if (overAfterLog > 0) NothingRed else NothingTextDisplay,
                                    activeTrackColor = if (overAfterLog > 0) NothingRed else NothingTextDisplay,
                                    inactiveTrackColor = NothingBorderVisible
                                )
                            )

                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(NothingTechnicalShape)
                                    .background(NothingSurfaceRaised)
                                    .border(1.dp, NothingBorderVisible, NothingTechnicalShape)
                                    .clickable {
                                        val maxQty = if (isGramPortion) 5000f else 100f
                                        updateQuantity((quantity + stepSize).coerceAtMost(maxQty))
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "+",
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = NothingMonoFontFamily, fontWeight = FontWeight.Bold),
                                    color = NothingTextDisplay
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NothingBlack)
                        .navigationBarsPadding()
                ) {
                    NothingDivider()
                    Box(modifier = Modifier.padding(16.dp)) {
                        NothingPillButton(
                            text = "Registra in ${MealTypes.displayName(mealType)}",
                            onClick = {
                                soundManager.playSound("coin")
                                val gramsToLog = (quantity * selectedPortion.weightGrams).roundToInt().coerceIn(1, 5_000)
                                viewModel.addMealEntry(currentFood, gramsToLog, mealType, currentDate)
                                android.widget.Toast.makeText(context, "${currentFood.name} registrato in ${MealTypes.displayName(mealType).lowercase()}!", android.widget.Toast.LENGTH_SHORT).show()
                                onMealLogged()
                            },
                            isPrimary = true,
                            enabled = quantity.isFinite() && totalGrams in 1f..5_000f,
                            minHeight = 48.dp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).imePadding()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                FoodLabScreenHeader(
                    title = "Registra alimento",
                    subtitle = "Aggiunta a ${MealTypes.displayName(mealType)}",
                    onBack = onNavigateBack
                )

                val overAfterLog = (currentCalories - remainingCalories).coerceAtLeast(0)
                val calorieAccent = calorieOverTargetColor(overAfterLog, MaterialTheme.colorScheme.primary)
                val servingAccent = if (overAfterLog > 0) calorieAccent else mealAccent

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(
                                androidx.compose.ui.graphics.Brush.horizontalGradient(
                                    listOf(mealAccent, calorieAccent)
                                )
                            )
                    )
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier
                                .background(mealAccent.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                                .border(1.dp, mealAccent.copy(alpha = 0.40f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(mealIcon(mealType), contentDescription = null, tint = mealAccent, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(MealTypes.displayName(mealType).uppercase(Locale.getDefault()), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.2.sp), color = mealAccent)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(currentFood.name, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp), color = MaterialTheme.colorScheme.onSurface)
                                if (currentFood.brand.isNotEmpty()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Verified, contentDescription = "Verificato", tint = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(currentFood.brand, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Text(
                                    text = if (overAfterLog > 0) "+$overAfterLog kcal oltre l'obiettivo" else "$remainingCalories kcal disponibili oggi",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = calorieAccent
                                )
                                if (currentMealCalories > 0) {
                                    Text(
                                        text = "$currentMealCalories kcal già registrate in ${MealTypes.displayName(mealType).lowercase()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = mealAccent
                                    )
                                }
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .background(calorieAccent.copy(alpha = if (overAfterLog > 0) 0.18f else 0.14f), RoundedCornerShape(16.dp))
                                    .border(1.dp, calorieAccent.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("$currentCalories", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = calorieAccent)
                                    Text("KCAL", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.2.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                MacroPreviewCard(
                    calories = currentCalories,
                    protein = currentPro,
                    carbs = currentCarbs,
                    fat = currentFat,
                    accent = calorieAccent,
                    subtitle = "Valori nutrizionali per la porzione"
                )

                // Serving Size Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        val isGramPortion = selectedPortion.name == "Grammi" || selectedPortion.name == "Gram"
                        val maxRange = if (isGramPortion) 1000f.coerceAtLeast(quantity) else 20f.coerceAtLeast(quantity)
                        val stepSize = if (isGramPortion) 10f else 0.5f

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("PORZIONE E QUANTITÀ", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp), color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                text = if (isGramPortion) "${quantity.toInt()} G" else "${if (quantity == quantity.toInt().toFloat()) "${quantity.toInt()}" else String.format(Locale.getDefault(), "%.2f", quantity)} x ${selectedPortion.name} (${totalGrams.toInt()}g)",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = servingAccent
                            )
                        }

                        // Portion selection chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            selectablePortions.forEach { portion ->
                                val isSelected = selectedPortion == portion
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (isSelected) servingAccent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainerHigh
                                        )
                                        .border(
                                            1.dp,
                                            if (isSelected) servingAccent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                            RoundedCornerShape(14.dp)
                                        )
                                        .clickable {
                                            selectedPortion = portion
                                            soundManager.playRandomSelect()
                                        }
                                        .padding(horizontal = 14.dp, vertical = 7.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = portion.name,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isSelected) servingAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Quantity Input Text Field
                        OutlinedTextField(
                            value = quantityText,
                            onValueChange = { newValue ->
                                val replaced = newValue.replace(',', '.')
                                val sb = StringBuilder()
                                var dotCount = 0
                                for (ch in replaced) {
                                    if (ch.isDigit()) {
                                        sb.append(ch)
                                    } else if (ch == '.' && dotCount == 0) {
                                        sb.append('.')
                                        dotCount++
                                    }
                                }
                                val sanitized = sb.toString().take(6)
                                quantityText = sanitized
                                val parsed = sanitized.toFloatOrNull()?.takeIf { it.isFinite() }
                                if (parsed != null && parsed > 0f) {
                                    quantity = parsed.coerceIn(0.1f, 5000f)
                                } else if (sanitized.isEmpty()) {
                                    quantity = 0f
                                }
                            },
                            label = { Text("Quantità (${if (isGramPortion) "g" else "porzioni"})", style = MaterialTheme.typography.labelSmall) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = "Modifica Quantità", tint = servingAccent, modifier = Modifier.size(18.dp)) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = servingAccent,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                            )
                        )

                        // Quick Preset Chips
                        val quickPresets = if (isGramPortion) GRAM_QUICK_PRESETS else PORTION_QUICK_PRESETS
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                        ) {
                            quickPresets.forEach { p ->
                                val isCurrent = quantity == p
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isCurrent) servingAccent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isCurrent) servingAccent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                                    modifier = Modifier.clickable { updateQuantity(p) }
                                ) {
                                    Text(
                                        text = if (isGramPortion) "${p.toInt()}g" else "${if (p == p.toInt().toFloat()) "${p.toInt()}" else "$p"}x",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isCurrent) servingAccent else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            if (isGramPortion) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                                    modifier = Modifier.clickable { updateQuantity((quantity + 25f).coerceAtMost(5000f)) }
                                ) {
                                    Text(
                                        text = "+25g",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = servingAccent,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                                    modifier = Modifier.clickable { updateQuantity((quantity + 50f).coerceAtMost(5000f)) }
                                ) {
                                    Text(
                                        text = "+50g",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = servingAccent,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            IconButton(
                                onClick = { 
                                    val minQty = if (isGramPortion) 1f else 0.1f
                                    updateQuantity((quantity - stepSize).coerceAtLeast(minQty))
                                },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Text("-", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = servingAccent)
                            }

                            Slider(
                                value = quantity.coerceIn(0f, maxRange),
                                onValueChange = { raw ->
                                    val snapped = if (isGramPortion) {
                                        ((raw / 5f).roundToInt() * 5f).coerceIn(1f, maxRange)
                                    } else {
                                        ((raw * 2f).roundToInt() / 2f).coerceIn(0.5f, maxRange)
                                    }
                                    updateQuantity(snapped)
                                },
                                valueRange = 0f..maxRange,
                                modifier = Modifier.weight(1f),
                                colors = SliderDefaults.colors(
                                    thumbColor = servingAccent,
                                    activeTrackColor = servingAccent,
                                    inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant
                                )
                            )
                            
                            IconButton(
                                onClick = { 
                                    val maxQty = if (isGramPortion) 5000f else 100f
                                    updateQuantity((quantity + stepSize).coerceAtMost(maxQty))
                                },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Text("+", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = servingAccent)
                            }
                        }

                        // Real-time live macro calculator preview
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.6f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, servingAccent.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp, horizontal = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Calorie", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("$currentCalories kcal", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.macroColors.calories)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Carboidrati", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${carbsFormatted}g", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.macroColors.carbs)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Proteine", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${proFormatted}g", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.macroColors.protein)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Grassi", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${fatFormatted}g", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.macroColors.fat)
                                }
                            }
                        }
                    }
                }
            }

            // Bottom CTA
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .navigationBarsPadding()
                    .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)))
                    .padding(16.dp)
            ) {
                val ctaOverAfterLog = (currentCalories - remainingCalories).coerceAtLeast(0)
                val ctaColor = calorieOverTargetColor(ctaOverAfterLog, MaterialTheme.colorScheme.primary)
                val ctaContentColor = if (ctaOverAfterLog in 1..240) Color(0xFF16110A) else MaterialTheme.colorScheme.onPrimary
                Button(
                    onClick = { 
                        soundManager.playSound("coin")
                        val finalGrams = (quantity * selectedPortion.weightGrams).roundToInt().coerceIn(1, 5_000)
                        viewModel.addMealEntry(currentFood, finalGrams, mealType, currentDate)
                        android.widget.Toast.makeText(context, "${currentFood.name} registrato in ${MealTypes.displayName(mealType).lowercase()}!", android.widget.Toast.LENGTH_SHORT).show()
                        onMealLogged()
                    },
                    enabled = quantity.isFinite() && totalGrams in 1f..5_000f,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ctaColor, contentColor = ctaContentColor)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Registra", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("REGISTRA IN ${MealTypes.displayName(mealType).uppercase()}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}
