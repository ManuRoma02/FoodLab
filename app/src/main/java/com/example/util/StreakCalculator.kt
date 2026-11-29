package com.example.util

import com.example.data.DailyTarget
import com.example.data.MealEntry
import com.example.ui.SessionManager
import java.util.Calendar

object StreakCalculator {
    private const val MAX_REASONABLE_STREAK_DAYS = 3650

    /**
     * Reversible hot-path switch (analogous to FAST_ANYTHING_DISABLE).
     * When true, avoids SimpleDateFormat + Calendar allocations per day and
     * O(T) target scans by using integer civil-calendar arithmetic and O(1) lookup tables.
     */
    @Volatile
    var fastPathEnabled: Boolean = true

    fun calculate(
        meals: List<MealEntry>,
        targets: List<DailyTarget> = emptyList(),
        today: String,
        todayBurnedCalories: Int = 0,
        historicalBurnedCalories: Map<String, Int> = emptyMap()
    ): Int {
        if (meals.isEmpty()) return 0
        if (!fastPathEnabled) {
            return calculateLegacy(meals, targets, today, todayBurnedCalories, historicalBurnedCalories)
        }
        return calculateFast(meals, targets, today, todayBurnedCalories, historicalBurnedCalories)
    }

    private fun calculateFast(
        meals: List<MealEntry>,
        targets: List<DailyTarget>,
        today: String,
        todayBurnedCalories: Int,
        historicalBurnedCalories: Map<String, Int>
    ): Int {
        val todayEpoch = parseEpochDayFast(today)
            ?: return calculateLegacy(meals, targets, today, todayBurnedCalories, historicalBurnedCalories)

        val mealsByDate = HashMap<String, Int>(64)
        for (i in meals.indices) {
            val meal = meals[i]
            val d = meal.dateString
            if (d <= today) {
                mealsByDate[d] = (mealsByDate[d] ?: 0) + meal.calories
            }
        }
        if (mealsByDate.isEmpty()) return 0

        // Pre-index targets for O(1) resolution inside the streak loop
        var fixedTarget = DailyTarget.DEFAULT_TARGET_CALORIES
        var hasFixed = false
        val weekdayTargets = IntArray(8) { -1 }
        var specificTargets: HashMap<String, Int>? = null
        for (i in targets.indices) {
            val t = targets[i]
            val effectiveCals = if (t.targetCalories > 0) t.targetCalories else DailyTarget.DEFAULT_TARGET_CALORIES
            when (val key = t.dateString) {
                "FIXED" -> if (!hasFixed) {
                    fixedTarget = effectiveCals
                    hasFixed = true
                }
                "SUNDAY" -> if (weekdayTargets[Calendar.SUNDAY] == -1) weekdayTargets[Calendar.SUNDAY] = effectiveCals
                "MONDAY" -> if (weekdayTargets[Calendar.MONDAY] == -1) weekdayTargets[Calendar.MONDAY] = effectiveCals
                "TUESDAY" -> if (weekdayTargets[Calendar.TUESDAY] == -1) weekdayTargets[Calendar.TUESDAY] = effectiveCals
                "WEDNESDAY" -> if (weekdayTargets[Calendar.WEDNESDAY] == -1) weekdayTargets[Calendar.WEDNESDAY] = effectiveCals
                "THURSDAY" -> if (weekdayTargets[Calendar.THURSDAY] == -1) weekdayTargets[Calendar.THURSDAY] = effectiveCals
                "FRIDAY" -> if (weekdayTargets[Calendar.FRIDAY] == -1) weekdayTargets[Calendar.FRIDAY] = effectiveCals
                "SATURDAY" -> if (weekdayTargets[Calendar.SATURDAY] == -1) weekdayTargets[Calendar.SATURDAY] = effectiveCals
                else -> {
                    val map = specificTargets ?: HashMap<String, Int>(8).also { specificTargets = it }
                    if (!map.containsKey(key)) map[key] = effectiveCals
                }
            }
        }

        fun resolveTargetFast(dateStr: String, epochDay: Long): Int {
            val specific = specificTargets?.get(dateStr)
            if (specific != null) return specific
            val dow = (((epochDay + 4L) % 7L + 7L) % 7L).toInt() + 1 // Calendar.SUNDAY(1)..Calendar.SATURDAY(7)
            val weekdayCals = weekdayTargets[dow]
            if (weekdayCals != -1) return weekdayCals
            return fixedTarget
        }

        val grossTodayCalories = mealsByDate[today] ?: 0
        val netTodayCalories = (grossTodayCalories - todayBurnedCalories).coerceAtLeast(0)
        val todayTarget = resolveTargetFast(today, todayEpoch)
        val todayMin = (todayTarget * 0.5f).toInt()
        val todayMax = (todayTarget * 1.1f).toInt()
        val isTodayCompleted = grossTodayCalories >= todayMin && netTodayCalories <= todayMax

        val buf = CharArray(10)
        var cursorEpoch = if (isTodayCompleted) todayEpoch else todayEpoch - 1L
        var cursor = if (isTodayCompleted) today else formatEpochDay(cursorEpoch, buf)
        var streak = 0

        while (streak < MAX_REASONABLE_STREAK_DAYS) {
            val grossCalories = mealsByDate[cursor] ?: 0
            if (grossCalories <= 0) break

            val burned = if (cursorEpoch == todayEpoch) todayBurnedCalories else (historicalBurnedCalories[cursor] ?: 0)
            val netCalories = (grossCalories - burned).coerceAtLeast(0)

            val targetCals = resolveTargetFast(cursor, cursorEpoch)
            val minCals = (targetCals * 0.5f).toInt()
            val maxCals = (targetCals * 1.1f).toInt()

            if (grossCalories >= minCals && netCalories <= maxCals) {
                streak++
                cursorEpoch--
                cursor = formatEpochDay(cursorEpoch, buf)
            } else {
                break
            }
        }
        return streak
    }

