package com.example.ui.screens

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MealSwipeThresholdTest {

    @Test
    fun accidentalShortLeftSwipe_doesNotDelete() {
        val rowWidth = 1000f
        assertFalse(shouldConfirmMealSwipeDelete(draggedOffsetPx = -100f, rowWidthPx = rowWidth))
        assertFalse(shouldConfirmMealSwipeDelete(draggedOffsetPx = -449f, rowWidthPx = rowWidth))
    }

    @Test
    fun rightSwipeOrInvalidDimensions_neverDelete() {
        assertFalse(shouldConfirmMealSwipeDelete(draggedOffsetPx = 600f, rowWidthPx = 1000f))
        assertFalse(shouldConfirmMealSwipeDelete(draggedOffsetPx = -600f, rowWidthPx = 0f))
        assertFalse(shouldConfirmMealSwipeDelete(draggedOffsetPx = Float.NaN, rowWidthPx = 1000f))
    }

    @Test
    fun decisiveLeftSwipe_confirmsDelete() {
        val rowWidth = 1000f
        assertTrue(shouldConfirmMealSwipeDelete(draggedOffsetPx = -450f, rowWidthPx = rowWidth))
        assertTrue(shouldConfirmMealSwipeDelete(draggedOffsetPx = -620f, rowWidthPx = rowWidth))
    }
}
