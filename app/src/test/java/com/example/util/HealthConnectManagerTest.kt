package com.example.util

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ActiveCaloriesBurnedRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.TotalCaloriesBurnedRecord
import androidx.health.connect.client.records.WeightRecord
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.lang.reflect.Proxy
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HealthConnectManagerTest {

    private lateinit var context: Context
    private lateinit var manager: HealthConnectManager

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        manager = HealthConnectManager(context)
    }

    @Test
    fun permissions_containsAllRequiredReadAndWritePermissions() {
        val permissions = manager.permissions

        assertEquals(5, permissions.size)
        assertTrue(permissions.contains(HealthPermission.getReadPermission(StepsRecord::class)))
        assertTrue(permissions.contains(HealthPermission.getReadPermission(TotalCaloriesBurnedRecord::class)))
        assertTrue(permissions.contains(HealthPermission.getReadPermission(ActiveCaloriesBurnedRecord::class)))
        assertTrue(permissions.contains(HealthPermission.getReadPermission(WeightRecord::class)))
        assertTrue(permissions.contains(HealthPermission.getWritePermission(WeightRecord::class)))
    }

    @Test
    fun dailyData_defaultStateIsEmpty() {
        val initialData = manager.dailyData.value

        assertEquals(0L, initialData.steps)
        assertEquals(0.0, initialData.caloriesBurned, 0.001)
        assertEquals(null, initialData.latestWeightKg)
        assertEquals(null, initialData.lastSyncTime)
    }

    @Test
    fun dailyData_copyUpdatesValuesCorrectly() {
        val now = Instant.now()
        val updated = HealthConnectDailyData(
            steps = 8450L,
            caloriesBurned = 420.5,
            latestWeightKg = 73.2,
            lastSyncTime = now
        )

        assertEquals(8450L, updated.steps)
        assertEquals(420.5, updated.caloriesBurned, 0.001)
        assertEquals(73.2, updated.latestWeightKg!!, 0.001)
        assertEquals(now, updated.lastSyncTime)
    }

    @Test
    fun checkAvailability_returnsValidEnumWithoutCrashing() {
        val availability = manager.checkAvailability()
        assertNotNull(availability)
        assertTrue(
            availability == HealthConnectAvailability.AVAILABLE ||
            availability == HealthConnectAvailability.UPDATE_REQUIRED ||
            availability == HealthConnectAvailability.NOT_SUPPORTED
        )
    }

    @Test
    fun caloriesAggregateMetrics_includesOnlyPermittedMetrics() {
        assertEquals(
            setOf(TotalCaloriesBurnedRecord.ENERGY_TOTAL),
            manager.caloriesAggregateMetrics(includeTotal = true, includeActive = false)
        )
        assertEquals(
            setOf(ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL),
            manager.caloriesAggregateMetrics(includeTotal = false, includeActive = true)
        )
        assertEquals(
            setOf(TotalCaloriesBurnedRecord.ENERGY_TOTAL, ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL),
            manager.caloriesAggregateMetrics(includeTotal = true, includeActive = true)
        )
        assertTrue(
            manager.caloriesAggregateMetrics(includeTotal = false, includeActive = false).isEmpty()
        )
    }

    @Test
    fun dayBounds_europeRomeDstTransitions_respectLocalMidnight() {
        val rome = ZoneId.of("Europe/Rome")

        val (springStart, springEnd) = manager.dayBounds(LocalDate.of(2026, 3, 29), rome)
        assertEquals(Duration.ofHours(23), Duration.between(springStart, springEnd))

        val (fallStart, fallEnd) = manager.dayBounds(LocalDate.of(2026, 10, 25), rome)
        assertEquals(Duration.ofHours(25), Duration.between(fallStart, fallEnd))

        val (normalStart, normalEnd) = manager.dayBounds(LocalDate.of(2026, 6, 15), rome)
        assertEquals(Duration.ofHours(24), Duration.between(normalStart, normalEnd))
    }

    @Test
    fun readCaloriesBurned_rethrowsCancellationException() = runTest {
        val cancellingClient = Proxy.newProxyInstance(
            HealthConnectClient::class.java.classLoader,
            arrayOf(HealthConnectClient::class.java)
        ) { _, method, _ ->
            if (method.name == "aggregate") {
                throw CancellationException("Cancelled during aggregate")
            }
            throw UnsupportedOperationException("Unexpected call: ${method.name}")
        } as HealthConnectClient

        try {
            manager.readCaloriesBurned(
                client = cancellingClient,
                startTime = Instant.parse("2026-06-15T00:00:00Z"),
                endTime = Instant.parse("2026-06-16T00:00:00Z")
            )
            fail("Expected CancellationException to be rethrown")
        } catch (e: CancellationException) {
            assertEquals("Cancelled during aggregate", e.message)
        }
    }
}
