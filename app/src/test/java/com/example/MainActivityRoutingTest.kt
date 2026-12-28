package com.example

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MainActivityRoutingTest {

    @Test
    fun topLevelRoutes_showBottomBar() {
        assertTrue(shouldShowBottomBar(Routes.Dashboard))
        assertTrue(shouldShowBottomBar(Routes.FoodsDatabase))
        assertTrue(shouldShowBottomBar(Routes.Analytics))
        assertTrue(shouldShowBottomBar(Routes.Stats))
        assertTrue(shouldShowBottomBar(Routes.Settings))
    }

    @Test
    fun secondaryTopLevelRoutes_showBottomBar() {
        assertTrue(shouldShowBottomBar(Routes.Recipes))
        assertTrue(shouldShowBottomBar(Routes.Shopping))
    }

    @Test
    fun hiddenRoutes_hideBottomBar() {
        assertFalse(shouldShowBottomBar(null))
        assertFalse(shouldShowBottomBar(Routes.Onboarding))
        assertFalse(shouldShowBottomBar(Routes.CreateFood))
        assertFalse(shouldShowBottomBar(Routes.CreateRecipe))
        assertFalse(shouldShowBottomBar(Routes.Search))
        assertFalse(shouldShowBottomBar(Routes.FoodDetail))
        assertFalse(shouldShowBottomBar(Routes.FoodsDatabaseDetail))
    }

    @Test
    fun parameterizedRoutesWithQueryAndPathArgs_hideBottomBar() {
        assertFalse(shouldShowBottomBar("create_food?barcode={barcode}&initialName={initialName}"))
        assertFalse(shouldShowBottomBar(Routes.createCreateFoodRoute("8001234567890", "Pollo")))
        assertFalse(shouldShowBottomBar(Routes.createSearchRoute("BREAKFAST")))
        assertFalse(shouldShowBottomBar("search/lunch"))
        assertFalse(shouldShowBottomBar(Routes.createFoodDetailRoute(42, "DINNER")))
        assertFalse(shouldShowBottomBar(Routes.createFoodsDatabaseDetailRoute(99)))
    }
}
