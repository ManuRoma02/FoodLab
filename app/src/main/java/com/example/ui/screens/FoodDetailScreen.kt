package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.FoodItem
import com.example.data.FoodPortion
import com.example.ui.DashboardViewModel
import com.example.ui.FoodSearchViewModel
import com.example.ui.PedometerViewModel
import com.example.ui.SessionManager
import com.example.ui.foundation.safeBottomInsetPadding
import com.example.ui.theme.AppSpacing
import com.example.ui.theme.AppleCornerRadiusCard
import com.example.ui.theme.FoodLabBackButton
import com.example.ui.theme.FoodLabMacroCapsule
import com.example.ui.theme.FoodLabPalette
import com.example.ui.theme.NeoBrutalCornerRadiusCard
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
import com.example.ui.theme.NothingTextSecondary
import com.example.ui.theme.NothingTextField
import com.example.ui.theme.NothingTypeScale
import com.example.ui.theme.concentricCornerRadius
import com.example.ui.theme.formatItalianInt
import com.example.ui.theme.isNeoBrutalist
import com.example.ui.theme.isNothingOs
import com.example.ui.theme.macroColors
import com.example.ui.theme.tabular
import com.example.ui.theme.tintedBorderStroke
import com.example.ui.theme.tintedSurfaceColor
import com.example.util.LocalPreferencesManager
import com.example.util.LocalSoundManager
import com.example.util.MealTypes
import com.example.util.NutritionCalculator
import com.example.util.StepCounterStore
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

private val GRAM_QUICK_PRESETS = listOf(50f, 80f, 100f, 150f, 200f)
private val PORTION_QUICK_PRESETS = listOf(0.5f, 1f, 1.5f, 2f)

/**
 * Selects high-contrast CTA foreground ink using the WCAG 2.1 relative-luminance
 * crossover point (~0.179) so both black and white inks maximize contrast ratio.
 */
internal fun ctaContentColorForLuminance(luminance: Float): Color =
    if (luminance > 0.179f) Color.Black else Color.White

internal fun ctaContentColorFor(bg: Color): Color =
    ctaContentColorForLuminance(bg.luminance())

private data class FoodDetailLoadState(
    val food: FoodItem? = null,
    val portions: List<FoodPortion> = emptyList(),
    val isLoading: Boolean = true
)

