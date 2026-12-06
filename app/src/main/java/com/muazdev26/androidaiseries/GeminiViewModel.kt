package com.muazdev26.androidaiseries

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GeminiUiState(
    val prompt: String = "",
    val reply: String? = null,
    val tokenCount: Long? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class GeminiViewModel : ViewModel() {
    private val model = Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel("gemini-3.8-flash")

    private val _uiState = MutableStateFlow(GeminiUiState())
    val uiState = _uiState.asStateFlow()

    fun onPromptChange(prompt: String) {
        _uiState.update {
            it.copy(prompt = prompt, reply = null, tokenCount = null, error = null)
        }
    }

    fun sendPrompt() {
        val prompt = _uiState.value.prompt.trim()
        if (prompt.isEmpty() || _uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, reply = null, tokenCount = null, error = null)
            }
            try {
                val tokenCount = model.countTokens(prompt).totalTokens.toLong()
                _uiState.update { it.copy(tokenCount = tokenCount) }

                val reply = model.generateContent(prompt).text
                _uiState.update { it.copy(reply = reply ?: "No text was returned.") }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(error = exception.localizedMessage ?: "Something went wrong. Please try again.")
                }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}