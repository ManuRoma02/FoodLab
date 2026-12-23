package com.example.ui.screens

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.foundation.safeBottomInsetPadding
import com.example.ui.theme.AppSpacing
import com.example.ui.theme.AppleCornerRadiusCard
import com.example.ui.theme.BentoCraftCornerRadiusCard
import com.example.ui.theme.BentoSurface
import com.example.ui.theme.FoodLabMiniMacroPill
import com.example.ui.theme.FoodLabPalette
import com.example.ui.theme.NeoBrutalCornerRadiusCard
import com.example.ui.theme.NeoBrutalSurface
import com.example.ui.theme.NothingBlack
import com.example.ui.theme.NothingCornerRadiusCard
import com.example.ui.theme.NothingMonoFontFamily
import com.example.ui.theme.NothingPillButton
import com.example.ui.theme.NothingScreenTopBar
import com.example.ui.theme.NothingSurface
import com.example.ui.theme.NothingSurfaceRaised
import com.example.ui.theme.NothingTextDisplay
import com.example.ui.theme.NothingTextSecondary
import com.example.ui.theme.NothingTextField
import com.example.ui.theme.concentricCornerRadius
import com.example.ui.theme.foodLabCardBorder
import com.example.ui.theme.foodLabCardShape
import com.example.ui.theme.formatItalianInt
import com.example.ui.theme.isBentoCraft
import com.example.ui.theme.isNeoBrutalist
import com.example.ui.theme.isNothingOs
import com.example.ui.theme.macroColors
import com.example.ui.theme.neoHardShadow
import com.example.ui.theme.tabular
import com.example.ui.theme.tintedBorderStroke
import com.example.ui.theme.tintedSurfaceColor
import com.example.util.LocalSoundManager
import java.util.Locale
import kotlinx.coroutines.delay

private val SelectedIngredientsSaver = listSaver<List<Pair<FoodItem, Int>>, Any>(
    save = { list ->
        buildList(list.size * 13) {
            list.forEach { (food, weight) ->
                add(food.id)
                add(food.name)
                add(food.brand)
                add(food.caloriesPer100g)
                add(food.proteinPer100g)
                add(food.carbsPer100g)
                add(food.fatPer100g)
                add(food.defaultServingSize)
                add(food.isFavorite)
                add(food.useCount)
                add(food.barcode)
                add(food.isUserCreated)
                add(weight)
            }
        }
    },
    restore = { restored ->
        buildList(restored.size / 13) {
            var index = 0
            while (index + 12 < restored.size) {
                val id = restored[index] as? Int
                val name = restored[index + 1] as? String
                val brand = restored[index + 2] as? String
                val caloriesPer100g = restored[index + 3] as? Int
                val proteinPer100g = restored[index + 4] as? Float
                val carbsPer100g = restored[index + 5] as? Float
                val fatPer100g = restored[index + 6] as? Float
                val defaultServingSize = restored[index + 7] as? Int
                val isFavorite = restored[index + 8] as? Boolean
                val useCount = restored[index + 9] as? Int
                val barcode = restored[index + 10] as? String
                val isUserCreated = restored[index + 11] as? Boolean
                val weight = restored[index + 12] as? Int
                if (id != null && name != null && brand != null &&
                    caloriesPer100g != null && proteinPer100g != null &&
                    carbsPer100g != null && fatPer100g != null &&
                    defaultServingSize != null && isFavorite != null &&
                    useCount != null && barcode != null &&
                    isUserCreated != null && weight != null
                ) {
                    add(
                        FoodItem(
                            id = id,
                            name = name,
                            brand = brand,
                            caloriesPer100g = caloriesPer100g,
                            proteinPer100g = proteinPer100g,
                            carbsPer100g = carbsPer100g,
                            fatPer100g = fatPer100g,
                            defaultServingSize = defaultServingSize,
                            isFavorite = isFavorite,
                            useCount = useCount,
                            barcode = barcode,
                            isUserCreated = isUserCreated
                        ) to weight
                    )
                }
                index += 13
            }
        }
    }
)

