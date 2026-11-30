package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.FoodLabApplication
import com.example.data.DailyTarget
import com.example.data.MealEntry
import com.example.data.WeightLog
import com.example.util.TargetResolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AnalyticsDayData(
    val date: String,
    val intake: Int,
    val target: Int,
    val protein: Float = 0f,
    val carbs: Float = 0f,
    val fat: Float = 0f,
    val dayLabel: String = ""
)

data class AnalyticsConsistencyDay(
    val date: String,
    val dayLabel: String,
    val mealCount: Int
)

data class AnalyticsUiState(
    val todayStr: String = "",
    val horizonDays: Int = 7,
    val dailyIntakes: List<AnalyticsDayData> = emptyList(),
    val hasLoggedDays: Boolean = false,
    val defaultTargetCalories: Int = 2000,
    val defaultTargetProtein: Int = 150,
    val defaultTargetCarbs: Int = 220,
    val defaultTargetFat: Int = 65,
    val avgIntake: Int = 0,
    val avgTarget: Int = 2000,
    val netDifference: Int = 0,
    val avgDifference: Int = 0,
    val avgProtein: Float = 0f,
    val avgCarbs: Float = 0f,
    val avgFat: Float = 0f,
    val todayProtein: Float = 0f,
    val todayCarbs: Float = 0f,
    val todayFat: Float = 0f,
    val sortedWeights: List<WeightLog> = emptyList(),
    val latestWeight: Float = 0f,
    val last7DaysConsistency: List<AnalyticsConsistencyDay> = emptyList(),
    val loggedConsistencyCount: Int = 0
)

private val AnalyticsDayFormatter = ThreadLocal.withInitial {
    SimpleDateFormat("EEE", Locale.ITALIAN)
}

class AnalyticsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as FoodLabApplication).repository

    val weights: StateFlow<List<WeightLog>> = repository.allWeightsDesc
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMeals: StateFlow<List<MealEntry>> = repository.getAllMeals()
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTargets: StateFlow<List<DailyTarget>> = repository.allTargets
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val fixedTarget: StateFlow<DailyTarget?> = repository.getFixedTarget()
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _horizonDays = MutableStateFlow(7)
    val horizonDays: StateFlow<Int> = _horizonDays.asStateFlow()

    private val _todayStr = MutableStateFlow(SessionManager.formatDate(Date()))

    fun setHorizonDays(days: Int) {
        _horizonDays.value = days
    }

    fun refreshToday() {
        val current = SessionManager.formatDate(Date())
        if (_todayStr.value != current) {
            _todayStr.value = current
        }
    }

    val uiState: StateFlow<AnalyticsUiState> = combine(
        allMeals,
        allTargets,
        fixedTarget,
        weights,
        combine(_horizonDays, _todayStr) { h, t -> h to t }
    ) { meals, targets, fixed, weightLogs, (horizon, today) ->
        val defaultCals = fixed?.targetCalories ?: 2000
        val defaultProt = fixed?.targetProtein ?: 150
        val defaultCarbs = fixed?.targetCarbs ?: 220
        val defaultFat = fixed?.targetFat ?: 65

        val mealsByDate = meals.groupBy { it.dateString }
        val sdf = AnalyticsDayFormatter.get()

        val horizonDaysList = ((horizon - 1) downTo 0).map { daysAgo ->
            SessionManager.getPreviousDay(today, daysAgo)
        }

        val dailyIntakes = horizonDaysList.map { date ->
            val mealsForDate = mealsByDate[date].orEmpty()
            var cals = 0
            var prot = 0f
            var carbs = 0f
            var fat = 0f
            for (i in mealsForDate.indices) {
                val m = mealsForDate[i]
                cals += m.calories
                prot += m.protein
                carbs += m.carbs
                fat += m.fat
            }
            val target = TargetResolver.resolveTargetCalories(date, targets, defaultCals)
            val dayLabel = try {
                val dateObj = SessionManager.parseDateString(date)
                (sdf?.format(dateObj) ?: date.takeLast(2)).uppercase()
            } catch (_: Exception) {
                date.takeLast(2)
            }
            AnalyticsDayData(
                date = date,
                intake = cals,
                target = target,
                protein = prot,
                carbs = carbs,
                fat = fat,
                dayLabel = dayLabel
            )
        }

        var loggedCount = 0
        var totalIntake = 0
        var totalTarget = 0
        var totalProt = 0f
        var totalCarbs = 0f
        var totalFat = 0f
        for (i in dailyIntakes.indices) {
            val day = dailyIntakes[i]
            if (mealsByDate.containsKey(day.date)) {
                loggedCount++
                totalIntake += day.intake
                totalTarget += day.target
                totalProt += day.protein
                totalCarbs += day.carbs
                totalFat += day.fat
            }
        }

        val avgIntake = if (loggedCount > 0) totalIntake / loggedCount else 0
        val avgTarget = if (loggedCount > 0) totalTarget / loggedCount else defaultCals
        val netDiff = totalTarget - totalIntake
        val avgDiff = if (loggedCount > 0) netDiff / loggedCount else 0

        val todayMeals = mealsByDate[today].orEmpty()
        var todayProt = 0f
        var todayCarbs = 0f
        var todayFat = 0f
        for (i in todayMeals.indices) {
            val m = todayMeals[i]
            todayProt += m.protein
            todayCarbs += m.carbs
            todayFat += m.fat
        }

        val sortedWeights = weightLogs.sortedWith(compareBy({ it.dateString }, { it.timestamp }))
        val latestWeight = sortedWeights.lastOrNull()?.weightKg ?: 0f

        val last7Days = (6 downTo 0).map { daysAgo ->
            val date = SessionManager.getPreviousDay(today, daysAgo)
            val label = try {
                val d = SessionManager.parseDateString(date)
                (sdf?.format(d) ?: date.takeLast(2)).uppercase().take(2)
            } catch (_: Exception) {
                date.takeLast(2)
            }
            AnalyticsConsistencyDay(
                date = date,
                dayLabel = label,
                mealCount = mealsByDate[date]?.size ?: 0
            )
        }
        val loggedConsistency = last7Days.count { it.mealCount > 0 }

        AnalyticsUiState(
            todayStr = today,
            horizonDays = horizon,
            dailyIntakes = dailyIntakes,
            hasLoggedDays = loggedCount > 0,
            defaultTargetCalories = defaultCals,
            defaultTargetProtein = defaultProt,
            defaultTargetCarbs = defaultCarbs,
            defaultTargetFat = defaultFat,
            avgIntake = avgIntake,
            avgTarget = avgTarget,
            netDifference = netDiff,
            avgDifference = avgDiff,
            avgProtein = if (loggedCount > 0) totalProt / loggedCount else 0f,
            avgCarbs = if (loggedCount > 0) totalCarbs / loggedCount else 0f,
            avgFat = if (loggedCount > 0) totalFat / loggedCount else 0f,
            todayProtein = todayProt,
            todayCarbs = todayCarbs,
            todayFat = todayFat,
            sortedWeights = sortedWeights,
            latestWeight = latestWeight,
            last7DaysConsistency = last7Days,
            loggedConsistencyCount = loggedConsistency
        )
    }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AnalyticsUiState())

    fun insertWeight(weightKg: Float, dateString: String) {
        if (!weightKg.isFinite() || weightKg !in 20f..400f) return
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertWeight(
                WeightLog(
                    dateString = dateString,
                    weightKg = weightKg,
                    timestamp = System.currentTimeMillis()
                )
            )
            com.example.util.WidgetUpdater.updateAllWidgets(getApplication())
        }
    }

    fun deleteWeight(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteWeightById(id)
            com.example.util.WidgetUpdater.updateAllWidgets(getApplication())
        }
    }
}
