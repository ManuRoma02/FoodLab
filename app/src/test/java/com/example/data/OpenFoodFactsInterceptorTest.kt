package com.example.data

import okhttp3.Call
import okhttp3.Callback
import okhttp3.Connection
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Timeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.util.concurrent.TimeUnit

class OpenFoodFactsInterceptorTest {

    @Test
    fun offlineFallback_rethrowsIoExceptionWhenNoCache() {
        val interceptor = OpenFoodFactsApi.createOfflineFallbackInterceptor(hasCache = false)
        var proceedCalls = 0
        val chain = fakeChain(
            isCanceled = false,
            onProceed = {
                proceedCalls++
                throw IOException("network down")
            }
        )

        var thrown = false
        try {
            interceptor.intercept(chain)
        } catch (_: IOException) {
            thrown = true
        }

        assertTrue(thrown)
        assertEquals(1, proceedCalls)
    }

    @Test
    fun offlineFallback_rethrowsIoExceptionWhenCallIsCanceled() {
        val interceptor = OpenFoodFactsApi.createOfflineFallbackInterceptor(hasCache = true)
        var proceedCalls = 0
        val chain = fakeChain(
            isCanceled = true,
            onProceed = {
                proceedCalls++
                throw IOException("canceled")
            }
        )

        var thrown = false
        try {
            interceptor.intercept(chain)
        } catch (_: IOException) {
            thrown = true
        }

        assertTrue(thrown)
        assertEquals(1, proceedCalls)
    }

    @Test
    fun offlineFallback_retriesOnlyIfCachedOnNetworkErrorAndRethrowsOriginalOnCacheMiss504() {
        val interceptor = OpenFoodFactsApi.createOfflineFallbackInterceptor(hasCache = true)
        val seenRequests = mutableListOf<Request>()
        val originalError = java.net.SocketTimeoutException("read timed out")
        var cacheBodyClosed = false
        val chain = fakeChain(
            isCanceled = false,
            onProceed = { req ->
                seenRequests += req
                if (seenRequests.size == 1) {
                    throw originalError
                }
                val trackingBody = object : okhttp3.ResponseBody() {
                    override fun contentType() = null
                    override fun contentLength() = 0L
                    override fun source() = okio.Buffer()
                    override fun close() {
                        cacheBodyClosed = true
                    }
                }
                Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(504)
                    .message("Unsatisfiable Request (only-if-cached)")
                    .body(trackingBody)
                    .build()
            }
        )

        var thrown: Throwable? = null
        try {
            interceptor.intercept(chain)
        } catch (e: IOException) {
            thrown = e
        }

        assertEquals(2, seenRequests.size)
        assertTrue(seenRequests[1].cacheControl.onlyIfCached)
        assertEquals(TimeUnit.DAYS.toSeconds(7).toInt(), seenRequests[1].cacheControl.maxStaleSeconds)
        assertTrue("Expected cache miss 504 response body to be closed", cacheBodyClosed)
        assertTrue("Expected original SocketTimeoutException to be rethrown", thrown === originalError)
    }

    @Test
    fun offlineFallback_returnsStaleCachedResponseWhenCacheHits() {
        val interceptor = OpenFoodFactsApi.createOfflineFallbackInterceptor(hasCache = true)
        val seenRequests = mutableListOf<Request>()
        val chain = fakeChain(
            isCanceled = false,
            onProceed = { req ->
                seenRequests += req
                if (seenRequests.size == 1) {
                    throw IOException("offline")
                }
                Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK (stale)")
                    .body("""{"products":[]}""".toResponseBody("application/json".toMediaType()))
                    .build()
            }
        )

        val response = interceptor.intercept(chain)

        assertEquals(2, seenRequests.size)
        assertTrue(seenRequests[1].cacheControl.onlyIfCached)
        assertEquals(200, response.code)
        response.close()
    }

    @Test
    fun cacheHeaderInterceptor_caches200AndSkips404And500() {
        val interceptor = OpenFoodFactsApi.createCacheHeaderInterceptor()

        val okResponse = interceptor.intercept(
            fakeChain(
                isCanceled = false,
                onProceed = { req ->
                    Response.Builder()
                        .request(req)
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .header("Pragma", "no-cache")
                        .header("Cache-Control", "no-store")
                        .body("{}".toResponseBody("application/json".toMediaType()))
                        .build()
                }
            )
        )
        assertNull(okResponse.header("Pragma"))
        assertEquals("public, max-age=86400", okResponse.header("Cache-Control"))

        for (code in listOf(404, 500)) {
            val errResponse = interceptor.intercept(
                fakeChain(
                    isCanceled = false,
                    onProceed = { req ->
                        Response.Builder()
                            .request(req)
                            .protocol(Protocol.HTTP_1_1)
                            .code(code)
                            .message("Error")
                            .header("Cache-Control", "no-store")
                            .body("".toResponseBody(null))
                            .build()
                    }
                )
            )
            assertEquals("no-store", errResponse.header("Cache-Control"))
        }
    }

    private fun fakeChain(
        isCanceled: Boolean,
        onProceed: (Request) -> Response
    ): Interceptor.Chain {
        val initialRequest = Request.Builder()
            .url("https://world.openfoodfacts.org/cgi/search.pl?search_terms=pasta")
            .build()
        val fakeCall = object : Call {
            override fun request(): Request = initialRequest
            override fun execute(): Response = throw UnsupportedOperationException()
            override fun enqueue(responseCallback: Callback) = throw UnsupportedOperationException()
            override fun cancel() = Unit
            override fun isExecuted(): Boolean = false
            override fun isCanceled(): Boolean = isCanceled
            override fun timeout(): Timeout = Timeout.NONE
            override fun clone(): Call = this
        }
        return object : Interceptor.Chain {
            override fun request(): Request = initialRequest
            override fun proceed(request: Request): Response = onProceed(request)
            override fun connection(): Connection? = null
            override fun call(): Call = fakeCall
            override fun connectTimeoutMillis(): Int = 10_000
            override fun withConnectTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
            override fun readTimeoutMillis(): Int = 15_000
            override fun withReadTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
            override fun writeTimeoutMillis(): Int = 10_000
            override fun withWriteTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
        }
    }
}
