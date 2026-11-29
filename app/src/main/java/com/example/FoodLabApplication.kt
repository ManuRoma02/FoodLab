package com.example

import android.app.Application
import com.example.data.AppDatabase
import com.example.data.OpenFoodFactsApi
import com.example.data.Repository

import com.example.util.CreaDatabaseImporter
import com.example.util.NotificationScheduler
import com.example.util.PreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class FoodLabApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: AppDatabase by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        AppDatabase.getDatabase(this)
    }

    val repository: Repository by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        Repository(
            database.foodDao(),
            database.mealEntryDao(),
            database.dailyTargetDao(),
            database.weightLogDao(),
            database.mealTemplateDao(),
            database.foodPortionDao(),
            database.shoppingItemDao(),
            openFoodFactsApi,
            database
        )
    }

    val openFoodFactsApi: OpenFoodFactsApi by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        OpenFoodFactsApi.create(cacheDir)
    }

    val healthConnectManager: com.example.util.HealthConnectManager by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        com.example.util.HealthConnectManager(this)
    }

    override fun onCreate() {
        super.onCreate()
        try {
            NotificationScheduler.createChannels(this)
            applicationScope.launch {
                try {
                    val notificationsEnabled = PreferencesManager.getInstance(this@FoodLabApplication).notificationsEnabled.value
                    NotificationScheduler.scheduleReminders(this@FoodLabApplication, notificationsEnabled)
                    com.example.util.WidgetUpdater.updateAllWidgets(this@FoodLabApplication)
                } catch (e: Exception) {
                    android.util.Log.e("FoodLabApp", "Error during background startup scheduling", e)
                }
                try {
                    CreaDatabaseImporter.importIfNeeded(this@FoodLabApplication, repository)
                    repository.ensureDefaultFoodsSeeded()
                } catch (e: Exception) {
                    android.util.Log.e("FoodLabApp", "Error during background seeding", e)
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("FoodLabApp", "Error during application onCreate initialization", e)
        }
    }
}
