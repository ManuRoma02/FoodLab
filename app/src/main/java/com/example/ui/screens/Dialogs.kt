package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.ui.theme.FoodLabMiniMacroPill
import com.example.ui.theme.FoodLabPalette
import com.example.ui.theme.FoodLabSheetHandle
import com.example.ui.theme.tintedSurfaceColor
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
import com.example.ui.theme.formatItalianInt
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
    showHandle: Boolean = false,
    content: @Composable () -> Unit
) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val shape = if (isNeo) RoundedCornerShape(12.dp) else RoundedCornerShape(24.dp)
    val border = when {
        isNeo -> BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
        isBento -> BorderStroke(2.dp, BentoBorder)
        else -> BorderStroke(1.dp, FoodLabPalette.BorderSoft)
    }
    val containerColor = when {
        isNeo -> NeoBrutalSurface
        isBento -> BentoSurface
        else -> FoodLabPalette.CardElevated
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
        contentColor = Color.White,
        border = border
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (showHandle) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, bottom = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    FoodLabSheetHandle()
                }
            }
            content()
        }
    }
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
    else -> FoodLabPalette.CardLow
}

@Composable
private fun dialogTextPrimaryColor(): Color = when {
    MaterialTheme.isBentoCraft -> BentoCocoa
    else -> Color.White
}

