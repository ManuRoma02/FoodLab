package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.GeminiFoodScanResult
import com.example.ui.GeminiScanUiState
import com.example.ui.foundation.animatorDurationScale
import com.example.ui.foundation.rememberAppleHaptics
import com.example.ui.foundation.safeBottomInsetPadding
import com.example.ui.theme.AppSpacing
import com.example.ui.theme.AppleCornerRadiusModal
import com.example.ui.theme.concentricCornerRadius
import com.example.ui.theme.AppleGreen
import com.example.ui.theme.AppleOrange
import com.example.ui.theme.BentoCocoa
import com.example.ui.theme.BentoSurface
import com.example.ui.theme.BentoSurfaceContainerHigh
import com.example.ui.theme.NeoBrutalSurface
import com.example.ui.theme.NeoBrutalSurfaceContainerHigh
import com.example.ui.theme.NothingBlack
import com.example.ui.theme.NothingBorderVisible
import com.example.ui.theme.NothingBottomSheetHeader
import com.example.ui.theme.NothingCornerRadiusCard
import com.example.ui.theme.NothingCornerRadiusCompact
import com.example.ui.theme.NothingCornerRadiusModal
import com.example.ui.theme.NothingDisplayFontFamily
import com.example.ui.theme.NothingLoadingIndicator
import com.example.ui.theme.NothingModalScrim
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
import com.example.ui.theme.isBentoCraft
import com.example.ui.theme.isNeoBrutalist
import com.example.ui.theme.isNothingOs
import com.example.ui.theme.macroColors
import com.example.ui.theme.tabular
import com.example.util.MealTypes

