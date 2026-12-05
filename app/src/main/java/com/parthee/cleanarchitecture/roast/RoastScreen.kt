package com.parthee.cleanarchitecture.roast

import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoastScreen(
    viewModel: RoastViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    val graphicsLayer = rememberGraphicsLayer()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🔥 Roast My Code") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Code Input Box (Monospace)
            OutlinedTextField(
                value = state.codeInput,
                onValueChange = { viewModel.onCodeChanged(it) },
                label = { Text("Paste your Kotlin code here") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                textStyle = LocalTextStyle.current.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp
                ),
                maxLines = 10
            )

            // Style FilterChips: Plain, Persona, Persona + examples
            Text("Select Roaster Style:", style = MaterialTheme.typography.labelMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.selectedStyle == Style.PLAIN,
                    onClick = { viewModel.onStyleSelected(Style.PLAIN) },
                    label = { Text("Plain") }
                )
                FilterChip(
                    selected = state.selectedStyle == Style.PERSONA,
                    onClick = { viewModel.onStyleSelected(Style.PERSONA) },
                    label = { Text("Persona") }
                )
                FilterChip(
                    selected = state.selectedStyle == Style.EXAMPLES,
                    onClick = { viewModel.onStyleSelected(Style.EXAMPLES) },
                    label = { Text("Persona + examples") }
                )
            }

            // Roast me Button
            Button(
                onClick = { viewModel.roastCode() },
                enabled = !state.isStreaming && state.codeInput.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.isStreaming) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Roasting...")
                } else {
                    Text("🔥 Roast me")
                }
            }

            // Error message
            if (state.error != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.error!!,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            // Roast Card (Shareable Area)
            if (state.roast.isNotBlank() || state.isStreaming) {
                val scoreColor = when (state.animatedScore) {
                    in 0..4 -> Color(0xFFEF5350) // Red
                    in 5..7 -> Color(0xFFFFB74D) // Amber
                    else -> Color(0xFF66BB6A) // Green
                }

                val codeLines = state.codeInput.lines()
                val displayCode = if (codeLines.size > 6) {
                    codeLines.take(6).joinToString("\n") + "\n// ... (${codeLines.size - 6} more lines)"
                } else {
                    state.codeInput
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
                ) {
                    Box(
                        modifier = Modifier
                            .drawWithCache {
                                onDrawWithContent {
                                    graphicsLayer.record {
                                        this@onDrawWithContent.drawContent()
                                    }
                                    drawContent()
                                }
                            }
                            .background(Color(0xFF1E1E1E))
                            .padding(20.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // User Code Snippet (Monospace, max 6 lines)
                            Surface(
                                color = Color(0xFF2D2D2D),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = displayCode.ifBlank { "// No code provided" },
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    color = Color(0xFFD4D4D4),
                                    modifier = Modifier.padding(12.dp)
                                )
                            }

                            // Score & Roast
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Roast",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFFFF7043)
                                )
                                Text(
                                    text = "${state.animatedScore}/10",
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = scoreColor
                                )
                            }

                            Text(
                                text = state.roast,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )

                            // Fix Code Block
                            if (state.fix.isNotBlank()) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Suggested Fix",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFF81C784)
                                    )
                                    Surface(
                                        color = Color(0xFF2D2D2D),
                                        shape = MaterialTheme.shapes.small,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = state.fix,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 12.sp,
                                            color = Color(0xFFCE9178),
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // Footer
                            Text(
                                text = "Roasted by my own AI app · #31DaysOfAndroidAI",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF888888)
                            )
                        }
                    }
                }

                // Share Button
                Button(
                    onClick = {
                        coroutineScope.launch {
                            val bitmap = graphicsLayer.toImageBitmap()
                            val cachePath = File(context.cacheDir, "images")
                            cachePath.mkdirs()
                            val file = File(cachePath, "roast_card_${System.currentTimeMillis()}.png")
                            val androidBitmap = bitmap.asAndroidBitmap()
                            FileOutputStream(file).use { out ->
                                androidBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                            }
                            val uri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                file
                            )
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "image/png"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Roast Card"))
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Text("📤 Share Roast Card")
                }
            }
        }
    }
}
