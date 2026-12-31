package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.room.withTransaction
import com.example.data.AppDatabase
import com.example.data.DailyTarget
import com.example.data.WeightLog
import com.example.ui.SessionManager
import com.example.ui.foundation.animatorDurationScale
import com.example.ui.theme.AppSpacing
import com.example.ui.theme.AppleCornerRadiusCard
import com.example.ui.theme.BentoBerryPink
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoCocoa
import com.example.ui.theme.BentoCraftCornerRadiusCard
import com.example.ui.theme.BentoCraftCornerRadiusMedium
import com.example.ui.theme.BentoSurface
import com.example.ui.theme.BentoSurfaceContainer
import com.example.ui.theme.BentoSurfaceContainerHigh
import com.example.ui.theme.BentoSurfaceVariant
import com.example.ui.theme.FoodLabMiniMacroPill
import com.example.ui.theme.FoodLabPalette
import com.example.ui.theme.NeoBrutalCornerRadiusCard
import com.example.ui.theme.NeoBrutalCornerRadiusMedium
import com.example.ui.theme.NeoBrutalSurface
import com.example.ui.theme.NothingBlack
import com.example.ui.theme.NothingBorderVisible
import com.example.ui.theme.NothingCornerRadiusCompact
import com.example.ui.theme.NothingDisplayFontFamily
import com.example.ui.theme.NothingDotMatrixText
import com.example.ui.theme.NothingMonoFontFamily
import com.example.ui.theme.NothingPillButton
import com.example.ui.theme.NothingRed
import com.example.ui.theme.NothingSectionHeader
import com.example.ui.theme.NothingSegmentedControl
import com.example.ui.theme.NothingSegmentedProgressBar
import com.example.ui.theme.NothingStatRow
import com.example.ui.theme.NothingSurface
import com.example.ui.theme.NothingSurfaceRaised
import com.example.ui.theme.NothingTextDisplay
import com.example.ui.theme.NothingTextField
import com.example.ui.theme.NothingTextPrimary
import com.example.ui.theme.NothingTextSecondary
import com.example.ui.theme.concentricCornerRadius
import com.example.ui.theme.foodLabCardBorder
import com.example.ui.theme.foodLabCardShape
import com.example.ui.theme.formatItalianInt
import com.example.ui.theme.isBentoCraft
import com.example.ui.theme.isNeoBrutalist
import com.example.ui.theme.isNothingOs
import com.example.ui.theme.macroColors
import com.example.ui.theme.neoHardShadow
import com.example.ui.theme.nothingDotGridBackground
import com.example.ui.theme.tabular
import com.example.ui.theme.tintedBorderStroke
import com.example.ui.theme.tintedSurfaceColor
import com.example.util.LocalPreferencesManager
import com.example.util.LocalSoundManager
import com.example.util.WidgetUpdater
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Date
import kotlin.math.roundToInt

private const val STEP_GOAL = 0
private const val STEP_BIOMETRICS = 1
private const val STEP_SUMMARY = 2
private const val TOTAL_STEPS = 3

internal data class OnboardingTargets(
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int
)

internal data class BiometricValidationResult(
    val ageError: String?,
    val heightError: String?,
    val weightError: String?
) {
    val isValid: Boolean
        get() = ageError == null && heightError == null && weightError == null
}

internal object OnboardingCalculator {
    val STANDARD_TARGETS = OnboardingTargets(
        calories = 2000,
        protein = 150,
        carbs = 220,
        fat = 65
    )

    fun parseDecimal(raw: String): Float? {
        val normalized = raw.trim().replace(',', '.')
        if (normalized.isEmpty()) return null
        return normalized.toFloatOrNull()?.takeIf { it.isFinite() }
    }

    fun validateAge(raw: String): String? {
        val age = raw.trim().toIntOrNull()
        return if (age == null || age !in 13..120) {
            "Inserisci un'età tra 13 e 120 anni"
        } else {
            null
        }
    }

    fun validateHeight(raw: String): String? {
        val height = parseDecimal(raw)
        return if (height == null || height !in 90f..250f) {
            "Altezza tra 90 e 250 cm"
        } else {
            null
        }
    }

    fun validateWeight(raw: String): String? {
        val weight = parseDecimal(raw)
        return if (weight == null || weight !in 20f..400f) {
            "Peso tra 20 e 400 kg"
        } else {
            null
        }
    }

    fun validateBiometrics(
        ageText: String,
        heightText: String,
        weightText: String
    ): BiometricValidationResult = BiometricValidationResult(
        ageError = validateAge(ageText),
        heightError = validateHeight(heightText),
        weightError = validateWeight(weightText)
    )

    fun shouldShowFieldError(
        error: String?,
        isFocused: Boolean,
        hasBlurred: Boolean,
        submitAttempted: Boolean
    ): Boolean {
        if (error == null) return false
        return submitAttempted || (hasBlurred && !isFocused)
    }

    fun calculateTargets(
        gender: String,
        age: Int,
        heightCm: Float,
        weightKg: Float,
        activityLevel: String,
        goal: String
    ): OnboardingTargets {
        val safeAge = age.coerceIn(13, 120)
        val safeHeight = heightCm.takeIf { it.isFinite() }?.coerceIn(90f, 250f) ?: 175f
        val safeWeight = weightKg.takeIf { it.isFinite() }?.coerceIn(20f, 400f) ?: 75f

        val bmr = if (gender == "MALE") {
            (10f * safeWeight) + (6.25f * safeHeight) - (5f * safeAge) + 5f
        } else {
            (10f * safeWeight) + (6.25f * safeHeight) - (5f * safeAge) - 161f
        }

        val activityMultiplier = when (activityLevel) {
            "SEDENTARY" -> 1.2f
            "LIGHT" -> 1.375f
            "MODERATE" -> 1.55f
            "VERY_ACTIVE" -> 1.725f
            else -> 1.2f
        }

        val tdee = bmr * activityMultiplier
        val targetCalories = when (goal) {
            "LOSE_WEIGHT" -> (tdee * 0.82f).roundToInt().coerceAtLeast(1200)
            "MAINTAIN" -> tdee.roundToInt().coerceAtLeast(1200)
            "GAIN_MUSCLE" -> (tdee * 1.10f).roundToInt().coerceAtLeast(1200)
            else -> tdee.roundToInt().coerceAtLeast(1200)
        }

        val targetProtein = (safeWeight * 2.0f).roundToInt().coerceIn(60, 320)
        val fatCalories = targetCalories * 0.25f
        val targetFat = (fatCalories / 9f).roundToInt().coerceIn(30, 160)
        val remainingCaloriesForCarbs = (targetCalories - (targetProtein * 4) - (targetFat * 9)).coerceAtLeast(200)
        val targetCarbs = (remainingCaloriesForCarbs / 4f).roundToInt().coerceAtLeast(50)

        return OnboardingTargets(
            calories = targetCalories,
            protein = targetProtein,
            carbs = targetCarbs,
            fat = targetFat
        )
    }

