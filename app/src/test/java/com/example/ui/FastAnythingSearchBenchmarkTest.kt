package com.example.ui

import com.example.data.DailyTarget
import com.example.data.FoodItem
import com.example.data.MealEntry
import com.example.util.MealTypes
import com.example.util.StreakCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Fast-Anything Phase 2 (Record) + Phase 4 (Parity & Benchmark) suite.
 *
 * Replays 500 deterministic realistic + edge-case Italian food search queries
 * and multi-year streak workloads against both legacy (fastPathEnabled = false)
 * and optimized (fastPathEnabled = true) paths.
 */
class FastAnythingSearchBenchmarkTest {

    @Test
    fun verifyParityAcross500QueriesAndCatalog() {
        val localFoods = buildItalianLocalCatalog(400)
        val apiFoods = buildApiCatalog(25)
        val queries = buildRecorded500Queries()
        assertEquals(500, queries.size)

        try {
            // Record legacy outputs
            SearchOptimizer.fastPathEnabled = false
            val legacyNorm = queries.map { SearchOptimizer.normalizeQuery(it) }
            val legacyExpanded = queries.map { SearchOptimizer.expandTokens(it) }
            val legacySearchTokens = queries.map { SearchOptimizer.searchTokens(it) }
            val legacyCacheKeys = queries.map { SearchOptimizer.cacheKey(it) }
            val legacyEscaped = queries.map { SearchOptimizer.escapeForLike(it) }
            val legacyDiacritics = queries.map { SearchOptimizer.normalizeDiacritics(it) }
            val legacyAlnum = queries.map { SearchOptimizer.normalizeAlphanumeric(it) }
            val legacyRankedIds = queries.map { q ->
                SearchOptimizer.rank(localFoods, apiFoods, q).map { it.id }
            }
            val legacySampleScores = queries.mapIndexed { idx, q ->
                val food = localFoods[idx % localFoods.size]
                SearchOptimizer.scoreFood(food, SearchOptimizer.cacheKey(q))
            }

            // Replay fast path and assert strict parity
            SearchOptimizer.fastPathEnabled = true
            for (i in queries.indices) {
                val q = queries[i]
                assertEquals("normalizeQuery parity mismatch at #$i ('$q')", legacyNorm[i], SearchOptimizer.normalizeQuery(q))
                assertEquals("expandTokens parity mismatch at #$i ('$q')", legacyExpanded[i], SearchOptimizer.expandTokens(q))
                assertEquals("searchTokens parity mismatch at #$i ('$q')", legacySearchTokens[i], SearchOptimizer.searchTokens(q))
                assertEquals("cacheKey parity mismatch at #$i ('$q')", legacyCacheKeys[i], SearchOptimizer.cacheKey(q))
                assertEquals("escapeForLike parity mismatch at #$i ('$q')", legacyEscaped[i], SearchOptimizer.escapeForLike(q))
                assertEquals("normalizeDiacritics parity mismatch at #$i ('$q')", legacyDiacritics[i], SearchOptimizer.normalizeDiacritics(q))
                assertEquals("normalizeAlphanumeric parity mismatch at #$i ('$q')", legacyAlnum[i], SearchOptimizer.normalizeAlphanumeric(q))

                val fastRankedIds = SearchOptimizer.rank(localFoods, apiFoods, q).map { it.id }
                assertEquals("rank parity mismatch at #$i ('$q')", legacyRankedIds[i], fastRankedIds)

                val food = localFoods[i % localFoods.size]
                val fastScore = SearchOptimizer.scoreFood(food, SearchOptimizer.cacheKey(q))
                assertEquals("scoreFood parity mismatch at #$i ('$q')", legacySampleScores[i], fastScore)
            }
        } finally {
            SearchOptimizer.fastPathEnabled = true
        }
    }

