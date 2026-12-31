package com.example.util

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PreferencesManagerHardeningTest {

    private lateinit var context: Context
    private lateinit var prefsManager: PreferencesManager

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        val instanceField = PreferencesManager::class.java.getDeclaredField("INSTANCE")
        instanceField.isAccessible = true
        instanceField.set(null, null)
        prefsManager = PreferencesManager.getInstance(context)
        prefsManager.reset(commitSync = true)
    }

    @Test
    fun setCardVisibility_ignoresUnknownKeyWithoutPersisting() {
        val rawPrefs = context.getSharedPreferences("foodlab_prefs", Context.MODE_PRIVATE)
        prefsManager.setCardVisibility("unknown_future_card_key", false)

        assertFalse(rawPrefs.contains("unknown_future_card_key"))
    }

    @Test
    fun reset_commitSyncPersistsImmediately() {
        val rawPrefs = context.getSharedPreferences("foodlab_prefs", Context.MODE_PRIVATE)
        prefsManager.setWaterGoal(3100)
        prefsManager.setStepGoal(14000)
        assertTrue(rawPrefs.contains("water_goal_ml"))
        assertTrue(rawPrefs.contains("step_goal_steps"))

        prefsManager.reset(commitSync = true)

        assertEquals(2500, prefsManager.waterGoal.value)
        assertEquals(10000, prefsManager.stepGoal.value)
        assertFalse(rawPrefs.contains("water_goal_ml"))
        assertFalse(rawPrefs.contains("step_goal_steps"))
    }

    @Test
    fun reset_andSettersRemainConsistentUnderConcurrency() {
        val rawPrefs = context.getSharedPreferences("foodlab_prefs", Context.MODE_PRIVATE)
        val start = CountDownLatch(1)
        val done = CountDownLatch(2)

        val writer = Thread {
            start.await(5, TimeUnit.SECONDS)
            try {
                repeat(200) { i ->
                    prefsManager.setWaterGoal(2000 + i)
                    prefsManager.setStepGoal(8000 + i)
                }
            } finally {
                done.countDown()
            }
        }
        val resetter = Thread {
            start.await(5, TimeUnit.SECONDS)
            try {
                repeat(50) {
                    prefsManager.reset(commitSync = true)
                }
            } finally {
                done.countDown()
            }
        }

        writer.start()
        resetter.start()
        start.countDown()
        assertTrue(done.await(15, TimeUnit.SECONDS))

        assertEquals(rawPrefs.getInt("water_goal_ml", 2500), prefsManager.waterGoal.value)
        assertEquals(rawPrefs.getInt("step_goal_steps", 10000), prefsManager.stepGoal.value)
    }
}
