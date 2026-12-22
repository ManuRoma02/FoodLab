package com.example.ui.screens

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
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
import com.example.ui.theme.NothingBorder
import com.example.ui.theme.NothingBorderVisible
import com.example.ui.theme.NothingCornerRadiusCard
import com.example.ui.theme.NothingCornerRadiusCompact
import com.example.ui.theme.NothingLoadingIndicator
import com.example.ui.theme.NothingMonoFontFamily
import com.example.ui.theme.NothingMotion
import com.example.ui.theme.NothingPillButton
import com.example.ui.theme.NothingRed
import com.example.ui.theme.NothingRedSubtle
import com.example.ui.theme.NothingSegmentedProgressBar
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
import com.example.ui.theme.neoHardShadow
import com.example.ui.theme.nothingDotGridBackground
import com.example.ui.theme.tabular
import com.example.util.LocalSoundManager
import com.example.util.OtaUpdateManager
import com.example.util.OtaUpdateState
import java.util.Locale
import kotlinx.coroutines.delay

private fun formatMiddleEllipsis(text: String, maxLength: Int = 26): String {
    if (text.length <= maxLength) return text
    val dotIndex = text.lastIndexOf('.')
    return if (dotIndex > 0 && text.length - dotIndex <= 6) {
        val ext = text.substring(dotIndex)
        val available = (maxLength - ext.length - 1).coerceAtLeast(4)
        val startLen = (available * 2) / 3
        val endStemLen = available - startLen
        val stem = text.substring(0, dotIndex)
        "${stem.take(startLen)}…${stem.takeLast(endStemLen)}$ext"
    } else {
        val half = (maxLength - 1) / 2
        "${text.take(half)}…${text.takeLast(maxLength - 1 - half)}"
    }
}

