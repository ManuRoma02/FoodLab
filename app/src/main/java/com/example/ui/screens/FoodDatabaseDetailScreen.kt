package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FoodItem
import com.example.ui.FoodSearchViewModel
import com.example.ui.foundation.safeBottomInsetPadding
import com.example.ui.theme.AppSpacing
import com.example.ui.theme.AppleCornerRadiusCard
import com.example.ui.theme.BentoCraftCornerRadiusCard
import com.example.ui.theme.FoodLabBackButton
import com.example.ui.theme.FoodLabMacroCapsule
import com.example.ui.theme.FoodLabPalette
import com.example.ui.theme.NeoBrutalCornerRadiusCard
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
import com.example.ui.theme.NothingSuccess
import com.example.ui.theme.NothingSurfaceCard
import com.example.ui.theme.NothingSurfaceRaised
import com.example.ui.theme.NothingTextDisplay
import com.example.ui.theme.NothingTextSecondary
import com.example.ui.theme.NothingTypeScale
import com.example.ui.theme.concentricCornerRadius
import com.example.ui.theme.formatItalianInt
import com.example.ui.theme.isBentoCraft
import com.example.ui.theme.isNeoBrutalist
import com.example.ui.theme.isNothingOs
import com.example.ui.theme.macroColors
import com.example.ui.theme.tabular
import com.example.ui.theme.tintedSurfaceColor
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val QuickPortionGrams = listOf(50, 100, 150)

