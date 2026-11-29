package com.example.util

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeSkin(val displayName: String) {
    ORIGINAL("Originale"),
    RETRO_DARK("Midnight"),
    NEO_BRUTALISM("Neo-Brutalism"),
    BENTO_CRAFT("Bento Craft"),
    NOTHING_OS("Nothing OS");

    companion object {
        fun fromString(name: String?): ThemeSkin {
            return when (name) {
                "ORIGINAL" -> ORIGINAL
                "RETRO_DARK" -> RETRO_DARK
                "NEO_BRUTALISM", "NEOBRUTALISM", "NEO_BRUTAL" -> NEO_BRUTALISM
                "BENTO_CRAFT", "BENTO", "BENTO_ARTISAN", "BENTO_UI" -> BENTO_CRAFT
                "NOTHING_OS", "NOTHING", "NOTHING_DESIGN", "NOTHING_UI", "NDOT" -> NOTHING_OS
                // Fallbacks for deprecated skins to ensure backward compatibility
                "TITANIUM", "MATRIX", "NORD", "GAMEBOY", "CATPPUCCIN", "CYBERPUNK", "WARM_EMBER", "AMBER_CRT" -> ORIGINAL
                else -> values().firstOrNull { it.name == name } ?: ORIGINAL
            }
        }
    }
}

class PreferencesManager private constructor(context: Context) {
    private val prefs = context.getSharedPreferences("foodlab_prefs", Context.MODE_PRIVATE)

    private val _themeSkin = MutableStateFlow(loadThemeSkin())
    val themeSkin: StateFlow<ThemeSkin> = _themeSkin.asStateFlow()

    private val _syncSteps = MutableStateFlow(loadSyncSteps())
    val syncSteps: StateFlow<Boolean> = _syncSteps.asStateFlow()

    private val _soundEnabled = MutableStateFlow(loadSoundEnabled())
    val soundEnabled: StateFlow<Boolean> = _soundEnabled.asStateFlow()

    private val _notificationsEnabled = MutableStateFlow(prefs.getBoolean(KEY_NOTIFICATIONS, false))
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    private val _hasCompletedOnboarding = MutableStateFlow(prefs.getBoolean(KEY_ONBOARDING_COMPLETE, false))
    val hasCompletedOnboarding: StateFlow<Boolean> = _hasCompletedOnboarding.asStateFlow()

    private val _waterGoal = MutableStateFlow(prefs.getInt("water_goal_ml", 2500))
    val waterGoal: StateFlow<Int> = _waterGoal.asStateFlow()

    private val _stepGoal = MutableStateFlow(prefs.getInt("step_goal_steps", 10000))
    val stepGoal: StateFlow<Int> = _stepGoal.asStateFlow()

    fun setWaterGoal(goalMl: Int) {
        if (_waterGoal.value == goalMl) return
        prefs.edit { putInt("water_goal_ml", goalMl) }
        _waterGoal.value = goalMl
    }

    fun setStepGoal(steps: Int) {
        if (_stepGoal.value == steps) return
        prefs.edit { putInt("step_goal_steps", steps) }
        _stepGoal.value = steps
    }

    // Card Visibility Preferences
    private val _showCalorieDeficit = MutableStateFlow(prefs.getBoolean("show_calorie_deficit", true))
    val showCalorieDeficit: StateFlow<Boolean> = _showCalorieDeficit.asStateFlow()

    private val _showCalorieChart = MutableStateFlow(prefs.getBoolean("show_calorie_chart", true))
    val showCalorieChart: StateFlow<Boolean> = _showCalorieChart.asStateFlow()

    private val _showMacroBreakdown = MutableStateFlow(prefs.getBoolean("show_macro_breakdown", true))
    val showMacroBreakdown: StateFlow<Boolean> = _showMacroBreakdown.asStateFlow()

    private val _showProteinChart = MutableStateFlow(prefs.getBoolean("show_protein_chart", true))
    val showProteinChart: StateFlow<Boolean> = _showProteinChart.asStateFlow()

    private val _showCarbsChart = MutableStateFlow(prefs.getBoolean("show_carbs_chart", true))
    val showCarbsChart: StateFlow<Boolean> = _showCarbsChart.asStateFlow()

