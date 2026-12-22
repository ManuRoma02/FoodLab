package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.AppDatabase
import com.example.ui.SessionManager
import com.example.util.MealTypes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Date

class PetStatusWidgetProvider : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action
        if (action == Intent.ACTION_DATE_CHANGED || 
            action == Intent.ACTION_TIMEZONE_CHANGED || 
            action == Intent.ACTION_TIME_CHANGED || 
            action == "com.example.UPDATE_WIDGETS"
        ) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val appWidgetIds = intent.getIntArrayExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS)
                ?: appWidgetManager.getAppWidgetIds(android.content.ComponentName(context, javaClass))
            if (appWidgetIds.isNotEmpty()) {
                updateWidgetsAsync(context, appWidgetManager, appWidgetIds)
            }
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        updateWidgetsAsync(context, appWidgetManager, appWidgetIds)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateWidgetsAsync(context, appWidgetManager, intArrayOf(appWidgetId))
    }

    private fun updateWidgetsAsync(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val pendingResult = try { goAsync() } catch (_: Exception) { null }
        val job = CoroutineScope(Dispatchers.IO).launch {
            try {
                kotlinx.coroutines.withTimeoutOrNull(8000L) {
                    ids.forEach { updatePetWidget(context, manager, it) }
                }
            } catch (e: Exception) {
                android.util.Log.e("PetStatusWidget", "Error updating pet widgets", e)
            } finally {
                try {
                    pendingResult?.finish()
                } catch (_: Exception) {}
            }
        }
        activeJobs.add(job)
        job.invokeOnCompletion { activeJobs.remove(job) }
    }

    companion object {
        private val activeJobs = java.util.concurrent.CopyOnWriteArrayList<kotlinx.coroutines.Job>()

        internal suspend fun awaitIdleForTests() {
            activeJobs.toList().forEach { it.join() }
        }
    }
}


private fun percentageOf(consumed: Int, target: Int): Int {
    if (target <= 0) return 0
    return ((consumed.toFloat() / target.toFloat()) * 100).toInt().coerceIn(0, 100)
}