@Composable
fun FoodDetailScreen(
    viewModel: FoodSearchViewModel,
    dashboardViewModel: DashboardViewModel,
    pedometerViewModel: PedometerViewModel,
    foodId: Int,
    currentDate: String,
    mealType: String,
    onNavigateBack: () -> Unit,
    onMealLogged: () -> Unit = onNavigateBack
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val soundManager = LocalSoundManager.current
    val dailyTarget by dashboardViewModel.dailyTarget.collectAsStateWithLifecycle()
    val dailyMeals by dashboardViewModel.dailyMeals.collectAsStateWithLifecycle()
    val latestWeight by dashboardViewModel.latestWeight.collectAsStateWithLifecycle()

    val liveSteps by pedometerViewModel.steps.collectAsStateWithLifecycle()
    val preferencesManager = LocalPreferencesManager.current
    val syncStepsEnabled by preferencesManager.syncSteps.collectAsStateWithLifecycle()
    val isDateToday = remember(currentDate) { SessionManager.isToday(currentDate) }
    val savedStepsForDate by produceState(
        initialValue = 0,
        isDateToday,
        currentDate,
        syncStepsEnabled
    ) {
        value = if (!isDateToday && syncStepsEnabled) {
            withContext(Dispatchers.IO) {
                StepCounterStore.savedSteps(context, currentDate)
            }
        } else {
            0
        }
    }
    val steps = if (isDateToday) liveSteps else savedStepsForDate
    
    val caloriesBurned = remember(steps, latestWeight) {
        NutritionCalculator.calculateCaloriesBurned(steps, latestWeight?.weightKg)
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
        val list = mutableListOf<FoodPortion>()
        list.add(FoodPortion(id = -1, foodId = foodId, name = "Grammi", weightGrams = 1.0f))
        food?.let { f ->
            if (f.defaultServingSize > 0 && f.defaultServingSize != 1) {
                list.add(FoodPortion(id = -2, foodId = foodId, name = "Porzione (${f.defaultServingSize}g)", weightGrams = f.defaultServingSize.toFloat()))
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
    var lastHapticSnapped by remember(selectedPortion) {
        mutableFloatStateOf(if (isGramsPortion) 100f else 1f)
    }
    var quantityText by remember(selectedPortion) {
        mutableStateOf(if (isGramsPortion) "100" else "1")
    }
    var isSubmitting by remember { mutableStateOf(false) }

    fun updateQuantity(newVal: Float) {
        quantity = newVal
        quantityText = if (newVal == newVal.toInt().toFloat()) "${newVal.toInt()}" else String.format(Locale.US, "%.2f", newVal)
    }

    val currentFood = food
    val isNothing = MaterialTheme.isNothingOs

    if (currentFood == null) {
        val showDelayedSkeleton by produceState(initialValue = false, isFoodLoading) {
            if (isFoodLoading) {
                kotlinx.coroutines.delay(200)
                value = true
            } else {
                value = false
            }
        }
        if (isFoodLoading && !showDelayedSkeleton) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (isNothing) NothingBlack else MaterialTheme.colorScheme.background)
            )
            return
        }
        if (isNothing) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(NothingBlack)
            ) {
                if (isFoodLoading) {
                    NothingScreenTopBar(
                        title = "Dettagli alimento",
                        subtitle = "Caricamento…",
                        onBackClick = onNavigateBack
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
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
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
            ) {
                FoodLabBackButton(onClick = onNavigateBack)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Registra alimento",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.3).sp
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
            if (isFoodLoading) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = FoodLabPalette.CardDark,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(AppSpacing.Default),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.32f)
                                .height(20.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(FoodLabPalette.CardElevated)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height(26.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(FoodLabPalette.CardElevated)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                        ) {
                            repeat(3) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(FoodLabPalette.CardElevated)
                                )
                            }
                        }
                        Text(
                            "Caricamento alimento…",
                            style = MaterialTheme.typography.labelSmall,
                            color = FoodLabPalette.TextMuted,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }
            } else {
                Image(
                    painter = painterResource(R.drawable.foodlab_mascot_duo),
                    contentDescription = null,
                    modifier = Modifier.size(88.dp)
                )
                Spacer(Modifier.height(AppSpacing.Default))
                Text("Dettagli alimento non disponibili", style = MaterialTheme.typography.titleMedium, color = Color.White)
                Spacer(Modifier.height(AppSpacing.Tight))
                Text("Questo può accadere se un risultato online è scaduto. Torna indietro e cerca di nuovo.", style = MaterialTheme.typography.bodyMedium, color = FoodLabPalette.TextMuted, textAlign = TextAlign.Center)
                Spacer(Modifier.height(AppSpacing.Default))
                Button(
                    onClick = onNavigateBack,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FoodLabPalette.Blue, contentColor = Color.Black)
                ) { Text("TORNA ALLA RICERCA", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)) }
            }
            }
        }
        return
    }

    val totalGrams = quantity * selectedPortion.weightGrams
    val finalGrams = if (!totalGrams.isFinite() || totalGrams <= 0f) 0 else totalGrams.roundToInt().coerceIn(1, 5_000)
    val nutrition = remember(finalGrams, currentFood) {
        NutritionCalculator.fromPer100g(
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
    val carbsFormatted = remember(currentCarbs) { String.format(Locale.ITALY, "%.1f", currentCarbs) }
    val proFormatted = remember(currentPro) { String.format(Locale.ITALY, "%.1f", currentPro) }
    val fatFormatted = remember(currentFat) { String.format(Locale.ITALY, "%.1f", currentFat) }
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
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                NothingScreenTopBar(
                    title = "Registra alimento",
                    subtitle = "Pasto: ${MealTypes.displayName(mealType)}",
                    showLiveDot = overAfterLog > 0,
                    onBackClick = onNavigateBack
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(AppSpacing.Default),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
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
                                    style = NothingTypeScale.Label.tabular,
                                    color = NothingTextSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(AppSpacing.Tight))

                        Text(
                            text = currentFood.name,
                            style = NothingTypeScale.Heading.copy(lineBreak = LineBreak.Heading),
                            color = NothingTextDisplay,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.semantics { heading() }
                        )
                        if (currentFood.brand.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(AppSpacing.Micro))
                            Text(
                                text = currentFood.brand.uppercase(),
                                style = NothingTypeScale.Label,
                                color = NothingTextSecondary
                            )
                        }

                        Spacer(modifier = Modifier.height(AppSpacing.Default))

                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                        ) {
                            Text(
                                text = "$currentCalories",
                                style = NothingTypeScale.DisplayLg.tabular,
                                color = if (overAfterLog > 0) NothingRed else NothingTextDisplay
                            )
                            Text(
                                text = "KCAL",
                                style = NothingTypeScale.Label,
                                color = if (overAfterLog > 0) NothingRed else NothingTextSecondary,
                                modifier = Modifier.padding(top = AppSpacing.Tight)
                            )
                        }

                        Spacer(modifier = Modifier.height(AppSpacing.Tight))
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
                        Spacer(modifier = Modifier.height(AppSpacing.Tight))
                        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
                            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("CARBOIDRATI", style = NothingTypeScale.Label, color = NothingTextSecondary)
                                    Text("$carbsFormatted G", style = NothingTypeScale.Label.tabular, color = macroPalette.carbs)
                                }
                                NothingSegmentedProgressBar(
                                    progress = (currentCarbs / totalMacroG).coerceIn(0f, 1f),
                                    segments = 20,
                                    segmentHeight = 6.dp,
                                    activeColor = macroPalette.carbs,
                                    emptyColor = NothingBorder
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("PROTEINE", style = NothingTypeScale.Label, color = NothingTextSecondary)
                                    Text("$proFormatted G", style = NothingTypeScale.Label.tabular, color = NothingSuccess)
                                }
                                NothingSegmentedProgressBar(
                                    progress = (currentPro / totalMacroG).coerceIn(0f, 1f),
                                    segments = 20,
                                    segmentHeight = 6.dp,
                                    activeColor = NothingSuccess,
                                    emptyColor = NothingBorder
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("GRASSI", style = NothingTypeScale.Label, color = NothingTextSecondary)
                                    Text("$fatFormatted G", style = NothingTypeScale.Label.tabular, color = macroPalette.fat)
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

                        Spacer(modifier = Modifier.height(AppSpacing.Medium))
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
                            trailingText = if (isGramPortion) "${quantity.roundToInt()} G" else "${totalGrams.roundToInt()} G"
                        )
                        Spacer(modifier = Modifier.height(AppSpacing.Tight))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                        ) {
                            selectablePortions.forEach { portion ->
                                val isSelected = selectedPortion == portion
                                NothingTechnicalChip(
                                    label = portion.name,
                                    isActive = isSelected,
                                    accentDot = isSelected,
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .applePressEffect(pressedScale = 0.97f) {
                                            selectedPortion = portion
                                            soundManager.playRandomSelect()
                                        }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(AppSpacing.Default))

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

                        Spacer(modifier = Modifier.height(AppSpacing.Default))

                        val quickPresets = if (isGramPortion) GRAM_QUICK_PRESETS else PORTION_QUICK_PRESETS
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight),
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
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .applePressEffect(pressedScale = 0.97f) {
                                            updateQuantity(p)
                                        }
                                )
                            }
                            if (isGramPortion) {
                                NothingTechnicalChip(
                                    label = "+25G",
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .applePressEffect(pressedScale = 0.97f) {
                                            updateQuantity((quantity + 25f).coerceAtMost(5000f))
                                        }
                                )
                                NothingTechnicalChip(
                                    label = "+50G",
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .applePressEffect(pressedScale = 0.97f) {
                                            updateQuantity((quantity + 50f).coerceAtMost(5000f))
                                        }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(AppSpacing.Tight))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(NothingTechnicalShape)
                                    .background(NothingSurfaceRaised)
                                    .border(1.dp, NothingBorderVisible, NothingTechnicalShape)
                                    .semantics { contentDescription = "Diminuisci quantità" }
                                    .applePressEffect(pressedScale = 0.97f) {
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

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = AppSpacing.Tight)
                            ) {
                                Slider(
                                    value = quantity.coerceIn(0f, maxRange),
                                    onValueChange = { raw ->
                                        val snapped = if (isGramPortion) {
                                            ((raw / 5f).roundToInt() * 5f).coerceIn(1f, maxRange)
                                        } else {
                                            ((raw * 2f).roundToInt() / 2f).coerceIn(0.5f, maxRange)
                                        }
                                        if (snapped != lastHapticSnapped) {
                                            lastHapticSnapped = snapped
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        updateQuantity(snapped)
                                    },
                                    valueRange = 0f..maxRange,
                                    colors = SliderDefaults.colors(
                                        thumbColor = if (overAfterLog > 0) NothingRed else NothingTextDisplay,
                                        activeTrackColor = if (overAfterLog > 0) NothingRed else NothingTextDisplay,
                                        inactiveTrackColor = NothingBorderVisible
                                    )
                                )
                                SliderTactileTicks(
                                    progress = (quantity / maxRange).coerceIn(0f, 1f),
                                    maxRange = maxRange,
                                    isGramPortion = isGramPortion,
                                    activeColor = if (overAfterLog > 0) NothingRed else NothingTextDisplay,
                                    inactiveColor = NothingBorderVisible,
                                    labelColor = NothingTextSecondary
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(NothingTechnicalShape)
                                    .background(NothingSurfaceRaised)
                                    .border(1.dp, NothingBorderVisible, NothingTechnicalShape)
                                    .semantics { contentDescription = "Aumenta quantità" }
                                    .applePressEffect(pressedScale = 0.97f) {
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
                        .safeBottomInsetPadding(extra = AppSpacing.Tight, includeIme = true)
                ) {
                    NothingDivider()
                    Box(modifier = Modifier.padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight)) {
                        NothingPillButton(
                            text = "Registra in ${MealTypes.displayName(mealType)}",
                            onClick = {
                                if (isSubmitting) return@NothingPillButton
                                isSubmitting = true
                                soundManager.playSound("coin")
                                val gramsToLog = (quantity * selectedPortion.weightGrams).roundToInt().coerceIn(1, 5_000)
                                viewModel.addMealEntry(currentFood, gramsToLog, mealType, currentDate)
                                android.widget.Toast.makeText(context, "${currentFood.name} aggiunto", android.widget.Toast.LENGTH_SHORT).show()
                                onMealLogged()
                            },
                            isPrimary = true,
                            enabled = !isSubmitting && quantity.isFinite() && totalGrams in 1f..5_000f,
                            minHeight = 50.dp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
        return
    }

    val isNeo = MaterialTheme.isNeoBrutalist
    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = AppSpacing.Micro),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    FoodLabBackButton(onClick = onNavigateBack)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Registra alimento",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.3).sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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

                Spacer(modifier = Modifier.height(AppSpacing.Default))

                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)) {
                val overAfterLog = (currentCalories - remainingCalories).coerceAtLeast(0)
                val calorieAccent = calorieOverTargetColor(overAfterLog, FoodLabPalette.Emerald)
                val servingAccent = if (overAfterLog > 0) calorieAccent else FoodLabPalette.Blue
                val heroShape = RoundedCornerShape(24.dp)
                val cardShape = RoundedCornerShape(22.dp)
                val pillShape = RoundedCornerShape(999.dp)
                val heroBgTop = remember(overAfterLog, calorieAccent) {
                    tintedSurfaceColor(
                        accent = if (overAfterLog > 0) calorieAccent else FoodLabPalette.Emerald,
                        base = FoodLabPalette.CardDark,
                        alpha = 0.08f
                    )
                }

                // Hero Calorie Card (Midnight OLED 1C-1)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(heroShape)
                        .background(Brush.verticalGradient(listOf(heroBgTop, FoodLabPalette.CardDark)))
                        .border(1.dp, Color.White.copy(alpha = 0.10f), heroShape)
                        .padding(AppSpacing.Default),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(pillShape)
                            .background(tintedSurfaceColor(mealAccent, FoodLabPalette.CardElevated, 0.16f))
                            .border(1.dp, mealAccent.copy(alpha = 0.30f), pillShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(mealIcon(mealType), contentDescription = null, tint = mealAccent, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            MealTypes.displayName(mealType).uppercase(Locale.getDefault()),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp),
                            color = mealAccent
                        )
                    }
                    Text(
                        currentFood.name,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.3).sp,
                            lineBreak = LineBreak.Heading
                        ),
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.semantics { heading() }
                    )
                    if (currentFood.brand.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (!currentFood.isUserCreated) {
                                Icon(Icons.Default.Verified, contentDescription = "Verificato", tint = FoodLabPalette.Emerald, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                currentFood.brand,
                                style = MaterialTheme.typography.bodyMedium,
                                color = FoodLabPalette.TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = AppSpacing.Micro),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(
                            modifier = Modifier.weight(1f).padding(end = AppSpacing.Tight),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (overAfterLog > 0) "+${formatItalianInt(overAfterLog)} kcal oltre l'obiettivo" else "${formatItalianInt(remainingCalories)} kcal disponibili oggi",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold).tabular,
                                color = calorieAccent
                            )
                            if (currentMealCalories > 0) {
                                Text(
                                    text = "${formatItalianInt(currentMealCalories)} kcal già in ${MealTypes.displayName(mealType).lowercase()}",
                                    style = MaterialTheme.typography.labelSmall.tabular,
                                    color = FoodLabPalette.TextMuted
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = formatItalianInt(currentCalories),
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontSize = 36.sp,
                                    lineHeight = 40.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-1.0).sp
                                ).tabular,
                                color = Color.White
                            )
                            Text(
                                text = "KCAL",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.3.sp
                                ),
                                color = FoodLabPalette.TextMuted,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
                    }
                }

                // 3 Side-by-side Macro Capsules (identical to Home)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FoodLabMacroCapsule(
                        label = "Proteine",
                        valueText = "${proFormatted}g",
                        targetText = "su ${dailyTarget.targetProtein}g",
                        progress = currentPro / dailyTarget.targetProtein.coerceAtLeast(1).toFloat(),
                        accentColor = FoodLabPalette.ProteinGreen,
                        modifier = Modifier.weight(1f)
                    )
                    FoodLabMacroCapsule(
                        label = "Carboidrati",
                        valueText = "${carbsFormatted}g",
                        targetText = "su ${dailyTarget.targetCarbs}g",
                        progress = currentCarbs / dailyTarget.targetCarbs.coerceAtLeast(1).toFloat(),
                        accentColor = FoodLabPalette.CarbsAmber,
                        modifier = Modifier.weight(1f)
                    )
                    FoodLabMacroCapsule(
                        label = "Grassi",
                        valueText = "${fatFormatted}g",
                        targetText = "su ${dailyTarget.targetFat}g",
                        progress = currentFat / dailyTarget.targetFat.coerceAtLeast(1).toFloat(),
                        accentColor = FoodLabPalette.FatCyan,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Serving Size Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .background(FoodLabPalette.CardDark)
                        .border(1.dp, Color.White.copy(alpha = 0.08f), cardShape)
                        .padding(AppSpacing.Default)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)) {
                        val isGramPortion = selectedPortion.name == "Grammi" || selectedPortion.name == "Gram"
                        val maxRange = if (isGramPortion) 1000f.coerceAtLeast(quantity) else 20f.coerceAtLeast(quantity)
                        val stepSize = if (isGramPortion) 10f else 0.5f

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("PORZIONE E QUANTITÀ", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp), color = FoodLabPalette.TextMuted)
                            Text(
                                text = if (isGramPortion) "${quantity.toInt()} G" else "${if (quantity == quantity.toInt().toFloat()) "${quantity.toInt()}" else String.format(Locale.getDefault(), "%.2f", quantity)} x ${selectedPortion.name} (${totalGrams.toInt()}g)",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold).tabular,
                                color = servingAccent
                            )
                        }

                        // Portion selection chips (999.dp pill, selected white/black)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                        ) {
                            selectablePortions.forEach { portion ->
                                val isSelected = selectedPortion == portion
                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(pillShape)
                                        .background(if (isSelected) Color.White else FoodLabPalette.CardElevated)
                                        .then(
                                            if (isSelected) Modifier
                                            else Modifier.border(1.dp, Color.White.copy(alpha = 0.08f), pillShape)
                                        )
                                        .applePressEffect(pressedScale = 0.97f) {
                                            selectedPortion = portion
                                            soundManager.playRandomSelect()
                                        }
                                        .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = portion.name,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (isSelected) Color.Black else FoodLabPalette.TextMuted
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
                            textStyle = LocalTextStyle.current.tabular,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = "Modifica Quantità", tint = servingAccent, modifier = Modifier.size(18.dp)) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = servingAccent,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.10f),
                                focusedContainerColor = FoodLabPalette.CardElevated,
                                unfocusedContainerColor = FoodLabPalette.CardLow,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedLabelColor = servingAccent,
                                unfocusedLabelColor = FoodLabPalette.TextMuted
                            )
                        )

                        // Quick Preset Chips (999.dp pills)
                        val quickPresets = if (isGramPortion) GRAM_QUICK_PRESETS else PORTION_QUICK_PRESETS
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                        ) {
                            quickPresets.forEach { p ->
                                val isCurrent = quantity == p
                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(pillShape)
                                        .background(if (isCurrent) Color.White else FoodLabPalette.CardElevated)
                                        .then(
                                            if (isCurrent) Modifier
                                            else Modifier.border(1.dp, Color.White.copy(alpha = 0.08f), pillShape)
                                        )
                                        .applePressEffect(pressedScale = 0.97f) { updateQuantity(p) }
                                        .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isGramPortion) "${p.toInt()}g" else "${if (p == p.toInt().toFloat()) "${p.toInt()}" else "$p"}x",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold).tabular,
                                        color = if (isCurrent) Color.Black else Color.White
                                    )
                                }
                            }
                            if (isGramPortion) {
                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(pillShape)
                                        .background(tintedSurfaceColor(FoodLabPalette.Blue, FoodLabPalette.CardElevated, 0.16f))
                                        .border(tintedBorderStroke(FoodLabPalette.Blue, 0.30f), pillShape)
                                        .applePressEffect(pressedScale = 0.97f) { updateQuantity((quantity + 25f).coerceAtMost(5000f)) }
                                        .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "+25g",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold).tabular,
                                        color = FoodLabPalette.Blue
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(pillShape)
                                        .background(tintedSurfaceColor(FoodLabPalette.Blue, FoodLabPalette.CardElevated, 0.16f))
                                        .border(tintedBorderStroke(FoodLabPalette.Blue, 0.30f), pillShape)
                                        .applePressEffect(pressedScale = 0.97f) { updateQuantity((quantity + 50f).coerceAtMost(5000f)) }
                                        .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "+50g",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold).tabular,
                                        color = FoodLabPalette.Blue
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
                                modifier = Modifier
                                    .size(48.dp)
                                    .semantics { contentDescription = "Diminuisci quantità" }
                                    .applePressEffect(pressedScale = 0.97f)
                            ) {
                                Text("-", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = servingAccent)
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = AppSpacing.Micro)
                            ) {
                                Slider(
                                    value = quantity.coerceIn(0f, maxRange),
                                    onValueChange = { raw ->
                                        val snapped = if (isGramPortion) {
                                            ((raw / 5f).roundToInt() * 5f).coerceIn(1f, maxRange)
                                        } else {
                                            ((raw * 2f).roundToInt() / 2f).coerceIn(0.5f, maxRange)
                                        }
                                        if (snapped != lastHapticSnapped) {
                                            lastHapticSnapped = snapped
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        updateQuantity(snapped)
                                    },
                                    valueRange = 0f..maxRange,
                                    colors = SliderDefaults.colors(
                                        thumbColor = servingAccent,
                                        activeTrackColor = servingAccent,
                                        inactiveTrackColor = Color.White.copy(alpha = 0.14f)
                                    )
                                )
                                SliderTactileTicks(
                                    progress = (quantity / maxRange).coerceIn(0f, 1f),
                                    maxRange = maxRange,
                                    isGramPortion = isGramPortion,
                                    activeColor = servingAccent,
                                    inactiveColor = Color.White.copy(alpha = 0.25f),
                                    labelColor = FoodLabPalette.TextMuted
                                )
                            }

                            IconButton(
                                onClick = {
                                    val maxQty = if (isGramPortion) 5000f else 100f
                                    updateQuantity((quantity + stepSize).coerceAtMost(maxQty))
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .semantics { contentDescription = "Aumenta quantità" }
                                    .applePressEffect(pressedScale = 0.97f)
                            ) {
                                Text("+", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = servingAccent)
                            }
                        }

                        // Real-time live macro calculator preview
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = FoodLabPalette.CardLow,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = AppSpacing.Default),
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("Calorie", style = MaterialTheme.typography.labelSmall, color = FoodLabPalette.TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${formatItalianInt(currentCalories)} kcal", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold).tabular, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("Carboidrati", style = MaterialTheme.typography.labelSmall, color = FoodLabPalette.TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${carbsFormatted}g", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold).tabular, color = FoodLabPalette.CarbsAmber, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("Proteine", style = MaterialTheme.typography.labelSmall, color = FoodLabPalette.TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${proFormatted}g", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold).tabular, color = FoodLabPalette.ProteinGreen, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("Grassi", style = MaterialTheme.typography.labelSmall, color = FoodLabPalette.TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${fatFormatted}g", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold).tabular, color = FoodLabPalette.FatCyan, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
                }
            }

            // Bottom CTA
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(FoodLabPalette.CardLow)
            ) {
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f), thickness = 1.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .safeBottomInsetPadding(extra = AppSpacing.Tight, includeIme = true)
                        .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight)
                ) {
                    val ctaOverAfterLog = (currentCalories - remainingCalories).coerceAtLeast(0)
                    val ctaColor = calorieOverTargetColor(ctaOverAfterLog, FoodLabPalette.Emerald)
                    val ctaContentColor = ctaContentColorFor(ctaColor)
                    Button(
                        onClick = {
                            if (isSubmitting) return@Button
                            isSubmitting = true
                            soundManager.playSound("coin")
                            val gramsToLog = (quantity * selectedPortion.weightGrams).roundToInt().coerceIn(1, 5_000)
                            viewModel.addMealEntry(currentFood, gramsToLog, mealType, currentDate)
                            android.widget.Toast.makeText(context, "${currentFood.name} aggiunto", android.widget.Toast.LENGTH_SHORT).show()
                            onMealLogged()
                        },
                        enabled = !isSubmitting && quantity.isFinite() && totalGrams in 1f..5_000f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .applePressEffect(pressedScale = 0.97f),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ctaColor,
                            contentColor = ctaContentColor,
                            disabledContainerColor = FoodLabPalette.CardElevated,
                            disabledContentColor = FoodLabPalette.TextMuted.copy(alpha = 0.5f)
                        )
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(AppSpacing.Tight))
                        Text("Registra in ${MealTypes.displayName(mealType)}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    }
}

@Composable
private fun SliderTactileTicks(
    progress: Float,
    maxRange: Float,
    isGramPortion: Boolean,
    activeColor: Color,
    inactiveColor: Color,
    labelColor: Color
) {
    val tickFractions = remember { listOf(0f, 0.25f, 0.5f, 0.75f, 1f) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.Tight),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        tickFractions.forEach { fraction ->
            val value = (maxRange * fraction).roundToInt()
            val tickLabel = if (isGramPortion) "${value}g" else if (fraction == 0f) "0" else "${value}x"
            val reached = progress >= fraction
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(if (reached) activeColor else inactiveColor.copy(alpha = 0.55f))
                )
                Spacer(modifier = Modifier.height(AppSpacing.Micro))
                Text(
                    text = tickLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp).tabular,
                    color = if (reached) activeColor else labelColor.copy(alpha = 0.75f)
                )
            }
        }
    }
}