private val PORTION_DELTAS = listOf(-50, -10, 10, 50)
private val SCAN_MEAL_DESTINATIONS_NOTHING = listOf(
    MealTypes.BREAKFAST to "COLAZ.",
    MealTypes.LUNCH to "PRANZO",
    MealTypes.DINNER to "CENA",
    MealTypes.SNACK to "SNACK"
)
private val SCAN_MEAL_DESTINATIONS = listOf(
    MealTypes.BREAKFAST to "Colazione",
    MealTypes.LUNCH to "Pranzo",
    MealTypes.DINNER to "Cena",
    MealTypes.SNACK to "Snack"
)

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
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val sheetBg = when {
        isNothing -> NothingSurface
        isNeo -> NeoBrutalSurface
        isBento -> BentoSurface
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sheetBg,
        scrimColor = if (isNothing) NothingModalScrim else BottomSheetDefaults.ScrimColor,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        dragHandle = {
            if (isNothing) {
                Box(
                    modifier = Modifier
                        .padding(top = AppSpacing.Tight, bottom = AppSpacing.Micro)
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
        shape = RoundedCornerShape(
            topStart = if (isNothing) NothingCornerRadiusModal else 28.dp,
            topEnd = if (isNothing) NothingCornerRadiusModal else 28.dp
        ),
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
                .padding(horizontal = AppSpacing.Default)
                .padding(bottom = AppSpacing.Tight)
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
    val isBento = MaterialTheme.isBentoCraft
    val primaryColor = MaterialTheme.colorScheme.primary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val headerBrush = remember(primaryColor, tertiaryColor) {
        Brush.linearGradient(listOf(primaryColor, tertiaryColor))
    }
    var selectedMealType by remember(currentMealType) {
        mutableStateOf(MealTypes.canonicalize(currentMealType))
    }

    Column(
        modifier = modifier
            .safeBottomInsetPadding(extra = AppSpacing.Default, includeIme = true)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isNothing) {
            NothingBottomSheetHeader(
                title = "VISION SCANNER",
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
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(headerBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Scansione alimenti",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "Gemini Food Scanner",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isBento) BentoCocoa else MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = {
                        appleHaptics.tactileClick()
                        onDismiss()
                    },
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Chiudi",
                        tint = if (isBento) BentoCocoa.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(AppSpacing.Default))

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
                .padding(vertical = AppSpacing.Section),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
        ) {
            NothingLoadingIndicator(
                label = "SCANNING... ${progressHint.uppercase()}",
                segments = 16,
                modifier = Modifier.fillMaxWidth(0.85f)
            )
        }
        return
    }

    val motionAllowed = animatorDurationScale() > 0f
    val primaryColor = MaterialTheme.colorScheme.primary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val coreOrbBrush = remember(primaryColor, tertiaryColor) {
        Brush.linearGradient(listOf(primaryColor, tertiaryColor))
    }
    val glowBrush = remember(primaryColor, tertiaryColor) {
        Brush.radialGradient(
            listOf(
                primaryColor.copy(alpha = 0.7f),
                tertiaryColor.copy(alpha = 0.35f),
                Color.Transparent
            )
        )
    }

    val scale: Float
    val glowAlpha: Float
    if (motionAllowed) {
        val infiniteTransition = rememberInfiniteTransition(label = "GeminiOrbPulse")
        val animatedScale by infiniteTransition.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.06f,
            animationSpec = infiniteRepeatable(
                animation = tween(1200),
                repeatMode = RepeatMode.Reverse
            ),
            label = "OrbScale"
        )
        val animatedGlowAlpha by infiniteTransition.animateFloat(
            initialValue = 0.35f,
            targetValue = 0.85f,
            animationSpec = infiniteRepeatable(
                animation = tween(1200),
                repeatMode = RepeatMode.Reverse
            ),
            label = "OrbGlow"
        )
        scale = animatedScale
        glowAlpha = animatedGlowAlpha
    } else {
        scale = 1.0f
        glowAlpha = 0.55f
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = AppSpacing.Section),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.Medium)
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
            // Glow backdrop (GPU-accelerated alpha, zero per-frame Brush allocation)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = glowAlpha }
                    .clip(CircleShape)
                    .background(glowBrush)
            )

            // Core Orb
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(coreOrbBrush),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        Text(
            text = progressHint,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = if (MaterialTheme.isBentoCraft) BentoCocoa else MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = AppSpacing.Default)
        )

        if (motionAllowed) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(AppSpacing.Micro)
                    .clip(CircleShape),
                color = primaryColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        } else {
            LinearProgressIndicator(
                progress = { 0.6f },
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(AppSpacing.Micro)
                    .clip(CircleShape),
                color = primaryColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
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
    val result = remember(state.result, state.adjustedGrams) { state.effectiveResult }
    val proteinStr = remember(result.protein) { "%.1f".format(result.protein) }
    val carbsStr = remember(result.carbs) { "%.1f".format(result.carbs) }
    val fatStr = remember(result.fat) { "%.1f".format(result.fat) }
    val isNothing = MaterialTheme.isNothingOs
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val innerCardBg = when {
        isNeo -> NeoBrutalSurfaceContainerHigh
        isBento -> BentoSurfaceContainerHigh
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val innerChipBg = when {
        isNeo -> NeoBrutalSurface
        isBento -> BentoSurface
        else -> MaterialTheme.colorScheme.surfaceContainerHighest
    }
    val innerCardBorder = if (isNeo) BorderStroke(2.dp, MaterialTheme.colorScheme.outline) else null
    val primaryTextColor = if (isBento) BentoCocoa else MaterialTheme.colorScheme.onSurface
    val secondaryTextColor = if (isBento) BentoCocoa.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant
    val modalCardRadius = concentricCornerRadius(AppleCornerRadiusModal, AppSpacing.Default)
    val modalChipRadius = concentricCornerRadius(modalCardRadius, AppSpacing.Tight)
    val nothingCardRadius = concentricCornerRadius(NothingCornerRadiusModal, AppSpacing.Default, 1.dp)
    val nothingChipRadius = concentricCornerRadius(nothingCardRadius, AppSpacing.Tight, 1.dp)

    if (isNothing) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(nothingCardRadius),
                color = NothingSurfaceRaised,
                border = BorderStroke(1.dp, NothingBorderVisible)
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
                        Text(
                            text = result.foodName,
                            style = MaterialTheme.typography.titleLarge.copy(lineBreak = LineBreak.Heading),
                            fontWeight = FontWeight.Bold,
                            color = NothingTextDisplay,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(AppSpacing.Tight))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.dp, NothingSuccess)
                        ) {
                            Text(
                                text = result.confidence.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = NothingMonoFontFamily),
                                color = NothingSuccess,
                                modifier = Modifier.padding(horizontal = AppSpacing.Tight, vertical = AppSpacing.Micro)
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
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                        ) {
                            result.detectedItems.forEach { ingredient ->
                                Surface(
                                    shape = RoundedCornerShape(nothingChipRadius),
                                    color = NothingSurface,
                                    border = BorderStroke(1.dp, NothingBorderVisible)
                                ) {
                                    Text(
                                        text = ingredient.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = NothingMonoFontFamily),
                                        color = NothingTextPrimary,
                                        modifier = Modifier.padding(horizontal = AppSpacing.Tight, vertical = AppSpacing.Micro)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(nothingCardRadius),
                color = NothingSurfaceRaised,
                border = BorderStroke(1.dp, NothingBorderVisible)
            ) {
                Column(modifier = Modifier.padding(AppSpacing.Default)) {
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
                                ).tabular,
                                color = NothingTextDisplay
                            )
                            Spacer(modifier = Modifier.width(AppSpacing.Tight))
                            Text(
                                text = "KCAL",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = NothingMonoFontFamily),
                                color = NothingTextSecondary,
                                modifier = Modifier.padding(bottom = AppSpacing.Micro)
                            )
                        }
                        Text(
                            text = "${state.adjustedGrams} G",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = NothingMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ).tabular,
                            color = NothingTextDisplay
                        )
                    }
                    Spacer(modifier = Modifier.height(AppSpacing.Tight))
                    NothingStatRow(label = "PROTEINE", value = proteinStr, unit = "G", valueColor = NothingSuccess)
                    NothingStatRow(label = "CARBOIDRATI", value = carbsStr, unit = "G", valueColor = NothingTextPrimary)
                    NothingStatRow(label = "GRASSI", value = fatStr, unit = "G", valueColor = NothingTextSecondary, showDivider = false)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
            ) {
                PORTION_DELTAS.forEach { delta ->
                    val label = if (delta > 0) "+${delta}G" else "${delta}G"
                    Surface(
                        onClick = { onAdjustGrams(delta) },
                        shape = RoundedCornerShape(NothingCornerRadiusCompact),
                        color = NothingSurfaceRaised,
                        border = BorderStroke(1.dp, NothingBorderVisible),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = AppSpacing.Tight, horizontal = AppSpacing.Micro)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = NothingMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ).tabular,
                                color = NothingTextDisplay,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
            ) {
                SCAN_MEAL_DESTINATIONS_NOTHING.forEach { (type, label) ->
                    val isSelected = selectedMealType == type
                    Surface(
                        onClick = { onSelectMealType(type) },
                        shape = RoundedCornerShape(NothingCornerRadiusCompact),
                        color = if (isSelected) NothingTextDisplay else NothingSurfaceRaised,
                        border = BorderStroke(1.dp, if (isSelected) NothingTextDisplay else NothingBorderVisible),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = AppSpacing.Tight, horizontal = AppSpacing.Micro)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = NothingMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isSelected) NothingBlack else NothingTextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Text(
                text = "Stima AI — verifica sempre l'etichetta nutrizionale",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = NothingMonoFontFamily),
                color = NothingTextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            NothingPillButton(
                text = if (state.isSaving) "SALVATAGGIO..." else "AGGIUNGI AL PASTO",
                onClick = onConfirm,
                enabled = !state.isSaving,
                isPrimary = true,
                modifier = Modifier.fillMaxWidth(),
                minHeight = 48.dp
            )
        }
        return
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
    ) {
        // Dish Title & Confidence
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(modalCardRadius),
            color = innerCardBg,
            border = innerCardBorder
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
                    Text(
                        text = result.foodName,
                        style = MaterialTheme.typography.titleLarge.copy(lineBreak = LineBreak.Heading),
                        fontWeight = FontWeight.Bold,
                        color = primaryTextColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(AppSpacing.Tight))
                    Surface(
                        shape = CircleShape,
                        color = AppleGreen.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = result.confidence,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = AppleGreen,
                            modifier = Modifier.padding(horizontal = AppSpacing.Tight, vertical = AppSpacing.Micro)
                        )
                    }
                }

                if (!result.notes.isNullOrBlank()) {
                    Text(
                        text = result.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = secondaryTextColor
                    )
                }

                if (result.detectedItems.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                    ) {
                        result.detectedItems.forEach { ingredient ->
                            Surface(
                                shape = RoundedCornerShape(modalChipRadius),
                                color = innerChipBg
                            ) {
                                Text(
                                    text = ingredient,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = secondaryTextColor,
                                    modifier = Modifier.padding(horizontal = AppSpacing.Tight, vertical = AppSpacing.Micro)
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
            shape = RoundedCornerShape(modalCardRadius),
            color = innerCardBg,
            border = innerCardBorder
        ) {
            Column(
                modifier = Modifier.padding(AppSpacing.Default),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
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
                            color = secondaryTextColor
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "${result.calories}",
                                style = MaterialTheme.typography.headlineLarge.tabular,
                                fontWeight = FontWeight.ExtraBold,
                                color = primaryTextColor
                            )
                            Spacer(modifier = Modifier.width(AppSpacing.Micro))
                            Text(
                                text = "kcal",
                                style = MaterialTheme.typography.titleMedium,
                                color = secondaryTextColor,
                                modifier = Modifier.padding(bottom = AppSpacing.Micro)
                            )
                        }
                    }

                    Text(
                        text = "${state.adjustedGrams} g",
                        style = MaterialTheme.typography.titleMedium.tabular,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // 3 Macro Badges
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    MacroPill(
                        label = "Proteine",
                        grams = result.protein,
                        color = MaterialTheme.macroColors.protein,
                        cornerRadius = modalChipRadius,
                        modifier = Modifier.weight(1f)
                    )
                    MacroPill(
                        label = "Carboidrati",
                        grams = result.carbs,
                        color = MaterialTheme.macroColors.carbs,
                        cornerRadius = modalChipRadius,
                        modifier = Modifier.weight(1f)
                    )
                    MacroPill(
                        label = "Grassi",
                        grams = result.fat,
                        color = MaterialTheme.macroColors.fat,
                        cornerRadius = modalChipRadius,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Portion Adjuster Stepper
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(modalCardRadius),
            color = innerCardBg,
            border = innerCardBorder
        ) {
            Column(
                modifier = Modifier.padding(AppSpacing.Default),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
            ) {
                Text(
                    text = "REGOLA PORZIONE",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = secondaryTextColor
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    PORTION_DELTAS.forEach { delta ->
                        val label = if (delta > 0) "+${delta}g" else "${delta}g"
                        PortionChip(
                            label = label,
                            chipBg = innerChipBg,
                            textColor = primaryTextColor,
                            cornerRadius = modalChipRadius,
                            onClick = { onAdjustGrams(delta) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Meal Selector Row
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(modalCardRadius),
            color = innerCardBg,
            border = innerCardBorder
        ) {
            Column(
                modifier = Modifier.padding(AppSpacing.Default),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
            ) {
                Text(
                    text = "DESTINAZIONE PASTO",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = secondaryTextColor
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    SCAN_MEAL_DESTINATIONS.forEach { (type, label) ->
                        val isSelected = selectedMealType == type
                        Surface(
                            onClick = { onSelectMealType(type) },
                            shape = RoundedCornerShape(modalChipRadius),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else innerChipBg,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = AppSpacing.Tight, horizontal = AppSpacing.Micro)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else secondaryTextColor,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }

        Text(
            text = "Valori stimati dall'AI a scopo indicativo: verifica sempre l'etichetta nutrizionale.",
            style = MaterialTheme.typography.labelSmall,
            color = secondaryTextColor,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        // Big Primary CTA Button
        Button(
            onClick = onConfirm,
            enabled = !state.isSaving,
            shape = RoundedCornerShape(modalCardRadius),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 54.dp)
        ) {
            if (state.isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.width(AppSpacing.Tight))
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
                Spacer(modifier = Modifier.width(AppSpacing.Tight))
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
    cornerRadius: Dp = concentricCornerRadius(
        concentricCornerRadius(AppleCornerRadiusModal, AppSpacing.Default),
        AppSpacing.Tight
    ),
    modifier: Modifier = Modifier
) {
    val formattedGrams = remember(grams) { "%.1fg".format(grams) }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = color.copy(alpha = 0.14f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = AppSpacing.Tight, horizontal = AppSpacing.Micro),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = color
            )
            Text(
                text = formattedGrams,
                style = MaterialTheme.typography.bodyMedium.tabular,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
private fun PortionChip(
    label: String,
    chipBg: Color,
    textColor: Color,
    cornerRadius: Dp = concentricCornerRadius(
        concentricCornerRadius(AppleCornerRadiusModal, AppSpacing.Default),
        AppSpacing.Tight
    ),
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(cornerRadius),
        color = chipBg,
        modifier = modifier.defaultMinSize(minHeight = 48.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(vertical = AppSpacing.Tight, horizontal = AppSpacing.Micro)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.tabular,
                fontWeight = FontWeight.SemiBold,
                color = textColor,
                textAlign = TextAlign.Center
            )
        }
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
                .padding(vertical = AppSpacing.Medium),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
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
                    modifier = Modifier.padding(AppSpacing.Default)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
            ) {
                NothingPillButton(
                    text = "ANNULLA",
                    onClick = onDismiss,
                    isPrimary = false,
                    modifier = Modifier.weight(1f),
                    minHeight = 48.dp
                )
                if (canRetry) {
                    NothingPillButton(
                        text = "RIPROVA",
                        onClick = onRetry,
                        isPrimary = true,
                        modifier = Modifier.weight(1f),
                        minHeight = 48.dp
                    )
                }
            }
        }
        return
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = AppSpacing.Medium),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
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
            color = if (MaterialTheme.isBentoCraft) BentoCocoa else MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = AppSpacing.Medium)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
        ) {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(concentricCornerRadius(AppleCornerRadiusModal, AppSpacing.Default)),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Annulla")
            }

            if (canRetry) {
                Button(
                    onClick = onRetry,
                    shape = RoundedCornerShape(concentricCornerRadius(AppleCornerRadiusModal, AppSpacing.Default)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(AppSpacing.Tight))
                    Text("Riprova")
                }
            }
        }
    }
}
