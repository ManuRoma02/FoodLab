package com.example.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.os.Bundle
import android.text.Layout
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.example.R
import com.example.util.PreferencesManager
import com.example.util.StepCounterStore
import com.example.util.ThemeSkin
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WidgetModernDesignTest {

    private lateinit var context: Context
    private lateinit var prefs: PreferencesManager

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        prefs = PreferencesManager.getInstance(context)
        prefs.setThemeSkin(ThemeSkin.ORIGINAL)
    }

    @After
    fun tearDown() {
        runBlocking {
            DailyCaloriesWidgetProvider.awaitIdleForTests()
            PetStatusWidgetProvider.awaitIdleForTests()
        }
        prefs.setThemeSkin(ThemeSkin.ORIGINAL)
    }

    @Test
    fun renderCalorieProgressBar_producesDistinctAppleAndNothingBitmaps() {
        val appleEmpty = WidgetVisualRenderer.renderCalorieProgressBar(0, 2000, isNothing = false, widthPx = 300, heightPx = 18)
        val appleFull = WidgetVisualRenderer.renderCalorieProgressBar(1800, 2000, isNothing = false, widthPx = 300, heightPx = 18)
        val nothingNormal = WidgetVisualRenderer.renderCalorieProgressBar(1200, 2000, isNothing = true, widthPx = 300, heightPx = 18)
        val nothingOver = WidgetVisualRenderer.renderCalorieProgressBar(2400, 2000, isNothing = true, widthPx = 300, heightPx = 18)

        assertEquals(300, appleEmpty.width)
        assertEquals(18, appleEmpty.height)
        assertTrue(countNonTransparentPixels(appleFull) > 0)
        assertTrue(hasPixelColor(nothingOver, 0xFFD71921.toInt()))
        assertTrue(hasPixelColor(nothingNormal, 0xFFFFFFFF.toInt()))
    }

    @Test
    fun renderPocketOperatorSprite_rendersIdleAndOverLimitAlert() {
        val idleSprite = WidgetVisualRenderer.renderPocketOperatorSprite(isOverLimit = false, hasData = true, sizePx = 144)
        val alertSprite = WidgetVisualRenderer.renderPocketOperatorSprite(isOverLimit = true, hasData = true, sizePx = 144)

        assertEquals(144, idleSprite.width)
        assertEquals(144, idleSprite.height)
        assertTrue(hasPixelColor(idleSprite, 0xFFFFFFFF.toInt()))
        assertTrue(hasPixelColor(idleSprite, 0xFF4A9E5C.toInt()))
        assertTrue(hasPixelColor(alertSprite, 0xFFD71921.toInt()))
    }

    @Test
    fun renderStepRing_rendersAppleRingAndNothingGlyphDial() {
        val appleRing = WidgetVisualRenderer.renderStepRing(steps = 6500, goal = 10000, isNothing = false, sizePx = 220)
        val nothingRing = WidgetVisualRenderer.renderStepRing(steps = 6500, goal = 10000, isNothing = true, sizePx = 220)
        val nothingGoal = WidgetVisualRenderer.renderStepRing(steps = 10000, goal = 10000, isNothing = true, sizePx = 220)

        assertEquals(220, appleRing.width)
        assertTrue(countNonTransparentPixels(appleRing) > 0)
        assertTrue(hasPixelColor(nothingRing, 0xFFD71921.toInt()))
        assertTrue(hasPixelColor(nothingRing, 0xFFFFFFFF.toInt()))
        assertTrue(hasPixelColor(nothingGoal, 0xFF4A9E5C.toInt()))
    }

    @Test
    fun dailyCaloriesWidget_updatesCleanlyInOriginalAndNothingOs() = runBlocking {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val shadow = shadowOf(appWidgetManager)
        val widgetId = shadow.createWidget(DailyCaloriesWidgetProvider::class.java, R.layout.widget_daily_calories)
        DailyCaloriesWidgetProvider.awaitIdleForTests()

        prefs.setThemeSkin(ThemeSkin.ORIGINAL)
        updateWidget(context, appWidgetManager, widgetId)
        val appleView = shadow.getViewFor(widgetId) as ViewGroup
        assertNotNull(appleView.findViewById<ImageView>(R.id.daily_progress_bar).drawable)
        assertEquals(View.GONE, appleView.findViewById<View>(R.id.daily_status_dot).visibility)
        assertEquals("AGGIUNGI", appleView.findViewById<TextView>(R.id.btn_add_food_text).text.toString())

        prefs.setThemeSkin(ThemeSkin.NOTHING_OS)
        updateWidget(context, appWidgetManager, widgetId)
        val nothingView = shadow.getViewFor(widgetId) as ViewGroup
        assertEquals(View.VISIBLE, nothingView.findViewById<View>(R.id.daily_status_dot).visibility)
        assertTrue(nothingView.findViewById<ImageView>(R.id.daily_progress_bar).drawable is BitmapDrawable)
        assertTrue(nothingView.findViewById<ImageView>(R.id.daily_mascot_image).drawable is BitmapDrawable)
    }

    @Test
    fun petStatusWidget_updatesCleanlyInOriginalAndNothingOsAndKeepsMinimalMacros() = runBlocking {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val shadow = shadowOf(appWidgetManager)
        val widgetId = shadow.createWidget(PetStatusWidgetProvider::class.java, R.layout.widget_pet_status)
        PetStatusWidgetProvider.awaitIdleForTests()

        prefs.setThemeSkin(ThemeSkin.ORIGINAL)
        updatePetWidget(context, appWidgetManager, widgetId)
        val appleView = shadow.getViewFor(widgetId) as ViewGroup
        assertTrue(appleView.findViewById<ImageView>(R.id.pet_progress_bar).drawable is BitmapDrawable)

        prefs.setThemeSkin(ThemeSkin.NOTHING_OS)
        updatePetWidget(context, appWidgetManager, widgetId)
        val nothingView = shadow.getViewFor(widgetId) as ViewGroup
        assertTrue(nothingView.findViewById<ImageView>(R.id.pet_image).drawable is BitmapDrawable)
        assertTrue(nothingView.findViewById<ImageView>(R.id.pet_progress_bar).drawable is BitmapDrawable)
        listOf(R.id.carbs_text, R.id.protein_text, R.id.fat_text).forEach { id ->
            val value = nothingView.findViewById<TextView>(id).text.toString()
            assertTrue("Macro '$value' should stay compact", value.matches(Regex("\\d+g")))
        }
    }

    @Test
    fun pedometerWidget_rendersStepRingBitmapInOriginalAndNothingOs() {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val shadow = shadowOf(appWidgetManager)
        val widgetId = shadow.createWidget(PedometerWidgetProvider::class.java, R.layout.widget_pedometer)
        StepCounterStore.setSteps(context, 7200)
        prefs.setStepGoal(10000)

        prefs.setThemeSkin(ThemeSkin.ORIGINAL)
        updatePedometerWidget(context, appWidgetManager, widgetId, 7200)
        val appleView = shadow.getViewFor(widgetId)
        assertEquals(View.VISIBLE, appleView.findViewById<ImageView>(R.id.steps_ring_image).visibility)
        assertEquals(View.INVISIBLE, appleView.findViewById<ProgressBar>(R.id.steps_progress).visibility)
        assertEquals(7200, appleView.findViewById<ProgressBar>(R.id.steps_progress).progress)
        assertTrue(appleView.findViewById<ImageView>(R.id.steps_ring_image).drawable is BitmapDrawable)

        prefs.setThemeSkin(ThemeSkin.NOTHING_OS)
        updatePedometerWidget(context, appWidgetManager, widgetId, 7200)
        val nothingView = shadow.getViewFor(widgetId)
        assertEquals("7200", nothingView.findViewById<TextView>(R.id.steps_text).text.toString())
        assertEquals("PASSI", nothingView.findViewById<TextView>(R.id.steps_unit_text).text.toString())
        assertTrue(nothingView.findViewById<ImageView>(R.id.steps_ring_image).drawable is BitmapDrawable)
    }

    @Test
    fun quickAddWidget_rendersInOriginalAndNothingOsWithoutClippingAt60dp() {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val shadow = shadowOf(appWidgetManager)
        val widgetId = shadow.createWidget(QuickAddWidgetProvider::class.java, R.layout.widget_quick_add)

        prefs.setThemeSkin(ThemeSkin.ORIGINAL)
        updateQuickAddWidget(context, appWidgetManager, widgetId)
        val appleView = shadow.getViewFor(widgetId) as ViewGroup
        assertEquals(View.GONE, appleView.findViewById<View>(R.id.quick_add_beacon).visibility)
        assertEquals("Aggiungi", appleView.findViewById<TextView>(R.id.quick_add_label).text.toString())

        prefs.setThemeSkin(ThemeSkin.NOTHING_OS)
        updateQuickAddWidget(context, appWidgetManager, widgetId)
        val nothingView = shadow.getViewFor(widgetId) as ViewGroup
        assertEquals(View.VISIBLE, nothingView.findViewById<View>(R.id.quick_add_beacon).visibility)
        assertEquals("AGGIUNGI", nothingView.findViewById<TextView>(R.id.quick_add_label).text.toString())

        val sizePx = (60 * context.resources.displayMetrics.density).toInt()
        val exact = View.MeasureSpec.makeMeasureSpec(sizePx, View.MeasureSpec.EXACTLY)
        nothingView.measure(exact, exact)
        nothingView.layout(0, 0, sizePx, sizePx)
        val label = nothingView.findViewById<TextView>(R.id.quick_add_label)
        val availableWidth = label.width - label.totalPaddingLeft - label.totalPaddingRight
        assertTrue(Layout.getDesiredWidth(label.text, label.paint) <= availableWidth + 1f)
    }

    @Test
    fun onAppWidgetOptionsChanged_scalesCanvasSizesAndUpdatesSafely() {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val shadow = shadowOf(appWidgetManager)
        val pedometerId = shadow.createWidget(PedometerWidgetProvider::class.java, R.layout.widget_pedometer)
        val quickId = shadow.createWidget(QuickAddWidgetProvider::class.java, R.layout.widget_quick_add)

        val wideOptions = Bundle().apply {
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 220)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 180)
        }
        appWidgetManager.updateAppWidgetOptions(pedometerId, wideOptions)
        val sizes = WidgetVisualRenderer.resolveCanvasSizes(context, appWidgetManager, pedometerId)
        assertTrue(sizes.barWidthPx >= 440)
        assertTrue(sizes.ringSizePx >= 240)

        PedometerWidgetProvider().onAppWidgetOptionsChanged(context, appWidgetManager, pedometerId, wideOptions)
        QuickAddWidgetProvider().onAppWidgetOptionsChanged(context, appWidgetManager, quickId, Bundle())
    }

    @Test
    fun captureRenderedWidgets_bothAppleAndNothingOs_forVisualInspection() {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val shadow = shadowOf(appWidgetManager)
        val dailyId = shadow.createWidget(DailyCaloriesWidgetProvider::class.java, R.layout.widget_daily_calories)
        val petId = shadow.createWidget(PetStatusWidgetProvider::class.java, R.layout.widget_pet_status)
        val pedoId = shadow.createWidget(PedometerWidgetProvider::class.java, R.layout.widget_pedometer)
        val quickId = shadow.createWidget(QuickAddWidgetProvider::class.java, R.layout.widget_quick_add)
        runBlocking {
            DailyCaloriesWidgetProvider.awaitIdleForTests()
            PetStatusWidgetProvider.awaitIdleForTests()
        }

        StepCounterStore.setSteps(context, 6840)
        prefs.setStepGoal(10000)

        listOf(ThemeSkin.ORIGINAL to "apple", ThemeSkin.NOTHING_OS to "nothing").forEach { (skin, tag) ->
            prefs.setThemeSkin(skin)
            runBlocking {
                updateWidget(context, appWidgetManager, dailyId)
                updatePetWidget(context, appWidgetManager, petId)
            }
            updatePedometerWidget(context, appWidgetManager, pedoId, 6840)
            updateQuickAddWidget(context, appWidgetManager, quickId)

            captureView(shadow.getViewFor(dailyId), 144, "modern_daily_$tag.png")
            captureView(shadow.getViewFor(petId), 144, "modern_pet_$tag.png")
            captureView(shadow.getViewFor(pedoId), 144, "modern_pedometer_$tag.png")
            captureView(shadow.getViewFor(quickId), 60, "modern_quick_add_$tag.png")
        }
    }

    private fun captureView(view: View, sizeDp: Int, fileName: String) {
        val sizePx = (sizeDp * context.resources.displayMetrics.density).toInt()
        val exact = View.MeasureSpec.makeMeasureSpec(sizePx, View.MeasureSpec.EXACTLY)
        view.measure(exact, exact)
        view.layout(0, 0, sizePx, sizePx)
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        view.draw(android.graphics.Canvas(bitmap))
        val dir = File("build/reports/widget-layout").apply { mkdirs() }
        FileOutputStream(File(dir, fileName)).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
    }

    private fun countNonTransparentPixels(bitmap: Bitmap): Int {
        var count = 0
        for (y in 0 until bitmap.height) {
            for (x in 0 until bitmap.width) {
                if ((bitmap.getPixel(x, y) ushr 24) > 0) count++
            }
        }
        return count
    }

    private fun hasPixelColor(bitmap: Bitmap, targetColor: Int): Boolean {
        for (y in 0 until bitmap.height) {
            for (x in 0 until bitmap.width) {
                if (bitmap.getPixel(x, y) == targetColor) return true
            }
        }
        return false
    }
}
