package com.example.util

import android.content.Context
import androidx.core.content.edit
import com.example.ui.SessionManager
import java.time.LocalDate

object StepCounterStore {
    private const val PREFS_NAME = "pedometer_prefs"
    private const val KEY_GLOBAL_LAST_RAW = "global_last_raw_steps"
    private const val KEY_GLOBAL_LAST_DATE = "global_last_raw_date"

    @Volatile
    var resetGeneration: Int = 0
        private set

    fun today(): String = LocalDate.now().toString()

    fun savedSteps(context: Context, dateString: String = today()): Int {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(totalKey(dateString), 0)
    }

    @Synchronized
    fun updateFromSensor(context: Context, rawSensorSteps: Int, dateString: String = today()): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val baselineKey = baselineKey(dateString)
        val offsetKey = offsetKey(dateString)
        val totalKey = totalKey(dateString)
        val lastRawKey = lastRawKey(dateString)

        val savedTotal = prefs.getInt(totalKey, 0).coerceAtLeast(0)
        val savedBaseline = prefs.getInt(baselineKey, -1)
        val savedOffset = prefs.getInt(offsetKey, 0).coerceAtLeast(0)
        val lastRaw = prefs.getInt(lastRawKey, -1)
        val globalLastRaw = prefs.getInt(KEY_GLOBAL_LAST_RAW, -1)
        val globalLastDate = prefs.getString(KEY_GLOBAL_LAST_DATE, null)
        val yesterday = SessionManager.getPreviousDay(dateString, 1)

        var baseline = savedBaseline
        var offset = savedOffset

        if (baseline == -1) {
            // New day initialization; preserve any pre-sensor steps (e.g. Health Connect or manual +1).
            offset = maxOf(savedOffset, savedTotal)
            if (globalLastDate == yesterday && globalLastRaw in 0..rawSensorSteps) {
                // Smooth transition from yesterday to today with no reboot
                baseline = globalLastRaw
            } else {
                // First initialization, device rebooted, or skipped days: anchor baseline at current sensor reading
                baseline = rawSensorSteps
            }
        } else if (rawSensorSteps < baseline || (lastRaw >= 0 && rawSensorSteps < lastRaw)) {
            // Device rebooted on the current day while app was tracking: retain steps counted before reboot
            offset = maxOf(savedTotal, savedOffset)
            baseline = rawSensorSteps
        }

        val totalSteps = (offset + (rawSensorSteps - baseline).coerceAtLeast(0)).coerceAtLeast(0)

        prefs.edit {
            putInt(baselineKey, baseline)
            putInt(offsetKey, offset)
            putInt(totalKey, totalSteps)
            putInt(lastRawKey, rawSensorSteps)
            putInt(KEY_GLOBAL_LAST_RAW, rawSensorSteps)
            putString(KEY_GLOBAL_LAST_DATE, dateString)
        }

        return totalSteps
    }

    @Synchronized
    fun resetForNewDay(context: Context, dateString: String = today()): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val totalKey = totalKey(dateString)
        val existingTotal = prefs.getInt(totalKey, 0).coerceAtLeast(0)
        val globalLastDate = prefs.getString(KEY_GLOBAL_LAST_DATE, null)
        if (globalLastDate == dateString || existingTotal > 0) {
            return existingTotal
        }
        val baselineKey = baselineKey(dateString)
        val offsetKey = offsetKey(dateString)
        val globalLastRaw = prefs.getInt(KEY_GLOBAL_LAST_RAW, -1)
        val yesterday = SessionManager.getPreviousDay(dateString, 1)

        val baseline = if (globalLastDate == yesterday && globalLastRaw >= 0) {
            globalLastRaw
        } else {
            -1 // Will be set to current rawSensorSteps on next sensor event
        }

        prefs.edit {
            if (baseline >= 0) {
                putInt(baselineKey, baseline)
            } else {
                remove(baselineKey)
            }
            putInt(totalKey, 0)
            putInt(offsetKey, 0)
        }
        resetGeneration++
        return 0
    }

    @Synchronized
    fun resetStepsForDate(context: Context, dateString: String = today()): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val baselineKey = baselineKey(dateString)
        val totalKey = totalKey(dateString)
        val offsetKey = offsetKey(dateString)
        val lastRawKey = lastRawKey(dateString)
        val lastRaw = prefs.getInt(lastRawKey, -1)
        val globalLastRaw = prefs.getInt(KEY_GLOBAL_LAST_RAW, -1)
        val currentRaw = if (lastRaw >= 0) lastRaw else globalLastRaw

        prefs.edit {
            if (currentRaw >= 0) {
                putInt(baselineKey, currentRaw)
            } else {
                remove(baselineKey)
            }
            putInt(totalKey, 0)
            putInt(offsetKey, 0)
        }
        resetGeneration++
        return 0
    }

    @Synchronized
    fun incrementSteps(context: Context, delta: Int = 1, dateString: String = today()): Int {
        if (delta <= 0) return savedSteps(context, dateString)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val totalKey = totalKey(dateString)
        val offsetKey = offsetKey(dateString)
        val currentTotal = prefs.getInt(totalKey, 0).coerceAtLeast(0)
        val currentOffset = prefs.getInt(offsetKey, 0).coerceAtLeast(0)
        val newTotal = currentTotal + delta
        val newOffset = currentOffset + delta
        prefs.edit {
            putInt(totalKey, newTotal)
            putInt(offsetKey, newOffset)
        }
        return newTotal
    }

    @Synchronized
    fun setSteps(context: Context, steps: Int, dateString: String = today()): Int {
        val safeSteps = steps.coerceAtLeast(0)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val baselineKey = baselineKey(dateString)
        val totalKey = totalKey(dateString)
        val offsetKey = offsetKey(dateString)
        val lastRaw = prefs.getInt(lastRawKey(dateString), -1)
        prefs.edit {
            if (lastRaw >= 0) {
                putInt(baselineKey, lastRaw)
            } else {
                remove(baselineKey)
            }
            putInt(totalKey, safeSteps)
            putInt(offsetKey, safeSteps)
        }
        resetGeneration++
        return safeSteps
    }

    @Synchronized
    fun mergeExternalSteps(
        context: Context,
        date: String,
        externalSteps: Long,
        expectedDate: String = today(),
        expectedResetGeneration: Int = resetGeneration
    ): Long {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val totalKey = totalKey(date)
        val currentStored = prefs.getInt(totalKey, 0).coerceAtLeast(0).toLong()
        if (date != expectedDate || expectedResetGeneration != resetGeneration) {
            return currentStored
        }
        val safeExternal = externalSteps.coerceIn(0L, Int.MAX_VALUE.toLong())
        if (safeExternal <= currentStored) {
            return currentStored
        }
        val baselineKey = baselineKey(date)
        val offsetKey = offsetKey(date)
        val lastRaw = prefs.getInt(lastRawKey(date), -1)
        val newSteps = safeExternal.toInt()
        prefs.edit {
            if (lastRaw >= 0) {
                putInt(baselineKey, lastRaw)
            } else {
                remove(baselineKey)
            }
            putInt(totalKey, newSteps)
            putInt(offsetKey, newSteps)
        }
        return safeExternal
    }

    @Synchronized
    fun clear(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit { clear() }
        resetGeneration++
    }

    private fun baselineKey(dateString: String) = "baseline_steps_$dateString"
    private fun offsetKey(dateString: String) = "offset_steps_$dateString"
    private fun totalKey(dateString: String) = "total_steps_$dateString"
    private fun lastRawKey(dateString: String) = "last_raw_steps_$dateString"
}