@Composable
private fun dialogTextSecondaryColor(): Color = when {
    MaterialTheme.isBentoCraft -> BentoCocoa.copy(alpha = 0.72f)
    else -> FoodLabPalette.TextMuted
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
            modifier = Modifier.padding(AppSpacing.Default)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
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
        }
        return
    }

    val innerRadius = dialogInnerRadius()
    CurtainModalOverlay(
        onDismissRequest = onDismiss,
        fromBottom = true,
        contentAlignment = Alignment.Center
    ) { dismissWithAnimation ->
        DialogCardSurface(
            modifier = Modifier.padding(AppSpacing.Default)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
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
                            .defaultMinSize(minHeight = 48.dp)
                            .applePressEffect(pressedScale = 0.97f),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FoodLabPalette.Emerald,
                            contentColor = Color.Black
                        )
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(AppSpacing.Tight))
                        Text("Scansiona con fotocamera", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }

                    Text(
                        text = "Oppure inserisci codice",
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
                        label = { Text("Codice a barre") },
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

@OptIn(ExperimentalLayoutApi::class)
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
            modifier = Modifier.padding(AppSpacing.Default)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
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
        }
        return
    }

    val innerRadius = dialogInnerRadius()
    CurtainModalOverlay(
        onDismissRequest = onDismiss,
        fromBottom = true,
        contentAlignment = Alignment.Center
    ) { dismissWithAnimation ->
        fun adjustWeight(delta: Float) {
            val base = parsedWeight ?: 70f
            val updated = (base + delta).coerceIn(20f, 400f)
            newWeight = String.format(java.util.Locale.US, "%.1f", updated)
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }

        DialogCardSurface(
            modifier = Modifier.padding(horizontal = AppSpacing.Tight),
            accentColor = FoodLabPalette.Emerald
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Registra peso",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White
                    )
                    Text(
                        text = if (showWeightError) "Inserisci un valore tra 20 e 400 kg" else "Aggiorna il tuo peso giornaliero",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (showWeightError) MaterialTheme.colorScheme.error else FoodLabPalette.TextMuted
                    )
                }

                // Prominent centered tabular weight input card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(FoodLabPalette.CardLow)
                        .border(
                            1.dp,
                            when {
                                showWeightError -> MaterialTheme.colorScheme.error
                                isFocused -> FoodLabPalette.Emerald.copy(alpha = 0.65f)
                                else -> Color.White.copy(alpha = 0.08f)
                            },
                            RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    OutlinedTextField(
                        value = newWeight,
                        onValueChange = { newValue ->
                            val normalized = newValue.replace(',', '.').take(6)
                            if (normalized.isEmpty() || normalized.matches(WEIGHT_INPUT_REGEX)) {
                                newWeight = normalized
                            }
                        },
                        placeholder = {
                            Text(
                                "70.0",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ).tabular,
                                color = Color.White.copy(alpha = 0.25f)
                            )
                        },
                        suffix = {
                            Text(
                                "kg",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = FoodLabPalette.Emerald
                            )
                        },
                        textStyle = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        ).tabular,
                        isError = showWeightError,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            errorBorderColor = Color.Transparent,
                            cursorColor = FoodLabPalette.Emerald,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { submitWeight() }),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { translationX = shakeOffsetDp.value.dp.toPx() }
                            .onFocusChanged { handleFocusChange(it.isFocused) }
                    )
                }

                // Quick fine-tune pills
                val weightFontScale = LocalDensity.current.fontScale
                val quickWeightPills = listOf(-0.5f to "−0,5", -0.1f to "−0,1", 0.1f to "+0,1", 0.5f to "+0,5")
                if (weightFontScale >= 1.5f) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickWeightPills.forEach { (delta, label) ->
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 72.dp, minHeight = 48.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(
                                        if (delta > 0f) tintedSurfaceColor(FoodLabPalette.Emerald, FoodLabPalette.CardLow, 0.14f)
                                        else FoodLabPalette.CardLow
                                    )
                                    .border(
                                        1.dp,
                                        if (delta > 0f) FoodLabPalette.Emerald.copy(alpha = 0.28f)
                                        else Color.White.copy(alpha = 0.08f),
                                        RoundedCornerShape(999.dp)
                                    )
                                    .applePressEffect(pressedScale = 0.95f) { adjustWeight(delta) }
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ).tabular,
                                    color = if (delta > 0f) FoodLabPalette.Emerald else Color.White,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickWeightPills.forEach { (delta, label) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(
                                        if (delta > 0f) tintedSurfaceColor(FoodLabPalette.Emerald, FoodLabPalette.CardLow, 0.14f)
                                        else FoodLabPalette.CardLow
                                    )
                                    .border(
                                        1.dp,
                                        if (delta > 0f) FoodLabPalette.Emerald.copy(alpha = 0.28f)
                                        else Color.White.copy(alpha = 0.08f),
                                        RoundedCornerShape(999.dp)
                                    )
                                    .applePressEffect(pressedScale = 0.95f) { adjustWeight(delta) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ).tabular,
                                    color = if (delta > 0f) FoodLabPalette.Emerald else Color.White,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            soundManager.playSound("click")
                            dismissWithAnimation()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FoodLabPalette.CardLow,
                            contentColor = FoodLabPalette.TextMuted
                        ),
                        modifier = Modifier
                            .weight(0.8f)
                            .defaultMinSize(minHeight = 50.dp)
                            .applePressEffect(pressedScale = 0.97f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text("Annulla", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
                    }
                    Button(
                        onClick = { submitWeight() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FoodLabPalette.Emerald,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier
                            .weight(1.2f)
                            .defaultMinSize(minHeight = 50.dp)
                            .applePressEffect(pressedScale = 0.97f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text("Salva peso", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditMealEntryDialog(
    meal: MealEntry,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit,
    onDelete: () -> Unit,
    isFavorite: Boolean = false,
    onToggleFavorite: (() -> Unit)? = null,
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
            modifier = Modifier.padding(horizontal = AppSpacing.Micro, vertical = AppSpacing.Tight)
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

                NothingStatRow(label = "PROTEINE", value = String.format(Locale.ITALY, "%.1f", editedProtein), unit = "G", valueColor = MaterialTheme.macroColors.protein)
                NothingStatRow(label = "CARBOIDRATI", value = String.format(Locale.ITALY, "%.1f", editedCarbs), unit = "G", valueColor = MaterialTheme.macroColors.carbs)
                NothingStatRow(label = "GRASSI", value = String.format(Locale.ITALY, "%.1f", editedFat), unit = "G", valueColor = MaterialTheme.macroColors.fat, showDivider = false)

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
        fromBottom = true,
        contentAlignment = Alignment.Center
    ) { dismissWithAnimation ->
        DialogCardSurface(
            modifier = Modifier.padding(horizontal = AppSpacing.Micro, vertical = AppSpacing.Tight),
            accentColor = accent
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(AppSpacing.Medium),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
            ) {
                // 1. Header with Meal Pill, Favorite toggle & Close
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

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onToggleFavorite != null) {
                            Surface(
                                shape = CircleShape,
                                color = if (isFavorite) {
                                    tintedSurfaceColor(FoodLabPalette.ProteinGreen, innerSurface, 0.16f)
                                } else {
                                    innerSurface
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (isFavorite) FoodLabPalette.ProteinGreen.copy(alpha = 0.45f)
                                    else FoodLabPalette.BorderSoft
                                ),
                                modifier = Modifier
                                    .size(48.dp)
                                    .applePressEffect(pressedScale = 0.92f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        soundManager.playSound("click")
                                        onToggleFavorite()
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = if (isFavorite) "Rimuovi dai preferiti" else "Aggiungi ai preferiti",
                                        tint = if (isFavorite) FoodLabPalette.ProteinGreen else FoodLabPalette.TextMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = innerSurface,
                            modifier = Modifier
                                .size(48.dp)
                                .applePressEffect(onClick = dismissWithAnimation)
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
                        else -> BorderStroke(1.dp, FoodLabPalette.BorderSoft)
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
                                color = if (isNeo) NeoBrutalSurface else FoodLabPalette.CardDark,
                                border = if (isNeo) BorderStroke(2.dp, MaterialTheme.colorScheme.outline) else BorderStroke(1.dp, FoodLabPalette.BorderSoft),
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
                                    text = "${formatItalianInt(editedCalories)} kcal",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold).tabular,
                                    color = Color.White
                                )
                            }

                            Surface(
                                shape = CircleShape,
                                color = if (isNeo) NeoBrutalSurface else FoodLabPalette.CardDark,
                                border = if (isNeo) BorderStroke(2.dp, MaterialTheme.colorScheme.outline) else BorderStroke(1.dp, FoodLabPalette.BorderSoft),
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
                val dialogFontScale = LocalDensity.current.fontScale
                val chipShape = RoundedCornerShape(concentricCornerRadius(if (isNeo) NeoBrutalCornerRadiusCard else AppleCornerRadiusCard, AppSpacing.Default, if (isNeo) 2.dp else 0.dp))
                val chipBorder = if (isNeo) BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline) else BorderStroke(1.dp, FoodLabPalette.BorderSoft)
                if (dialogFontScale >= 1.4f) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                    ) {
                        QUICK_PILLS_APPLE.forEach { (label, delta) ->
                            Surface(
                                shape = chipShape,
                                color = innerSurface,
                                border = chipBorder,
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 68.dp, minHeight = 48.dp)
                                    .applePressEffect { updateGrams(editedQuantity + delta) }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = AppSpacing.Tight, horizontal = 12.dp)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold).tabular,
                                        color = if (delta > 0) accent else dialogTextSecondaryColor(),
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                    ) {
                        QUICK_PILLS_APPLE.forEach { (label, delta) ->
                            Surface(
                                shape = chipShape,
                                color = innerSurface,
                                border = chipBorder,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .applePressEffect { updateGrams(editedQuantity + delta) }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = AppSpacing.Tight, horizontal = AppSpacing.Micro)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold).tabular,
                                        color = if (delta > 0) accent else dialogTextSecondaryColor(),
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. Macro Breakdown Capsules
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    FoodLabMiniMacroPill(
                        text = "P ${String.format(Locale.ITALY, "%.1f", editedProtein)}g",
                        accentColor = FoodLabPalette.ProteinGreen,
                        modifier = Modifier.weight(1f)
                    )
                    FoodLabMiniMacroPill(
                        text = "C ${String.format(Locale.ITALY, "%.1f", editedCarbs)}g",
                        accentColor = FoodLabPalette.CarbsAmber,
                        modifier = Modifier.weight(1f)
                    )
                    FoodLabMiniMacroPill(
                        text = "F ${String.format(Locale.ITALY, "%.1f", editedFat)}g",
                        accentColor = FoodLabPalette.FatCyan,
                        modifier = Modifier.weight(1f)
                    )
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
                        unfocusedBorderColor = FoodLabPalette.BorderSoft,
                        focusedContainerColor = innerSurface,
                        unfocusedContainerColor = innerSurface,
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
                if (dialogFontScale >= 1.5f) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                    ) {
                        Button(
                            onClick = { submitEdit() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(innerRadius),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .applePressEffect()
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(AppSpacing.Tight))
                            Text(
                                "Salva modifiche",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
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
                            shape = chipShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .applePressEffect()
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(AppSpacing.Micro))
                            Text(
                                "Rimuovi",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else {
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
                            shape = chipShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(0.42f)
                                .defaultMinSize(minHeight = 48.dp)
                                .applePressEffect()
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(AppSpacing.Micro))
                            Text(
                                "Rimuovi",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = { submitEdit() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(innerRadius),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(0.58f)
                                .defaultMinSize(minHeight = 48.dp)
                                .applePressEffect()
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(AppSpacing.Tight))
                            Text(
                                "Salva modifiche",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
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
            subtitle = "OBIETTIVO ${formatItalianInt(stepGoal)}"
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
            ) {
                Text(
                    text = formatItalianInt(currentSteps),
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = NothingDisplayFontFamily,
                        fontWeight = FontWeight.Bold
                    ).tabular,
                    color = NothingTextDisplay
                )
                NothingStatRow(label = "TARGET GIORNALIERO", value = formatItalianInt(stepGoal), unit = "PASSI", showDivider = false)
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
        }
        return
    }

    val innerRadius = dialogInnerRadius()
    CurtainModalOverlay(
        onDismissRequest = onDismiss,
        fromBottom = true,
        contentAlignment = Alignment.Center
    ) { dismissWithAnimation ->
        DialogCardSurface(modifier = Modifier.padding(AppSpacing.Default)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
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
                            text = formatItalianInt(currentSteps),
                            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold).tabular,
                            color = dialogTextPrimaryColor()
                        )
                        Text(
                            text = "Obiettivo: ${formatItalianInt(stepGoal)} passi",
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

private val CalendarFullDateFormatter = ThreadLocal.withInitial {
    SimpleDateFormat("EEEE d MMMM", Locale.ITALIAN)
}

private val CalendarWeekdayHeaders = listOf("LUN", "MAR", "MER", "GIO", "VEN", "SAB", "DOM")

@Composable
fun CalendarDialog(
    viewModel: DashboardViewModel,
    onDismiss: () -> Unit,
    onDateSelected: (String) -> Unit
) {
    val allHistory by viewModel.allMealsHistory.collectAsStateWithLifecycle()
    val dailyTarget by viewModel.dailyTarget.collectAsStateWithLifecycle()
    val todayStr = remember { SessionManager.formatDate(Date()) }
    val calendarCells = remember(todayStr) {
        buildAlignedStreakCalendarCells(todayStr)
    }
    val dailyCaloriesByDate = remember(allHistory) {
        allHistory.groupBy { it.dateString }.mapValues { (_, meals) -> meals.sumOf { it.calories } }
    }
    val dayLabelsByDate = remember(calendarCells) {
        val dayFormat = CalendarDayFormatter.get()!!
        calendarCells.filterNotNull().associateWith { dayStr ->
            dayFormat.format(SessionManager.parseDateString(dayStr))
        }
    }
    val dayDescriptionsByDate = remember(calendarCells, dailyCaloriesByDate, dailyTarget.targetCalories) {
        val fullFmt = CalendarFullDateFormatter.get()!!
        calendarCells.filterNotNull().associateWith { dayStr ->
            val cals = dailyCaloriesByDate[dayStr] ?: 0
            val label = try {
                fullFmt.format(SessionManager.parseDateString(dayStr))
            } catch (_: Exception) {
                dayStr
            }
            val status = when {
                cals <= 0 -> "nessun pasto registrato"
                cals <= dailyTarget.targetCalories -> "${formatItalianInt(cals)} kcal, in target"
                else -> "${formatItalianInt(cals)} kcal, oltre target"
            }
            "$label: $status"
        }
    }

    if (MaterialTheme.isNothingOs) {
        NothingDialogContainer(
            onDismissRequest = onDismiss,
            title = "CRONOLOGIA CALENDARIO",
            subtitle = "ULTIMI 28 GIORNI"
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
                ) {
                    CalendarWeekdayHeaders.forEach { header ->
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                header,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = NothingMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = NothingTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                calendarCells.chunked(7).forEach { rowDates ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
                    ) {
                        rowDates.forEach { dayStr ->
                            if (dayStr == null) {
                                Spacer(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                )
                            } else {
                                val cals = dailyCaloriesByDate[dayStr] ?: 0
                                val isReachedFixed = cals > 0 && cals <= dailyTarget.targetCalories
                                val isOverTarget = cals > dailyTarget.targetCalories
                                val dayLabel = dayLabelsByDate[dayStr] ?: dayStr.takeLast(2)
                                val cellDesc = dayDescriptionsByDate[dayStr] ?: dayStr
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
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
                                        .semantics { contentDescription = cellDesc }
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
                }
            }
        }
        return
    }

    val innerRadius = dialogInnerRadius()
    CurtainModalOverlay(
        onDismissRequest = onDismiss,
        fromBottom = true,
        contentAlignment = Alignment.Center
    ) { dismissWithAnimation ->
        DialogCardSurface(modifier = Modifier.padding(AppSpacing.Default)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(AppSpacing.Medium),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
            ) {
                Text(
                    "CRONOLOGIA CALENDARIO",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
                    ) {
                        CalendarWeekdayHeaders.forEach { header ->
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    header,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = dialogTextSecondaryColor(),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    calendarCells.chunked(7).forEach { rowDates ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
                        ) {
                            rowDates.forEach { dayStr ->
                                if (dayStr == null) {
                                    Spacer(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                    )
                                } else {
                                    val cals = dailyCaloriesByDate[dayStr] ?: 0
                                    val isReachedFixed = cals > 0 && cals <= dailyTarget.targetCalories
                                    val dayLabel = dayLabelsByDate[dayStr] ?: dayStr.takeLast(2)
                                    val cellDesc = dayDescriptionsByDate[dayStr] ?: dayStr
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(CircleShape)
                                            .background(if (isReachedFixed) FoodLabPalette.Emerald else dialogInnerSurfaceColor())
                                            .semantics { contentDescription = cellDesc }
                                            .clickable { onDateSelected(dayStr) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            dayLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold).tabular,
                                            color = if (isReachedFixed) Color.Black else dialogTextSecondaryColor()
                                        )
                                    }
                                }
                            }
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

