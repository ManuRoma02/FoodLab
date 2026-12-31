package com.example.util

import android.content.Context
import android.util.Log
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.aggregate.AggregateMetric
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ActiveCaloriesBurnedRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.TotalCaloriesBurnedRecord
import androidx.health.connect.client.records.WeightRecord
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.health.connect.client.units.Energy
import androidx.health.connect.client.units.Mass
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Health Connect Availability Status on current device.
 */
enum class HealthConnectAvailability {
    AVAILABLE,
    UPDATE_REQUIRED,
    NOT_SUPPORTED
}

/**
 * Aggregated daily health metrics synced from Health Connect.
 */
data class HealthConnectDailyData(
    val steps: Long = 0,
    val caloriesBurned: Double = 0.0,
    val latestWeightKg: Double? = null,
    val lastSyncTime: Instant? = null
)

/**
 * Central Manager for Google Health Connect integration in FoodLab.
 * Handles availability checking, permission querying, daily steps & calorie read,
 * and weight sync.
 */
class HealthConnectManager(private val context: Context) {

    private val tag = "HealthConnectManager"

    val permissions: Set<String> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        setOf(
            HealthPermission.getReadPermission(StepsRecord::class),
            HealthPermission.getReadPermission(TotalCaloriesBurnedRecord::class),
            HealthPermission.getReadPermission(ActiveCaloriesBurnedRecord::class),
            HealthPermission.getReadPermission(WeightRecord::class),
            HealthPermission.getWritePermission(WeightRecord::class)
        )
    }

    @Volatile
    private var cachedClient: HealthConnectClient? = null

    private fun getOrCreateClient(): HealthConnectClient? {
        cachedClient?.let { return it }
        if (checkAvailability() != HealthConnectAvailability.AVAILABLE) {
            return null
        }
        return synchronized(this) {
            cachedClient ?: if (checkAvailability() == HealthConnectAvailability.AVAILABLE) {
                HealthConnectClient.getOrCreate(context).also { cachedClient = it }
            } else {
                null
            }
        }
    }

    private val _isAuthorized = MutableStateFlow(false)
    val isAuthorized: StateFlow<Boolean> = _isAuthorized.asStateFlow()

    private val _dailyData = MutableStateFlow(HealthConnectDailyData())
    val dailyData: StateFlow<HealthConnectDailyData> = _dailyData.asStateFlow()

    /**
     * Checks whether Health Connect is available on this Android device.
     */
    fun checkAvailability(): HealthConnectAvailability {
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.O) {
            return HealthConnectAvailability.NOT_SUPPORTED
        }
        return when (HealthConnectClient.getSdkStatus(context)) {
            HealthConnectClient.SDK_AVAILABLE -> HealthConnectAvailability.AVAILABLE
            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> HealthConnectAvailability.UPDATE_REQUIRED
            else -> HealthConnectAvailability.NOT_SUPPORTED
        }
    }

    /**
     * Returns true if any required health data permissions have been granted.
     */
    suspend fun checkPermissionsGranted(): Boolean = withContext(Dispatchers.IO) {
        val client = getOrCreateClient() ?: return@withContext false
        try {
            val granted = client.permissionController.getGrantedPermissions()
            val hasPermission = granted.any { permissions.contains(it) }
            _isAuthorized.value = hasPermission
            hasPermission
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(tag, "Error checking Health Connect permissions", e)
            _isAuthorized.value = false
            false
        }
    }

    /**
     * Opens Health Connect system settings or permission manager for this app.
     */
    fun openSettings(context: Context) {
        val intent = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            android.content.Intent("android.health.connect.action.MANAGE_HEALTH_PERMISSIONS").apply {
                putExtra(android.content.Intent.EXTRA_PACKAGE_NAME, context.packageName)
            }
        } else {
            android.content.Intent(HealthConnectClient.ACTION_HEALTH_CONNECT_SETTINGS)
        }
        try {
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (e: Exception) {
            try {
                val fallback = android.content.Intent(
                    android.content.Intent.ACTION_VIEW,
                    android.net.Uri.parse("market://details?id=com.google.android.apps.healthdata")
                ).apply {
                    addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
            } catch (_: Exception) {
                val appContext = context.applicationContext ?: context
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    android.widget.Toast.makeText(appContext, "Impossibile aprire Health Connect", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    internal fun dayBounds(
        targetDate: LocalDate,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Pair<Instant, Instant> {
        val startOfDay = targetDate.atStartOfDay(zoneId).toInstant()
        val endOfDay = targetDate.plusDays(1).atStartOfDay(zoneId).toInstant()
        return startOfDay to endOfDay
    }

    /**
     * Syncs health data for a given date (defaulting to today).
     */
    suspend fun syncDailyData(targetDate: LocalDate = LocalDate.now()): Result<HealthConnectDailyData> = withContext(Dispatchers.IO) {
        val client = getOrCreateClient()
            ?: return@withContext Result.failure(IllegalStateException("Health Connect is not available on this device"))

        val (startOfDay, endOfDay) = dayBounds(targetDate)

        try {
            val granted = try {
                client.permissionController.getGrantedPermissions()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(tag, "Failed to query Health Connect permissions", e)
                return@withContext Result.failure(e)
            }
            _isAuthorized.value = granted.any { permissions.contains(it) }
            if (granted.isEmpty()) {
                val emptyData = HealthConnectDailyData(lastSyncTime = Instant.now())
                _dailyData.value = emptyData
                return@withContext Result.success(emptyData)
            }

            val hasSteps = granted.contains(HealthPermission.getReadPermission(StepsRecord::class))
            val hasTotalCalories = granted.contains(HealthPermission.getReadPermission(TotalCaloriesBurnedRecord::class))
            val hasActiveCalories = granted.contains(HealthPermission.getReadPermission(ActiveCaloriesBurnedRecord::class))
            val hasWeight = granted.contains(HealthPermission.getReadPermission(WeightRecord::class))
            val hasCalories = hasTotalCalories || hasActiveCalories

            if (!hasSteps && !hasCalories && !hasWeight) {
                // Only write-only permissions are granted; preserve any existing read state.
                val preserved = _dailyData.value.copy(lastSyncTime = Instant.now())
                _dailyData.value = preserved
                return@withContext Result.success(preserved)
            }

            val (stepsResult, caloriesResult, weightResult) = coroutineScope {
                val stepsDeferred = async {
                    if (hasSteps) readStepsResult(client, startOfDay, endOfDay) else null
                }
                val caloriesDeferred = async {
                    if (hasCalories) {
                        readCaloriesBurnedResult(
                            client = client,
                            startTime = startOfDay,
                            endTime = endOfDay,
                            includeTotal = hasTotalCalories,
                            includeActive = hasActiveCalories
                        )
                    } else null
                }
                val weightDeferred = async {
                    if (hasWeight) readLatestWeightResult(client) else null
                }
                Triple(stepsDeferred.await(), caloriesDeferred.await(), weightDeferred.await())
            }

            val attemptedReads = listOfNotNull(stepsResult, caloriesResult, weightResult)
            val failures = attemptedReads.mapNotNull { it.exceptionOrNull() }
            if (failures.size == attemptedReads.size) {
                return@withContext Result.failure(failures.first())
            }

            val previous = _dailyData.value
            val updatedData = HealthConnectDailyData(
                steps = if (stepsResult != null && stepsResult.isSuccess) stepsResult.getOrThrow() else previous.steps,
                caloriesBurned = if (caloriesResult != null && caloriesResult.isSuccess) caloriesResult.getOrThrow() else previous.caloriesBurned,
                latestWeightKg = if (weightResult != null && weightResult.isSuccess) weightResult.getOrThrow() else previous.latestWeightKg,
                lastSyncTime = Instant.now()
            )
            _dailyData.value = updatedData
            Result.success(updatedData)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(tag, "Failed to sync Health Connect daily data", e)
            Result.failure(e)
        }
    }

    /**
     * Aggregates total steps for the specified time window.
     */
    private suspend fun readStepsResult(
        client: HealthConnectClient,
        startTime: Instant,
        endTime: Instant
    ): Result<Long> {
        return try {
            val response = client.aggregate(
                AggregateRequest(
                    metrics = setOf(StepsRecord.COUNT_TOTAL),
                    timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
                )
            )
            Result.success(response[StepsRecord.COUNT_TOTAL] ?: 0L)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(tag, "Error reading steps from Health Connect", e)
            Result.failure(e)
        }
    }

    internal fun caloriesAggregateMetrics(
        includeTotal: Boolean,
        includeActive: Boolean
    ): Set<AggregateMetric<Energy>> = buildSet {
        if (includeTotal) add(TotalCaloriesBurnedRecord.ENERGY_TOTAL)
        if (includeActive) add(ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL)
    }

    /**
     * Aggregates total calories burned (active + basal or total) for the specified time window,
     * requesting only metrics for which permissions were granted.
     */
    internal suspend fun readCaloriesBurned(
        client: HealthConnectClient,
        startTime: Instant,
        endTime: Instant,
        includeTotal: Boolean = true,
        includeActive: Boolean = true
    ): Double = readCaloriesBurnedResult(
        client = client,
        startTime = startTime,
        endTime = endTime,
        includeTotal = includeTotal,
        includeActive = includeActive
    ).getOrDefault(0.0)

    private suspend fun readCaloriesBurnedResult(
        client: HealthConnectClient,
        startTime: Instant,
        endTime: Instant,
        includeTotal: Boolean = true,
        includeActive: Boolean = true
    ): Result<Double> {
        val metrics = caloriesAggregateMetrics(includeTotal = includeTotal, includeActive = includeActive)
        if (metrics.isEmpty()) return Result.success(0.0)

        return try {
            val response = client.aggregate(
                AggregateRequest(
                    metrics = metrics,
                    timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
                )
            )
            val total = if (includeTotal) response[TotalCaloriesBurnedRecord.ENERGY_TOTAL]?.inKilocalories else null
            val active = if (includeActive) response[ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL]?.inKilocalories else null

            Result.success(total ?: active ?: 0.0)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(tag, "Error reading calories burned from Health Connect", e)
            Result.failure(e)
        }
    }

    /**
     * Reads the most recent weight recorded in Health Connect.
     */
    private suspend fun readLatestWeightResult(client: HealthConnectClient): Result<Double?> {
        return try {
            val response = client.readRecords(
                ReadRecordsRequest(
                    recordType = WeightRecord::class,
                    timeRangeFilter = TimeRangeFilter.after(Instant.now().minus(30, ChronoUnit.DAYS)),
                    ascendingOrder = false,
                    pageSize = 1
                )
            )
            Result.success(response.records.firstOrNull()?.weight?.inKilograms)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(tag, "Error reading weight from Health Connect", e)
            Result.failure(e)
        }
    }

    /**
     * Writes a new weight log to Health Connect.
     */
    suspend fun writeWeight(
        weightKg: Double,
        time: Instant = Instant.now()
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val client = getOrCreateClient()
            ?: return@withContext Result.failure(IllegalStateException("Health Connect is not available on this device"))

        try {
            val record = WeightRecord(
                weight = Mass.kilograms(weightKg),
                time = time,
                zoneOffset = ZoneId.systemDefault().rules.getOffset(time),
                metadata = Metadata(recordingMethod = Metadata.RECORDING_METHOD_MANUAL_ENTRY)
            )
            client.insertRecords(listOf(record))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(tag, "Failed to write weight to Health Connect", e)
            Result.failure(e)
        }
    }
}