    @Test
    fun verifyLevenshteinParityAcrossEdgeCases() {
        val wordPairs = listOf(
            "pasta" to "pasta",
            "spaghetti" to "spagetti",
            "biscotti" to "biscoti",
            "mozzarella" to "mozzarela",
            "mozzarella" to "mozarela",
            "barilla" to "barila",
            "nutella" to "nutela",
            "pizza" to "cioccolato",
            "parmigiano" to "parmigano",
            "extravergine" to "extravergin",
            "tiramisu" to "tiramisu",
            "ab" to "ac",
            "abc" to "ab",
            "ab" to "abc",
            "abcd" to "abxd",
            "" to "abc",
            "abc" to ""
        )

        try {
            for (maxDist in 1..2) {
                for ((a, b) in wordPairs) {
                    SearchOptimizer.fastPathEnabled = false
                    val legacy = SearchOptimizer.levenshteinDistance(a, b, maxDist)
                    SearchOptimizer.fastPathEnabled = true
                    val fast = SearchOptimizer.levenshteinDistance(a, b, maxDist)
                    if (legacy <= maxDist) {
                        assertEquals("Exact distance parity for ($a, $b, max=$maxDist)", legacy, fast)
                    } else {
                        assertTrue("Threshold parity (> $maxDist) for ($a, $b)", fast > maxDist)
                    }
                }
            }
        } finally {
            SearchOptimizer.fastPathEnabled = true
        }
    }

    @Test
    fun verifyStreakCalculatorParityAcrossEdgeAndLongRanges() {
        val targets = listOf(
            DailyTarget("FIXED", targetCalories = 2_000),
            DailyTarget("SUNDAY", targetCalories = 2_400),
            DailyTarget("WEDNESDAY", targetCalories = 1_800),
            DailyTarget("2026-02-28", targetCalories = 2_100),
            DailyTarget("2024-02-29", targetCalories = 1_900)
        )

        val scenarios = listOf(
            // Leap year crossing (2024-03-02 back through 2024-02-28)
            Triple("2024-03-02", buildConsecutiveMeals("2024-03-02", 15, 2_000), 0),
            // Year boundary crossing (2026-01-05 back into Dec 2025)
            Triple("2026-01-05", buildConsecutiveMeals("2026-01-05", 20, 2_000), 0),
            // Today incomplete (0 kcal today, 40-day streak through yesterday)
            Triple("2026-07-23", buildConsecutiveMeals("2026-07-22", 40, 2_000), 0),
            // Today over target compensated by burned calories
            Triple("2026-07-23", buildConsecutiveMeals("2026-07-23", 30, 2_000) + meal("2026-07-23", 600), 500),
            // Long 365-day streak
            Triple("2026-07-23", buildConsecutiveMeals("2026-07-23", 365, 2_000), 0),
            // Empty meals
            Triple("2026-07-23", emptyList(), 0)
        )

        val historicalBurned = mapOf("2024-02-29" to 100, "2026-01-01" to 250)

        try {
            for ((idx, scenario) in scenarios.withIndex()) {
                val (today, meals, burned) = scenario
                StreakCalculator.fastPathEnabled = false
                val legacy = StreakCalculator.calculate(meals, targets, today, burned, historicalBurned)

                StreakCalculator.fastPathEnabled = true
                val fast = StreakCalculator.calculate(meals, targets, today, burned, historicalBurned)

                assertEquals("StreakCalculator parity mismatch on scenario #$idx", legacy, fast)
            }
        } finally {
            StreakCalculator.fastPathEnabled = true
        }
    }

