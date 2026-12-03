package com.parthee.cleanarchitecture.sampler

import kotlin.math.exp
import kotlin.random.Random

object Sampler {
    val defaultScores: Map<String, Double> = mapOf(
        "flexible" to 5.0,
        "open" to 4.5,
        "powerful" to 4.0,
        "customizable" to 3.5,
        "fun" to 2.0,
        "fast" to 1.0
    )

    fun probabilities(scores: Map<String, Double>, temperature: Double): Map<String, Double> {
        val effectiveTemp = if (temperature <= 0.0) 0.1 else temperature
        val scaled = scores.mapValues { it.value / effectiveTemp }
        val maxScore = scaled.values.maxOrNull() ?: 0.0
        val exps = scaled.mapValues { exp(it.value - maxScore) }
        val sum = exps.values.sum()
        return exps.mapValues { if (sum == 0.0) 0.0 else it.value / sum }
    }

    /**
     * Determines which words are kept after applying Top-K and Top-P (nucleus) filtering.
     * Returns a map of word to Boolean (true if kept, false if filtered out / greyed out).
     */
    fun shortlist(probabilities: Map<String, Double>, topK: Int, topP: Double): Map<String, Boolean> {
        if (probabilities.isEmpty()) return emptyMap()

        // Sort by probability descending
        val sorted = probabilities.entries.sortedByDescending { it.value }

        // 1. Top-K filtering: keep top K
        val topKEntries = sorted.take(topK.coerceAtLeast(1))
        val topKWords = topKEntries.map { it.key }.toSet()

        // 2. Top-P (nucleus) filtering: keep items until cumulative probability exceeds topP
        var cumulative = 0.0
        val topPWords = mutableSetOf<String>()
        for (entry in sorted) {
            topPWords.add(entry.key)
            cumulative += entry.value
            if (cumulative >= topP) {
                break
            }
        }

        // A word is kept only if it satisfies both Top-K and Top-P
        return probabilities.keys.associateWith { word ->
            val passesTopK = word in topKWords
            val passesTopP = word in topPWords
            passesTopK && passesTopP
        }
    }

    fun pick(probabilities: Map<String, Double>): String {
        if (probabilities.isEmpty()) return ""
        val roll = Random.nextDouble()
        var cumulative = 0.0
        for ((word, prob) in probabilities) {
            cumulative += prob
            if (roll <= cumulative) {
                return word
            }
        }
        return probabilities.keys.last()
    }
}
