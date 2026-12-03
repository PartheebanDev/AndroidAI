package com.parthee.cleanarchitecture.sampler

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SamplingPlaygroundState(
    val temperature: Float = 1.0f,
    val topK: Int = 6,
    val topP: Float = 1.0f,
    val scores: Map<String, Double> = Sampler.defaultScores,
    val probabilities: Map<String, Double> = emptyMap(),
    val shortlistStatus: Map<String, Boolean> = emptyMap(),
    val pickCounts: Map<String, Int> = emptyMap()
)

class SamplingPlaygroundViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(SamplingPlaygroundState())
    val uiState: StateFlow<SamplingPlaygroundState> = _uiState.asStateFlow()

    init {
        recalculate(state = _uiState.value)
        // Initialize pick counts to 0 for all words
        _uiState.update { state ->
            state.copy(pickCounts = state.scores.keys.associateWith { 0 })
        }
    }

    fun updateTemperature(temp: Float) {
        _uiState.update { it.copy(temperature = temp) }
        recalculate()
    }

    fun updateTopK(k: Int) {
        _uiState.update { it.copy(topK = k) }
        recalculate()
    }

    fun updateTopP(p: Float) {
        _uiState.update { it.copy(topP = p) }
        recalculate()
    }

    fun pick20Words() {
        val currentState = _uiState.value
        val keptProbs = currentState.probabilities.filter { (word, _) ->
            currentState.shortlistStatus[word] == true
        }
        if (keptProbs.isEmpty()) return

        // Normalize kept probabilities to sum to 1.0
        val sum = keptProbs.values.sum()
        val normalized = if (sum > 0.0) {
            keptProbs.mapValues { it.value / sum }
        } else {
            keptProbs
        }

        val newCounts = currentState.pickCounts.toMutableMap()
        repeat(20) {
            val picked = Sampler.pick(normalized)
            if (picked.isNotEmpty()) {
                newCounts[picked] = (newCounts[picked] ?: 0) + 1
            }
        }

        _uiState.update { it.copy(pickCounts = newCounts) }
    }

    private fun recalculate(state: SamplingPlaygroundState = _uiState.value) {
        val probs = Sampler.probabilities(state.scores, state.temperature.toDouble())
        val shortlist = Sampler.shortlist(probs, state.topK, state.topP.toDouble())
        _uiState.update {
            it.copy(
                probabilities = probs,
                shortlistStatus = shortlist
            )
        }
    }
}
