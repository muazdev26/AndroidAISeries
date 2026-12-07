package com.muazdev26.androidaiseries

import kotlin.math.exp
import kotlin.random.Random

object Sampler {
    val scores: Map<String, Double> = linkedMapOf(
        "flexible" to 2.5,
        "open" to 2.1,
        "powerful" to 1.8,
        "customizable" to 1.5,
        "innovative" to 1.2,
        "developer-friendly" to 0.8
    )

    fun probabilities(scores: Map<String, Double>, temperature: Double): Map<String, Double> {
        require(scores.isNotEmpty()) { "At least one score is required." }
        require(temperature.isFinite() && temperature > 0.0) { "Temperature must be positive." }
        require(scores.values.all(Double::isFinite)) { "Scores must be finite." }

        val maxScore = scores.values.maxOrNull()!!
        val weights = scores.mapValues { (_, score) -> exp((score - maxScore) / temperature) }
        val totalWeight = weights.values.sum()

        return weights.mapValues { (_, weight) -> weight / totalWeight }
    }

    fun shortlist(words: Map<String, Double>, topK: Int, topP: Double): Map<String, Double> {
        require(topK > 0) { "Top-K must be positive." }
        require(topP.isFinite() && topP in 0.0..1.0) { "Top-P must be between 0 and 1." }
        require(words.values.all { it.isFinite() && it >= 0.0 }) { "Probabilities must be finite and non-negative." }
        if (words.isEmpty()) return emptyMap()

        val topKWords = words.entries.sortedByDescending { it.value }.take(topK)
        val selected = linkedMapOf<String, Double>()
        var cumulativeProbability = 0.0
        for ((word, probability) in topKWords) {
            selected[word] = probability
            cumulativeProbability += probability
            if (cumulativeProbability >= topP) break
        }
        return selected
    }

    fun pick(words: Map<String, Double>): String {
        require(words.isNotEmpty()) { "At least one word is required." }
        require(words.values.all { it.isFinite() && it >= 0.0 }) { "Probabilities must be finite and non-negative." }

        val totalWeight = words.values.sum()
        require(totalWeight > 0.0 && totalWeight.isFinite()) { "At least one probability must be positive." }

        val target = Random.nextDouble(totalWeight)
        var cumulativeProbability = 0.0
        for ((word, probability) in words) {
            cumulativeProbability += probability
            if (target < cumulativeProbability) return word
        }
        return words.keys.last()
    }
}