    @Test
    fun benchmark500QueriesAndStreakThroughput() {
        val localFoods = buildItalianLocalCatalog(400)
        val apiFoods = buildApiCatalog(25)
        val queries = buildRecorded500Queries()

        try {
            // Warmup both paths
            SearchOptimizer.fastPathEnabled = false
            for (i in 0 until 50) SearchOptimizer.rank(localFoods, apiFoods, queries[i])
            SearchOptimizer.fastPathEnabled = true
            for (i in 0 until 50) SearchOptimizer.rank(localFoods, apiFoods, queries[i])

            // Benchmark legacy
            SearchOptimizer.fastPathEnabled = false
            val legacyStart = System.nanoTime()
            var legacyCheckSum = 0
            for (q in queries) {
                legacyCheckSum += SearchOptimizer.rank(localFoods, apiFoods, q).size
            }
            val legacyNs = System.nanoTime() - legacyStart

            // Benchmark fast path
            SearchOptimizer.fastPathEnabled = true
            val fastStart = System.nanoTime()
            var fastCheckSum = 0
            for (q in queries) {
                fastCheckSum += SearchOptimizer.rank(localFoods, apiFoods, q).size
            }
            val fastNs = System.nanoTime() - fastStart

            assertEquals(legacyCheckSum, fastCheckSum)

            val legacyMs = legacyNs / 1_000_000.0
            val fastMs = fastNs / 1_000_000.0
            val searchSpeedup = legacyNs.toDouble() / fastNs.coerceAtLeast(1L).toDouble()
            val fastQps = (queries.size * 1_000_000_000.0) / fastNs.coerceAtLeast(1L)

            println(
                String.format(
                    Locale.US,
                    "[FAST-ANYTHING Search] 500 queries x %d foods | Legacy: %.2f ms | Fast: %.2f ms | Speedup: %.2fx (%.0f queries/s)",
                    localFoods.size + apiFoods.size,
                    legacyMs,
                    fastMs,
                    searchSpeedup,
                    fastQps
                )
            )
            assertTrue("Expected fast search path to beat legacy (legacy=${legacyMs}ms, fast=${fastMs}ms)", fastNs < legacyNs)

            // StreakCalculator 365-day streak benchmark (200 runs)
            val streakMeals = buildConsecutiveMeals("2026-07-23", 365, 2_000)
            val streakTargets = listOf(
                DailyTarget("FIXED", targetCalories = 2_000),
                DailyTarget("SUNDAY", targetCalories = 2_100),
                DailyTarget("2026-05-01", targetCalories = 1_950)
            )

            StreakCalculator.fastPathEnabled = false
            repeat(20) { StreakCalculator.calculate(streakMeals, streakTargets, "2026-07-23") }
            val sLegacyStart = System.nanoTime()
            var sLegacySum = 0
            repeat(200) { sLegacySum += StreakCalculator.calculate(streakMeals, streakTargets, "2026-07-23") }
            val sLegacyNs = System.nanoTime() - sLegacyStart

            StreakCalculator.fastPathEnabled = true
            repeat(20) { StreakCalculator.calculate(streakMeals, streakTargets, "2026-07-23") }
            val sFastStart = System.nanoTime()
            var sFastSum = 0
            repeat(200) { sFastSum += StreakCalculator.calculate(streakMeals, streakTargets, "2026-07-23") }
            val sFastNs = System.nanoTime() - sFastStart

            assertEquals(sLegacySum, sFastSum)

            val sLegacyMs = sLegacyNs / 1_000_000.0
            val sFastMs = sFastNs / 1_000_000.0
            val streakSpeedup = sLegacyNs.toDouble() / sFastNs.coerceAtLeast(1L).toDouble()
            println(
                String.format(
                    Locale.US,
                    "[FAST-ANYTHING Streak] 200 x 365-day streaks | Legacy: %.2f ms | Fast: %.2f ms | Speedup: %.2fx",
                    sLegacyMs,
                    sFastMs,
                    streakSpeedup
                )
            )
            assertTrue("Expected fast streak path to beat legacy (legacy=${sLegacyMs}ms, fast=${sFastMs}ms)", sFastNs < sLegacyNs)
        } finally {
            SearchOptimizer.fastPathEnabled = true
            StreakCalculator.fastPathEnabled = true
        }
    }

