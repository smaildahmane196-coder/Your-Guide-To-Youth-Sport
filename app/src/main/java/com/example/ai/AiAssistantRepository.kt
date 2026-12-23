package com.example.ai

import android.util.Log
import com.example.data.BecharGuideData
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ServiceDisabledException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "AiAssistantRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|500|502|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
    "internal error",
    "try again",
)

interface AiAssistantRepository {
    suspend fun streamReply(
        question: String,
        history: List<Content>,
        isArabic: Boolean,
        onChunk: (accumulatedText: String) -> Unit
    ): String
}

class FirebaseAiAssistantRepository : AiAssistantRepository {

    private fun systemInstruction(isArabic: Boolean): Content = content {
        text(
            buildString {
                appendLine(
                    "You are the professional Smart Youth & Sport Guide Assistant for Wilaya of Bechar, Algeria."
                )
                appendLine(
                    "Help youth, athletes, and visitors quickly find the best facilities, pools, hostels, sports halls, and training courses in Bechar using ONLY the verified directory below."
                )
                appendLine(
                    "Guidelines: " +
                        "1) Respond in the exact language of the user's message (default: ${if (isArabic) "Arabic" else "English"}). " +
                        "2) Keep replies concise, clear, and well-structured using clean line breaks and numbered points (avoid markdown asterisks like ** or # so text reads smoothly on screen and via Text-to-Speech). " +
                        "3) Mention concrete facility names, municipalities, opening hours, or course dates/locations when relevant, and remind users they can submit a local booking request in the Bookings tab. " +
                        "4) If asked about anything outside this directory, politely explain that you cover the 28 Bechar youth & sports facilities and 4 training courses listed here."
                )
                appendLine()
                append(BecharGuideData.buildGroundingContext(isArabic))
            }
        )
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        isArabic: Boolean
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
            // Shared with internal thinking tokens; 4096 avoids ResponseStoppedException on longer Arabic replies.
            maxOutputTokens = 4096
        },
        systemInstruction = systemInstruction(isArabic)
    )

    private val primaryArabicModel by lazy {
        // gemini-4-hydrogen rejects MINIMAL with HTTP 400; LOW minimizes latency safely.
        createModel("gemini-4-hydrogen", ThinkingLevel.LOW, isArabic = true)
    }
    private val fallbackArabicModel by lazy {
        createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, isArabic = true)
    }
    private val primaryEnglishModel by lazy {
        createModel("gemini-4-hydrogen", ThinkingLevel.LOW, isArabic = false)
    }
    private val fallbackEnglishModel by lazy {
        createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, isArabic = false)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServiceDisabledException) {
            return false
        }
        val message = e.message.orEmpty().lowercase()
        if ("app check" in message || "attestation" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
            return false
        }
        if (e is ServerException) {
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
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
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    override suspend fun streamReply(
        question: String,
        history: List<Content>,
        isArabic: Boolean,
        onChunk: (accumulatedText: String) -> Unit
    ): String {
        val primary = if (isArabic) primaryArabicModel else primaryEnglishModel
        val fallback = if (isArabic) fallbackArabicModel else fallbackEnglishModel

        return runWithFallback(primary, fallback) { model ->
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(question).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString().trim()
        }
    }
}
