package com.example.util

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StepCounterMergeTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        StepCounterStore.clear(context)
    }

    @Test
    fun mergeExternalSteps_higherValue_mergesAndSyncsBaseline() {
        val day = "2026-10-10"
        StepCounterStore.updateFromSensor(context, 1000, day)
        assertEquals(300, StepCounterStore.updateFromSensor(context, 1300, day))

        val merged = StepCounterStore.mergeExternalSteps(
            context = context,
            date = day,
            externalSteps = 1500L,
            expectedDate = day
        )
        assertEquals(1500L, merged)
        assertEquals(1500, StepCounterStore.savedSteps(context, day))

        // Next sensor reading adds only delta (1300 -> 1340 = +40)
        assertEquals(1540, StepCounterStore.updateFromSensor(context, 1340, day))
    }

    @Test
    fun mergeExternalSteps_lowerOrEqualValue_isIgnored() {
        val day = "2026-10-11"
        StepCounterStore.setSteps(context, 2000, day)

        assertEquals(
            2000L,
            StepCounterStore.mergeExternalSteps(context, day, 1200L, expectedDate = day)
        )
        assertEquals(
            2000L,
            StepCounterStore.mergeExternalSteps(context, day, 2000L, expectedDate = day)
        )
        assertEquals(
            2000L,
            StepCounterStore.mergeExternalSteps(context, day, -100L, expectedDate = day)
        )
        assertEquals(2000, StepCounterStore.savedSteps(context, day))
    }

    @Test
    fun mergeExternalSteps_dateMismatch_rejectsStaleYesterdayWrite() {
        val yesterday = "2026-10-11"
        val today = "2026-10-12"
        StepCounterStore.setSteps(context, 100, today)

        val result = StepCounterStore.mergeExternalSteps(
            context = context,
            date = yesterday,
            externalSteps = 8000L,
            expectedDate = today
        )
        assertEquals(0L, result)
        assertEquals(0, StepCounterStore.savedSteps(context, yesterday))
        assertEquals(100, StepCounterStore.savedSteps(context, today))
    }

    @Test
    fun mergeExternalSteps_resetGenerationMismatch_rejectsStaleSyncAfterReset() {
        val day = "2026-10-13"
        StepCounterStore.setSteps(context, 1200, day)
        val startGen = StepCounterStore.resetGeneration

        // User resets today's steps while an external Health Connect sync is in flight.
        StepCounterStore.resetStepsForDate(context, day)
        assertTrue(StepCounterStore.resetGeneration > startGen)

        val result = StepCounterStore.mergeExternalSteps(
            context = context,
            date = day,
            externalSteps = 5000L,
            expectedDate = day,
            expectedResetGeneration = startGen
        )
        assertEquals(0L, result)
        assertEquals(0, StepCounterStore.savedSteps(context, day))
    }

    @Test
    fun resetGeneration_isStrictlyMonotonicAcrossResetsSetStepsAndClear() {
        val g0 = StepCounterStore.resetGeneration
        StepCounterStore.resetForNewDay(context, "2026-10-14")
        val g1 = StepCounterStore.resetGeneration
        assertTrue(g1 > g0)

        StepCounterStore.setSteps(context, 500, "2026-10-14")
        val g2 = StepCounterStore.resetGeneration
        assertTrue(g2 > g1)

        StepCounterStore.resetStepsForDate(context, "2026-10-14")
        val g3 = StepCounterStore.resetGeneration
        assertTrue(g3 > g2)

        StepCounterStore.clear(context)
        val g4 = StepCounterStore.resetGeneration
        assertTrue(g4 > g3)
    }
}
