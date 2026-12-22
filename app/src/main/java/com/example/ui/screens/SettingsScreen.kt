package com.example.ui.screens

import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DailyTarget
import com.example.ui.SettingsViewModel
import com.example.ui.foundation.AppleSprings
import com.example.ui.foundation.CurtainModalOverlay
import com.example.ui.foundation.animatorDurationScale
import com.example.ui.theme.*
import com.example.util.LocalPreferencesManager
import com.example.util.LocalSoundManager
import com.example.util.NotificationScheduler
import com.example.util.ThemeSkin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val SETTINGS_DAY_OPTIONS = listOf("FIXED", "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY")
private val SETTINGS_DAY_LABELS = mapOf(
    "FIXED" to "Tutti",
    "MONDAY" to "Lun",
    "TUESDAY" to "Mar",
    "WEDNESDAY" to "Mer",
    "THURSDAY" to "Gio",
    "FRIDAY" to "Ven",
    "SATURDAY" to "Sab",
    "SUNDAY" to "Dom"
)
private val SETTINGS_THEME_ROWS = listOf(
    listOf(ThemeSkin.ORIGINAL, ThemeSkin.RETRO_DARK),
    listOf(ThemeSkin.NEO_BRUTALISM, ThemeSkin.BENTO_CRAFT),
    listOf(ThemeSkin.NOTHING_OS)
)

@Composable
private fun IosSectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val isNothing = MaterialTheme.isNothingOs
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = if (isNothing || isNeo || isBento) FontWeight.Black else FontWeight.SemiBold,
            letterSpacing = if (isNothing) 1.2.sp else 0.8.sp,
            fontSize = 11.sp,
            fontFamily = if (isNothing) androidx.compose.ui.text.font.FontFamily.Monospace else null
        ),
        color = when {
            isNothing -> NothingTextSecondary
            isNeo -> MaterialTheme.colorScheme.onSurface
            isBento -> BentoCocoa
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        modifier = modifier
            .padding(start = AppSpacing.Tight, bottom = AppSpacing.Micro, top = AppSpacing.Micro)
            .semantics { heading() }
    )
}

@Composable
private fun IosGroupCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val isNothing = MaterialTheme.isNothingOs
    val shape = when {
        isNothing -> RoundedCornerShape(NothingCornerRadiusCard)
        isNeo -> RoundedCornerShape(NeoBrutalCornerRadiusCard)
        isBento -> RoundedCornerShape(BentoCraftCornerRadiusCard)
        else -> RoundedCornerShape(AppleCornerRadiusMedium)
    }
    val border = when {
        isNothing -> BorderStroke(1.dp, NothingBorderVisible)
        isNeo -> BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
        isBento -> BorderStroke(1.8.dp, BentoBorder)
        else -> null
    }
    val bg = when {
        isNothing -> NothingSurface
        isNeo -> MaterialTheme.colorScheme.surface
        isBento -> BentoSurface
        else -> MaterialTheme.colorScheme.surfaceContainer
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isNothing) Modifier
                else if (isNeo) Modifier.neoHardShadow(offset = 3.5.dp, color = MaterialTheme.colorScheme.outline, cornerRadius = NeoBrutalCornerRadiusCard)
                else if (isBento) Modifier.shadow(
                    elevation = 4.dp,
                    shape = shape,
                    spotColor = BentoCocoa.copy(alpha = 0.12f),
                    ambientColor = BentoCocoa.copy(alpha = 0.08f)
                )
                else Modifier
            ),
        shape = shape,
        border = border,
        colors = CardDefaults.cardColors(containerColor = bg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = AppSpacing.Micro),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight),
            content = content
        )
    }
}

private enum class SettingsCategory(val title: String, val icon: ImageVector) {
    TARGETS("Obiettivi", Icons.Default.TrackChanges),
    HEALTH("Salute", Icons.AutoMirrored.Filled.DirectionsWalk),
    APPEARANCE("Aspetto", Icons.Default.Palette),
    DATA("Dati & Info", Icons.Default.Shield)
}

private val SETTINGS_CATEGORY_TITLES = SettingsCategory.entries.map { it.title }

@Composable
private fun IosIconTile(
    icon: ImageVector,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    iconTint: Color? = null
) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val isNothing = MaterialTheme.isNothingOs
    val isBento = MaterialTheme.isBentoCraft
    val colorScheme = MaterialTheme.colorScheme
    val shape = when {
        isNothing -> RoundedCornerShape(concentricCornerRadius(NothingCornerRadiusCard, AppSpacing.Tight, 1.dp))
        isNeo -> RoundedCornerShape(concentricCornerRadius(NeoBrutalCornerRadiusCard, AppSpacing.Tight, 2.dp))
        isBento -> RoundedCornerShape(concentricCornerRadius(BentoCraftCornerRadiusCard, AppSpacing.Tight, 1.8.dp))
        else -> RoundedCornerShape(concentricCornerRadius(AppleCornerRadiusMedium, AppSpacing.Tight))
    }
    val resolvedTint = iconTint ?: when {
        isNothing -> NothingTextDisplay
        isNeo && backgroundColor == NeoBrutalAmber -> MaterialTheme.colorScheme.outline
        backgroundColor == colorScheme.primary -> colorScheme.onPrimary
        backgroundColor == colorScheme.secondary -> colorScheme.onSecondary
        backgroundColor == colorScheme.tertiary -> colorScheme.onTertiary
        backgroundColor == colorScheme.error -> colorScheme.onError
        backgroundColor.luminance() > 0.45f -> colorScheme.onSurface
        else -> colorScheme.onPrimary
    }
    Box(
        modifier = modifier
            .size(AppSpacing.Section)
            .clip(shape)
            .background(if (isNothing) NothingSurfaceRaised else backgroundColor)
            .then(
                when {
                    isNothing -> Modifier.border(1.dp, NothingBorderVisible, shape)
                    isNeo -> Modifier.border(1.5.dp, MaterialTheme.colorScheme.outline, shape)
                    else -> Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = resolvedTint,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun IosSettingsRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String? = null,
    trailing: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    subtitleDetail: String? = null,
    onClick: (() -> Unit)? = null
) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val haptic = LocalHapticFeedback.current
    val soundManager = LocalSoundManager.current

    val rowModifier = if (onClick != null) {
        modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = AppSpacing.Macro)
            .applePressEffect(pressedScale = 0.97f) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                soundManager.playSound("click")
                onClick()
            }
    } else {
        modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = AppSpacing.Macro)
    }

    Row(
        modifier = rowModifier.padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight),
            modifier = Modifier.weight(1f)
        ) {
            IosIconTile(icon = icon, backgroundColor = iconBg)
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro / 2)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (isNeo) FontWeight.Bold else FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!subtitleDetail.isNullOrBlank()) {
                    val extDot = subtitleDetail.lastIndexOf('.')
                    if (extDot in 1 until subtitleDetail.lastIndex) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = subtitleDetail.substring(0, extDot),
                                style = MaterialTheme.typography.labelSmall.tabular,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Text(
                                text = subtitleDetail.substring(extDot),
                                style = MaterialTheme.typography.labelSmall.tabular,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1
                            )
                        }
                    } else {
                        val ellipsizedDetail = remember(subtitleDetail) {
                            if (subtitleDetail.length > 34) {
                                val half = 16
                                "${subtitleDetail.take(half)}…${subtitleDetail.takeLast(17)}"
                            } else subtitleDetail
                        }
                        Text(
                            text = ellipsizedDetail,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp).tabular,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        trailing()
    }
}

