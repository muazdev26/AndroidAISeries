package com.muazdev26.androidaiseries

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.TimeMark
import kotlin.time.TimeSource

data class GeminiUiState(
    val prompt: String = "",
    val reply: String? = null,
    val tokenCount: Long? = null,
    val isLoading: Boolean = false,
    val error: AiRequestState.Error? = null,
    val ttftMillis: Long? = null,
    val totalTimeMillis: Long? = null
)

class GeminiViewModel : ViewModel() {
    private val model = Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel("gemini-3.5-flash-lite")

    private val _uiState = MutableStateFlow(GeminiUiState())
    val uiState = _uiState.asStateFlow()
    private var generationJob: Job? = null

    fun onPromptChange(prompt: String) {
        _uiState.update {
            it.copy(
                prompt = prompt,
                reply = null,
                tokenCount = null,
                error = null,
                ttftMillis = null,
                totalTimeMillis = null
            )
        }
    }

    fun sendPrompt() {
        val prompt = _uiState.value.prompt.trim()
        if (prompt.isEmpty() || _uiState.value.isLoading || generationJob?.isActive == true) return

        generationJob = viewModelScope.launch {
            var streamStart: TimeMark? = null
            _uiState.update {
                it.copy(
                    isLoading = true,
                    reply = null,
                    tokenCount = null,
                    error = null,
                    ttftMillis = null,
                    totalTimeMillis = null
                )
            }
            try {
                val tokenCount = withRetry { safeModel { model.countTokens(prompt) } }.totalTokens.toLong()
                _uiState.update { it.copy(tokenCount = tokenCount, reply = "") }

                val streamMark = TimeSource.Monotonic.markNow()
                streamStart = streamMark
                var ttftMillis: Long? = null
                var receivedText = false
                withRetry(
                    shouldRetry = { exception ->
                        !receivedText && exception.toAiError() is AiError.Temporary
                    }
                ) {
                    safeModel {
                        model.generateContentStream(prompt).collect { chunk ->
                            val text = chunk.text.orEmpty()
                            if (text.isNotEmpty()) receivedText = true
                            val elapsedMillis = streamMark.elapsedNow().inWholeMilliseconds
                            if (ttftMillis == null && text.isNotEmpty()) {
                                ttftMillis = elapsedMillis
                            }
                            _uiState.update {
                                it.copy(
                                    reply = it.reply.orEmpty() + text,
                                    ttftMillis = ttftMillis,
                                    totalTimeMillis = elapsedMillis
                                )
                            }
                        }
                    }
                }
                _uiState.update { currentState ->
                    val reply = currentState.reply
                    currentState.copy(reply = reply.takeUnless { it.isNullOrEmpty() } ?: "No text was returned.")
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                val aiError = exception.toAiError()
                _uiState.update {
                    it.copy(error = AiRequestState.Error(aiError.message))
                }
            } finally {
                val totalTimeMillis = streamStart?.elapsedNow()?.inWholeMilliseconds
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        totalTimeMillis = totalTimeMillis ?: it.totalTimeMillis
                    )
                }
                generationJob = null
            }
        }
    }

    fun cancelGeneration() {
        generationJob?.cancel()
    }
}