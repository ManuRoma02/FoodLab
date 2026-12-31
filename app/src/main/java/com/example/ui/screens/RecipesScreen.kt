package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.RecipesViewModel
import com.example.ui.SessionManager
import com.example.ui.foundation.AppleSprings
import com.example.ui.foundation.animatorDurationScale
import com.example.ui.theme.AppSpacing
import com.example.ui.theme.BentoSurface
import com.example.ui.theme.NeoBrutalSurface
import com.example.ui.theme.NothingBlack
import com.example.ui.theme.NothingEmptyState
import com.example.ui.theme.NothingMonoFontFamily
import com.example.ui.theme.NothingPillButton
import com.example.ui.theme.NothingRed
import com.example.ui.theme.NothingScreenTopBar
import com.example.ui.theme.NothingSectionHeader
import com.example.ui.theme.NothingStatRow
import com.example.ui.theme.NothingSurfaceCard
import com.example.ui.theme.NothingTechnicalChip
import com.example.ui.theme.NothingTextDisplay
import com.example.ui.theme.NothingTextSecondary
import com.example.ui.theme.NothingTypeScale
import com.example.ui.theme.FoodLabCircleAddButton
import com.example.ui.theme.FoodLabMiniMacroPill
import com.example.ui.theme.FoodLabPalette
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
import com.example.util.MealTypes
import kotlinx.coroutines.launch
import java.util.Date
import java.util.Locale

private val QUICK_LOG_MEALS = listOf(MealTypes.BREAKFAST, MealTypes.LUNCH, MealTypes.DINNER, MealTypes.SNACK)