@Composable
fun OtaUpdateCard(
    modifier: Modifier = Modifier,
    otaManager: OtaUpdateManager = remember { OtaUpdateManager.getInstance() }
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptic = LocalHapticFeedback.current
    val soundManager = LocalSoundManager.current
    val state by otaManager.state.collectAsStateWithLifecycle()
    val motionAllowed = animatorDurationScale() > 0f

    var resumeTick by remember { mutableIntStateOf(0) }
    var isInstalling by remember(state) { mutableStateOf(false) }
    var isStartingDownload by remember(state) { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                resumeTick++
                isInstalling = false
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(isInstalling) {
        if (isInstalling) {
            delay(2500L)
            isInstalling = false
        }
    }

    LaunchedEffect(isStartingDownload) {
        if (isStartingDownload) {
            delay(2500L)
            isStartingDownload = false
        }
    }

    val canInstallUnknownSources = remember(context, resumeTick) {
        Build.VERSION.SDK_INT < Build.VERSION_CODES.O || context.packageManager.canRequestPackageInstalls()
    }

    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val isNothing = MaterialTheme.isNothingOs
    val cardShape = when {
        isNothing -> RoundedCornerShape(NothingCornerRadiusCard)
        isNeo -> RoundedCornerShape(12.dp)
        isBento -> RoundedCornerShape(22.dp)
        else -> RoundedCornerShape(20.dp)
    }
    val cardBorder = when {
        isNothing -> BorderStroke(1.dp, NothingBorderVisible)
        isNeo -> BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
        isBento -> BorderStroke(2.dp, BentoBorder)
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    }
    val innerRadius = concentricCornerRadius(
        outerRadius = when {
            isNothing -> NothingCornerRadiusCard
            isNeo -> NeoBrutalCornerRadiusCard
            isBento -> 22.dp
            else -> 20.dp
        },
        padding = AppSpacing.Default,
        borderWidth = if (isNeo || isBento) 2.dp else 1.dp
    )
    val cardBg = when {
        isNothing -> NothingSurface
        isNeo -> NeoBrutalSurface
        isBento -> BentoSurface
        else -> MaterialTheme.colorScheme.surfaceContainer
    }
    val innerChipBg = when {
        isNeo -> NeoBrutalSurfaceContainerHigh
        isBento -> BentoSurfaceContainerHigh
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val primaryTextColor = if (isBento) BentoCocoa else MaterialTheme.colorScheme.onSurface
    val secondaryTextColor = if (isBento) BentoCocoa.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = cardBorder,
        modifier = modifier
            .fillMaxWidth()
            .then(
                when {
                    isNeo -> Modifier.neoHardShadow(offset = 4.dp, color = MaterialTheme.colorScheme.outline, cornerRadius = 12.dp)
                    isBento -> Modifier.shadow(
                        elevation = 6.dp,
                        shape = cardShape,
                        spotColor = BentoCocoa.copy(alpha = 0.12f),
                        ambientColor = BentoCocoa.copy(alpha = 0.08f)
                    )
                    else -> Modifier
                }
            )
    ) {
        Column(
            modifier = Modifier
                .then(if (isNothing) Modifier.nothingDotGridBackground(dotColor = NothingBorderVisible.copy(alpha = 0.2f)) else Modifier)
                .padding(AppSpacing.Default),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Default)
        ) {
            // Header: Title + Current Version Badge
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
                            .size(36.dp)
                            .clip(RoundedCornerShape(innerRadius))
                            .background(if (isNothing) NothingSurfaceRaised else MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                            .then(if (isNothing) Modifier.border(1.dp, NothingBorderVisible, RoundedCornerShape(innerRadius)) else Modifier),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SystemUpdate,
                            contentDescription = "OTA Updates",
                            tint = if (isNothing) NothingTextDisplay else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            if (isNothing) "AGGIORNAMENTO SISTEMA" else "AGGIORNAMENTI IN-APP (OTA)",
                            style = if (isNothing) {
                                MaterialTheme.typography.labelLarge.copy(fontFamily = NothingMonoFontFamily, fontWeight = FontWeight.Bold, letterSpacing = 1.0.sp)
                            } else {
                                MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp)
                            },
                            color = if (isNothing) NothingTextDisplay else primaryTextColor
                        )
                        Text(
                            "Installa nuove versioni senza riscaricare l'APK",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isNothing) NothingTextSecondary else secondaryTextColor
                        )
                    }
                }
            }

            // Current Version Info Chip
            if (isNothing) {
                NothingStatRow(
                    label = "VERSIONE INSTALLATA",
                    value = "v${formatMiddleEllipsis(BuildConfig.VERSION_NAME, 18)}",
                    unit = "BUILD ${BuildConfig.VERSION_CODE}",
                    valueColor = NothingTextDisplay,
                    showDivider = true
                )
            } else {
                Surface(
                    color = innerChipBg,
                    shape = RoundedCornerShape(innerRadius),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = AppSpacing.Default, vertical = AppSpacing.Tight),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Versione Installata:",
                            style = MaterialTheme.typography.bodySmall,
                            color = secondaryTextColor
                        )
                        Spacer(modifier = Modifier.width(AppSpacing.Tight))
                        Text(
                            "v${formatMiddleEllipsis(BuildConfig.VERSION_NAME, 18)} (Build ${BuildConfig.VERSION_CODE})",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold).tabular,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // State Reactive Content
            AnimatedContent(
                targetState = state,
                contentKey = { it::class },
                transitionSpec = {
                    if (!motionAllowed) {
                        EnterTransition.None togetherWith ExitTransition.None
                    } else if (isNothing) {
                        fadeIn(animationSpec = tween(NothingMotion.MicroDurationMs, easing = NothingMotion.EaseOut))
                            .togetherWith(fadeOut(animationSpec = tween(90)))
                    } else {
                        (fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                            scaleIn(initialScale = 0.97f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)))
                            .togetherWith(
                                fadeOut(animationSpec = spring(stiffness = Spring.StiffnessHigh))
                            )
                    }
                },
                label = "otaStateAnim"
            ) { targetState ->
                when (targetState) {
                    is OtaUpdateState.Idle -> {
                        if (isNothing) {
                            NothingPillButton(
                                text = "VERIFICA AGGIORNAMENTI",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    soundManager.playSound("click")
                                    otaManager.startCheckForUpdates()
                                },
                                isPrimary = false,
                                modifier = Modifier.fillMaxWidth(),
                                minHeight = 48.dp
                            )
                        } else {
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    soundManager.playSound("click")
                                    otaManager.startCheckForUpdates()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = innerChipBg,
                                    contentColor = MaterialTheme.colorScheme.primary
                                ),
                                border = when {
                                    isNeo -> BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
                                    isBento -> BorderStroke(1.5.dp, BentoBorder)
                                    else -> null
                                },
                                shape = RoundedCornerShape(innerRadius),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .applePressEffect(pressedScale = 0.94f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Text(
                                        "VERIFICA AGGIORNAMENTI",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }

                    is OtaUpdateState.Checking -> {
                        if (isNothing) {
                            NothingLoadingIndicator(
                                label = "CHECKING GITHUB RELEASE...",
                                modifier = Modifier.padding(vertical = AppSpacing.Tight)
                            )
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = AppSpacing.Tight),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(AppSpacing.Tight))
                                Text(
                                    "Controllo nuove versioni su GitHub...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = secondaryTextColor
                                )
                            }
                        }
                    }

                    is OtaUpdateState.UpToDate -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                        ) {
                            if (isNothing) {
                                NothingStatRow(
                                    label = "STATO SISTEMA",
                                    value = "[AGGIORNATO]",
                                    valueColor = NothingSuccess,
                                    showDivider = false
                                )
                                NothingPillButton(
                                    text = "RICONTROLLA",
                                    onClick = { otaManager.startCheckForUpdates() },
                                    isPrimary = false,
                                    modifier = Modifier.fillMaxWidth(),
                                    minHeight = 48.dp
                                )
                            } else {
                                Surface(
                                    color = MaterialTheme.macroColors.protein.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(innerRadius),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(AppSpacing.Default),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                                    ) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = MaterialTheme.macroColors.protein,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            "FoodLab è aggiornato all'ultima versione disponibile!",
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = primaryTextColor
                                        )
                                    }
                                }
                                Button(
                                    onClick = {
                                        otaManager.startCheckForUpdates()
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = innerChipBg,
                                        contentColor = secondaryTextColor
                                    ),
                                    shape = RoundedCornerShape(innerRadius),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .applePressEffect(pressedScale = 0.95f)
                                ) {
                                    Text(
                                        "Ricontrolla",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }

                    is OtaUpdateState.UpdateAvailable -> {
                        val info = targetState.info
                        val versionDisplay = remember(info.versionName) { formatMiddleEllipsis(info.versionName, 20) }
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                        ) {
                            Surface(
                                color = if (isNothing) NothingSurfaceRaised else MaterialTheme.macroColors.carbs.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(if (isNothing) NothingCornerRadiusCompact else innerRadius),
                                border = if (isNothing) BorderStroke(1.dp, NothingBorderVisible) else null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(AppSpacing.Default),
                                    verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                                    ) {
                                        if (isNothing) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(NothingRed)
                                            )
                                        } else {
                                            Icon(
                                                Icons.Default.NewReleases,
                                                contentDescription = null,
                                                tint = MaterialTheme.macroColors.carbs,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Text(
                                            if (isNothing) "NUOVA RELEASE v$versionDisplay" else "Nuova Versione Disponibile: v$versionDisplay",
                                            style = if (isNothing) {
                                                MaterialTheme.typography.labelMedium.copy(
                                                    fontFamily = NothingMonoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    letterSpacing = 0.8.sp
                                                ).tabular
                                            } else {
                                                MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold).tabular
                                            },
                                            color = if (isNothing) NothingTextDisplay else primaryTextColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (info.changelog.isNotBlank()) {
                                        val parsedChangelog = remember(info.changelog) { parseMarkdownBold(info.changelog) }
                                        Text(
                                            text = parsedChangelog,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (isNothing) NothingTextPrimary else secondaryTextColor
                                        )
                                    }
                                }
                            }

                            val triggerDownload: () -> Unit = {
                                if (!isStartingDownload) {
                                    isStartingDownload = true
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    soundManager.playSound("coin")
                                    try {
                                        otaManager.startDownloadUpdate(context, info)
                                    } catch (_: Exception) {
                                        isStartingDownload = false
                                    }
                                }
                            }

                            if (isNothing) {
                                NothingPillButton(
                                    text = if (isStartingDownload) "AVVIO DOWNLOAD..." else "SCARICA E AGGIORNA (OTA)",
                                    onClick = triggerDownload,
                                    enabled = !isStartingDownload,
                                    isPrimary = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    minHeight = 48.dp
                                )
                            } else {
                                Button(
                                    onClick = triggerDownload,
                                    enabled = !isStartingDownload,
                                    contentPadding = PaddingValues(start = 12.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    shape = RoundedCornerShape(innerRadius),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .applePressEffect(pressedScale = 0.94f)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                                    ) {
                                        Icon(
                                            Icons.Default.CloudDownload,
                                            contentDescription = null,
                                            modifier = Modifier
                                                .size(18.dp)
                                                .offset(y = (-1).dp)
                                        )
                                        Text(
                                            if (isStartingDownload) "AVVIO DOWNLOAD..." else "SCARICA E AGGIORNA ORA (OTA)",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    is OtaUpdateState.Downloading -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    if (isNothing) "DOWNLOADING OTA PACKAGE..." else "Download dell'aggiornamento...",
                                    style = if (isNothing) MaterialTheme.typography.labelSmall.copy(fontFamily = NothingMonoFontFamily) else MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (isNothing) NothingTextSecondary else primaryTextColor
                                )
                                Text(
                                    "${(targetState.progress * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = if (isNothing) NothingMonoFontFamily else null,
                                        fontWeight = FontWeight.Bold
                                    ).tabular,
                                    color = if (isNothing) NothingTextDisplay else MaterialTheme.colorScheme.primary
                                )
                            }

                            if (isNothing) {
                                NothingSegmentedProgressBar(
                                    progress = targetState.progress.coerceIn(0f, 1f),
                                    segments = 24,
                                    segmentHeight = 10.dp,
                                    activeColor = NothingTextDisplay,
                                    emptyColor = NothingBorder
                                )
                            } else {
                                LinearProgressIndicator(
                                    progress = { targetState.progress.coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(AppSpacing.Tight)
                                        .clip(RoundedCornerShape(AppSpacing.Micro)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = innerChipBg
                                )
                            }

                            if (targetState.totalBytes > 0) {
                                val downloadStartMs = remember(targetState.totalBytes) { System.currentTimeMillis() }
                                val downloadedMb = targetState.downloadedBytes.toFloat() / (1024f * 1024f)
                                val totalMb = targetState.totalBytes.toFloat() / (1024f * 1024f)
                                val elapsedSec = ((System.currentTimeMillis() - downloadStartMs).coerceAtLeast(1L)) / 1000f
                                val etaText = if (targetState.progress > 0.03f && targetState.progress < 0.99f && elapsedSec > 0.5f) {
                                    val speedBps = targetState.downloadedBytes.toFloat() / elapsedSec
                                    val remSec = if (speedBps > 1f) ((targetState.totalBytes - targetState.downloadedBytes) / speedBps).toInt().coerceAtLeast(1) else 0
                                    if (remSec > 0) " • ~${remSec}s rimasti" else ""
                                } else ""
                                Text(
                                    text = String.format(Locale.US, "%.1f MB / %.1f MB%s", downloadedMb, totalMb, etaText),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = if (isNothing) NothingMonoFontFamily else null
                                    ).tabular,
                                    color = if (isNothing) NothingTextSecondary else secondaryTextColor
                                )
                            }
                        }
                    }

                    is OtaUpdateState.ReadyToInstall -> {
                        val apkNameDisplay = remember(targetState.apkFile.name) {
                            formatMiddleEllipsis(targetState.apkFile.name, 28)
                        }
                        val versionDisplay = remember(targetState.info.versionName) {
                            formatMiddleEllipsis(targetState.info.versionName, 20)
                        }
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                        ) {
                            Surface(
                                color = if (isNothing) NothingSurfaceRaised else MaterialTheme.macroColors.protein.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(if (isNothing) NothingCornerRadiusCompact else innerRadius),
                                border = if (isNothing) BorderStroke(1.dp, NothingSuccess) else null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(AppSpacing.Default),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                                ) {
                                    Icon(
                                        Icons.Default.DownloadDone,
                                        contentDescription = null,
                                        tint = if (isNothing) NothingSuccess else MaterialTheme.macroColors.protein,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .offset(y = (-1).dp)
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.Micro)) {
                                        Text(
                                            if (isNothing) "[READY] v$versionDisplay pronto per installazione" else "Aggiornamento v$versionDisplay pronto!",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = if (isNothing) NothingMonoFontFamily else null,
                                                fontWeight = FontWeight.Bold
                                            ).tabular,
                                            color = if (isNothing) NothingTextDisplay else primaryTextColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = apkNameDisplay,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = if (isNothing) NothingMonoFontFamily else null
                                            ).tabular,
                                            color = if (isNothing) NothingTextSecondary else secondaryTextColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (targetState.info.changelog.isNotBlank()) {
                                            val parsedChangelog = remember(targetState.info.changelog) { parseMarkdownBold(targetState.info.changelog) }
                                            Text(
                                                text = parsedChangelog,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (isNothing) NothingTextSecondary else secondaryTextColor
                                            )
                                        }
                                        if (!canInstallUnknownSources) {
                                            Text(
                                                text = if (isNothing) {
                                                    "[PERM] RICHIEDE \"INSTALLA APP SCONOSCIUTE\" NELLE IMPOSTAZIONI."
                                                } else {
                                                    "Richiede il permesso \"Installa app sconosciute\" nelle Impostazioni Android."
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = if (isNothing) NothingMonoFontFamily else null
                                                ),
                                                color = if (isNothing) NothingTextPrimary else MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }

                            val triggerInstall: () -> Unit = {
                                if (!isInstalling) {
                                    if (!canInstallUnknownSources) {
                                        isInstalling = false
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        try {
                                            otaManager.installUpdate(context, targetState.apkFile)
                                        } catch (_: Exception) {
                                            isInstalling = false
                                        }
                                    } else {
                                        isInstalling = true
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        soundManager.playSound("coin")
                                        try {
                                            otaManager.installUpdate(context, targetState.apkFile)
                                        } catch (_: Exception) {
                                            isInstalling = false
                                        }
                                    }
                                }
                            }

                            if (isNothing) {
                                NothingPillButton(
                                    text = if (isInstalling) "AVVIO INSTALLAZIONE..." else "INSTALLA ORA",
                                    onClick = triggerInstall,
                                    enabled = !isInstalling,
                                    isPrimary = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    minHeight = 48.dp
                                )
                            } else {
                                Button(
                                    onClick = triggerInstall,
                                    enabled = !isInstalling,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.macroColors.protein,
                                        contentColor = if (MaterialTheme.macroColors.protein.luminance() > 0.45f) Color.Black else Color.White
                                    ),
                                    shape = RoundedCornerShape(concentricCornerRadius(if (isNeo) NeoBrutalCornerRadiusCard else AppleCornerRadiusCard, AppSpacing.Default, if (isNeo) 2.dp else 0.dp)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .applePressEffect(pressedScale = 0.94f)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                                    ) {
                                        Icon(Icons.Default.InstallMobile, contentDescription = null, modifier = Modifier.size(20.dp))
                                        Text(
                                            if (isInstalling) "AVVIO INSTALLAZIONE..." else "INSTALLA ORA",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    is OtaUpdateState.Error -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                        ) {
                            Surface(
                                color = if (isNothing) NothingRedSubtle else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(if (isNothing) NothingCornerRadiusCompact else innerRadius),
                                border = if (isNothing) BorderStroke(1.dp, NothingRed) else null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(AppSpacing.Default),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                                ) {
                                    Icon(
                                        Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = if (isNothing) NothingRed else MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (isNothing) "[ERROR] ${targetState.message}" else targetState.message,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = if (isNothing) NothingMonoFontFamily else null
                                        ),
                                        color = if (isNothing) NothingTextDisplay else MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }

                            if (isNothing) {
                                NothingPillButton(
                                    text = "RIPROVA",
                                    onClick = {
                                        otaManager.resetState()
                                        otaManager.startCheckForUpdates()
                                    },
                                    isDestructive = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    minHeight = 48.dp
                                )
                            } else {
                                Button(
                                    onClick = {
                                        otaManager.resetState()
                                        otaManager.startCheckForUpdates()
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = innerChipBg,
                                        contentColor = MaterialTheme.colorScheme.primary
                                    ),
                                    shape = RoundedCornerShape(innerRadius),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .applePressEffect(pressedScale = 0.95f)
                                ) {
                                    Text("Riprova", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Parses markdown style double asterisks (**keyword**) into bold SpanStyles.
 */
fun parseMarkdownBold(text: String): AnnotatedString {
    return buildAnnotatedString {
        val parts = text.split("**")
        parts.forEachIndexed { index, part ->
            if (index % 2 == 1) {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    append(part)
                }
            } else {
                append(part)
            }
        }
    }
}
