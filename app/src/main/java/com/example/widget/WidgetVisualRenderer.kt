package com.example.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.text.SpannableString
import android.text.Spanned
import android.text.style.TypefaceSpan
import com.example.util.PreferencesManager
import com.example.util.ThemeSkin
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Lightweight programmatic Canvas/Bitmap renderer for FoodLab AppWidgets.
 * Produces crisp, anti-aliased gauges, segmented progress bars, step dials,
 * and 1-bit Pocket Operator LCD sprites for RemoteViews.
 */
object WidgetVisualRenderer {

    internal data class WidgetCanvasSizes(
        val barWidthPx: Int,
        val barHeightPx: Int,
        val spriteSizePx: Int,
        val ringSizePx: Int
    )

    private val widgetUpdateLock = Any()

    internal fun applyWidgetViews(
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        views: android.widget.RemoteViews
    ) {
        synchronized(widgetUpdateLock) {
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    internal fun resolveThemeSkin(context: Context): ThemeSkin = try {
        PreferencesManager.getInstance(context).themeSkin.value
    } catch (_: Exception) {
        ThemeSkin.ORIGINAL
    }

    internal fun isNothingSkin(context: Context): Boolean =
        resolveThemeSkin(context) == ThemeSkin.NOTHING_OS

    internal fun bgResForSkin(skin: ThemeSkin): Int = when (skin) {
        ThemeSkin.NOTHING_OS -> com.example.R.drawable.widget_nothing_bg
        ThemeSkin.NEO_BRUTALISM -> com.example.R.drawable.widget_neo_bg
        ThemeSkin.BENTO_CRAFT -> com.example.R.drawable.widget_bento_bg
        else -> com.example.R.drawable.widget_surface_bg
    }

    internal fun heroTextColor(skin: ThemeSkin, isOverTarget: Boolean = false): Int = when {
        isOverTarget && skin == ThemeSkin.NOTHING_OS -> 0xFFEE383F.toInt()
        isOverTarget && skin == ThemeSkin.NEO_BRUTALISM -> 0xFFE11D48.toInt()
        isOverTarget && skin == ThemeSkin.BENTO_CRAFT -> 0xFFDC2626.toInt()
        isOverTarget -> 0xFFFF453A.toInt()
        skin == ThemeSkin.NEO_BRUTALISM -> 0xFF000000.toInt()
        skin == ThemeSkin.BENTO_CRAFT -> 0xFF382218.toInt()
        else -> 0xFFFFFFFF.toInt()
    }

    internal fun mutedTextColor(skin: ThemeSkin): Int = when (skin) {
        ThemeSkin.NOTHING_OS -> 0xFF999999.toInt()
        ThemeSkin.NEO_BRUTALISM -> 0xFF404040.toInt()
        ThemeSkin.BENTO_CRAFT -> 0xFF6B4D40.toInt()
        else -> 0xFF9A9AA2.toInt()
    }

    internal fun isLightSkin(skin: ThemeSkin): Boolean =
        skin == ThemeSkin.NEO_BRUTALISM || skin == ThemeSkin.BENTO_CRAFT

    internal fun styledText(text: String, isNothing: Boolean): CharSequence {
        if (!isNothing || text.isEmpty()) return text
        return SpannableString(text).apply {
            setSpan(TypefaceSpan("monospace"), 0, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
    }

    internal fun resolveCanvasSizes(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        defaultWidthDp: Int = 110,
        defaultHeightDp: Int = 110
    ): WidgetCanvasSizes {
        val options = try {
            appWidgetManager.getAppWidgetOptions(appWidgetId)
        } catch (_: Exception) {
            null
        }
        val minW = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0) ?: 0
        val minH = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0) ?: 0
        val widthDp = if (minW > 0) minW else defaultWidthDp
        val heightDp = if (minH > 0) minH else defaultHeightDp
        val minDimDp = min(widthDp, heightDp)
        val density = context.resources.displayMetrics.density.coerceAtLeast(1f)

        return WidgetCanvasSizes(
            barWidthPx = (widthDp * density * 2.2f).roundToInt().coerceIn(220, 640),
            barHeightPx = (14 * density).roundToInt().coerceIn(14, 26),
            spriteSizePx = (minDimDp * density * 0.72f).roundToInt().coerceIn(112, 240),
            ringSizePx = (minDimDp * density * 1.45f).roundToInt().coerceIn(160, 380)
        )
    }

    private const val NOTHING_RED = 0xFFD71921.toInt()
    private const val NOTHING_GREEN = 0xFF4A9E5C.toInt()
    private const val NOTHING_WHITE = 0xFFFFFFFF.toInt()
    private const val NOTHING_TEXT_PRIMARY = 0xFFE8E8E8.toInt()
    private const val NOTHING_TEXT_SECONDARY = 0xFF999999.toInt()
    private const val NOTHING_PANEL_BG = 0xFF0C0C0C.toInt()
    private const val NOTHING_LCD_OFF = 0xFF171717.toInt()
    private const val NOTHING_BORDER = 0xFF333333.toInt()
    private const val NOTHING_SEGMENT_OFF = 0xFF222222.toInt()

    private const val APPLE_TRACK = 0xFF242429.toInt()
    private const val APPLE_TRACK_BORDER = 0xFF35353D.toInt()
    private const val APPLE_GREEN = 0xFF30D158.toInt()
    private const val APPLE_GREEN_LIGHT = 0xFF4CE072.toInt()
    private const val APPLE_ORANGE = 0xFFFF9500.toInt()
    private const val APPLE_AMBER = 0xFFFFB340.toInt()
    private const val APPLE_RED = 0xFFFF453A.toInt()
    private const val APPLE_RED_DARK = 0xFFD93025.toInt()

    // 12x12 discrete 1-bit pixel patterns matching NothingPocketOperatorLcd
    private val PO_PET_IDLE = intArrayOf(
        0b000000000000,
        0b001000001000, // antennae
        0b001111111100, // head
        0b011111111110,
        0b011011110110, // eyes
        0b011111111110,
        0b011100001110, // mouth
        0b001111111100, // chin
        0b000111111000, // neck
        0b001111111100, // body
        0b010111111010, // arms
        0b000100001000  // feet
    )

    private val PO_PET_ALERT = intArrayOf(
        0b000001100000, // ! top
        0b000001100000,
        0b000000000000, // ! dot
        0b001111111100,
        0b011011110110, // big eyes
        0b011111111110,
        0b011100001110, // open mouth
        0b001111111100,
        0b001111111100,
        0b011111111110,
        0b000111111000,
        0b001000000100
    )

    fun renderCalorieProgressBar(
        consumed: Int,
        target: Int,
        isNothing: Boolean,
        widthPx: Int = 360,
        heightPx: Int = 20,
        isLight: Boolean = false
    ): Bitmap {
        val safeW = widthPx.coerceAtLeast(32)
        val safeH = heightPx.coerceAtLeast(8)
        val bitmap = Bitmap.createBitmap(safeW, safeH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val safeTarget = target.coerceAtLeast(1)
        val ratio = (consumed.toFloat() / safeTarget.toFloat()).coerceIn(0f, 1f)
        val isOverLimit = consumed > safeTarget

        if (isNothing) {
            val segments = 16
            val gap = (safeW * 0.014f).coerceAtLeast(2f)
            val segWidth = (safeW - gap * (segments - 1)) / segments.toFloat()
            val activeCount = if (consumed <= 0) 0 else (ratio * segments).roundToInt().coerceIn(1, segments)
            val activeColor = when {
                isOverLimit -> NOTHING_RED
                ratio >= 0.85f -> NOTHING_GREEN
                else -> NOTHING_WHITE
            }

            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
            val top = safeH * 0.14f
            val bottom = safeH * 0.86f
            val segR = (bottom - top) * 0.28f
            for (i in 0 until segments) {
                val left = i * (segWidth + gap)
                paint.color = if (i < activeCount) activeColor else NOTHING_SEGMENT_OFF
                canvas.drawRoundRect(RectF(left, top, left + segWidth, bottom), segR, segR, paint)
            }
            return bitmap
        }

        // Apple / Bento / Neo smooth capsule bar (no heavy wireframe border)
        val pad = 1f
        val trackRect = RectF(pad, pad, safeW - pad, safeH - pad)
        val radius = trackRect.height() / 2f

        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = if (isLight) 0x22000000 else 0x24FFFFFF
        }
        canvas.drawRoundRect(trackRect, radius, radius, trackPaint)

        if (consumed > 0) {
            val minFill = trackRect.height()
            val fillWidth = (trackRect.width() * ratio).coerceAtLeast(minFill).coerceAtMost(trackRect.width())
            val fillRect = RectF(trackRect.left, trackRect.top, trackRect.left + fillWidth, trackRect.bottom)
            val startColor = when {
                isOverLimit -> APPLE_RED_DARK
                ratio >= 0.80f -> if (isLight) 0xFF047857.toInt() else APPLE_GREEN
                else -> if (isLight) 0xFFD97706.toInt() else APPLE_ORANGE
            }
            val endColor = when {
                isOverLimit -> APPLE_RED
                ratio >= 0.80f -> if (isLight) 0xFF10B981.toInt() else APPLE_GREEN_LIGHT
                else -> if (isLight) 0xFFF59E0B.toInt() else APPLE_AMBER
            }
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                shader = LinearGradient(
                    fillRect.left,
                    0f,
                    fillRect.right,
                    0f,
                    startColor,
                    endColor,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRoundRect(fillRect, radius, radius, fillPaint)
        }

        return bitmap
    }

    fun renderPocketOperatorSprite(
        isOverLimit: Boolean,
        hasData: Boolean,
        sizePx: Int = 144
    ): Bitmap {
        val safeSize = sizePx.coerceAtLeast(48)
        val bitmap = Bitmap.createBitmap(safeSize, safeSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val outerRect = RectF(1.5f, 1.5f, safeSize - 1.5f, safeSize - 1.5f)
        val corner = safeSize * 0.12f

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = NOTHING_PANEL_BG
        }
        canvas.drawRoundRect(outerRect, corner, corner, bgPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (safeSize * 0.018f).coerceAtLeast(1.5f)
            color = if (isOverLimit) NOTHING_RED else NOTHING_BORDER
        }
        canvas.drawRoundRect(outerRect, corner, corner, borderPaint)

        // Top telemetry LED dot + status bars
        val topPad = safeSize * 0.10f
        val leftPad = safeSize * 0.11f
        val ledRadius = (safeSize * 0.032f).coerceAtLeast(2.5f)
        val ledPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = when {
                isOverLimit -> NOTHING_RED
                hasData -> NOTHING_GREEN
                else -> NOTHING_TEXT_SECONDARY
            }
        }
        canvas.drawCircle(leftPad + ledRadius, topPad + ledRadius, ledRadius, ledPaint)

        // Subtle telemetry ticks on top-right
        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val tickWidth = safeSize * 0.08f
        val tickHeight = (safeSize * 0.028f).coerceAtLeast(2f)
        val tickRight = safeSize - leftPad
        for (i in 0 until 3) {
            tickPaint.color = when {
                isOverLimit -> NOTHING_RED
                i == 0 && !hasData -> NOTHING_TEXT_SECONDARY
                hasData -> NOTHING_TEXT_PRIMARY
                else -> NOTHING_BORDER
            }
            val rx = tickRight - (2 - i) * (tickWidth + safeSize * 0.025f)
            canvas.drawRect(rx - tickWidth, topPad + ledRadius - tickHeight / 2f, rx, topPad + ledRadius + tickHeight / 2f, tickPaint)
        }

        // 12x12 1-bit pixel matrix centered vertically below top bar
        val matrixSize = safeSize * 0.64f
        val matrixLeft = safeSize * 0.11f
        val matrixTop = safeSize * 0.24f
        val cellSize = matrixSize / 12f
        val cellGap = (cellSize * 0.14f).coerceAtLeast(0.8f)

        val pattern = if (isOverLimit) PO_PET_ALERT else PO_PET_IDLE
        val activePixelColor = if (isOverLimit) NOTHING_RED else NOTHING_WHITE
        val pixelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

        for (r in 0 until 12) {
            val rowBits = pattern[r]
            for (c in 0 until 12) {
                val isBitSet = (rowBits and (1 shl (11 - c))) != 0
                pixelPaint.color = if (isBitSet) activePixelColor else NOTHING_LCD_OFF
                val x = matrixLeft + c * cellSize + cellGap * 0.5f
                val y = matrixTop + r * cellSize + cellGap * 0.5f
                val side = cellSize - cellGap
                canvas.drawRect(x, y, x + side, y + side, pixelPaint)
            }
        }

        // Mini hardware VU meter on right edge
        val vuLeft = matrixLeft + matrixSize + safeSize * 0.055f
        val vuBottom = matrixTop + matrixSize
        val barH = (safeSize * 0.042f).coerceAtLeast(3f)
        val barGap = (safeSize * 0.042f).coerceAtLeast(3f)
        val activeBars = when {
            isOverLimit -> 4
            hasData -> 3
            else -> 1
        }
        val vuPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        for (idx in 0 until 4) {
            val level = idx + 1
            val barW = ((safeSize * 0.032f) * level).coerceAtLeast(3f)
            vuPaint.color = when {
                level > activeBars -> NOTHING_BORDER
                level == 4 -> NOTHING_RED
                else -> NOTHING_WHITE
            }
            val top = vuBottom - level * barH - idx * barGap
            canvas.drawRect(vuLeft, top, vuLeft + barW, top + barH, vuPaint)
        }

        return bitmap
    }

    fun renderStepRing(
        steps: Int,
        goal: Int,
        isNothing: Boolean,
        sizePx: Int = 220,
        isLight: Boolean = false
    ): Bitmap {
        val safeSize = sizePx.coerceAtLeast(64)
        val bitmap = Bitmap.createBitmap(safeSize, safeSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val safeGoal = goal.coerceAtLeast(1)
        val progress = (steps.toFloat() / safeGoal.toFloat()).coerceIn(0f, 1f)
        val goalReached = steps >= safeGoal
        val cx = safeSize / 2f
        val cy = safeSize / 2f

        if (isNothing) {
            // 32-tick mechanical Glyph dial
            val tickCount = 32
            val activeTicks = if (steps <= 0) 0 else (progress * tickCount).roundToInt().coerceIn(1, tickCount)
            val outerR = safeSize * 0.45f
            val innerR = safeSize * 0.36f
            val innerGuideR = safeSize * 0.32f

            val guidePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 1.2f
                color = 0xFF262626.toInt()
            }
            canvas.drawCircle(cx, cy, innerGuideR, guidePaint)

            val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = (safeSize * 0.022f).coerceAtLeast(2.5f)
                strokeCap = Paint.Cap.BUTT
            }

            for (i in 0 until tickCount) {
                val angleRad = Math.toRadians((-90.0 + i * (360.0 / tickCount)))
                val cosA = cos(angleRad).toFloat()
                val sinA = sin(angleRad).toFloat()

                tickPaint.color = when {
                    i < activeTicks && goalReached -> NOTHING_GREEN
                    i == activeTicks - 1 && activeTicks > 0 -> NOTHING_RED
                    i < activeTicks -> NOTHING_WHITE
                    else -> NOTHING_BORDER
                }
                canvas.drawLine(
                    cx + innerR * cosA,
                    cy + innerR * sinA,
                    cx + outerR * cosA,
                    cy + outerR * sinA,
                    tickPaint
                )
            }
            return bitmap
        }

        // Apple / Bento / Neo Fitness Ring (borderless translucent track)
        val stroke = (safeSize * 0.105f).coerceAtLeast(7f)
        val inset = stroke / 2f + 4f
        val oval = RectF(inset, inset, safeSize - inset, safeSize - inset)

        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
            color = if (isLight) 0x22000000 else 0x26FFFFFF
        }
        canvas.drawOval(oval, trackPaint)

        if (progress > 0f) {
            val sweepAngle = (progress * 360f).coerceAtLeast(6f)
            val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = stroke
                strokeCap = Paint.Cap.ROUND
            }
            if (goalReached || progress >= 0.92f) {
                val goalColors = intArrayOf(APPLE_GREEN, APPLE_GREEN_LIGHT, APPLE_GREEN)
                val goalStops = floatArrayOf(0f, 0.5f, 1f)
                val sweepShader = SweepGradient(cx, cy, goalColors, goalStops)
                val matrix = android.graphics.Matrix()
                matrix.postRotate(-90f, cx, cy)
                sweepShader.setLocalMatrix(matrix)
                arcPaint.shader = sweepShader
            } else {
                // Keep the round start-cap cleanly orange and hold green through the round end-cap
                // so the SweepGradient only transitions back across the undrawn arc gap.
                val p = progress.coerceIn(0.06f, 0.91f)
                val midStop = (p * 0.50f).coerceAtLeast(0.02f)
                val capHoldStop = (p + 0.03f).coerceAtMost(0.95f)
                val colors = intArrayOf(APPLE_ORANGE, APPLE_AMBER, APPLE_GREEN, APPLE_GREEN, APPLE_ORANGE)
                val stops = floatArrayOf(0f, midStop, p, capHoldStop, 0.985f)
                val sweepShader = SweepGradient(cx, cy, colors, stops)
                val matrix = android.graphics.Matrix()
                matrix.postRotate(-90f, cx, cy)
                sweepShader.setLocalMatrix(matrix)
                arcPaint.shader = sweepShader
            }
            canvas.drawArc(oval, -90f, sweepAngle, false, arcPaint)
        }

        return bitmap
    }
}
