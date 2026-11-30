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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.ui.theme.NothingBlack
import com.example.ui.theme.NothingBorder
import com.example.ui.theme.NothingBorderVisible
import com.example.ui.theme.NothingCornerRadiusCompact
import com.example.ui.theme.NothingDivider
import com.example.ui.theme.NothingEmptyState
import com.example.ui.theme.NothingLoadingIndicator
import com.example.ui.theme.NothingMonoFontFamily
import com.example.ui.theme.NothingPillButton
import com.example.ui.theme.NothingRed
import com.example.ui.theme.NothingScreenTopBar
import com.example.ui.theme.NothingSectionHeader
import com.example.ui.theme.NothingSegmentedProgressBar
import com.example.ui.theme.NothingStatRow
import com.example.ui.theme.NothingSurfaceCard
import com.example.ui.theme.NothingSurfaceRaised
import com.example.ui.theme.NothingSuccess
import com.example.ui.theme.NothingTextDisplay
import com.example.ui.theme.NothingTextPrimary
import com.example.ui.theme.NothingTextSecondary
import com.example.ui.theme.NothingTypeScale
import com.example.ui.theme.isNothingOs
import com.example.ui.theme.macroColors

private val QuickPortionGrams = listOf(50, 100, 150)


@Composable
fun FoodDetailCardContent(
    food: com.example.data.FoodItem,
    modifier: Modifier = Modifier
) {
    val carbsStr = remember(food.carbsPer100g) { String.format(Locale.US, "%.1f", food.carbsPer100g) }
    val proStr = remember(food.proteinPer100g) { String.format(Locale.US, "%.1f", food.proteinPer100g) }
    val fatStr = remember(food.fatPer100g) { String.format(Locale.US, "%.1f", food.fatPer100g) }
    val totalMacroGrams = remember(food.carbsPer100g, food.proteinPer100g, food.fatPer100g) {
        (food.carbsPer100g + food.proteinPer100g + food.fatPer100g).coerceAtLeast(1f)
    }

    if (MaterialTheme.isNothingOs) {
        val macroPalette = MaterialTheme.macroColors
        Column(
            modifier = modifier
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            NothingSurfaceCard(showDotGrid = true) {
                NothingSectionHeader(
                    title = food.brand.ifEmpty { "Alimento personalizzato" },
                    trailingText = "100G"
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = food.name,
                    style = NothingTypeScale.Heading,
                    color = NothingTextDisplay
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${food.caloriesPer100g}",
                        style = NothingTypeScale.DisplayLg,
                        color = if (food.caloriesPer100g > 550) NothingRed else NothingTextDisplay
                    )
                    Text(
                        text = "KCAL / 100G",
                        style = NothingTypeScale.Label,
                        color = NothingTextSecondary,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                NothingDivider()
                Spacer(modifier = Modifier.height(12.dp))
                NothingSectionHeader(title = "Macronutrienti // 100g")
                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("CARBOIDRATI", style = NothingTypeScale.Label, color = NothingTextSecondary)
                            Text("$carbsStr G", style = NothingTypeScale.Label, color = macroPalette.carbs)
                        }
                        NothingSegmentedProgressBar(
                            progress = (food.carbsPer100g / totalMacroGrams).coerceIn(0f, 1f),
                            segments = 18,
                            segmentHeight = 6.dp,
                            activeColor = macroPalette.carbs,
                            emptyColor = NothingBorder
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("PROTEINE", style = NothingTypeScale.Label, color = NothingTextSecondary)
                            Text("$proStr G", style = NothingTypeScale.Label, color = NothingSuccess)
                        }
                        NothingSegmentedProgressBar(
                            progress = (food.proteinPer100g / totalMacroGrams).coerceIn(0f, 1f),
                            segments = 18,
                            segmentHeight = 6.dp,
                            activeColor = NothingSuccess,
                            emptyColor = NothingBorder
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("GRASSI", style = NothingTypeScale.Label, color = NothingTextSecondary)
                            Text("$fatStr G", style = NothingTypeScale.Label, color = macroPalette.fat)
                        }
                        NothingSegmentedProgressBar(
                            progress = (food.fatPer100g / totalMacroGrams).coerceIn(0f, 1f),
                            segments = 18,
                            segmentHeight = 6.dp,
                            activeColor = macroPalette.fat,
                            emptyColor = NothingBorder
                        )
                    }
                }
            }

            NothingSurfaceCard {
                NothingSectionHeader(title = "Valori nutrizionali", trailingText = "PER 100G")
                Spacer(modifier = Modifier.height(6.dp))
                NothingStatRow(label = "Energia", value = "${food.caloriesPer100g}", unit = "KCAL", valueColor = NothingTextDisplay)
                NothingStatRow(label = "Carboidrati", value = carbsStr, unit = "G")
                NothingStatRow(label = "Proteine", value = proStr, unit = "G", valueColor = NothingSuccess)
                NothingStatRow(label = "Grassi", value = fatStr, unit = "G", showDivider = false)
            }

            NothingSurfaceCard {
                NothingSectionHeader(title = "Porzioni rapide")
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickPortionGrams.forEach { grams ->
                        val ratio = grams / 100f
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(NothingCornerRadiusCompact))
                                .background(NothingSurfaceRaised)
                                .border(1.dp, NothingBorderVisible, RoundedCornerShape(NothingCornerRadiusCompact))
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${grams}G",
                                style = NothingTypeScale.Label,
                                color = NothingTextSecondary
                            )
                            Text(
                                text = "${(food.caloriesPer100g * ratio).toInt()}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = NothingMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = NothingTextDisplay
                            )
                            Text(
                                text = "KCAL",
                                style = NothingTypeScale.Label.copy(fontSize = 9.sp),
                                color = NothingTextSecondary
                            )
                        }
                    }
                }
            }
        }
        return
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        FoodLabSectionCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        food.name,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        food.brand.ifEmpty { "Alimento personalizzato" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "${food.caloriesPer100g}",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            "KCAL / 100G",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.2.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            MacroPreviewCard(
                calories = food.caloriesPer100g,
                protein = food.proteinPer100g,
                carbs = food.carbsPer100g,
                fat = food.fatPer100g,
                accent = calorieOverTargetColor(food.caloriesPer100g - 450, MaterialTheme.colorScheme.primary),
                subtitle = "Valori nutrizionali per 100g"
            )
        }

        FoodLabSectionCard {
            Text(
                "PORZIONI RAPIDE",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp),
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickPortionGrams.forEach { grams ->
                    val ratio = grams / 100f
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("${grams}g", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                        Text("${(food.caloriesPer100g * ratio).toInt()} kcal", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
fun FoodDatabaseDetailScreen(
    viewModel: com.example.ui.FoodSearchViewModel,
    foodId: Int,
    onNavigateBack: () -> Unit,
    onLogFood: ((Int) -> Unit)? = null
) {
    val foodState by androidx.compose.runtime.produceState<Pair<com.example.data.FoodItem?, Boolean>>(
        initialValue = null to true,
        foodId
    ) {
        value = withContext(Dispatchers.IO) {
            viewModel.getFoodById(foodId) to false
        }
    }

    val (currentFood, isLoading) = foodState
    val isNothing = MaterialTheme.isNothingOs

    if (isLoading) {
        if (isNothing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(NothingBlack)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                NothingLoadingIndicator(label = "LOADING FOOD DATA...")
            }
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { androidx.compose.material3.CircularProgressIndicator() }
        }
        return
    }

    if (currentFood == null) {
        if (isNothing) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(NothingBlack)
            ) {
                NothingScreenTopBar(
                    title = "Dettagli alimento",
                    subtitle = "Non trovato",
                    onBackClick = onNavigateBack
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    NothingEmptyState(
                        title = "Alimento non trovato",
                        description = "L'elemento richiesto non è disponibile nel database.",
                        actionText = "Torna indietro",
                        onAction = onNavigateBack
                    )
                }
            }
            return
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            FoodLabScreenHeader(
                title = "Dettagli alimento",
                subtitle = "Alimento non trovato",
                onBack = onNavigateBack,
                modifier = Modifier.padding(16.dp)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Alimento non trovato",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    if (isNothing) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NothingBlack)
                .imePadding()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                NothingScreenTopBar(
                    title = "Dettagli alimento",
                    subtitle = "Valori nutrizionali // 100g",
                    onBackClick = onNavigateBack
                )
                FoodDetailCardContent(food = currentFood, modifier = Modifier.weight(1f))

                if (onLogFood != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(NothingBlack)
                            .navigationBarsPadding()
                    ) {
                        NothingDivider()
                        Box(modifier = Modifier.padding(16.dp)) {
                            NothingPillButton(
                                text = "Registra nel diario",
                                onClick = { onLogFood(currentFood.id) },
                                isPrimary = true,
                                minHeight = 48.dp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).imePadding()) {
        Column(modifier = Modifier.fillMaxSize()) {
            FoodLabScreenHeader(
                title = "Dettagli alimento",
                subtitle = "Valori nutrizionali per porzione",
                onBack = onNavigateBack,
                modifier = Modifier.padding(16.dp)
            )
            FoodDetailCardContent(food = currentFood, modifier = Modifier.weight(1f))
            
            if (onLogFood != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    tonalElevation = 8.dp
                ) {
                    Button(
                        onClick = { onLogFood(currentFood.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("REGISTRA NEL DIARIO", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    }
}


