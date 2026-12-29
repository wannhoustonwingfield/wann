package com.example.core

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "StoicAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val DEEP_THINKING_TIMEOUT_MS = 120_000L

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

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String) : AiUiState
    data class Success(val text: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

/**
 * Calm, zero-dopamine Stoic AI service powered by Firebase AI Logic.
 * - Deep Reflection / Pattern Analysis: gemini-4-carbon with ThinkingLevel.HIGH (no maxOutputTokens).
 * - Quote Reflection: gemini-4-hydrogen (ThinkingLevel.LOW) with failover to gemini-3.5-flash-lite.
 * - Fast Grounding: gemini-3.5-flash-lite (ThinkingLevel.MINIMAL).
 */
class StoicAiService {
    private val stoicSystemInstruction = content {
        text(
            """
            Kamu adalah pendamping refleksi Stoik untuk aplikasi RESET 90 (pemulihan kecanduan dopamin 90 hari).
            Aturan gaya bahasa mutlak:
            - Gunakan Bahasa Indonesia yang tenang, jernih, tegas, jujur, dan ringkas.
            - Tanpa emoji, tanpa seruan berlebihan, tanpa motivasi klise, tanpa pujian berlebihan.
            - Berpijak pada prinsip Stoik (dikotomi kendali, disiplin diri, penerimaan tenang, aksi nyata).
            - Jangan menggurui. Beri langkah konkret dan pendek yang langsung bisa dijalankan hari ini.
            """.trimIndent(),
        )
    }

    // High thinking mode: gemini-4-carbon with ThinkingLevel.HIGH and NO maxOutputTokens.
    private val deepThinkingModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-carbon",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.HIGH
                }
            },
            systemInstruction = stoicSystemInstruction,
        )
    }

    // General primary model: gemini-4-hydrogen with ThinkingLevel.LOW.
    private val primaryGeneralModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            },
            systemInstruction = stoicSystemInstruction,
        )
    }

    // Fast model & transient failover model: gemini-3.5-flash-lite with ThinkingLevel.MINIMAL.
    private val fastFallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = stoicSystemInstruction,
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

    fun streamDeepAnalysis(prompt: String): Flow<AiUiState> = flow {
        emit(AiUiState.Loading)
        try {
            val buffer = StringBuilder()
            withTimeout(DEEP_THINKING_TIMEOUT_MS) {
                deepThinkingModel.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        emit(AiUiState.Streaming(buffer.toString()))
                    }
                }
            }
            val result = buffer.toString().trim()
            if (result.isNotBlank()) {
                emit(AiUiState.Success(result))
            } else {
                emit(AiUiState.Error("Respons kosong dari analisis mendalam."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Deep thinking timed out", e)
            emit(AiUiState.Error("Waktu analisis habis. Periksa koneksi lalu coba lagi."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Deep thinking failed", e)
            emit(AiUiState.Error(e.localizedMessage ?: "Gagal menghubungi Gemini AI Logic."))
        }
    }

    fun streamQuoteReflection(prompt: String): Flow<AiUiState> = flow {
        emit(AiUiState.Loading)
        try {
            val result = streamWithFailover(
                primary = primaryGeneralModel,
                fallback = fastFallbackModel,
                prompt = prompt,
                onStreaming = { text -> emit(AiUiState.Streaming(text)) },
            )
            if (result.isNotBlank()) {
                emit(AiUiState.Success(result))
            } else {
                emit(AiUiState.Error("Respons refleksi kosong."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Quote reflection timed out after fallback", e)
            emit(AiUiState.Error("Waktu permintaan habis. Coba lagi nanti."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Quote reflection failed", e)
            emit(AiUiState.Error(e.localizedMessage ?: "Gagal memuat refleksi."))
        }
    }

    fun streamFastGrounding(prompt: String): Flow<AiUiState> = flow {
        emit(AiUiState.Loading)
        try {
            val buffer = StringBuilder()
            withTimeout(FALLBACK_TIMEOUT_MS) {
                fastFallbackModel.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        emit(AiUiState.Streaming(buffer.toString()))
                    }
                }
            }
            val result = buffer.toString().trim()
            if (result.isNotBlank()) {
                emit(AiUiState.Success(result))
            } else {
                emit(AiUiState.Error("Respons cepat kosong."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Fast grounding timed out", e)
            emit(AiUiState.Error("Waktu permintaan habis. Fokus napas dulu."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Fast grounding failed", e)
            emit(AiUiState.Error(e.localizedMessage ?: "Gagal memuat pengingat cepat."))
        }
    }

    private suspend fun streamWithFailover(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        prompt: String,
        onStreaming: suspend (String) -> Unit,
    ): String {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) {
                val buffer = StringBuilder()
                primary.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        onStreaming(buffer.toString())
                    }
                }
                buffer.toString().trim()
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back to gemini-3.5-flash-lite", e)
        }

        return withTimeout(FALLBACK_TIMEOUT_MS) {
            val buffer = StringBuilder()
            fallback.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onStreaming(buffer.toString())
                }
            }
            buffer.toString().trim()
        }
    }
}