private data class RecipeCardSummary(
    val servings: Int,
    val totalCals: Int,
    val perServingCals: Int,
    val perServingCarbsStr: String,
    val perServingProStr: String,
    val perServingFatStr: String,
    val totalCarbsStr: String,
    val totalProStr: String,
    val totalFatStr: String,
    val ingredientCalories: List<Int>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipesScreen(
    viewModel: RecipesViewModel = viewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateToCreateRecipe: () -> Unit = {}
) {
    val haptics = LocalHapticFeedback.current
    val soundManager = LocalSoundManager.current
    val today = remember { SessionManager.formatDate(Date()) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var isLoggingMeal by remember { mutableStateOf(false) }

    val templatesWithItems by viewModel.allTemplates.collectAsStateWithLifecycle(initialValue = emptyList())

    val isNothing = MaterialTheme.isNothingOs

    val buildDeleteHandler: (MealTemplateWithItems) -> () -> Unit = { recipeWithItems ->
        {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            soundManager.playSound("click")
            viewModel.deleteRecipe(recipeWithItems.template.id)
            coroutineScope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                val result = snackbarHostState.showSnackbar(
                    message = "Ricetta \"${recipeWithItems.template.name}\" eliminata",
                    actionLabel = "Annulla",
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    val restoredIngredients = recipeWithItems.items.map { item ->
                        FoodItem(
                            id = item.foodId,
                            name = item.foodName,
                            brand = item.brand,
                            caloriesPer100g = item.caloriesPer100g,
                            proteinPer100g = item.proteinPer100g,
                            carbsPer100g = item.carbsPer100g,
                            fatPer100g = item.fatPer100g,
                            defaultServingSize = item.defaultServingSize
                        ) to item.quantityGrams
                    }
                    viewModel.saveRecipe(
                        name = recipeWithItems.template.name,
                        servings = recipeWithItems.template.servings,
                        ingredients = restoredIngredients
                    )
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (isNothing) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(NothingBlack)
            ) {
                NothingScreenTopBar(
                    title = "Le Mie Ricette",
                    subtitle = "Piatti composti · Personalizzati",
                    onBackClick = onNavigateBack,
                    trailingAction = {
                        NothingPillButton(
                            text = "+ Nuova",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                soundManager.playSound("click")
                                onNavigateToCreateRecipe()
                            },
                            isPrimary = true,
                            minHeight = 48.dp
                        )
                    }
                )

                if (templatesWithItems.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        NothingEmptyState(
                            title = "Nessuna ricetta salvata",
                            description = "Crea un piatto composto combinando più ingredienti per registrarlo in 1 tap.",
                            actionText = "Crea prima ricetta",
                            onAction = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                soundManager.playSound("click")
                                onNavigateToCreateRecipe()
                            }
                        )
                    }
                } else {
                    val listState = rememberLazyListState()
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = AppSpacing.Default),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight),
                        contentPadding = PaddingValues(top = AppSpacing.Default, bottom = 136.dp)
                    ) {
                        items(
                            items = templatesWithItems,
                            key = { it.template.id },
                            contentType = { "recipe_template" }
                        ) { recipeWithItems ->
                            val onDelete = remember(recipeWithItems) { buildDeleteHandler(recipeWithItems) }
                            val onLogToMeal = remember(recipeWithItems, today) {
                                { mealType: String ->
                                    if (!isLoggingMeal) {
                                        isLoggingMeal = true
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        soundManager.playSound("coin")
                                        viewModel.logRecipeMeal(recipeWithItems, mealType, today)
                                        onNavigateBack()
                                    }
                                }
                            }
                            RecipeCard(
                                recipeWithItems = recipeWithItems,
                                onDelete = onDelete,
                                onLogToMeal = onLogToMeal
                            )
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // Top Bar Header (NO ARROW ICONS)
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    tonalElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f, fill = false).padding(end = AppSpacing.Tight),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .applePressEffect(pressedScale = 0.94f, onClick = onNavigateBack),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(FoodLabPalette.CardElevated)
                                        .border(1.dp, FoodLabPalette.BorderSoft, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Chiudi",
                                        tint = Color.White,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "Le Mie Ricette",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Piatti composti e ricette personalizzate",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FoodLabPalette.TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                soundManager.playSound("click")
                                onNavigateToCreateRecipe()
                            },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .applePressEffect(pressedScale = 0.97f),
                            shape = RoundedCornerShape(999.dp),
                            contentPadding = PaddingValues(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FoodLabPalette.Blue,
                                contentColor = Color.Black
                            )
                        ) {
                            Text(
                                text = "+ Nuova",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.Black,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // List of Recipes
                if (templatesWithItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(AppSpacing.Medium),
                        contentAlignment = Alignment.Center
                    ) {
                        val isNeo = MaterialTheme.isNeoBrutalist
                        val isBento = MaterialTheme.isBentoCraft
                        val emptyShape = if (!isNeo && !isBento) RoundedCornerShape(22.dp) else foodLabCardShape()
                        val emptyBorder = if (!isNeo && !isBento) BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)) else foodLabCardBorder()
                        val emptyBg = when {
                            isNeo -> NeoBrutalSurface
                            isBento -> BentoSurface
                            else -> FoodLabPalette.CardDark
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (isNeo) Modifier.neoHardShadow(offset = 4.dp, color = MaterialTheme.colorScheme.outline, cornerRadius = 12.dp)
                                    else Modifier
                                ),
                            shape = emptyShape,
                            colors = CardDefaults.cardColors(containerColor = emptyBg),
                            border = emptyBorder
                        ) {
                            Column(
                                modifier = Modifier.padding(AppSpacing.Medium),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    modifier = Modifier.size(56.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                                Text(
                                    text = "Nessuna ricetta salvata",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Crea un piatto composto combinando più ingredienti per registrarlo in 1 tap nei tuoi pasti.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(AppSpacing.Micro))
                                Button(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        soundManager.playSound("click")
                                        onNavigateToCreateRecipe()
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = FoodLabPalette.Blue),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .applePressEffect(pressedScale = 0.97f)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(AppSpacing.Tight))
                                    Text("CREA PRIMA RICETTA", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                                }
                            }
                        }
                    }
                } else {
                    val listState = rememberLazyListState()
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = AppSpacing.Default),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight),
                        contentPadding = PaddingValues(top = AppSpacing.Default, bottom = 136.dp)
                    ) {
                        items(
                            items = templatesWithItems,
                            key = { it.template.id },
                            contentType = { "recipe_template" }
                        ) { recipeWithItems ->
                            val onDelete = remember(recipeWithItems) { buildDeleteHandler(recipeWithItems) }
                            val onLogToMeal = remember(recipeWithItems, today) {
                                { mealType: String ->
                                    if (!isLoggingMeal) {
                                        isLoggingMeal = true
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        soundManager.playSound("coin")
                                        viewModel.logRecipeMeal(recipeWithItems, mealType, today)
                                        onNavigateBack()
                                    }
                                }
                            }
                            RecipeCard(
                                recipeWithItems = recipeWithItems,
                                onDelete = onDelete,
                                onLogToMeal = onLogToMeal
                            )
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
}

@Composable
private fun RecipeCard(
    recipeWithItems: MealTemplateWithItems,
    onDelete: () -> Unit,
    onLogToMeal: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val summary = remember(recipeWithItems) {
        val servings = recipeWithItems.template.servings.coerceAtLeast(1)
        var totalCals = 0
        var totalPro = 0f
        var totalCarbs = 0f
        var totalFat = 0f
        val itemCals = ArrayList<Int>(recipeWithItems.items.size)
        for (item in recipeWithItems.items) {
            val cals = (item.caloriesPer100g * item.quantityGrams / 100f).toInt()
            itemCals.add(cals)
            totalCals += cals
            totalPro += item.proteinPer100g * item.quantityGrams / 100f
            totalCarbs += item.carbsPer100g * item.quantityGrams / 100f
            totalFat += item.fatPer100g * item.quantityGrams / 100f
        }
        val perServingCals = (totalCals.toFloat() / servings).toInt()
        val perServingPro = totalPro / servings
        val perServingCarbs = totalCarbs / servings
        val perServingFat = totalFat / servings
        val loc = Locale.getDefault()
        RecipeCardSummary(
            servings = servings,
            totalCals = totalCals,
            perServingCals = perServingCals,
            perServingCarbsStr = String.format(loc, "%.1f", perServingCarbs),
            perServingProStr = String.format(loc, "%.1f", perServingPro),
            perServingFatStr = String.format(loc, "%.1f", perServingFat),
            totalCarbsStr = String.format(loc, "%.1f", totalCarbs),
            totalProStr = String.format(loc, "%.1f", totalPro),
            totalFatStr = String.format(loc, "%.1f", totalFat),
            ingredientCalories = itemCals
        )
    }
    val servings = summary.servings
    val totalCals = summary.totalCals
    val perServingCals = summary.perServingCals

    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val isNothing = MaterialTheme.isNothingOs
    val motionAllowed = animatorDurationScale() > 0f
    val calorieColor = MaterialTheme.macroColors.calories

    if (isNothing) {
        NothingSurfaceCard(
            modifier = Modifier
                .applePressEffect(pressedScale = 0.97f)
                .then(
                    if (motionAllowed) Modifier.animateContentSize(animationSpec = tween(durationMillis = 200, easing = AppleSprings.EaseOut))
                    else Modifier
                ),
            onClick = { expanded = !expanded }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recipeWithItems.template.name,
                        style = NothingTypeScale.Subheading,
                        color = NothingTextDisplay,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${recipeWithItems.items.size} INGREDIENTI • $servings ${if (servings == 1) "PORZIONE" else "PORZIONI"}",
                        style = NothingTypeScale.Label.copy(fontSize = 11.sp).tabular,
                        color = NothingTextSecondary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$perServingCals",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = NothingMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ).tabular,
                        color = NothingTextDisplay
                    )
                    Text(
                        text = "KCAL / PORZ",
                        style = NothingTypeScale.Label.copy(fontSize = 11.sp),
                        color = NothingTextSecondary
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Elimina",
                        tint = NothingRed
                    )
                }
            }

            Spacer(modifier = Modifier.height(AppSpacing.Tight))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
            ) {
                NothingTechnicalChip(label = "C", value = "${summary.perServingCarbsStr}G")
                NothingTechnicalChip(label = "P", value = "${summary.perServingProStr}G")
                NothingTechnicalChip(label = "F", value = "${summary.perServingFatStr}G")
            }

            AnimatedVisibility(
                visible = expanded,
                enter = if (motionAllowed) {
                    expandVertically(
                        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
                    ) + fadeIn()
                } else {
                    EnterTransition.None
                },
                exit = if (motionAllowed) {
                    shrinkVertically(animationSpec = tween(durationMillis = 180, easing = AppleSprings.EaseOut)) +
                        fadeOut(animationSpec = tween(durationMillis = 140, easing = AppleSprings.EaseOut))
                } else {
                    ExitTransition.None
                }
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    Spacer(modifier = Modifier.height(AppSpacing.Tight))

                    NothingSectionHeader(title = "Riepilogo nutrizionale")
                    NothingStatRow(
                        label = "Per porzione (1/$servings)",
                        value = "$perServingCals",
                        unit = "KCAL"
                    )
                    NothingStatRow(
                        label = "Totale ricetta",
                        value = "$totalCals",
                        unit = "KCAL",
                        showDivider = false
                    )

                    Spacer(modifier = Modifier.height(AppSpacing.Micro))
                    NothingSectionHeader(title = "Ingredienti")
                    recipeWithItems.items.forEachIndexed { idx, item ->
                        val itemCals = summary.ingredientCalories[idx]
                        NothingStatRow(
                            label = "${item.foodName} (${item.quantityGrams}g)",
                            value = "$itemCals",
                            unit = "KCAL",
                            showDivider = idx < recipeWithItems.items.lastIndex
                        )
                    }

                    Spacer(modifier = Modifier.height(AppSpacing.Tight))
                    NothingSectionHeader(title = "Registra 1 porzione")
                    Spacer(modifier = Modifier.height(AppSpacing.Micro))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                    ) {
                        QUICK_LOG_MEALS.forEach { meal ->
                            NothingTechnicalChip(
                                label = "+ ${MealTypes.displayName(meal)}",
                                isActive = false,
                                onClick = { onLogToMeal(meal) },
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                            )
                        }
                    }
                }
            }
        }
        return
    }

    val isMidnight = !isNeo && !isBento
    val cardShape = if (isMidnight) RoundedCornerShape(22.dp) else foodLabCardShape()
    val cardBorder = if (isMidnight) BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)) else foodLabCardBorder()
    val cardBg = when {
        isNeo -> NeoBrutalSurface
        isBento -> BentoSurface
        else -> FoodLabPalette.CardDark
    }
    val resolvedCalorieColor = if (isMidnight) Color.White else calorieColor

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isNeo) Modifier.neoHardShadow(offset = 4.dp, color = MaterialTheme.colorScheme.outline, cornerRadius = 12.dp)
                else Modifier
            )
            .applePressEffect(pressedScale = 0.97f) { expanded = !expanded },
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = cardBorder
    ) {
        Column(
            modifier = Modifier
                .padding(start = AppSpacing.Default, end = AppSpacing.Default, top = AppSpacing.Default, bottom = AppSpacing.Tight)
                .then(
                    if (motionAllowed) Modifier.animateContentSize(animationSpec = tween(durationMillis = 200, easing = AppleSprings.EaseOut))
                    else Modifier
                ),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recipeWithItems.template.name,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.2).sp
                        ),
                        color = if (isMidnight) Color.White else MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${recipeWithItems.items.size} ingredienti • $servings ${if (servings == 1) "porzione" else "porzioni"}",
                        style = MaterialTheme.typography.labelSmall.tabular,
                        color = if (isMidnight) FoodLabPalette.TextMuted else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.padding(start = AppSpacing.Tight)
                ) {
                    Text(
                        text = if (isMidnight) formatItalianInt(perServingCals) else "$perServingCals kcal",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 22.sp
                        ).tabular,
                        color = resolvedCalorieColor
                    )
                    Text(
                        text = if (isMidnight) "kcal / porz" else "per porzione",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = if (isMidnight) FoodLabPalette.TextMuted else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Elimina",
                        tint = if (isMidnight) Color(0xFFFF6961) else MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Macro summary pills row per portion + quick-add trigger
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isMidnight) {
                        FoodLabMiniMacroPill(text = "P ${summary.perServingProStr}g", accentColor = FoodLabPalette.ProteinGreen)
                        FoodLabMiniMacroPill(text = "C ${summary.perServingCarbsStr}g", accentColor = FoodLabPalette.CarbsAmber)
                        FoodLabMiniMacroPill(text = "F ${summary.perServingFatStr}g", accentColor = FoodLabPalette.FatCyan)
                    } else {
                        MacroPill(label = "C: ${summary.perServingCarbsStr}g/porz", color = MaterialTheme.macroColors.carbs)
                        MacroPill(label = "P: ${summary.perServingProStr}g/porz", color = MaterialTheme.macroColors.protein)
                        MacroPill(label = "F: ${summary.perServingFatStr}g/porz", color = MaterialTheme.macroColors.fat)
                    }
                }
                if (isMidnight) {
                    FoodLabCircleAddButton(
                        onClick = { expanded = !expanded },
                        accentColor = FoodLabPalette.Blue,
                        filled = expanded,
                        contentDescription = if (expanded) "Chiudi pasti rapidi" else "Registra ${recipeWithItems.template.name}"
                    )
                }
            }

            // Expanded ingredients details & total comparison
            AnimatedVisibility(
                visible = expanded,
                enter = if (motionAllowed) {
                    expandVertically(
                        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
                    ) + fadeIn()
                } else {
                    EnterTransition.None
                },
                exit = if (motionAllowed) {
                    shrinkVertically(animationSpec = tween(durationMillis = 180, easing = AppleSprings.EaseOut)) +
                        fadeOut(animationSpec = tween(durationMillis = 140, easing = AppleSprings.EaseOut))
                } else {
                    ExitTransition.None
                }
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    Spacer(modifier = Modifier.height(AppSpacing.Micro))

                    Text(
                        text = "Riepilogo nutrizionale",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Per porzione (1 di $servings): ${formatItalianInt(perServingCals)} kcal",
                            style = MaterialTheme.typography.bodySmall.tabular,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FoodLabMiniMacroPill(text = "P ${summary.perServingProStr}g", accentColor = FoodLabPalette.ProteinGreen)
                            FoodLabMiniMacroPill(text = "C ${summary.perServingCarbsStr}g", accentColor = FoodLabPalette.CarbsAmber)
                            FoodLabMiniMacroPill(text = "F ${summary.perServingFatStr}g", accentColor = FoodLabPalette.FatCyan)
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Totale ricetta: ${formatItalianInt(totalCals)} kcal",
                            style = MaterialTheme.typography.bodySmall.tabular,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FoodLabMiniMacroPill(text = "P ${summary.totalProStr}g", accentColor = FoodLabPalette.ProteinGreen)
                            FoodLabMiniMacroPill(text = "C ${summary.totalCarbsStr}g", accentColor = FoodLabPalette.CarbsAmber)
                            FoodLabMiniMacroPill(text = "F ${summary.totalFatStr}g", accentColor = FoodLabPalette.FatCyan)
                        }
                    }

                    Spacer(modifier = Modifier.height(AppSpacing.Micro))
                    Text(
                        text = "Ingredienti",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    recipeWithItems.items.forEachIndexed { idx, item ->
                        val itemCals = summary.ingredientCalories[idx]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "• ${item.foodName} (${item.quantityGrams}g)",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodySmall.tabular,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(AppSpacing.Tight))
                            Text(
                                text = "$itemCals kcal",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold).tabular,
                                color = resolvedCalorieColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(AppSpacing.Tight))
                    Text(
                        text = "REGISTRA 1 PORZIONE IN 1-TAP",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp),
                        color = if (isMidnight) FoodLabPalette.TextMuted else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                    ) {
                        QUICK_LOG_MEALS.chunked(2).forEach { mealRow ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                            ) {
                                mealRow.forEach { meal ->
                                    if (isMidnight) {
                                        val chipShape = RoundedCornerShape(999.dp)
                                        val chipBorder = tintedBorderStroke(FoodLabPalette.Blue, 0.28f)
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .defaultMinSize(minHeight = 48.dp)
                                                .clip(chipShape)
                                                .background(tintedSurfaceColor(FoodLabPalette.Blue, FoodLabPalette.CardLow, 0.14f))
                                                .border(chipBorder.width, chipBorder.brush, chipShape)
                                                .applePressEffect(pressedScale = 0.96f) { onLogToMeal(meal) }
                                                .padding(horizontal = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = null,
                                                    tint = FoodLabPalette.Blue,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = MealTypes.displayName(meal),
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = FoodLabPalette.Blue,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    } else {
                                        AssistChip(
                                            onClick = { onLogToMeal(meal) },
                                            label = {
                                                Text(
                                                    MealTypes.displayName(meal),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .defaultMinSize(minHeight = 48.dp)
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

@Composable
private fun MacroPill(label: String, color: Color) {
    val isLightSkin = MaterialTheme.isNeoBrutalist || MaterialTheme.isBentoCraft
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = if (isLightSkin) 0.18f else 0.15f))
            .padding(horizontal = AppSpacing.Tight, vertical = AppSpacing.Micro)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold).tabular,
            color = if (isLightSkin) MaterialTheme.colorScheme.onSurface else color
        )
    }
}
