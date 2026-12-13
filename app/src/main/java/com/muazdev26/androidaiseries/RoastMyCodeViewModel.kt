package com.muazdev26.androidaiseries

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.ai.GenerativeModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RoastMyCodeUiState(
    val code: String = "",
    val style: Style = Style.EXAMPLES,
    val reply: String = "",
    val parsedReply: RoastReply? = null,
    val isStreaming: Boolean = false,
    val error: AiRequestState.Error? = null,
    val generationId: Int = 0
)

class RoastMyCodeViewModel : ViewModel() {
    private val models: Map<Style, GenerativeModel> = mapOf(
        Style.PLAIN to modelFor(Style.PLAIN),
        Style.PERSONA to modelFor(Style.PERSONA),
        Style.EXAMPLES to modelFor(Style.EXAMPLES)
    )

    private val _uiState = MutableStateFlow(RoastMyCodeUiState())
    val uiState = _uiState.asStateFlow()
    private var generationJob: Job? = null

    fun onCodeChange(code: String) {
        _uiState.update { it.copy(code = code, reply = "", parsedReply = null, error = null) }
    }

    fun onStyleChange(style: Style) {
        _uiState.update { it.copy(style = style, reply = "", parsedReply = null, error = null) }
    }

    fun roastCode() {
        val state = _uiState.value
        val code = state.code.trim()
        if (code.isEmpty() || state.isStreaming || generationJob?.isActive == true) return

        generationJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    reply = "",
                    parsedReply = null,
                    isStreaming = true,
                    error = null,
                    generationId = it.generationId + 1
                )
            }
            try {
                val prompt = """
                    Review this Kotlin code. Return exactly these three labeled sections:
                    Roast: one short, specific observation about the code; a light joke is welcome.
                    Fix: corrected Kotlin code, without Markdown fences; it may span multiple lines.
                    Score: one whole number from 0 to 10, optionally written as N/10.
                    Do not omit any label. Keep the roast focused on the code, not its author.

                    Kotlin code:
                    ```kotlin
                    $code
                    ```
                """.trimIndent()

                val replyBuilder = StringBuilder()
                var receivedText = false
                withRetry(
                    shouldRetry = { exception ->
                        !receivedText && exception.toAiError() is AiError.Temporary
                    }
                ) {
                    safeModel {
                        models.getValue(state.style).generateContentStream(prompt).collect { chunk ->
                            val text = chunk.text.orEmpty()
                            if (text.isNotEmpty()) receivedText = true
                            replyBuilder.append(text)
                            _uiState.update { it.copy(reply = replyBuilder.toString()) }
                        }
                    }
                }
                val reply = replyBuilder.toString().ifBlank { "No text was returned." }
                _uiState.update { it.copy(reply = reply, parsedReply = parseRoastReply(reply)) }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                val aiError = exception.toAiError()
                _uiState.update {
                    it.copy(error = AiRequestState.Error(aiError.message))
                }
            } finally {
                _uiState.update { it.copy(isStreaming = false) }
                generationJob = null
            }
        }
    }
}