    private fun buildRecorded500Queries(): List<String> {
        val seeds = listOf(
            "pasta barilla",
            "pasta de cecco",
            "spaghetti n.5",
            "spagetti barila",
            "biscotti mulino bianco",
            "biscoti",
            "caffè espresso",
            "caffe",
            "coca-cola zero",
            "yogurt vaniglia/caffè",
            "olio d'oliva",
            "un'oliva",
            "evoo biologico",
            "evo",
            "crudo di parma",
            "cotto",
            "mcdonald big mac",
            "mc menu",
            "bk whopper",
            "kfc tender",
            "parmigiano 30 mesi",
            "grana padano",
            "bresaola",
            "mozzarela di bufala",
            "mozarela",
            "nutela",
            "tiramisu",
            "tiramisù",
            "pure di patate",
            "purè",
            "baccala",
            "baccalà",
            "riso basmati",
            "pane integrale",
            "cereali avena",
            "pasta con tonno",
            "8001234567890",
            "  50% _mix\\test  ",
            "   ",
            "",
            "a",
            "con",
            "zzzznonexistent123",
            "McDonald’s Big Mac",
            "Penne Rigate N°73",
            "fesa tacchino",
            "fiocchi di latte",
            "albume d'uovo",
            "latte intero",
            "pollo alla piastra"
        )
        val out = ArrayList<String>(500)
        for (i in 0 until 500) {
            val base = seeds[i % seeds.size]
            val variant = when (i / seeds.size) {
                0 -> base
                1 -> "  $base  "
                2 -> base.uppercase(Locale.ROOT)
                3 -> base.replace(" ", "   ")
                4 -> if (base.length > 4) base.substring(0, base.length - 1) else base
                5 -> "$base 100"
                6 -> "la $base"
                7 -> "$base biologico"
                8 -> "$base light"
                else -> "${base.trim()}  extra"
            }
            out.add(variant)
        }
        return out
    }

    private fun buildItalianLocalCatalog(count: Int): List<FoodItem> {
        val baseTemplates = listOf(
            FoodItem(id = 1, name = "Spaghetti No 5", brand = "Barilla", caloriesPer100g = 359, proteinPer100g = 12.5f, carbsPer100g = 71f, fatPer100g = 2f, isFavorite = true, useCount = 15, barcode = "8076800195057"),
            FoodItem(id = 2, name = "Penne Rigate N°73", brand = "Barilla", caloriesPer100g = 359, proteinPer100g = 12.5f, carbsPer100g = 71f, fatPer100g = 2f, useCount = 10),
            FoodItem(id = 3, name = "Spaghetti n.12", brand = "De Cecco", caloriesPer100g = 352, proteinPer100g = 14f, carbsPer100g = 69f, fatPer100g = 1.5f, useCount = 8),
            FoodItem(id = 4, name = "Macine", brand = "Mulino Bianco", caloriesPer100g = 483, proteinPer100g = 6.5f, carbsPer100g = 65f, fatPer100g = 21f, useCount = 6),
            FoodItem(id = 5, name = "Pan di Stelle", brand = "Mulino Bianco", caloriesPer100g = 483, proteinPer100g = 7.5f, carbsPer100g = 65f, fatPer100g = 20.5f, isFavorite = true),
            FoodItem(id = 6, name = "Caffè espresso", brand = "Lavazza", caloriesPer100g = 2, proteinPer100g = 0.1f, carbsPer100g = 0.2f, fatPer100g = 0f, defaultServingSize = 30),
            FoodItem(id = 7, name = "Olio extravergine d'oliva", brand = "Monini", caloriesPer100g = 899, proteinPer100g = 0f, carbsPer100g = 0f, fatPer100g = 99.9f, defaultServingSize = 10),
            FoodItem(id = 8, name = "Prosciutto crudo di Parma", brand = "Generico", caloriesPer100g = 268, proteinPer100g = 26f, carbsPer100g = 0f, fatPer100g = 18f),
            FoodItem(id = 9, name = "Mozzarella di bufala campana", brand = "Mandara", caloriesPer100g = 288, proteinPer100g = 16.7f, carbsPer100g = 0.4f, fatPer100g = 24.4f),
            FoodItem(id = 10, name = "Nutella crema spalmabile", brand = "Ferrero", caloriesPer100g = 539, proteinPer100g = 6.3f, carbsPer100g = 57.5f, fatPer100g = 30.9f, barcode = "8001234567890"),
            FoodItem(id = 11, name = "Big Mac", brand = "McDonald's", caloriesPer100g = 257, proteinPer100g = 12f, carbsPer100g = 21f, fatPer100g = 14f),
            FoodItem(id = 12, name = "Whopper", brand = "Burger King", caloriesPer100g = 240, proteinPer100g = 11f, carbsPer100g = 19f, fatPer100g = 13f),
            FoodItem(id = 13, name = "Yogurt greco vaniglia/caffè", brand = "Fage", caloriesPer100g = 96, proteinPer100g = 8f, carbsPer100g = 10f, fatPer100g = 2f),
            FoodItem(id = 14, name = "Coca-Cola Zero Zuccheri", brand = "Coca-Cola", caloriesPer100g = 0, proteinPer100g = 0f, carbsPer100g = 0f, fatPer100g = 0f),
            FoodItem(id = 15, name = "Riso Basmati integrale", brand = "Scotti", caloriesPer100g = 350, proteinPer100g = 8.5f, carbsPer100g = 75f, fatPer100g = 2.2f),
            FoodItem(id = 16, name = "Parmigiano Reggiano DOP", brand = "Recipe", caloriesPer100g = 402, proteinPer100g = 32.4f, carbsPer100g = 0f, fatPer100g = 29.7f),
            FoodItem(id = 17, name = "Tiramisù classico", brand = "Pasticceria", caloriesPer100g = 290, proteinPer100g = 5.5f, carbsPer100g = 28f, fatPer100g = 17f),
            FoodItem(id = 18, name = "Baccalà alla vicentina", brand = "Tradizionale", caloriesPer100g = 160, proteinPer100g = 18f, carbsPer100g = 4f, fatPer100g = 8f),
            FoodItem(id = 19, name = "Purè di patate", brand = "Knorr", caloriesPer100g = 85, proteinPer100g = 2f, carbsPer100g = 14f, fatPer100g = 2.5f),
            FoodItem(id = 20, name = "Fiocchi di avena integrali", brand = "Quaker", caloriesPer100g = 375, proteinPer100g = 11f, carbsPer100g = 60f, fatPer100g = 8f)
        )

        return (1..count).map { i ->
            if (i <= baseTemplates.size) {
                baseTemplates[i - 1]
            } else {
                val t = baseTemplates[(i - 1) % baseTemplates.size]
                t.copy(
                    id = i,
                    name = "${t.name} variante $i",
                    useCount = i % 12,
                    isFavorite = (i % 17 == 0)
                )
            }
        }
    }

