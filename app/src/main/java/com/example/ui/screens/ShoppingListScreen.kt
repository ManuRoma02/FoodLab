package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.ui.theme.NothingBlack
import com.example.ui.theme.NothingEmptyState
import com.example.ui.theme.NothingScreenTopBar
import com.example.ui.theme.isNeoBrutalist
import com.example.ui.theme.isNothingOs
import com.example.ui.theme.neoHardShadow
import androidx.compose.ui.graphics.Color

@Composable
fun ShoppingListScreen(
    onNavigateBack: () -> Unit = {}
) {
    if (MaterialTheme.isNothingOs) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(NothingBlack)
        ) {
            NothingScreenTopBar(
                title = "Lista della Spesa",
                subtitle = "Pianifica i tuoi acquisti",
                onBackClick = onNavigateBack
            )
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                NothingEmptyState(
                    title = "LISTA DELLA SPESA // IN ARRIVO",
                    description = "Funzionalità in arrivo nelle prossime versioni."
                )
            }
        }
        return
    }

    val isNeo = MaterialTheme.isNeoBrutalist
    val cardShape = if (isNeo) RoundedCornerShape(12.dp) else RoundedCornerShape(22.dp)
    val cardBorder = if (isNeo) androidx.compose.foundation.BorderStroke(2.dp, Color.Black) else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    val cardBg = if (isNeo) Color.White else MaterialTheme.colorScheme.surfaceContainer

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        FoodLabScreenHeader(
            title = "Lista della Spesa",
            subtitle = "Pianifica i tuoi acquisti",
            onBack = onNavigateBack
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (isNeo) Modifier.neoHardShadow(offset = 4.dp, color = Color.Black, cornerRadius = 12.dp)
                        else Modifier
                    ),
                shape = cardShape,
                colors = CardDefaults.cardColors(containerColor = cardBg),
                border = cardBorder
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Lista della Spesa",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Funzionalità in arrivo nelle prossime versioni.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

