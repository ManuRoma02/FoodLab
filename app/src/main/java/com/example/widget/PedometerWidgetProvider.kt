package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.util.PreferencesManager
import com.example.util.StepCounterStore
import kotlinx.coroutines.launch

class PedometerWidgetProvider : AppWidgetProvider() {

    companion object {
        @Volatile
        private var lastSensorCheckTimeMs: Long = 0L

        @Volatile
        private var lastHcSyncTimeMs: Long = 0L

        private const val SENSOR_DEBOUNCE_MS = 15_000L
        private const val HC_SYNC_DEBOUNCE_MS = 30_000L
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updatePedometerWidget(context, appWidgetManager, appWidgetId, StepCounterStore.savedSteps(context))
        }
        startAsyncRefreshes(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updatePedometerWidget(context, appWidgetManager, appWidgetId, StepCounterStore.savedSteps(context))
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == "ACTION_REFRESH_STEPS" || intent.action == Intent.ACTION_DATE_CHANGED || intent.action == Intent.ACTION_TIMEZONE_CHANGED || intent.action == Intent.ACTION_TIME_CHANGED || intent.action == "com.example.UPDATE_WIDGETS") {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(ComponentName(context, javaClass))
            val saved = StepCounterStore.savedSteps(context)
            for (id in appWidgetIds) {
                updatePedometerWidget(context, appWidgetManager, id, saved)
            }
            if (intent.action != "com.example.UPDATE_WIDGETS") {
                startAsyncRefreshes(context)
            }
        }
    }

    private fun startAsyncRefreshes(context: Context) {
        val coordinator = SharedPendingResult(try { goAsync() } catch (_: Exception) { null })
        val setupHold = coordinator.register()
        try {
            triggerSensorUpdate(context, coordinator)
            triggerHealthConnectSync(context, coordinator)
        } finally {
            setupHold()
        }
    }

    private fun triggerSensorUpdate(context: Context, coordinator: SharedPendingResult) {
        val now = System.currentTimeMillis()
        if (now - lastSensorCheckTimeMs < SENSOR_DEBOUNCE_MS) return
        lastSensorCheckTimeMs = now

        if (!PreferencesManager.getInstance(context).syncSteps.value) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) return
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager ?: return
        val stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) ?: return

        val done = coordinator.register()
        val handler = android.os.Handler(android.os.Looper.getMainLooper())
        var isFinished = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (isFinished) return
                event?.let {
                    if (it.sensor.type == Sensor.TYPE_STEP_COUNTER) {
                        val currentSteps = it.values[0].toInt()
                        val dailySteps = StepCounterStore.updateFromSensor(context, currentSteps)
                        
                        val appWidgetManager = AppWidgetManager.getInstance(context)
                        val appWidgetIds = appWidgetManager.getAppWidgetIds(ComponentName(context, PedometerWidgetProvider::class.java))
                        
                        for (id in appWidgetIds) {
                            updatePedometerWidget(context, appWidgetManager, id, dailySteps)
                        }
                    }
                }
                cleanup()
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

            fun cleanup() {
                if (!isFinished) {
                    isFinished = true
                    try {
                        sensorManager.unregisterListener(this)
                    } catch (_: Exception) {
                    } finally {
                        done()
                    }
                }
            }
        }

        handler.postDelayed({ listener.cleanup() }, 4000L)
        try {
            sensorManager.registerListener(listener, stepSensor, SensorManager.SENSOR_DELAY_NORMAL)
        } catch (_: Exception) {
            listener.cleanup()
        }
    }

    private fun triggerHealthConnectSync(context: Context, coordinator: SharedPendingResult) {
        val now = System.currentTimeMillis()
        if (now - lastHcSyncTimeMs < HC_SYNC_DEBOUNCE_MS) return
        lastHcSyncTimeMs = now

        val app = context.applicationContext as? com.example.FoodLabApplication ?: return
        val hcManager = app.healthConnectManager
        if (hcManager.checkAvailability() != com.example.util.HealthConnectAvailability.AVAILABLE) return

        val done = coordinator.register()
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            try {
                kotlinx.coroutines.withTimeout(5000L) {
                    if (hcManager.checkPermissionsGranted()) {
                        val result = hcManager.syncDailyData()
                        result.onSuccess { data ->
                            val hcSteps = data.steps.toInt()
                            val currentSteps = StepCounterStore.savedSteps(context)
                            if (hcSteps > currentSteps) {
                                StepCounterStore.setSteps(context, hcSteps)
                                val appWidgetManager = AppWidgetManager.getInstance(context)
                                val appWidgetIds = appWidgetManager.getAppWidgetIds(ComponentName(context, PedometerWidgetProvider::class.java))
                                for (id in appWidgetIds) {
                                    updatePedometerWidget(context, appWidgetManager, id, hcSteps)
                                }
                                com.example.util.WidgetUpdater.updateAllWidgets(context)
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                android.util.Log.w("PedometerWidgetProvider", "Failed to sync HC from widget", e)
            } finally {
                done()
            }
        }
    }
}

internal class SharedPendingResult(
    private val pendingResult: android.content.BroadcastReceiver.PendingResult?,
    private val onFinished: (() -> Unit)? = null
) {
    private val activeTasks = java.util.concurrent.atomic.AtomicInteger(0)
    private val finished = java.util.concurrent.atomic.AtomicBoolean(false)

    fun register(): () -> Unit {
        activeTasks.incrementAndGet()
        val released = java.util.concurrent.atomic.AtomicBoolean(false)
        return {
            if (released.compareAndSet(false, true) && activeTasks.decrementAndGet() <= 0) {
                finishNow()
            }
        }
    }

    private fun finishNow() {
        if (finished.compareAndSet(false, true)) {
            try {
                pendingResult?.finish()
            } catch (_: Exception) {
            } finally {
                onFinished?.invoke()
            }
        }
    }
}

internal fun updatePedometerWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int, steps: Int) {
    val views = RemoteViews(context.packageName, R.layout.widget_pedometer)
    val skin = WidgetVisualRenderer.resolveThemeSkin(context)
    val isNothing = skin == com.example.util.ThemeSkin.NOTHING_OS
    val isLight = WidgetVisualRenderer.isLightSkin(skin)
    val canvasSizes = WidgetVisualRenderer.resolveCanvasSizes(context, appWidgetManager, appWidgetId)

    views.setInt(R.id.widget_pedometer_container, "setBackgroundResource", WidgetVisualRenderer.bgResForSkin(skin))
    // Keep the 48dp touch target container strictly transparent so no box covers the ring!
    views.setInt(R.id.widget_refresh, "setBackgroundResource", android.R.color.transparent)
    views.setInt(
        R.id.pedometer_refresh_icon,
        "setBackgroundResource",
        when {
            isNothing -> R.drawable.widget_nothing_cta_bg
            isLight -> R.drawable.widget_refresh_circle_light_bg
            else -> R.drawable.widget_refresh_circle_bg
        }
    )
    views.setInt(
        R.id.pedometer_icon,
        "setColorFilter",
        when {
            isNothing -> 0xFFD71921.toInt()
            skin == com.example.util.ThemeSkin.BENTO_CRAFT -> 0xFFBE185D.toInt()
            skin == com.example.util.ThemeSkin.NEO_BRUTALISM -> 0xFFE11D48.toInt()
            else -> 0xFFFF9500.toInt()
        }
    )
    views.setInt(
        R.id.pedometer_refresh_icon,
        "setColorFilter",
        when {
            isNothing -> 0xFFE8E8E8.toInt()
            isLight -> 0xFF382218.toInt()
            else -> 0xFFC8C8D0.toInt()
        }
    )
    val mutedColor = WidgetVisualRenderer.mutedTextColor(skin)
    views.setTextViewText(R.id.pedometer_title, WidgetVisualRenderer.styledText("PASSI", isNothing))
    views.setTextColor(R.id.pedometer_title, mutedColor)
    views.setTextColor(R.id.steps_text, WidgetVisualRenderer.heroTextColor(skin))
    views.setTextViewText(R.id.steps_unit_text, WidgetVisualRenderer.styledText(if (isNothing) "PASSI" else "passi", isNothing))
    views.setTextColor(R.id.steps_unit_text, mutedColor)

    val launchIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val pendingLaunch = PendingIntent.getActivity(
        context,
        appWidgetId,
        launchIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    views.setOnClickPendingIntent(R.id.widget_pedometer_container, pendingLaunch)

    val refreshIntent = Intent(context, PedometerWidgetProvider::class.java).apply {
        action = "ACTION_REFRESH_STEPS"
    }
    val pendingRefresh = PendingIntent.getBroadcast(
        context,
        appWidgetId, // use appWidgetId as requestCode
        refreshIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    views.setOnClickPendingIntent(R.id.widget_refresh, pendingRefresh)
    
    if (steps >= 0) {
        val stepGoal = try {
            PreferencesManager.getInstance(context).stepGoal.value.coerceAtLeast(1000)
        } catch (_: Exception) {
            10000
        }
        views.setTextViewText(R.id.steps_text, WidgetVisualRenderer.styledText(steps.toString(), isNothing))
        views.setTextViewText(
            R.id.steps_goal_text,
            WidgetVisualRenderer.styledText("Obiettivo: %,d".format(Locale.ITALY, stepGoal), isNothing)
        )
        views.setTextColor(R.id.steps_goal_text, mutedColor)
        views.setProgressBar(R.id.steps_progress, stepGoal, steps, false)

        val ringBitmap = WidgetVisualRenderer.renderStepRing(
            steps = steps,
            goal = stepGoal,
            isNothing = isNothing,
            sizePx = canvasSizes.ringSizePx,
            isLight = isLight
        )
        views.setImageViewBitmap(R.id.steps_ring_image, ringBitmap)
        views.setViewVisibility(R.id.steps_ring_image, android.view.View.VISIBLE)
        views.setViewVisibility(R.id.steps_progress, android.view.View.INVISIBLE)
    }

    WidgetVisualRenderer.applyWidgetViews(appWidgetManager, appWidgetId, views)
}
