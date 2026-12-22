package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.MealEntry
import com.example.ui.DashboardViewModel
import com.example.ui.SessionManager
import com.example.ui.foundation.CurtainModalOverlay
import com.example.ui.foundation.animatorDurationScale
import com.example.ui.theme.AppSpacing
import com.example.ui.theme.AppleCornerRadiusCard
import com.example.ui.theme.NeoBrutalCornerRadiusCard
import com.example.ui.theme.concentricCornerRadius
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoCocoa
import com.example.ui.theme.BentoSurface
import com.example.ui.theme.BentoSurfaceContainerHigh
import com.example.ui.theme.NeoBrutalSurface
import com.example.ui.theme.NeoBrutalSurfaceContainerHigh
import com.example.ui.theme.NothingBlack
import com.example.ui.theme.NothingBorder
import com.example.ui.theme.NothingBorderVisible
import com.example.ui.theme.NothingCornerRadiusCompact
import com.example.ui.theme.NothingDialogContainer
import com.example.ui.theme.NothingDisplayFontFamily
import com.example.ui.theme.NothingLoadingIndicator
import com.example.ui.theme.NothingMonoFontFamily
import com.example.ui.theme.NothingPillButton
import com.example.ui.theme.NothingRed
import com.example.ui.theme.NothingRedSubtle
import com.example.ui.theme.NothingStatRow
import com.example.ui.theme.NothingSurfaceRaised
import com.example.ui.theme.NothingTextDisplay
import com.example.ui.theme.NothingTextField
import com.example.ui.theme.NothingTextSecondary
import com.example.ui.theme.isBentoCraft
import com.example.ui.theme.isNeoBrutalist
import com.example.ui.theme.isNothingOs
import com.example.ui.theme.macroColors
import com.example.ui.theme.neoHardShadow
import com.example.ui.theme.tabular
import com.example.util.LocalSoundManager
import com.example.util.MealTypes
import com.example.util.NutritionCalculator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private val DialogEnterEasing = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)
private val ErrorShakeKeyframesDp = floatArrayOf(-10f, 10f, -6f, 6f, -3f, 0f)

@Composable
private fun DialogMotionSurface(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val motionAllowed = animatorDurationScale() > 0f
    val enterProgress = remember { Animatable(if (motionAllowed) 0f else 1f) }
    LaunchedEffect(motionAllowed) {
        if (motionAllowed) {
            enterProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 250, easing = DialogEnterEasing)
            )
        } else {
            enterProgress.snapTo(1f)
        }
    }
    Box(
        modifier = modifier.graphicsLayer {
            val p = enterProgress.value
            val s = 0.97f + (0.03f * p)
            scaleX = s
            scaleY = s
            alpha = p
        }
    ) {
        content()
    }
}

@Composable
private fun rememberErrorShakeOffset(triggerCount: Int): State<Float> {
    val motionAllowed = animatorDurationScale() > 0f
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(triggerCount) {
        if (triggerCount > 0 && motionAllowed) {
            val stepMs = 360 / ErrorShakeKeyframesDp.size
            for (target in ErrorShakeKeyframesDp) {
                shakeOffset.animateTo(
                    targetValue = target,
                    animationSpec = tween(durationMillis = stepMs)
                )
            }
        } else {
            shakeOffset.snapTo(0f)
        }
    }
    return shakeOffset.asState()
}