internal suspend fun updatePetWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
    val views = RemoteViews(context.packageName, R.layout.widget_pet_status)
    val skin = WidgetVisualRenderer.resolveThemeSkin(context)
    val isNothing = skin == com.example.util.ThemeSkin.NOTHING_OS
    val isNeo = skin == com.example.util.ThemeSkin.NEO_BRUTALISM
    val isBento = skin == com.example.util.ThemeSkin.BENTO_CRAFT
    val isLight = WidgetVisualRenderer.isLightSkin(skin)
    val canvasSizes = WidgetVisualRenderer.resolveCanvasSizes(context, appWidgetManager, appWidgetId)

    views.setInt(R.id.widget_pet_container, "setBackgroundResource", WidgetVisualRenderer.bgResForSkin(skin))
    views.setInt(
        R.id.pet_hero_panel,
        "setBackgroundResource",
        if (isNothing) R.drawable.widget_nothing_panel_bg else R.drawable.widget_mascot_halo_bg
    )
    val carbsBg = when {
        isNothing -> R.drawable.widget_nothing_macro_bg
        isNeo -> R.drawable.widget_neo_macro_bg
        isBento -> R.drawable.widget_bento_macro_bg
        else -> R.drawable.widget_macro_carbs_bg
    }
    val proteinBg = when {
        isNothing -> R.drawable.widget_nothing_macro_bg
        isNeo -> R.drawable.widget_neo_macro_bg
        isBento -> R.drawable.widget_bento_macro_bg
        else -> R.drawable.widget_macro_protein_bg
    }
    val fatBg = when {
        isNothing -> R.drawable.widget_nothing_macro_bg
        isNeo -> R.drawable.widget_neo_macro_bg
        isBento -> R.drawable.widget_bento_macro_bg
        else -> R.drawable.widget_macro_fat_bg
    }
    views.setInt(R.id.carbs_pill, "setBackgroundResource", carbsBg)
    views.setInt(R.id.protein_pill, "setBackgroundResource", proteinBg)
    views.setInt(R.id.fat_pill, "setBackgroundResource", fatBg)
    views.setTextViewText(R.id.carbs_label, WidgetVisualRenderer.styledText("CARB", isNothing))
    views.setTextViewText(R.id.protein_label, WidgetVisualRenderer.styledText("PROT", isNothing))
    views.setTextViewText(R.id.fat_label, WidgetVisualRenderer.styledText("GRASSI", isNothing))
    val labelColor = WidgetVisualRenderer.mutedTextColor(skin)
    views.setTextColor(R.id.carbs_label, labelColor)
    views.setTextColor(R.id.protein_label, labelColor)
    views.setTextColor(R.id.fat_label, labelColor)
    views.setTextColor(
        R.id.carbs_text,
        when {
            isNothing -> 0xFFD4A843.toInt()
            isLight -> 0xFFB45309.toInt()
            else -> 0xFFFBBF24.toInt()
        }
    )
    views.setTextColor(
        R.id.protein_text,
        when {
            isNothing -> 0xFF4A9E5C.toInt()
            isLight -> 0xFF047857.toInt()
            else -> 0xFF4ADE80.toInt()
        }
    )
    views.setTextColor(
        R.id.fat_text,
        when {
            isNothing -> 0xFF5B9BF6.toInt()
            isLight -> 0xFF0369A1.toInt()
            else -> 0xFF22D3EE.toInt()
        }
    )
    
    // Clicking the widget opens Home (Dashboard)
    val appIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val appPendingIntent = PendingIntent.getActivity(
        context,
        appWidgetId,
        appIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    views.setOnClickPendingIntent(R.id.widget_pet_container, appPendingIntent)

    try {
        val db = AppDatabase.getDatabase(context)
        val today = SessionManager.formatDate(Date())
        
        val meals = db.mealEntryDao().getMealsForDateOnce(today)
        val caloriesConsumed = meals.sumOf { it.calories }
        val proConsumed = meals.sumOf { it.protein.toDouble() }.toInt()
        val carbConsumed = meals.sumOf { it.carbs.toDouble() }.toInt()
        val fatConsumed = meals.sumOf { it.fat.toDouble() }.toInt()

        val app = context.applicationContext as? com.example.FoodLabApplication
        val target = app?.repository?.resolveTargetForDateOnce(today) ?: run {
            val dayString = com.example.util.TargetResolver.getWeekdayName(today)
            db.dailyTargetDao().getTargetForDateOnce(today)
                ?: db.dailyTargetDao().getTargetForDateOnce(dayString)
                ?: db.dailyTargetDao().getFixedTargetOnce()
        }

        val targetCals = target?.targetCalories ?: com.example.data.DailyTarget.DEFAULT_TARGET_CALORIES
        val steps = com.example.util.StepCounterStore.savedSteps(context, today)
        val latestWeight = try {
            db.weightLogDao().getLatestWeightOnce()?.weightKg
        } catch (_: Exception) { null }
        val burned = com.example.util.NutritionCalculator.calculateCaloriesBurned(steps, latestWeight)
        val effectiveTarget = targetCals + burned
        val isOverTarget = caloriesConsumed > effectiveTarget

        views.setTextViewText(R.id.pet_hp_text, WidgetVisualRenderer.styledText(caloriesConsumed.toString(), isNothing))
        views.setTextColor(R.id.pet_hp_text, WidgetVisualRenderer.heroTextColor(skin, isOverTarget))
        val targetLabel = if (burned > 0) "su $targetCals (+$burned) kcal" else "su $targetCals kcal"
        views.setTextViewText(R.id.pet_target_text, WidgetVisualRenderer.styledText(targetLabel, isNothing))
        views.setTextColor(R.id.pet_target_text, labelColor)

        views.setTextViewText(R.id.protein_text, WidgetVisualRenderer.styledText("${proConsumed}g", isNothing))
        views.setTextViewText(R.id.carbs_text, WidgetVisualRenderer.styledText("${carbConsumed}g", isNothing))
        views.setTextViewText(R.id.fat_text, WidgetVisualRenderer.styledText("${fatConsumed}g", isNothing))
        views.setContentDescription(R.id.protein_text, "Proteine: $proConsumed grammi")
        views.setContentDescription(R.id.carbs_text, "Carboidrati: $carbConsumed grammi")
        views.setContentDescription(R.id.fat_text, "Grassi: $fatConsumed grammi")

        when {
            isOverTarget -> {
                views.setTextViewText(R.id.pet_status_text, WidgetVisualRenderer.styledText("ECCESSO", isNothing))
                views.setTextColor(R.id.pet_status_text, WidgetVisualRenderer.heroTextColor(skin, isOverTarget = true))
            }
            caloriesConsumed == 0 -> {
                views.setTextViewText(R.id.pet_status_text, WidgetVisualRenderer.styledText("A DIGIUNO", isNothing))
                views.setTextColor(R.id.pet_status_text, labelColor)
            }
            else -> {
                views.setTextViewText(R.id.pet_status_text, WidgetVisualRenderer.styledText("IN TARGET", isNothing))
                views.setTextColor(
                    R.id.pet_status_text,
                    when {
                        isNothing -> 0xFF4A9E5C.toInt()
                        isLight -> 0xFF047857.toInt()
                        else -> 0xFF4ADE80.toInt()
                    }
                )
            }
        }
        views.setContentDescription(R.id.pet_hp_text, "Calorie: $caloriesConsumed. Target: $effectiveTarget kcal.")

        val progressBitmap = WidgetVisualRenderer.renderCalorieProgressBar(
            consumed = caloriesConsumed,
            target = effectiveTarget,
            isNothing = isNothing,
            widthPx = canvasSizes.barWidthPx,
            heightPx = canvasSizes.barHeightPx,
            isLight = isLight
        )
        views.setImageViewBitmap(R.id.pet_progress_bar, progressBitmap)

        if (isNothing) {
            val spriteBitmap = WidgetVisualRenderer.renderPocketOperatorSprite(
                isOverLimit = isOverTarget,
                hasData = caloriesConsumed > 0,
                sizePx = canvasSizes.spriteSizePx
            )
            views.setImageViewBitmap(R.id.pet_image, spriteBitmap)
        } else {
            views.setImageViewResource(R.id.pet_image, R.drawable.foodlab_mascot_duo_widget)
        }

        WidgetVisualRenderer.applyWidgetViews(appWidgetManager, appWidgetId, views)
    } catch (e: Exception) {
        views.setTextViewText(R.id.pet_status_text, WidgetVisualRenderer.styledText("APRI APP", isNothing))
        views.setTextViewText(R.id.pet_hp_text, WidgetVisualRenderer.styledText("—", isNothing))
        views.setTextViewText(R.id.pet_target_text, WidgetVisualRenderer.styledText("Apri FoodLab", isNothing))
        views.setTextViewText(R.id.protein_text, WidgetVisualRenderer.styledText("—", isNothing))
        views.setTextViewText(R.id.carbs_text, WidgetVisualRenderer.styledText("—", isNothing))
        views.setTextViewText(R.id.fat_text, WidgetVisualRenderer.styledText("—", isNothing))
        val progressBitmap = WidgetVisualRenderer.renderCalorieProgressBar(
            consumed = 0,
            target = 2000,
            isNothing = isNothing,
            widthPx = canvasSizes.barWidthPx,
            heightPx = canvasSizes.barHeightPx,
            isLight = isLight
        )
        views.setImageViewBitmap(R.id.pet_progress_bar, progressBitmap)
        if (isNothing) {
            views.setImageViewBitmap(
                R.id.pet_image,
                WidgetVisualRenderer.renderPocketOperatorSprite(false, false, canvasSizes.spriteSizePx)
            )
        } else {
            views.setImageViewResource(R.id.pet_image, R.drawable.foodlab_mascot_duo_widget)
        }
        WidgetVisualRenderer.applyWidgetViews(appWidgetManager, appWidgetId, views)
    }
}
