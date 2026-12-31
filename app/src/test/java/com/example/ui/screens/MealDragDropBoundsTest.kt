package com.example.ui.screens

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.example.data.MealEntry
import com.example.util.MealTypes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MealDragDropBoundsTest {

    private fun meal(id: Int, date: String, type: String = MealTypes.BREAKFAST): MealEntry =
        MealEntry(
            id = id,
            dateString = date,
            mealType = type,
            foodId = 1,
            foodName = "Avena",
            quantityGrams = 50,
            calories = 190,
            protein = 7f,
            carbs = 33f,
            fat = 3f
        )

    @Test
    fun dragHitTesting_isolatesActiveOwnerFromOffscreenPagerDays() {
        val state = MealDragDropState()
        val yesterday = "2026-09-24"
        val today = "2026-09-25"
        val tomorrow = "2026-09-26"

        // Register BREAKFAST & LUNCH across yesterday, today, and tomorrow.
        // Yesterday & tomorrow share a LUNCH rect at y=100..200 that overlaps today's gap.
        state.registerMealBounds(MealTypes.BREAKFAST, Rect(0f, 0f, 400f, 80f), owner = yesterday)
        state.registerMealBounds(MealTypes.LUNCH, Rect(0f, 100f, 400f, 200f), owner = yesterday)

        state.registerMealBounds(MealTypes.BREAKFAST, Rect(0f, 0f, 400f, 80f), owner = today)
        state.registerMealBounds(MealTypes.LUNCH, Rect(0f, 300f, 400f, 400f), owner = today)

        state.registerMealBounds(MealTypes.BREAKFAST, Rect(0f, 0f, 400f, 80f), owner = tomorrow)
        state.registerMealBounds(MealTypes.LUNCH, Rect(0f, 100f, 400f, 200f), owner = tomorrow)

        state.onDragStart(
            meal = meal(id = 10, date = today, type = MealTypes.BREAKFAST),
            sourceMealType = MealTypes.BREAKFAST,
            itemTopLeftInRoot = Offset(10f, 10f),
            itemWidthPx = 380f,
            itemHeightPx = 60f,
            touchPositionInRoot = Offset(50f, 40f),
            owner = today
        )

        // Position hits yesterday/tomorrow LUNCH, NOT today LUNCH.
        state.onDragTo(Offset(50f, 150f))
        assertNull("Offscreen day LUNCH must not match active today drag", state.hoveredMealType)

        // Position hits today LUNCH.
        state.onDragTo(Offset(50f, 350f))
        assertEquals(MealTypes.LUNCH, state.hoveredMealType)
    }

    @Test
    fun dragHitTesting_withoutExplicitOwner_scopesByMealDateString() {
        val state = MealDragDropState()
        val yesterday = "2026-09-24"
        val today = "2026-09-25"
        val tomorrow = "2026-09-26"

        state.registerMealBounds(MealTypes.LUNCH, Rect(0f, 100f, 400f, 200f), owner = yesterday)
        state.registerMealBounds(MealTypes.LUNCH, Rect(0f, 300f, 400f, 400f), owner = today)
        state.registerMealBounds(MealTypes.LUNCH, Rect(0f, 100f, 400f, 200f), owner = tomorrow)

        // Simulate DashboardComponents.onDragStart call without explicit owner parameter.
        state.onDragStart(
            meal = meal(id = 11, date = today, type = MealTypes.BREAKFAST),
            sourceMealType = MealTypes.BREAKFAST,
            itemTopLeftInRoot = Offset(10f, 10f),
            itemWidthPx = 380f,
            itemHeightPx = 60f,
            touchPositionInRoot = Offset(50f, 40f)
        )

        state.onDragTo(Offset(50f, 150f))
        assertNull("Offscreen LUNCH rect must be ignored when meal belongs to today", state.hoveredMealType)

        state.onDragTo(Offset(50f, 350f))
        assertEquals(MealTypes.LUNCH, state.hoveredMealType)
    }

    @Test
    fun unregisterStaleOwner_preservesActiveOwnerBoundsForHitTesting() {
        val state = MealDragDropState()
        val yesterday = "2026-09-24"
        val today = "2026-09-25"
        val todayLunch = Rect(0f, 300f, 400f, 400f)

        state.registerMealBounds(MealTypes.LUNCH, Rect(0f, 100f, 400f, 200f), owner = yesterday)
        state.registerMealBounds(MealTypes.LUNCH, todayLunch, owner = today)

        // Offscreen page disposes after today registered.
        state.unregisterMealBounds(MealTypes.LUNCH, owner = yesterday)
        assertEquals(todayLunch, state.targetBoundsMap[MealTypes.LUNCH])

        state.onDragStart(
            meal = meal(id = 12, date = today, type = MealTypes.BREAKFAST),
            sourceMealType = MealTypes.BREAKFAST,
            itemTopLeftInRoot = Offset(10f, 10f),
            itemWidthPx = 380f,
            itemHeightPx = 60f,
            touchPositionInRoot = Offset(50f, 40f),
            owner = today
        )
        state.onDragTo(Offset(50f, 350f))
        assertEquals(MealTypes.LUNCH, state.hoveredMealType)
    }

    @Test
    fun explicitOwnerWithoutBounds_doesNotLeakToOtherOwners() {
        val state = MealDragDropState()
        state.registerMealBounds(MealTypes.LUNCH, Rect(0f, 100f, 400f, 200f), owner = "2026-09-24")

        state.onDragStart(
            meal = meal(id = 13, date = "2026-09-25", type = MealTypes.BREAKFAST),
            sourceMealType = MealTypes.BREAKFAST,
            itemTopLeftInRoot = Offset(10f, 10f),
            itemWidthPx = 380f,
            itemHeightPx = 60f,
            touchPositionInRoot = Offset(50f, 40f),
            owner = "2026-09-25"
        )
        state.onDragTo(Offset(50f, 150f))
        assertNull(state.hoveredMealType)
    }
}