    fun nextStep(currentStep: Int, useStandardPreset: Boolean): Int = when (currentStep) {
        STEP_GOAL -> if (useStandardPreset) STEP_SUMMARY else STEP_BIOMETRICS
        STEP_BIOMETRICS -> STEP_SUMMARY
        else -> STEP_SUMMARY
    }

    fun previousStep(currentStep: Int, useStandardPreset: Boolean): Int = when (currentStep) {
        STEP_SUMMARY -> if (useStandardPreset) STEP_GOAL else STEP_BIOMETRICS
        STEP_BIOMETRICS -> STEP_GOAL
        else -> STEP_GOAL
    }

    fun canCompleteOnboarding(privacyAccepted: Boolean, isSaving: Boolean): Boolean {
        return privacyAccepted && !isSaving
    }
}

private enum class GoalColorRole { FAT, PROTEIN, CARBS }

private data class OnboardingGoalOption(
    val key: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val colorRole: GoalColorRole
)

private val SEX_OPTIONS = listOf(
    Triple("MALE", "Uomo", Icons.Default.Male),
    Triple("FEMALE", "Donna", Icons.Default.Female)
)

private val ACTIVITY_OPTIONS_NOTHING = listOf(
    "SEDENTARY" to "SEDENTARIO: POCO MOVIMENTO",
    "LIGHT" to "LEGGERO: 1-2 WORKOUT",
    "MODERATE" to "MODERATO: 3-5 WORKOUT",
    "VERY_ACTIVE" to "INTENSO: QUOTIDIANO"
)

private val ACTIVITY_OPTIONS_DEFAULT = listOf(
    "SEDENTARY" to ("Sedentario" to "Lavoro da scrivania, poco movimento"),
    "LIGHT" to ("Leggermente attivo" to "Camminate o 1-2 allenamenti a settimana"),
    "MODERATE" to ("Moderatamente attivo" to "Sport o palestra 3-5 volte a settimana"),
    "VERY_ACTIVE" to ("Molto attivo" to "Allenamenti intensi o lavoro fisico pesante")
)

private val GOAL_OPTIONS = listOf(
    OnboardingGoalOption(
        key = "LOSE_WEIGHT",
        title = "Perdita Peso",
        subtitle = "Deficit calibrato (~18%) preservando la massa magra",
        icon = Icons.AutoMirrored.Filled.TrendingDown,
        colorRole = GoalColorRole.FAT
    ),
    OnboardingGoalOption(
        key = "MAINTAIN",
        title = "Mantenimento Peso",
        subtitle = "Pareggio energetico per stabilità e composizione",
        icon = Icons.Default.HorizontalRule,
        colorRole = GoalColorRole.PROTEIN
    ),
    OnboardingGoalOption(
        key = "GAIN_MUSCLE",
        title = "Massa Muscolare",
        subtitle = "Surplus controllato (+10%) per supporto ipertrofico",
        icon = Icons.AutoMirrored.Filled.TrendingUp,
        colorRole = GoalColorRole.CARBS
    )
)

@Composable
private fun GoalColorRole.resolveColor(): Color {
    val macro = MaterialTheme.macroColors
    return when (this) {
        GoalColorRole.FAT -> macro.fat
        GoalColorRole.PROTEIN -> macro.protein
        GoalColorRole.CARBS -> macro.carbs
    }
}

@Composable
private fun rememberErrorShakeOffsetDp(
    trigger: Int,
    motionAllowed: Boolean
): State<Float> {
    val offsetDp = remember { Animatable(0f) }
    LaunchedEffect(trigger) {
        if (trigger > 0) {
            if (!motionAllowed) {
                offsetDp.snapTo(0f)
            } else {
                offsetDp.snapTo(0f)
                offsetDp.animateTo(
                    targetValue = 0f,
                    animationSpec = keyframes {
                        durationMillis = 360
                        0f at 0
                        -10f at 60
                        10f at 120
                        -6f at 180
                        6f at 240
                        -3f at 300
                        0f at 360
                    }
                )
            }
        }
    }
    return offsetDp.asState()
}

@Composable
private fun OnboardingCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val isNothing = MaterialTheme.isNothingOs
    val cardShape = if (isNeo || isBento || isNothing) foodLabCardShape() else RoundedCornerShape(22.dp)
    val cardBorder = if (isNeo || isBento || isNothing) foodLabCardBorder() else BorderStroke(1.dp, FoodLabPalette.BorderSoft)
    val cardBg = when {
        isNothing -> NothingSurface
        isNeo -> NeoBrutalSurface
        isBento -> BentoSurface
        else -> FoodLabPalette.CardDark
    }

    Card(
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = cardBorder,
        modifier = modifier
            .fillMaxWidth()
            .then(
                when {
                    isNeo -> Modifier.neoHardShadow(
                        offset = 4.dp,
                        color = MaterialTheme.colorScheme.outline,
                        cornerRadius = NeoBrutalCornerRadiusCard
                    )
                    isBento -> Modifier.shadow(
                        elevation = 4.dp,
                        shape = cardShape,
                        spotColor = BentoCocoa.copy(alpha = 0.12f),
                        ambientColor = BentoCocoa.copy(alpha = 0.08f)
                    )
                    else -> Modifier
                }
            ),
        content = content
    )
}