@Composable
private fun IosTargetControlRow(
    label: String,
    value: Float,
    unit: String,
    valueRange: ClosedFloatingPointRange<Float>,
    stepSize: Float = 1f,
    accentColor: Color,
    icon: ImageVector,
    onValueChange: (Float) -> Unit
) {
    val isNeo = MaterialTheme.isNeoBrutalist
    val isNothing = MaterialTheme.isNothingOs
    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current
    var isFocused by remember { mutableStateOf(false) }
    var textValue by rememberSaveable { mutableStateOf(value.roundToInt().toString()) }
    var lastHapticStep by remember(stepSize) { mutableIntStateOf((value / stepSize).roundToInt()) }
    LaunchedEffect(value, isFocused) {
        if (!isFocused) {
            textValue = value.roundToInt().toString()
        }
    }
    val commitTextInput: () -> Unit = {
        val parsed = textValue.toFloatOrNull()
        if (parsed != null) {
            val clamped = parsed.coerceIn(valueRange.start, valueRange.endInclusive)
            textValue = clamped.roundToInt().toString()
            onValueChange(clamped)
        } else {
            textValue = value.roundToInt().toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight),
                modifier = Modifier.weight(1f)
            ) {
                IosIconTile(icon = icon, backgroundColor = accentColor)
                Column {
                    Text(
                        text = if (isNothing) label.uppercase() else label,
                        style = if (isNothing) NothingTypeScale.Label.copy(color = NothingTextSecondary) else MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (isNeo) FontWeight.Bold else FontWeight.SemiBold
                        ),
                        color = if (isNothing) NothingTextSecondary else MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${value.roundToInt()} ${if (isNothing) unit.uppercase() else unit}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = if (isNothing) NothingMonoFontFamily else null,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                isNothing -> NothingTextDisplay
                                isNeo -> Color.Black
                                else -> accentColor
                            }
                        ).tabular,
                        maxLines = 1
                    )
                }
            }

            // Stepper Box (- [Valore] +)
            val stepperShape = when {
                isNothing -> RoundedCornerShape(NothingCornerRadiusCompact)
                isNeo -> RoundedCornerShape(AppSpacing.Tight)
                else -> RoundedCornerShape(AppleCornerRadiusSmall)
            }
            val stepperBorder = when {
                isNothing -> BorderStroke(1.dp, NothingBorderVisible)
                isNeo -> BorderStroke(1.5.dp, Color.Black)
                else -> BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            }
            val stepperBg = when {
                isNothing -> NothingSurfaceRaised
                isNeo -> MaterialTheme.colorScheme.surfaceContainerLow
                else -> MaterialTheme.colorScheme.surfaceContainerHigh
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(stepperShape)
                    .background(stepperBg)
                    .border(stepperBorder.width, stepperBorder.brush, stepperShape)
                    .defaultMinSize(minHeight = AppSpacing.Macro)
            ) {
                Box(
                    modifier = Modifier
                        .size(AppSpacing.Macro)
                        .semantics { contentDescription = "Diminuisci $label" }
                        .clickable(role = Role.Button) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val next = (value - stepSize).coerceIn(valueRange.start, valueRange.endInclusive)
                            textValue = next.roundToInt().toString()
                            onValueChange(next)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "-",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = if (isNothing) NothingMonoFontFamily else null,
                            fontWeight = FontWeight.Bold
                        ).tabular,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .padding(horizontal = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    BasicTextField(
                        value = textValue,
                        onValueChange = { input ->
                            textValue = input
                        },
                        textStyle = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = if (isNothing) NothingMonoFontFamily else null,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        ).tabular,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                commitTextInput()
                                focusManager.clearFocus()
                            }
                        ),
                        singleLine = true,
                        cursorBrush = SolidColor(if (isNothing) NothingTextDisplay else accentColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { focusState ->
                                val wasFocused = isFocused
                                isFocused = focusState.isFocused
                                if (wasFocused && !focusState.isFocused) {
                                    commitTextInput()
                                }
                            }
                    )
                }

                Box(
                    modifier = Modifier
                        .size(AppSpacing.Macro)
                        .semantics { contentDescription = "Aumenta $label" }
                        .clickable(role = Role.Button) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val next = (value + stepSize).coerceIn(valueRange.start, valueRange.endInclusive)
                            textValue = next.roundToInt().toString()
                            onValueChange(next)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "+",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = if (isNothing) NothingMonoFontFamily else null,
                            fontWeight = FontWeight.Bold
                        ).tabular,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = { raw ->
                val snapped = ((raw / stepSize).roundToInt() * stepSize).coerceIn(valueRange.start, valueRange.endInclusive)
                val stepIdx = (snapped / stepSize).roundToInt()
                if (stepIdx != lastHapticStep) {
                    lastHapticStep = stepIdx
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                textValue = snapped.roundToInt().toString()
                onValueChange(snapped)
            },
            valueRange = valueRange,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = AppSpacing.Macro),
            colors = SliderDefaults.colors(
                thumbColor = when {
                    isNothing -> NothingTextDisplay
                    isNeo -> Color.Black
                    else -> accentColor
                },
                activeTrackColor = if (isNothing) NothingTextDisplay else accentColor,
                inactiveTrackColor = if (isNothing) NothingBorder else MaterialTheme.colorScheme.surfaceContainerHighest
            )
        )
    }
}

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateToOnboarding: () -> Unit = {}
) {
    val soundManager = LocalSoundManager.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val isNeo = MaterialTheme.isNeoBrutalist
    val isNothing = MaterialTheme.isNothingOs

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    var selectedCategory by rememberSaveable { mutableStateOf(SettingsCategory.TARGETS) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isNothing) NothingBlack else MaterialTheme.colorScheme.background)
    ) {
        // Sticky Header & Category Bar
        if (isNothing) {
            NothingScreenTopBar(
                title = "Impostazioni",
                subtitle = "TARGETS · THEME",
                showLiveDot = true
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight)
            ) {
                NothingSegmentedControl(
                    options = SETTINGS_CATEGORY_TITLES,
                    selectedIndex = selectedCategory.ordinal,
                    onSelect = { idx ->
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        soundManager.playSound("click")
                        selectedCategory = SettingsCategory.entries[idx]
                    },
                    modifier = Modifier.defaultMinSize(minHeight = AppSpacing.Macro)
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
            ) {
                FoodLabScreenHeader(
                    title = "Impostazioni",
                    subtitle = "Preferenze, obiettivi e sistema"
                )

                // Segmented Category Switcher (Apple Health Style)
                val barOuterRadius = if (isNeo) AppSpacing.Tight else 12.dp
                val barShape = RoundedCornerShape(barOuterRadius)
                val pillShape = RoundedCornerShape(
                    concentricCornerRadius(barOuterRadius, AppSpacing.Micro, if (isNeo) 2.dp else 0.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (isNeo) Modifier.neoHardShadow(offset = 2.5.dp, color = Color.Black, cornerRadius = AppSpacing.Tight)
                            else Modifier
                        )
                        .clip(barShape)
                        .background(if (isNeo) Color.White else MaterialTheme.colorScheme.surfaceContainerHigh)
                        .then(
                            if (isNeo) Modifier.border(2.dp, Color.Black, barShape)
                            else Modifier
                        )
                        .padding(AppSpacing.Micro),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
                ) {
                    SettingsCategory.entries.forEach { cat ->
                        val isSelected = cat == selectedCategory
                        val pillBg = if (isSelected) {
                            if (isNeo) NeoBrutalAmber else MaterialTheme.colorScheme.primary
                        } else Color.Transparent
                        val pillFg = if (isSelected) {
                            if (isNeo) Color.Black else MaterialTheme.colorScheme.onPrimary
                        } else MaterialTheme.colorScheme.onSurfaceVariant

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = AppSpacing.Macro)
                                .clip(pillShape)
                                .background(pillBg)
                                .then(
                                    if (isSelected && isNeo) Modifier.border(1.5.dp, Color.Black, pillShape)
                                    else Modifier
                                )
                                .clickable(role = Role.Button) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    soundManager.playSound("click")
                                    selectedCategory = cat
                                }
                                .padding(vertical = AppSpacing.Tight),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro)
                            ) {
                                Icon(
                                    imageVector = cat.icon,
                                    contentDescription = null,
                                    tint = pillFg,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = cat.title,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 11.sp
                                    ),
                                    color = pillFg,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }

        // Scrollable Body for Selected Category
        val motionAllowed = animatorDurationScale() > 0f
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
        ) {
            AnimatedContent(
                targetState = selectedCategory,
                transitionSpec = {
                    if (motionAllowed) {
                        val forward = targetState.ordinal >= initialState.ordinal
                        val enterOffset: (Int) -> Int = { fullWidth -> if (forward) fullWidth else -fullWidth }
                        val exitOffset: (Int) -> Int = { fullWidth -> if (forward) -fullWidth else fullWidth }
                        (slideInHorizontally(animationSpec = AppleSprings.DefaultOffset, initialOffsetX = enterOffset) +
                            fadeIn(animationSpec = tween(150))) togetherWith
                            (slideOutHorizontally(animationSpec = AppleSprings.DefaultOffset, targetOffsetX = exitOffset) +
                                fadeOut(animationSpec = tween(100)))
                    } else {
                        EnterTransition.None togetherWith ExitTransition.None
                    }
                },
                label = "settings_category_content"
            ) { category ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
                ) {
                    when (category) {
                        SettingsCategory.TARGETS -> TargetsSettingsTab(
                            viewModel = viewModel,
                            onNavigateToOnboarding = onNavigateToOnboarding
                        )
                        SettingsCategory.HEALTH -> HealthSettingsTab()
                        SettingsCategory.APPEARANCE -> AppearanceSettingsTab()
                        SettingsCategory.DATA -> DataSettingsTab(viewModel = viewModel)
                    }
                }
            }

            Spacer(modifier = Modifier.height(140.dp))
        }
    }
}