    private fun buildApiCatalog(count: Int): List<FoodItem> {
        return (1..count).map { i ->
            when (i) {
                1 -> FoodItem(id = -1, name = "Caffe espresso", brand = "Lavazza", caloriesPer100g = 2, proteinPer100g = 0.1f, carbsPer100g = 0.2f, fatPer100g = 0f)
                2 -> FoodItem(id = -2, name = "Spaghetti No 5", brand = "Barilla", caloriesPer100g = 360, proteinPer100g = 12.5f, carbsPer100g = 71f, fatPer100g = 2f)
                3 -> FoodItem(id = -3, name = "Prosciutto crudo di Parma", brand = "OpenFoodFacts", caloriesPer100g = 270, proteinPer100g = 26f, carbsPer100g = 0f, fatPer100g = 18f)
                else -> FoodItem(
                    id = -i,
                    name = "Prodotto OFF $i pasta biologica",
                    brand = if (i % 2 == 0) "Barilla" else "Generic",
                    caloriesPer100g = 340 + (i % 50),
                    proteinPer100g = 10f,
                    carbsPer100g = 60f,
                    fatPer100g = 5f
                )
            }
        }
    }

    private fun buildConsecutiveMeals(endDate: String, days: Int, caloriesPerDay: Int): List<MealEntry> {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance().apply {
            time = fmt.parse(endDate)!!
        }
        val out = ArrayList<MealEntry>(days * 2)
        for (i in 0 until days) {
            val d = fmt.format(cal.time)
            out.add(meal(d, caloriesPerDay / 2))
            out.add(meal(d, caloriesPerDay - (caloriesPerDay / 2)))
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return out
    }

    private fun meal(date: String, calories: Int) = MealEntry(
        dateString = date,
        mealType = MealTypes.LUNCH,
        foodId = 1,
        foodName = "Test meal",
        quantityGrams = 100,
        calories = calories,
        protein = 0f,
        carbs = 0f,
        fat = 0f
    )
}