@Composable
private fun DialogCardSurface(
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    content: @Composable () -> Unit
) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val shape = if (isNeo) RoundedCornerShape(12.dp) else RoundedCornerShape(24.dp)
    val border = when {
        isNeo -> BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
        isBento -> BorderStroke(2.dp, BentoBorder)
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    }
    val containerColor = when {
        isNeo -> NeoBrutalSurface
        isBento -> BentoSurface
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val elevationModifier = when {
        isNeo -> Modifier.neoHardShadow(offset = 5.dp, color = MaterialTheme.colorScheme.outline, cornerRadius = 12.dp)
        isBento -> Modifier.shadow(
            elevation = 8.dp,
            shape = shape,
            spotColor = BentoCocoa.copy(alpha = 0.14f),
            ambientColor = BentoCocoa.copy(alpha = 0.08f)
        )
        else -> Modifier.shadow(
            elevation = 16.dp,
            shape = shape,
            spotColor = accentColor.copy(alpha = 0.22f),
            ambientColor = Color.Black.copy(alpha = 0.35f)
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(elevationModifier),
        shape = shape,
        color = containerColor,
        border = border,
        content = content
    )
}

@Composable
private fun dialogInnerRadius(): Dp {
    val isNeo = MaterialTheme.isNeoBrutalist
    val outer = if (isNeo) NeoBrutalCornerRadiusCard else AppleCornerRadiusCard
    val border = if (isNeo) 2.dp else 1.dp
    return concentricCornerRadius(outer, AppSpacing.Medium, border)
}

@Composable
private fun dialogInnerSurfaceColor(): Color = when {
    MaterialTheme.isNeoBrutalist -> NeoBrutalSurfaceContainerHigh
    MaterialTheme.isBentoCraft -> BentoSurfaceContainerHigh
    else -> MaterialTheme.colorScheme.surfaceContainerHighest
}

@Composable
private fun dialogTextPrimaryColor(): Color = when {
    MaterialTheme.isBentoCraft -> BentoCocoa
    else -> MaterialTheme.colorScheme.onSurface
}

@Composable
private fun dialogTextSecondaryColor(): Color = when {
    MaterialTheme.isBentoCraft -> BentoCocoa.copy(alpha = 0.72f)
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}


@Composable
fun RetroScannerDialog(
    onDismiss: () -> Unit,
    onSimulateScan: (String) -> Unit,
    onLaunchCamera: () -> Unit,
    isLoading: Boolean,
    errorMessage: String?
) {
    var rawInput by rememberSaveable { mutableStateOf("") }
    var showBlankError by remember { mutableStateOf(false) }
    var shakeTrigger by remember { mutableIntStateOf(0) }
    val shakeOffsetDp = rememberErrorShakeOffset(shakeTrigger)
    val soundManager = LocalSoundManager.current
    val haptic = LocalHapticFeedback.current

    fun submitBarcode() {
        val trimmed = rawInput.trim()
        if (trimmed.isNotEmpty()) {
            showBlankError = false
            soundManager.playSound("click")
            onSimulateScan(trimmed)
        } else {
            showBlankError = true
            shakeTrigger++
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    if (MaterialTheme.isNothingOs) {
        NothingDialogContainer(
            onDismissRequest = onDismiss,
            title = "SCANNER PRODOTTO",
            subtitle = "BARCODE · EAN · UPC",
            modifier = Modifier
                .padding(AppSpacing.Default)
                .imePadding()
        ) {
            if (isLoading) {
                NothingLoadingIndicator(
                    label = "RICERCA CODICE...",
                    segments = 16,
                    modifier = Modifier.padding(vertical = AppSpacing.Medium)
                )
            } else {
                if (errorMessage != null) {
                    Text(
                        text = "[ERROR] $errorMessage",
                        color = NothingRed,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = NothingMonoFontFamily)
                    )
                }
                NothingPillButton(
                    text = "SCANSIONA CON FOTOCAMERA",
                    onClick = {
                        soundManager.playSound("click")
                        onLaunchCamera()
                    },
                    isPrimary = true,
                    modifier = Modifier.fillMaxWidth(),
                    minHeight = 48.dp
                )
                NothingTextField(
                    value = rawInput,
                    onValueChange = {
                        rawInput = it
                        if (it.isNotBlank()) showBlankError = false
                    },
                    label = "CODICE A BARRE",
                    errorMessage = if (showBlankError) "Inserisci un codice a barre" else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submitBarcode() }),
                    modifier = Modifier.graphicsLayer { translationX = shakeOffsetDp.value.dp.toPx() }
                )
                NothingPillButton(
                    text = "CERCA CODICE",
                    onClick = { submitBarcode() },
                    isPrimary = false,
                    modifier = Modifier.fillMaxWidth(),
                    minHeight = 48.dp
                )
            }
        }
        return
    }

    val innerRadius = dialogInnerRadius()
    CurtainModalOverlay(
        onDismissRequest = onDismiss,
        fromBottom = true
    ) { dismissWithAnimation ->
        DialogCardSurface(
            modifier = Modifier
                .padding(AppSpacing.Default)
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppSpacing.Medium),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Default),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "SCANNER PRODOTTO",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )

                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(innerRadius))
                            .background(dialogInnerSurfaceColor())
                            .padding(AppSpacing.Default),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "RICERCA IN CORSO...",
                                color = dialogTextPrimaryColor(),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Consultazione database prodotti",
                                color = dialogTextSecondaryColor(),
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    if (errorMessage != null) {
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Button(
                        onClick = {
                            soundManager.playSound("click")
                            onLaunchCamera()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp),
                        shape = RoundedCornerShape(innerRadius),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(AppSpacing.Tight))
                        Text("SCANSIONA CON FOTOCAMERA", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }

                    Text(
                        text = "OPPURE INSERISCI CODICE",
                        style = MaterialTheme.typography.labelSmall,
                        color = dialogTextSecondaryColor(),
                        textAlign = TextAlign.Center
                    )

                    OutlinedTextField(
                        value = rawInput,
                        onValueChange = {
                            rawInput = it
                            if (it.isNotBlank()) showBlankError = false
                        },
                        label = { Text("CODICE A BARRE") },
                        textStyle = LocalTextStyle.current.tabular,
                        isError = showBlankError,
                        supportingText = if (showBlankError) {
                            { Text("Inserisci un codice a barre") }
                        } else null,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { submitBarcode() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { translationX = shakeOffsetDp.value.dp.toPx() },
                        shape = RoundedCornerShape(innerRadius)
                    )

                    Button(
                        onClick = { submitBarcode() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp),
                        shape = RoundedCornerShape(innerRadius),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = dialogInnerSurfaceColor(),
                            contentColor = dialogTextPrimaryColor()
                        )
                    ) {
                        Text("CERCA CODICE", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }

                TextButton(
                    onClick = {
                        soundManager.playSound("click")
                        dismissWithAnimation()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(
                        text = "ANNULLA",
                        style = MaterialTheme.typography.labelMedium,
                        color = dialogTextSecondaryColor()
                    )
                }
            }
        }
    }
}

