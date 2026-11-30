package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.RecipesViewModel
import com.example.ui.SessionManager
import com.example.util.LocalSoundManager
import com.example.util.MealTypes
import com.example.ui.theme.macroColors
import com.example.ui.theme.isNeoBrutalist
import com.example.ui.theme.isNothingOs
import com.example.ui.theme.neoHardShadow
import com.example.ui.theme.NothingBlack
import com.example.ui.theme.NothingBorderVisible
import com.example.ui.theme.NothingDivider
import com.example.ui.theme.NothingEmptyState
import com.example.ui.theme.NothingMonoFontFamily
import com.example.ui.theme.NothingPillButton
import com.example.ui.theme.NothingRed
import com.example.ui.theme.NothingScreenTopBar
import com.example.ui.theme.NothingSectionHeader
import com.example.ui.theme.NothingStatRow
import com.example.ui.theme.NothingSuccess
import com.example.ui.theme.NothingSurfaceCard
import com.example.ui.theme.NothingTechnicalChip
import com.example.ui.theme.NothingTextDisplay
import com.example.ui.theme.NothingTextPrimary
import com.example.ui.theme.NothingTextSecondary
import com.example.ui.theme.NothingTypeScale
import kotlinx.coroutines.launch
import java.util.Date
import java.util.Locale

// Retro Dark Palette Tokens
private val CalorieBlue = Color(0xFF38BDF8)
private val CarbYellow = Color(0xFFFACC15)
private val FatGrey = Color(0xFFCBD5E1)
private val ProteinGreen = Color(0xFF22C55E)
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

    val templatesWithItems by viewModel.allTemplates.collectAsStateWithLifecycle(initialValue = emptyList())

    val isNothing = MaterialTheme.isNothingOs

    if (isNothing) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(NothingBlack)
        ) {
            NothingScreenTopBar(
                title = "Le Mie Ricette",
                subtitle = "Piatti composti // Personalizzati",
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
                        minHeight = 36.dp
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
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 110.dp)
                ) {
                    items(
                        items = templatesWithItems,
                        key = { it.template.id },
                        contentType = { "recipe_template" }
                    ) { recipeWithItems ->
                        val onDelete = remember(recipeWithItems.template.id) {
                            {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                soundManager.playSound("click")
                                viewModel.deleteRecipe(recipeWithItems.template.id)
                            }
                        }
                        val onLogToMeal = remember(recipeWithItems, today) {
                            { mealType: String ->
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                soundManager.playSound("coin")
                                viewModel.logRecipeMeal(recipeWithItems, mealType, today)
                                onNavigateBack()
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
        return
    }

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
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f, fill = false).padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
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
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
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
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                val isNeo = MaterialTheme.isNeoBrutalist
                val emptyShape = if (isNeo) RoundedCornerShape(12.dp) else RoundedCornerShape(22.dp)
                val emptyBorder = if (isNeo) androidx.compose.foundation.BorderStroke(2.dp, Color.Black) else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                val emptyBg = if (isNeo) Color.White else MaterialTheme.colorScheme.surfaceContainer

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (isNeo) Modifier.neoHardShadow(offset = 4.dp, color = Color.Black, cornerRadius = 12.dp)
                            else Modifier
                        ),
                    shape = emptyShape,
                    colors = CardDefaults.cardColors(containerColor = emptyBg),
                    border = emptyBorder
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                soundManager.playSound("click")
                                onNavigateToCreateRecipe()
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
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
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 110.dp)
            ) {
                items(
                    items = templatesWithItems,
                    key = { it.template.id },
                    contentType = { "recipe_template" }
                ) { recipeWithItems ->
                    val onDelete = remember(recipeWithItems.template.id) {
                        {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            soundManager.playSound("click")
                            viewModel.deleteRecipe(recipeWithItems.template.id)
                        }
                    }
                    val onLogToMeal = remember(recipeWithItems, today) {
                        { mealType: String ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            soundManager.playSound("coin")
                            viewModel.logRecipeMeal(recipeWithItems, mealType, today)
                            onNavigateBack()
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
    val isNothing = MaterialTheme.isNothingOs

    if (isNothing) {
        NothingSurfaceCard(onClick = { expanded = !expanded }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recipeWithItems.template.name,
                        style = NothingTypeScale.Subheading,
                        color = NothingTextDisplay
                    )
                    Text(
                        text = "${recipeWithItems.items.size} INGREDIENTI • $servings ${if (servings == 1) "PORZIONE" else "PORZIONI"}",
                        style = NothingTypeScale.Label.copy(fontSize = 10.sp),
                        color = NothingTextSecondary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$perServingCals",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = NothingMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = NothingTextDisplay
                    )
                    Text(
                        text = "KCAL / PORZ",
                        style = NothingTypeScale.Label.copy(fontSize = 9.sp),
                        color = NothingTextSecondary
                    )
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Elimina",
                        tint = NothingRed
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                NothingTechnicalChip(label = "C", value = "${summary.perServingCarbsStr}G")
                NothingTechnicalChip(label = "P", value = "${summary.perServingProStr}G")
                NothingTechnicalChip(label = "F", value = "${summary.perServingFatStr}G")
            }

            if (expanded) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Spacer(modifier = Modifier.height(8.dp))
                    NothingDivider()
                    Spacer(modifier = Modifier.height(4.dp))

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

                    Spacer(modifier = Modifier.height(6.dp))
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

                    Spacer(modifier = Modifier.height(8.dp))
                    NothingSectionHeader(title = "Registra 1 porzione")
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QUICK_LOG_MEALS.forEach { meal ->
                            NothingTechnicalChip(
                                label = "+ ${meal.take(4)}",
                                isActive = false,
                                onClick = { onLogToMeal(meal) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
        return
    }

    val cardShape = if (isNeo) RoundedCornerShape(12.dp) else RoundedCornerShape(22.dp)
    val cardBorder = if (isNeo) androidx.compose.foundation.BorderStroke(2.dp, Color.Black) else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    val cardBg = if (isNeo) Color.White else MaterialTheme.colorScheme.surfaceContainer

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isNeo) Modifier.neoHardShadow(offset = 4.dp, color = Color.Black, cornerRadius = 12.dp)
                else Modifier
            )
            .clickable { expanded = !expanded },
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = cardBorder
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${recipeWithItems.items.size} ingredienti • $servings ${if (servings == 1) "porzione" else "porzioni"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$perServingCals kcal",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CalorieBlue
                    )
                    Text(
                        text = "per porzione",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = onDelete) {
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
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MacroPill(label = "C: ${summary.perServingCarbsStr}g/porz", color = MaterialTheme.macroColors.carbs)
                MacroPill(label = "P: ${summary.perServingProStr}g/porz", color = MaterialTheme.macroColors.protein)
                MacroPill(label = "F: ${summary.perServingFatStr}g/porz", color = MaterialTheme.macroColors.fat)
            }

            // Expanded ingredients details & total comparison
            if (expanded) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Text(
                        text = "RIEPILOGO NUTRIZIONALE",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "• Per porzione (1 di $servings): $perServingCals kcal | C: ${summary.perServingCarbsStr}g | P: ${summary.perServingProStr}g | F: ${summary.perServingFatStr}g",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "• Totale ricetta: $totalCals kcal | C: ${summary.totalCarbsStr}g | P: ${summary.totalProStr}g | F: ${summary.totalFatStr}g",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))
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
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "$itemCals kcal",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = CalorieBlue
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "REGISTRA 1 PORZIONE IN 1-TAP",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                                shape = RoundedCornerShape(12.dp)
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
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.15f))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = color
        )
    }
}
