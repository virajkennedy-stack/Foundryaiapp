package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.math.sqrt

data class EmbeddingResult(
    val embedding: List<Float>,
    val dimensions: Int,
    val promptTokens: Int,
    val latencyMs: Long,
    val model: String
)

data class ConnectionTestResult(
    val success: Boolean,
    val latencyMs: Long,
    val dimensions: Int,
    val tokens: Int,
    val model: String,
    val message: String
)

class NemotronEmbeddingService {

    companion object {
        private const val TAG = "NemotronEmbedService"
        const val MODEL_NEMOTRON_DEFAULT = "nvidia/llama-3.2-nv-embedqa-1b-v2"
        const val MODEL_NEMOTRON_FALLBACK = "nvidia/nv-embedqa-e5-v5"
        private const val API_ENDPOINT = "https://integrate.api.nvidia.com/v1/embeddings"
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    fun isKeyConfigured(): Boolean {
        val key = getApiKey()
        return key.isNotBlank() && key != "your_nvidia_api_key_here" && key.startsWith("nvapi-")
    }

    private fun getApiKey(): String {
        return try {
            BuildConfig.NVIDIA_API_KEY.trim()
        } catch (e: Exception) {
            ""
        }
    }

    suspend fun testConnection(): Result<ConnectionTestResult> = withContext(Dispatchers.IO) {
        val apiKey = getApiKey()
        if (!isKeyConfigured()) {
            return@withContext Result.failure(
                IllegalStateException("NVIDIA API key not configured or invalid. Please configure NVIDIA_API_KEY in the Secrets panel.")
            )
        }

        val startTime = System.currentTimeMillis()
        val sampleText = "Foundry intelligent workspace: turning ideas into reality."
        val embeddingResult = getEmbedding(sampleText, inputType = "query")

        val elapsed = System.currentTimeMillis() - startTime
        if (embeddingResult.isSuccess) {
            val res = embeddingResult.getOrThrow()
            Result.success(
                ConnectionTestResult(
                    success = true,
                    latencyMs = elapsed,
                    dimensions = res.dimensions,
                    tokens = res.promptTokens,
                    model = res.model,
                    message = "Successfully connected to NVIDIA NIM Nemotron Embeddings (${res.dimensions} dimensions generated in ${elapsed}ms)."
                )
            )
        } else {
            val err = embeddingResult.exceptionOrNull()?.message ?: "Unknown error"
            Result.failure(Exception("Connection test failed: $err"))
        }
    }

    suspend fun getEmbedding(
        text: String,
        inputType: String = "query",
        model: String = MODEL_NEMOTRON_DEFAULT
    ): Result<EmbeddingResult> = withContext(Dispatchers.IO) {
        val apiKey = getApiKey()
        if (apiKey.isBlank() || apiKey == "your_nvidia_api_key_here") {
            return@withContext Result.failure(
                IllegalStateException("NVIDIA API key is missing. Set NVIDIA_API_KEY in the Secrets panel.")
            )
        }

        val startTime = System.currentTimeMillis()
        try {
            val jsonBody = JSONObject().apply {
                val inputArray = JSONArray().apply { put(text) }
                put("input", inputArray)
                put("model", model)
                put("input_type", inputType)
                put("encoding_format", "float")
                put("truncate", "NONE")
            }

            val requestBody = jsonBody.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url(API_ENDPOINT)
                .addHeader("Authorization", "Bearer $apiKey")
                .addHeader("Accept", "application/json")
                .post(requestBody)
                .build()

            var response = client.newCall(request).execute()
            var responseBodyString = response.body?.string().orEmpty()

            // If selected model not available, try fallback model
            if (!response.isSuccessful && response.code == 404 && model == MODEL_NEMOTRON_DEFAULT) {
                Log.w(TAG, "Default model 404, retrying with fallback model $MODEL_NEMOTRON_FALLBACK")
                val fallbackJson = JSONObject().apply {
                    val inputArray = JSONArray().apply { put(text) }
                    put("input", inputArray)
                    put("model", MODEL_NEMOTRON_FALLBACK)
                    put("input_type", inputType)
                    put("encoding_format", "float")
                    put("truncate", "NONE")
                }
                val fallbackReq = Request.Builder()
                    .url(API_ENDPOINT)
                    .addHeader("Authorization", "Bearer $apiKey")
                    .addHeader("Accept", "application/json")
                    .post(fallbackJson.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                    .build()
                response = client.newCall(fallbackReq).execute()
                responseBodyString = response.body?.string().orEmpty()
            }

            if (!response.isSuccessful) {
                val errorMsg = try {
                    val errJson = JSONObject(responseBodyString)
                    errJson.optJSONObject("error")?.optString("message")
                        ?: errJson.optString("detail")
                        ?: "HTTP ${response.code}: ${response.message}"
                } catch (e: Exception) {
                    "HTTP ${response.code}: ${response.message}"
                }
                Log.e(TAG, "Embedding request failed: $errorMsg")
                return@withContext Result.failure(Exception(errorMsg))
            }

            val respJson = JSONObject(responseBodyString)
            val dataArray = respJson.optJSONArray("data")
            if (dataArray == null || dataArray.length() == 0) {
                return@withContext Result.failure(Exception("Empty embedding data received from NVIDIA NIM."))
            }

            val firstItem = dataArray.getJSONObject(0)
            val embeddingArray = firstItem.getJSONArray("embedding")
            val floats = ArrayList<Float>(embeddingArray.length())
            for (i in 0 until embeddingArray.length()) {
                floats.add(embeddingArray.getDouble(i).toFloat())
            }

            val usageObj = respJson.optJSONObject("usage")
            val totalTokens = usageObj?.optInt("total_tokens") ?: usageObj?.optInt("prompt_tokens") ?: 0
            val resolvedModel = respJson.optString("model", model)
            val latency = System.currentTimeMillis() - startTime

            Result.success(
                EmbeddingResult(
                    embedding = floats,
                    dimensions = floats.size,
                    promptTokens = totalTokens,
                    latencyMs = latency,
                    model = resolvedModel
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to call NVIDIA Nemotron Embedding endpoint: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun getBatchEmbeddings(
        texts: List<String>,
        inputType: String = "passage",
        model: String = MODEL_NEMOTRON_DEFAULT
    ): Result<List<List<Float>>> = withContext(Dispatchers.IO) {
        val apiKey = getApiKey()
        if (apiKey.isBlank() || apiKey == "your_nvidia_api_key_here") {
            return@withContext Result.failure(
                IllegalStateException("NVIDIA API key is missing. Set NVIDIA_API_KEY in the Secrets panel.")
            )
        }

        if (texts.isEmpty()) {
            return@withContext Result.success(emptyList())
        }

        try {
            val jsonBody = JSONObject().apply {
                val inputArray = JSONArray()
                texts.forEach { inputArray.put(it) }
                put("input", inputArray)
                put("model", model)
                put("input_type", inputType)
                put("encoding_format", "float")
                put("truncate", "NONE")
            }

            val request = Request.Builder()
                .url(API_ENDPOINT)
                .addHeader("Authorization", "Bearer $apiKey")
                .addHeader("Accept", "application/json")
                .post(jsonBody.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string().orEmpty()

            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("NVIDIA API error: HTTP ${response.code}"))
            }

            val respJson = JSONObject(responseBody)
            val dataArray = respJson.getJSONArray("data")
            val results = mutableListOf<List<Float>>()

            for (i in 0 until dataArray.length()) {
                val item = dataArray.getJSONObject(i)
                val embedArr = item.getJSONArray("embedding")
                val floats = ArrayList<Float>(embedArr.length())
                for (j in 0 until embedArr.length()) {
                    floats.add(embedArr.getDouble(j).toFloat())
                }
                results.add(floats)
            }

            Result.success(results)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Computes the Cosine Similarity between two embedding vectors.
     * Value ranges from -1.0 to 1.0 (typically 0.0 to 1.0 for normalized text embeddings).
     */
    fun cosineSimilarity(v1: List<Float>, v2: List<Float>): Float {
        if (v1.isEmpty() || v2.isEmpty() || v1.size != v2.size) return 0f
        var dotProduct = 0.0
        var normA = 0.0
        var normB = 0.0
        for (i in v1.indices) {
            val a = v1[i].toDouble()
            val b = v2[i].toDouble()
            dotProduct += a * b
            normA += a * a
            normB += b * b
        }
        if (normA == 0.0 || normB == 0.0) return 0f
        return (dotProduct / (sqrt(normA) * sqrt(normB))).toFloat()
    }
}
