package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.room.withTransaction
import com.example.FoodLabApplication
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.util.NutritionCalculator
import com.example.util.StreakCalculator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val database = (application as FoodLabApplication).database
    private val repository = (application as FoodLabApplication).repository

    private fun launchSafeIo(block: suspend () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Keep viewModelScope alive on transient SQLite/IO failures.
            }
        }
    }

    init {
        launchSafeIo {
            database.withTransaction {
                if (database.dailyTargetDao().getFixedTargetOnce() == null) {
                    database.dailyTargetDao().insertTarget(DailyTarget(dateString = "FIXED"))
                }
            }
        }
    }

    private val _currentDate = MutableStateFlow(SessionManager.formatDate(java.util.Date()))
    val currentDate: StateFlow<String> = _currentDate.asStateFlow()

    fun setDate(date: String) {
        _currentDate.value = date
    }

    val allTargets: StateFlow<List<DailyTarget>> = repository.allTargets
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyTarget: StateFlow<DailyTarget> = currentDate
        .flatMapLatest { date -> repository.resolveTargetForDate(date) }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DailyTarget("FIXED"))

    fun resolveTargetForDateSync(date: String, targets: List<DailyTarget>): DailyTarget {
        return com.example.util.TargetResolver.resolveTarget(date, targets)
    }

    val latestWeight: StateFlow<WeightLog?> = repository.allWeights
        .map { weights -> weights.maxByOrNull { it.timestamp } }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun updateWeight(weightKg: Float, dateString: String = SessionManager.formatDate(java.util.Date())) {
        if (!weightKg.isFinite() || weightKg !in 20f..400f) return
        launchSafeIo {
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

    val dailyMeals: StateFlow<List<MealEntry>> = currentDate
        .flatMapLatest { date -> repository.getMealsForDate(date) }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMealsHistory: StateFlow<List<MealEntry>> = repository.getAllMeals()
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mealsByDate: StateFlow<Map<String, List<MealEntry>>> = allMealsHistory
        .map { meals -> meals.groupBy { it.dateString } }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val favoriteFoods: StateFlow<List<FoodItem>> = repository.allFoods
        .map { foods -> foods.filter { it.isFavorite } }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setFoodFavorite(foodId: Int, isFavorite: Boolean) {
        if (foodId <= 0) return
        launchSafeIo {
            repository.setFavorite(foodId, isFavorite)
        }
    }

    private val _todayRefreshTrigger = MutableStateFlow(0L)

    fun refreshToday() {
        _todayRefreshTrigger.update { it + 1L }
    }

    val todayKey = _todayRefreshTrigger.flatMapLatest {
        flow {
            while (true) {
                emit(SessionManager.formatDate(java.util.Date()))
                delay(60_000)
            }
        }
    }.distinctUntilChanged()

    val todayDate: StateFlow<String> = todayKey
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SessionManager.formatDate(java.util.Date()))

    val streakCount: StateFlow<Int> = combine(
        allMealsHistory,
        allTargets,
        repository.allWeights,
        todayDate
    ) { meals, targets, weights, today ->
        val context = getApplication<Application>().applicationContext
        val steps = com.example.util.StepCounterStore.savedSteps(context, today)
        val weight = weights.maxByOrNull { it.timestamp }?.weightKg
        val burned = NutritionCalculator.calculateCaloriesBurned(steps, weight)
        val distinctDates = meals.asSequence().map { it.dateString }.filter { it < today }.distinct()
        val historicalBurned = distinctDates.associateWith { date ->
            val pastSteps = com.example.util.StepCounterStore.savedSteps(context, date)
            NutritionCalculator.calculateCaloriesBurned(pastSteps, weight)
        }
        StreakCalculator.calculate(
            meals = meals,
            targets = targets,
            today = today,
            todayBurnedCalories = burned,
            historicalBurnedCalories = historicalBurned
        )
    }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun deleteMealEntry(id: Int) {
        launchSafeIo {
            repository.deleteMeal(id)
            com.example.util.WidgetUpdater.updateAllWidgets(getApplication())
        }
    }

    fun deleteMealsForDate(date: String) {
        launchSafeIo {
            repository.deleteMealsForDate(date)
            com.example.util.WidgetUpdater.updateAllWidgets(getApplication())
        }
    }

    private var lastQuickLogTime = 0L
    private var lastQuickLogFoodId = -1

    fun quickLogFood(food: FoodItem, mealType: String = com.example.util.MealTypes.SNACK) {
        val now = System.currentTimeMillis()
        if (food.id == lastQuickLogFoodId && now - lastQuickLogTime < 400L) {
            return
        }
        lastQuickLogTime = now
        lastQuickLogFoodId = food.id
        val targetDate = currentDate.value
        launchSafeIo {
            val servingGrams = if (food.defaultServingSize > 0) food.defaultServingSize else 100
            val nutrition = NutritionCalculator.fromPer100g(
                quantityGrams = servingGrams,
                caloriesPer100g = food.caloriesPer100g,
                proteinPer100g = food.proteinPer100g,
                carbsPer100g = food.carbsPer100g,
                fatPer100g = food.fatPer100g
            )
            val canonicalMealType = com.example.util.MealTypes.canonicalize(mealType)
            val newMeal = MealEntry(
                dateString = targetDate,
                mealType = canonicalMealType,
                foodId = food.id,
                foodName = food.name,
                quantityGrams = servingGrams,
                calories = nutrition.calories,
                protein = nutrition.protein,
                carbs = nutrition.carbs,
                fat = nutrition.fat,
                caloriesPer100g = food.caloriesPer100g,
                proteinPer100g = food.proteinPer100g,
                carbsPer100g = food.carbsPer100g,
                fatPer100g = food.fatPer100g
            )
            repository.insertMeal(newMeal)
            repository.incrementUseCount(food.id)
            com.example.util.WidgetUpdater.updateAllWidgets(getApplication())
        }
    }

    fun updateMealQuantity(meal: MealEntry, newQuantityGrams: Int) {
        launchSafeIo {
            repository.updateMealQuantity(meal, newQuantityGrams)
            com.example.util.WidgetUpdater.updateAllWidgets(getApplication())
        }
    }

    fun updateMealEntry(meal: MealEntry) {
        launchSafeIo {
            repository.insertMeal(meal)
            com.example.util.WidgetUpdater.updateAllWidgets(getApplication())
        }
    }

    fun moveMealToType(meal: MealEntry, targetMealType: String) {
        val canonicalTarget = com.example.util.MealTypes.canonicalize(targetMealType)
        if (meal.mealType == canonicalTarget) return
        val updated = meal.copy(mealType = canonicalTarget)
        launchSafeIo {
            repository.insertMeal(updated)
            com.example.util.WidgetUpdater.updateAllWidgets(getApplication())
        }
    }
}
