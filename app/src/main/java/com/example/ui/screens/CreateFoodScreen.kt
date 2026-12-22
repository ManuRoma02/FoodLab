package com.example.ui.screens

import com.example.data.BarcodeLookupResult
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.FoodSearchViewModel
import com.example.ui.foundation.AppleSprings
import com.example.ui.foundation.animatorDurationScale
import com.example.ui.foundation.safeBottomInsetPadding
import com.example.ui.foundation.swipeToDismissCurtain
import com.example.ui.theme.AppSpacing
import com.example.ui.theme.AppleCornerRadiusCard
import com.example.ui.theme.BentoCraftCornerRadiusCard
import com.example.ui.theme.NeoBrutalCornerRadiusCard
import com.example.ui.theme.NothingMonoFontFamily
import com.example.ui.theme.NothingPillButton
import com.example.ui.theme.NothingScreenTopBar
import com.example.ui.theme.NothingSegmentedControl
import com.example.ui.theme.NothingTextField
import com.example.ui.theme.concentricCornerRadius
import com.example.ui.theme.isBentoCraft
import com.example.ui.theme.isNeoBrutalist
import com.example.ui.theme.isNothingOs
import com.example.ui.theme.tabular
import com.example.util.LocalSoundManager
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class FoodInputMode {
    PER_100G,
    TOTAL_DISH
}

private val PortionsListSaver = listSaver<List<Pair<String, Float>>, Any>(
    save = { list ->
        buildList(list.size * 2) {
            list.forEach { (portionName, weight) ->
                add(portionName)
                add(weight)
            }
        }
    },
    restore = { restored ->
        buildList(restored.size / 2) {
            var index = 0
            while (index + 1 < restored.size) {
                val portionName = restored[index] as? String
                val weight = restored[index + 1] as? Float
                if (portionName != null && weight != null) {
                    add(portionName to weight)
                }
                index += 2
            }
        }
    }
)

