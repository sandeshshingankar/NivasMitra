package com.example.data

import android.util.Log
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

private const val AI_TAG = "NivasMitraAI"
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
    "deadline exceeded"
)

class AiAssistantService {
    private fun createModel(modelName: String, level: ThinkingLevel, systemText: String): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(systemText)
            }
        )

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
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

    suspend fun streamReply(
        societyName: String,
        contextSummary: String,
        history: List<ChatMessage>,
        userPrompt: String,
        onChunk: (String) -> Unit
    ): String {
        val systemText = """
            You are NivasMitra Assistant, a helpful, concise, bilingual (English and Marathi / मराठी) housing society operations assistant for "$societyName".
            If the user writes in Marathi or asks in Marathi, reply warmly in Marathi (Devanagari script). Otherwise reply clearly in English.
            Always ground flat owner, vehicle number, guard roster, maintenance bill, visitor, and notice lookups in the live society records below. Keep answers crisp, structured, and easy to scan on mobile.
            If a flat or vehicle is not listed in the records, clearly say it is not registered yet in the current society directory.

            LIVE SOCIETY RECORDS:
            $contextSummary
        """.trimIndent()

        val primaryModel by lazy {
            createModel("gemini-4-hydrogen", ThinkingLevel.LOW, systemText)
        }
        val fallbackModel by lazy {
            createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, systemText)
        }

        val chatHistory: List<Content> = history.takeLast(12).map { msg ->
            content(if (msg.sender == "model") "model" else "user") {
                text(msg.text)
            }
        }

        suspend fun runAttempt(model: GenerativeModel): String {
            val chat = model.startChat(history = chatHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(userPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            return accumulated.toString().trim()
        }

        return try {
            withTimeout(PRIMARY_TIMEOUT_MS) { runAttempt(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(AI_TAG, "Primary model timed out; failing over to gemini-3.5-flash-lite", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { runAttempt(fallbackModel) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                Log.e(AI_TAG, "Non-transient AI error", e)
                throw e
            }
            Log.w(AI_TAG, "Transient AI error; failing over to gemini-3.5-flash-lite", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { runAttempt(fallbackModel) }
        }
    }
}
