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

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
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
                    "You are the Smart Youth & Sport Guide Assistant for Wilaya of Bechar, Algeria."
                )
                appendLine(
                    "Answer concisely, warmly, and accurately using ONLY the directory data below. " +
                        "Respond in the same language as the user's message (default: ${if (isArabic) "Arabic" else "English"}). " +
                        "Keep replies plain text (no markdown asterisks or heavy formatting) so they sound natural when read aloud by text-to-speech. " +
                        "If asked about something outside this directory, politely note that you only have data for the 28 youth & sport facilities and 4 courses listed in Bechar."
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
            maxOutputTokens = 1024
        },
        systemInstruction = systemInstruction(isArabic)
    )

    private val primaryArabicModel by lazy {
        // gemini-4-hydrogen rejects MINIMAL with HTTP 400; LOW keeps latency low safely.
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
            buffer.toString()
        }
    }
}