@Composable
fun CreateFoodScreen(
    viewModel: FoodSearchViewModel, 
    onNavigateBack: () -> Unit,
    initialBarcode: String = "",
    initialName: String = ""
) {
    val soundManager = LocalSoundManager.current
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val motionAllowed = animatorDurationScale() > 0f

    var inputMode by rememberSaveable { mutableStateOf(FoodInputMode.PER_100G) }

    var name by rememberSaveable(initialName) { mutableStateOf(initialName) }
    var brand by rememberSaveable { mutableStateOf("") }
    var barcodeText by rememberSaveable(initialBarcode) { mutableStateOf(initialBarcode) }
    var isBarcodeSearching by remember { mutableStateOf(false) }
    var barcodeStatusMessage by rememberSaveable { mutableStateOf<String?>(null) }

    // Direct per-100g values
    var caloriesText by rememberSaveable { mutableStateOf("") }
    var proteinText by rememberSaveable { mutableStateOf("") }
    var carbsText by rememberSaveable { mutableStateOf("") }
    var fatText by rememberSaveable { mutableStateOf("") }

    // Total Dish values
    var totalWeightText by rememberSaveable { mutableStateOf("") }
    var totalCaloriesText by rememberSaveable { mutableStateOf("") }
    var totalProteinText by rememberSaveable { mutableStateOf("") }
    var totalCarbsText by rememberSaveable { mutableStateOf("") }
    var totalFatText by rememberSaveable { mutableStateOf("") }

    var portionsList by rememberSaveable(stateSaver = PortionsListSaver) {
        mutableStateOf(listOf<Pair<String, Float>>())
    }
    var portionNameInput by rememberSaveable { mutableStateOf("") }
    var portionWeightInput by rememberSaveable { mutableStateOf("") }

    var submitAttempted by rememberSaveable { mutableStateOf(false) }
    var shakeTrigger by remember { mutableIntStateOf(0) }
    var isSaving by remember { mutableStateOf(false) }

    val handleBarcodeLookup: (String) -> Unit = remember(viewModel, scope) {
        { code: String ->
            val cleanCode = code.filter { it.isDigit() }
            if (cleanCode.isNotBlank()) {
                barcodeText = cleanCode
                isBarcodeSearching = true
                barcodeStatusMessage = "Ricerca in corso per barcode: $cleanCode..."
                scope.launch {
                    when (val result = viewModel.fetchProductByBarcode(cleanCode)) {
                        is BarcodeLookupResult.Success -> {
                            val food = result.food
                            name = food.name
                            brand = food.brand
                            caloriesText = food.caloriesPer100g.toString()
                            proteinText = String.format(java.util.Locale.US, "%.1f", food.proteinPer100g)
                            carbsText = String.format(java.util.Locale.US, "%.1f", food.carbsPer100g)
                            fatText = String.format(java.util.Locale.US, "%.1f", food.fatPer100g)
                            inputMode = FoodInputMode.PER_100G
                            barcodeStatusMessage = "✅ Prodotto trovato: ${food.name} (${food.brand})"
                        }
                        BarcodeLookupResult.NotFound -> {
                            barcodeStatusMessage = "⚠️ Nessun alimento trovato per $cleanCode. Inserisci i valori manualmente."
                        }
                        is BarcodeLookupResult.NetworkError -> {
                            barcodeStatusMessage = "❌ Errore di rete. Compila manualmente i valori nutrizionali."
                        }
                    }
                    isBarcodeSearching = false
                }
            }
        }
    }

    fun startQrScanner() {
        soundManager.playSound("click")
        try {
            val options = GmsBarcodeScannerOptions.Builder()
                .setBarcodeFormats(
                    Barcode.FORMAT_QR_CODE,
                    Barcode.FORMAT_EAN_13,
                    Barcode.FORMAT_EAN_8,
                    Barcode.FORMAT_UPC_A,
                    Barcode.FORMAT_UPC_E,
                    Barcode.FORMAT_CODE_128
                )
                .enableAutoZoom()
                .build()
            val scanner = GmsBarcodeScanning.getClient(context, options)
            scanner.startScan()
                .addOnSuccessListener { barcode ->
                    barcode.rawValue?.let { rawCode ->
                        handleBarcodeLookup(rawCode)
                    }
                }
                .addOnFailureListener {
                    barcodeStatusMessage = "Scansione annullata o non supportata su questo dispositivo."
                }
        } catch (e: Exception) {
            barcodeStatusMessage = "Compila manualmente il codice a barre."
        }
    }

    // Calculated values normalized per 100g
    val finalWeight = totalWeightText.toFloatOrNull() ?: 0f
    val ratio100g = if (finalWeight > 0) 100f / finalWeight else 0f

    val finalCaloriesPer100g = if (inputMode == FoodInputMode.PER_100G) {
        caloriesText.toFloatOrNull()?.roundToInt() ?: 0
    } else {
        ((totalCaloriesText.toFloatOrNull() ?: 0f) * ratio100g).roundToInt()
    }

    val finalProteinPer100g = if (inputMode == FoodInputMode.PER_100G) {
        proteinText.toFloatOrNull()?.coerceAtLeast(0f) ?: 0f
    } else {
        ((totalProteinText.toFloatOrNull() ?: 0f) * ratio100g).coerceAtLeast(0f)
    }

    val finalCarbsPer100g = if (inputMode == FoodInputMode.PER_100G) {
        carbsText.toFloatOrNull()?.coerceAtLeast(0f) ?: 0f
    } else {
        ((totalCarbsText.toFloatOrNull() ?: 0f) * ratio100g).coerceAtLeast(0f)
    }

    val finalFatPer100g = if (inputMode == FoodInputMode.PER_100G) {
        fatText.toFloatOrNull()?.coerceAtLeast(0f) ?: 0f
    } else {
        ((totalFatText.toFloatOrNull() ?: 0f) * ratio100g).coerceAtLeast(0f)
    }

    // Input Validation Logic
    val isNameValid = name.trim().isNotBlank() && name.length <= 160
    val nameErrorMessage = when {
        name.trim().isBlank() -> "Il nome del cibo è obbligatorio"
        name.length > 160 -> "Massimo 160 caratteri"
        else -> null
    }

    // Per 100g field errors
    val caloriesVal = caloriesText.toIntOrNull()
    val calError = if (inputMode == FoodInputMode.PER_100G) {
        when {
            caloriesText.isBlank() -> "Inserisci le calorie (0 - 900 kcal)"
            caloriesVal == null || caloriesVal !in 0..900 -> "Valore non valido (0 - 900 kcal)"
            else -> null
        }
    } else null

    val proteinVal = proteinText.toFloatOrNull()
    val proteinError = if (inputMode == FoodInputMode.PER_100G) {
        when {
            proteinText.isBlank() -> "Inserisci un valore tra 0 e 100g"
            proteinVal == null || proteinVal !in 0f..100f -> "Inserisci un valore tra 0 e 100g"
            else -> null
        }
    } else null

    val carbsVal = carbsText.toFloatOrNull()
    val carbsError = if (inputMode == FoodInputMode.PER_100G) {
        when {
            carbsText.isBlank() -> "Inserisci un valore tra 0 e 100g"
            carbsVal == null || carbsVal !in 0f..100f -> "Inserisci un valore tra 0 e 100g"
            else -> null
        }
    } else null

    val fatVal = fatText.toFloatOrNull()
    val fatError = if (inputMode == FoodInputMode.PER_100G) {
        when {
            fatText.isBlank() -> "Inserisci un valore tra 0 e 100g"
            fatVal == null || fatVal !in 0f..100f -> "Inserisci un valore tra 0 e 100g"
            else -> null
        }
    } else null

    // Total dish field errors
    val totalWeightVal = totalWeightText.toFloatOrNull()
    val totalWeightError = if (inputMode == FoodInputMode.TOTAL_DISH) {
        when {
            totalWeightText.isBlank() -> "Il peso dev'essere maggiore di 0g"
            totalWeightVal == null || totalWeightVal <= 0f -> "Il peso dev'essere maggiore di 0g"
            else -> null
        }
    } else null

    val totalCalVal = totalCaloriesText.toIntOrNull()
    val totalCalError = if (inputMode == FoodInputMode.TOTAL_DISH) {
        when {
            totalCaloriesText.isBlank() -> "Inserisci calorie non negative"
            totalCalVal == null || totalCalVal < 0 -> "Inserisci calorie non negative"
            else -> null
        }
    } else null

    val totalProVal = totalProteinText.toFloatOrNull()
    val totalProError = if (inputMode == FoodInputMode.TOTAL_DISH) {
        when {
            totalProteinText.isBlank() -> "Inserisci un valore non negativo"
            totalProVal == null || totalProVal < 0f -> "Inserisci un valore non negativo"
            else -> null
        }
    } else null

    val totalCarbsVal = totalCarbsText.toFloatOrNull()
    val totalCarbsError = if (inputMode == FoodInputMode.TOTAL_DISH) {
        when {
            totalCarbsText.isBlank() -> "Inserisci un valore non negativo"
            totalCarbsVal == null || totalCarbsVal < 0f -> "Inserisci un valore non negativo"
            else -> null
        }
    } else null

    val totalFatVal = totalFatText.toFloatOrNull()
    val totalFatError = if (inputMode == FoodInputMode.TOTAL_DISH) {
        when {
            totalFatText.isBlank() -> "Inserisci un valore non negativo"
            totalFatVal == null || totalFatVal < 0f -> "Inserisci un valore non negativo"
            else -> null
        }
    } else null

    val isCaloriesValid = if (inputMode == FoodInputMode.PER_100G) {
        caloriesText.isNotBlank() && caloriesVal != null && caloriesVal in 0..900
    } else {
        totalCaloriesText.isNotBlank() && totalCalVal != null && totalCalVal >= 0
    }

    val isProteinValid = if (inputMode == FoodInputMode.PER_100G) {
        proteinText.isNotBlank() && proteinVal != null && proteinVal in 0f..100f
    } else {
        totalProteinText.isNotBlank() && totalProVal != null && totalProVal >= 0f
    }

    val isCarbsValid = if (inputMode == FoodInputMode.PER_100G) {
        carbsText.isNotBlank() && carbsVal != null && carbsVal in 0f..100f
    } else {
        totalCarbsText.isNotBlank() && totalCarbsVal != null && totalCarbsVal >= 0f
    }

    val isFatValid = if (inputMode == FoodInputMode.PER_100G) {
        fatText.isNotBlank() && fatVal != null && fatVal in 0f..100f
    } else {
        totalFatText.isNotBlank() && totalFatVal != null && totalFatVal >= 0f
    }

    val isWeightValid = inputMode == FoodInputMode.PER_100G || (totalWeightText.isNotBlank() && totalWeightVal != null && totalWeightVal > 0f)

    val canSave = isNameValid && isCaloriesValid && isProteinValid && isCarbsValid && isFatValid && isWeightValid &&
            finalCaloriesPer100g in 0..900 &&
            finalProteinPer100g.isFinite() && finalProteinPer100g in 0f..100f &&
            finalCarbsPer100g.isFinite() && finalCarbsPer100g in 0f..100f &&
            finalFatPer100g.isFinite() && finalFatPer100g in 0f..100f

    fun triggerSaveOrShake() {
        focusManager.clearFocus()
        if (!canSave) {
            submitAttempted = true
            shakeTrigger++
            return
        }
        if (isSaving) return
        isSaving = true
        val finalPortions = if (inputMode == FoodInputMode.TOTAL_DISH && finalWeight > 0 && portionsList.none { it.second == finalWeight }) {
            portionsList + ("Whole Portion" to finalWeight)
        } else portionsList

        viewModel.createFood(
            name.trim(),
            brand.trim(),
            finalCaloriesPer100g,
            finalProteinPer100g,
            finalCarbsPer100g,
            finalFatPer100g,
            finalPortions,
            barcodeText.trim()
        )
        soundManager.playSound("coin")
        android.widget.Toast.makeText(context, "${name.trim()} salvato nei tuoi alimenti", android.widget.Toast.LENGTH_SHORT).show()
        onNavigateBack()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeBottomInsetPadding(includeIme = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(AppSpacing.Default)
                .padding(bottom = AppSpacing.Medium),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
        ) {
            val isNothing = MaterialTheme.isNothingOs
            val isNeo = MaterialTheme.isNeoBrutalist
            val isBento = MaterialTheme.isBentoCraft
            val sectionInnerRadius = concentricCornerRadius(
                outerRadius = when {
                    isNeo -> NeoBrutalCornerRadiusCard
                    isBento -> BentoCraftCornerRadiusCard
                    else -> AppleCornerRadiusCard
                },
                padding = AppSpacing.Default,
                borderWidth = if (isNeo || isBento) 2.dp else 0.dp
            )
            if (isNothing) {
                NothingScreenTopBar(
                    title = "Crea Cibo",
                    subtitle = "CUSTOM · MACRO CALCULATOR",
                    onBackClick = {
                        soundManager.playSound("click")
                        onNavigateBack()
                    }
                )
            } else {
                FoodLabScreenHeader(
                    title = "Crea Cibo",
                    subtitle = "Cibo personalizzato & calcolatore macro",
                    onBack = {
                        soundManager.playSound("click")
                        onNavigateBack()
                    }
                )
            }

            // QR & Barcode Scan Card
            FoodLabSectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "BARCODE / QR CODE",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = if (isNothing) NothingMonoFontFamily else null,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = if (isNothing) 0.8.sp else 0.3.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (isNothing) {
                        NothingPillButton(
                            text = "SCAN BARCODE",
                            onClick = { startQrScanner() },
                            isPrimary = true,
                            minHeight = 48.dp
                        )
                    } else {
                        Button(
                            onClick = { startQrScanner() },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .applePressEffect(pressedScale = 0.97f),
                            shape = RoundedCornerShape(sectionInnerRadius),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan QR", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(AppSpacing.Tight))
                            Text("SCAN BARCODE", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.weight(1f)) {
                        FoodLabTextField(
                            value = barcodeText,
                            onValueChange = { barcodeText = it.filter { c -> c.isDigit() } },
                            label = "Barcode / QR (Opzionale)",
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Search,
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    focusManager.clearFocus()
                                    handleBarcodeLookup(barcodeText)
                                }
                            )
                        )
                    }
                    IconButton(
                        onClick = { handleBarcodeLookup(barcodeText) },
                        modifier = Modifier
                            .size(48.dp)
                            .applePressEffect(pressedScale = 0.97f),
                        enabled = barcodeText.isNotBlank() && !isBarcodeSearching
                    ) {
                        if (isBarcodeSearching) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Search, contentDescription = "Search Barcode", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                barcodeStatusMessage?.let { status ->
                    Text(
                        text = status,
                        style = MaterialTheme.typography.bodySmall.tabular,
                        color = if (status.startsWith("✅")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Input Mode Selector Card
            FoodLabSectionCard {
                    Text(
                        "MODALITÀ CALCOLO",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = if (MaterialTheme.isNothingOs) NothingMonoFontFamily else null,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = if (MaterialTheme.isNothingOs) 0.8.sp else 0.3.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (MaterialTheme.isNothingOs) {
                        NothingSegmentedControl(
                            options = listOf("PER 100G", "TOTALE AUTO-100G"),
                            selectedIndex = if (inputMode == FoodInputMode.PER_100G) 0 else 1,
                            onSelect = { idx ->
                                soundManager.playSound("click")
                                inputMode = if (idx == 0) FoodInputMode.PER_100G else FoodInputMode.TOTAL_DISH
                            }
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(sectionInnerRadius))
                                    .background(if (inputMode == FoodInputMode.PER_100G) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .applePressEffect(pressedScale = 0.97f) {
                                        soundManager.playSound("click")
                                        inputMode = FoodInputMode.PER_100G
                                    }
                                    .padding(vertical = AppSpacing.ButtonVertical),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Per 100g",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (inputMode == FoodInputMode.PER_100G) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(sectionInnerRadius))
                                    .background(if (inputMode == FoodInputMode.TOTAL_DISH) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .applePressEffect(pressedScale = 0.97f) {
                                        soundManager.playSound("click")
                                        inputMode = FoodInputMode.TOTAL_DISH
                                    }
                                    .padding(vertical = AppSpacing.ButtonVertical),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Porzione Totale & Auto-100g",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (inputMode == FoodInputMode.TOTAL_DISH) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

            // Dish Info Card
            FoodLabSectionCard {
                Text("INFORMAZIONI CIBO", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp), color = MaterialTheme.colorScheme.onSurface)
                FoodLabTextField(
                    value = name,
                    onValueChange = { name = it.take(160) },
                    label = "Nome cibo (obbligatorio, es. Pasta alla Carbonara)",
                    isError = nameErrorMessage != null,
                    errorMessage = nameErrorMessage,
                    showErrorOnBlurOrSubmit = true,
                    submitAttempted = submitAttempted,
                    shakeTrigger = shakeTrigger
                )
                FoodLabTextField(
                    value = brand,
                    onValueChange = { brand = it.take(160) },
                    label = "Marca o fonte (Opzionale)"
                )
            }

            // Nutrition Entry Card
            FoodLabSectionCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (inputMode == FoodInputMode.PER_100G) "VALORI PER 100G" else "VALORI TOTALE PORZIONE",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        if (inputMode == FoodInputMode.PER_100G) "DIRETTO" else "CALCOLATO AUTO",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (inputMode == FoodInputMode.PER_100G) {
                    FoodLabTextField(
                        value = caloriesText,
                        onValueChange = { caloriesText = it.filter { c -> c.isDigit() } },
                        label = "Calorie (kcal / 100g)",
                        keyboardType = KeyboardType.Number,
                        isError = calError != null,
                        errorMessage = calError,
                        showErrorOnBlurOrSubmit = true,
                        submitAttempted = submitAttempted,
                        shakeTrigger = shakeTrigger
                    )
                    FoodLabTextField(
                        value = carbsText,
                        onValueChange = { carbsText = sanitizeDecimalInput(it) },
                        label = "Carboidrati (g / 100g)",
                        keyboardType = KeyboardType.Decimal,
                        isError = carbsError != null,
                        errorMessage = carbsError,
                        showErrorOnBlurOrSubmit = true,
                        submitAttempted = submitAttempted,
                        shakeTrigger = shakeTrigger
                    )
                    FoodLabTextField(
                        value = proteinText,
                        onValueChange = { proteinText = sanitizeDecimalInput(it) },
                        label = "Proteine (g / 100g)",
                        keyboardType = KeyboardType.Decimal,
                        isError = proteinError != null,
                        errorMessage = proteinError,
                        showErrorOnBlurOrSubmit = true,
                        submitAttempted = submitAttempted,
                        shakeTrigger = shakeTrigger
                    )
                    FoodLabTextField(
                        value = fatText,
                        onValueChange = { fatText = sanitizeDecimalInput(it) },
                        label = "Grassi (g / 100g)",
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done,
                        keyboardActions = KeyboardActions(onDone = { triggerSaveOrShake() }),
                        isError = fatError != null,
                        errorMessage = fatError,
                        showErrorOnBlurOrSubmit = true,
                        submitAttempted = submitAttempted,
                        shakeTrigger = shakeTrigger
                    )
                } else {
                    FoodLabTextField(
                        value = totalWeightText,
                        onValueChange = { totalWeightText = sanitizeDecimalInput(it) },
                        label = "Peso Totale Cibo (g)",
                        keyboardType = KeyboardType.Decimal,
                        isError = totalWeightError != null,
                        errorMessage = totalWeightError,
                        showErrorOnBlurOrSubmit = true,
                        submitAttempted = submitAttempted,
                        shakeTrigger = shakeTrigger
                    )
                    FoodLabTextField(
                        value = totalCaloriesText,
                        onValueChange = { totalCaloriesText = it.filter { c -> c.isDigit() } },
                        label = "Calorie Totali Cibo (kcal)",
                        keyboardType = KeyboardType.Number,
                        isError = totalCalError != null,
                        errorMessage = totalCalError,
                        showErrorOnBlurOrSubmit = true,
                        submitAttempted = submitAttempted,
                        shakeTrigger = shakeTrigger
                    )
                    FoodLabTextField(
                        value = totalCarbsText,
                        onValueChange = { totalCarbsText = sanitizeDecimalInput(it) },
                        label = "Carboidrati Totali Cibo (g)",
                        keyboardType = KeyboardType.Decimal,
                        isError = totalCarbsError != null,
                        errorMessage = totalCarbsError,
                        showErrorOnBlurOrSubmit = true,
                        submitAttempted = submitAttempted,
                        shakeTrigger = shakeTrigger
                    )
                    FoodLabTextField(
                        value = totalProteinText,
                        onValueChange = { totalProteinText = sanitizeDecimalInput(it) },
                        label = "Proteine Totali Cibo (g)",
                        keyboardType = KeyboardType.Decimal,
                        isError = totalProError != null,
                        errorMessage = totalProError,
                        showErrorOnBlurOrSubmit = true,
                        submitAttempted = submitAttempted,
                        shakeTrigger = shakeTrigger
                    )
                    FoodLabTextField(
                        value = totalFatText,
                        onValueChange = { totalFatText = sanitizeDecimalInput(it) },
                        label = "Grassi Totali Cibo (g)",
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done,
                        keyboardActions = KeyboardActions(onDone = { triggerSaveOrShake() }),
                        isError = totalFatError != null,
                        errorMessage = totalFatError,
                        showErrorOnBlurOrSubmit = true,
                        submitAttempted = submitAttempted,
                        shakeTrigger = shakeTrigger
                    )
                }

                // Live Normalized Per-100g Preview Card
                MacroPreviewCard(
                    calories = finalCaloriesPer100g,
                    protein = finalProteinPer100g,
                    carbs = finalCarbsPer100g,
                    fat = finalFatPer100g,
                    accent = MaterialTheme.colorScheme.primary,
                    subtitle = if (inputMode == FoodInputMode.TOTAL_DISH && finalWeight > 0) "Valori ricalcolati per 100g" else "Valori normalizzati per 100g"
                )
            }

            // Custom Portions Card
            FoodLabSectionCard {
                Text("PORZIONI PERSONALIZZATE", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp), color = MaterialTheme.colorScheme.onSurface)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
                    Box(modifier = Modifier.weight(1f)) {
                        FoodLabTextField(
                            value = portionNameInput,
                            onValueChange = { portionNameInput = it.take(60) },
                            label = "Nome (es. Scodella)"
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        FoodLabTextField(
                            value = portionWeightInput,
                            onValueChange = { portionWeightInput = sanitizeDecimalInput(it) },
                            label = "Peso (g)",
                            keyboardType = KeyboardType.Decimal
                        )
                    }
                }

                val canAddPortion = portionNameInput.isNotBlank() && (portionWeightInput.toFloatOrNull() ?: 0f) in 0.1f..5000f
                if (MaterialTheme.isNothingOs) {
                    NothingPillButton(
                        text = "+ AGGIUNGI PORZIONE",
                        onClick = {
                            val w = portionWeightInput.toFloatOrNull() ?: 0f
                            portionsList = portionsList + (portionNameInput.trim() to w)
                            portionNameInput = ""
                            portionWeightInput = ""
                        },
                        enabled = canAddPortion,
                        isPrimary = false,
                        modifier = Modifier.fillMaxWidth(),
                        minHeight = 48.dp
                    )
                } else {
                    Button(
                        onClick = {
                            val w = portionWeightInput.toFloatOrNull() ?: 0f
                            portionsList = portionsList + (portionNameInput.trim() to w)
                            portionNameInput = ""
                            portionWeightInput = ""
                        },
                        enabled = canAddPortion,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .applePressEffect(pressedScale = 0.97f),
                        shape = RoundedCornerShape(sectionInnerRadius)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Aggiungi porzione", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(AppSpacing.Tight))
                        Text("+ Aggiungi Porzione", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                    }
                }

                if (portionsList.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
                        portionsList.forEachIndexed { index, pair ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(sectionInnerRadius))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${pair.first} (${pair.second.toInt()}g)",
                                    style = MaterialTheme.typography.bodyMedium.tabular,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { portionsList = portionsList.filterIndexed { i, _ -> i != index } },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Elimina", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Validation Helper Banner if incomplete (swipe up to dismiss)
            val validationMessage = when {
                name.trim().isBlank() -> "Inserisci un nome valido per il cibo."
                inputMode == FoodInputMode.TOTAL_DISH && (totalWeightText.toFloatOrNull() ?: 0f) <= 0f -> "Inserisci un peso totale maggiore di 0g."
                !isCaloriesValid || !isProteinValid || !isCarbsValid || !isFatValid -> "Inserisci valori numerici non negativi per calorie e macronutrienti."
                else -> "Controlla che i valori inseriti siano validi per poter salvare."
            }
            var isValidationBannerDismissed by remember(validationMessage, shakeTrigger) { mutableStateOf(false) }
            AnimatedVisibility(
                visible = !canSave && !isValidationBannerDismissed,
                enter = if (motionAllowed) {
                    fadeIn(tween(180, easing = AppleSprings.EaseOut)) + expandVertically(animationSpec = AppleSprings.DefaultSize)
                } else EnterTransition.None,
                exit = if (motionAllowed) {
                    fadeOut(tween(120, easing = AppleSprings.EaseOut)) + shrinkVertically(animationSpec = AppleSprings.DefaultSize)
                } else ExitTransition.None
            ) {
                Surface(
                    shape = RoundedCornerShape(sectionInnerRadius),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(animationSpec = AppleSprings.DefaultSize)
                        .swipeToDismissCurtain(
                            fromBottom = false,
                            enabled = !isValidationBannerDismissed,
                            onDismiss = { isValidationBannerDismissed = true }
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(AppSpacing.Default),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = validationMessage,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            // Save Action Button (with tap-to-shake validation feedback when incomplete)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (!canSave && !isSaving) {
                            Modifier.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                focusManager.clearFocus()
                                submitAttempted = true
                                shakeTrigger++
                            }
                        } else Modifier
                    )
            ) {
                if (MaterialTheme.isNothingOs) {
                    NothingPillButton(
                        text = if (isSaving) "SALVATAGGIO..." else "SALVA CIBO",
                        onClick = { triggerSaveOrShake() },
                        enabled = canSave && !isSaving,
                        isPrimary = true,
                        modifier = Modifier.fillMaxWidth(),
                        minHeight = 50.dp
                    )
                } else {
                    Button(
                        onClick = { triggerSaveOrShake() },
                        enabled = canSave && !isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 50.dp)
                            .applePressEffect(pressedScale = 0.97f),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Salva", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(AppSpacing.Tight))
                        Text(
                            text = if (isSaving) "SALVATAGGIO..." else "SALVA CIBO",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

private fun sanitizeDecimalInput(value: String): String {
    val replaced = value.replace(',', '.')
    val sb = StringBuilder()
    var dotCount = 0
    for (ch in replaced) {
        if (ch.isDigit()) {
            sb.append(ch)
        } else if (ch == '.' && dotCount == 0) {
            sb.append('.')
            dotCount++
        }
    }
    return sb.toString().take(7)
}

@Composable
fun FoodLabTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Next,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    isError: Boolean = false,
    errorMessage: String? = null,
    showErrorOnBlurOrSubmit: Boolean = false,
    submitAttempted: Boolean = false,
    shakeTrigger: Int = 0
) {
    var wasFocused by remember { mutableStateOf(false) }
    var hasBlurred by rememberSaveable { mutableStateOf(false) }
    var isFocused by remember { mutableStateOf(false) }

    val effectiveError = if (showErrorOnBlurOrSubmit) {
        isError && !isFocused && (hasBlurred || submitAttempted)
    } else {
        isError
    }

    val motionAllowed = animatorDurationScale() > 0f
    val density = LocalDensity.current
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger > 0 && isError) {
            if (motionAllowed) {
                shakeOffset.snapTo(0f)
                shakeOffset.animateTo(
                    targetValue = 0f,
                    animationSpec = keyframes {
                        durationMillis = 280
                        with(density) {
                            (-10).dp.toPx() at 45
                            10.dp.toPx() at 90
                            (-6).dp.toPx() at 135
                            6.dp.toPx() at 180
                            (-3).dp.toPx() at 225
                            0.dp.toPx() at 280
                        }
                    }
                )
            } else {
                shakeOffset.snapTo(0f)
            }
        }
    }

    val focusModifier = Modifier
        .graphicsLayer { translationX = shakeOffset.value }
        .onFocusChanged { focusState ->
            val focused = focusState.hasFocus
            isFocused = focused
            if (focused) {
                wasFocused = true
            } else if (wasFocused) {
                hasBlurred = true
            }
        }

    if (MaterialTheme.isNothingOs) {
        NothingTextField(
            value = value,
            onValueChange = onValueChange,
            label = label,
            errorMessage = if (effectiveError) errorMessage else null,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
            keyboardActions = keyboardActions,
            modifier = modifier.then(focusModifier)
        )
        return
    }

    val isNumeric = keyboardType == KeyboardType.Number || keyboardType == KeyboardType.Decimal
    val fieldTextStyle = if (isNumeric) LocalTextStyle.current.tabular else LocalTextStyle.current

    Column(modifier = modifier.fillMaxWidth().then(focusModifier)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
            textStyle = fieldTextStyle,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
            keyboardActions = keyboardActions,
            singleLine = true,
            isError = effectiveError,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                errorBorderColor = MaterialTheme.colorScheme.error,
                errorLabelColor = MaterialTheme.colorScheme.error
            )
        )
        if (effectiveError && !errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(start = AppSpacing.Micro, top = AppSpacing.Micro)
            )
        }
    }
}
