package com.parthee.cleanarchitecture.sampler

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SamplingPlaygroundScreen(
    viewModel: SamplingPlaygroundViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sampling Playground") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Sentence Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Sentence Prompt",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "The best thing about Android is that it's ___",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // Sliders Section
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Sampling Parameters",
                        style = MaterialTheme.typography.titleMedium
                    )

                    // Temperature Slider
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Temperature", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                String.format(Locale.getDefault(), "%.2f", state.temperature),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Slider(
                            value = state.temperature,
                            onValueChange = { viewModel.updateTemperature(it) },
                            valueRange = 0.1f..2.0f
                        )
                    }

                    // Top-K Slider
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Top-K", style = MaterialTheme.typography.bodyMedium)
                            Text("${state.topK}", style = MaterialTheme.typography.bodyMedium)
                        }
                        Slider(
                            value = state.topK.toFloat(),
                            onValueChange = { viewModel.updateTopK(it.toInt()) },
                            valueRange = 1f..6f,
                            steps = 4
                        )
                    }

                    // Top-P Slider
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Top-P (Nucleus)", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                String.format(Locale.getDefault(), "%.2f", state.topP),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Slider(
                            value = state.topP,
                            onValueChange = { viewModel.updateTopP(it) },
                            valueRange = 0.1f..1.0f
                        )
                    }
                }
            }

            // Pick 20 words action button
            Button(
                onClick = { viewModel.pick20Words() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Pick 20 words")
            }

            // Word Probabilities & Bars Section
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Word Probabilities & Shortlist",
                        style = MaterialTheme.typography.titleMedium
                    )

                    // Sort words by score descending
                    val sortedWords = state.scores.entries.sortedByDescending { it.value }.map { it.key }

                    for (word in sortedWords) {
                        val prob = state.probabilities[word] ?: 0.0
                        val isKept = state.shortlistStatus[word] == true
                        val pickCount = state.pickCounts[word] ?: 0
                        val percentage = (prob * 100).toFloat()

                        val contentColor = if (isKept) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            Color.Gray
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = word,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = contentColor
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = String.format(Locale.getDefault(), "Picked: %d", pickCount),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = contentColor
                                    )
                                    Text(
                                        text = String.format(Locale.getDefault(), "%.1f%%", percentage),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = contentColor
                                    )
                                }
                            }

                            LinearProgressIndicator(
                                progress = { percentage / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp),
                                color = if (isKept) MaterialTheme.colorScheme.primary else Color.LightGray,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