@Composable
fun OnboardingScreen(
    onFinishOnboarding: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val preferencesManager = LocalPreferencesManager.current
    val soundManager = LocalSoundManager.current

    val isNothing = MaterialTheme.isNothingOs
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val motionAllowed = animatorDurationScale() > 0f

    var currentStep by rememberSaveable { mutableIntStateOf(STEP_GOAL) }
    var useStandardPreset by rememberSaveable { mutableStateOf(false) }

    var goal by rememberSaveable { mutableStateOf("LOSE_WEIGHT") }
    var gender by rememberSaveable { mutableStateOf("MALE") }
    var ageText by rememberSaveable { mutableStateOf("28") }
    var heightText by rememberSaveable { mutableStateOf("175") }
    var weightText by rememberSaveable { mutableStateOf("75.0") }
    var activityLevel by rememberSaveable { mutableStateOf("MODERATE") }
    var privacyAccepted by rememberSaveable { mutableStateOf(false) }

    var ageBlurred by rememberSaveable { mutableStateOf(false) }
    var heightBlurred by rememberSaveable { mutableStateOf(false) }
    var weightBlurred by rememberSaveable { mutableStateOf(false) }
    var biometricsSubmitAttempted by rememberSaveable { mutableStateOf(false) }

    var ageFocused by remember { mutableStateOf(false) }
    var heightFocused by remember { mutableStateOf(false) }
    var weightFocused by remember { mutableStateOf(false) }

    var ageShakeTrigger by remember { mutableIntStateOf(0) }
    var heightShakeTrigger by remember { mutableIntStateOf(0) }
    var weightShakeTrigger by remember { mutableIntStateOf(0) }

    var isSaving by remember { mutableStateOf(false) }
    var saveErrorMessage by remember { mutableStateOf<String?>(null) }

    val validation = remember(ageText, heightText, weightText) {
        OnboardingCalculator.validateBiometrics(ageText, heightText, weightText)
    }

    val showAgeError = OnboardingCalculator.shouldShowFieldError(
        error = validation.ageError,
        isFocused = ageFocused,
        hasBlurred = ageBlurred,
        submitAttempted = biometricsSubmitAttempted
    )
    val showHeightError = OnboardingCalculator.shouldShowFieldError(
        error = validation.heightError,
        isFocused = heightFocused,
        hasBlurred = heightBlurred,
        submitAttempted = biometricsSubmitAttempted
    )
    val showWeightError = OnboardingCalculator.shouldShowFieldError(
        error = validation.weightError,
        isFocused = weightFocused,
        hasBlurred = weightBlurred,
        submitAttempted = biometricsSubmitAttempted
    )

    val parsedWeight = OnboardingCalculator.parseDecimal(weightText) ?: 75f
    val parsedHeight = OnboardingCalculator.parseDecimal(heightText) ?: 175f
    val parsedAge = ageText.trim().toIntOrNull() ?: 28

    val calculatedTargets = remember(gender, parsedAge, parsedHeight, parsedWeight, activityLevel, goal) {
        OnboardingCalculator.calculateTargets(
            gender = gender,
            age = parsedAge,
            heightCm = parsedHeight,
            weightKg = parsedWeight,
            activityLevel = activityLevel,
            goal = goal
        )
    }

    val displayedTargets = if (useStandardPreset) {
        OnboardingCalculator.STANDARD_TARGETS
    } else {
        calculatedTargets
    }

    fun saveAndFinish(useCustom: Boolean) {
        if (!OnboardingCalculator.canCompleteOnboarding(privacyAccepted, isSaving)) return
        isSaving = true
        saveErrorMessage = null
        val appContext = context.applicationContext
        val targetsToSave = if (useCustom) calculatedTargets else OnboardingCalculator.STANDARD_TARGETS
        val targetWeight = parsedWeight
        val todayStr = SessionManager.formatDate(Date())

        scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val db = AppDatabase.getDatabase(appContext)
                    db.withTransaction {
                        db.dailyTargetDao().insertTarget(
                            DailyTarget(
                                dateString = "FIXED",
                                targetCalories = targetsToSave.calories,
                                targetProtein = targetsToSave.protein,
                                targetCarbs = targetsToSave.carbs,
                                targetFat = targetsToSave.fat
                            )
                        )
                        if (useCustom && targetWeight in 20f..400f) {
                            db.weightLogDao().insertWeight(
                                WeightLog(
                                    dateString = todayStr,
                                    weightKg = targetWeight,
                                    timestamp = System.currentTimeMillis()
                                )
                            )
                        }
                    }
                    preferencesManager.completeOnboarding()
                    WidgetUpdater.updateAllWidgets(appContext)
                }
                soundManager.playSound("coin")
                onFinishOnboarding()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                isSaving = false
                saveErrorMessage = "Impossibile salvare il profilo. Riprova."
            }
        }
    }

    fun submitBiometricsStep() {
        biometricsSubmitAttempted = true
        ageBlurred = true
        heightBlurred = true
        weightBlurred = true
        if (validation.isValid) {
            focusManager.clearFocus()
            currentStep = OnboardingCalculator.nextStep(STEP_BIOMETRICS, useStandardPreset = false)
        } else {
            if (validation.ageError != null) ageShakeTrigger++
            if (validation.heightError != null) heightShakeTrigger++
            if (validation.weightError != null) weightShakeTrigger++
        }
    }

    BackHandler(enabled = currentStep > STEP_GOAL || isSaving) {
        if (isSaving) return@BackHandler
        focusManager.clearFocus()
        currentStep = OnboardingCalculator.previousStep(currentStep, useStandardPreset)
    }

    Scaffold(
        containerColor = if (isNothing) NothingBlack else MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isNothing) {
                        Modifier
                            .background(NothingBlack)
                            .nothingDotGridBackground(dotColor = NothingBorderVisible.copy(alpha = 0.22f))
                    } else {
                        Modifier
                    }
                )
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Default)
        ) {
            OnboardingHeader(
                currentStep = currentStep,
                motionAllowed = motionAllowed
            )

            Spacer(modifier = Modifier.height(AppSpacing.Medium))

            AnimatedContent(
                targetState = currentStep,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                transitionSpec = {
                    if (!motionAllowed) {
                        EnterTransition.None togetherWith ExitTransition.None
                    } else {
                        val forward = targetState >= initialState
                        val enter = slideInHorizontally(
                            animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                            initialOffsetX = { fullWidth -> if (forward) fullWidth else -fullWidth }
                        ) + fadeIn(animationSpec = tween(durationMillis = 220))
                        val exit = slideOutHorizontally(
                            animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                            targetOffsetX = { fullWidth -> if (forward) -fullWidth else fullWidth }
                        ) + fadeOut(animationSpec = tween(durationMillis = 180))
                        enter togetherWith exit
                    }
                },
                label = "onboarding_stepper"
            ) { step ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
                ) {
                    when (step) {
                        STEP_GOAL -> OnboardingGoalStep(
                            selectedGoal = goal,
                            onSelectGoal = { selectedKey ->
                                useStandardPreset = false
                                goal = selectedKey
                            },
                            onUseStandardQuickStart = {
                                useStandardPreset = true
                                currentStep = OnboardingCalculator.nextStep(
                                    currentStep = STEP_GOAL,
                                    useStandardPreset = true
                                )
                            }
                        )

                        STEP_BIOMETRICS -> OnboardingBiometricsStep(
                            gender = gender,
                            onSelectGender = { gender = it },
                            ageText = ageText,
                            onAgeChange = { input ->
                                if (input.length <= 3 && input.all { it.isDigit() }) {
                                    ageText = input
                                    biometricsSubmitAttempted = false
                                }
                            },
                            ageError = if (showAgeError) validation.ageError else null,
                            ageShakeTrigger = ageShakeTrigger,
                            onAgeFocusChanged = { focused ->
                                if (ageFocused && !focused) {
                                    ageBlurred = true
                                    if (validation.ageError != null) ageShakeTrigger++
                                }
                                ageFocused = focused
                            },
                            heightText = heightText,
                            onHeightChange = { input ->
                                if (input.length <= 6 && input.all { it.isDigit() || it == '.' || it == ',' }) {
                                    heightText = input
                                    biometricsSubmitAttempted = false
                                }
                            },
                            heightError = if (showHeightError) validation.heightError else null,
                            heightShakeTrigger = heightShakeTrigger,
                            onHeightFocusChanged = { focused ->
                                if (heightFocused && !focused) {
                                    heightBlurred = true
                                    if (validation.heightError != null) heightShakeTrigger++
                                }
                                heightFocused = focused
                            },
                            weightText = weightText,
                            onWeightChange = { input ->
                                if (input.length <= 6 && input.all { it.isDigit() || it == '.' || it == ',' }) {
                                    weightText = input
                                    biometricsSubmitAttempted = false
                                }
                            },
                            weightError = if (showWeightError) validation.weightError else null,
                            weightShakeTrigger = weightShakeTrigger,
                            onWeightFocusChanged = { focused ->
                                if (weightFocused && !focused) {
                                    weightBlurred = true
                                    if (validation.weightError != null) weightShakeTrigger++
                                }
                                weightFocused = focused
                            },
                            onDoneWeight = { submitBiometricsStep() },
                            activityLevel = activityLevel,
                            onSelectActivity = { activityLevel = it },
                            motionAllowed = motionAllowed
                        )

                        else -> OnboardingSummaryStep(
                            targets = displayedTargets,
                            useStandardPreset = useStandardPreset,
                            privacyAccepted = privacyAccepted,
                            onTogglePrivacy = { privacyAccepted = it },
                            saveErrorMessage = saveErrorMessage,
                            onSwitchToCustom = {
                                useStandardPreset = false
                                currentStep = STEP_BIOMETRICS
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(AppSpacing.Tight))
                }
            }

            Spacer(modifier = Modifier.height(AppSpacing.Default))

            OnboardingBottomBar(
                currentStep = currentStep,
                isSaving = isSaving,
                canComplete = OnboardingCalculator.canCompleteOnboarding(privacyAccepted, isSaving),
                isNothing = isNothing,
                isNeo = isNeo,
                isBento = isBento,
                onBack = {
                    focusManager.clearFocus()
                    currentStep = OnboardingCalculator.previousStep(currentStep, useStandardPreset)
                },
                onNext = {
                    when (currentStep) {
                        STEP_GOAL -> {
                            useStandardPreset = false
                            currentStep = OnboardingCalculator.nextStep(STEP_GOAL, useStandardPreset = false)
                        }
                        STEP_BIOMETRICS -> submitBiometricsStep()
                        else -> saveAndFinish(useCustom = !useStandardPreset)
                    }
                }
            )
        }
    }
}