private val WEIGHT_INPUT_REGEX = Regex("""^\d{0,3}(?:\.\d{0,2})?$""")
private val QUICK_PILLS_NOTHING = listOf("-50G" to -50, "-25G" to -25, "+25G" to 25, "+50G" to 50, "+100G" to 100)
private val QUICK_PILLS_APPLE = listOf("-50g" to -50, "-25g" to -25, "+25g" to 25, "+50g" to 50, "+100g" to 100)

fun formatWeightInput(weightKg: Float?): String {
    if (weightKg == null || weightKg <= 0f) return ""
    return if (weightKg % 1f == 0f) {
        weightKg.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", weightKg)
    }
}

@Composable
fun LogWeightDialog(
    initialWeight: String,
    onDismiss: () -> Unit,
    onSave: (Float) -> Unit,
    onTypingChanged: (Boolean) -> Unit = {}
) {
    DisposableEffect(Unit) {
        onDispose {
            onTypingChanged(false)
        }
    }
    val soundManager = LocalSoundManager.current
    val haptic = LocalHapticFeedback.current
    var newWeight by rememberSaveable(initialWeight) { mutableStateOf(initialWeight) }
    var isFocused by remember { mutableStateOf(false) }
    var wasEverFocused by remember { mutableStateOf(false) }
    var hasBlurred by rememberSaveable { mutableStateOf(false) }
    var hasSubmitted by rememberSaveable { mutableStateOf(false) }
    var shakeTrigger by remember { mutableIntStateOf(0) }
    val shakeOffsetDp = rememberErrorShakeOffset(shakeTrigger)

    val parsedWeight = newWeight.replace(',', '.').toFloatOrNull()
    val isWeightValid = parsedWeight != null && parsedWeight.isFinite() && parsedWeight in 20f..400f
    val showWeightError = (hasBlurred || hasSubmitted) && !isWeightValid

    LaunchedEffect(isFocused) {
        onTypingChanged(isFocused)
    }

    fun submitWeight() {
        if (isWeightValid) {
            parsedWeight?.let {
                soundManager.playSound("coin")
                onSave(it)
            }
        } else {
            hasSubmitted = true
            shakeTrigger++
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    fun handleFocusChange(focused: Boolean) {
        isFocused = focused
        if (focused) {
            wasEverFocused = true
        } else if (wasEverFocused) {
            hasBlurred = true
        }
    }

    if (MaterialTheme.isNothingOs) {
        NothingDialogContainer(
            onDismissRequest = onDismiss,
            title = "REGISTRA PESO",
            subtitle = "RANGE 20–400 KG",
            modifier = Modifier
                .padding(AppSpacing.Default)
                .imePadding()
        ) {
            NothingTextField(
                value = newWeight,
                onValueChange = { newValue ->
                    val normalized = newValue.replace(',', '.').take(6)
                    if (normalized.isEmpty() || normalized.matches(WEIGHT_INPUT_REGEX)) {
                        newWeight = normalized
                    }
                },
                label = "PESO (KG)",
                errorMessage = if (showWeightError) "Valore tra 20 e 400 kg" else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submitWeight() }),
                modifier = Modifier
                    .graphicsLayer { translationX = shakeOffsetDp.value.dp.toPx() }
                    .onFocusChanged { handleFocusChange(it.isFocused) }
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
            ) {
                NothingPillButton(
                    text = "ANNULLA",
                    onClick = {
                        soundManager.playSound("click")
                        onDismiss()
                    },
                    isPrimary = false,
                    modifier = Modifier.weight(1f),
                    minHeight = 48.dp
                )
                NothingPillButton(
                    text = "SALVA PESO",
                    onClick = { submitWeight() },
                    isPrimary = true,
                    modifier = Modifier.weight(1f),
                    minHeight = 48.dp
                )
            }
        }
        return
    }

    val innerRadius = dialogInnerRadius()
    CurtainModalOverlay(
        onDismissRequest = onDismiss,
        fromBottom = true
    ) { dismissWithAnimation ->
        DialogCardSurface(
            modifier = Modifier
                .padding(AppSpacing.Default)
                .imePadding()
        ) {
            Column(
                modifier = Modifier.padding(AppSpacing.Medium),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
            ) {
                Text(
                    "REGISTRA PESO",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedTextField(
                    value = newWeight,
                    onValueChange = { newValue ->
                        val normalized = newValue.replace(',', '.').take(6)
                        if (normalized.isEmpty() || normalized.matches(WEIGHT_INPUT_REGEX)) {
                            newWeight = normalized
                        }
                    },
                    label = { Text("PESO") },
                    suffix = { Text("kg", style = LocalTextStyle.current.tabular) },
                    textStyle = LocalTextStyle.current.tabular,
                    isError = showWeightError,
                    supportingText = {
                        Text(if (showWeightError) "Inserisci un valore tra 20 e 400 kg" else "Intervallo consentito: 20–400 kg")
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submitWeight() }),
                    singleLine = true,
                    shape = RoundedCornerShape(innerRadius),
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { translationX = shakeOffsetDp.value.dp.toPx() }
                        .onFocusChanged { handleFocusChange(it.isFocused) }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    Button(
                        onClick = {
                            soundManager.playSound("click")
                            dismissWithAnimation()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = dialogInnerSurfaceColor(),
                            contentColor = dialogTextSecondaryColor()
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp),
                        shape = RoundedCornerShape(innerRadius)
                    ) {
                        Text("ANNULLA")
                    }
                    Button(
                        onClick = { submitWeight() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp),
                        shape = RoundedCornerShape(innerRadius)
                    ) {
                        Text("Salva peso", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    }
}

@Composable
fun EditMealEntryDialog(
    meal: MealEntry,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit,
    onDelete: () -> Unit,
    onTypingChanged: (Boolean) -> Unit = {}
) {
    DisposableEffect(Unit) {
        onDispose {
            onTypingChanged(false)
        }
    }
    val soundManager = LocalSoundManager.current
    val haptic = LocalHapticFeedback.current
    var quantityText by rememberSaveable(meal.foodName, meal.quantityGrams) {
        mutableStateOf(meal.quantityGrams.toString())
    }
    var isFocused by remember { mutableStateOf(false) }
    var shakeTrigger by remember { mutableIntStateOf(0) }
    val shakeOffsetDp = rememberErrorShakeOffset(shakeTrigger)

    LaunchedEffect(isFocused) {
        onTypingChanged(isFocused)
    }
    val currentQty = quantityText.toIntOrNull()
    val isNegativeOrInvalid = currentQty == null || currentQty <= 0
    val editedQuantity = currentQty?.coerceAtLeast(0) ?: 0
    val nutrition = remember(editedQuantity, meal) {
        if (meal.caloriesPer100g > 0 || meal.proteinPer100g > 0f || meal.carbsPer100g > 0f || meal.fatPer100g > 0f) {
            NutritionCalculator.fromPer100g(
                quantityGrams = editedQuantity,
                caloriesPer100g = meal.caloriesPer100g,
                proteinPer100g = meal.proteinPer100g,
                carbsPer100g = meal.carbsPer100g,
                fatPer100g = meal.fatPer100g
            )
        } else {
            NutritionCalculator.rescaleExisting(
                oldQuantityGrams = meal.quantityGrams,
                newQuantityGrams = editedQuantity,
                calories = meal.calories,
                protein = meal.protein,
                carbs = meal.carbs,
                fat = meal.fat
            )
        }
    }
    val editedCalories = nutrition.calories
    val editedProtein = nutrition.protein
    val editedCarbs = nutrition.carbs
    val editedFat = nutrition.fat
    val accent = mealAccentColor(meal.mealType)

    fun updateGrams(newVal: Int) {
        val clamped = newVal.coerceIn(1, 5000)
        quantityText = clamped.toString()
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    fun submitEdit() {
        val newQty = quantityText.toIntOrNull() ?: 0
        if (newQty > 0) {
            soundManager.playSound("coin")
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onSave(newQty)
        } else {
            shakeTrigger++
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    if (MaterialTheme.isNothingOs) {
        NothingDialogContainer(
            onDismissRequest = onDismiss,
            title = meal.foodName.uppercase(),
            subtitle = "PASTO · ${MealTypes.displayName(meal.mealType).uppercase()}",
            modifier = Modifier
                .padding(horizontal = AppSpacing.Micro, vertical = AppSpacing.Tight)
                .imePadding()
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
            ) {
                Surface(
                    shape = RoundedCornerShape(NothingCornerRadiusCompact),
                    color = NothingSurfaceRaised,
                    border = BorderStroke(1.dp, NothingBorderVisible),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(AppSpacing.Default),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NothingPillButton(
                                text = "-10G",
                                onClick = { updateGrams(editedQuantity - 10) },
                                isPrimary = false,
                                minHeight = 48.dp
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$editedQuantity G",
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontFamily = NothingDisplayFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ).tabular,
                                    color = NothingTextDisplay
                                )
                                Text(
                                    text = "$editedCalories KCAL",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = NothingMonoFontFamily
                                    ).tabular,
                                    color = NothingTextSecondary
                                )
                            }
                            NothingPillButton(
                                text = "+10G",
                                onClick = { updateGrams(editedQuantity + 10) },
                                isPrimary = false,
                                minHeight = 48.dp
                            )
                        }
                        val maxSlider = maxOf(500f, meal.quantityGrams * 2.5f).coerceAtMost(3000f)
                        Slider(
                            value = editedQuantity.toFloat().coerceIn(1f, maxSlider),
                            onValueChange = { raw ->
                                val snapped = ((raw / 5f).roundToInt() * 5).coerceIn(1, maxSlider.toInt())
                                updateGrams(snapped)
                            },
                            valueRange = 1f..maxSlider,
                            colors = SliderDefaults.colors(
                                thumbColor = NothingTextDisplay,
                                activeTrackColor = NothingTextDisplay,
                                inactiveTrackColor = NothingBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    QUICK_PILLS_NOTHING.forEach { (lbl, delta) ->
                        Surface(
                            onClick = { updateGrams(editedQuantity + delta) },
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
                                    text = lbl,
                                    style = MaterialTheme.typography.labelSmall.copy(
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

                NothingStatRow(label = "PROTEINE", value = String.format(Locale.US, "%.1f", editedProtein), unit = "G", valueColor = MaterialTheme.macroColors.protein)
                NothingStatRow(label = "CARBOIDRATI", value = String.format(Locale.US, "%.1f", editedCarbs), unit = "G", valueColor = MaterialTheme.macroColors.carbs)
                NothingStatRow(label = "GRASSI", value = String.format(Locale.US, "%.1f", editedFat), unit = "G", valueColor = MaterialTheme.macroColors.fat, showDivider = false)

                NothingTextField(
                    value = quantityText,
                    onValueChange = { input -> quantityText = input.filter { it.isDigit() }.take(5) },
                    label = "GRAMMI ESATTI",
                    errorMessage = if (isNegativeOrInvalid) "Inserisci un valore > 0" else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submitEdit() }),
                    modifier = Modifier
                        .graphicsLayer { translationX = shakeOffsetDp.value.dp.toPx() }
                        .onFocusChanged { isFocused = it.isFocused }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    NothingPillButton(
                        text = "RIMUOVI",
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            soundManager.playSound("click")
                            onDelete()
                        },
                        isDestructive = true,
                        modifier = Modifier.weight(0.44f),
                        minHeight = 50.dp
                    )
                    NothingPillButton(
                        text = "SALVA MODIFICHE",
                        onClick = { submitEdit() },
                        isPrimary = true,
                        modifier = Modifier.weight(0.56f),
                        minHeight = 50.dp
                    )
                }
            }
        }
        return
    }

    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val innerSurface = dialogInnerSurfaceColor()

    val innerRadius = dialogInnerRadius()
    CurtainModalOverlay(
        onDismissRequest = onDismiss,
        fromBottom = true
    ) { dismissWithAnimation ->
        DialogCardSurface(
            modifier = Modifier
                .padding(horizontal = AppSpacing.Micro, vertical = AppSpacing.Tight)
                .imePadding(),
            accentColor = accent
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(AppSpacing.Medium),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
            ) {
                // 1. Header with Meal Pill & Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .background(accent.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
                            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                            .padding(horizontal = AppSpacing.Tight, vertical = AppSpacing.Micro),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            mealIcon(meal.mealType),
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(AppSpacing.Tight))
                        Text(
                            MealTypes.displayName(meal.mealType).uppercase(Locale.getDefault()),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = accent
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = innerSurface,
                        modifier = Modifier
                            .size(48.dp)
                            .applePressEffect(onClick = onDismiss)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Chiudi",
                                tint = dialogTextSecondaryColor(),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // 2. Food Name
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro)) {
                    Text(
                        text = meal.foodName,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        ),
                        color = dialogTextPrimaryColor()
                    )
                    Text(
                        text = "Regola la porzione consumata",
                        style = MaterialTheme.typography.bodySmall,
                        color = dialogTextSecondaryColor()
                    )
                }

                // 3. Hero Stepper & Quantity Display
                Surface(
                    shape = RoundedCornerShape(innerRadius),
                    color = innerSurface,
                    border = when {
                        isNeo -> BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
                        isBento -> BorderStroke(1.5.dp, BentoBorder.copy(alpha = 0.3f))
                        else -> null
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(AppSpacing.Default),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isNeo) NeoBrutalSurface else MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = if (isNeo) BorderStroke(2.dp, MaterialTheme.colorScheme.outline) else null,
                                modifier = Modifier
                                    .size(48.dp)
                                    .applePressEffect {
                                        updateGrams(editedQuantity - 10)
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        "-",
                                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                        color = accent
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$editedQuantity g",
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = (-1).sp
                                    ).tabular,
                                    color = dialogTextPrimaryColor()
                                )
                                Text(
                                    text = "$editedCalories kcal",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold).tabular,
                                    color = accent
                                )
                            }

                            Surface(
                                shape = CircleShape,
                                color = if (isNeo) NeoBrutalSurface else MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = if (isNeo) BorderStroke(2.dp, MaterialTheme.colorScheme.outline) else null,
                                modifier = Modifier
                                    .size(48.dp)
                                    .applePressEffect {
                                        updateGrams(editedQuantity + 10)
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        "+",
                                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                        color = accent
                                    )
                                }
                            }
                        }

                        val maxSlider = maxOf(500f, meal.quantityGrams * 2.5f).coerceAtMost(3000f)
                        Slider(
                            value = editedQuantity.toFloat().coerceIn(1f, maxSlider),
                            onValueChange = { raw ->
                                val snapped = ((raw / 5f).roundToInt() * 5).coerceIn(1, maxSlider.toInt())
                                updateGrams(snapped)
                            },
                            valueRange = 1f..maxSlider,
                            colors = SliderDefaults.colors(
                                thumbColor = accent,
                                activeTrackColor = accent,
                                inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // 4. Quick adjustment chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    QUICK_PILLS_APPLE.forEach { (label, delta) ->
                        Surface(
                            shape = RoundedCornerShape(concentricCornerRadius(if (isNeo) NeoBrutalCornerRadiusCard else AppleCornerRadiusCard, AppSpacing.Default, if (isNeo) 2.dp else 0.dp)),
                            color = innerSurface,
                            border = if (isNeo) BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline) else null,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .applePressEffect {
                                    updateGrams(editedQuantity + delta)
                                }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = AppSpacing.Tight, horizontal = AppSpacing.Micro)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold).tabular,
                                    color = if (delta > 0) accent else dialogTextSecondaryColor(),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // 5. Macro Breakdown Capsules
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    val macroPills = listOf(
                        Triple("PROTEINE", "${String.format(Locale.US, "%.1f", editedProtein)}g", MaterialTheme.macroColors.protein),
                        Triple("CARBO", "${String.format(Locale.US, "%.1f", editedCarbs)}g", MaterialTheme.macroColors.carbs),
                        Triple("GRASSI", "${String.format(Locale.US, "%.1f", editedFat)}g", MaterialTheme.macroColors.fat)
                    )
                    macroPills.forEach { (name, value, color) ->
                        Surface(
                            shape = RoundedCornerShape(concentricCornerRadius(if (isNeo) NeoBrutalCornerRadiusCard else AppleCornerRadiusCard, AppSpacing.Default, if (isNeo) 2.dp else 0.dp)),
                            color = color.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = AppSpacing.Tight),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
                            ) {
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                    color = color
                                )
                                Text(
                                    text = value,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold).tabular,
                                    color = dialogTextPrimaryColor()
                                )
                            }
                        }
                    }
                }

                // 6. Direct numeric entry (for exact grams)
                OutlinedTextField(
                    value = quantityText,
                    onValueChange = { input ->
                        quantityText = input.filter { it.isDigit() }.take(5)
                    },
                    label = { Text("Oppure digita i grammi esatti", style = MaterialTheme.typography.labelSmall) },
                    suffix = { Text("g", style = MaterialTheme.typography.labelSmall.tabular) },
                    textStyle = LocalTextStyle.current.tabular,
                    isError = isNegativeOrInvalid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submitEdit() }),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accent,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                        focusedContainerColor = innerSurface.copy(alpha = 0.6f),
                        unfocusedContainerColor = innerSurface.copy(alpha = 0.35f),
                        focusedTextColor = dialogTextPrimaryColor(),
                        unfocusedTextColor = dialogTextPrimaryColor()
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { translationX = shakeOffsetDp.value.dp.toPx() }
                        .onFocusChanged { isFocused = it.isFocused },
                    shape = RoundedCornerShape(concentricCornerRadius(if (isNeo) NeoBrutalCornerRadiusCard else AppleCornerRadiusCard, AppSpacing.Default, if (isNeo) 2.dp else 0.dp))
                )

                // 7. Actions Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            soundManager.playSound("click")
                            onDelete()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(concentricCornerRadius(if (isNeo) NeoBrutalCornerRadiusCard else AppleCornerRadiusCard, AppSpacing.Default, if (isNeo) 2.dp else 0.dp)),
                        modifier = Modifier
                            .weight(0.42f)
                            .defaultMinSize(minHeight = 48.dp)
                            .applePressEffect()
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Rimuovi", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(AppSpacing.Micro))
                        Text(
                            "Rimuovi",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Button(
                        onClick = { submitEdit() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(innerRadius),
                        modifier = Modifier
                            .weight(0.58f)
                            .defaultMinSize(minHeight = 48.dp)
                            .applePressEffect()
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Salva", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(AppSpacing.Tight))
                        Text(
                            "Salva modifiche",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StepOptionsDialog(
    currentSteps: Int,
    stepGoal: Int,
    onResetTodaySteps: () -> Unit,
    onDismiss: () -> Unit
) {
    val soundManager = LocalSoundManager.current
    val haptic = LocalHapticFeedback.current

    if (MaterialTheme.isNothingOs) {
        NothingDialogContainer(
            onDismissRequest = onDismiss,
            title = "PASSI GIORNALIERI",
            subtitle = "OBIETTIVO $stepGoal"
        ) {
            Text(
                text = "$currentSteps",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = NothingDisplayFontFamily,
                    fontWeight = FontWeight.Bold
                ).tabular,
                color = NothingTextDisplay
            )
            NothingStatRow(label = "TARGET GIORNALIERO", value = "$stepGoal", unit = "PASSI", showDivider = false)
            NothingPillButton(
                text = "AZZERA PASSI DI OGGI",
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    soundManager.playSound("click")
                    onResetTodaySteps()
                    onDismiss()
                },
                isDestructive = true,
                modifier = Modifier.fillMaxWidth(),
                minHeight = 48.dp
            )
        }
        return
    }

    val innerRadius = dialogInnerRadius()
    CurtainModalOverlay(
        onDismissRequest = onDismiss,
        fromBottom = true
    ) { dismissWithAnimation ->
        DialogCardSurface(modifier = Modifier.padding(AppSpacing.Default)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppSpacing.Medium),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Default),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "PASSI GIORNALIERI",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(onClick = dismissWithAnimation, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Chiudi", tint = dialogTextSecondaryColor())
                    }
                }

                Surface(
                    shape = RoundedCornerShape(innerRadius),
                    color = dialogInnerSurfaceColor(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(AppSpacing.Default),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
                    ) {
                        Text(
                            text = "$currentSteps",
                            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold).tabular,
                            color = dialogTextPrimaryColor()
                        )
                        Text(
                            text = "Obiettivo: $stepGoal passi",
                            style = MaterialTheme.typography.bodyMedium.tabular,
                            color = dialogTextSecondaryColor()
                        )
                    }
                }

                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        soundManager.playSound("click")
                        onResetTodaySteps()
                        dismissWithAnimation()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.15f),
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(innerRadius),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .applePressEffect()
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(AppSpacing.Tight))
                    Text("AZZERA PASSI DI OGGI", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }

                TextButton(
                    onClick = dismissWithAnimation,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Chiudi", color = dialogTextSecondaryColor())
                }
            }
        }
    }
}

