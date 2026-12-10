package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.example.model.AiPartRecognitionResult
import com.example.model.PartCategory
import com.example.model.PartCondition
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

class AiPartRecognitionService {

    private val partSchema = Schema.obj(
        properties = mapOf(
            "partNameEn" to Schema.string(description = "Identified automotive spare part name in English"),
            "partNameSw" to Schema.string(description = "Identified automotive spare part name in Kiswahili"),
            "likelyPartNumber" to Schema.string(description = "Most likely OEM or aftermarket part number"),
            "category" to Schema.enumeration(
                values = listOf("BRAKES", "ENGINE", "OIL", "ELECTRICAL", "TIRES", "BODY"),
                description = "Category of the spare part"
            ),
            "compatibleBrand" to Schema.string(description = "Most likely vehicle brand or Universal"),
            "estimatedCondition" to Schema.enumeration(
                values = listOf("NEW", "USED"),
                description = "Visual condition of the part"
            ),
            "diagnosticSummaryEn" to Schema.string(description = "Short English inspection summary and fitment advice"),
            "diagnosticSummarySw" to Schema.string(description = "Maelezo mafupi ya Kiswahili kuhusu kipuri na ushauri wa kufunga"),
            "estimatedPriceTzs" to Schema.integer(description = "Estimated fair market price in Tanzanian Shillings (TZS)")
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = partSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun recognizeSparePart(bitmap: Bitmap, selectedVehicle: String): AiPartRecognitionResult {
        val scaledBitmap = scaleBitmapSafely(bitmap, maxDim = 1024)
        val prompt = content {
            image(scaledBitmap)
            text(
                "You are an expert East African automotive spare parts specialist. " +
                    "Analyze the automotive spare part in this photo. Customer's current vehicle is: $selectedVehicle. " +
                    "Identify the exact spare part name in both English and Kiswahili, the most likely OEM/aftermarket part number, " +
                    "its category, likely vehicle brand, visual condition (NEW or USED), a practical fitment inspection summary in both English and Kiswahili, " +
                    "and a realistic East African market price estimate in Tanzanian Shillings (TZS)."
            )
        }

        val rawJson = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        require(rawJson.isNotBlank()) { "AI model returned an empty response." }
        val json = JSONObject(rawJson)

        return AiPartRecognitionResult(
            partNameEn = json.optString("partNameEn", "Automotive Spare Part").ifBlank { "Automotive Spare Part" },
            partNameSw = json.optString("partNameSw", "Kipuri cha Gari").ifBlank { "Kipuri cha Gari" },
            likelyPartNumber = json.optString("likelyPartNumber", "OEM-CHECK").ifBlank { "OEM-CHECK" },
            category = PartCategory.fromKey(json.optString("category", "ENGINE")),
            compatibleBrand = json.optString("compatibleBrand", "Toyota").ifBlank { "Toyota" },
            estimatedCondition = PartCondition.fromKey(json.optString("estimatedCondition", "NEW")),
            diagnosticSummaryEn = json.optString("diagnosticSummaryEn", "Verified visual match."),
            diagnosticSummarySw = json.optString("diagnosticSummarySw", "Kipuri kimetambuliwa kwa picha."),
            estimatedPriceTzs = json.optLong("estimatedPriceTzs", 120_000L).coerceAtLeast(1_000L)
        )
    }

    private fun scaleBitmapSafely(src: Bitmap, maxDim: Int): Bitmap {
        val w = src.width
        val h = src.height
        if (w <= maxDim && h <= maxDim) return src
        val ratio = maxDim.toFloat() / maxOf(w, h).toFloat()
        val newW = (w * ratio).toInt().coerceAtLeast(1)
        val newH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, newW, newH, true)
    }

    private companion object {
        const val TAG = "AiPartRecognition"
        const val PRIMARY_TIMEOUT_MS = 25_000L
        const val FALLBACK_TIMEOUT_MS = 35_000L
        val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
            "unavailable",
            "overloaded",
            "high demand",
            "resource exhausted",
            "resource_exhausted",
            "quota",
            "rate limit",
            "too many requests",
            "deadline exceeded"
        )
    }
}
