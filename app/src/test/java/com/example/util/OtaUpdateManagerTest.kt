package com.example.util

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class OtaUpdateManagerTest {

    private fun createMockClient(statusCode: Int, jsonBody: String): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(statusCode)
                    .message(if (statusCode == 200) "OK" else "Error")
                    .body(jsonBody.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()
    }

    @Test
    fun testCheckForUpdates_whenRemoteIsHigher_returnsUpdateAvailable() = runTest {
        val json = """
            {
                "versionCode": 50,
                "versionName": "1.0.50",
                "apkUrl": "https://example.com/app.apk",
                "changelog": "Test update notes"
            }
        """.trimIndent()

        val manager = OtaUpdateManager(client = createMockClient(200, json))
        val result = manager.checkForUpdates(currentCode = 30, currentName = "1.0.30")

        assertTrue(result.isSuccess)
        val info = result.getOrNull()
        assertNotNull(info)
        assertEquals(50, info?.versionCode)
        assertEquals("1.0.50", info?.versionName)
        assertTrue(info?.isUpdateAvailable == true)

        val currentState = manager.state.value
        assertTrue("State should be UpdateAvailable", currentState is OtaUpdateState.UpdateAvailable)
    }

    @Test
    fun testCheckForUpdates_whenRemoteIsEqualOrLower_returnsUpToDate() = runTest {
        val json = """
            {
                "versionCode": 30,
                "versionName": "1.0.30",
                "apkUrl": "https://example.com/app.apk",
                "changelog": "No new features"
            }
        """.trimIndent()

        val manager = OtaUpdateManager(client = createMockClient(200, json))
        val result = manager.checkForUpdates(currentCode = 30, currentName = "1.0.30")

        assertTrue(result.isSuccess)
        val info = result.getOrNull()
        assertNotNull(info)
        assertFalse(info?.isUpdateAvailable == true)

        val currentState = manager.state.value
        assertEquals(OtaUpdateState.UpToDate, currentState)
    }

    @Test
    fun testCheckForUpdates_whenNetworkFails_setsErrorState() = runTest {
        val manager = OtaUpdateManager(client = createMockClient(500, "Server Error"))
        val result = manager.checkForUpdates(currentCode = 30)

        assertTrue(result.isFailure)
        val currentState = manager.state.value
        assertTrue("State should be Error", currentState is OtaUpdateState.Error)
    }

    @Test
    fun testResetState_setsStateToIdle() {
        val manager = OtaUpdateManager()
        manager.resetState()
        assertEquals(OtaUpdateState.Idle, manager.state.value)
    }

    @Test
    fun testDownloadUpdate_createsAtomicFileAndCleansUpStaleApks() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val updatesDir = File(context.cacheDir, "ota_updates").apply { mkdirs() }
        // Create an old stale APK
        val oldApk = File(updatesDir, "FoodLab_v1.0.10.apk").apply { writeText("old apk content") }
        assertTrue(oldApk.exists())

        val mockBytes = "mock apk binary payload".toByteArray()
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(mockBytes.toResponseBody("application/vnd.android.package-archive".toMediaType()))
                    .build()
            }
            .build()

        val manager = OtaUpdateManager(client = client)
        val info = OtaUpdateInfo(
            versionCode = 35,
            versionName = "1.0.35",
            apkUrl = "https://example.com/app-v1.0.35.apk",
            changelog = "Test new release",
            sha256 = "78eda42ba38a4ab03ca69c7bec6bc6406607579bda7f5bdf254540451add318f"
        )

        val result = manager.downloadUpdate(context, info)
        assertTrue(result.isSuccess)
        val downloadedFile = result.getOrNull()
        assertNotNull(downloadedFile)
        assertTrue(downloadedFile!!.exists())
        assertEquals("FoodLab_v1.0.35.apk", downloadedFile.name)
        // Verify temp file does not linger
        val tempFile = File(updatesDir, "FoodLab_v1.0.35.apk.tmp")
        assertFalse(tempFile.exists())
        // Verify stale APK was deleted
        assertFalse(oldApk.exists())
        // Verify state is ReadyToInstall
        val state = manager.state.value
        assertTrue("State should be ReadyToInstall", state is OtaUpdateState.ReadyToInstall)
    }

    @Test
    fun testInstallUpdate_whenFileDoesNotExist_returnsFailure() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = OtaUpdateManager()
        val nonExistentFile = File(context.cacheDir, "non_existent.apk")

        val result = manager.installUpdate(context, nonExistentFile)
        assertTrue(result.isFailure)
        assertTrue(manager.state.value is OtaUpdateState.Error)
    }

    @Test
    fun testDownloadUpdate_withMatchingSha256_succeeds() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val mockBytes = "mock apk binary payload".toByteArray()
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(mockBytes.toResponseBody("application/vnd.android.package-archive".toMediaType()))
                    .build()
            }
            .build()

        val manager = OtaUpdateManager(client = client)
        val info = OtaUpdateInfo(
            versionCode = 36,
            versionName = "1.0.36",
            apkUrl = "https://example.com/app-v1.0.36.apk",
            changelog = "Valid checksum",
            sha256 = "78eda42ba38a4ab03ca69c7bec6bc6406607579bda7f5bdf254540451add318f"
        )

        val result = manager.downloadUpdate(context, info)
        assertTrue(result.isSuccess)
        val file = result.getOrNull()
        assertNotNull(file)
        assertTrue(file!!.exists())
        assertEquals("FoodLab_v1.0.36.apk", file.name)
    }

    @Test
    fun testDownloadUpdate_withMismatchedSha256_failsAndDeletesTempFile() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val updatesDir = File(context.cacheDir, "ota_updates").apply { mkdirs() }
        val mockBytes = "mock apk binary payload".toByteArray()
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(mockBytes.toResponseBody("application/vnd.android.package-archive".toMediaType()))
                    .build()
            }
            .build()

        val manager = OtaUpdateManager(client = client)
        val info = OtaUpdateInfo(
            versionCode = 37,
            versionName = "1.0.37",
            apkUrl = "https://example.com/app-v1.0.37.apk",
            changelog = "Tampered release",
            sha256 = "0000000000000000000000000000000000000000000000000000000000000000"
        )

        val result = manager.downloadUpdate(context, info)
        assertTrue(result.isFailure)
        assertTrue("Exception should be SecurityException", result.exceptionOrNull() is SecurityException)
        val tempFile = File(updatesDir, "FoodLab_v1.0.37.apk.tmp")
        assertFalse("Temp APK should be deleted on checksum failure", tempFile.exists())
        val finalFile = File(updatesDir, "FoodLab_v1.0.37.apk")
        assertFalse("Final APK should not be created on checksum failure", finalFile.exists())
        assertTrue(manager.state.value is OtaUpdateState.Error)
    }

    @Test
    fun testDownloadUpdate_withMissingSha256_failsWithSecurityException() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val mockBytes = "mock apk binary payload".toByteArray()
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(mockBytes.toResponseBody("application/vnd.android.package-archive".toMediaType()))
                    .build()
            }
            .build()

        val manager = OtaUpdateManager(client = client)
        val info = OtaUpdateInfo(
            versionCode = 38,
            versionName = "1.0.38",
            apkUrl = "https://example.com/app-v1.0.38.apk",
            changelog = "Missing checksum release",
            sha256 = ""
        )

        val result = manager.downloadUpdate(context, info)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is SecurityException)
        assertTrue(manager.state.value is OtaUpdateState.Error)
    }

    @Test
    fun testDownloadUpdate_withInsecureHttpUrl_failsWithSecurityException() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = OtaUpdateManager()
        val info = OtaUpdateInfo(
            versionCode = 39,
            versionName = "1.0.39",
            apkUrl = "http://example.com/insecure-app.apk",
            changelog = "Insecure scheme",
            sha256 = "78eda42ba38a4ab03ca69c7bec6bc6406607579bda7f5bdf254540451add318f"
        )

        val result = manager.downloadUpdate(context, info)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is SecurityException)
        assertTrue(manager.state.value is OtaUpdateState.Error)
    }

    @Test
    fun testDownloadUpdate_withPathTraversalVersion_failsWithSecurityException() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = OtaUpdateManager()
        val info = OtaUpdateInfo(
            versionCode = 40,
            versionName = "../../etc/passwd",
            apkUrl = "https://example.com/traversal.apk",
            changelog = "Path traversal attack",
            sha256 = "78eda42ba38a4ab03ca69c7bec6bc6406607579bda7f5bdf254540451add318f"
        )

        val result = manager.downloadUpdate(context, info)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is SecurityException)
        assertTrue(manager.state.value is OtaUpdateState.Error)
    }

    @Test
    fun testDownloadUpdate_whenCancelled_rethrowsAndCleansTempWithoutErrorState() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val updatesDir = File(context.cacheDir, "ota_updates").apply { mkdirs() }
        val mockBytes = ByteArray(32 * 1024) { 1 }
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(mockBytes.toResponseBody("application/vnd.android.package-archive".toMediaType()))
                    .build()
            }
            .build()

        val manager = OtaUpdateManager(client = client)
        val info = OtaUpdateInfo(
            versionCode = 41,
            versionName = "1.0.41",
            apkUrl = "https://example.com/app-v1.0.41.apk",
            changelog = "Cancel test",
            sha256 = "0".repeat(64)
        )

        var caughtCancellation = false
        val job = launch {
            try {
                manager.downloadUpdate(context, info) { _, _, _ ->
                    throw CancellationException("UI left screen")
                }
            } catch (e: CancellationException) {
                caughtCancellation = true
            }
        }
        job.join()

        assertTrue("CancellationException must be rethrown", caughtCancellation)
        assertFalse("State must not become Error on cancellation", manager.state.value is OtaUpdateState.Error)
        assertFalse(File(updatesDir, "FoodLab_v1.0.41.apk.tmp").exists())
    }

    @Test
    fun testStartDownloadUpdate_survivesCallerScopeCancellation() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val mockBytes = "mock apk binary payload".toByteArray()
        val gate = java.util.concurrent.CountDownLatch(1)
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                gate.await(5, java.util.concurrent.TimeUnit.SECONDS)
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(mockBytes.toResponseBody("application/vnd.android.package-archive".toMediaType()))
                    .build()
            }
            .build()

        val manager = OtaUpdateManager(client = client)
        val info = OtaUpdateInfo(
            versionCode = 42,
            versionName = "1.0.42",
            apkUrl = "https://example.com/app-v1.0.42.apk",
            changelog = "Background scope test",
            sha256 = "78eda42ba38a4ab03ca69c7bec6bc6406607579bda7f5bdf254540451add318f"
        )

        val callerScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        var downloadJob: kotlinx.coroutines.Job? = null
        callerScope.launch {
            downloadJob = manager.startDownloadUpdate(context, info)
        }.join()
        // Simulate user leaving OtaUpdateCard before download completes
        callerScope.cancel()
        gate.countDown()
        downloadJob!!.join()

        assertTrue("Download on manager otaScope should finish ReadyToInstall", manager.state.value is OtaUpdateState.ReadyToInstall)
    }

    @Test
    fun testDefaultClient_hasCallTimeoutConfigured() {
        val client = OtaUpdateManager.defaultClient()
        assertEquals(5 * 60 * 1000, client.callTimeoutMillis)
    }

    @Test
    fun testMoveTempApkToDestination_whenRenameFails_fallsBackToCopyAndDelete() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val updatesDir = File(context.cacheDir, "ota_move_test").apply {
            deleteRecursively()
            mkdirs()
        }
        val tempFile = File(updatesDir, "FoodLab_v2.0.0.apk.tmp").apply { writeText("apk-payload") }
        val destination = File(updatesDir, "FoodLab_v2.0.0.apk")

        val manager = OtaUpdateManager()
        manager.moveTempApkToDestination(tempFile, destination, renameAction = { _, _ -> false })

        assertTrue(destination.exists())
        assertEquals("apk-payload", destination.readText())
        assertFalse(tempFile.exists())
        updatesDir.deleteRecursively()
    }

    @Test
    fun testMoveTempApkToDestination_whenTempMissing_throwsIOException() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val updatesDir = File(context.cacheDir, "ota_missing_test").apply {
            deleteRecursively()
            mkdirs()
        }
        val missingTemp = File(updatesDir, "missing.apk.tmp")
        val destination = File(updatesDir, "dest.apk")

        val manager = OtaUpdateManager()
        try {
            manager.moveTempApkToDestination(missingTemp, destination)
            fail("Expected IOException")
        } catch (e: java.io.IOException) {
            assertTrue(e.message!!.contains("mancante"))
        } finally {
            updatesDir.deleteRecursively()
        }
    }

    @Test
    fun testCleanupStaleFiles_removesOldApksAndOrphanedTmpFiles() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val updatesDir = File(context.cacheDir, "ota_cleanup_test").apply {
            deleteRecursively()
            mkdirs()
        }
        val oldApk = File(updatesDir, "FoodLab_v1.0.0.apk").apply { writeText("old") }
        val orphanTmp = File(updatesDir, "FoodLab_v1.0.1.apk.tmp").apply { writeText("orphan") }
        val activeDest = File(updatesDir, "FoodLab_v1.0.2.apk").apply { writeText("current") }
        val activeTmp = File(updatesDir, "FoodLab_v1.0.2.apk.tmp").apply { writeText("current-tmp") }

        val manager = OtaUpdateManager()
        manager.cleanupStaleFiles(updatesDir, activeDest, activeTmp)

        assertFalse(oldApk.exists())
        assertFalse(orphanTmp.exists())
        assertTrue(activeDest.exists())
        assertTrue(activeTmp.exists())
        updatesDir.deleteRecursively()
    }

    @Test
    fun testCheckForUpdates_rejectsInvalidManifestAndGitHubReleaseWithoutSha256() = runTest {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val url = chain.request().url.toString()
                val body = if (url.contains("api.github.com")) {
                    """
                    {
                      "tag_name": "v2.0.0",
                      "body": "versionCode: 99\nNo checksum provided",
                      "assets": [
                        {
                          "name": "FoodLab.apk",
                          "browser_download_url": "https://example.com/FoodLab.apk"
                        }
                      ]
                    }
                    """.trimIndent()
                } else {
                    """{"versionCode": 0, "versionName": "invalid", "apkUrl": ""}"""
                }
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(body.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val manager = OtaUpdateManager(client = client)
        val result = manager.checkForUpdates(currentCode = 30)

        assertTrue(result.isFailure)
        assertTrue(manager.state.value is OtaUpdateState.Error)
    }

    @Test
    fun testDownloadUpdate_whenCancelled_restoresPreviousUpdateAvailableState() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manifestJson = """
            {
                "versionCode": 99,
                "versionName": "1.0.99",
                "apkUrl": "https://example.com/app-v1.0.99.apk",
                "changelog": "Cancel restore test",
                "sha256": "${"a".repeat(64)}"
            }
        """.trimIndent()
        val mockBytes = ByteArray(32 * 1024) { 1 }
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val isApk = chain.request().url.toString().endsWith(".apk")
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(
                        if (isApk) {
                            mockBytes.toResponseBody("application/vnd.android.package-archive".toMediaType())
                        } else {
                            manifestJson.toResponseBody("application/json".toMediaType())
                        }
                    )
                    .build()
            }
            .build()

        val manager = OtaUpdateManager(client = client)
        val checkInfo = manager.checkForUpdates(currentCode = 30).getOrThrow()
        assertTrue(manager.state.value is OtaUpdateState.UpdateAvailable)

        val job = launch {
            try {
                manager.downloadUpdate(context, checkInfo) { _, _, _ ->
                    throw CancellationException("User cancelled download")
                }
            } catch (_: CancellationException) {
            }
        }
        job.join()

        val restored = manager.state.value
        assertTrue("Expected UpdateAvailable restored, got $restored", restored is OtaUpdateState.UpdateAvailable)
        assertEquals(checkInfo, (restored as OtaUpdateState.UpdateAvailable).info)
    }
}
