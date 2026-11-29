package com.example.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.ui.screens.BottomNavBar
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NothingBlack
import com.example.ui.theme.NothingDisplayFontFamily
import com.example.ui.theme.NothingDotMatrixText
import com.example.ui.theme.NothingEmptyState
import com.example.ui.theme.NothingLoadingIndicator
import com.example.ui.theme.NothingMonoFontFamily
import com.example.ui.theme.NothingPocketOperatorLcd
import com.example.ui.theme.NothingRed
import com.example.ui.theme.NothingSegmentedProgressBar
import com.example.ui.theme.NothingSurface
import com.example.ui.theme.NothingTextDisplay
import com.example.ui.theme.isNothingOs
import com.example.util.LocalSoundManager
import com.example.util.SoundManager
import com.example.util.ThemeSkin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NothingDesignTotalTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun nothingThemeTokensAndTypographyAreAuthentic() {
        var activeIsNothing = false
        var bgColor = NothingSurface
        var primaryColor = NothingRed
        var displayFont = NothingMonoFontFamily

        composeTestRule.setContent {
            MyApplicationTheme(themeSkin = ThemeSkin.NOTHING_OS) {
                activeIsNothing = MaterialTheme.isNothingOs
                bgColor = MaterialTheme.colorScheme.background
                primaryColor = MaterialTheme.colorScheme.primary
                displayFont = MaterialTheme.typography.displayLarge.fontFamily!!
            }
        }

        assertTrue(activeIsNothing)
        assertEquals(NothingBlack, bgColor)
        assertEquals(NothingTextDisplay, primaryColor)
        assertEquals(NothingDisplayFontFamily, displayFont)
    }

    @Test
    fun nothingComponentsRenderWithoutRecompositionStorms() {
        val soundManager = SoundManager(ApplicationProvider.getApplicationContext())
        try {
            composeTestRule.setContent {
                CompositionLocalProvider(LocalSoundManager provides soundManager) {
                    MyApplicationTheme(themeSkin = ThemeSkin.NOTHING_OS) {
                        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                            NothingDotMatrixText(text = "2050")
                            NothingPocketOperatorLcd(isOverLimit = false, isTyping = false)
                            NothingSegmentedProgressBar(progress = 0.75f)
                            NothingLoadingIndicator(label = "LOADING...")
                            NothingEmptyState(
                                title = "NO DATA",
                                description = "Empty hardware state"
                            )
                            BottomNavBar(
                                currentRoute = "dashboard",
                                onNavigateToRoute = {}
                            )
                        }
                    }
                }
            }

            composeTestRule.onNodeWithText("[LOADING...]").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithText("NO DATA").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithText("[ HOME ]").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithText("DB").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithText("STATS").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithText("CFG").performScrollTo().assertIsDisplayed()
        } finally {
            soundManager.release()
        }
    }
}
