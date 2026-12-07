package com.muazdev26.androidaiseries

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SamplingUiState(
    val temperature: Double = 1.0,
    val topK: Int = Sampler.scores.size,
    val topP: Double = 1.0,
    val probabilities: Map<String, Double> = Sampler.probabilities(Sampler.scores, temperature),
    val shortlist: Map<String, Double> = Sampler.shortlist(probabilities, topK, topP),
    val pickCounts: Map<String, Int>? = null
)

class SamplingViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(SamplingUiState())
    val uiState = _uiState.asStateFlow()

    fun onTemperatureChange(temperature: Float) {
        updateParameters { it.copy(temperature = temperature.toDouble().coerceIn(0.1, 2.0)) }
    }

    fun onTopKChange(topK: Float) {
        updateParameters { it.copy(topK = topK.toInt().coerceIn(1, Sampler.scores.size)) }
    }

    fun onTopPChange(topP: Float) {
        updateParameters { it.copy(topP = topP.toDouble().coerceIn(0.1, 1.0)) }
    }

    fun pickTwentyWords() {
        val currentState = _uiState.value
        val counts = Sampler.scores.keys.associateWithTo(linkedMapOf()) { 0 }
        repeat(20) {
            val word = Sampler.pick(currentState.shortlist)
            counts[word] = counts.getValue(word) + 1
        }
        _uiState.update { it.copy(pickCounts = counts) }
    }

    private fun updateParameters(transform: (SamplingUiState) -> SamplingUiState) {
        _uiState.update { currentState ->
            val updated = transform(currentState)
            val probabilities = Sampler.probabilities(Sampler.scores, updated.temperature)
            val shortlist = Sampler.shortlist(probabilities, updated.topK, updated.topP)
            updated.copy(
                probabilities = probabilities,
                shortlist = shortlist,
                pickCounts = null
            )
        }
    }
}