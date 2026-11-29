package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GeminiFoodScanResult
import com.example.ui.GeminiScanUiState
import com.example.ui.foundation.rememberAppleHaptics
import com.example.ui.theme.AppleBlue
import com.example.ui.theme.AppleGreen
import com.example.ui.theme.AppleOrange
import com.example.ui.theme.NothingBlack
import com.example.ui.theme.NothingBorder
import com.example.ui.theme.NothingBorderVisible
import com.example.ui.theme.NothingBottomSheetHeader
import com.example.ui.theme.NothingCornerRadiusCard
import com.example.ui.theme.NothingCornerRadiusCompact
import com.example.ui.theme.NothingCornerRadiusModal
import com.example.ui.theme.NothingDisplayFontFamily
import com.example.ui.theme.NothingLoadingIndicator
import com.example.ui.theme.NothingMonoFontFamily
import com.example.ui.theme.NothingPillButton
import com.example.ui.theme.NothingRed
import com.example.ui.theme.NothingRedSubtle
import com.example.ui.theme.NothingStatRow
import com.example.ui.theme.NothingSuccess
import com.example.ui.theme.NothingSurface
import com.example.ui.theme.NothingSurfaceRaised
import com.example.ui.theme.NothingTextDisplay
import com.example.ui.theme.NothingTextPrimary
import com.example.ui.theme.NothingTextSecondary
import com.example.ui.theme.isNothingOs
import com.example.ui.theme.macroColors
import com.example.util.MealTypes