@Composable
private fun OnboardingHeader(
    currentStep: Int,
    motionAllowed: Boolean
) {
    val isNothing = MaterialTheme.isNothingOs
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft

    val (stepLabel, title, subtitle) = when (currentStep) {
        STEP_GOAL -> Triple(
            "PASSO 1 DI 3",
            "Scegli il tuo obiettivo",
            "Imposta la direzione del tuo piano nutrizionale o parti subito con il profilo standard."
        )
        STEP_BIOMETRICS -> Triple(
            "PASSO 2 DI 3",
            "Profilo & Biometria",
            "Inserisci i parametri corporei e il livello di attività per stimare BMR e TDEE."
        )
        else -> Triple(
            "PASSO 3 DI 3",
            "Riepilogo & Consenso",
            "Verifica i target calcolati, l'avviso informativo e le preferenze sui dati locali."
        )
    }

    val targetProgress = (currentStep + 1) / TOTAL_STEPS.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = if (motionAllowed) tween(durationMillis = 260, easing = FastOutSlowInEasing) else snap(),
        label = "onboarding_progress"
    )

    if (isNothing) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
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
                            .size(AppSpacing.Tight)
                            .clip(CircleShape)
                            .background(NothingRed)
                    )
                    Text(
                        text = "FOODLAB SETUP",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = NothingMonoFontFamily,
                            letterSpacing = 1.2.sp
                        ),
                        color = NothingTextSecondary
                    )
                }
                Text(
                    text = "0${currentStep + 1}/0$TOTAL_STEPS",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = NothingMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ).tabular,
                    color = NothingTextDisplay
                )
            }

            NothingSegmentedProgressBar(
                progress = animatedProgress,
                segments = 3,
                segmentHeight = AppSpacing.Tight
            )

            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = NothingDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    lineBreak = LineBreak.Heading
                ),
                color = NothingTextDisplay
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = NothingTextSecondary
            )
        }
        return
    }

    val accentColor = when {
        isBento -> BentoBerryPink
        currentStep == STEP_SUMMARY -> FoodLabPalette.Emerald
        else -> FoodLabPalette.Blue
    }
    val titleColor = if (isBento) BentoCocoa else Color.White

    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
            ) {
                Surface(
                    shape = CircleShape,
                    color = accentColor.copy(alpha = 0.14f),
                    modifier = Modifier.size(AppSpacing.Section)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.FitnessCenter,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(AppSpacing.Default)
                        )
                    }
                }
                Text(
                    text = stepLabel,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isNeo || isBento) FontWeight.Black else FontWeight.Bold
                    ).tabular,
                    color = accentColor
                )
            }
            Text(
                text = "${currentStep + 1}/$TOTAL_STEPS",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold).tabular,
                color = FoodLabPalette.TextMuted
            )
        }

        // Clean pill step indicator (active Blue / Emerald, completed Emerald, inactive white/14%)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (index in 0 until TOTAL_STEPS) {
                val pillColor = when {
                    index < currentStep -> FoodLabPalette.Emerald
                    index == currentStep -> accentColor
                    else -> Color.White.copy(alpha = 0.14f)
                }
                Box(
                    modifier = Modifier
                        .weight(if (index == currentStep) 1.5f else 1f)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(pillColor)
                )
            }
        }

        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = if (isNeo || isBento) FontWeight.Black else FontWeight.Bold,
                lineBreak = LineBreak.Heading
            ),
            color = titleColor
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = FoodLabPalette.TextMuted
        )
    }
}

