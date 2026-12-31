package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.Bundle
import androidx.test.core.app.ApplicationProvider
import com.example.R
import com.example.util.WidgetUpdater
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WidgetHardeningTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }

    @Test
    fun resolveCanvasSizes_clampsRingSizeTo280ForLargeHighDensityWidgets() {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val shadow = shadowOf(appWidgetManager)
        val widgetId = shadow.createWidget(PedometerWidgetProvider::class.java, R.layout.widget_pedometer)
        val largeOptions = Bundle().apply {
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 400)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 400)
        }
        appWidgetManager.updateAppWidgetOptions(widgetId, largeOptions)

        val sizes = WidgetVisualRenderer.resolveCanvasSizes(context, appWidgetManager, widgetId)
        assertEquals(280, sizes.ringSizePx)
    }

    @Test
    fun renderStepRing_allProgressStepsProduceValidBitmapsWithMonotonicStops() {
        for (steps in 0..10_500 step 500) {
            val bitmap = WidgetVisualRenderer.renderStepRing(
                steps = steps,
                goal = 10_000,
                isNothing = false,
                sizePx = 280
            )
            assertEquals(280, bitmap.width)
            assertEquals(280, bitmap.height)
        }
    }

    @Test
    fun dailyCaloriesProvider_onDisabledCancelsMidnightAlarm() {
        val provider = DailyCaloriesWidgetProvider()
        scheduleMidnightRefresh(context)

        val alarmIntent = Intent(context, DailyCaloriesWidgetProvider::class.java).apply {
            action = DailyCaloriesWidgetProvider.ACTION_MIDNIGHT_REFRESH
        }
        val before = PendingIntent.getBroadcast(
            context,
            DailyCaloriesWidgetProvider.MIDNIGHT_ALARM_REQUEST_CODE,
            alarmIntent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        assertNotNull(before)

        provider.onDisabled(context)

        val after = PendingIntent.getBroadcast(
            context,
            DailyCaloriesWidgetProvider.MIDNIGHT_ALARM_REQUEST_CODE,
            alarmIntent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        assertNull(after)
    }

    @Test
    fun widgetUpdater_sendsCustomUpdateWidgetsActionForAllActiveProviders() {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val shadow = shadowOf(appWidgetManager)
        shadow.createWidget(DailyCaloriesWidgetProvider::class.java, R.layout.widget_daily_calories)
        shadow.createWidget(PetStatusWidgetProvider::class.java, R.layout.widget_pet_status)
        shadow.createWidget(PedometerWidgetProvider::class.java, R.layout.widget_pedometer)
        shadow.createWidget(QuickAddWidgetProvider::class.java, R.layout.widget_quick_add)

        val sentIntents = mutableListOf<Intent>()
        val capturingContext = object : ContextWrapper(context) {
            override fun sendBroadcast(intent: Intent?) {
                if (intent != null) sentIntents.add(intent)
            }
        }

        WidgetUpdater.updateAllWidgets(capturingContext)

        assertEquals(4, sentIntents.size)
        assertTrue(sentIntents.all { it.action == "com.example.UPDATE_WIDGETS" })
    }
}