    private fun calculateLegacy(
        meals: List<MealEntry>,
        targets: List<DailyTarget>,
        today: String,
        todayBurnedCalories: Int,
        historicalBurnedCalories: Map<String, Int>
    ): Int {
        val mealsByDate = meals
            .asSequence()
            .filter { it.dateString <= today }
            .groupBy(MealEntry::dateString)
            .mapValues { (_, entries) -> entries.sumOf(MealEntry::calories) }

        val grossTodayCalories = mealsByDate[today] ?: 0
        val netTodayCalories = (grossTodayCalories - todayBurnedCalories).coerceAtLeast(0)
        val todayTarget = resolveTargetCalories(today, targets)
        val todayMin = (todayTarget * 0.5f).toInt()
        val todayMax = (todayTarget * 1.1f).toInt()

        val yesterday = previousDay(today)
        val isTodayCompleted = grossTodayCalories >= todayMin && netTodayCalories <= todayMax

        // If today is completed within target (including burned calories), count streak starting from today.
        // If today is still in progress (or 0 logged), preserve ongoing streak starting from yesterday.
        var cursor = if (isTodayCompleted) today else yesterday
        var streak = 0

        while (streak < MAX_REASONABLE_STREAK_DAYS) {
            val grossCalories = mealsByDate[cursor] ?: 0
            if (grossCalories <= 0) break

            val burned = if (cursor == today) todayBurnedCalories else (historicalBurnedCalories[cursor] ?: 0)
            val netCalories = (grossCalories - burned).coerceAtLeast(0)

            val targetCals = resolveTargetCalories(cursor, targets)
            val minCals = (targetCals * 0.5f).toInt()
            val maxCals = (targetCals * 1.1f).toInt()

            if (grossCalories >= minCals && netCalories <= maxCals) {
                streak++
                cursor = previousDay(cursor)
            } else {
                break
            }
        }
        return streak
    }

    private fun parseEpochDayFast(date: String): Long? {
        if (date.length != 10 || date[4] != '-' || date[7] != '-') return null
        val y = parseDigits(date, 0, 4) ?: return null
        val m = parseDigits(date, 5, 7) ?: return null
        val d = parseDigits(date, 8, 10) ?: return null
        if (y < 1600 || m !in 1..12 || d !in 1..31) return null
        return daysFromCivil(y, m, d)
    }

    private fun parseDigits(s: String, start: Int, end: Int): Int? {
        var acc = 0
        for (i in start until end) {
            val c = s[i]
            if (c !in '0'..'9') return null
            acc = acc * 10 + (c.code - '0'.code)
        }
        return acc
    }

    private fun daysFromCivil(y: Int, m: Int, d: Int): Long {
        val yr = y - (if (m <= 2) 1 else 0)
        val era = (if (yr >= 0) yr else yr - 399) / 400
        val yoe = yr - era * 400
        val doy = (153 * (m + (if (m > 2) -3 else 9)) + 2) / 5 + d - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era.toLong() * 146097L + doe.toLong() - 719468L
    }

    private fun formatEpochDay(z: Long, buf: CharArray): String {
        val zz = z + 719468L
        val era = (if (zz >= 0) zz else zz - 146096L) / 146097L
        val doe = (zz - era * 146097L).toInt()
        val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
        val y = yoe + era.toInt() * 400
        val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
        val mp = (5 * doy + 2) / 153
        val d = doy - (153 * mp + 2) / 5 + 1
        val m = mp + (if (mp < 10) 3 else -9)
        val year = y + (if (m <= 2) 1 else 0)

        buf[0] = ('0'.code + (year / 1000) % 10).toChar()
        buf[1] = ('0'.code + (year / 100) % 10).toChar()
        buf[2] = ('0'.code + (year / 10) % 10).toChar()
        buf[3] = ('0'.code + year % 10).toChar()
        buf[4] = '-'
        buf[5] = ('0'.code + m / 10).toChar()
        buf[6] = ('0'.code + m % 10).toChar()
        buf[7] = '-'
        buf[8] = ('0'.code + d / 10).toChar()
        buf[9] = ('0'.code + d % 10).toChar()
        return String(buf)
    }

    internal fun resolveTargetCalories(date: String, targets: List<DailyTarget>): Int {
        return TargetResolver.resolveTargetCalories(date, targets)
    }

    private fun previousDay(date: String): String {
        val calendar = Calendar.getInstance().apply {
            time = SessionManager.parseDateString(date)
            add(Calendar.DAY_OF_YEAR, -1)
        }
        return SessionManager.formatDate(calendar.time)
    }
}
