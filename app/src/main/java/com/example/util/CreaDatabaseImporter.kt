package com.example.util

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.util.Log
import com.example.data.AppDatabase
import com.example.data.FoodItem
import com.example.data.FoodPortion
import com.example.data.Repository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.BufferedInputStream
import java.io.File
import java.util.Locale
import java.util.zip.GZIPInputStream

object CreaDatabaseImporter {
    private const val TAG = "CreaDatabaseImporter"
    internal const val IMPORT_PREFS_NAME = "foodlab_import_prefs"
    private const val LEGACY_PREFS_NAME = "foodlab_prefs"
    internal const val PREF_KEY_MASTER_IMPORTED = "foodlab_master_dataset_v5"
    internal const val PREF_KEY_CREA_IMPORTED = "crea_imported_v3_enhanced"
    private val importMutex = Mutex()

    suspend fun <T> runExclusive(block: suspend () -> T): T = importMutex.withLock { block() }

    suspend fun importIfNeeded(context: Context, repository: Repository) {
        withContext(Dispatchers.IO) {
            runExclusive {
                importIfNeededUnlocked(context, repository)
            }
        }
    }

    internal suspend fun importIfNeededUnlocked(context: Context, repository: Repository) {
            val prefs = context.getSharedPreferences(IMPORT_PREFS_NAME, Context.MODE_PRIVATE)
            if (prefs.getBoolean(PREF_KEY_MASTER_IMPORTED, false)) {
                Log.d(TAG, "Master Italian food dataset already imported.")
                return
            }
            val legacyPrefs = context.getSharedPreferences(LEGACY_PREFS_NAME, Context.MODE_PRIVATE)
            if (!prefs.contains(PREF_KEY_MASTER_IMPORTED) && legacyPrefs.getBoolean(PREF_KEY_MASTER_IMPORTED, false)) {
                prefs.edit()
                    .putBoolean(PREF_KEY_MASTER_IMPORTED, true)
                    .putBoolean(PREF_KEY_CREA_IMPORTED, legacyPrefs.getBoolean(PREF_KEY_CREA_IMPORTED, true))
                    .commit()
                Log.d(TAG, "Master Italian food dataset already imported.")
                return
            } else if (!prefs.contains(PREF_KEY_CREA_IMPORTED) && legacyPrefs.getBoolean(PREF_KEY_CREA_IMPORTED, false)) {
                prefs.edit()
                    .putBoolean(PREF_KEY_CREA_IMPORTED, true)
                    .commit()
            }

            // Check if master DB exists in assets.
            // Note: AAPT2 strips ".gz" and decompresses gzipped assets into "foodlab_master.db".
            val dataAssets = try {
                context.assets.list("data").orEmpty()
            } catch (e: Exception) {
                emptyArray()
            }
            val masterAssetName = when {
                dataAssets.contains("foodlab_master.db") -> "foodlab_master.db"
                dataAssets.contains("foodlab_master.db.gz") -> "foodlab_master.db.gz"
                else -> null
            }

            if (masterAssetName != null) {
                val tempDbFile = File(context.cacheDir, "foodlab_master_temp.db")
                try {
                    Log.i(TAG, "Importing master Italian dataset from assets/data/$masterAssetName...")
                    if (tempDbFile.exists()) tempDbFile.delete()

                    val buffer = ByteArray(64 * 1024)
                    context.assets.open("data/$masterAssetName").use { rawIn ->
                        val bufferedIn = BufferedInputStream(rawIn, 64 * 1024)
                        bufferedIn.mark(2)
                        val b0 = bufferedIn.read()
                        val b1 = bufferedIn.read()
                        bufferedIn.reset()
                        val isGzip = (b0 == 0x1f && b1 == 0x8b)
                        val inputStream = if (isGzip) GZIPInputStream(bufferedIn) else bufferedIn
                        inputStream.use { sourceIn ->
                            tempDbFile.outputStream().use { fileOut ->
                                var bytesRead: Int
                                while (sourceIn.read(buffer).also { bytesRead = it } != -1) {
                                    fileOut.write(buffer, 0, bytesRead)
                                }
                            }
                        }
                    }

                    val appDb = AppDatabase.getDatabase(context)
                    var committed = false
                    var importedCount = 0L

                    // Read from a separate read-only SQLiteDatabase and bulk-insert via compiled statements
                    // inside Room's transaction. Avoids ATTACH/DETACH on Room's WAL connection, which breaks
                    // Room's temp table `room_table_modification_log` on Android 15 (Room 2.7.0).
                    val masterDb = SQLiteDatabase.openDatabase(
                        tempDbFile.absolutePath,
                        null,
                        SQLiteDatabase.OPEN_READONLY
                    )
                    try {
                        appDb.runInTransaction {
                            val db = appDb.openHelper.writableDatabase
                            val foodIdOffset = db.query("SELECT COALESCE(MAX(id), 0) FROM foods").use { cursor ->
                                if (cursor.moveToFirst()) cursor.getLong(0) else 0L
                            }
                            val portionIdOffset = db.query("SELECT COALESCE(MAX(id), 0) FROM food_portions").use { cursor ->
                                if (cursor.moveToFirst()) cursor.getLong(0) else 0L
                            }

                            val insertFoodStmt = db.compileStatement(
                                """
                                INSERT OR IGNORE INTO foods (
                                    id, name, brand, caloriesPer100g, proteinPer100g, carbsPer100g, fatPer100g,
                                    defaultServingSize, isFavorite, useCount, barcode, isUserCreated
                                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 0, 0, ?, 0)
                                """.trimIndent()
                            )
                            try {
                                masterDb.rawQuery(
                                    """
                                    SELECT id, name, brand, caloriesPer100g, proteinPer100g, carbsPer100g, fatPer100g,
                                           defaultServingSize, barcode
                                    FROM foods
                                    """.trimIndent(),
                                    null
                                ).use { cursor ->
                                    while (cursor.moveToNext()) {
                                        insertFoodStmt.clearBindings()
                                        insertFoodStmt.bindLong(1, cursor.getLong(0) + foodIdOffset)
                                        if (cursor.isNull(1)) insertFoodStmt.bindString(2, "") else insertFoodStmt.bindString(2, cursor.getString(1))
                                        if (cursor.isNull(2)) insertFoodStmt.bindString(3, "") else insertFoodStmt.bindString(3, cursor.getString(2))
                                        insertFoodStmt.bindLong(4, cursor.getLong(3))
                                        insertFoodStmt.bindDouble(5, cursor.getDouble(4))
                                        insertFoodStmt.bindDouble(6, cursor.getDouble(5))
                                        insertFoodStmt.bindDouble(7, cursor.getDouble(6))
                                        insertFoodStmt.bindLong(8, cursor.getLong(7))
                                        if (cursor.isNull(8)) insertFoodStmt.bindString(9, "") else insertFoodStmt.bindString(9, cursor.getString(8))
                                        insertFoodStmt.executeInsert()
                                    }
                                }
                            } finally {
                                insertFoodStmt.close()
                            }

                            val insertPortionStmt = db.compileStatement(
                                """
                                INSERT OR IGNORE INTO food_portions (id, foodId, name, weightGrams)
                                VALUES (?, ?, ?, ?)
                                """.trimIndent()
                            )
                            try {
                                masterDb.rawQuery(
                                    "SELECT id, foodId, name, weightGrams FROM food_portions",
                                    null
                                ).use { cursor ->
                                    while (cursor.moveToNext()) {
                                        insertPortionStmt.clearBindings()
                                        insertPortionStmt.bindLong(1, cursor.getLong(0) + portionIdOffset)
                                        insertPortionStmt.bindLong(2, cursor.getLong(1) + foodIdOffset)
                                        if (cursor.isNull(2)) insertPortionStmt.bindString(3, "") else insertPortionStmt.bindString(3, cursor.getString(2))
                                        insertPortionStmt.bindDouble(4, cursor.getDouble(3))
                                        insertPortionStmt.executeInsert()
                                    }
                                }
                            } finally {
                                insertPortionStmt.close()
                            }

                            importedCount = db.query("SELECT COUNT(*) FROM foods").use { cursor ->
                                if (cursor.moveToFirst()) cursor.getLong(0) else 0L
                            }
                            committed = true
                        }
                    } finally {
                        try {
                            masterDb.close()
                        } catch (e: Exception) {
                            Log.w(TAG, "Error closing masterDb", e)
                        }
                    }

                    if (committed) {
                        // Raw writableDatabase inserts bypass Room DAO hooks; notify observers after commit.
                        appDb.invalidationTracker.refreshVersionsAsync()
                        val saved = prefs.edit()
                            .putBoolean(PREF_KEY_MASTER_IMPORTED, true)
                            .putBoolean(PREF_KEY_CREA_IMPORTED, true)
                            .commit()
                        if (!saved) {
                            Log.w(TAG, "Failed to synchronously commit master import completion flag.")
                        }
                        Log.i(TAG, "Master Italian food dataset successfully imported into Room! totalFoods=$importedCount")
                        return
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "Failed importing $masterAssetName; skipping JSON fallback to avoid duplicate rows on retry.", e)
                } finally {
                    if (tempDbFile.exists()) tempDbFile.delete()
                }
                // Master asset is bundled; do not run crea_foods.json fallback with PREF_KEY_MASTER_IMPORTED=false
                // so a transient failure retries cleanly on the next launch without duplicating rows.
                return
            }

            // Fallback for minimal test environments or when master asset is omitted
            if (prefs.getBoolean(PREF_KEY_CREA_IMPORTED, false)) {
                Log.d(TAG, "Enhanced CREA/Chains/Scientific dataset already imported.")
                return
            }

            try {
                Log.d(TAG, "Starting food dataset import from minified assets...")
                val jsonString = context.assets.open("data/crea_foods.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
                val jsonArray = JSONArray(jsonString)

                // Query existing foods to prevent duplicate entries across version upgrades
                val existingNames = try {
                    repository.getAllFoodNames().mapTo(HashSet()) { it.trim().lowercase(Locale.ROOT) }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    emptySet()
                }

                val foodList = mutableListOf<FoodItem>()
                val portionGramsMap = mutableMapOf<Int, Pair<Int, String?>>()

                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val name = (if (obj.has("n")) obj.optString("n") else obj.optString("name", "")).trim()
                    val category = (if (obj.has("c")) obj.optString("c") else obj.optString("category", "CREA Italia")).trim()
                    val kcal = if (obj.has("k")) obj.optInt("k", 0) else obj.optInt("kcal", 0)
                    val protein = (if (obj.has("p")) obj.optDouble("p", 0.0) else obj.optDouble("protein", 0.0)).toFloat()
                    val carbs = (if (obj.has("cb")) obj.optDouble("cb", 0.0) else obj.optDouble("carbs", 0.0)).toFloat()
                    val fat = (if (obj.has("f")) obj.optDouble("f", 0.0) else obj.optDouble("fat", 0.0)).toFloat()
                    val portion = if (obj.has("pt")) obj.optInt("pt", 100) else obj.optInt("portion", 100)
                    val portionName = if (obj.has("pn")) obj.optString("pn").trim().ifEmpty { null } else null
                    val barcode = (if (obj.has("b")) obj.optString("b") else obj.optString("barcode", "")).trim()

                    if (name.isNotEmpty() && kcal > 0) {
                        val normName = name.lowercase(Locale.ROOT)
                        if (normName in existingNames) {
                            continue
                        }

                        val food = FoodItem(
                            name = name,
                            brand = category.ifEmpty { "CREA Italia" },
                            caloriesPer100g = kcal,
                            proteinPer100g = protein.coerceIn(0f, 100f),
                            carbsPer100g = carbs.coerceIn(0f, 100f),
                            fatPer100g = fat.coerceIn(0f, 100f),
                            defaultServingSize = if (portion > 0) portion else 100,
                            barcode = barcode
                        )
                        val index = foodList.size
                        foodList.add(food)
                        if (portion > 0 && (portion != 100 || portionName != null)) {
                            portionGramsMap[index] = Pair(portion, portionName)
                        }
                    }
                }

                if (foodList.isNotEmpty()) {
                    val insertedIds = repository.insertInitialFoods(foodList)
                    val portions = mutableListOf<FoodPortion>()
                    portionGramsMap.forEach { (index, portionData) ->
                        val foodId = insertedIds.getOrNull(index)?.toInt() ?: 0
                        if (foodId > 0) {
                            val (grams, customName) = portionData
                            val pName = customName ?: "Porzione (${grams}g)"
                            portions.add(
                                FoodPortion(
                                    foodId = foodId,
                                    name = pName,
                                    weightGrams = grams.toFloat()
                                )
                            )
                        }
                    }
                    if (portions.isNotEmpty()) {
                        repository.insertPortions(portions)
                    }
                }

                val saved = prefs.edit().putBoolean(PREF_KEY_CREA_IMPORTED, true).commit()
                if (!saved) {
                    Log.w(TAG, "Failed to synchronously commit CREA import completion flag.")
                }
                Log.i(TAG, "Successfully imported ${foodList.size} new foods into Room database!")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to import food dataset", e)
            }
    }
}