@Composable
private fun TargetsSettingsTab(
    viewModel: SettingsViewModel,
    onNavigateToOnboarding: () -> Unit
) {
    val soundManager = LocalSoundManager.current
    val haptic = LocalHapticFeedback.current
    val isNeo = MaterialTheme.isNeoBrutalist
    val isNothing = MaterialTheme.isNothingOs

    val allTargets by viewModel.allTargets.collectAsStateWithLifecycle()
    var selectedTargetKey by remember { mutableStateOf("FIXED") }

    val currentSelectedTarget = remember(allTargets, selectedTargetKey) {
        allTargets.find { it.dateString == selectedTargetKey } ?: DailyTarget(selectedTargetKey)
    }

    var calories by remember(currentSelectedTarget) { mutableFloatStateOf(currentSelectedTarget.targetCalories.toFloat()) }
    var protein by remember(currentSelectedTarget) { mutableFloatStateOf(currentSelectedTarget.targetProtein.toFloat()) }
    var carbs by remember(currentSelectedTarget) { mutableFloatStateOf(currentSelectedTarget.targetCarbs.toFloat()) }
    var fat by remember(currentSelectedTarget) { mutableFloatStateOf(currentSelectedTarget.targetFat.toFloat()) }

    val proteinCals = protein * 4f
    val carbsCals = carbs * 4f
    val fatCals = fat * 9f
    val totalMacroCals = proteinCals + carbsCals + fatCals
    val totalMacroPct = if (calories > 0) ((totalMacroCals / calories) * 100).roundToInt() else 0
    val proteinPct = if (calories > 0) ((proteinCals / calories) * 100).roundToInt() else 0
    val carbsPct = if (calories > 0) ((carbsCals / calories) * 100).roundToInt() else 0
    val fatPct = if (calories > 0) ((fatCals / calories) * 100).roundToInt() else 0
    val isExact100 = totalMacroPct in 99..101

    // 1. TDEE Wizard Card
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
        IosSectionHeader(title = "Fabbisogno Calorico (TDEE)")
        IosGroupCard {
            IosSettingsRow(
                icon = Icons.Default.Calculate,
                iconBg = MaterialTheme.colorScheme.primary,
                title = "Calcolo Fabbisogno (TDEE)",
                subtitle = "Ricalcola calorie e macro con la guida",
                trailing = {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                onClick = onNavigateToOnboarding
            )
        }
    }

    // 2. Daily Nutritional Goals Card
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
        IosSectionHeader(title = "Obiettivo Giornaliero (${calories.roundToInt()} kcal)")
        IosGroupCard {
            Column(modifier = Modifier.padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight)) {
                Text(
                    "GIORNO OBIETTIVO",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(AppSpacing.Tight))
                val chipShape = when {
                    isNothing -> RoundedCornerShape(NothingCornerRadiusCompact)
                    isNeo -> RoundedCornerShape(AppSpacing.Tight)
                    else -> RoundedCornerShape(AppSpacing.Tight)
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    SETTINGS_DAY_OPTIONS.forEach { opt ->
                        val selected = opt == selectedTargetKey
                        val chipBg = when {
                            isNothing -> if (selected) NothingTextDisplay else NothingSurfaceRaised
                            isNeo -> if (selected) NeoBrutalAmber else Color.White
                            else -> if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
                        }
                        val chipText = when {
                            isNothing -> if (selected) NothingBlack else NothingTextSecondary
                            isNeo -> Color.Black
                            else -> if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        }

                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = AppSpacing.Macro, minHeight = AppSpacing.Macro)
                                .clip(chipShape)
                                .background(chipBg)
                                .then(
                                    when {
                                        isNothing -> Modifier.border(1.dp, if (selected) NothingTextDisplay else NothingBorderVisible, chipShape)
                                        isNeo -> Modifier.border(1.5.dp, Color.Black, chipShape)
                                        else -> Modifier
                                    }
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    selectedTargetKey = opt
                                }
                                .padding(horizontal = AppSpacing.Tight, vertical = AppSpacing.Micro),
                            contentAlignment = Alignment.Center
                        ) {
                            val label = SETTINGS_DAY_LABELS[opt] ?: opt
                            Text(
                                text = if (isNothing) label.uppercase() else label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = if (isNothing) NothingMonoFontFamily else null,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = chipText
                            )
                        }
                    }
                }
            }

            // Macro Distribution Ratio Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val balanceColor = if (isExact100) MaterialTheme.macroColors.protein else MaterialTheme.macroColors.calories
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppSpacing.Micro)) {
                        Icon(
                            imageVector = if (isExact100) Icons.Default.CheckCircle else Icons.Default.Info,
                            contentDescription = null,
                            tint = balanceColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (isExact100) "Bilancio 100% (${calories.roundToInt()} kcal)" else "Macro: $totalMacroPct% (${totalMacroCals.roundToInt()}/${calories.roundToInt()} kcal)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold).tabular,
                            color = balanceColor
                        )
                    }
                    Text(
                        text = "${carbsPct}% C • ${proteinPct}% P • ${fatPct}% F",
                        style = MaterialTheme.typography.labelSmall.tabular,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(AppSpacing.Tight)
                        .clip(RoundedCornerShape(AppSpacing.Micro))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(modifier = Modifier.weight(carbsPct.coerceAtLeast(1).toFloat()).fillMaxHeight().background(MaterialTheme.macroColors.carbs))
                    Box(modifier = Modifier.weight(proteinPct.coerceAtLeast(1).toFloat()).fillMaxHeight().background(MaterialTheme.macroColors.protein))
                    Box(modifier = Modifier.weight(fatPct.coerceAtLeast(1).toFloat()).fillMaxHeight().background(MaterialTheme.macroColors.fat))
                }
            }

            IosTargetControlRow(
                label = "Calorie Giornaliere",
                value = calories,
                unit = "kcal",
                valueRange = 1000f..4500f,
                stepSize = 50f,
                accentColor = MaterialTheme.macroColors.calories,
                icon = Icons.Default.LocalFireDepartment,
                onValueChange = { calories = it }
            )

            IosTargetControlRow(
                label = "Carboidrati",
                value = carbs,
                unit = "g",
                valueRange = 30f..500f,
                stepSize = 5f,
                accentColor = MaterialTheme.macroColors.carbs,
                icon = Icons.Default.Grain,
                onValueChange = { carbs = it }
            )

            IosTargetControlRow(
                label = "Proteine",
                value = protein,
                unit = "g",
                valueRange = 30f..350f,
                stepSize = 5f,
                accentColor = MaterialTheme.macroColors.protein,
                icon = Icons.Default.EggAlt,
                onValueChange = { protein = it }
            )

            IosTargetControlRow(
                label = "Grassi",
                value = fat,
                unit = "g",
                valueRange = 15f..200f,
                stepSize = 5f,
                accentColor = MaterialTheme.macroColors.fat,
                icon = Icons.Default.Opacity,
                onValueChange = { fat = it }
            )

            // Save Button
            Box(modifier = Modifier.padding(AppSpacing.Default)) {
                if (isNothing) {
                    NothingPillButton(
                        text = "SALVA OBIETTIVO ($selectedTargetKey)",
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            soundManager.playSound("click")
                            viewModel.updateDailyTarget(
                                dateString = selectedTargetKey,
                                calories = calories.roundToInt(),
                                protein = protein.roundToInt(),
                                carbs = carbs.roundToInt(),
                                fat = fat.roundToInt()
                            )
                        },
                        isPrimary = true,
                        modifier = Modifier.fillMaxWidth(),
                        minHeight = AppSpacing.Macro
                    )
                } else {
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            soundManager.playSound("click")
                            viewModel.updateDailyTarget(
                                dateString = selectedTargetKey,
                                calories = calories.roundToInt(),
                                protein = protein.roundToInt(),
                                carbs = carbs.roundToInt(),
                                fat = fat.roundToInt()
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isNeo) NeoBrutalAmber else MaterialTheme.colorScheme.primary,
                            contentColor = if (isNeo) Color.Black else MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = if (isNeo) RoundedCornerShape(AppSpacing.Tight) else RoundedCornerShape(12.dp),
                        border = if (isNeo) BorderStroke(2.dp, Color.Black) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = AppSpacing.Macro)
                            .then(
                                if (isNeo) Modifier.neoHardShadow(offset = 2.5.dp, color = Color.Black, cornerRadius = AppSpacing.Tight)
                                else Modifier
                            )
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(AppSpacing.Tight))
                        Text(
                            "SALVA OBIETTIVO ($selectedTargetKey)",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HealthSettingsTab() {
    val soundManager = LocalSoundManager.current
    val context = LocalContext.current
    val preferencesManager = LocalPreferencesManager.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val stepGoal by preferencesManager.stepGoal.collectAsStateWithLifecycle()
    var steps by remember(stepGoal) { mutableFloatStateOf(stepGoal.toFloat()) }

    // Debounce widget refresh while dragging step goal slider, off Main thread
    LaunchedEffect(steps) {
        val targetSteps = steps.roundToInt()
        if (targetSteps != stepGoal) {
            delay(250)
            preferencesManager.setStepGoal(targetSteps)
            kotlinx.coroutines.withContext(Dispatchers.IO) {
                com.example.util.WidgetUpdater.updateAllWidgets(context)
            }
        }
    }

    val hcManager = remember { (context.applicationContext as com.example.FoodLabApplication).healthConnectManager }
    val isHcAuthorized by hcManager.isAuthorized.collectAsStateWithLifecycle()
    val hcDailyData by hcManager.dailyData.collectAsStateWithLifecycle()
    val hcAvailability = remember { hcManager.checkAvailability() }

    val hcPermissionLauncher = rememberLauncherForActivityResult(
        contract = androidx.health.connect.client.PermissionController.createRequestPermissionResultContract()
    ) { granted: Set<String> ->
        scope.launch {
            val isAuthorized = hcManager.checkPermissionsGranted()
            if (isAuthorized || granted.isNotEmpty()) {
                hcManager.syncDailyData()
                Toast.makeText(context, "Health Connect connesso", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Permessi negati", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                scope.launch {
                    hcManager.checkPermissionsGranted()
                    if (hcManager.isAuthorized.value) {
                        hcManager.syncDailyData()
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // 1. Daily Steps
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
        IosSectionHeader(title = "Passi Giornalieri")
        IosGroupCard {
            IosTargetControlRow(
                label = "Obiettivo Passi",
                value = steps,
                unit = "passi",
                valueRange = 2000f..30000f,
                stepSize = 500f,
                accentColor = MaterialTheme.colorScheme.tertiary,
                icon = Icons.AutoMirrored.Filled.DirectionsWalk,
                onValueChange = { steps = it }
            )
        }
    }

    // 2. Health Connect
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
        IosSectionHeader(title = "Google Health Connect")
        IosGroupCard {
            val isAvailable = hcAvailability == com.example.util.HealthConnectAvailability.AVAILABLE
            IosSettingsRow(
                icon = Icons.Default.Favorite,
                iconBg = MaterialTheme.colorScheme.error,
                title = "Health Connect",
                subtitle = if (isHcAuthorized) "Sincronizzazione attiva con smartwatch" else "Collega Google Fit e dispositivi indossabili",
                trailing = {
                    val badgeText = when {
                        !isAvailable -> "Non Disp."
                        isHcAuthorized -> "Attivo"
                        else -> "Disconnesso"
                    }
                    val badgeColor = when {
                        isHcAuthorized -> MaterialTheme.macroColors.protein
                        !isAvailable -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Surface(
                        color = badgeColor.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(AppSpacing.Tight),
                        border = BorderStroke(0.8.dp, badgeColor.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = AppSpacing.Tight, vertical = AppSpacing.Micro)
                        )
                    }
                }
            )

            if (isHcAuthorized) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(AppleCornerRadiusSmall))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .padding(vertical = AppSpacing.Tight, horizontal = AppSpacing.Default),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Passi", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${hcDailyData.steps}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold).tabular)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Calorie Bruciate", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${hcDailyData.caloriesBurned.roundToInt()} kcal", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold).tabular, color = MaterialTheme.macroColors.calories)
                        }
                        if (hcDailyData.latestWeightKg != null) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Ultimo Peso", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("%.1f kg".format(hcDailyData.latestWeightKg), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold).tabular, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                    ) {
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                soundManager.playSound("click")
                                scope.launch {
                                    val res = hcManager.syncDailyData()
                                    if (res.isSuccess) {
                                        val data = res.getOrThrow()
                                        kotlinx.coroutines.withContext(Dispatchers.IO) {
                                            val todaySteps = com.example.util.StepCounterStore.savedSteps(context)
                                            if (data.steps.toInt() > todaySteps) {
                                                com.example.util.StepCounterStore.setSteps(context, data.steps.toInt())
                                            }
                                            com.example.util.WidgetUpdater.updateAllWidgets(context)
                                        }
                                        Toast.makeText(context, "Sincronizzato", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "Errore di sincronizzazione", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = AppSpacing.Macro),
                            shape = RoundedCornerShape(AppleCornerRadiusSmall),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(AppSpacing.Micro))
                            Text("Sincronizza Ora", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }

                        TextButton(
                            onClick = { hcManager.openSettings(context) },
                            modifier = Modifier.defaultMinSize(minHeight = AppSpacing.Macro)
                        ) {
                            Text("Gestisci", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            } else if (isAvailable) {
                val primaryAccent = MaterialTheme.colorScheme.primary
                Box(modifier = Modifier.padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight)) {
                    Button(
                        onClick = {
                            try {
                                hcPermissionLauncher.launch(hcManager.permissions)
                            } catch (e: Exception) {
                                hcManager.openSettings(context)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = AppSpacing.Macro),
                        shape = RoundedCornerShape(AppleCornerRadiusSmall),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryAccent.copy(alpha = 0.15f),
                            contentColor = primaryAccent
                        ),
                        border = BorderStroke(1.dp, primaryAccent.copy(alpha = 0.35f))
                    ) {
                        Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(16.dp), tint = primaryAccent)
                        Spacer(modifier = Modifier.width(AppSpacing.Tight))
                        Text(
                            "Connetti Google Health Connect",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = primaryAccent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppearanceSettingsTab() {
    val soundManager = LocalSoundManager.current
    val context = LocalContext.current
    val preferencesManager = LocalPreferencesManager.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val isNeo = MaterialTheme.isNeoBrutalist
    val isNothing = MaterialTheme.isNothingOs

    val activeTheme by preferencesManager.themeSkin.collectAsStateWithLifecycle()
    val syncStepsEnabled by preferencesManager.syncSteps.collectAsStateWithLifecycle()
    val soundEffectsEnabled by preferencesManager.soundEnabled.collectAsStateWithLifecycle()
    val notificationsEnabled by preferencesManager.notificationsEnabled.collectAsStateWithLifecycle()

    val activityPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> preferencesManager.setSyncSteps(granted) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        preferencesManager.setNotificationsEnabled(granted)
        NotificationScheduler.scheduleReminders(context, granted)
    }

    // 1. Theme Selection Card
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
        IosSectionHeader(title = "Tema dell'Applicazione")
        IosGroupCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
            ) {
                val outerSelectorRadius = if (isNeo) NeoBrutalCornerRadiusCard else AppleCornerRadiusMedium
                val themePillShape = RoundedCornerShape(concentricCornerRadius(outerSelectorRadius, AppSpacing.Tight))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(outerSelectorRadius))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .padding(AppSpacing.Tight),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    for (rowThemes in SETTINGS_THEME_ROWS) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                        ) {
                            for (theme in rowThemes) {
                                val isSelected = theme == activeTheme
                                val skinColorScheme = colorSchemeForSkin(theme)
                                val pillBg = if (isSelected) {
                                    if (isNeo) skinColorScheme.primaryContainer else skinColorScheme.primary
                                } else Color.Transparent
                                val pillFg = if (isSelected) {
                                    if (isNeo) skinColorScheme.onPrimaryContainer else skinColorScheme.onPrimary
                                } else MaterialTheme.colorScheme.onSurfaceVariant

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = AppSpacing.Macro)
                                        .clip(themePillShape)
                                        .background(pillBg)
                                        .then(
                                            if (isSelected && theme == ThemeSkin.NOTHING_OS) Modifier.border(1.5.dp, NothingBorderVisible, themePillShape)
                                            else if (isSelected && isNeo) Modifier.border(1.5.dp, MaterialTheme.colorScheme.outline, themePillShape)
                                            else if (isSelected && theme == ThemeSkin.BENTO_CRAFT) Modifier.border(1.5.dp, BentoBorder, themePillShape)
                                            else Modifier
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            soundManager.playSound("click")
                                            preferencesManager.setThemeSkin(theme)
                                            scope.launch(Dispatchers.IO) {
                                                com.example.util.WidgetUpdater.updateAllWidgets(context)
                                            }
                                        }
                                        .padding(vertical = AppSpacing.Tight, horizontal = AppSpacing.Tight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(AppSpacing.Tight)
                                                .clip(CircleShape)
                                                .background(themePreviewColor(theme))
                                        )
                                        Text(
                                            text = theme.displayName,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                                fontSize = 11.sp
                                            ),
                                            color = pillFg,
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
        }
    }

    // 2. Preferences Card
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
        IosSectionHeader(title = "Preferenze di Sistema")
        IosGroupCard {
            val onSoundToggle: (Boolean) -> Unit = remember(haptic, soundManager, preferencesManager) {
                { checked ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    soundManager.playSound("click")
                    preferencesManager.setSoundEnabled(checked)
                }
            }
            IosSettingsRow(
                icon = Icons.AutoMirrored.Filled.VolumeUp,
                iconBg = MaterialTheme.colorScheme.primary,
                title = "Effetti Sonori",
                subtitle = "Feedback audio alle interazioni",
                modifier = Modifier.toggleable(
                    value = soundEffectsEnabled,
                    role = Role.Switch,
                    onValueChange = onSoundToggle
                ),
                trailing = {
                    if (isNothing) {
                        NothingSwitch(checked = soundEffectsEnabled, onCheckedChange = null)
                    } else {
                        Switch(
                            checked = soundEffectsEnabled,
                            onCheckedChange = null,
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = if (isNeo) NeoBrutalMint else MaterialTheme.macroColors.protein
                            )
                        )
                    }
                }
            )

            val onStepsToggle: (Boolean) -> Unit = remember(haptic, soundManager, preferencesManager) {
                { checked ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    soundManager.playSound("click")
                    if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        activityPermissionLauncher.launch(android.Manifest.permission.ACTIVITY_RECOGNITION)
                    } else {
                        preferencesManager.setSyncSteps(checked)
                    }
                }
            }
            IosSettingsRow(
                icon = Icons.AutoMirrored.Filled.DirectionsWalk,
                iconBg = MaterialTheme.macroColors.protein,
                title = "Sensore Passi",
                subtitle = "Contapassi integrato in background",
                modifier = Modifier.toggleable(
                    value = syncStepsEnabled,
                    role = Role.Switch,
                    onValueChange = onStepsToggle
                ),
                trailing = {
                    if (isNothing) {
                        NothingSwitch(checked = syncStepsEnabled, onCheckedChange = null)
                    } else {
                        Switch(
                            checked = syncStepsEnabled,
                            onCheckedChange = null,
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = if (isNeo) NeoBrutalMint else MaterialTheme.macroColors.protein
                            )
                        )
                    }
                }
            )

            val onNotifToggle: (Boolean) -> Unit = remember(haptic, soundManager, preferencesManager, context) {
                { checked ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    soundManager.playSound("click")
                    if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        preferencesManager.setNotificationsEnabled(checked)
                        NotificationScheduler.scheduleReminders(context, checked)
                    }
                }
            }
            IosSettingsRow(
                icon = Icons.Default.Notifications,
                iconBg = MaterialTheme.macroColors.calories,
                title = "Promemoria Notifiche",
                subtitle = "Avvisi per la registrazione dei pasti",
                modifier = Modifier.toggleable(
                    value = notificationsEnabled,
                    role = Role.Switch,
                    onValueChange = onNotifToggle
                ),
                trailing = {
                    if (isNothing) {
                        NothingSwitch(checked = notificationsEnabled, onCheckedChange = null)
                    } else {
                        Switch(
                            checked = notificationsEnabled,
                            onCheckedChange = null,
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = if (isNeo) NeoBrutalMint else MaterialTheme.macroColors.protein
                            )
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun AnimatedSettingsDialog(
    onDismissRequest: () -> Unit,
    title: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
    confirmButton: @Composable (dismissWithAnimation: () -> Unit) -> Unit,
    dismissButton: (@Composable (dismissWithAnimation: () -> Unit) -> Unit)? = null
) {
    CurtainModalOverlay(
        onDismissRequest = onDismissRequest,
        fromBottom = true
    ) { dismissWithAnimation ->
        Surface(
            shape = RoundedCornerShape(AppleCornerRadiusCard),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.Default)
        ) {
            Column(
                modifier = Modifier.padding(AppSpacing.Medium),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
            ) {
                title()
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight),
                    content = content
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (dismissButton != null) {
                        dismissButton(dismissWithAnimation)
                        Spacer(modifier = Modifier.width(AppSpacing.Tight))
                    }
                    confirmButton(dismissWithAnimation)
                }
            }
        }
    }
}

@Composable
private fun DataSettingsTab(viewModel: SettingsViewModel) {
    val soundManager = LocalSoundManager.current
    val context = LocalContext.current
    var showWipeDialog by rememberSaveable { mutableStateOf(false) }
    var showPrivacyDialog by rememberSaveable { mutableStateOf(false) }
    var showTermsDialog by rememberSaveable { mutableStateOf(false) }
    var isExporting by remember { mutableStateOf(false) }
    var isWiping by remember { mutableStateOf(false) }
    val csvExportPreview = remember(context) {
        "${context.cacheDir.path}/foodlab_export.csv"
    }

    if (showWipeDialog) {
        AnimatedSettingsDialog(
            onDismissRequest = { showWipeDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Text("Cancellare tutti i dati?", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
            },
            content = {
                Text(
                    "Questa azione eliminerà definitivamente tutti i pasti registrati, i cibi personalizzati, lo storico peso e ripristinerà gli obiettivi predefiniti. Non è possibile annullare.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = { dismiss ->
                Button(
                    enabled = !isWiping,
                    onClick = {
                        if (!isWiping) {
                            isWiping = true
                            try {
                                soundManager.playSound("coin")
                                viewModel.wipeAllData()
                                dismiss()
                            } finally {
                                isWiping = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError),
                    shape = RoundedCornerShape(AppleCornerRadiusSmall),
                    modifier = Modifier.defaultMinSize(minHeight = AppSpacing.Macro)
                ) {
                    Text("Elimina tutti i dati", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }
            },
            dismissButton = { dismiss ->
                TextButton(
                    onClick = dismiss,
                    modifier = Modifier.defaultMinSize(minHeight = AppSpacing.Macro)
                ) {
                    Text("ANNULLA", style = MaterialTheme.typography.labelMedium)
                }
            }
        )
    }

    if (showPrivacyDialog) {
        AnimatedSettingsDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
                    Icon(Icons.Default.PrivacyTip, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Privacy Policy", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
            },
            content = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    Text(
                        "1. Archiviazione locale: Diario alimentare, alimenti personalizzati, peso e preferenze vengono salvati nel database locale Room sul dispositivo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "2. Connessioni di rete esplicite e opzionali: l'app effettua richieste esterne solo quando attivi o richiedi queste funzioni:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "• Gemini AI Scan (generativelanguage.googleapis.com): invia immagini o testo del pasto solo su tua azione per stimare valori nutrizionali.\n• OpenFoodFacts (world.openfoodfacts.org): interroga il catalogo pubblico quando cerchi alimenti o scansioni un codice a barre.\n• GitHub OTA (raw.githubusercontent.com / api.github.com): verifica la disponibilità di nuove versioni dell'app.\n• Google Health Connect: legge/sincronizza passi, calorie bruciate e peso solo previo consenso esplicito nelle impostazioni Android.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "3. Controllo dei dati: puoi esportare diario (CSV) e alimenti creati (JSON) oppure eliminare tutti i dati locali in qualsiasi momento da questa sezione.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            confirmButton = { dismiss ->
                Button(
                    onClick = dismiss,
                    shape = RoundedCornerShape(AppleCornerRadiusSmall),
                    modifier = Modifier.defaultMinSize(minHeight = AppSpacing.Macro)
                ) {
                    Text("CHIUDI", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }
            }
        )
    }

    if (showTermsDialog) {
        AnimatedSettingsDialog(
            onDismissRequest = { showTermsDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
                    Icon(Icons.Default.Gavel, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Termini di Servizio", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
            },
            content = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    Text(
                        "1. Disclaimer medico-nutrizionale: FoodLab è uno strumento di diario personale e monitoraggio nutrizionale a scopo esclusivamente informativo. Non fornisce pareri medici, diagnosi, trattamenti o prescrizioni dietetiche personalizzate.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "2. Accuratezza dei valori: i valori stimati tramite scansione AI (Gemini), catalogo comunitario (OpenFoodFacts) o calcoli TDEE sono indicativi. Consulta un medico o un nutrizionista abilitato prima di intraprendere regimi alimentari restrittivi o in presenza di patologie.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "3. Servizi terzi e disponibilità: le integrazioni opzionali (Gemini AI, OpenFoodFacts, Health Connect, OTA GitHub) dipendono dalla disponibilità dei rispettivi provider e dalle autorizzazioni del dispositivo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = { dismiss ->
                Button(
                    onClick = dismiss,
                    shape = RoundedCornerShape(AppleCornerRadiusSmall),
                    modifier = Modifier.defaultMinSize(minHeight = AppSpacing.Macro)
                ) {
                    Text("Chiudi termini", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }
            }
        )
    }

    // 1. Data, Compliance & Privacy Card
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
        IosSectionHeader(title = "Privacy, Compliance & Dati")
        IosGroupCard {
            IosSettingsRow(
                icon = Icons.Default.Shield,
                iconBg = MaterialTheme.macroColors.protein,
                title = "Archiviazione Locale & Rete Opzionale",
                subtitle = "Diario salvato su questo dispositivo. Rete usata solo su richiesta per Gemini AI Scan, OpenFoodFacts, OTA GitHub e Health Connect.",
                trailing = {
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(AppSpacing.Tight)
                    ) {
                        Text(
                            text = "LOCALE+",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = AppSpacing.Tight, vertical = AppSpacing.Micro)
                        )
                    }
                }
            )

            IosSettingsRow(
                icon = Icons.Default.PrivacyTip,
                iconBg = MaterialTheme.colorScheme.primary,
                title = "Privacy Policy",
                subtitle = "Dettaglio archiviazione locale, SDK terzi e diritti",
                trailing = {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.offset(x = 1.dp)
                    )
                },
                onClick = { showPrivacyDialog = true }
            )

            IosSettingsRow(
                icon = Icons.Default.Gavel,
                iconBg = MaterialTheme.colorScheme.tertiary,
                title = "Termini di Servizio & Disclaimer",
                subtitle = "Avvertenza medico-nutrizionale e condizioni d'uso",
                trailing = {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.offset(x = 1.dp)
                    )
                },
                onClick = { showTermsDialog = true }
            )

            IosSettingsRow(
                icon = Icons.Default.FileDownload,
                iconBg = MaterialTheme.colorScheme.primary,
                title = "Esporta Dati in CSV",
                subtitle = "Esporta storico pasti e peso in formato standard",
                subtitleDetail = csvExportPreview,
                trailing = {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.offset(x = 1.dp)
                    )
                },
                onClick = {
                    if (!isExporting) {
                        isExporting = true
                        try {
                            viewModel.exportData(context)
                        } finally {
                            isExporting = false
                        }
                    }
                }
            )

            IosSettingsRow(
                icon = Icons.Default.Share,
                iconBg = MaterialTheme.macroColors.protein,
                title = "Esporta Cibi Creati e Scansionati",
                subtitle = "Condividi o copia i tuoi alimenti in JSON",
                trailing = {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.offset(x = 1.dp)
                    )
                },
                onClick = {
                    if (!isExporting) {
                        isExporting = true
                        try {
                            viewModel.exportUserCreatedFoods(context)
                        } finally {
                            isExporting = false
                        }
                    }
                }
            )

            IosSettingsRow(
                icon = Icons.Default.DeleteForever,
                iconBg = MaterialTheme.colorScheme.error,
                title = "Elimina Tutti i Dati",
                subtitle = "Cancella pasti, cibi personali, peso e ripristina obiettivi",
                trailing = {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.offset(x = 1.dp)
                    )
                },
                onClick = {
                    showWipeDialog = true
                }
            )
        }
    }

    // 2. OTA Updates Card
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)) {
        IosSectionHeader(title = "Aggiornamenti & Informazioni")
        OtaUpdateCard()
    }
}
