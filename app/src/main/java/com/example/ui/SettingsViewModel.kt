package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.core.content.edit
import com.example.FoodLabApplication
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.util.CreaDatabaseImporter
import com.example.util.PreferencesManager
import com.example.util.NotificationScheduler
import com.example.util.StepCounterStore

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as FoodLabApplication).repository
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val allTargets: StateFlow<List<DailyTarget>> = repository.getTargetsForDates(
        listOf("FIXED", "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY")
    )
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateDailyTarget(dateString: String, calories: Int, protein: Int, carbs: Int, fat: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertTarget(DailyTarget(dateString, calories, protein, carbs, fat))
            com.example.util.WidgetUpdater.updateAllWidgets(getApplication())
            _messages.tryEmit("Obiettivi salvati.")
        }
    }

    fun wipeAllData() {
        viewModelScope.launch {
            val otaBusy = com.example.util.OtaUpdateManager.getInstance().isDownloadActive()
            withContext(Dispatchers.IO) {
                val context = getApplication<Application>()
                CreaDatabaseImporter.runExclusive {
                    repository.wipeAllLocalData()
                    PreferencesManager.getInstance(context).reset(commitSync = true)
                    StepCounterStore.clear(context)
                    context.getSharedPreferences(CreaDatabaseImporter.IMPORT_PREFS_NAME, android.content.Context.MODE_PRIVATE)
                        .edit(commit = true) { clear() }
                    context.getSharedPreferences("rpg_prefs", android.content.Context.MODE_PRIVATE)
                        .edit(commit = true) { clear() }
                    context.getSharedPreferences("sound_prefs", android.content.Context.MODE_PRIVATE)
                        .edit(commit = true) { clear() }
                    val dirsToClean = if (otaBusy) listOf("exports") else listOf("exports", "ota_updates")
                    dirsToClean.forEach { dirName ->
                        val dir = java.io.File(context.cacheDir, dirName)
                        if (dir.exists()) {
                            dir.deleteRecursively()
                        }
                    }
                    NotificationScheduler.scheduleReminders(context, false)
                    try {
                        CreaDatabaseImporter.importIfNeededUnlocked(context, repository)
                        repository.ensureDefaultFoodsSeeded()
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        android.util.Log.w("SettingsViewModel", "Failed to re-seed catalog after wipe", e)
                    }
                    com.example.util.WidgetUpdater.updateAllWidgets(context)
                }
            }
            _messages.tryEmit(
                if (otaBusy) "Dati locali eliminati (download aggiornamento in corso preservato)."
                else "Tutti i dati locali di FoodLab sono stati eliminati."
            )
        }
    }

    fun exportData(context: android.content.Context) {
        viewModelScope.launch {
            try {
                val file = withContext(Dispatchers.IO) {
                    val meals = repository.getAllMeals().first()
                    val weights = repository.allWeights.first()
                    val csvBuilder = StringBuilder("Type,Date,ItemName,Value1,Value2,Value3,Value4\n")
                    weights.forEach { weight ->
                        csvBuilder.append("Weight,${weight.dateString},,${weight.weightKg},,,\n")
                    }
                    meals.forEach { meal ->
                        csvBuilder.append("Meal,${meal.dateString},${csvEscape(meal.foodName)},${meal.calories},${meal.protein},${meal.carbs},${meal.fat}\n")
                    }
                    val exportsDir = java.io.File(context.cacheDir, "exports").apply { mkdirs() }
                    java.io.File(exportsDir, "foodlab_export.csv").also { it.writeText(csvBuilder.toString()) }
                }
                
                val uri = androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
                val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                    type = "text/csv"
                    putExtra(android.content.Intent.EXTRA_SUBJECT, "Health Data Export")
                    putExtra(android.content.Intent.EXTRA_STREAM, uri)
                    addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooser = android.content.Intent.createChooser(shareIntent, "Export Data").apply {
                    addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
                _messages.tryEmit("Esportazione pronta da condividere.")
            } catch (e: Exception) {
                _messages.tryEmit("Esportazione non riuscita. Verifica lo spazio disponibile e riprova.")
            }
        }
    }

    fun exportUserCreatedFoods(context: android.content.Context) {
        viewModelScope.launch {
            try {
                val (count, jsonString, file) = withContext(Dispatchers.IO) {
                    val userFoods = repository.getUserCreatedFoodsWithPortions()
                    if (userFoods.isEmpty()) {
                        return@withContext Triple(0, "", null as java.io.File?)
                    }
                    val jsonArray = org.json.JSONArray()
                    for (item in userFoods) {
                        val obj = org.json.JSONObject().apply {
                            put("name", item.food.name)
                            put("brand", item.food.brand)
                            put("barcode", item.food.barcode)
                            put("caloriesPer100g", item.food.caloriesPer100g)
                            put("proteinPer100g", item.food.proteinPer100g.toDouble())
                            put("carbsPer100g", item.food.carbsPer100g.toDouble())
                            put("fatPer100g", item.food.fatPer100g.toDouble())
                            put("defaultServingSize", item.food.defaultServingSize)
                            if (item.portions.isNotEmpty()) {
                                val portionsArray = org.json.JSONArray()
                                item.portions.forEach { p ->
                                    portionsArray.put(org.json.JSONObject().apply {
                                        put("name", p.name)
                                        put("weightGrams", p.weightGrams.toDouble())
                                    })
                                }
                                put("portions", portionsArray)
                            }
                        }
                        jsonArray.put(obj)
                    }

                    val serialized = jsonArray.toString(2)
                    val exportsDir = java.io.File(context.cacheDir, "exports").apply { mkdirs() }
                    val outFile = java.io.File(exportsDir, "foodlab_user_foods.json").also {
                        it.writeText(serialized, Charsets.UTF_8)
                    }
                    Triple(userFoods.size, serialized, outFile)
                }
                if (count == 0 || file == null) {
                    _messages.tryEmit("Nessun alimento personalizzato o scansionato da esportare.")
                    return@launch
                }

                // Copy to Clipboard
                val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                if (clipboard != null) {
                    val clip = android.content.ClipData.newPlainText("FoodLab Custom Foods", jsonString)
                    clipboard.setPrimaryClip(clip)
                }

                val uri = androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
                val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                    type = "application/json"
                    putExtra(android.content.Intent.EXTRA_SUBJECT, "FoodLab Custom Foods Export")
                    putExtra(android.content.Intent.EXTRA_TEXT, jsonString)
                    putExtra(android.content.Intent.EXTRA_STREAM, uri)
                    addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooser = android.content.Intent.createChooser(shareIntent, "Esporta Alimenti Personalizzati").apply {
                    addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
                _messages.tryEmit("$count alimenti esportati e copiati negli appunti!")
            } catch (e: Exception) {
                _messages.tryEmit("Errore durante l'esportazione degli alimenti.")
            }
        }
    }

    private fun csvEscape(value: String): String {
        val sanitized = if (value.isNotEmpty() && value[0] in "=+-@\t\r") "'$value" else value
        return "\"${sanitized.replace("\"", "\"\"")}\""
    }
}
