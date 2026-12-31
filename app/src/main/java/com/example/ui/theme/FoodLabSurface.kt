package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.applePressEffect
import java.text.NumberFormat
import java.util.Locale

/**
 * Shared 1C-1 ("Emerald Aura" Midnight) visual tokens and primitives
 * reused across every screen, dialog, sheet, and widget for 100% app cohesion.
 */
object FoodLabPalette {
    val Emerald = Color(0xFF30D158)
    val ProteinGreen = Color(0xFF22C55E)
    val CarbsAmber = Color(0xFFF59E0B)
    val FatCyan = Color(0xFF06B6D4)
    val Blue = Color(0xFF0A84FF)
    val Purple = Color(0xFFA855F7)
    val Pink = Color(0xFFF472B6)
    val CardDark = Color(0xFF181A1C)
    val CardElevated = Color(0xFF1C1E20)
    val CardLow = Color(0xFF141618)
    val Hairline = Color(0x1AFFFFFF)
    val BorderSoft = Color(0x1FFFFFFF)
    val TextMuted = Color(0xFFB4B8BC)
}

fun tintedSurfaceColor(
    accent: Color,
    base: Color = FoodLabPalette.CardDark,
    alpha: Float = 0.12f
): Color = accent.copy(alpha = alpha).compositeOver(base)

fun tintedBorderStroke(
    accent: Color,
    alpha: Float = 0.28f,
    width: Dp = 1.dp
): BorderStroke = BorderStroke(width, accent.copy(alpha = alpha))

fun formatItalianInt(value: Int): String {
    val fmt = NumberFormat.getIntegerInstance(Locale.ITALY)
    return fmt.format(value)
}

@Composable
fun FoodLabMacroCapsule(
    label: String,
    valueText: String,
    targetText: String,
    progress: Float,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    val topBg = remember(accentColor) { accentColor.copy(alpha = 0.15f).compositeOver(FoodLabPalette.CardLow) }
    val bottomBg = remember(accentColor) { accentColor.copy(alpha = 0.06f).compositeOver(Color(0xFF111416)) }
    val clamped = progress.coerceIn(0f, 1f)
    val fontScale = LocalDensity.current.fontScale
    val displayLabel = if (fontScale >= 1.4f && label.equals("Carboidrati", ignoreCase = true)) {
        "Carbo"
    } else {
        label
    }
    val horizontalPad = if (fontScale >= 1.5f) 8.dp else 12.dp

    Column(
        modifier = modifier
            .clip(shape)
            .background(Brush.verticalGradient(listOf(topBg, bottomBg)))
            .border(1.dp, accentColor.copy(alpha = 0.30f), shape)
            .padding(horizontal = horizontalPad, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Text(
                text = displayLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp
                ),
                color = Color(0xFFF2F2F7),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = if (displayLabel != label) {
                    Modifier.semantics { contentDescription = label }
                } else {
                    Modifier
                }
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 22.sp
                ).tabular,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = targetText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    lineHeight = 13.sp
                ).tabular,
                color = FoodLabPalette.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(99.dp))
                .background(Color.White.copy(alpha = 0.12f))
        ) {
            if (clamped > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(clamped)
                        .height(6.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(accentColor)
                )
            }
        }
    }
}

@Composable
fun FoodLabMiniMacroPill(
    text: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)
    val bg = remember(accentColor) { tintedSurfaceColor(accentColor, FoodLabPalette.CardLow, 0.15f) }
    Box(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .border(0.8.dp, accentColor.copy(alpha = 0.30f), shape)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            ).tabular,
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun FoodLabCircleAddButton(
    onClick: () -> Unit,
    accentColor: Color = FoodLabPalette.Blue,
    filled: Boolean = false,
    contentDescription: String = "Aggiungi",
    modifier: Modifier = Modifier
) {
    val bg = if (filled) Color.White.copy(alpha = 0.12f) else accentColor.copy(alpha = 0.18f)
    val tint = if (filled) Color.White else accentColor
    Box(
        modifier = modifier
            .size(48.dp)
            .applePressEffect(pressedScale = 0.94f, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(bg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
fun FoodLabBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .applePressEffect(pressedScale = 0.94f, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(FoodLabPalette.CardElevated)
                .border(1.dp, FoodLabPalette.BorderSoft, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Indietro",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun FoodLabSheetHandle(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(width = 42.dp, height = 5.dp)
            .clip(RoundedCornerShape(99.dp))
            .background(Color(0xFF545458))
    )
}
