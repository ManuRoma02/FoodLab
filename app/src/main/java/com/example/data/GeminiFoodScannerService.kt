package com.example.data

import com.example.BuildConfig
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okio.ByteString.Companion.toByteString
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit
import kotlin.random.Random

interface GeminiFoodScannerService {

    /**
     * Analyzes meal photo bytes (JPEG) using Gemini Vision API with structured JSON output.
     * Returns a [Result] wrapping [GeminiFoodScanResult].
     */
    suspend fun analyzeFoodImage(jpegBytes: ByteArray): Result<GeminiFoodScanResult>

    companion object {
        const val DEFAULT_MODEL = "gemini-2.5-flash"
        const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/"

        val moshi: Moshi by lazy {
            Moshi.Builder().build()
        }

        internal val requestAdapter: JsonAdapter<GeminiGenerateContentRequest> by lazy {
            moshi.adapter(GeminiGenerateContentRequest::class.java)
        }
        private val rawDtoAdapter: JsonAdapter<GeminiFoodScanRawDto> by lazy {
            moshi.adapter(GeminiFoodScanRawDto::class.java)
        }
        private val directResultAdapter: JsonAdapter<GeminiFoodScanResult> by lazy {
            moshi.adapter(GeminiFoodScanResult::class.java)
        }
        private val envelopeAdapter: JsonAdapter<GeminiGenerateContentResponse> by lazy {
            moshi.adapter(GeminiGenerateContentResponse::class.java)
        }
        private val staticSystemInstruction: GeminiContent by lazy {
            GeminiContent(
                parts = listOf(
                    GeminiPart(
                        text = "Sei un nutrizionista esperto. Analizza l'immagine fornita del piatto o del cibo. " +
                            "Stima con la massima accuratezza possibile il nome del piatto in italiano, il peso totale della porzione visibile in grammi, " +
                            "le calorie totali (kcal), i macronutrienti (proteine, carboidrati, grassi), il livello di confidenza e i singoli ingredienti identificati. " +
                            "Rispondi esclusivamente con un oggetto JSON valido strutturato."
                    )
                )
            )
        }
        private val staticGenerationConfig: GeminiGenerationConfig by lazy {
            val schema = GeminiSchema(
                type = "OBJECT",
                properties = mapOf(
                    "foodName" to GeminiSchemaProperty(type = "STRING", description = "Nome del piatto o cibo identificato"),
                    "estimatedGrams" to GeminiSchemaProperty(type = "INTEGER", description = "Peso stimato in grammi della porzione visibile"),
                    "calories" to GeminiSchemaProperty(type = "INTEGER", description = "Calorie totali stimate in kcal"),
                    "protein" to GeminiSchemaProperty(type = "NUMBER", description = "Proteine in grammi"),
                    "carbs" to GeminiSchemaProperty(type = "NUMBER", description = "Carboidrati in grammi"),
                    "fat" to GeminiSchemaProperty(type = "NUMBER", description = "Grassi in grammi"),
                    "confidence" to GeminiSchemaProperty(type = "STRING", enumValues = listOf("HIGH", "MEDIUM", "LOW"), description = "Confidenza della stima"),
                    "notes" to GeminiSchemaProperty(type = "STRING", description = "Note su ingredienti, metodo di cottura o condimenti"),
                    "detectedItems" to GeminiSchemaProperty(
                        type = "ARRAY",
                        description = "Lista degli alimenti o ingredienti identificati",
                        items = GeminiSchema(type = "STRING")
                    )
                ),
                required = listOf("foodName", "estimatedGrams", "calories", "protein", "carbs", "fat", "confidence", "detectedItems")
            )
            GeminiGenerationConfig(
                responseMimeType = "application/json",
                responseSchema = schema,
                temperature = 0.2f
            )
        }
        private const val USER_PROMPT =
            "Analizza questo piatto e restituisci la stima nutrizionale completa per la porzione visibile sul piatto."
        internal val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

        fun create(
            apiKey: String = BuildConfig.GEMINI_API_KEY,
            okHttpClient: OkHttpClient? = null,
            model: String = DEFAULT_MODEL,
            enableMockOnMissingKey: Boolean = BuildConfig.DEBUG
        ): GeminiFoodScannerService {
            return RealGeminiFoodScannerService(
                apiKey = apiKey,
                okHttpClient = okHttpClient ?: defaultOkHttpClient(),
                model = model,
                enableMockOnMissingKey = enableMockOnMissingKey
            )
        }

        fun defaultOkHttpClient(): OkHttpClient {
            return OkHttpClient.Builder()
                .connectTimeout(25, TimeUnit.SECONDS)
                .readTimeout(25, TimeUnit.SECONDS)
                .writeTimeout(25, TimeUnit.SECONDS)
                .callTimeout(30, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build()
        }

        fun clientFromShared(sharedClient: OkHttpClient): OkHttpClient {
            return sharedClient.newBuilder()
                .connectTimeout(25, TimeUnit.SECONDS)
                .readTimeout(25, TimeUnit.SECONDS)
                .writeTimeout(25, TimeUnit.SECONDS)
                .callTimeout(30, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build()
        }

        fun isApiKeyConfigured(apiKey: String?): Boolean {
            return !apiKey.isNullOrBlank() &&
                    apiKey != "MY_GEMINI_API_KEY" &&
                    !apiKey.startsWith("placeholder", ignoreCase = true)
        }

        fun createMockResult(foodName: String = "Piatto bilanciato (Demo)"): GeminiFoodScanResult {
            return GeminiFoodScanResult(
                foodName = foodName,
                estimatedGrams = 320,
                calories = 480,
                protein = 36.0f,
                carbs = 50.0f,
                fat = 14.0f,
                confidence = "MEDIUM",
                notes = "Modalità dimostrativa: GEMINI_API_KEY non configurata. Risultato stimato di esempio.",
                detectedItems = listOf("Carboidrati complessi", "Proteine magre", "Verdure di stagione")
            )
        }

        fun buildGenerateContentRequest(jpegBytes: ByteArray): GeminiGenerateContentRequest {
            val base64Data = jpegBytes.toByteString().base64()
            return GeminiGenerateContentRequest(
                systemInstruction = staticSystemInstruction,
                contents = listOf(
                    GeminiContent(
                        role = "user",
                        parts = listOf(
                            GeminiPart(text = USER_PROMPT),
                            GeminiPart(inlineData = GeminiInlineData(mimeType = "image/jpeg", data = base64Data))
                        )
                    )
                ),
                generationConfig = staticGenerationConfig
            )
        }

        fun parseScanResult(jsonString: String): GeminiFoodScanResult {
            val cleanJson = stripMarkdownCodeFences(jsonString)
            val parsedRaw = try {
                rawDtoAdapter.fromJson(cleanJson)
            } catch (_: Exception) {
                null
            }

            if (parsedRaw != null) {
                return parsedRaw.toScanResult()
            }

            val directResult = directResultAdapter.fromJson(cleanJson)
                ?: throw IOException("Risposta JSON non valida o vuota")
            return directResult.normalized()
        }

        fun parseScanResponse(responseJson: String): GeminiFoodScanResult {
            val cleanJson = stripMarkdownCodeFences(responseJson)
            val envelope = try {
                envelopeAdapter.fromJson(cleanJson)
            } catch (_: Exception) {
                null
            }

            val isGeminiEnvelope = envelope != null &&
                (envelope.candidates != null || envelope.promptFeedback != null || envelope.error != null)
            val candidateText = envelope?.candidates?.firstOrNull()?.content?.parts?.firstOrNull { !it.text.isNullOrBlank() }?.text
            if (!candidateText.isNullOrBlank()) {
                return parseScanResult(candidateText)
            }

            if (isGeminiEnvelope) {
                val reason = envelope?.error?.message?.takeIf { it.isNotBlank() }
                    ?: envelope?.promptFeedback?.blockReason?.takeIf { it.isNotBlank() }?.let { "Contenuto bloccato ($it)" }
                    ?: envelope?.candidates?.firstOrNull()?.finishReason?.takeIf { it.isNotBlank() }?.let { "Risposta vuota (finishReason: $it)" }
                    ?: "Risposta Gemini priva di contenuti testuali"
                throw IOException("Errore risposta Gemini: $reason")
            }

            // If not envelope, parse directly
            return parseScanResult(cleanJson)
        }

        internal fun formatHttpError(
            statusCode: Int,
            responseBody: String?,
            statusMessage: String
        ): String {
            val detailFromEnvelope = responseBody
                ?.takeIf { it.isNotBlank() }
                ?.let { body ->
                    try {
                        envelopeAdapter.fromJson(stripMarkdownCodeFences(body))?.error?.message
                    } catch (_: Exception) {
                        null
                    }
                }
            val rawDetail = detailFromEnvelope?.takeIf { it.isNotBlank() }
                ?: statusMessage.takeIf { it.isNotBlank() }
                ?: "Risposta vuota"
            val sanitizedDetail = rawDetail
                .replace(Regex("\\s+"), " ")
                .filter { !it.isISOControl() }
                .trim()
            val full = "Gemini API error (HTTP $statusCode): $sanitizedDetail"
            return if (full.length > 200) {
                full.take(197) + "..."
            } else {
                full
            }
        }

        private fun stripMarkdownCodeFences(text: String): String {
            var trimmed = text.trim()
            if (trimmed.startsWith("```json", ignoreCase = true)) {
                trimmed = trimmed.drop(7)
            } else if (trimmed.startsWith("```")) {
                trimmed = trimmed.removePrefix("```")
            }
            if (trimmed.endsWith("```")) {
                trimmed = trimmed.removeSuffix("```")
            }
            trimmed = trimmed.trim()
            val firstBrace = trimmed.indexOf('{')
            val lastBrace = trimmed.lastIndexOf('}')
            return if (firstBrace != -1 && lastBrace > firstBrace) {
                trimmed.substring(firstBrace, lastBrace + 1).trim()
            } else {
                trimmed
            }
        }
    }
}

class RealGeminiFoodScannerService(
    private val apiKey: String = BuildConfig.GEMINI_API_KEY,
    private val okHttpClient: OkHttpClient = GeminiFoodScannerService.defaultOkHttpClient(),
    private val model: String = GeminiFoodScannerService.DEFAULT_MODEL,
    private val enableMockOnMissingKey: Boolean = BuildConfig.DEBUG
) : GeminiFoodScannerService {

    override suspend fun analyzeFoodImage(jpegBytes: ByteArray): Result<GeminiFoodScanResult> = withContext(Dispatchers.IO) {
        if (!GeminiFoodScannerService.isApiKeyConfigured(apiKey)) {
            return@withContext if (enableMockOnMissingKey) {
                Result.success(GeminiFoodScannerService.createMockResult())
            } else {
                Result.failure(
                    IllegalStateException("Chiave API Gemini mancante o non valida.")
                )
            }
        }

        val requestPayload = GeminiFoodScannerService.buildGenerateContentRequest(jpegBytes)
        val requestJson = GeminiFoodScannerService.requestAdapter.toJson(requestPayload)
        val url = "${GeminiFoodScannerService.BASE_URL}$model:generateContent"
        val requestBody = requestJson.toRequestBody(GeminiFoodScannerService.JSON_MEDIA_TYPE)
        val httpRequest = Request.Builder()
            .url(url)
            .post(requestBody)
            .header("Content-Type", "application/json")
            .header("x-goog-api-key", apiKey)
            .build()

        var attempts = 0
        while (attempts < 2) {
            attempts++
            try {
                val scanResult = okHttpClient.newCall(httpRequest).execute().use { response ->
                    val responseBody = response.body?.string()

                    if (!response.isSuccessful || responseBody.isNullOrBlank()) {
                        val code = response.code
                        val isTransient = code == 429 || code == 503
                        val technicalDetail = GeminiFoodScannerService.formatHttpError(
                            statusCode = code,
                            responseBody = responseBody,
                            statusMessage = response.message
                        )
                        if (isTransient && attempts < 2) {
                            throw RetryableGeminiException(code, technicalDetail)
                        }
                        val userMessage = mapHttpErrorToItalian(code, response.isSuccessful)
                        throw IOException(userMessage)
                    }

                    GeminiFoodScannerService.parseScanResponse(responseBody)
                }
                return@withContext Result.success(scanResult)
            } catch (e: CancellationException) {
                throw e
            } catch (e: RetryableGeminiException) {
                delay(400L + Random.nextLong(0L, 150L))
            } catch (e: SocketTimeoutException) {
                if (attempts < 2) {
                    delay(400L + Random.nextLong(0L, 150L))
                    continue
                }
                return@withContext Result.failure(IOException("Richiesta AI scaduta. Riprova tra poco.", e))
            } catch (e: UnknownHostException) {
                if (attempts < 2) {
                    delay(400L + Random.nextLong(0L, 150L))
                    continue
                }
                return@withContext Result.failure(IOException("Connessione assente o non raggiungibile. Verifica la rete e riprova.", e))
            } catch (e: ConnectException) {
                if (attempts < 2) {
                    delay(400L + Random.nextLong(0L, 150L))
                    continue
                }
                return@withContext Result.failure(IOException("Impossibile contattare il servizio AI. Verifica la rete e riprova.", e))
            } catch (e: IOException) {
                if (attempts < 2 && isLikelyRawNetworkMessage(e.message)) {
                    delay(400L + Random.nextLong(0L, 150L))
                    continue
                }
                val message = if (isLikelyRawNetworkMessage(e.message)) {
                    "Errore di rete durante l'analisi AI. Riprova."
                } else {
                    e.message ?: "Errore di rete durante l'analisi AI. Riprova."
                }
                return@withContext Result.failure(IOException(message, e))
            } catch (e: Exception) {
                return@withContext Result.failure(IOException("Errore durante l'analisi del piatto. Riprova.", e))
            }
        }
        Result.failure(IOException("Servizio AI temporaneamente non disponibile. Riprova tra poco."))
    }

    private fun mapHttpErrorToItalian(statusCode: Int, wasSuccessfulButEmpty: Boolean): String = when {
        wasSuccessfulButEmpty -> "Risposta AI vuota o incompleta. Riprova."
        statusCode == 429 -> "Servizio AI momentaneamente occupato. Riprova tra poco."
        statusCode == 401 || statusCode == 403 -> "Chiave API Gemini non valida o non autorizzata."
        statusCode == 503 || statusCode in 500..599 -> "Servizio AI temporaneamente non disponibile. Riprova tra poco."
        statusCode in 400..499 -> "Richiesta AI non valida (HTTP $statusCode)."
        else -> "Errore del servizio AI (HTTP $statusCode). Riprova."
    }

    private fun isLikelyRawNetworkMessage(message: String?): Boolean {
        if (message.isNullOrBlank()) return true
        return message.contains("Unable to resolve host", ignoreCase = true) ||
            message.contains("Failed to connect", ignoreCase = true) ||
            message.contains("unexpected end of stream", ignoreCase = true) ||
            message.contains("Connection reset", ignoreCase = true) ||
            message.contains("CLEARTEXT", ignoreCase = true) ||
            message.contains("timeout", ignoreCase = true)
    }

    private class RetryableGeminiException(
        val statusCode: Int,
        message: String
    ) : IOException(message)
}