/**
 * Modal bottom sheet for photo food scanning.
 * Displays analyzing, success, and error states with portion adjustment and meal logging.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeminiFoodScanSheet(
    uiState: GeminiScanUiState,
    currentMealType: String,
    currentDate: String,
    onAdjustGrams: (Int) -> Unit,
    onConfirmMeal: (GeminiFoodScanResult, Int, String, String) -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState is GeminiScanUiState.Idle) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isNothing = MaterialTheme.isNothingOs

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (isNothing) NothingSurface else MaterialTheme.colorScheme.surfaceContainerHigh,
        scrimColor = if (isNothing) Color(0xCC000000) else BottomSheetDefaults.ScrimColor,
        dragHandle = {
            if (isNothing) {
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp, bottom = 4.dp)
                        .width(36.dp)
                        .height(2.dp)
                        .background(NothingBorderVisible)
                )
            } else {
                BottomSheetDefaults.DragHandle(
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                )
            }
        },
        shape = RoundedCornerShape(topStart = if (isNothing) NothingCornerRadiusModal else 28.dp, topEnd = if (isNothing) NothingCornerRadiusModal else 28.dp),
        modifier = modifier
    ) {
        GeminiFoodScanSheetContent(
            uiState = uiState,
            currentMealType = currentMealType,
            currentDate = currentDate,
            onAdjustGrams = onAdjustGrams,
            onConfirmMeal = onConfirmMeal,
            onRetry = onRetry,
            onDismiss = onDismiss,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        )
    }
}

@Composable
fun GeminiFoodScanSheetContent(
    uiState: GeminiScanUiState,
    currentMealType: String,
    currentDate: String,
    onAdjustGrams: (Int) -> Unit,
    onConfirmMeal: (GeminiFoodScanResult, Int, String, String) -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appleHaptics = rememberAppleHaptics()
    val isNothing = MaterialTheme.isNothingOs
    var selectedMealType by remember(currentMealType) {
        mutableStateOf(MealTypes.canonicalize(currentMealType))
    }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isNothing) {
            NothingBottomSheetHeader(
                title = "VISION // SCANNER",
                subtitle = "ANALISI NUTRIZIONALE AI",
                onClose = {
                    appleHaptics.tactileClick()
                    onDismiss()
                }
            )
        } else {
            // Top Row: Title + Close Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(AppleBlue, Color(0xFF8B5CF6), AppleGreen)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Scansione alimenti",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "Gemini Food Scanner",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = {
                        appleHaptics.tactileClick()
                        onDismiss()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Chiudi",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (uiState) {
            is GeminiScanUiState.Analyzing -> {
                AnalyzingView(progressHint = uiState.progressHint)
            }

            is GeminiScanUiState.Success -> {
                SuccessView(
                    state = uiState,
                    selectedMealType = selectedMealType,
                    onSelectMealType = {
                        appleHaptics.selectionTick()
                        selectedMealType = it
                    },
                    onAdjustGrams = { delta ->
                        appleHaptics.selectionTick()
                        val newGrams = (uiState.adjustedGrams + delta).coerceIn(1, 5_000)
                        onAdjustGrams(newGrams)
                    },
                    onConfirm = {
                        if (!uiState.isSaving) {
                            appleHaptics.tactileClick()
                            onConfirmMeal(
                                uiState.result,
                                uiState.adjustedGrams,
                                selectedMealType,
                                currentDate
                            )
                        }
                    }
                )
            }

            is GeminiScanUiState.Error -> {
                ErrorView(
                    message = uiState.message,
                    canRetry = uiState.canRetry,
                    onRetry = {
                        appleHaptics.tactileClick()
                        onRetry()
                    },
                    onDismiss = {
                        appleHaptics.tactileClick()
                        onDismiss()
                    }
                )
            }

            is GeminiScanUiState.Idle -> {
                // No-op
            }
        }
    }
}

@Composable
private fun AnalyzingView(progressHint: String) {
    if (MaterialTheme.isNothingOs) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            NothingLoadingIndicator(
                label = "SCANNING // ${progressHint.uppercase()}",
                segments = 16,
                modifier = Modifier.fillMaxWidth(0.85f)
            )
        }
        return
    }

    val infiniteTransition = rememberInfiniteTransition(label = "GeminiOrbPulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "OrbScale"
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "OrbGlow"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                },
            contentAlignment = Alignment.Center
        ) {
            // Glow backdrop
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                Color(0xFF6366F1).copy(alpha = glowAlpha),
                                AppleBlue.copy(alpha = glowAlpha * 0.5f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // Core Orb
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF818CF8),
                                Color(0xFF6366F1),
                                Color(0xFF06B6D4)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        Text(
            text = progressHint,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        LinearProgressIndicator(
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .height(4.dp)
                .clip(CircleShape),
            color = AppleBlue,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun SuccessView(
    state: GeminiScanUiState.Success,
    selectedMealType: String,
    onSelectMealType: (String) -> Unit,
    onAdjustGrams: (Int) -> Unit,
    onConfirm: () -> Unit
) {
    val result = state.effectiveResult
    val isNothing = MaterialTheme.isNothingOs

    if (isNothing) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(NothingCornerRadiusCard),
                color = NothingBlack,
                border = BorderStroke(1.dp, NothingBorderVisible)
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
                        Text(
                            text = result.foodName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = NothingTextDisplay,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.dp, NothingSuccess)
                        ) {
                            Text(
                                text = result.confidence.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = NothingMonoFontFamily),
                                color = NothingSuccess,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (!result.notes.isNullOrBlank()) {
                        Text(
                            text = result.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = NothingTextSecondary
                        )
                    }

                    if (result.detectedItems.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            result.detectedItems.forEach { ingredient ->
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = NothingSurfaceRaised,
                                    border = BorderStroke(1.dp, NothingBorderVisible)
                                ) {
                                    Text(
                                        text = ingredient.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = NothingMonoFontFamily),
                                        color = NothingTextPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(NothingCornerRadiusCard),
                color = NothingBlack,
                border = BorderStroke(1.dp, NothingBorderVisible)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "${result.calories}",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = NothingDisplayFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = NothingTextDisplay
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "KCAL",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = NothingMonoFontFamily),
                                color = NothingTextSecondary,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
                        Text(
                            text = "${state.adjustedGrams} G",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = NothingMonoFontFamily, fontWeight = FontWeight.Bold),
                            color = NothingTextDisplay
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    NothingStatRow(label = "PROTEINE", value = "%.1f".format(result.protein), unit = "G", valueColor = NothingSuccess)
                    NothingStatRow(label = "CARBOIDRATI", value = "%.1f".format(result.carbs), unit = "G", valueColor = NothingTextPrimary)
                    NothingStatRow(label = "GRASSI", value = "%.1f".format(result.fat), unit = "G", valueColor = NothingTextSecondary, showDivider = false)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(-50, -10, 10, 50).forEach { delta ->
                    val label = if (delta > 0) "+${delta}G" else "${delta}G"
                    Surface(
                        onClick = { onAdjustGrams(delta) },
                        shape = RoundedCornerShape(NothingCornerRadiusCompact),
                        color = NothingSurfaceRaised,
                        border = BorderStroke(1.dp, NothingBorderVisible),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = NothingMonoFontFamily, fontWeight = FontWeight.Bold),
                            color = NothingTextDisplay,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }

            val meals = listOf(
                MealTypes.BREAKFAST to "COLAZ.",
                MealTypes.LUNCH to "PRANZO",
                MealTypes.DINNER to "CENA",
                MealTypes.SNACK to "SNACK"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                meals.forEach { (type, label) ->
                    val isSelected = selectedMealType == type
                    Surface(
                        onClick = { onSelectMealType(type) },
                        shape = RoundedCornerShape(NothingCornerRadiusCompact),
                        color = if (isSelected) NothingTextDisplay else NothingSurfaceRaised,
                        border = BorderStroke(1.dp, if (isSelected) NothingTextDisplay else NothingBorderVisible),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = NothingMonoFontFamily, fontWeight = FontWeight.Bold),
                            color = if (isSelected) NothingBlack else NothingTextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }

            NothingPillButton(
                text = if (state.isSaving) "SALVATAGGIO..." else "AGGIUNGI AL PASTO",
                onClick = onConfirm,
                enabled = !state.isSaving,
                isPrimary = true,
                modifier = Modifier.fillMaxWidth(),
                minHeight = 50.dp
            )
        }
        return
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Dish Title & Confidence
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = result.foodName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    Surface(
                        shape = CircleShape,
                        color = AppleGreen.copy(alpha = 0.15f),
                        border = BorderStroke(0.5.dp, AppleGreen.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = result.confidence,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = AppleGreen,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                if (!result.notes.isNullOrBlank()) {
                    Text(
                        text = result.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (result.detectedItems.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        result.detectedItems.forEach { ingredient ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHighest
                            ) {
                                Text(
                                    text = ingredient,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Calories & Macro Badges
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "STIMA NUTRIZIONALE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "${result.calories}",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "kcal",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = "${state.adjustedGrams} g",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))

                // 3 Macro Badges
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MacroPill(
                        label = "Proteine",
                        grams = result.protein,
                        color = MaterialTheme.macroColors.protein,
                        modifier = Modifier.weight(1f)
                    )
                    MacroPill(
                        label = "Carboidrati",
                        grams = result.carbs,
                        color = MaterialTheme.macroColors.carbs,
                        modifier = Modifier.weight(1f)
                    )
                    MacroPill(
                        label = "Grassi",
                        grams = result.fat,
                        color = MaterialTheme.macroColors.fat,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Portion Adjuster Stepper
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "REGOLA PORZIONE",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PortionChip(label = "-50g", onClick = { onAdjustGrams(-50) }, modifier = Modifier.weight(1f))
                    PortionChip(label = "-10g", onClick = { onAdjustGrams(-10) }, modifier = Modifier.weight(1f))
                    PortionChip(label = "+10g", onClick = { onAdjustGrams(10) }, modifier = Modifier.weight(1f))
                    PortionChip(label = "+50g", onClick = { onAdjustGrams(50) }, modifier = Modifier.weight(1f))
                }
            }
        }

        // Meal Selector Row
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "DESTINAZIONE PASTO",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val meals = listOf(
                        MealTypes.BREAKFAST to "Colazione",
                        MealTypes.LUNCH to "Pranzo",
                        MealTypes.DINNER to "Cena",
                        MealTypes.SNACK to "Snack"
                    )

                    meals.forEach { (type, label) ->
                        val isSelected = selectedMealType == type
                        Surface(
                            onClick = { onSelectMealType(type) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Big Primary CTA Button
        Button(
            onClick = onConfirm,
            enabled = !state.isSaving,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            if (state.isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Salvataggio...",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Aggiungi al pasto",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun MacroPill(
    label: String,
    grams: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(0.5.dp, color.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = color
            )
            Text(
                text = "%.1fg".format(grams),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
private fun PortionChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 8.dp)
        )
    }
}

@Composable
private fun ErrorView(
    message: String,
    canRetry: Boolean,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    if (MaterialTheme.isNothingOs) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                color = NothingRedSubtle,
                shape = RoundedCornerShape(NothingCornerRadiusCompact),
                border = BorderStroke(1.dp, NothingRed),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "[ERROR] $message",
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = NothingMonoFontFamily),
                    color = NothingTextDisplay,
                    modifier = Modifier.padding(14.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NothingPillButton(
                    text = "ANNULLA",
                    onClick = onDismiss,
                    isPrimary = false,
                    modifier = Modifier.weight(1f),
                    minHeight = 46.dp
                )
                if (canRetry) {
                    NothingPillButton(
                        text = "RIPROVA",
                        onClick = onRetry,
                        isPrimary = true,
                        modifier = Modifier.weight(1f),
                        minHeight = 46.dp
                    )
                }
            }
        }
        return
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(AppleOrange.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Errore",
                tint = AppleOrange,
                modifier = Modifier.size(32.dp)
            )
        }

        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("Annulla")
            }

            if (canRetry) {
                Button(
                    onClick = onRetry,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Riprova")
                }
            }
        }
    }
}