private data class RecipeDraftTotals(
    val totalGrams: Int,
    val totalCalories: Int,
    val totalProtein: Float,
    val totalCarbs: Float,
    val totalFat: Float,
    val perServingGrams: Int,
    val perServingCalories: Int,
    val perServingProtein: Float,
    val perServingCarbs: Float,
    val perServingFat: Float
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateRecipeScreen(
    viewModel: com.example.ui.RecipesViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val haptics = LocalHapticFeedback.current
    val soundManager = LocalSoundManager.current

    var recipeName by rememberSaveable { mutableStateOf("") }
    var servingsText by rememberSaveable { mutableStateOf("1") }
    var selectedIngredients by rememberSaveable(stateSaver = SelectedIngredientsSaver) {
        mutableStateOf<List<Pair<FoodItem, Int>>>(emptyList())
    }
    var isSaving by remember { mutableStateOf(false) }

    val servings = remember(servingsText) {
        servingsText.toIntOrNull()?.coerceAtLeast(1) ?: 1
    }

    // Live Totals & Per Portion Calculations (single memoized pass)
    val totals = remember(selectedIngredients, servings) {
        var tGrams = 0
        var tCals = 0
        var tPro = 0f
        var tCarbs = 0f
        var tFat = 0f
        for (i in selectedIngredients.indices) {
            val (food, weight) = selectedIngredients[i]
            tGrams += weight
            val item = com.example.util.NutritionCalculator.fromPer100g(
                quantityGrams = weight,
                caloriesPer100g = food.caloriesPer100g,
                proteinPer100g = food.proteinPer100g,
                carbsPer100g = food.carbsPer100g,
                fatPer100g = food.fatPer100g
            )
            tCals += item.calories
            tPro += item.protein
            tCarbs += item.carbs
            tFat += item.fat
        }
        val safeServings = servings.coerceAtLeast(1)
        RecipeDraftTotals(
            totalGrams = tGrams,
            totalCalories = tCals,
            totalProtein = tPro,
            totalCarbs = tCarbs,
            totalFat = tFat,
            perServingGrams = tGrams / safeServings,
            perServingCalories = (tCals.toFloat() / safeServings).toInt(),
            perServingProtein = tPro / safeServings,
            perServingCarbs = tCarbs / safeServings,
            perServingFat = tFat / safeServings
        )
    }
    val totalGrams = totals.totalGrams
    val totalCalories = totals.totalCalories
    val totalProtein = totals.totalProtein
    val totalCarbs = totals.totalCarbs
    val totalFat = totals.totalFat
    val perServingGrams = totals.perServingGrams
    val perServingCalories = totals.perServingCalories
    val perServingProtein = totals.perServingProtein
    val perServingCarbs = totals.perServingCarbs
    val perServingFat = totals.perServingFat

    val selectedFoodIds = remember(selectedIngredients) {
        HashSet<Int>(selectedIngredients.size * 2).apply {
            for (i in selectedIngredients.indices) {
                val id = selectedIngredients[i].first.id
                if (id != 0) add(id)
            }
        }
    }

    val isSaveEnabled = recipeName.isNotBlank() && selectedIngredients.isNotEmpty() && servings >= 1

    fun safePlaySound(soundName: String) {
        try {
            soundManager.playSound(soundName)
        } catch (e: Exception) {
            Log.e("CreateRecipeScreen", "Sound play error", e)
        }
    }

    fun safeHaptics() {
        try {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        } catch (e: Exception) {
            Log.e("CreateRecipeScreen", "Haptics error", e)
        }
    }

    val isNothing = MaterialTheme.isNothingOs
    val calorieColor = MaterialTheme.macroColors.calories

    fun handleSave() {
        if (!isSaveEnabled || isSaving) return
        isSaving = true
        safeHaptics()
        safePlaySound("power_up")
        viewModel.saveRecipe(recipeName, servings, selectedIngredients)
        onNavigateBack()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isNothing) NothingBlack else MaterialTheme.colorScheme.background)
    ) {
        // Header Bar (Cancel/Back top-left only; primary CTA anchored full-width at bottom)
        if (isNothing) {
            NothingScreenTopBar(
                title = "Nuova Ricetta",
                subtitle = "RECIPE BUILDER",
                onBackClick = onNavigateBack
            )
        } else {
            val pillShape = RoundedCornerShape(999.dp)
            Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(pillShape)
                            .background(FoodLabPalette.CardElevated)
                            .border(1.dp, Color.White.copy(alpha = 0.08f), pillShape)
                            .applePressEffect(pressedScale = 0.96f, onClick = onNavigateBack)
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Annulla",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White
                        )
                    }

                    Text(
                        text = "Nuova Ricetta",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f), thickness = 1.dp)
            }
        }

        // Scrollable Body
        val cardShape = RoundedCornerShape(22.dp)
        val pillShape = RoundedCornerShape(999.dp)
        val isNeo = MaterialTheme.isNeoBrutalist
        val isBento = MaterialTheme.isBentoCraft
        val heroBgTop = remember { tintedSurfaceColor(FoodLabPalette.Emerald, FoodLabPalette.CardDark, 0.08f) }
        val proLabel = remember(perServingProtein) { String.format(Locale.US, "P %.1fg", perServingProtein) }
        val carbsLabel = remember(perServingCarbs) { String.format(Locale.US, "C %.1fg", perServingCarbs) }
        val fatLabel = remember(perServingFat) { String.format(Locale.US, "G %.1fg", perServingFat) }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Default),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
        ) {
            // Live Hero Macro Summary Card at TOP (Proposta 06 Midnight OLED)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(Brush.verticalGradient(listOf(heroBgTop, FoodLabPalette.CardDark)))
                    .border(1.dp, Color.White.copy(alpha = 0.10f), cardShape)
                    .padding(AppSpacing.Default),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(
                        modifier = Modifier.weight(1f).padding(end = AppSpacing.Tight),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "VALORI PER PORZIONE",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                            color = FoodLabPalette.TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Totale: ${formatItalianInt(totalCalories)} kcal (${totalGrams}g)",
                            style = MaterialTheme.typography.labelSmall.tabular,
                            color = FoodLabPalette.TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = formatItalianInt(perServingCalories),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 30.sp,
                                lineHeight = 32.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = (-0.8).sp
                            ).tabular,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "kcal",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = FoodLabPalette.TextMuted,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }
                }

                // Macro distribution bar
                MacroDistributionBar(
                    carbs = totalCarbs,
                    protein = totalProtein,
                    fat = totalFat,
                    modifier = Modifier.fillMaxWidth()
                )

                // Compact Macro Pills row (Per Portion)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FoodLabMiniMacroPill(text = proLabel, accentColor = FoodLabPalette.ProteinGreen, modifier = Modifier.weight(1f))
                    FoodLabMiniMacroPill(text = carbsLabel, accentColor = FoodLabPalette.CarbsAmber, modifier = Modifier.weight(1f))
                    FoodLabMiniMacroPill(text = fatLabel, accentColor = FoodLabPalette.FatCyan, modifier = Modifier.weight(1f))
                }
            }

            // Recipe Name & Servings Form Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(FoodLabPalette.CardDark)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), cardShape)
                    .padding(AppSpacing.Default),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight),
                verticalAlignment = Alignment.Bottom
            ) {
                OutlinedTextField(
                    value = recipeName,
                    onValueChange = { recipeName = it },
                    label = { Text("Nome Ricetta (es. Carbonara)", style = MaterialTheme.typography.labelSmall) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FoodLabPalette.Blue,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.10f),
                        focusedContainerColor = FoodLabPalette.CardElevated,
                        unfocusedContainerColor = FoodLabPalette.CardLow,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = FoodLabPalette.Blue,
                        unfocusedLabelColor = FoodLabPalette.TextMuted
                    )
                )

                // Servings Stepper Input
                Column(
                    modifier = Modifier.widthIn(min = 120.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "PORZIONI",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                        color = FoodLabPalette.TextMuted
                    )
                    Spacer(modifier = Modifier.height(AppSpacing.Micro))
                    Row(
                        modifier = Modifier
                            .clip(pillShape)
                            .background(FoodLabPalette.CardLow)
                            .border(1.dp, Color.White.copy(alpha = 0.08f), pillShape)
                            .padding(horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                val current = servingsText.toIntOrNull() ?: 1
                                servingsText = (current - 1).coerceAtLeast(1).toString()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .applePressEffect(pressedScale = 0.94f)
                        ) {
                            Text("-", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        }

                        Text(
                            text = "$servings",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold).tabular,
                            color = Color.White
                        )

                        IconButton(
                            onClick = {
                                val current = servingsText.toIntOrNull() ?: 1
                                servingsText = (current + 1).coerceAtMost(99).toString()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .applePressEffect(pressedScale = 0.94f)
                        ) {
                            Text("+", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = FoodLabPalette.Emerald)
                        }
                    }
                }
            }

            // Selected Ingredients Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "INGREDIENTI SELEZIONATI (${selectedIngredients.size})",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp).tabular,
                    color = FoodLabPalette.TextMuted
                )
            }

            if (selectedIngredients.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .background(if (isNothing) NothingSurface else FoodLabPalette.CardDark)
                        .then(
                            if (isNothing) Modifier
                            else Modifier.border(1.dp, Color.White.copy(alpha = 0.08f), cardShape)
                        )
                        .padding(AppSpacing.Medium),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isNothing) "[NO_INGREDIENTS] Seleziona ingredienti dal database." else "Nessun ingrediente aggiunto. Seleziona gli ingredienti in basso.",
                        style = if (isNothing) MaterialTheme.typography.bodySmall.copy(fontFamily = NothingMonoFontFamily) else MaterialTheme.typography.bodyMedium,
                        color = if (isNothing) NothingTextSecondary else FoodLabPalette.TextMuted
                    )
                }
            } else {
                val itemShape = if (isNothing) RoundedCornerShape(NothingCornerRadiusCard) else cardShape
                val itemBorder = if (isNothing) foodLabCardBorder() else BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                val itemBg = if (isNothing) NothingSurface else FoodLabPalette.CardDark
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
                    selectedIngredients.forEachIndexed { index, (food, weight) ->
                        val factor = weight / 100f
                        val itemCals = (food.caloriesPer100g * factor).toInt()

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .applePressEffect(pressedScale = 0.97f),
                            shape = itemShape,
                            colors = CardDefaults.cardColors(containerColor = itemBg),
                            border = itemBorder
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
                                    Column(modifier = Modifier.weight(1f).padding(end = AppSpacing.Tight)) {
                                        Text(
                                            text = food.name,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
                                            color = Color.White,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (food.brand.isNotEmpty()) {
                                            Text(
                                                text = food.brand,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = FoodLabPalette.TextMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Text(
                                        text = "${formatItalianInt(itemCals)} kcal",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold).tabular,
                                        color = Color.White
                                    )

                                    IconButton(
                                        onClick = {
                                            safeHaptics()
                                            safePlaySound("click")
                                            selectedIngredients = selectedIngredients.filterIndexed { i, _ -> i != index }
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Rimuovi",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }

                                // Inline Gram Stepper Controls
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(pillShape)
                                        .background(FoodLabPalette.CardLow)
                                        .border(1.dp, Color.White.copy(alpha = 0.06f), pillShape)
                                        .padding(horizontal = 4.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Button(
                                        onClick = {
                                            val newWeight = (weight - 10).coerceAtLeast(1)
                                            selectedIngredients = selectedIngredients.mapIndexed { i, pair ->
                                                if (i == index) pair.first to newWeight else pair
                                            }
                                        },
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 48.dp)
                                            .applePressEffect(pressedScale = 0.97f),
                                        contentPadding = PaddingValues(horizontal = AppSpacing.Default),
                                        shape = pillShape,
                                        colors = ButtonDefaults.buttonColors(containerColor = FoodLabPalette.CardElevated)
                                    ) {
                                        Text("-10g", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold).tabular, color = Color.White)
                                    }

                                    Text(
                                        text = "${weight}g",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold).tabular,
                                        color = Color.White
                                    )

                                    Button(
                                        onClick = {
                                            val newWeight = (weight + 10).coerceAtMost(5000)
                                            selectedIngredients = selectedIngredients.mapIndexed { i, pair ->
                                                if (i == index) pair.first to newWeight else pair
                                            }
                                        },
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 48.dp)
                                            .applePressEffect(pressedScale = 0.97f),
                                        contentPadding = PaddingValues(horizontal = AppSpacing.Default),
                                        shape = pillShape,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = tintedSurfaceColor(FoodLabPalette.Emerald, FoodLabPalette.CardElevated, 0.18f),
                                            contentColor = FoodLabPalette.Emerald
                                        )
                                    ) {
                                        Text("+10g", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold).tabular, color = FoodLabPalette.Emerald)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Food Search Section (isolated so ingredient typing doesn't recompose header/hero/selected list)
            Spacer(modifier = Modifier.height(AppSpacing.Tight))
            RecipeIngredientSearchSection(
                allFoodsFlow = viewModel.allFoods,
                searchIngredients = viewModel::searchIngredients,
                selectedFoodIds = selectedFoodIds,
                isNothing = isNothing,
                onAddIngredient = { food ->
                    safeHaptics()
                    safePlaySound("coin")
                    selectedIngredients = selectedIngredients + (food to 100)
                }
            )
        }

        // Full-width primary CTA anchored above Android gesture bar & keyboard
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isNothing) NothingBlack else FoodLabPalette.CardLow)
        ) {
            if (!isNothing) {
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f), thickness = 1.dp)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .safeBottomInsetPadding(extra = AppSpacing.Tight, includeIme = true)
                    .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight)
            ) {
                if (isNothing) {
                    NothingPillButton(
                        text = if (isSaving) "SALVATAGGIO..." else "SALVA RICETTA",
                        onClick = { handleSave() },
                        enabled = isSaveEnabled && !isSaving,
                        isPrimary = true,
                        modifier = Modifier.fillMaxWidth(),
                        minHeight = 48.dp
                    )
                } else {
                    Button(
                        onClick = { handleSave() },
                        enabled = isSaveEnabled && !isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .applePressEffect(pressedScale = 0.97f),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FoodLabPalette.Emerald,
                            contentColor = Color.Black,
                            disabledContainerColor = FoodLabPalette.CardElevated,
                            disabledContentColor = FoodLabPalette.TextMuted.copy(alpha = 0.5f)
                        )
                    ) {
                        Text(
                            text = if (isSaving) "Salvataggio..." else "Salva ricetta",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecipeIngredientSearchSection(
    allFoodsFlow: kotlinx.coroutines.flow.StateFlow<List<FoodItem>>,
    searchIngredients: (String) -> kotlinx.coroutines.flow.Flow<List<FoodItem>>,
    selectedFoodIds: Set<Int>,
    isNothing: Boolean,
    onAddIngredient: (FoodItem) -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val allFoods by allFoodsFlow.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val searchKeyboardOptions = remember {
        KeyboardOptions(
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Search
        )
    }
    val searchKeyboardActions = remember(focusManager, keyboardController) {
        KeyboardActions(
            onSearch = {
                keyboardController?.hide()
                focusManager.clearFocus()
            }
        )
    }

    val searchResults by produceState<List<FoodItem>>(initialValue = emptyList(), searchQuery, allFoods) {
        val query = searchQuery.trim()
        if (query.isEmpty()) {
            value = allFoods.take(25)
        } else {
            delay(120)
            searchIngredients(query).collect { matches ->
                value = matches.take(25)
            }
        }
    }

    Text(
        text = "AGGIUNGI INGREDIENTI DA DATABASE",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
        color = FoodLabPalette.TextMuted
    )

    // Search Bar
    if (isNothing) {
        NothingTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = "CERCA INGREDIENTE",
            placeholder = "Nome alimento...",
            isUnderlineStyle = false,
            keyboardOptions = searchKeyboardOptions,
            keyboardActions = searchKeyboardActions,
            leadingContent = { Icon(Icons.Default.Search, contentDescription = null, tint = NothingTextSecondary, modifier = Modifier.size(18.dp)) }
        )
    } else {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Cerca alimento...", color = FoodLabPalette.TextMuted) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = FoodLabPalette.TextMuted) },
            singleLine = true,
            keyboardOptions = searchKeyboardOptions,
            keyboardActions = searchKeyboardActions,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = FoodLabPalette.Blue,
                unfocusedBorderColor = Color.White.copy(alpha = 0.10f),
                focusedContainerColor = FoodLabPalette.CardElevated,
                unfocusedContainerColor = FoodLabPalette.CardDark,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )
    }

    // Search Results List
    val defaultCardShape = if (isNothing) RoundedCornerShape(NothingCornerRadiusCard) else RoundedCornerShape(22.dp)
    val defaultBg = if (isNothing) NothingSurface else FoodLabPalette.CardDark
    val addedBg = if (isNothing) NothingSurfaceRaised else tintedSurfaceColor(FoodLabPalette.Emerald, FoodLabPalette.CardDark, 0.10f)
    val defaultBorder = if (isNothing) foodLabCardBorder() else BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    val addedBorder = if (isNothing) BorderStroke(1.5.dp, NothingTextDisplay) else tintedBorderStroke(FoodLabPalette.Emerald, 0.45f, 1.5.dp)

    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
        searchResults.forEach { food ->
            val isAlreadyAdded = food.id != 0 && selectedFoodIds.contains(food.id)

            Surface(
                onClick = { onAddIngredient(food) },
                shape = defaultCardShape,
                color = if (isAlreadyAdded) addedBg else defaultBg,
                border = if (isAlreadyAdded) addedBorder else defaultBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .applePressEffect(pressedScale = 0.97f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.ButtonVertical),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = AppSpacing.Tight)) {
                        Text(
                            text = food.name,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (food.brand.isNotEmpty()) {
                            Text(
                                text = food.brand,
                                style = MaterialTheme.typography.labelSmall,
                                color = FoodLabPalette.TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                    ) {
                        Text(
                            text = "${formatItalianInt(food.caloriesPer100g)} kcal/100g",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold).tabular,
                            color = Color.White
                        )

                        Button(
                            onClick = { onAddIngredient(food) },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .applePressEffect(pressedScale = 0.97f),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = AppSpacing.Tight),
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FoodLabPalette.Blue,
                                contentColor = Color.Black
                            )
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Aggiungi", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(AppSpacing.Micro))
                            Text("Aggiungi", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }
    }
}