@Composable
fun FoodDetailCardContent(
    food: FoodItem,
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
                .padding(AppSpacing.Default),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
        ) {
            NothingSurfaceCard(showDotGrid = true) {
                NothingSectionHeader(
                    title = food.brand.ifEmpty { "Alimento personalizzato" },
                    trailingText = "100G"
                )
                Spacer(modifier = Modifier.height(AppSpacing.Tight))
                Text(
                    text = food.name,
                    style = NothingTypeScale.Heading.copy(lineBreak = LineBreak.Heading),
                    color = NothingTextDisplay,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )
                Spacer(modifier = Modifier.height(AppSpacing.Tight))
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    Text(
                        text = "${food.caloriesPer100g}",
                        style = NothingTypeScale.DisplayLg.tabular,
                        color = if (food.caloriesPer100g > 550) NothingRed else NothingTextDisplay
                    )
                    Text(
                        text = "KCAL / 100G",
                        style = NothingTypeScale.Label,
                        color = NothingTextSecondary,
                        modifier = Modifier.padding(top = AppSpacing.Tight)
                    )
                }
                Spacer(modifier = Modifier.height(AppSpacing.Medium))
                NothingSectionHeader(title = "Macronutrienti · 100g")
                Spacer(modifier = Modifier.height(AppSpacing.Tight))

                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("CARBOIDRATI", style = NothingTypeScale.Label, color = NothingTextSecondary)
                            Text("$carbsStr G", style = NothingTypeScale.Label.tabular, color = macroPalette.carbs)
                        }
                        NothingSegmentedProgressBar(
                            progress = (food.carbsPer100g / totalMacroGrams).coerceIn(0f, 1f),
                            segments = 18,
                            segmentHeight = 6.dp,
                            activeColor = macroPalette.carbs,
                            emptyColor = NothingBorder
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("PROTEINE", style = NothingTypeScale.Label, color = NothingTextSecondary)
                            Text("$proStr G", style = NothingTypeScale.Label.tabular, color = NothingSuccess)
                        }
                        NothingSegmentedProgressBar(
                            progress = (food.proteinPer100g / totalMacroGrams).coerceIn(0f, 1f),
                            segments = 18,
                            segmentHeight = 6.dp,
                            activeColor = NothingSuccess,
                            emptyColor = NothingBorder
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("GRASSI", style = NothingTypeScale.Label, color = NothingTextSecondary)
                            Text("$fatStr G", style = NothingTypeScale.Label.tabular, color = macroPalette.fat)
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
                Spacer(modifier = Modifier.height(AppSpacing.Tight))
                NothingStatRow(label = "Energia", value = "${food.caloriesPer100g}", unit = "KCAL", valueColor = NothingTextDisplay)
                NothingStatRow(label = "Carboidrati", value = carbsStr, unit = "G")
                NothingStatRow(label = "Proteine", value = proStr, unit = "G", valueColor = NothingSuccess)
                NothingStatRow(label = "Grassi", value = fatStr, unit = "G", showDivider = false)
            }

            NothingSurfaceCard {
                NothingSectionHeader(title = "Porzioni rapide")
                Spacer(modifier = Modifier.height(AppSpacing.Tight))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
                    QuickPortionGrams.forEach { grams ->
                        val ratio = grams / 100f
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(NothingCornerRadiusCompact))
                                .background(NothingSurfaceRaised)
                                .border(1.dp, NothingBorderVisible, RoundedCornerShape(NothingCornerRadiusCompact))
                                .padding(vertical = AppSpacing.Default, horizontal = AppSpacing.Tight),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
                        ) {
                            Text(
                                text = "${grams}G",
                                style = NothingTypeScale.Label.tabular,
                                color = NothingTextSecondary
                            )
                            Text(
                                text = "${(food.caloriesPer100g * ratio).toInt()}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = NothingMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ).tabular,
                                color = NothingTextDisplay
                            )
                            Text(
                                text = "KCAL",
                                style = NothingTypeScale.Label,
                                color = NothingTextSecondary
                            )
                        }
                    }
                }
            }
        }
        return
    }

    val macroKcal = remember(food.proteinPer100g, food.carbsPer100g, food.fatPer100g) {
        food.proteinPer100g * 4f + food.carbsPer100g * 4f + food.fatPer100g * 9f
    }
    val proteinRatio = if (macroKcal > 0f) (food.proteinPer100g * 4f / macroKcal).coerceIn(0f, 1f) else 0f
    val carbsRatio = if (macroKcal > 0f) (food.carbsPer100g * 4f / macroKcal).coerceIn(0f, 1f) else 0f
    val fatRatio = if (macroKcal > 0f) (food.fatPer100g * 9f / macroKcal).coerceIn(0f, 1f) else 0f
    val heroShape = RoundedCornerShape(24.dp)
    val cardShape = RoundedCornerShape(22.dp)
    val heroBgTop = remember { tintedSurfaceColor(FoodLabPalette.Emerald, FoodLabPalette.CardDark, 0.08f) }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
    ) {
        // Hero Calorie Card (Midnight OLED 1C-1)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(heroShape)
                .background(Brush.verticalGradient(listOf(heroBgTop, FoodLabPalette.CardDark)))
                .border(1.dp, Color.White.copy(alpha = 0.10f), heroShape)
                .padding(AppSpacing.Default),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(FoodLabPalette.CardElevated)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = food.brand.ifEmpty { "Alimento personalizzato" },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = FoodLabPalette.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                food.name,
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = formatItalianInt(food.caloriesPer100g),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontSize = 36.sp,
                            lineHeight = 40.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-1.0).sp
                        ).tabular,
                        color = Color.White
                    )
                    Text(
                        text = "KCAL / 100G",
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
                valueText = "${proStr}g",
                targetText = "${(proteinRatio * 100f).roundToInt()}% kcal",
                progress = proteinRatio,
                accentColor = FoodLabPalette.ProteinGreen,
                modifier = Modifier.weight(1f)
            )
            FoodLabMacroCapsule(
                label = "Carboidrati",
                valueText = "${carbsStr}g",
                targetText = "${(carbsRatio * 100f).roundToInt()}% kcal",
                progress = carbsRatio,
                accentColor = FoodLabPalette.CarbsAmber,
                modifier = Modifier.weight(1f)
            )
            FoodLabMacroCapsule(
                label = "Grassi",
                valueText = "${fatStr}g",
                targetText = "${(fatRatio * 100f).roundToInt()}% kcal",
                progress = fatRatio,
                accentColor = FoodLabPalette.FatCyan,
                modifier = Modifier.weight(1f)
            )
        }

        // Quick Portions Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(FoodLabPalette.CardDark)
                .border(1.dp, Color.White.copy(alpha = 0.08f), cardShape)
                .padding(AppSpacing.Default),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
        ) {
            Text(
                "PORZIONI RAPIDE",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                ),
                color = FoodLabPalette.TextMuted
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
                QuickPortionGrams.forEach { grams ->
                    val ratio = grams / 100f
                    val chipShape = RoundedCornerShape(14.dp)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(chipShape)
                            .background(FoodLabPalette.CardLow)
                            .border(1.dp, Color.White.copy(alpha = 0.05f), chipShape)
                            .padding(vertical = 10.dp, horizontal = AppSpacing.Tight),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            "${grams}g",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold).tabular,
                            color = Color.White
                        )
                        Text(
                            "${formatItalianInt((food.caloriesPer100g * ratio).toInt())} kcal",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium).tabular,
                            color = FoodLabPalette.TextMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FoodDatabaseDetailScreen(
    viewModel: FoodSearchViewModel,
    foodId: Int,
    onNavigateBack: () -> Unit,
    onLogFood: ((Int) -> Unit)? = null
) {
    val foodState by produceState<Pair<FoodItem?, Boolean>>(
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
        val showDelayedSkeleton by produceState(initialValue = false, isLoading) {
            kotlinx.coroutines.delay(200)
            value = true
        }
        if (!showDelayedSkeleton) {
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
                    NothingLoadingIndicator(label = "LOADING FOOD DATA...")
                }
            }
        } else {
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
                            text = "Dettagli alimento",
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
                        .padding(AppSpacing.Default),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
                ) {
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
                                .fillMaxWidth(0.65f)
                                .height(26.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(FoodLabPalette.CardElevated)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.4f)
                                .height(16.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(FoodLabPalette.CardElevated)
                        )
                    }
                }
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
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                    ) {
                        repeat(3) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(20.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(FoodLabPalette.CardElevated)
                            )
                        }
                    }
                }
                }
            }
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
                        text = "Dettagli alimento",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.3).sp
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Alimento non trovato",
                        style = MaterialTheme.typography.labelMedium,
                        color = FoodLabPalette.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(AppSpacing.Medium),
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
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                NothingScreenTopBar(
                    title = "Dettagli alimento",
                    subtitle = "Valori nutrizionali · 100g",
                    onBackClick = onNavigateBack
                )
                FoodDetailCardContent(
                    food = currentFood,
                    modifier = if (onLogFood == null) Modifier.weight(1f).navigationBarsPadding() else Modifier.weight(1f)
                )

                if (onLogFood != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(NothingBlack)
                            .safeBottomInsetPadding(extra = AppSpacing.Tight, includeIme = true)
                    ) {
                        NothingDivider()
                        Box(modifier = Modifier.padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight)) {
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

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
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
                        text = "Dettagli alimento",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.3).sp
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Valori nutrizionali · 100g",
                        style = MaterialTheme.typography.labelMedium,
                        color = FoodLabPalette.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            FoodDetailCardContent(
                food = currentFood,
                modifier = if (onLogFood == null) Modifier.weight(1f).navigationBarsPadding() else Modifier.weight(1f)
            )

            if (onLogFood != null) {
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
                        Button(
                            onClick = { onLogFood(currentFood.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp)
                                .applePressEffect(pressedScale = 0.97f),
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FoodLabPalette.Emerald,
                                contentColor = Color.Black
                            )
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(AppSpacing.Tight))
                            Text("Registra nel diario", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }
    }
}


