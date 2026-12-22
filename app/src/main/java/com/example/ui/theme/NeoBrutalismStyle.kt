package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.screens.applePressEffect

/**
 * Neo-Brutalist 0-blur hard drop shadow rendered on GPU via drawBehind.
 */
fun Modifier.neoHardShadow(
    offset: Dp = 4.dp,
    color: Color = NeoBrutalBorder,
    cornerRadius: Dp = 12.dp
): Modifier = this.drawBehind {
    drawRoundRect(
        color = color,
        topLeft = Offset(offset.toPx(), offset.toPx()),
        size = size,
        cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
    )
}

/**
 * Neo-Brutalist crisp thick outline border.
 */
fun Modifier.neoBorder(
    width: Dp = 2.dp,
    color: Color = NeoBrutalBorder,
    cornerRadius: Dp = 12.dp
): Modifier = this.border(width, color, RoundedCornerShape(cornerRadius))

/**
 * Adaptive container modifier supporting Apple elevation and Neo-Brutalist shadow styles.
 */
@Composable
fun Modifier.foodLabCardModifier(
    shape: Shape = AppleCardShape,
    neoCornerRadius: Dp = NeoBrutalCornerRadiusCard,
    elevation: Dp = 4.dp,
    neoOffset: Dp = 4.dp,
    borderWidth: Dp = 0.dp,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
): Modifier {
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val isNothing = MaterialTheme.isNothingOs
    val outlineColor = MaterialTheme.colorScheme.outline
    return when {
        isNothing -> {
            this.border(1.dp, NothingBorderVisible, shape)
        }
        isNeo -> {
            this
                .neoHardShadow(offset = neoOffset, color = outlineColor, cornerRadius = neoCornerRadius)
                .border(2.dp, outlineColor, RoundedCornerShape(neoCornerRadius))
        }
        isBento -> {
            this
                .shadow(
                    elevation = 6.dp,
                    shape = BentoCraftCardShape,
                    spotColor = BentoCocoa.copy(alpha = 0.12f),
                    ambientColor = BentoCocoa.copy(alpha = 0.08f)
                )
                .border(2.dp, BentoBorder, BentoCraftCardShape)
        }
        else -> {
            this
                .shadow(
                    elevation = elevation,
                    shape = shape,
                    spotColor = outlineColor.copy(alpha = 0.18f),
                    ambientColor = outlineColor.copy(alpha = 0.10f)
                )
                .then(if (borderWidth > 0.dp) Modifier.border(borderWidth, borderColor, shape) else Modifier)
        }
    }
}

/**
 * Adaptive click/press effect: smooth spring scale in Apple themes,
 * tactile physical offset translation (pressing into the shadow) in Neo-Brutalism.
 */
@Composable
fun Modifier.foodLabPressEffect(
    pressedScale: Float = 0.94f,
    offsetAmount: Dp = 3.dp,
    onClick: (() -> Unit)? = null
): Modifier {
    val isNeo = MaterialTheme.isNeoBrutalist
    val isBento = MaterialTheme.isBentoCraft
    val isNothing = MaterialTheme.isNothingOs
    if (isNothing) {
        return this.applePressEffect(pressedScale = 0.97f, onClick = onClick)
    }
    if (isBento) {
        return this.applePressEffect(pressedScale = 0.93f, onClick = onClick)
    }
    if (!isNeo) {
        return this.applePressEffect(pressedScale = pressedScale, onClick = onClick)
    }
    var isPressed by remember { mutableStateOf(false) }
    val currentOnClick by rememberUpdatedState(onClick)
    return this
        .graphicsLayer {
            val px = if (isPressed) offsetAmount.toPx() else 0f
            translationX = px
            translationY = px
        }
        .pointerInput(Unit) {
            detectTapGestures(
                onPress = {
                    isPressed = true
                    tryAwaitRelease()
                    isPressed = false
                },
                onTap = { currentOnClick?.invoke() }
            )
        }
}

@Composable
fun foodLabCardShape(
    defaultShape: Shape = AppleCardShape,
    neoCornerRadius: Dp = NeoBrutalCornerRadiusCard
): Shape {
    return when {
        MaterialTheme.isNothingOs -> NothingCardShape
        MaterialTheme.isNeoBrutalist -> RoundedCornerShape(neoCornerRadius)
        MaterialTheme.isBentoCraft -> BentoCraftCardShape
        else -> defaultShape
    }
}

@Composable
fun foodLabCardBorder(
    defaultBorder: BorderStroke? = null,
    neoWidth: Dp = 2.dp,
    neoColor: Color = MaterialTheme.colorScheme.outline
): BorderStroke? {
    return when {
        MaterialTheme.isNothingOs -> BorderStroke(1.dp, NothingBorderVisible)
        MaterialTheme.isNeoBrutalist -> BorderStroke(neoWidth, neoColor)
        MaterialTheme.isBentoCraft -> BorderStroke(2.dp, BentoBorder)
        else -> defaultBorder
    }
}
