package com.parthee.cleanarchitecture.roast

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RoastState(
    val codeInput: String = "",
    val selectedStyle: Style = Style.EXAMPLES,
    val isStreaming: Boolean = false,
    val rawReply: String = "",
    val roast: String = "",
    val fix: String = "",
    val score: Int = 0,
    val animatedScore: Int = 0,
    val error: String? = null
)

class RoastViewModel : ViewModel() {
    private val modelCache = mutableMapOf<Style, com.google.firebase.ai.GenerativeModel>()

    private val _uiState = MutableStateFlow(RoastState())
    val uiState: StateFlow<RoastState> = _uiState.asStateFlow()

    private var roastJob: Job? = null

    fun onCodeChanged(code: String) {
        _uiState.update { it.copy(codeInput = code, error = null) }
    }

    fun onStyleSelected(style: Style) {
        _uiState.update { it.copy(selectedStyle = style) }
    }

    private fun getModel(style: Style): com.google.firebase.ai.GenerativeModel {
        return modelCache.getOrPut(style) {
            modelFor(style)
        }
    }

    fun roastCode() {
        val code = _uiState.value.codeInput.trim()
        if (code.isEmpty()) {
            _uiState.update { it.copy(error = "Please paste some Kotlin code to roast!") }
            return
        }

        roastJob?.cancel()
        roastJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isStreaming = true,
                    rawReply = "",
                    roast = "",
                    fix = "",
                    score = 0,
                    animatedScore = 0,
                    error = null
                )
            }

            try {
                val model = getModel(_uiState.value.selectedStyle)
                val prompt = "Roast this Kotlin code:\n```kotlin\n$code\n```"
                
                var fullText = ""
                model.generateContentStream(prompt).collect { chunk ->
                    val chunkText = chunk.text ?: ""
                    fullText += chunkText
                    parseAndBubble(fullText)
                }

                _uiState.update { it.copy(isStreaming = false) }
                animateScoreUp(_uiState.value.score)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isStreaming = false,
                        error = e.localizedMessage ?: "An error occurred during roasting."
                    )
                }
            }
        }
    }

    private fun parseAndBubble(text: String) {
        val roastResult = extractLabel(text, "Roast:")
        val fixResult = extractLabel(text, "Fix:")
        val scoreResult = extractLabel(text, "Score:")

        val scoreInt = scoreResult.trim().filter { it.isDigit() }.toIntOrNull() ?: 5

        if (roastResult.isEmpty() && fixResult.isEmpty() && scoreResult.isEmpty()) {
            // Fallback: if labels are missing, show plain reply
            _uiState.update {
                it.copy(
                    rawReply = text,
                    roast = text,
                    fix = "",
                    score = 5
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    rawReply = text,
                    roast = roastResult.ifEmpty { "No roast provided." },
                    fix = fixResult.ifEmpty { "// No fix provided." },
                    score = scoreInt.coerceIn(0, 10)
                )
            }
        }
    }

    private fun extractLabel(text: String, label: String): String {
        val startIndex = text.indexOf(label, ignoreCase = true)
        if (startIndex == -1) return ""
        val contentStart = startIndex + label.length
        
        val nextLabels = listOf("Roast:", "Fix:", "Score:").map { 
            text.indexOf(it, contentStart, ignoreCase = true) 
        }.filter { it != -1 }

        val endIndex = if (nextLabels.isNotEmpty()) {
            nextLabels.minOrNull() ?: text.length
        } else {
            text.length
        }

        return text.substring(contentStart, endIndex).trim()
    }

    private suspend fun animateScoreUp(targetScore: Int) {
        for (i in 0..targetScore) {
            _uiState.update { it.copy(animatedScore = i) }
            delay(80)
        }
    }
}
