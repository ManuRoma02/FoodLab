package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.StatFs
import android.provider.Settings
import android.util.Log
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.example.FoodLabApplication
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

data class OtaUpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val changelog: String,
    val releaseDate: String = "",
    val forceUpdate: Boolean = false,
    val isUpdateAvailable: Boolean = false,
    val sha256: String = ""
)

sealed interface OtaUpdateState {
    object Idle : OtaUpdateState
    object Checking : OtaUpdateState
    data class UpdateAvailable(val info: OtaUpdateInfo) : OtaUpdateState
    object UpToDate : OtaUpdateState
    data class Downloading(val progress: Float, val downloadedBytes: Long, val totalBytes: Long) : OtaUpdateState
    data class ReadyToInstall(val apkFile: File, val info: OtaUpdateInfo) : OtaUpdateState
    data class Error(val message: String) : OtaUpdateState
}

class OtaUpdateManager(
    private val client: OkHttpClient = defaultClient()
) {
    private val usesDefaultClient = client === sharedDefaultClient
    private val downloadMutex = Mutex()
    private val _state = MutableStateFlow<OtaUpdateState>(OtaUpdateState.Idle)
    val state: StateFlow<OtaUpdateState> = _state.asStateFlow()

    private val otaScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile
    private var activeCheckJob: Job? = null
    @Volatile
    private var activeDownloadJob: Job? = null

    fun startCheckForUpdates(
        currentCode: Int = BuildConfig.VERSION_CODE,
        currentName: String = BuildConfig.VERSION_NAME,
        manifestUrl: String = DEFAULT_MANIFEST_URL
    ): Job = synchronized(this) {
        if (activeDownloadJob?.isActive == true) {
            return@synchronized Job().apply { complete() }
        }
        activeCheckJob?.takeIf { it.isActive }?.let { return@synchronized it }
        lateinit var job: Job
        job = otaScope.launch {
            try {
                checkForUpdates(currentCode, currentName, manifestUrl)
            } finally {
                if (activeCheckJob === job) {
                    activeCheckJob = null
                }
            }
        }
        activeCheckJob = job
        job
    }

    fun startDownloadUpdate(
        context: Context,
        info: OtaUpdateInfo,
        onProgress: ((Float, Long, Long) -> Unit)? = null
    ): Job = synchronized(this) {
        activeDownloadJob?.takeIf { it.isActive }?.let { return@synchronized it }
        activeCheckJob?.cancel()
        activeCheckJob = null
        val appContext = context.applicationContext ?: context
        lateinit var job: Job
        job = otaScope.launch {
            try {
                downloadUpdate(appContext, info, onProgress)
            } finally {
                if (activeDownloadJob === job) {
                    activeDownloadJob = null
                }
            }
        }
        activeDownloadJob = job
        job
    }

    fun isDownloadActive(): Boolean = activeDownloadJob?.isActive == true

    companion object {
        private const val TAG = "OtaUpdateManager"
        private const val MAX_APK_BYTES = 250L * 1024L * 1024L
        private const val CHECK_CALL_TIMEOUT_SECONDS = 20L
        private const val DOWNLOAD_CALL_TIMEOUT_SECONDS = 5L * 60L
        private const val USER_AGENT = "FoodLab/${BuildConfig.VERSION_NAME} Android (https://github.com/ManuRoma02/FoodLab)"
        const val DEFAULT_MANIFEST_URL = "https://raw.githubusercontent.com/ManuRoma02/FoodLab/main/app-update.json"
        const val GITHUB_RELEASES_URL = "https://api.github.com/repos/ManuRoma02/FoodLab/releases/latest"
        private val VERSION_CODE_REGEX = Regex("""(?:versionCode[:=]|Build)\s*(\d+)""", RegexOption.IGNORE_CASE)
        private val SHA256_EXTRACT_REGEX = Regex("""(?:sha256[:=]|SHA-256:\s*)([a-fA-F0-9]{64})""", RegexOption.IGNORE_CASE)
        private val SHA256_VALID_REGEX = Regex("^[a-fA-F0-9]{64}$")

        private val sharedDefaultClient: OkHttpClient by lazy {
            OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .callTimeout(DOWNLOAD_CALL_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build()
        }

        @Volatile
        private var instance: OtaUpdateManager? = null

        fun getInstance(): OtaUpdateManager =
            instance ?: synchronized(this) {
                instance ?: OtaUpdateManager().also { instance = it }
            }

        fun defaultClient(): OkHttpClient = sharedDefaultClient
    }

    private fun resolveClient(context: Context? = null, callTimeoutSeconds: Long? = null): OkHttpClient {
        val base = if (usesDefaultClient) {
            (context?.applicationContext as? FoodLabApplication)?.sharedOkHttpClient ?: client
        } else {
            client
        }
        return if (callTimeoutSeconds != null) {
            base.newBuilder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .callTimeout(callTimeoutSeconds, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build()
        } else {
            base
        }
    }

    suspend fun checkForUpdates(
        currentCode: Int = BuildConfig.VERSION_CODE,
        currentName: String = BuildConfig.VERSION_NAME,
        manifestUrl: String = DEFAULT_MANIFEST_URL
    ): Result<OtaUpdateInfo> = withContext(Dispatchers.IO) {
        if (activeDownloadJob?.isActive == true || _state.value is OtaUpdateState.Downloading) {
            return@withContext Result.failure(IllegalStateException("Download aggiornamento già in corso"))
        }
        _state.value = OtaUpdateState.Checking
        try {
            val info = fetchManifest(manifestUrl) ?: fetchFromGitHubReleases()
            if (activeDownloadJob?.isActive == true || _state.value is OtaUpdateState.Downloading) {
                return@withContext Result.failure(IllegalStateException("Download aggiornamento già in corso"))
            }
            if (info == null) {
                val err = "Impossibile reperire informazioni sulla nuova versione"
                _state.value = OtaUpdateState.Error(err)
                return@withContext Result.failure(Exception(err))
            }

            val isAvailable = info.versionCode > currentCode
            val resultInfo = info.copy(isUpdateAvailable = isAvailable)

            if (isAvailable) {
                _state.value = OtaUpdateState.UpdateAvailable(resultInfo)
            } else {
                _state.value = OtaUpdateState.UpToDate
            }
            Result.success(resultInfo)
        } catch (e: CancellationException) {
            if (_state.value is OtaUpdateState.Checking) {
                _state.value = OtaUpdateState.Idle
            }
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Error checking for updates", e)
            if (activeDownloadJob?.isActive != true && _state.value !is OtaUpdateState.Downloading) {
                _state.value = OtaUpdateState.Error("Errore durante il controllo aggiornamenti. Riprova.")
            }
            Result.failure(e)
        }
    }

    private fun fetchManifest(url: String): OtaUpdateInfo? {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENT)
                .build()
            resolveClient(callTimeoutSeconds = CHECK_CALL_TIMEOUT_SECONDS).newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val body = resp.body?.string() ?: return null
                val json = JSONObject(body)
                val versionCode = json.optInt("versionCode", 0)
                val apkUrl = json.optString("apkUrl", "").trim()
                if (versionCode <= 0 || apkUrl.isBlank()) {
                    Log.w(TAG, "Invalid manifest payload: versionCode=$versionCode, apkUrl blank=${apkUrl.isBlank()}")
                    return null
                }
                OtaUpdateInfo(
                    versionCode = versionCode,
                    versionName = json.optString("versionName", ""),
                    apkUrl = apkUrl,
                    changelog = json.optString("changelog", "Miglioramenti generali e correzioni di bug."),
                    releaseDate = json.optString("releaseDate", ""),
                    forceUpdate = json.optBoolean("forceUpdate", false),
                    sha256 = json.optString("sha256", "").trim()
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Failed to fetch from primary manifest: ${e.message}")
            null
        }
    }

    private fun fetchFromGitHubReleases(): OtaUpdateInfo? {
        return try {
            val req = Request.Builder()
                .url(GITHUB_RELEASES_URL)
                .header("Accept", "application/vnd.github.v3+json")
                .header("User-Agent", USER_AGENT)
                .build()
            resolveClient(callTimeoutSeconds = CHECK_CALL_TIMEOUT_SECONDS).newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val body = resp.body?.string() ?: return null
                val json = JSONObject(body)
                val tagName = json.optString("tag_name", "").removePrefix("v")
                val changelog = json.optString("body", "Nuovo aggiornamento disponibile.")
                val assets = json.optJSONArray("assets")
                var apkDownloadUrl = ""
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.getJSONObject(i)
                        val name = asset.optString("name", "")
                        if (name.endsWith(".apk")) {
                            apkDownloadUrl = asset.optString("browser_download_url", "")
                            break
                        }
                    }
                }
                val codeMatch = VERSION_CODE_REGEX.find(changelog)
                val code = codeMatch?.groupValues?.get(1)?.toIntOrNull()
                    ?: tagName.substringAfterLast(".").toIntOrNull()
                    ?: 0
                val sha256Match = SHA256_EXTRACT_REGEX.find(changelog)
                val sha256 = sha256Match?.groupValues?.get(1)?.trim() ?: ""
                if (apkDownloadUrl.isNotBlank() && code > 0 && SHA256_VALID_REGEX.matches(sha256)) {
                    OtaUpdateInfo(
                        versionCode = code,
                        versionName = tagName,
                        apkUrl = apkDownloadUrl,
                        changelog = changelog,
                        sha256 = sha256
                    )
                } else {
                    Log.w(TAG, "Skipping GitHub release: missing APK URL, valid versionCode, or SHA-256")
                    null
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Failed to fetch from GitHub Releases: ${e.message}")
            null
        }
    }

    suspend fun downloadUpdate(
        context: Context,
        info: OtaUpdateInfo,
        onProgress: ((Float, Long, Long) -> Unit)? = null
    ): Result<File> = withContext(Dispatchers.IO) {
        downloadMutex.withLock {
        val previousState = _state.value
        _state.value = OtaUpdateState.Downloading(0f, 0L, 0L)
        // 1. Sanitize version name against path traversal (CWE-22)
        val cleanVersionName = info.versionName.filter { it.isLetterOrDigit() || it == '.' || it == '-' }
        if (cleanVersionName.isBlank() || info.versionName.contains('/') || info.versionName.contains('\\') || info.versionName.contains("..")) {
            val err = "Nome versione non valido o potenziale percorso non sicuro: ${info.versionName}"
            _state.value = OtaUpdateState.Error(err)
            return@withLock Result.failure(SecurityException(err))
        }

        // 2. Enforce secure HTTPS download scheme (CWE-319)
        val parsedUri = Uri.parse(info.apkUrl)
        if (parsedUri.scheme?.lowercase() != "https") {
            val err = "URL di download non sicuro (richiesto HTTPS): ${info.apkUrl}"
            _state.value = OtaUpdateState.Error(err)
            return@withLock Result.failure(SecurityException(err))
        }

        val updatesDir = File(context.cacheDir, "ota_updates").apply { mkdirs() }
        val destination = File(updatesDir, "FoodLab_v$cleanVersionName.apk")
        val tempDestination = File(updatesDir, "FoodLab_v$cleanVersionName.apk.tmp")

        try {
            val req = Request.Builder()
                .url(info.apkUrl)
                .header("User-Agent", USER_AGENT)
                .build()
            val downloadClient = resolveClient(
                context = context,
                callTimeoutSeconds = if (usesDefaultClient) DOWNLOAD_CALL_TIMEOUT_SECONDS else null
            )
            downloadClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    val err = "Download fallito (HTTP ${resp.code})"
                    _state.value = OtaUpdateState.Error(err)
                    return@withLock Result.failure(Exception(err))
                }

                val body = resp.body ?: throw IllegalStateException("Corpo della risposta nullo")
                val totalBytes = body.contentLength()
                if (totalBytes > MAX_APK_BYTES) {
                    val err = "File aggiornamento troppo grande"
                    _state.value = OtaUpdateState.Error(err)
                    return@withLock Result.failure(IOException(err))
                }
                if (totalBytes > 0) {
                    val availableBytes = try {
                        StatFs(updatesDir.absolutePath).availableBytes
                    } catch (_: Exception) {
                        0L
                    }
                    if (availableBytes in 1 until totalBytes) {
                        val err = "Spazio insufficiente in memoria cache per scaricare l'aggiornamento"
                        _state.value = OtaUpdateState.Error(err)
                        return@withLock Result.failure(IOException(err))
                    }
                }

                var downloadedBytes = 0L
                var lastProgressPct = -1

                body.byteStream().use { input ->
                    FileOutputStream(tempDestination).use { output ->
                        val buffer = ByteArray(32 * 1024)
                        var read: Int
                        while (input.read(buffer).also { read = it } != -1) {
                            coroutineContext.ensureActive()
                            downloadedBytes += read
                            if (downloadedBytes > MAX_APK_BYTES) {
                                throw IOException("File aggiornamento troppo grande")
                            }
                            output.write(buffer, 0, read)
                            val progress = if (totalBytes > 0) downloadedBytes.toFloat() / totalBytes else 0f
                            val currentPct = (progress * 100).toInt()
                            if (currentPct != lastProgressPct || (totalBytes > 0 && downloadedBytes == totalBytes)) {
                                lastProgressPct = currentPct
                                _state.value = OtaUpdateState.Downloading(progress, downloadedBytes, totalBytes)
                                onProgress?.invoke(progress, downloadedBytes, totalBytes)
                            }
                        }
                        output.flush()
                    }
                }

                if (totalBytes > 0 && downloadedBytes != totalBytes) {
                    throw IOException("Download incompleto")
                }
            }

            // 3. Mandatory SHA-256 integrity verification (CWE-494)
            if (info.sha256.isBlank() || !SHA256_VALID_REGEX.matches(info.sha256)) {
                try { if (tempDestination.exists()) tempDestination.delete() } catch (_: Exception) {}
                val err = "Verifica integrità fallita: checksum SHA-256 mancante o non valido"
                _state.value = OtaUpdateState.Error(err)
                return@withLock Result.failure(SecurityException(err))
            }

            val computedHashBytes = calculateSha256Bytes(tempDestination)
            val expectedHashBytes = hexToBytes(info.sha256)
            if (!MessageDigest.isEqual(computedHashBytes, expectedHashBytes)) {
                try { tempDestination.delete() } catch (_: Exception) {}
                val err = "Verifica integrità fallita: SHA-256 non corrispondente"
                _state.value = OtaUpdateState.Error(err)
                return@withLock Result.failure(SecurityException(err))
            }

            moveTempApkToDestination(tempDestination, destination)

            // Cleanup older APKs and orphaned .apk.tmp files only after the new APK is safely in place
            cleanupStaleFiles(updatesDir, destination, tempDestination)

            _state.value = OtaUpdateState.ReadyToInstall(destination, info)
            Result.success(destination)
        } catch (e: CancellationException) {
            try {
                if (tempDestination.exists()) tempDestination.delete()
            } catch (_: Exception) {}
            if (_state.value is OtaUpdateState.Downloading) {
                _state.value = if (previousState is OtaUpdateState.UpdateAvailable) {
                    previousState
                } else {
                    OtaUpdateState.Idle
                }
            }
            throw e
        } catch (e: Exception) {
            try {
                if (tempDestination.exists()) tempDestination.delete()
            } catch (_: Exception) {}
            Log.e(TAG, "Error downloading APK", e)
            val userMessage = when (e) {
                is SecurityException -> e.message ?: "Verifica di sicurezza dell'aggiornamento fallita"
                is java.net.SocketTimeoutException -> "Download scaduto. Riprova con una connessione più stabile."
                else -> "Errore durante il download dell'aggiornamento. Riprova."
            }
            _state.value = OtaUpdateState.Error(userMessage)
            Result.failure(e)
        }
        }
    }

    fun installUpdate(context: Context, apkFile: File): Result<Unit> {
        return try {
            val updatesDir = File(context.cacheDir, "ota_updates")
            val canonicalDir = updatesDir.canonicalPath + File.separator
            val canonicalApk = apkFile.canonicalPath
            if (!apkFile.exists() || apkFile.length() <= 0L) {
                val err = "File APK non trovato o vuoto in memoria cache"
                _state.value = OtaUpdateState.Error(err)
                return Result.failure(Exception(err))
            }
            if (!canonicalApk.startsWith(canonicalDir)) {
                val err = "Percorso file APK non valido"
                _state.value = OtaUpdateState.Error(err)
                return Result.failure(SecurityException(err))
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (!context.packageManager.canRequestPackageInstalls()) {
                    val manageIntent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                        data = Uri.parse("package:${context.packageName}")
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(manageIntent)
                    return Result.success(Unit)
                }
            }

            val authority = "${context.packageName}.provider"
            val uri = FileProvider.getUriForFile(context, authority, apkFile)

            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error launching package installer", e)
            _state.value = OtaUpdateState.Error("Impossibile avviare l'installazione dell'aggiornamento.")
            Result.failure(e)
        }
    }

    fun resetState() {
        _state.value = OtaUpdateState.Idle
    }

    internal fun cleanupStaleFiles(
        updatesDir: File,
        destination: File,
        tempDestination: File? = null
    ) {
        updatesDir.listFiles()?.filter {
            (it.name.endsWith(".apk") || it.name.endsWith(".apk.tmp")) &&
                it.name != destination.name &&
                (tempDestination == null || it.name != tempDestination.name)
        }?.forEach {
            try { it.delete() } catch (_: Exception) {}
        }
    }

    internal fun moveTempApkToDestination(
        tempFile: File,
        destination: File,
        renameAction: (File, File) -> Boolean = { src, dst -> src.renameTo(dst) }
    ) {
        if (!tempFile.exists()) {
            throw IOException("File temporaneo APK mancante dopo il download")
        }
        if (destination.exists() && !destination.delete()) {
            Log.w(TAG, "Unable to delete previous APK before replacing: ${destination.name}")
        }
        if (renameAction(tempFile, destination)) {
            return
        }
        try {
            tempFile.copyTo(destination, overwrite = true)
            if (!destination.exists() || destination.length() != tempFile.length()) {
                throw IOException("Dimensione file APK copiato non corrispondente")
            }
            if (!tempFile.delete()) {
                Log.w(TAG, "Unable to delete temporary APK after copy fallback: ${tempFile.name}")
            }
        } catch (e: Exception) {
            try { if (tempFile.exists()) tempFile.delete() } catch (_: Exception) {}
            try { if (destination.exists()) destination.delete() } catch (_: Exception) {}
            throw IOException("Impossibile finalizzare il file APK scaricato", e)
        }
    }

    private fun calculateSha256Bytes(file: File): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(32 * 1024)
            var bytesRead: Int
            while (input.read(buffer).also { bytesRead = it } != -1) {
                digest.update(buffer, 0, bytesRead)
            }
        }
        return digest.digest()
    }

    private fun hexToBytes(hex: String): ByteArray {
        val result = ByteArray(hex.length / 2)
        for (i in result.indices) {
            val hi = Character.digit(hex[i * 2], 16)
            val lo = Character.digit(hex[i * 2 + 1], 16)
            result[i] = ((hi shl 4) or lo).toByte()
        }
        return result
    }
}