private val CalendarDayFormatter = ThreadLocal.withInitial {
    SimpleDateFormat("d", Locale.ITALIAN)
}

@Composable
fun CalendarDialog(
    viewModel: DashboardViewModel,
    onDismiss: () -> Unit,
    onDateSelected: (String) -> Unit
) {
    val allHistory by viewModel.allMealsHistory.collectAsStateWithLifecycle()
    val dailyTarget by viewModel.dailyTarget.collectAsStateWithLifecycle()
    val todayStr = remember { SessionManager.formatDate(Date()) }
    val daysList = remember(todayStr) {
        (0..27).map {
            SessionManager.getPreviousDay(todayStr, it)
        }.reversed()
    }
    val dailyCaloriesByDate = remember(allHistory) {
        allHistory.groupBy { it.dateString }.mapValues { (_, meals) -> meals.sumOf { it.calories } }
    }
    val dayLabelsByDate = remember(daysList) {
        val dayFormat = CalendarDayFormatter.get()!!
        daysList.associateWith { dayStr ->
            dayFormat.format(SessionManager.parseDateString(dayStr))
        }
    }

    if (MaterialTheme.isNothingOs) {
        NothingDialogContainer(
            onDismissRequest = onDismiss,
            title = "CRONOLOGIA CALENDARIO",
            subtitle = "ULTIMI 28 GIORNI"
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                modifier = Modifier.fillMaxWidth().height(250.dp),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
            ) {
                items(
                    count = daysList.size,
                    key = { index -> daysList[index] },
                    contentType = { "calendar_day" }
                ) { index ->
                    val dayStr = daysList[index]
                    val cals = dailyCaloriesByDate[dayStr] ?: 0
                    val isReachedFixed = cals > 0 && cals <= dailyTarget.targetCalories
                    val isOverTarget = cals > dailyTarget.targetCalories
                    val dayLabel = dayLabelsByDate[dayStr] ?: dayStr.takeLast(2)
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                when {
                                    isReachedFixed -> NothingTextDisplay
                                    isOverTarget -> NothingRedSubtle
                                    else -> NothingSurfaceRaised
                                }
                            )
                            .border(
                                1.dp,
                                if (isOverTarget) NothingRed else if (isReachedFixed) NothingTextDisplay else NothingBorder,
                                RoundedCornerShape(4.dp)
                            )
                            .clickable { onDateSelected(dayStr) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            dayLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = NothingMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ).tabular,
                            color = when {
                                isReachedFixed -> NothingBlack
                                isOverTarget -> NothingRed
                                else -> NothingTextSecondary
                            }
                        )
                    }
                }
            }
        }
        return
    }

    val innerRadius = dialogInnerRadius()
    CurtainModalOverlay(
        onDismissRequest = onDismiss,
        fromBottom = true
    ) { dismissWithAnimation ->
        DialogCardSurface(modifier = Modifier.padding(AppSpacing.Default)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppSpacing.Medium),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
            ) {
                Text(
                    "CRONOLOGIA CALENDARIO",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(7),
                    modifier = Modifier.fillMaxWidth().height(250.dp),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
                ) {
                    items(
                        count = daysList.size,
                        key = { index -> daysList[index] },
                        contentType = { "calendar_day" }
                    ) { index ->
                        val dayStr = daysList[index]
                        val cals = dailyCaloriesByDate[dayStr] ?: 0
                        val isReachedFixed = cals > 0 && cals <= dailyTarget.targetCalories
                        val dayLabel = dayLabelsByDate[dayStr] ?: dayStr.takeLast(2)
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(CircleShape)
                                .background(if (isReachedFixed) MaterialTheme.colorScheme.primary else dialogInnerSurfaceColor())
                                .clickable { onDateSelected(dayStr) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                dayLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold).tabular,
                                color = if (isReachedFixed) MaterialTheme.colorScheme.onPrimary else dialogTextSecondaryColor()
                            )
                        }
                    }
                }

                Button(
                    onClick = dismissWithAnimation,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(innerRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = dialogInnerSurfaceColor(),
                        contentColor = dialogTextPrimaryColor()
                    )
                ) {
                    Text("CHIUDI", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

