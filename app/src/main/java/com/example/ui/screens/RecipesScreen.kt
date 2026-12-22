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
import androidx.compose.foundation.background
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
import com.example.ui.theme.foodLabCardBorder
import com.example.ui.theme.foodLabCardShape
import com.example.ui.theme.isBentoCraft
import com.example.ui.theme.isNeoBrutalist
import com.example.ui.theme.isNothingOs
import com.example.ui.theme.macroColors
import com.example.ui.theme.neoHardShadow
import com.example.ui.theme.tabular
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
                        contentPadding = PaddingValues(top = AppSpacing.Default, bottom = 112.dp)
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
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    tonalElevation = 2.dp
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
                            IconButton(
                                onClick = onNavigateBack,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .applePressEffect(pressedScale = 0.97f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Chiudi",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Column {
                                Text(
                                    text = "Le Mie Ricette",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Piatti composti e ricette personalizzate",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(AppSpacing.Micro))
                            Text(
                                text = "Nuova Ricetta",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimary,
                                maxLines = 1,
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
                        val emptyShape = foodLabCardShape()
                        val emptyBorder = foodLabCardBorder()
                        val emptyBg = when {
                            isNeo -> NeoBrutalSurface
                            isBento -> BentoSurface
                            else -> MaterialTheme.colorScheme.surfaceContainer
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
                                    shape = RoundedCornerShape(16.dp),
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
                        contentPadding = PaddingValues(top = AppSpacing.Default, bottom = 112.dp)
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
                .animateContentSize(animationSpec = tween(durationMillis = 200, easing = AppleSprings.EaseOut)),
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
                                label = "+ ${meal.take(4)}",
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

    val cardShape = foodLabCardShape()
    val cardBorder = foodLabCardBorder()
    val cardBg = when {
        isNeo -> NeoBrutalSurface
        isBento -> BentoSurface
        else -> MaterialTheme.colorScheme.surfaceContainer
    }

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
                .padding(AppSpacing.Default)
                .animateContentSize(animationSpec = tween(durationMillis = 200, easing = AppleSprings.EaseOut)),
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
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${recipeWithItems.items.size} ingredienti • $servings ${if (servings == 1) "porzione" else "porzioni"}",
                        style = MaterialTheme.typography.labelSmall.tabular,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$perServingCals kcal",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold).tabular,
                        color = calorieColor
                    )
                    Text(
                        text = "per porzione",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Elimina",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            // Macro summary pills row per portion
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
            ) {
                MacroPill(label = "C: ${summary.perServingCarbsStr}g/porz", color = MaterialTheme.macroColors.carbs)
                MacroPill(label = "P: ${summary.perServingProStr}g/porz", color = MaterialTheme.macroColors.protein)
                MacroPill(label = "F: ${summary.perServingFatStr}g/porz", color = MaterialTheme.macroColors.fat)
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
                        text = "RIEPILOGO NUTRIZIONALE",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "• Per porzione (1 di $servings): $perServingCals kcal | C: ${summary.perServingCarbsStr}g | P: ${summary.perServingProStr}g | F: ${summary.perServingFatStr}g",
                        style = MaterialTheme.typography.bodySmall.tabular,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "• Totale ricetta: $totalCals kcal | C: ${summary.totalCarbsStr}g | P: ${summary.totalProStr}g | F: ${summary.totalFatStr}g",
                        style = MaterialTheme.typography.bodySmall.tabular,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(AppSpacing.Micro))
                    Text(
                        text = "INGREDIENTI",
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
                                color = calorieColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(AppSpacing.Tight))
                    Text(
                        text = "REGISTRA 1 PORZIONE IN 1-TAP",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                    ) {
                        QUICK_LOG_MEALS.forEach { meal ->
                            AssistChip(
                                onClick = { onLogToMeal(meal) },
                                label = { Text(meal, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(12.dp)
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            )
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
