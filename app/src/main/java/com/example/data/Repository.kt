package com.example.data

import androidx.room.withTransaction
import androidx.sqlite.db.SimpleSQLiteQuery
import com.example.ui.SearchOptimizer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class Repository(
    private val foodDao: FoodDao,
    private val mealDao: MealEntryDao,
    private val targetDao: DailyTargetDao,
    private val weightDao: WeightLogDao,
    private val templateDao: MealTemplateDao,
    private val portionDao: FoodPortionDao,
    private val shoppingDao: ShoppingItemDao? = null,
    val openFoodFactsApi: OpenFoodFactsApi? = null,
    private val database: AppDatabase? = null
) {
    private val seedMutex = Mutex()
    val allFoods: Flow<List<FoodItem>> = foodDao.getAllFoods().distinctUntilChanged()
    val allWeights: Flow<List<WeightLog>> = weightDao.getAllWeights().distinctUntilChanged()
    val allWeightsDesc: Flow<List<WeightLog>> = weightDao.getAllWeightsDesc().distinctUntilChanged()
    val allTargets: Flow<List<DailyTarget>> = targetDao.getAllTargets().distinctUntilChanged()
    val allTemplates: Flow<List<MealTemplateWithItems>> = templateDao.getAllTemplatesWithItems().distinctUntilChanged()
    val allShoppingItems: Flow<List<ShoppingItem>> = (shoppingDao?.getAllShoppingItems() ?: flowOf(emptyList())).distinctUntilChanged()
    
    suspend fun getPortionsForFood(foodId: Int) = portionDao.getPortionsForFood(foodId)
    suspend fun insertPortions(portions: List<FoodPortion>) = portionDao.insertPortions(portions)
    suspend fun deletePortionsForFood(foodId: Int) = portionDao.deletePortionsForFood(foodId)

    
    suspend fun getAllFoodNames(): List<String> = foodDao.getAllFoodNames()

    @OptIn(ExperimentalCoroutinesApi::class)
    fun searchFoods(query: String): Flow<List<FoodItem>> {
        val clean = SearchOptimizer.normalizeQuery(query)
        if (clean.isBlank()) return allFoods

        // Direct numeric barcode check if user typed or pasted digits (e.g. 8-14 digits)
        val digitsOnly = clean.filter(Char::isDigit)
        if (digitsOnly.length in 8..14 && digitsOnly == clean) {
            val escBarcode = SearchOptimizer.escapeForLike(digitsOnly)
            val barcodeSql = "SELECT * FROM foods WHERE barcode = ? OR barcode LIKE ? ESCAPE '\\' ORDER BY isFavorite DESC, useCount DESC, name ASC LIMIT 50"
            return foodDao.searchFoodsRaw(
                SimpleSQLiteQuery(barcodeSql, arrayOf<Any>(digitsOnly, "%$escBarcode%"))
            ).flatMapLatest { results ->
                if (results.isNotEmpty()) {
                    flowOf(results)
                } else {
                    executeSearchTokens(clean)
                }
            }
        }

        return executeSearchTokens(clean).distinctUntilChanged()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun executeSearchTokens(clean: String): Flow<List<FoodItem>> {
        val tokens = SearchOptimizer.searchTokens(clean)
        if (tokens.isEmpty()) return allFoods

        fun buildTokenClause(token: String, args: MutableList<Any>): String {
            val variants = SearchOptimizer.tokenSqlVariants(token)
            val needles = SearchOptimizer.categoryShapeNeedles(token)
            val sb = StringBuilder(128)
            for (i in variants.indices) {
                if (i > 0) sb.append(" OR ")
                val pattern = "%${variants[i]}%"
                sb.append("(name LIKE ? ESCAPE '\\' OR brand LIKE ? ESCAPE '\\')")
                args.add(pattern)
                args.add(pattern)
            }
            // Expand category tokens (e.g. "pasta", "biscotti", "riso") to their specific shapes/formats in SQL
            for (i in needles.indices) {
                if (sb.isNotEmpty()) sb.append(" OR ")
                sb.append("name LIKE ? ESCAPE '\\'")
                args.add("%${needles[i]}%")
            }
            if (sb.isEmpty()) return "1=0"
            return sb.toString()
        }

        val orderClause = "ORDER BY isFavorite DESC, useCount DESC, isUserCreated DESC, name ASC"

        val baseArgs = ArrayList<Any>()
        val baseSql = if (tokens.size > 1) {
            val whereClauses = tokens.joinToString(" AND ") { token ->
                "(${buildTokenClause(token, baseArgs)})"
            }
            "SELECT * FROM foods WHERE $whereClauses $orderClause LIMIT 1000"
        } else {
            val whereClause = buildTokenClause(tokens[0], baseArgs)
            "SELECT * FROM foods WHERE $whereClause $orderClause LIMIT 1000"
        }
        val baseFlow = foodDao.searchFoodsRaw(SimpleSQLiteQuery(baseSql, baseArgs.toTypedArray()))

        return baseFlow.flatMapLatest { results ->
            if (results.isEmpty()) {
                if (tokens.size > 1) {
                    val contentTokens = tokens.filter { it !in SearchOptimizer.ITALIAN_STOPWORDS && it.length >= 2 }
                    val fallbackContentFlow = if (contentTokens.isNotEmpty() && contentTokens.size < tokens.size) {
                        val contentArgs = ArrayList<Any>()
                        val contentWhere = contentTokens.joinToString(" AND ") { "(${buildTokenClause(it, contentArgs)})" }
                        val contentSql = "SELECT * FROM foods WHERE $contentWhere $orderClause LIMIT 1000"
                        foodDao.searchFoodsRaw(SimpleSQLiteQuery(contentSql, contentArgs.toTypedArray()))
                    } else null

                    val nextFlow = fallbackContentFlow ?: run {
                        // Multi-token prefix AND fallback for typos (e.g. "barila penne" -> prefix "bari" AND "penn")
                        val prefixArgs = ArrayList<Any>()
                        val prefixWhere = tokens.joinToString(" AND ") { t ->
                            val pLen = if (t.length >= 4) (t.length - 1).coerceAtMost(5).coerceAtLeast(3) else t.length
                            val pfx = t.substring(0, pLen)
                            "(${buildTokenClause(pfx, prefixArgs)})"
                        }
                        val prefixSql = "SELECT * FROM foods WHERE $prefixWhere $orderClause LIMIT 1000"
                        foodDao.searchFoodsRaw(SimpleSQLiteQuery(prefixSql, prefixArgs.toTypedArray()))
                    }

                    nextFlow.flatMapLatest { fallbackResults ->
                        if (fallbackResults.isNotEmpty()) {
                            flowOf(fallbackResults)
                        } else {
                            // As final candidate pool for multi-token, match tokens with balanced UNION per token
                            val orTokens = if (contentTokens.isNotEmpty()) contentTokens else tokens
                            val unionArgs = ArrayList<Any>()
                            val unionSql = orTokens.joinToString(" UNION ") { token ->
                                "SELECT * FROM (SELECT * FROM foods WHERE (${buildTokenClause(token, unionArgs)}) $orderClause LIMIT 1000)"
                            }
                            foodDao.searchFoodsRaw(SimpleSQLiteQuery(unionSql, unionArgs.toTypedArray()))
                        }
                    }
                } else if (tokens.size == 1 && tokens[0].length >= 4) {
                    // Single token typo prefix fallback: e.g. "nutela" -> prefix "nutel"
                    val token = tokens[0]
                    val prefixLen = (token.length - 1).coerceAtMost(5).coerceAtLeast(3)
                    val prefix = token.substring(0, prefixLen)
                    val fallbackArgs = ArrayList<Any>()
                    val whereClause = buildTokenClause(prefix, fallbackArgs)
                    val fallbackSql = "SELECT * FROM foods WHERE $whereClause $orderClause LIMIT 1000"
                    foodDao.searchFoodsRaw(SimpleSQLiteQuery(fallbackSql, fallbackArgs.toTypedArray()))
                } else {
                    flowOf(emptyList())
                }
            } else {
                flowOf(results)
            }
        }
    }
    suspend fun getFoodById(id: Int) = foodDao.getFoodById(id)
    suspend fun getFoodByBarcode(barcode: String): FoodItem? = foodDao.getFoodByBarcode(barcode)
    suspend fun getFoodByNameAndBrand(name: String, brand: String): FoodItem? =
        foodDao.getFoodByNameAndBrand(name, brand)
    suspend fun getUserCreatedFoodsWithPortions() = foodDao.getUserCreatedFoodsWithPortions()
    suspend fun getUserCreatedFoods() = foodDao.getUserCreatedFoods()
    suspend fun getFoodsByIds(ids: List<Int>): List<FoodItem> {
        if (ids.isEmpty()) return emptyList()
        return ids.distinct().chunked(SQLITE_IN_CHUNK_SIZE).flatMap { foodDao.getFoodsByIds(it) }
    }
    suspend fun incrementUseCount(id: Int) = foodDao.incrementUseCount(id)
    suspend fun incrementUseCounts(ids: List<Int>) {
        if (ids.isEmpty()) return
        ids.distinct().chunked(SQLITE_IN_CHUNK_SIZE).forEach { foodDao.incrementUseCounts(it) }
    }
    suspend fun setFavorite(id: Int, isFavorite: Boolean) = foodDao.setFavorite(id, isFavorite)
    suspend fun insertFood(food: FoodItem): Long = foodDao.insertFood(food)
    suspend fun insertInitialFoods(foods: List<FoodItem>): List<Long> = foodDao.insertFoods(foods)

    suspend fun ensureDefaultFoodsSeeded() {
        seedMutex.withLock {
            if (foodDao.getFoodCount() != 0) return
            val seedBlock: suspend () -> Unit = {
                if (foodDao.getFoodCount() == 0) {
                    val insertedIds = foodDao.insertFoods(DefaultFoodCatalog.items.map { it.food })
                    val allPortions = buildList {
                        DefaultFoodCatalog.items.forEachIndexed { index, seed ->
                            val foodId = insertedIds.getOrNull(index)?.toInt() ?: 0
                            if (foodId > 0 && seed.portions.isNotEmpty()) {
                                seed.portions.forEach { (name, weight) ->
                                    add(FoodPortion(foodId = foodId, name = name, weightGrams = weight))
                                }
                            }
                        }
                    }
                    if (allPortions.isNotEmpty()) {
                        portionDao.insertPortions(allPortions)
                    }
                }
            }
            if (database != null) {
                database.withTransaction { seedBlock() }
            } else {
                seedBlock()
            }
        }
    }

    fun getMealsForDate(date: String) = mealDao.getMealsForDate(date).distinctUntilChanged()
    fun getAllMeals() = mealDao.getAllMeals().distinctUntilChanged()
    suspend fun insertMeal(meal: MealEntry) = mealDao.insertMeal(meal)
    suspend fun insertMeals(meals: List<MealEntry>) {
        if (meals.isNotEmpty()) mealDao.insertMeals(meals)
    }
    suspend fun deleteMeal(id: Int) = mealDao.deleteMeal(id)
    suspend fun deleteMealsForDate(date: String) = mealDao.deleteMealsForDate(date)

    suspend fun updateMealQuantity(meal: MealEntry, newQuantityGrams: Int): MealEntry {
        val safeQuantity = newQuantityGrams.coerceIn(1, 5_000)
        val hasSnapshot = meal.caloriesPer100g > 0 || meal.proteinPer100g > 0f || meal.carbsPer100g > 0f || meal.fatPer100g > 0f || (meal.calories == 0 && meal.protein == 0f && meal.carbs == 0f && meal.fat == 0f)
        val food = if (!hasSnapshot && meal.foodId > 0) foodDao.getFoodById(meal.foodId) else null
        val calPer100 = if (hasSnapshot) meal.caloriesPer100g else {
            food?.caloriesPer100g ?: if (meal.quantityGrams > 0) kotlin.math.round((meal.calories * 100f) / meal.quantityGrams).toInt() else 0
        }
        val proPer100 = if (hasSnapshot) meal.proteinPer100g else {
            food?.proteinPer100g ?: if (meal.quantityGrams > 0) (meal.protein * 100f) / meal.quantityGrams else 0f
        }
        val carbPer100 = if (hasSnapshot) meal.carbsPer100g else {
            food?.carbsPer100g ?: if (meal.quantityGrams > 0) (meal.carbs * 100f) / meal.quantityGrams else 0f
        }
        val fatPer100 = if (hasSnapshot) meal.fatPer100g else {
            food?.fatPer100g ?: if (meal.quantityGrams > 0) (meal.fat * 100f) / meal.quantityGrams else 0f
        }

        val nutrition = com.example.util.NutritionCalculator.fromPer100g(
            quantityGrams = safeQuantity,
            caloriesPer100g = calPer100,
            proteinPer100g = proPer100,
            carbsPer100g = carbPer100,
            fatPer100g = fatPer100
        )
        val updated = meal.copy(
            quantityGrams = safeQuantity,
            calories = nutrition.calories,
            protein = nutrition.protein,
            carbs = nutrition.carbs,
            fat = nutrition.fat,
            caloriesPer100g = calPer100,
            proteinPer100g = proPer100,
            carbsPer100g = carbPer100,
            fatPer100g = fatPer100
        )
        mealDao.insertMeal(updated)
        return updated
    }

    suspend fun insertTemplate(template: MealTemplate): Long = templateDao.insertTemplate(template)
    suspend fun insertTemplateItems(items: List<MealTemplateItem>) = templateDao.insertTemplateItems(items)
    suspend fun insertTemplateWithItems(template: MealTemplate, items: List<MealTemplateItem>): Long =
        templateDao.insertTemplateWithItems(template, items)
    suspend fun deleteTemplate(id: Int) = templateDao.deleteTemplate(id)

    suspend fun wipeMeals() = mealDao.wipeMeals()
    suspend fun wipeFoods() = foodDao.wipeFoods()
    suspend fun wipeTargets() = targetDao.wipeTargets()
    suspend fun wipeWeights() = weightDao.wipeWeights()
    suspend fun wipeTemplates() = templateDao.wipeTemplates()

    suspend fun wipeAllLocalData() {
        val wipeBlock: suspend () -> Unit = {
            mealDao.wipeMeals()
            templateDao.wipeTemplates()
            foodDao.wipeFoods()
            targetDao.wipeTargets()
            weightDao.wipeWeights()
            shoppingDao?.wipeShoppingList()
        }
        if (database != null) {
            database.withTransaction { wipeBlock() }
        } else {
            wipeBlock()
        }
    }

    fun getTargetForDate(date: String) = targetDao.getTargetForDate(date).distinctUntilChanged()
    fun getFixedTarget() = targetDao.getFixedTarget().distinctUntilChanged()
    fun getTargetsForDates(dates: List<String>): Flow<List<DailyTarget>> {
        val distinctDates = dates.distinct()
        if (distinctDates.isEmpty()) return flowOf(emptyList())
        val chunks = distinctDates.chunked(SQLITE_IN_CHUNK_SIZE)
        if (chunks.size == 1) return targetDao.getTargetsForDates(chunks.first()).distinctUntilChanged()
        return combine(chunks.map { targetDao.getTargetsForDates(it) }) { results ->
            results.flatMap { it }
        }.distinctUntilChanged()
    }
    suspend fun insertTarget(target: DailyTarget) = targetDao.insertTarget(target)

    fun resolveTargetForDate(date: String): Flow<DailyTarget> {
        val dayString = com.example.util.TargetResolver.getWeekdayName(date)
        return combine(
            targetDao.getTargetForDate(date),
            targetDao.getTargetForDate(dayString),
            targetDao.getFixedTarget()
        ) { specific, day, fixed ->
            specific ?: day ?: fixed ?: DailyTarget("FIXED")
        }.distinctUntilChanged()
    }

    suspend fun resolveTargetForDateOnce(date: String): DailyTarget {
        val specific = targetDao.getTargetForDateOnce(date)
        if (specific != null) return specific

        val dayString = com.example.util.TargetResolver.getWeekdayName(date)
        val dayTarget = targetDao.getTargetForDateOnce(dayString)
        if (dayTarget != null) return dayTarget

        return targetDao.getFixedTargetOnce() ?: DailyTarget("FIXED")
    }

    suspend fun insertShoppingItem(item: ShoppingItem): Long = shoppingDao?.insertItem(item) ?: 0L
    suspend fun setShoppingItemChecked(id: Long, isChecked: Boolean) { shoppingDao?.setChecked(id, isChecked) }
    suspend fun deleteShoppingItem(id: Long) { shoppingDao?.deleteItem(id) }
    suspend fun clearCheckedShoppingItems() { shoppingDao?.clearCheckedItems() }

    suspend fun insertWeight(weight: WeightLog) = weightDao.insertWeight(weight)
    suspend fun getLatestWeightOnce(): WeightLog? = weightDao.getLatestWeightOnce()
    suspend fun deleteWeightById(id: Int) = weightDao.deleteWeightById(id)
    suspend fun deleteLatestWeight() = weightDao.deleteLatestWeight()

    suspend fun searchRemoteFoods(query: String, startId: Int = -1): List<MappedOpenFoodFactsProduct> {
        val api = openFoodFactsApi ?: return emptyList()
        var attempts = 0
        var idCounter = startId
        while (attempts < 2) {
            try {
                attempts++
                val response = api.searchFoods(query)
                return response.products.orEmpty()
                    .mapNotNull { product ->
                        val mappedId = idCounter--
                        OpenFoodFactsMapper.map(product, mappedId)
                    }
                    .distinctBy { it.food.name.lowercase() to it.food.brand.lowercase() }
                    .take(25)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: retrofit2.HttpException) {
                val code = e.code()
                when {
                    code == 429 -> {
                        if (attempts >= 2) {
                            throw RemoteSearchException(
                                RemoteSearchErrorKind.RATE_LIMITED,
                                "Servizio online momentaneamente occupato (HTTP 429).",
                                e
                            )
                        }
                        kotlinx.coroutines.delay(retryBackoffMs())
                    }
                    code == 408 || code == 504 -> {
                        if (attempts >= 2) {
                            throw RemoteSearchException(
                                RemoteSearchErrorKind.TIMEOUT,
                                "Ricerca online temporaneamente lenta (HTTP $code).",
                                e
                            )
                        }
                        kotlinx.coroutines.delay(retryBackoffMs())
                    }
                    code in 400..499 -> return emptyList()
                    code in 500..599 -> {
                        if (attempts >= 2) {
                            throw RemoteSearchException(
                                RemoteSearchErrorKind.SERVER_ERROR,
                                "Errore temporaneo del servizio online (HTTP $code).",
                                e
                            )
                        }
                        kotlinx.coroutines.delay(retryBackoffMs())
                    }
                    else -> {
                        if (attempts >= 2) {
                            throw RemoteSearchException(
                                RemoteSearchErrorKind.UNKNOWN,
                                "Ricerca online temporaneamente non disponibile (HTTP $code).",
                                e
                            )
                        }
                        kotlinx.coroutines.delay(retryBackoffMs())
                    }
                }
            } catch (e: RemoteSearchException) {
                if (attempts >= 2) throw e
                kotlinx.coroutines.delay(retryBackoffMs())
            } catch (e: java.net.SocketTimeoutException) {
                if (attempts >= 2) {
                    throw RemoteSearchException(
                        RemoteSearchErrorKind.TIMEOUT,
                        "Ricerca online temporaneamente lenta.",
                        e
                    )
                }
                kotlinx.coroutines.delay(retryBackoffMs())
            } catch (e: java.io.IOException) {
                if (attempts >= 2) {
                    val kind = if (e is java.net.UnknownHostException || e is java.net.ConnectException) {
                        RemoteSearchErrorKind.NO_INTERNET
                    } else {
                        RemoteSearchErrorKind.UNKNOWN
                    }
                    throw RemoteSearchException(
                        kind,
                        "Impossibile completare la ricerca online.",
                        e
                    )
                }
                kotlinx.coroutines.delay(retryBackoffMs())
            } catch (e: Exception) {
                logWarning("Unexpected error during remote food search", e)
                return emptyList()
            }
        }
        return emptyList()
    }

    suspend fun fetchProductByBarcode(barcode: String, tempId: Int = -1): BarcodeLookupResult {
        val cleanBarcode = barcode.filter(Char::isDigit).take(32)
        if (cleanBarcode.isBlank()) return BarcodeLookupResult.NotFound

        // 1. Check local database first
        val localFood = foodDao.getFoodByBarcode(cleanBarcode)
        if (localFood != null) {
            val portions = portionDao.getPortionsForFood(localFood.id)
            return BarcodeLookupResult.Success(localFood, portions.firstOrNull())
        }

        // Standard remote barcodes are between 6 (e.g. UPC-E) and 32 digits
        if (cleanBarcode.length !in 6..32) return BarcodeLookupResult.NotFound

        // 2. Query remote Open Food Facts API
        val api = openFoodFactsApi ?: return BarcodeLookupResult.NetworkError("Servizio online non disponibile.")
        var attempts = 0
        while (attempts < 2) {
            try {
                attempts++
                val response = api.getProductByBarcode(cleanBarcode)
                val product = response.product
                return if (response.status == 1 && product != null) {
                    val mapped = OpenFoodFactsMapper.map(product, tempId, fallbackName = "Prodotto da codice a barre")
                        ?: return BarcodeLookupResult.NotFound
                    BarcodeLookupResult.Success(mapped.food.copy(barcode = cleanBarcode), mapped.portion)
                } else {
                    BarcodeLookupResult.NotFound
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: retrofit2.HttpException) {
                val code = e.code()
                if (code == 404) return BarcodeLookupResult.NotFound
                val isTransient = code == 429 || code == 408 || code in 500..599
                if (isTransient && attempts < 2) {
                    kotlinx.coroutines.delay(retryBackoffMs())
                    continue
                }
                val message = when {
                    code == 429 -> "Servizio online momentaneamente occupato. Riprova tra poco."
                    code == 408 || code == 504 -> "Connessione lenta con Open Food Facts. Riprova tra poco."
                    else -> "Servizio online temporaneamente non disponibile. Riprova tra poco."
                }
                return BarcodeLookupResult.NetworkError(message)
            } catch (e: java.net.SocketTimeoutException) {
                if (attempts < 2) {
                    kotlinx.coroutines.delay(retryBackoffMs())
                    continue
                }
                return BarcodeLookupResult.NetworkError("Connessione lenta con Open Food Facts. Riprova tra poco.")
            } catch (e: java.io.IOException) {
                if (attempts < 2) {
                    kotlinx.coroutines.delay(retryBackoffMs())
                    continue
                }
                return BarcodeLookupResult.NetworkError("Impossibile contattare Open Food Facts. Verifica la connessione e riprova.")
            } catch (e: Exception) {
                logWarning("Unexpected error during barcode lookup", e)
                return BarcodeLookupResult.NetworkError("Impossibile contattare Open Food Facts. Riprova tra poco.")
            }
        }
        return BarcodeLookupResult.NetworkError("Impossibile contattare Open Food Facts. Riprova tra poco.")
    }

    private fun retryBackoffMs(): Long = 450L + kotlin.random.Random.nextLong(0L, 150L)

    private fun logWarning(message: String, error: Throwable) {
        try {
            android.util.Log.w("Repository", message, error)
        } catch (_: Throwable) {
            // Avoid failing pure JVM unit tests without android.util.Log stubs
        }
    }

    private companion object {
        const val SQLITE_IN_CHUNK_SIZE = 900
    }
}

enum class RemoteSearchErrorKind {
    NO_INTERNET,
    TIMEOUT,
    RATE_LIMITED,
    SERVER_ERROR,
    UNKNOWN
}

class RemoteSearchException(
    val kind: RemoteSearchErrorKind,
    message: String,
    cause: Throwable? = null
) : java.io.IOException(message, cause)

sealed interface BarcodeLookupResult {
    data class Success(val food: FoodItem, val portion: FoodPortion?) : BarcodeLookupResult
    data object NotFound : BarcodeLookupResult
    data class NetworkError(val message: String) : BarcodeLookupResult
}
