package com.example.data

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteProgram
import androidx.sqlite.db.SupportSQLiteQuery
import androidx.test.core.app.ApplicationProvider
import com.example.ui.SearchOptimizer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import retrofit2.HttpException
import retrofit2.Response as RetrofitResponse
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RepositorySearchAndChunkTest {

    @Test
    fun getFoodsByIds_chunksOver900Ids() = runBlocking {
        val fakeFoodDao = FakeFoodDao()
        val repo = createFakeRepository(foodDao = fakeFoodDao)

        val ids = (1..1850).toList() + listOf(1, 2, 900)
        val result = repo.getFoodsByIds(ids)

        assertEquals(listOf(900, 900, 50), fakeFoodDao.getFoodsByIdsBatches.map { it.size })
        assertEquals(1850, result.size)
    }

    @Test
    fun incrementUseCounts_chunksOver900Ids() = runBlocking {
        val fakeFoodDao = FakeFoodDao()
        val repo = createFakeRepository(foodDao = fakeFoodDao)

        val ids = (1..1900).toList() + listOf(5, 10)
        repo.incrementUseCounts(ids)

        assertEquals(listOf(900, 900, 100), fakeFoodDao.incrementUseCountsBatches.map { it.size })
    }

    @Test
    fun getTargetsForDates_chunksOver900DatesAndCombinesResults() = runBlocking {
        val fakeTargetDao = FakeDailyTargetDao()
        val repo = createFakeRepository(targetDao = fakeTargetDao)

        val dates = (1..1850).map { "2026-01-%04d".format(it) } + listOf("2026-01-0001")
        val combined = repo.getTargetsForDates(dates).first()

        assertEquals(listOf(900, 900, 50), fakeTargetDao.getTargetsForDatesBatches.map { it.size })
        assertEquals(1850, combined.size)
    }

    @Test
    fun searchFoods_addsOrderByBeforeLimitInAllTokenQueries() = runBlocking {
        val fakeFoodDao = FakeFoodDao()
        val repo = createFakeRepository(foodDao = fakeFoodDao)

        // Triggers multi-token AND -> prefix AND -> UNION fallback (3 queries)
        repo.searchFoods("barila penne").first()
        // Triggers multi-token with stopword fallback
        repo.searchFoods("pasta di semola").first()
        // Triggers single-token AND -> typo prefix fallback
        repo.searchFoods("nutela").first()

        assertTrue(fakeFoodDao.rawQueries.isNotEmpty())
        val expectedOrder = "ORDER BY isFavorite DESC, useCount DESC, isUserCreated DESC, name ASC LIMIT 1000"
        fakeFoodDao.rawQueries.forEach { sql ->
            assertTrue("Expected '$expectedOrder' in SQL: $sql", sql.contains(expectedOrder))
        }
    }

    @Test
    fun searchFoods_inMemoryRoom_ordersByFavoriteUseCountUserCreatedAndName() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = createRoomRepository(db)
            repo.insertInitialFoods(
                listOf(
                    FoodItem(name = "Pasta Zeta", brand = "Brand", caloriesPer100g = 350, proteinPer100g = 12f, carbsPer100g = 70f, fatPer100g = 2f),
                    FoodItem(name = "Pasta Alpha", brand = "Brand", caloriesPer100g = 350, proteinPer100g = 12f, carbsPer100g = 70f, fatPer100g = 2f),
                    FoodItem(name = "Pasta Mia", brand = "User", caloriesPer100g = 350, proteinPer100g = 12f, carbsPer100g = 70f, fatPer100g = 2f, isUserCreated = true),
                    FoodItem(name = "Pasta Usata", brand = "Brand", caloriesPer100g = 350, proteinPer100g = 12f, carbsPer100g = 70f, fatPer100g = 2f, useCount = 5),
                    FoodItem(name = "Pasta Preferita", brand = "Brand", caloriesPer100g = 350, proteinPer100g = 12f, carbsPer100g = 70f, fatPer100g = 2f, isFavorite = true)
                )
            )

            val results = repo.searchFoods("Pasta").first().map { it.name }
            assertEquals(
                listOf("Pasta Preferita", "Pasta Usata", "Pasta Mia", "Pasta Alpha", "Pasta Zeta"),
                results
            )
        } finally {
            db.close()
        }
    }

    @Test
    fun ensureDefaultFoodsSeeded_mutexPreventsDuplicateSeedingUnderConcurrency() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = createRoomRepository(db)
            val jobs = (1..8).map {
                async { repo.ensureDefaultFoodsSeeded() }
            }
            jobs.awaitAll()

            assertEquals(DefaultFoodCatalog.items.size, db.foodDao().getFoodCount())
        } finally {
            db.close()
        }
    }

    @Test
    fun searchFoods_parameterizesQuotesEmojiAndInjectionPayloadsInBothPaths() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val prevFastPath = SearchOptimizer.fastPathEnabled
        val payloads = listOf(
            "l'olio",
            "l\u2018olio",
            "pasta 🍝",
            "' OR 1=1 --",
            "olio' OR '1'='1"
        )
        try {
            val roomRepo = createRoomRepository(db)
            roomRepo.insertInitialFoods(
                listOf(
                    FoodItem(
                        name = "Olio Extra Vergine",
                        brand = "Test",
                        caloriesPer100g = 884,
                        proteinPer100g = 0f,
                        carbsPer100g = 0f,
                        fatPer100g = 100f
                    ),
                    FoodItem(
                        name = "Pasta Integrale",
                        brand = "Test",
                        caloriesPer100g = 350,
                        proteinPer100g = 12f,
                        carbsPer100g = 68f,
                        fatPer100g = 2f
                    )
                )
            )

            for (fastPath in listOf(true, false)) {
                SearchOptimizer.fastPathEnabled = fastPath
                val fakeFoodDao = FakeFoodDao()
                val fakeRepo = createFakeRepository(foodDao = fakeFoodDao)

                for (payload in payloads) {
                    fakeFoodDao.rawQueries.clear()
                    fakeFoodDao.rawBindArgs.clear()
                    fakeRepo.searchFoods(payload).first()
                    assertTrue("Expected parameterized SQL for '$payload' (fastPath=$fastPath)", fakeFoodDao.rawQueries.isNotEmpty())
                    fakeFoodDao.rawQueries.forEach { sql ->
                        assertFalse("Raw SQL must not contain payload '$payload': $sql", sql.contains("OR 1=1", ignoreCase = true))
                        assertFalse("Raw SQL must not contain '--': $sql", sql.contains("--"))
                        assertFalse("Raw SQL must not contain emoji: $sql", sql.contains("🍝"))
                        assertFalse("Raw SQL must not contain curly quote: $sql", sql.contains('\u2018'))
                        assertTrue("Raw SQL must use bind placeholders: $sql", sql.contains("LIKE ? ESCAPE '\\'"))
                    }
                    assertTrue(
                        "Expected bind args for '$payload' (fastPath=$fastPath)",
                        fakeFoodDao.rawBindArgs.isNotEmpty()
                    )

                    // Execute against real in-memory SQLite Room DB: must never throw SQLiteException or dump all rows on injection
                    val results = roomRepo.searchFoods(payload).first()
                    if (payload == "' OR 1=1 --") {
                        assertTrue("Injection payload must not return unrelated rows (fastPath=$fastPath)", results.isEmpty())
                    }
                    if (payload == "l'olio" || payload == "l\u2018olio") {
                        assertTrue(
                            "Expected Olio match for '$payload' (fastPath=$fastPath)",
                            results.any { it.name.contains("Olio", ignoreCase = true) }
                        )
                    }
                }
            }
        } finally {
            SearchOptimizer.fastPathEnabled = prevFastPath
            db.close()
        }
    }

    @Test
    fun wipeAllLocalData_removesAllTablesIncludingShoppingItems() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = createRoomRepository(db)
            val foodId = repo.insertFood(
                FoodItem(
                    name = "Mela",
                    brand = "Test",
                    caloriesPer100g = 52,
                    proteinPer100g = 0.3f,
                    carbsPer100g = 14f,
                    fatPer100g = 0.2f
                )
            ).toInt()
            repo.insertMeal(
                MealEntry(
                    dateString = "2026-12-28",
                    mealType = "BREAKFAST",
                    foodId = foodId,
                    foodName = "Mela",
                    quantityGrams = 100,
                    calories = 52,
                    protein = 0.3f,
                    carbs = 14f,
                    fat = 0.2f
                )
            )
            repo.insertTarget(DailyTarget(dateString = "FIXED"))
            repo.insertWeight(WeightLog(dateString = "2026-12-28", weightKg = 75f))
            repo.insertTemplateWithItems(MealTemplate(name = "Colazione"), emptyList())
            repo.insertShoppingItem(ShoppingItem(name = "Avena"))

            repo.wipeAllLocalData()

            assertEquals(0, db.foodDao().getFoodCount())
            assertTrue(repo.getAllMeals().first().isEmpty())
            assertTrue(repo.allTargets.first().isEmpty())
            assertTrue(repo.allWeights.first().isEmpty())
            assertTrue(repo.allTemplates.first().isEmpty())
            assertTrue(repo.allShoppingItems.first().isEmpty())
        } finally {
            db.close()
        }
    }

    @Test
    fun searchRemoteFoods_retriesTransientErrorsAndThrowsTypedException() = runBlocking {
        // IOException propagates as RemoteSearchException after retry
        val ioRepo = createFakeRepository(openFoodFactsApi = FakeOpenFoodFactsApi { throw IOException("offline") })
        var ioThrown = false
        try {
            ioRepo.searchRemoteFoods("pasta")
        } catch (_: RemoteSearchException) {
            ioThrown = true
        }
        assertTrue(ioThrown)

        // HTTP 504 gateway timeout retries once and throws TIMEOUT
        var calls504 = 0
        val timeoutRepo = createFakeRepository(
            openFoodFactsApi = FakeOpenFoodFactsApi {
                calls504++
                throw HttpException(RetrofitResponse.error<OFFResponse>(504, "".toResponseBody(null)))
            }
        )
        var timeoutKind: RemoteSearchErrorKind? = null
        try {
            timeoutRepo.searchRemoteFoods("pasta")
        } catch (e: RemoteSearchException) {
            timeoutKind = e.kind
        }
        assertEquals(RemoteSearchErrorKind.TIMEOUT, timeoutKind)
        assertEquals(2, calls504)

        // HTTP 429 retries once and throws RATE_LIMITED (not emptyList)
        var calls429 = 0
        val rateLimitRepo = createFakeRepository(
            openFoodFactsApi = FakeOpenFoodFactsApi {
                calls429++
                throw HttpException(RetrofitResponse.error<OFFResponse>(429, "".toResponseBody(null)))
            }
        )
        var rateLimitKind: RemoteSearchErrorKind? = null
        try {
            rateLimitRepo.searchRemoteFoods("pasta")
        } catch (e: RemoteSearchException) {
            rateLimitKind = e.kind
        }
        assertEquals(RemoteSearchErrorKind.RATE_LIMITED, rateLimitKind)
        assertEquals(2, calls429)

        // HTTP 408 retries once and throws TIMEOUT
        var calls408 = 0
        val reqTimeoutRepo = createFakeRepository(
            openFoodFactsApi = FakeOpenFoodFactsApi {
                calls408++
                throw HttpException(RetrofitResponse.error<OFFResponse>(408, "".toResponseBody(null)))
            }
        )
        var reqTimeoutKind: RemoteSearchErrorKind? = null
        try {
            reqTimeoutRepo.searchRemoteFoods("pasta")
        } catch (e: RemoteSearchException) {
            reqTimeoutKind = e.kind
        }
        assertEquals(RemoteSearchErrorKind.TIMEOUT, reqTimeoutKind)
        assertEquals(2, calls408)

        // HTTP 500 retries once and throws SERVER_ERROR
        var calls500 = 0
        val serverErrRepo = createFakeRepository(
            openFoodFactsApi = FakeOpenFoodFactsApi {
                calls500++
                throw HttpException(RetrofitResponse.error<OFFResponse>(500, "".toResponseBody(null)))
            }
        )
        var serverErrKind: RemoteSearchErrorKind? = null
        try {
            serverErrRepo.searchRemoteFoods("pasta")
        } catch (e: RemoteSearchException) {
            serverErrKind = e.kind
        }
        assertEquals(RemoteSearchErrorKind.SERVER_ERROR, serverErrKind)
        assertEquals(2, calls500)

        // HTTP 404 returns emptyList()
        val notFoundRepo = createFakeRepository(
            openFoodFactsApi = FakeOpenFoodFactsApi {
                throw HttpException(RetrofitResponse.error<OFFResponse>(404, "".toResponseBody(null)))
            }
        )
        assertTrue(notFoundRepo.searchRemoteFoods("pasta").isEmpty())

        // CancellationException propagates
        val cancelRepo = createFakeRepository(
            openFoodFactsApi = FakeOpenFoodFactsApi { throw CancellationException("cancelled") }
        )
        var cancelled = false
        try {
            cancelRepo.searchRemoteFoods("pasta")
        } catch (_: CancellationException) {
            cancelled = true
        }
        assertTrue(cancelled)
    }

    @Test
    fun fetchProductByBarcode_retriesTransientErrorAndReturnsItalianMessage() = runBlocking {
        var calls = 0
        val repo = createFakeRepository(
            openFoodFactsApi = FakeOpenFoodFactsApi(
                onSearch = { OFFResponse(emptyList()) },
                onBarcode = {
                    calls++
                    throw HttpException(RetrofitResponse.error<OFFBarcodeResponse>(429, "".toResponseBody(null)))
                }
            )
        )
        val result = repo.fetchProductByBarcode("8001234567890")
        assertEquals(2, calls)
        assertTrue(result is BarcodeLookupResult.NetworkError)
        val message = (result as BarcodeLookupResult.NetworkError).message
        assertTrue("Expected Italian rate-limit message, got: $message", message.contains("occupato", ignoreCase = true))

        val cancelRepo = createFakeRepository(
            openFoodFactsApi = FakeOpenFoodFactsApi(
                onSearch = { OFFResponse(emptyList()) },
                onBarcode = { throw CancellationException("cancelled") }
            )
        )
        var cancelled = false
        try {
            cancelRepo.fetchProductByBarcode("8001234567890")
        } catch (_: CancellationException) {
            cancelled = true
        }
        assertTrue(cancelled)
    }

    private fun createRoomRepository(db: AppDatabase) = Repository(
        foodDao = db.foodDao(),
        mealDao = db.mealEntryDao(),
        targetDao = db.dailyTargetDao(),
        weightDao = db.weightLogDao(),
        templateDao = db.mealTemplateDao(),
        portionDao = db.foodPortionDao(),
        shoppingDao = db.shoppingItemDao(),
        openFoodFactsApi = null,
        database = db
    )

    private fun createFakeRepository(
        foodDao: FoodDao = FakeFoodDao(),
        targetDao: DailyTargetDao = FakeDailyTargetDao(),
        openFoodFactsApi: OpenFoodFactsApi? = null
    ) = Repository(
        foodDao = foodDao,
        mealDao = FakeMealEntryDao(),
        targetDao = targetDao,
        weightDao = FakeWeightLogDao(),
        templateDao = FakeMealTemplateDao(),
        portionDao = FakeFoodPortionDao(),
        shoppingDao = null,
        openFoodFactsApi = openFoodFactsApi,
        database = null
    )

    private class FakeOpenFoodFactsApi(
        private val onBarcode: suspend (String) -> OFFBarcodeResponse = {
            OFFBarcodeResponse(product = null, status = 0)
        },
        private val onSearch: suspend (String) -> OFFResponse
    ) : OpenFoodFactsApi {
        override suspend fun searchFoods(query: String): OFFResponse = onSearch(query)
        override suspend fun getProductByBarcode(barcode: String): OFFBarcodeResponse = onBarcode(barcode)
    }

    private class FakeFoodDao : FoodDao {
        val getFoodsByIdsBatches = mutableListOf<List<Int>>()
        val incrementUseCountsBatches = mutableListOf<List<Int>>()
        val rawQueries = mutableListOf<String>()
        val rawBindArgs = mutableListOf<List<String?>>()

        override fun getAllFoods(): Flow<List<FoodItem>> = flowOf(emptyList())
        override fun searchFoods(query: String): Flow<List<FoodItem>> = flowOf(emptyList())
        override fun searchFoodsRaw(query: SupportSQLiteQuery): Flow<List<FoodItem>> {
            rawQueries += query.sql
            val args = mutableListOf<String?>()
            query.bindTo(object : SupportSQLiteProgram {
                override fun bindNull(index: Int) { args += null }
                override fun bindLong(index: Int, value: Long) { args += value.toString() }
                override fun bindDouble(index: Int, value: Double) { args += value.toString() }
                override fun bindString(index: Int, value: String) { args += value }
                override fun bindBlob(index: Int, value: ByteArray) { args += value.size.toString() }
                override fun clearBindings() { args.clear() }
                override fun close() = Unit
            })
            rawBindArgs += args
            return flowOf(emptyList())
        }
        override suspend fun getAllFoodNames(): List<String> = emptyList()
        override suspend fun getFoodCount(): Int = 0
        override suspend fun getFoodById(id: Int): FoodItem? = null
        override suspend fun getFoodByBarcode(barcode: String): FoodItem? = null
        override suspend fun getFoodByNameAndBrand(name: String, brand: String): FoodItem? = null
        override suspend fun getUserCreatedFoodsWithPortions(): List<FoodItemWithPortions> = emptyList()
        override suspend fun getUserCreatedFoods(): List<FoodItem> = emptyList()
        override suspend fun getFoodsByIds(ids: List<Int>): List<FoodItem> {
            getFoodsByIdsBatches += ids
            return ids.map { id ->
                FoodItem(id = id, name = "Food $id", brand = "", caloriesPer100g = 100, proteinPer100g = 1f, carbsPer100g = 1f, fatPer100g = 1f)
            }
        }
        override suspend fun incrementUseCount(id: Int) = Unit
        override suspend fun incrementUseCounts(ids: List<Int>) {
            incrementUseCountsBatches += ids
        }
        override suspend fun setFavorite(id: Int, isFavorite: Boolean) = Unit
        override suspend fun insertFood(food: FoodItem): Long = 1L
        override suspend fun insertFoods(foods: List<FoodItem>): List<Long> = foods.indices.map { (it + 1).toLong() }
        override suspend fun wipeFoods() = Unit
    }

    private class FakeDailyTargetDao : DailyTargetDao {
        val getTargetsForDatesBatches = mutableListOf<List<String>>()
        override fun getAllTargets(): Flow<List<DailyTarget>> = flowOf(emptyList())
        override fun getTargetForDate(date: String): Flow<DailyTarget?> = flowOf(null)
        override suspend fun getTargetForDateOnce(date: String): DailyTarget? = null
        override fun getFixedTarget(): Flow<DailyTarget?> = flowOf(null)
        override suspend fun getFixedTargetOnce(): DailyTarget? = null
        override fun getTargetsForDates(dates: List<String>): Flow<List<DailyTarget>> {
            getTargetsForDatesBatches += dates
            return MutableStateFlow(dates.map { DailyTarget(dateString = it) })
        }
        override suspend fun insertTarget(target: DailyTarget) = Unit
        override suspend fun wipeTargets() = Unit
    }

    private class FakeMealEntryDao : MealEntryDao {
        override fun getMealsForDate(date: String): Flow<List<MealEntry>> = flowOf(emptyList())
        override suspend fun getMealsForDateOnce(date: String): List<MealEntry> = emptyList()
        override fun getAllMeals(): Flow<List<MealEntry>> = flowOf(emptyList())
        override suspend fun insertMeal(meal: MealEntry) = Unit
        override suspend fun insertMeals(meals: List<MealEntry>) = Unit
        override suspend fun getCaloriesForDate(date: String): Int = 0
        override suspend fun deleteMeal(id: Int) = Unit
        override suspend fun deleteMealsForDate(date: String) = Unit
        override suspend fun wipeMeals() = Unit
    }

    private class FakeWeightLogDao : WeightLogDao {
        override fun getAllWeights(): Flow<List<WeightLog>> = flowOf(emptyList())
        override fun getAllWeightsDesc(): Flow<List<WeightLog>> = flowOf(emptyList())
        override suspend fun getLatestWeightOnce(): WeightLog? = null
        override suspend fun insertWeight(weight: WeightLog): Long = 1L
        override suspend fun deleteWeightById(id: Int) = Unit
        override suspend fun wipeWeights() = Unit
        override suspend fun deleteLatestWeight() = Unit
    }

    private class FakeMealTemplateDao : MealTemplateDao {
        override fun getAllTemplatesWithItems(): Flow<List<MealTemplateWithItems>> = flowOf(emptyList())
        override suspend fun insertTemplate(template: MealTemplate): Long = 1L
        override suspend fun insertTemplateItems(items: List<MealTemplateItem>) = Unit
        override suspend fun deleteTemplate(templateId: Int) = Unit
        override suspend fun wipeTemplates() = Unit
    }

    private class FakeFoodPortionDao : FoodPortionDao {
        override suspend fun getPortionsForFood(foodId: Int): List<FoodPortion> = emptyList()
        override suspend fun insertPortions(portions: List<FoodPortion>) = Unit
        override suspend fun deletePortionsForFood(foodId: Int) = Unit
    }
}
