package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.ui.theme.NothingBlack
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
import com.example.ui.theme.NothingWarning
import com.example.ui.theme.isNeoBrutalist
import com.example.ui.theme.isNothingOs
import com.example.ui.theme.macroColors
import com.example.ui.theme.neoHardShadow
import com.example.ui.theme.nothingDotGridBackground
import com.example.util.LocalSoundManager
import com.example.util.OtaUpdateInfo
import com.example.util.OtaUpdateManager
import com.example.util.OtaUpdateState

@Composable
fun OtaUpdateCard(
    modifier: Modifier = Modifier,
    otaManager: OtaUpdateManager = remember { OtaUpdateManager.getInstance() }
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val soundManager = LocalSoundManager.current
    val state by otaManager.state.collectAsStateWithLifecycle()

    val isNeo = MaterialTheme.isNeoBrutalist
    val isNothing = MaterialTheme.isNothingOs
    val cardShape = when {
        isNothing -> RoundedCornerShape(NothingCornerRadiusCard)
        isNeo -> RoundedCornerShape(12.dp)
        else -> RoundedCornerShape(20.dp)
    }
    val cardBorder = when {
        isNothing -> BorderStroke(1.dp, NothingBorderVisible)
        isNeo -> BorderStroke(2.dp, Color.Black)
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    }
    val cardBg = when {
        isNothing -> NothingSurface
        isNeo -> Color.White
        else -> MaterialTheme.colorScheme.surfaceContainer
    }

    Card(
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = cardBorder,
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isNeo) Modifier.neoHardShadow(offset = 4.dp, color = Color.Black, cornerRadius = 12.dp)
                else Modifier
            )
    ) {
        Column(
            modifier = Modifier
                .then(if (isNothing) Modifier.nothingDotGridBackground(dotColor = NothingBorderVisible.copy(alpha = 0.2f)) else Modifier)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header: Title + Current Version Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(if (isNothing) NothingCornerRadiusCompact else 10.dp))
                            .background(if (isNothing) NothingSurfaceRaised else MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                            .then(if (isNothing) Modifier.border(1.dp, NothingBorderVisible, RoundedCornerShape(NothingCornerRadiusCompact)) else Modifier),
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
                            if (isNothing) "OTA // SYSTEM UPDATE" else "AGGIORNAMENTI IN-APP (OTA)",
                            style = if (isNothing) {
                                MaterialTheme.typography.labelLarge.copy(fontFamily = NothingMonoFontFamily, fontWeight = FontWeight.Bold, letterSpacing = 1.0.sp)
                            } else {
                                MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp)
                            },
                            color = if (isNothing) NothingTextDisplay else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            "Installa nuove versioni senza riscaricare l'APK",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isNothing) NothingTextSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Current Version Info Chip
            if (isNothing) {
                NothingStatRow(
                    label = "VERSIONE INSTALLATA",
                    value = "v${BuildConfig.VERSION_NAME}",
                    unit = "BUILD ${BuildConfig.VERSION_CODE}",
                    valueColor = NothingTextDisplay,
                    showDivider = true
                )
            } else {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Versione Installata:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // State Reactive Content
            AnimatedContent(
                targetState = state,
                contentKey = { it::class },
                transitionSpec = {
                    if (isNothing) {
                        fadeIn(animationSpec = androidx.compose.animation.core.tween(NothingMotion.MicroDurationMs, easing = NothingMotion.EaseOut))
                            .togetherWith(fadeOut(animationSpec = androidx.compose.animation.core.tween(90)))
                    } else {
                        (fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                            scaleIn(initialScale = 0.94f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)))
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
                                minHeight = 44.dp
                            )
                        } else {
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    soundManager.playSound("click")
                                    otaManager.startCheckForUpdates()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = MaterialTheme.colorScheme.primary
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                                    .applePressEffect(pressedScale = 0.94f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    "Controllo nuove versioni su GitHub...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    is OtaUpdateState.UpToDate -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                    minHeight = 40.dp
                                )
                            } else {
                                Surface(
                                    color = MaterialTheme.macroColors.protein.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.macroColors.protein.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                Button(
                                    onClick = {
                                        otaManager.startCheckForUpdates()
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(40.dp)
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
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = if (isNothing) NothingSurfaceRaised else MaterialTheme.macroColors.carbs.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(if (isNothing) NothingCornerRadiusCompact else 14.dp),
                                border = BorderStroke(1.dp, if (isNothing) NothingBorderVisible else MaterialTheme.macroColors.carbs.copy(alpha = 0.40f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (isNothing) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(androidx.compose.foundation.shape.CircleShape)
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
                                            if (isNothing) "NUOVA RELEASE // v${info.versionName}" else "Nuova Versione Disponibile: v${info.versionName}",
                                            style = if (isNothing) {
                                                MaterialTheme.typography.labelMedium.copy(fontFamily = NothingMonoFontFamily, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                                            } else {
                                                MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                            },
                                            color = if (isNothing) NothingTextDisplay else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    if (info.changelog.isNotBlank()) {
                                        val parsedChangelog = remember(info.changelog) { parseMarkdownBold(info.changelog) }
                                        Text(
                                            text = parsedChangelog,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (isNothing) NothingTextPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            if (isNothing) {
                                NothingPillButton(
                                    text = "SCARICA E AGGIORNA (OTA)",
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        soundManager.playSound("coin")
                                        otaManager.startDownloadUpdate(context, info)
                                    },
                                    isPrimary = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    minHeight = 46.dp
                                )
                            } else {
                                Button(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        soundManager.playSound("coin")
                                        otaManager.startDownloadUpdate(context, info)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .applePressEffect(pressedScale = 0.94f)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Text(
                                            "SCARICA E AGGIORNA ORA (OTA)",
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
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    if (isNothing) "DOWNLOADING OTA PACKAGE..." else "Download dell'aggiornamento...",
                                    style = if (isNothing) MaterialTheme.typography.labelSmall.copy(fontFamily = NothingMonoFontFamily) else MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (isNothing) NothingTextSecondary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    "${(targetState.progress * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = if (isNothing) NothingMonoFontFamily else null,
                                        fontWeight = FontWeight.Bold
                                    ),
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
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                            }

                            if (targetState.totalBytes > 0) {
                                val downloadedMb = targetState.downloadedBytes.toFloat() / (1024f * 1024f)
                                val totalMb = targetState.totalBytes.toFloat() / (1024f * 1024f)
                                Text(
                                    text = String.format(java.util.Locale.US, "%.1f MB / %.1f MB", downloadedMb, totalMb),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = if (isNothing) NothingMonoFontFamily else null
                                    ),
                                    color = if (isNothing) NothingTextSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    is OtaUpdateState.ReadyToInstall -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = if (isNothing) NothingSurfaceRaised else MaterialTheme.macroColors.protein.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(if (isNothing) NothingCornerRadiusCompact else 12.dp),
                                border = BorderStroke(1.dp, if (isNothing) NothingSuccess else MaterialTheme.macroColors.protein.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Default.DownloadDone,
                                        contentDescription = null,
                                        tint = if (isNothing) NothingSuccess else MaterialTheme.macroColors.protein,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            if (isNothing) "[READY] Aggiornamento pronto per installazione." else "Aggiornamento pronto! Tocca per installare.",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = if (isNothing) NothingMonoFontFamily else null,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (isNothing) NothingTextDisplay else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (targetState.info.changelog.isNotBlank()) {
                                            val parsedChangelog = remember(targetState.info.changelog) { parseMarkdownBold(targetState.info.changelog) }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = parsedChangelog,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (isNothing) NothingTextSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            if (isNothing) {
                                NothingPillButton(
                                    text = "INSTALLA ORA",
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        soundManager.playSound("coin")
                                        otaManager.installUpdate(context, targetState.apkFile)
                                    },
                                    isPrimary = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    minHeight = 46.dp
                                )
                            } else {
                                Button(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        soundManager.playSound("coin")
                                        otaManager.installUpdate(context, targetState.apkFile)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.macroColors.protein,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .applePressEffect(pressedScale = 0.94f)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Default.InstallMobile, contentDescription = null, modifier = Modifier.size(20.dp))
                                        Text(
                                            "INSTALLA ORA",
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
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = if (isNothing) NothingRedSubtle else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(if (isNothing) NothingCornerRadiusCompact else 12.dp),
                                border = BorderStroke(1.dp, if (isNothing) NothingRed else MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                    minHeight = 40.dp
                                )
                            } else {
                                Button(
                                    onClick = {
                                        otaManager.resetState()
                                        otaManager.startCheckForUpdates()
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        contentColor = MaterialTheme.colorScheme.primary
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(40.dp)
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
