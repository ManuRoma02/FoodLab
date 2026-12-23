package com.example.ui

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.ui.screens.UnifiedHeroHeader
import com.example.ui.screens.UnifiedMealsCard
import com.example.ui.theme.CupertinoDarkColorScheme
import com.example.util.LocalSoundManager
import com.example.util.SoundManager
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DashboardHeroCalorieTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context: Context get() = ApplicationProvider.getApplicationContext()
    private val soundManager: SoundManager by lazy { SoundManager(context) }

    @Test
    fun testUnifiedHeroHeader_displaysRemainingCaloriesAndMacroMetrics() {
        var weightClicked = false
        var stepClicked = false

        composeTestRule.setContent {
            CompositionLocalProvider(LocalSoundManager provides soundManager) {
                MaterialTheme(colorScheme = CupertinoDarkColorScheme) {
                    UnifiedHeroHeader(
                        remainingCalories = 1600,
                        targetCalories = 2000,
                        loggedCalories = 650,
                        burnedCalories = 250,
                        proteinConsumed = 50f,
                        proteinTarget = 140f,
                        carbsConsumed = 70f,
                        carbsTarget = 200f,
                        fatConsumed = 20f,
                        fatTarget = 65f,
                        steps = 6200,
                        stepsTarget = 10000,
                        weightText = "73.0 KG",
                        onWeightClick = { weightClicked = true },
                        onStepClick = { stepClicked = true }
                    )
                }
            }
        }

        // Primary Display
        composeTestRule.onNodeWithText("1.600").assertIsDisplayed()
        composeTestRule.onNodeWithText("kcal rimaste").assertIsDisplayed()

        // 3 Macro Metrics
        composeTestRule.onNodeWithText("Proteine").assertIsDisplayed()
        composeTestRule.onNodeWithText("50g").assertIsDisplayed()
        composeTestRule.onNodeWithText("di 140g").assertIsDisplayed()
        composeTestRule.onNodeWithText("Carboidrati").assertIsDisplayed()
        composeTestRule.onNodeWithText("70g").assertIsDisplayed()
        composeTestRule.onNodeWithText("di 200g").assertIsDisplayed()
        composeTestRule.onNodeWithText("Grassi").assertIsDisplayed()
        composeTestRule.onNodeWithText("20g").assertIsDisplayed()
        composeTestRule.onNodeWithText("di 65g").assertIsDisplayed()

        // Steps
        composeTestRule.onNodeWithText("Passi").assertIsDisplayed()
        composeTestRule.onNodeWithText("6.200 / 10.000").assertIsDisplayed()
    }
}