@Composable
private fun OnboardingGoalStep(
    selectedGoal: String,
    onSelectGoal: (String) -> Unit,
    onUseStandardQuickStart: () -> Unit
) {
    val isNothing = MaterialTheme.isNothingOs
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft

    OnboardingCard {
        Column(
            modifier = Modifier.padding(AppSpacing.Default),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
        ) {
            if (isNothing) {
                NothingSectionHeader(title = "OBIETTIVO PRINCIPALE")
            } else {
                Text(
                    text = "OBIETTIVO PRINCIPALE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        lineBreak = LineBreak.Heading
                    ),
                    color = if (isBento) BentoBerryPink else MaterialTheme.colorScheme.primary
                )
            }

            GOAL_OPTIONS.forEach { item ->
                val isSelected = selectedGoal == item.key
                val itemColor = item.colorRole.resolveColor()
                val optionShape = when {
                    isNothing -> RoundedCornerShape(NothingCornerRadiusCompact)
                    isNeo -> RoundedCornerShape(NeoBrutalCornerRadiusMedium)
                    isBento -> RoundedCornerShape(BentoCraftCornerRadiusMedium)
                    else -> RoundedCornerShape(20.dp)
                }
                val optionBg = when {
                    isNothing -> if (isSelected) NothingTextDisplay else NothingSurfaceRaised
                    isNeo -> if (isSelected) itemColor.copy(alpha = 0.24f) else NeoBrutalSurface
                    isBento -> if (isSelected) BentoBerryPink.copy(alpha = 0.14f) else BentoSurfaceContainer
                    else -> if (isSelected) tintedSurfaceColor(FoodLabPalette.Blue, FoodLabPalette.CardDark, 0.14f) else FoodLabPalette.CardLow
                }
                val optionBorder = when {
                    isNothing -> BorderStroke(1.dp, if (isSelected) NothingTextDisplay else NothingBorderVisible)
                    isNeo -> BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
                    else -> if (isSelected) tintedBorderStroke(FoodLabPalette.Blue, 0.38f) else BorderStroke(1.dp, FoodLabPalette.BorderSoft)
                }

                Surface(
                    shape = optionShape,
                    color = optionBg,
                    border = optionBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .applePressEffect(pressedScale = 0.97f) {
                            onSelectGoal(item.key)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(AppSpacing.Default),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Default)
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = when {
                                isNothing -> if (isSelected) NothingBlack else itemColor
                                isNeo -> MaterialTheme.colorScheme.onSurface
                                else -> itemColor
                            }
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                        ) {
                            Text(
                                text = if (isNothing) item.title.uppercase() else item.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = if (isNothing) NothingMonoFontFamily else MaterialTheme.typography.titleSmall.fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    lineBreak = LineBreak.Heading
                                ),
                                color = when {
                                    isNothing -> if (isSelected) NothingBlack else NothingTextPrimary
                                    isBento -> BentoCocoa
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                            )
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = when {
                                    isNothing -> if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else NothingTextSecondary
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                        Icon(
                            imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = when {
                                isNothing -> if (isSelected) NothingBlack else NothingTextSecondary
                                isSelected && isBento -> BentoBerryPink
                                isSelected -> FoodLabPalette.Blue
                                else -> FoodLabPalette.TextMuted
                            }
                        )
                    }
                }
            }
        }
    }

    OnboardingCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.Default),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Default)
        ) {
            Icon(
                imageVector = Icons.Default.Bolt,
                contentDescription = null,
                tint = when {
                    isNothing -> NothingRed
                    isBento -> BentoBerryPink
                    else -> MaterialTheme.colorScheme.primary
                }
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
            ) {
                Text(
                    text = "Hai fretta?",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        lineBreak = LineBreak.Heading
                    ),
                    color = if (isBento) BentoCocoa else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Salta i dati corporei e usa 2.000 kcal standard.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isNothing) {
                NothingPillButton(
                    text = "2000 KCAL",
                    onClick = onUseStandardQuickStart,
                    isPrimary = false,
                    minHeight = 48.dp
                )
            } else {
                val quickStartRadius = concentricCornerRadius(
                    outerRadius = when {
                        isNeo -> NeoBrutalCornerRadiusCard
                        isBento -> BentoCraftCornerRadiusCard
                        else -> AppleCornerRadiusCard
                    },
                    padding = AppSpacing.Default,
                    borderWidth = if (isNeo || isBento) 2.dp else 0.dp
                )
                OutlinedButton(
                    onClick = onUseStandardQuickStart,
                    shape = RoundedCornerShape(quickStartRadius),
                    border = if (isNeo || isBento) BorderStroke(2.dp, if (isBento) BentoBorder else MaterialTheme.colorScheme.outline) else BorderStroke(1.dp, FoodLabPalette.BorderSoft),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isBento) BentoSurfaceContainerHigh else FoodLabPalette.CardLow,
                        contentColor = if (isBento) BentoCocoa else FoodLabPalette.Blue
                    ),
                    contentPadding = PaddingValues(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .applePressEffect(pressedScale = 0.97f)
                ) {
                    Text(
                        text = "Standard",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingBiometricsStep(
    gender: String,
    onSelectGender: (String) -> Unit,
    ageText: String,
    onAgeChange: (String) -> Unit,
    ageError: String?,
    ageShakeTrigger: Int,
    onAgeFocusChanged: (Boolean) -> Unit,
    heightText: String,
    onHeightChange: (String) -> Unit,
    heightError: String?,
    heightShakeTrigger: Int,
    onHeightFocusChanged: (Boolean) -> Unit,
    weightText: String,
    onWeightChange: (String) -> Unit,
    weightError: String?,
    weightShakeTrigger: Int,
    onWeightFocusChanged: (Boolean) -> Unit,
    onDoneWeight: () -> Unit,
    activityLevel: String,
    onSelectActivity: (String) -> Unit,
    motionAllowed: Boolean
) {
    val isNothing = MaterialTheme.isNothingOs
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val density = LocalDensity.current

    val ageShakeDp = rememberErrorShakeOffsetDp(ageShakeTrigger, motionAllowed)
    val heightShakeDp = rememberErrorShakeOffsetDp(heightShakeTrigger, motionAllowed)
    val weightShakeDp = rememberErrorShakeOffsetDp(weightShakeTrigger, motionAllowed)

    OnboardingCard {
        Column(
            modifier = Modifier.padding(AppSpacing.Default),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
        ) {
            if (isNothing) {
                NothingSectionHeader(title = "SESSO BIOLOGICO")
                NothingSegmentedControl(
                    options = listOf("UOMO", "DONNA"),
                    selectedIndex = if (gender == "MALE") 0 else 1,
                    onSelect = { onSelectGender(if (it == 0) "MALE" else "FEMALE") }
                )
            } else {
                Text(
                    text = "SESSO BIOLOGICO",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        lineBreak = LineBreak.Heading
                    ),
                    color = if (isBento) BentoBerryPink else MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    SEX_OPTIONS.forEach { (key, label, icon) ->
                        val isSelected = gender == key
                        val pillShape = when {
                            isNeo -> RoundedCornerShape(NeoBrutalCornerRadiusMedium)
                            isBento -> RoundedCornerShape(BentoCraftCornerRadiusMedium)
                            else -> RoundedCornerShape(20.dp)
                        }
                        val bgColor = when {
                            isNeo -> if (isSelected) MaterialTheme.colorScheme.primary else NeoBrutalSurface
                            isBento -> if (isSelected) BentoBerryPink else BentoSurfaceContainerHigh
                            else -> if (isSelected) tintedSurfaceColor(FoodLabPalette.Blue, FoodLabPalette.CardDark, 0.14f) else FoodLabPalette.CardLow
                        }
                        val fgColor = when {
                            isSelected && isBento -> MaterialTheme.colorScheme.onPrimary
                            isSelected && isNeo -> MaterialTheme.colorScheme.onPrimary
                            isSelected -> Color.White
                            isBento -> BentoCocoa
                            else -> FoodLabPalette.TextMuted
                        }
                        Surface(
                            shape = pillShape,
                            color = bgColor,
                            border = if (isNeo) {
                                BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
                            } else if (isSelected) {
                                tintedBorderStroke(FoodLabPalette.Blue, 0.38f)
                            } else {
                                BorderStroke(1.dp, FoodLabPalette.BorderSoft)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .applePressEffect(pressedScale = 0.97f) {
                                    onSelectGender(key)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = AppSpacing.Default,
                                    vertical = AppSpacing.Tight
                                ),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = fgColor
                                )
                                Spacer(modifier = Modifier.width(AppSpacing.Tight))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = fgColor
                                )
                            }
                        }
                    }
                }
            }

            if (isNothing) {
                NothingSectionHeader(title = "PARAMETRI CORPOREI")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    NothingTextField(
                        value = ageText,
                        onValueChange = onAgeChange,
                        label = "ETÀ (ANNI)",
                        errorMessage = ageError,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer { translationX = with(density) { ageShakeDp.value.dp.toPx() } }
                            .onFocusChanged { onAgeFocusChanged(it.hasFocus) }
                    )
                    NothingTextField(
                        value = heightText,
                        onValueChange = onHeightChange,
                        label = "ALTEZZA (CM)",
                        errorMessage = heightError,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer { translationX = with(density) { heightShakeDp.value.dp.toPx() } }
                            .onFocusChanged { onHeightFocusChanged(it.hasFocus) }
                    )
                }
                NothingTextField(
                    value = weightText,
                    onValueChange = onWeightChange,
                    label = "PESO ATTUALE (KG)",
                    errorMessage = weightError,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { onDoneWeight() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { translationX = with(density) { weightShakeDp.value.dp.toPx() } }
                        .onFocusChanged { onWeightFocusChanged(it.hasFocus) }
                )
            } else {
                Text(
                    text = "PARAMETRI CORPOREI",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        lineBreak = LineBreak.Heading
                    ),
                    color = if (isBento) BentoBerryPink else MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = onAgeChange,
                        label = { Text("Età") },
                        suffix = { Text("anni") },
                        isError = ageError != null,
                        supportingText = ageError?.let { err -> { Text(err) } },
                        singleLine = true,
                        textStyle = LocalTextStyle.current.tabular,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        shape = RoundedCornerShape(
                            concentricCornerRadius(
                                outerRadius = when {
                                    isNeo -> NeoBrutalCornerRadiusCard
                                    isBento -> BentoCraftCornerRadiusCard
                                    else -> AppleCornerRadiusCard
                                },
                                padding = AppSpacing.Default
                            )
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer { translationX = with(density) { ageShakeDp.value.dp.toPx() } }
                            .onFocusChanged { onAgeFocusChanged(it.hasFocus) }
                    )
                    OutlinedTextField(
                        value = heightText,
                        onValueChange = onHeightChange,
                        label = { Text("Altezza") },
                        suffix = { Text("cm") },
                        isError = heightError != null,
                        supportingText = heightError?.let { err -> { Text(err) } },
                        singleLine = true,
                        textStyle = LocalTextStyle.current.tabular,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Next
                        ),
                        shape = RoundedCornerShape(
                            concentricCornerRadius(
                                outerRadius = when {
                                    isNeo -> NeoBrutalCornerRadiusCard
                                    isBento -> BentoCraftCornerRadiusCard
                                    else -> AppleCornerRadiusCard
                                },
                                padding = AppSpacing.Default
                            )
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer { translationX = with(density) { heightShakeDp.value.dp.toPx() } }
                            .onFocusChanged { onHeightFocusChanged(it.hasFocus) }
                    )
                }
                OutlinedTextField(
                    value = weightText,
                    onValueChange = onWeightChange,
                    label = { Text("Peso Attuale") },
                    suffix = { Text("kg") },
                    isError = weightError != null,
                    supportingText = weightError?.let { err -> { Text(err) } },
                    singleLine = true,
                    textStyle = LocalTextStyle.current.tabular,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { onDoneWeight() }),
                    shape = RoundedCornerShape(
                        concentricCornerRadius(
                            outerRadius = when {
                                isNeo -> NeoBrutalCornerRadiusCard
                                isBento -> BentoCraftCornerRadiusCard
                                else -> AppleCornerRadiusCard
                            },
                            padding = AppSpacing.Default
                        )
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { translationX = with(density) { weightShakeDp.value.dp.toPx() } }
                        .onFocusChanged { onWeightFocusChanged(it.hasFocus) }
                )
            }
        }
    }

    OnboardingCard {
        Column(
            modifier = Modifier.padding(AppSpacing.Default),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
        ) {
            if (isNothing) {
                NothingSectionHeader(title = "LIVELLO ATTIVITÀ")
                ACTIVITY_OPTIONS_NOTHING.forEach { (key, title) ->
                    val isSelected = activityLevel == key
                    Surface(
                        shape = RoundedCornerShape(NothingCornerRadiusCompact),
                        color = if (isSelected) NothingTextDisplay else NothingSurfaceRaised,
                        border = BorderStroke(1.dp, if (isSelected) NothingTextDisplay else NothingBorderVisible),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .applePressEffect(pressedScale = 0.97f) {
                                onSelectActivity(key)
                            }
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = if (isSelected) "[•] $title" else "[ ] $title",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = NothingMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isSelected) NothingBlack else NothingTextPrimary
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = "LIVELLO DI ATTIVITÀ",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        lineBreak = LineBreak.Heading
                    ),
                    color = if (isBento) BentoBerryPink else MaterialTheme.colorScheme.primary
                )
                ACTIVITY_OPTIONS_DEFAULT.forEach { (key, info) ->
                    val isSelected = activityLevel == key
                    val optionShape = when {
                        isNeo -> RoundedCornerShape(NeoBrutalCornerRadiusMedium)
                        isBento -> RoundedCornerShape(BentoCraftCornerRadiusMedium)
                        else -> RoundedCornerShape(20.dp)
                    }
                    val optionBg = when {
                        isNeo -> if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.24f) else NeoBrutalSurface
                        isBento -> if (isSelected) BentoBerryPink.copy(alpha = 0.14f) else BentoSurfaceContainer
                        else -> if (isSelected) tintedSurfaceColor(FoodLabPalette.Blue, FoodLabPalette.CardDark, 0.14f) else FoodLabPalette.CardLow
                    }
                    val optionBorder = if (isNeo) {
                        BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
                    } else if (isSelected) {
                        tintedBorderStroke(FoodLabPalette.Blue, 0.38f)
                    } else {
                        BorderStroke(1.dp, FoodLabPalette.BorderSoft)
                    }

                    Surface(
                        shape = optionShape,
                        color = optionBg,
                        border = optionBorder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .applePressEffect(pressedScale = 0.97f) {
                                onSelectActivity(key)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = AppSpacing.Default,
                                vertical = AppSpacing.Tight
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                        ) {
                            Icon(
                                imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = when {
                                    isSelected && isBento -> BentoBerryPink
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = info.first,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (isBento) BentoCocoa else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = info.second,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingSummaryStep(
    targets: OnboardingTargets,
    useStandardPreset: Boolean,
    privacyAccepted: Boolean,
    onTogglePrivacy: (Boolean) -> Unit,
    saveErrorMessage: String?,
    onSwitchToCustom: () -> Unit
) {
    val isNothing = MaterialTheme.isNothingOs
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft

    OnboardingCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.Default),
            horizontalAlignment = if (isNothing) Alignment.Start else Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
        ) {
            if (isNothing) {
                NothingSectionHeader(
                    title = if (useStandardPreset) "PIANO STANDARD" else "PIANO CALCOLATO",
                    showAccentDot = true
                )
                NothingDotMatrixText(
                    text = "${targets.calories}",
                    dotSize = 4.dp,
                    dotSpacing = 1.5.dp,
                    charSpacing = 6.dp
                )
                Text(
                    text = "KCAL / GIORNO",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = NothingMonoFontFamily),
                    color = NothingTextSecondary
                )
                NothingStatRow(
                    label = "PROTEINE",
                    value = "${targets.protein}",
                    unit = "G",
                    valueColor = MaterialTheme.macroColors.protein
                )
                NothingStatRow(
                    label = "CARBOIDRATI",
                    value = "${targets.carbs}",
                    unit = "G",
                    valueColor = MaterialTheme.macroColors.carbs
                )
                NothingStatRow(
                    label = "GRASSI",
                    value = "${targets.fat}",
                    unit = "G",
                    valueColor = MaterialTheme.macroColors.fat,
                    showDivider = false
                )
            } else {
                Text(
                    text = if (useStandardPreset) "PIANO NUTRIZIONALE STANDARD" else "IL TUO PIANO NUTRIZIONALE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        lineBreak = LineBreak.Heading
                    ),
                    color = if (isBento) BentoBerryPink else MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    Text(
                        text = formatItalianInt(targets.calories),
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.ExtraBold
                        ).tabular,
                        color = if (isBento) BentoCocoa else Color.White
                    )
                    Text(
                        text = "KCAL / GIORNO",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isBento) BentoBerryPink else FoodLabPalette.Emerald,
                        modifier = Modifier.padding(bottom = AppSpacing.Tight)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    FoodLabMiniMacroPill(
                        text = "P ${targets.protein}g",
                        accentColor = FoodLabPalette.ProteinGreen,
                        modifier = Modifier.weight(1f)
                    )
                    FoodLabMiniMacroPill(
                        text = "C ${targets.carbs}g",
                        accentColor = FoodLabPalette.CarbsAmber,
                        modifier = Modifier.weight(1f)
                    )
                    FoodLabMiniMacroPill(
                        text = "F ${targets.fat}g",
                        accentColor = FoodLabPalette.FatCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (useStandardPreset) {
                TextButton(
                    onClick = onSwitchToCustom,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .applePressEffect(pressedScale = 0.97f)
                ) {
                    Text(
                        text = "Vuoi calcolare con età, peso e altezza?",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = when {
                            isNothing -> NothingTextDisplay
                            isBento -> BentoBerryPink
                            else -> MaterialTheme.colorScheme.primary
                        }
                    )
                }
            }
        }
    }

    // P7: Medical / Nutritional Disclaimer
    OnboardingCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.Default),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Default),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = when {
                    isNothing -> NothingRed
                    isBento -> BentoBerryPink
                    else -> MaterialTheme.colorScheme.primary
                }
            )
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
                Text(
                    text = if (isNothing) "AVVISO MEDICO-NUTRIZIONALE" else "Avviso Medico-Nutrizionale",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = if (isNothing) NothingMonoFontFamily else MaterialTheme.typography.titleSmall.fontFamily,
                        fontWeight = FontWeight.Bold,
                        lineBreak = LineBreak.Heading
                    ),
                    color = when {
                        isNothing -> NothingTextDisplay
                        isBento -> BentoCocoa
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                )
                Text(
                    text = "I fabbisogni stimati tramite le formule BMR/TDEE di Mifflin-St Jeor hanno scopo esclusivamente informativo e non costituiscono consulenza medica o nutrizionale. Consulta un professionista sanitario prima di intraprendere regimi restrittivi o in caso di patologie.",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isNothing) NothingTextSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    // P7: Mandatory Unchecked Privacy & Local/AI Consent
    val consentContainerBg = when {
        isNothing -> NothingSurface
        isNeo -> NeoBrutalSurface
        isBento -> if (privacyAccepted) BentoSurfaceVariant else BentoSurface
        else -> if (privacyAccepted) tintedSurfaceColor(FoodLabPalette.Emerald, FoodLabPalette.CardDark, 0.12f) else FoodLabPalette.CardDark
    }
    val consentBorder = when {
        isNothing || isNeo || isBento -> foodLabCardBorder()
        privacyAccepted -> tintedBorderStroke(FoodLabPalette.Emerald, 0.34f)
        else -> BorderStroke(1.dp, FoodLabPalette.BorderSoft)
    }
    Surface(
        shape = if (isNothing || isNeo || isBento) foodLabCardShape() else RoundedCornerShape(22.dp),
        color = consentContainerBg,
        border = consentBorder,
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isNeo) {
                    Modifier.neoHardShadow(
                        offset = 4.dp,
                        color = MaterialTheme.colorScheme.outline,
                        cornerRadius = NeoBrutalCornerRadiusCard
                    )
                } else {
                    Modifier
                }
            )
            .defaultMinSize(minHeight = 48.dp)
            .toggleable(
                value = privacyAccepted,
                role = Role.Checkbox,
                onValueChange = onTogglePrivacy
            )
    ) {
        Row(
            modifier = Modifier.padding(AppSpacing.Default),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Default)
        ) {
            Checkbox(
                checked = privacyAccepted,
                onCheckedChange = null,
                colors = CheckboxDefaults.colors(
                    checkedColor = when {
                        isNothing -> NothingTextDisplay
                        isBento -> BentoBerryPink
                        else -> FoodLabPalette.Emerald
                    },
                    checkmarkColor = when {
                        isNothing -> NothingBlack
                        else -> Color.Black
                    },
                    uncheckedColor = if (isNothing) NothingTextSecondary else FoodLabPalette.TextMuted
                )
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
            ) {
                Text(
                    text = "Ho preso visione dell'avviso e acconsento al trattamento dei dati",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        lineBreak = LineBreak.Heading
                    ),
                    color = when {
                        isNothing -> NothingTextDisplay
                        isBento -> BentoCocoa
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                )
                Text(
                    text = "Profilo, target e diario restano salvati localmente sul dispositivo. Le funzioni AI opzionali inviano solo le immagini o richieste da te avviate.",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isNothing) NothingTextSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (saveErrorMessage != null) {
        Text(
            text = saveErrorMessage,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = if (isNothing) NothingRed else MaterialTheme.colorScheme.error
        )
    }
}

@Composable
private fun OnboardingBottomBar(
    currentStep: Int,
    isSaving: Boolean,
    canComplete: Boolean,
    isNothing: Boolean,
    isNeo: Boolean,
    isBento: Boolean,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    val ctaText = when (currentStep) {
        STEP_SUMMARY -> if (isSaving) "Salvataggio..." else "Completa e Inizia"
        else -> "Avanti"
    }
    val nextEnabled = when (currentStep) {
        STEP_SUMMARY -> canComplete
        else -> !isSaving
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
    ) {
        if (currentStep == STEP_SUMMARY && !canComplete && !isSaving) {
            Text(
                text = "Spunta la presa visione Privacy per completare la configurazione.",
                style = MaterialTheme.typography.bodySmall,
                color = if (isNothing) NothingTextSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Default),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (currentStep > STEP_GOAL) {
                if (isNothing) {
                    NothingPillButton(
                        text = "INDIETRO",
                        onClick = onBack,
                        isPrimary = false,
                        enabled = !isSaving,
                        minHeight = 52.dp,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    OutlinedButton(
                        onClick = onBack,
                        enabled = !isSaving,
                        shape = RoundedCornerShape(
                            when {
                                isNeo -> NeoBrutalCornerRadiusMedium
                                isBento -> BentoCraftCornerRadiusMedium
                                else -> 18.dp
                            }
                        ),
                        contentPadding = PaddingValues(start = 12.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
                        border = when {
                            isNeo -> BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
                            isBento -> BorderStroke(2.dp, BentoBorder)
                            else -> BorderStroke(1.dp, FoodLabPalette.BorderSoft)
                        },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isBento) BentoSurfaceContainerHigh else FoodLabPalette.CardElevated,
                            contentColor = if (isBento) BentoCocoa else Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 54.dp)
                            .then(if (!isSaving) Modifier.applePressEffect(pressedScale = 0.97f) else Modifier)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(AppSpacing.Default).offset(x = (-1).dp)
                        )
                        Spacer(modifier = Modifier.width(AppSpacing.Tight))
                        Text(
                            text = "Indietro",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            if (isNothing) {
                NothingPillButton(
                    text = ctaText.uppercase(),
                    onClick = onNext,
                    isPrimary = true,
                    enabled = nextEnabled,
                    minHeight = 52.dp,
                    modifier = Modifier.weight(if (currentStep > STEP_GOAL) 1.4f else 1f)
                )
            } else {
                Button(
                    onClick = onNext,
                    enabled = nextEnabled,
                    shape = RoundedCornerShape(
                        when {
                            isNeo -> NeoBrutalCornerRadiusMedium
                            isBento -> BentoCraftCornerRadiusMedium
                            else -> 18.dp
                        }
                    ),
                    contentPadding = PaddingValues(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when {
                            isBento -> BentoBerryPink
                            currentStep == STEP_SUMMARY -> FoodLabPalette.Emerald
                            else -> FoodLabPalette.Blue
                        },
                        contentColor = Color.Black
                    ),
                    border = if (isNeo) BorderStroke(2.dp, MaterialTheme.colorScheme.outline) else null,
                    modifier = Modifier
                        .weight(if (currentStep > STEP_GOAL) 1.4f else 1f)
                        .defaultMinSize(minHeight = 54.dp)
                        .then(if (nextEnabled) Modifier.applePressEffect(pressedScale = 0.97f) else Modifier)
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(AppSpacing.Default),
                            strokeWidth = 2.dp,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.width(AppSpacing.Tight))
                    }
                    Text(
                        text = ctaText,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    if (currentStep < STEP_SUMMARY && !isSaving) {
                        Spacer(modifier = Modifier.width(AppSpacing.Tight))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(AppSpacing.Default).offset(x = 1.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingMacroBadge(label: String, value: String, color: Color) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
    ) {
        Surface(
            shape = if (isNeo) RoundedCornerShape(8.dp) else RoundedCornerShape(12.dp),
            color = when {
                isNeo -> color.copy(alpha = 0.22f)
                isBento -> BentoSurfaceContainer
                else -> color.copy(alpha = 0.15f)
            },
            border = if (isNeo) BorderStroke(2.dp, MaterialTheme.colorScheme.outline) else null
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (isNeo || isBento) FontWeight.Black else FontWeight.Bold
                ).tabular,
                color = if (isNeo) MaterialTheme.colorScheme.onSurface else color,
                modifier = Modifier.padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isNeo || isBento) FontWeight.Bold else FontWeight.SemiBold
            ),
            color = if (isBento) BentoCocoa else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
