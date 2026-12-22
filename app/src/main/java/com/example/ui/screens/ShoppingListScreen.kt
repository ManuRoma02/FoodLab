package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.sp
import com.example.ui.foundation.animatorDurationScale
import com.example.ui.theme.AppSpacing
import com.example.ui.theme.NothingBlack
import com.example.ui.theme.NothingEmptyState
import com.example.ui.theme.NothingScreenTopBar
import com.example.ui.theme.isNothingOs

@Composable
fun ShoppingListScreen(
    onNavigateBack: () -> Unit = {}
) {
    val motionAllowed = animatorDurationScale() > 0f
    var entered by remember { mutableStateOf(!motionAllowed) }
    LaunchedEffect(motionAllowed) {
        entered = true
    }

    val entranceScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.97f,
        animationSpec = if (motionAllowed) {
            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
        } else {
            snap()
        },
        label = "shopping_entrance_scale"
    )
    val entranceAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = if (motionAllowed) {
            tween(durationMillis = 220)
        } else {
            snap()
        },
        label = "shopping_entrance_alpha"
    )

    if (MaterialTheme.isNothingOs) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(NothingBlack)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            NothingScreenTopBar(
                title = "Lista della Spesa",
                subtitle = "Pianifica i tuoi acquisti",
                onBackClick = onNavigateBack
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = entranceScale
                        scaleY = entranceScale
                        alpha = entranceAlpha
                    },
                contentAlignment = Alignment.Center
            ) {
                NothingEmptyState(
                    title = "LISTA DELLA SPESA",
                    description = "Funzionalità in arrivo nelle prossime versioni"
                )
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = AppSpacing.Default)
    ) {
        FoodLabScreenHeader(
            title = "Lista della Spesa",
            subtitle = "Pianifica i tuoi acquisti",
            onBack = onNavigateBack
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(AppSpacing.Default),
            contentAlignment = Alignment.Center
        ) {
            FoodLabSectionCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = entranceScale
                        scaleY = entranceScale
                        alpha = entranceAlpha
                    }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AppSpacing.Tight),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.Tight)
                ) {
                    Text(
                        text = "Lista della Spesa",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.3.sp,
                            lineBreak = LineBreak.Heading,
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = "Funzionalità in arrivo nelle prossime versioni",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            lineBreak = LineBreak.Paragraph,
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

