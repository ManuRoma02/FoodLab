package com.example

import android.app.Application
import android.os.Build
import com.example.data.AppDatabase
import com.example.data.OpenFoodFactsApi
import com.example.data.Repository

import com.example.util.CreaDatabaseImporter
import com.example.util.NotificationScheduler
import com.example.util.PreferencesManager
import com.squareup.moshi.Moshi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class FoodLabApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val sharedMoshi: Moshi by lazy(LazyThreadSafetyMode.PUBLICATION) {
        Moshi.Builder().build()
    }

    val sharedOkHttpClient: OkHttpClient by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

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
        OpenFoodFactsApi.create(
            cacheDir = cacheDir,
            sharedClient = sharedOkHttpClient,
            sharedMoshi = sharedMoshi
        )
    }

    val healthConnectManager: com.example.util.HealthConnectManager by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        com.example.util.HealthConnectManager(this)
    }

    override fun onCreate() {
        super.onCreate()
        if (Build.FINGERPRINT.equals("robolectric", ignoreCase = true)) {
            return
        }
        applicationScope.launch {
            try {
                NotificationScheduler.createChannels(this@FoodLabApplication)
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
    }
}