    private val _showFatChart = MutableStateFlow(prefs.getBoolean("show_fat_chart", true))
    val showFatChart: StateFlow<Boolean> = _showFatChart.asStateFlow()

    private val _showWeightChart = MutableStateFlow(prefs.getBoolean("show_weight_chart", true))
    val showWeightChart: StateFlow<Boolean> = _showWeightChart.asStateFlow()

    private val _showStepsChart = MutableStateFlow(prefs.getBoolean("show_steps_chart", true))
    val showStepsChart: StateFlow<Boolean> = _showStepsChart.asStateFlow()

    private val _showStreakCard = MutableStateFlow(prefs.getBoolean("show_streak_card", true))
    val showStreakCard: StateFlow<Boolean> = _showStreakCard.asStateFlow()

    fun setCardVisibility(key: String, visible: Boolean) {
        val targetFlow = when (key) {
            "show_calorie_deficit" -> _showCalorieDeficit
            "show_calorie_chart" -> _showCalorieChart
            "show_macro_breakdown" -> _showMacroBreakdown
            "show_protein_chart" -> _showProteinChart
            "show_carbs_chart" -> _showCarbsChart
            "show_fat_chart" -> _showFatChart
            "show_weight_chart" -> _showWeightChart
            "show_steps_chart" -> _showStepsChart
            "show_streak_card" -> _showStreakCard
            else -> null
        }
        if (targetFlow != null && targetFlow.value == visible) return
        prefs.edit { putBoolean(key, visible) }
        targetFlow?.value = visible
    }

    private fun loadThemeSkin(): ThemeSkin {
        val name = prefs.getString("theme_skin", ThemeSkin.ORIGINAL.name)
        return ThemeSkin.fromString(name)
    }

    fun setThemeSkin(skin: ThemeSkin) {
        if (_themeSkin.value == skin) return
        prefs.edit { putString("theme_skin", skin.name) }
        _themeSkin.value = skin
    }

    private fun loadSyncSteps(): Boolean {
        return prefs.getBoolean("sync_steps", true)
    }

    fun setSyncSteps(enabled: Boolean) {
        if (_syncSteps.value == enabled) return
        prefs.edit { putBoolean("sync_steps", enabled) }
        _syncSteps.value = enabled
    }

    private fun loadSoundEnabled(): Boolean {
        return prefs.getBoolean("sound_enabled", false)
    }

    fun setSoundEnabled(enabled: Boolean) {
        if (_soundEnabled.value == enabled) return
        prefs.edit { putBoolean("sound_enabled", enabled) }
        _soundEnabled.value = enabled
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        if (_notificationsEnabled.value == enabled) return
        prefs.edit { putBoolean(KEY_NOTIFICATIONS, enabled) }
        _notificationsEnabled.value = enabled
    }

    fun completeOnboarding() {
        if (_hasCompletedOnboarding.value) return
        prefs.edit { putBoolean(KEY_ONBOARDING_COMPLETE, true) }
        _hasCompletedOnboarding.value = true
    }

    fun reset() {
        prefs.edit { clear() }
        _themeSkin.value = ThemeSkin.ORIGINAL
        _syncSteps.value = true
        _soundEnabled.value = false
        _notificationsEnabled.value = false
        _hasCompletedOnboarding.value = false
        _waterGoal.value = 2500
        _stepGoal.value = 10000
        _showCalorieDeficit.value = true
        _showCalorieChart.value = true
        _showMacroBreakdown.value = true
        _showProteinChart.value = true
        _showCarbsChart.value = true
        _showFatChart.value = true
        _showWeightChart.value = true
        _showStepsChart.value = true
        _showStreakCard.value = true
    }

    companion object {
        const val KEY_NOTIFICATIONS = "notifications_enabled"
        private const val KEY_ONBOARDING_COMPLETE = "onboarding_complete"
        @Volatile
        private var INSTANCE: PreferencesManager? = null

        fun getInstance(context: Context): PreferencesManager {
            return INSTANCE ?: synchronized(this) {
                val instance = PreferencesManager(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }
}

val LocalPreferencesManager = androidx.compose.runtime.staticCompositionLocalOf<PreferencesManager> {
    error("No PreferencesManager provided")
}
