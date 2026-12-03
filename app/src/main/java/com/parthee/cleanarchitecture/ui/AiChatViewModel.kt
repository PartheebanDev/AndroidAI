package com.parthee.cleanarchitecture.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.TimeSource

data class AiChatState(
    val prompt: String = "",
    val reply: String = "",
    val tokenCount: Int? = null,
    val isLoading: Boolean = false,
    val isStreaming: Boolean = false,
    val ttftMs: Long? = null,
    val totalTimeSec: Double? = null,
    val error: String? = null
)

private const val TAG = "AiChatViewModel"
class AiChatViewModel : ViewModel() {
    private val model = Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel("gemini-3.5-flash-lite")

    private val _uiState = MutableStateFlow(AiChatState())
    val uiState: StateFlow<AiChatState> = _uiState.asStateFlow()

    private var currentJob: Job? = null

    fun onPromptChanged(newPrompt: String) {
        _uiState.update { it.copy(prompt = newPrompt, error = null) }
    }

    fun sendPrompt() {
        val currentPrompt = _uiState.value.prompt.trim()
        if (currentPrompt.isEmpty()) return

        currentJob?.cancel()
        currentJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    isStreaming = true,
                    error = null,
                    reply = "",
                    tokenCount = null,
                    ttftMs = null,
                    totalTimeSec = null
                )
            }

            val startTime = TimeSource.Monotonic.markNow()
            var ttft: Long? = null

            try {
                // Keep yesterday's token count
                val tokenResponse = model.countTokens(currentPrompt)
                val tokens = tokenResponse.totalTokens

                var fullText = ""
                model.generateContentStream(currentPrompt).collect { chunk ->
                    if (ttft == null) {
                        ttft = startTime.elapsedNow().inWholeMilliseconds
                        Log.d(TAG, "sendPrompt: $ttft")
                    }
                    val chunkText = chunk.text ?: ""
                    fullText += chunkText
                    val elapsedTotal = startTime.elapsedNow().inWholeMilliseconds / 1000.0

                    _uiState.update {
                        it.copy(
                            reply = fullText,
                            tokenCount = tokens,
                            ttftMs = ttft,
                            totalTimeSec = elapsedTotal,
                            isLoading = false,
                            isStreaming = true
                        )
                    }
                }

                val finalTotal = startTime.elapsedNow().inWholeMilliseconds / 1000.0
                _uiState.update {
                    it.copy(
                        isStreaming = false,
                        isLoading = false,
                        totalTimeSec = finalTotal
                    )
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                val finalTotal = startTime.elapsedNow().inWholeMilliseconds / 1000.0
                _uiState.update {
                    it.copy(
                        isStreaming = false,
                        isLoading = false,
                        totalTimeSec = finalTotal
                    )
                }
            } catch (e: Exception) {
                val finalTotal = startTime.elapsedNow().inWholeMilliseconds / 1000.0
                _uiState.update {
                    it.copy(
                        isStreaming = false,
                        isLoading = false,
                        totalTimeSec = finalTotal,
                        error = e.localizedMessage ?: "An error occurred"
                    )
                }
            }
        }
    }

    fun cancelGeneration() {
        currentJob?.cancel()
        currentJob = null
        _uiState.update {
            it.copy(
                isStreaming = false,
                isLoading = false
            )
        }
    }
}
