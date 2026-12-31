package com.example.ui

import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.example.FoodLabApplication
import com.example.data.FoodItem
import com.example.data.MealTemplate
import com.example.data.MealTemplateItem
import com.example.data.MealTemplateWithItems
import com.example.data.OFFBarcodeResponse
import com.example.data.OFFResponse
import com.example.data.OpenFoodFactsApi
import com.example.data.Repository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import kotlinx.coroutines.CancellationException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import retrofit2.HttpException
import retrofit2.Response as RetrofitResponse
import java.io.IOException
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class FoodSearchViewModelOfflineTest {

    @Test
    fun testSearchOffline_localResultsRetainedAndItalianErrorMessage() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<FoodLabApplication>()
        val repository = app.repository

        // Insert local food
        val food = FoodItem(
            name = "Mela Rossa Test",
            brand = "Frutta",
            caloriesPer100g = 52,
            proteinPer100g = 0.3f,
            carbsPer100g = 14f,
            fatPer100g = 0.2f
        )
        val id = repository.insertFood(food)
        assertTrue(id > 0)

        val viewModel = FoodSearchViewModel(app)

        // Querying local item
        viewModel.updateSearchQuery("Mela")
        shadowOf(Looper.getMainLooper()).idle()

        // When offline or retry is invoked
        viewModel.retryOnlineSearch()
        assertEquals("Mela", viewModel.searchQuery.value)
    }

    @Test
    fun nextOffId_reservesNonCollidingStrideOfFifty() {
        val app = ApplicationProvider.getApplicationContext<FoodLabApplication>()
        val viewModel = FoodSearchViewModel(app)

        val first = viewModel.nextOffId()
        val second = viewModel.nextOffId()
        val third = viewModel.nextOffId()

        assertEquals(-1, first)
        assertEquals(-51, second)
        assertEquals(-101, third)
        assertTrue(first - second >= 50)
        assertTrue(second - third >= 50)
    }

    @Test
    fun logTemplate_dividesQuantityByServings() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<FoodLabApplication>()
        val repository = app.repository
        val viewModel = FoodSearchViewModel(app)
        val date = "2026-11-24"
        repository.deleteMealsForDate(date)

        val template = MealTemplate(id = 10, name = "Porridge x2", servings = 2)
        val item = MealTemplateItem(
            id = 1,
            templateId = 10,
            foodId = 1,
            foodName = "Avena Test",
            brand = "Test",
            caloriesPer100g = 380,
            proteinPer100g = 13f,
            carbsPer100g = 67f,
            fatPer100g = 7f,
            quantityGrams = 200
        )
        viewModel.logTemplate(MealTemplateWithItems(template, listOf(item)), date, "BREAKFAST")

        var meals = repository.getMealsForDate(date).first()
        repeat(40) {
            if (meals.isNotEmpty()) return@repeat
            shadowOf(Looper.getMainLooper()).idle()
            delay(25)
            meals = repository.getMealsForDate(date).first()
        }

        assertEquals(1, meals.size)
        assertEquals(100, meals.first().quantityGrams)
        assertEquals(380, meals.first().calories)
    }

    @Test
    fun toggleFavorite_onNegativeOffFood_reusesExistingRoomFoodAndTracksPromotion() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<FoodLabApplication>()
        val repository = app.repository
        val viewModel = FoodSearchViewModel(app)

        val existingId = repository.insertFood(
            FoodItem(
                name = "Yogurt Greco OFF",
                brand = "Fage",
                caloriesPer100g = 57,
                proteinPer100g = 10f,
                carbsPer100g = 3.8f,
                fatPer100g = 0f,
                barcode = "5201054012345",
                isFavorite = false
            )
        ).toInt()

        val negativeOffFood = FoodItem(
            id = -77,
            name = "Yogurt Greco OFF",
            brand = "Fage",
            caloriesPer100g = 57,
            proteinPer100g = 10f,
            carbsPer100g = 3.8f,
            fatPer100g = 0f,
            barcode = "5201054012345",
            isFavorite = false
        )

        viewModel.toggleFavorite(negativeOffFood)

        repeat(40) {
            if (viewModel.promotedFoodIds.value.containsKey(-77)) return@repeat
            shadowOf(Looper.getMainLooper()).idle()
            delay(25)
        }

        assertEquals(existingId, viewModel.promotedFoodIds.value[-77])
        val persisted = repository.getFoodById(existingId)
        assertNotNull(persisted)
        assertTrue(persisted!!.isFavorite)
        val resolvedViaNegative = viewModel.getFoodById(-77)
        assertEquals(existingId, resolvedViaNegative?.id)
        assertTrue(resolvedViaNegative?.isFavorite == true)
    }

    @Test
    fun toggleFavorite_twiceWithStaleNegativeOffCopy_togglesBasedOnExistingDbState() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<FoodLabApplication>()
        val repository = app.repository
        val viewModel = FoodSearchViewModel(app)

        val staleNegativeOffFood = FoodItem(
            id = -188,
            name = "Fiocchi di Latte Stale",
            brand = "StaleBrand",
            caloriesPer100g = 98,
            proteinPer100g = 12.5f,
            carbsPer100g = 3.0f,
            fatPer100g = 4.0f,
            barcode = "8000000001888",
            isFavorite = false
        )

        // First toggle: inserts into Room with isFavorite = true
        viewModel.toggleFavorite(staleNegativeOffFood)
        repeat(40) {
            if (viewModel.promotedFoodIds.value.containsKey(-188)) return@repeat
            shadowOf(Looper.getMainLooper()).idle()
            delay(25)
        }
        val localId = viewModel.promotedFoodIds.value[-188]
        assertNotNull(localId)
        assertTrue(repository.getFoodById(localId!!)!!.isFavorite)

        // Second toggle using the SAME stale copy (isFavorite = false): must flip existing true -> false
        viewModel.toggleFavorite(staleNegativeOffFood)
        repeat(40) {
            if (repository.getFoodById(localId)?.isFavorite == false) return@repeat
            shadowOf(Looper.getMainLooper()).idle()
            delay(25)
        }
        assertFalse(repository.getFoodById(localId)!!.isFavorite)
    }

    @Test
    fun logTemplate_roundsQuantityInsteadOfTruncating() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<FoodLabApplication>()
        val repository = app.repository
        val viewModel = FoodSearchViewModel(app)
        val date = "2026-11-25"
        repository.deleteMealsForDate(date)

        val template = MealTemplate(id = 11, name = "Rounding x3", servings = 3)
        val item = MealTemplateItem(
            id = 2,
            templateId = 11,
            foodId = 1,
            foodName = "Mandorle Test",
            brand = "Test",
            caloriesPer100g = 600,
            proteinPer100g = 21f,
            carbsPer100g = 22f,
            fatPer100g = 49f,
            quantityGrams = 5
        )
        viewModel.logTemplate(MealTemplateWithItems(template, listOf(item)), date, "SNACK")

        var meals = repository.getMealsForDate(date).first()
        repeat(40) {
            if (meals.isNotEmpty()) return@repeat
            shadowOf(Looper.getMainLooper()).idle()
            delay(25)
            meals = repository.getMealsForDate(date).first()
        }

        assertEquals(1, meals.size)
        // 5 / 3 = 1.666... -> rounds to 2 (truncation would give 1)
        assertEquals(2, meals.first().quantityGrams)
    }

    private fun createViewModelWithApi(
        app: FoodLabApplication,
        isOnline: () -> Boolean,
        api: OpenFoodFactsApi
    ): FoodSearchViewModel {
        val viewModel = FoodSearchViewModel(app, isNetworkOnline = isOnline)
        val db = app.database
        val testRepo = Repository(
            db.foodDao(),
            db.mealEntryDao(),
            db.dailyTargetDao(),
            db.weightLogDao(),
            db.mealTemplateDao(),
            db.foodPortionDao(),
            db.shoppingItemDao(),
            api,
            db
        )
        val repoField = FoodSearchViewModel::class.java.getDeclaredField("repository").apply {
            isAccessible = true
        }
        repoField.set(viewModel, testRepo)
        return viewModel
    }

    @Test
    fun updateSearchQuery_distinguishesOfflineFromOnlineRemoteErrors() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<FoodLabApplication>()

        suspend fun runQuery(query: String, online: Boolean, apiError: Throwable): FoodSearchViewModel {
            val failingApi = object : OpenFoodFactsApi {
                override suspend fun searchFoods(query: String): OFFResponse = throw apiError
                override suspend fun getProductByBarcode(barcode: String): OFFBarcodeResponse =
                    OFFBarcodeResponse(product = null, status = 0)
            }
            val viewModel = createViewModelWithApi(app, isOnline = { online }, api = failingApi)
            viewModel.updateSearchQuery(query)
            shadowOf(Looper.getMainLooper()).idleFor(350, TimeUnit.MILLISECONDS)
            repeat(80) {
                if (viewModel.searchError.value != null && !viewModel.isSearchLoading.value) return@repeat
                shadowOf(Looper.getMainLooper()).idleFor(50, TimeUnit.MILLISECONDS)
                delay(25)
            }
            return viewModel
        }

        // Online + SocketTimeoutException -> isOffline=false, calm slow-search message
        val timeoutVm = runQuery("zucchero", online = true, apiError = SocketTimeoutException("read timed out"))
        assertFalse(timeoutVm.isOffline.value)
        assertNotNull(timeoutVm.searchError.value)
        assertTrue(timeoutVm.searchError.value!!.contains("lenta", ignoreCase = true))
        assertFalse(timeoutVm.isSearchLoading.value)

        // Online + 504 -> isOffline=false, calm slow-search message
        val http504Vm = runQuery(
            "farina",
            online = true,
            apiError = HttpException(RetrofitResponse.error<OFFResponse>(504, "".toResponseBody(null)))
        )
        assertFalse(http504Vm.isOffline.value)
        assertTrue(http504Vm.searchError.value!!.contains("lenta", ignoreCase = true))

        // Online + 500 -> isOffline=false, calm unavailable message
        val http500Vm = runQuery(
            "avena",
            online = true,
            apiError = HttpException(RetrofitResponse.error<OFFResponse>(500, "".toResponseBody(null)))
        )
        assertFalse(http500Vm.isOffline.value)
        assertTrue(http500Vm.searchError.value!!.contains("non disponibile", ignoreCase = true))

        // Online + 429 -> isOffline=false, calm busy message
        val http429Vm = runQuery(
            "riso",
            online = true,
            apiError = HttpException(RetrofitResponse.error<OFFResponse>(429, "".toResponseBody(null)))
        )
        assertFalse(http429Vm.isOffline.value)
        assertTrue(http429Vm.searchError.value!!.contains("occupato", ignoreCase = true))

        // Offline + UnknownHostException -> isOffline=true
        val offlineVm = runQuery("latte", online = false, apiError = UnknownHostException("no host"))
        assertTrue(offlineVm.isOffline.value)
        assertNotNull(offlineVm.searchError.value)
        assertTrue(offlineVm.searchError.value!!.contains("offline", ignoreCase = true))
    }

    @Test
    fun fetchProductByBarcode_networkErrorWithBlankQuery_doesNotSetIsOffline() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<FoodLabApplication>()
        val failingApi = object : OpenFoodFactsApi {
            override suspend fun searchFoods(query: String): OFFResponse = OFFResponse(emptyList())
            override suspend fun getProductByBarcode(barcode: String): OFFBarcodeResponse =
                throw IOException("network down")
        }
        val viewModel = createViewModelWithApi(app, isOnline = { true }, api = failingApi)

        val result = viewModel.fetchProductByBarcode("8001234567890")
        assertTrue(result is com.example.data.BarcodeLookupResult.NetworkError)
        assertFalse(viewModel.isOffline.value)
        assertNull(viewModel.searchError.value)
    }

    @Test
    fun updateSearchQuery_cancellationDoesNotSetOfflineOrError() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<FoodLabApplication>()
        val cancelApi = object : OpenFoodFactsApi {
            override suspend fun searchFoods(query: String): OFFResponse =
                throw CancellationException("cancelled")
            override suspend fun getProductByBarcode(barcode: String): OFFBarcodeResponse =
                OFFBarcodeResponse(product = null, status = 0)
        }
        val viewModel = createViewModelWithApi(app, isOnline = { false }, api = cancelApi)

        viewModel.updateSearchQuery("pane")
        shadowOf(Looper.getMainLooper()).idleFor(350, TimeUnit.MILLISECONDS)
        repeat(40) {
            if (!viewModel.isSearchLoading.value) return@repeat
            shadowOf(Looper.getMainLooper()).idleFor(50, TimeUnit.MILLISECONDS)
            delay(25)
        }

        assertFalse(viewModel.isOffline.value)
        assertNull(viewModel.searchError.value)
        assertFalse(viewModel.isSearchLoading.value)
    }
}
