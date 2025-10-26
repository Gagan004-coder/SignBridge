package com.accessicomm.app.ui.screens.sign_translator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.accessicomm.app.R
import com.accessicomm.app.ui.components.LoadingButton
import com.accessicomm.app.ui.theme.AccessiCommTheme
import com.accessicomm.app.ui.viewmodel.SignLanguageViewModel

/**
 * Sign Language Translator Screen
 * 
 * Features:
 * - Real-time sign language detection
 * - Camera preview with hand tracking
 * - Translation display with confidence scores
 * - Text-to-sign animation
 * - Offline mode support
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignTranslatorScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SignLanguageViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isActive by viewModel.isActive.collectAsStateWithLifecycle()
    val latestDetection by viewModel.latestDetection.collectAsStateWithLifecycle()
    val detectedHands by viewModel.latestHands.collectAsStateWithLifecycle()
    val latestGesture by viewModel.latestGesture.collectAsStateWithLifecycle()
    
    // Initialize the service when the screen is first loaded
    LaunchedEffect(Unit) {
        if (!uiState.isInitialized) {
            viewModel.initialize()
        }
    }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top App Bar
        TopAppBar(
            title = {
                Text(stringResource(R.string.nav_sign_translator))
            },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            },
            actions = {
                IconButton(onClick = { /* Settings */ }) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Settings,
                        contentDescription = "Settings"
                    )
                }
            }
        )
        
        // Main content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Camera preview placeholder
            CameraPreviewCard(
                isActive = isActive,
                isLoading = uiState.isLoading,
                onStartStop = { viewModel.toggleDetection() }
            )
            
            // Current detection result
            if (latestDetection != null) {
                DetectionResultCard(
                    detection = latestDetection!!,
                    onClear = { viewModel.clearHistory() }
                )
            }
            
            // Hand tracking info
            if (detectedHands.isNotEmpty()) {
                HandTrackingCard(
                    hands = detectedHands,
                    gesture = latestGesture
                )
            }
            
            // Detection statistics
            DetectionStatsCard(
                stats = viewModel.getDetectionStats()
            )
            
            // Quick phrases
            QuickPhrasesCard(
                onPhraseSelected = { phrase ->
                    // Handle phrase selection
                }
            )
            
            // Control buttons
            ControlButtonsCard(
                isActive = isActive,
                isLoading = uiState.isLoading,
                onToggleDetection = { viewModel.toggleDetection() },
                onTextToSign = { /* Navigate to text-to-sign */ },
                onSettings = { /* Navigate to settings */ }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SignTranslatorScreenPreview() {
    AccessiCommTheme {
        SignTranslatorScreen(
            onNavigateBack = {}
        )
    }
}

@Composable
private fun CameraPreviewCard(
    isActive: Boolean,
    isLoading: Boolean,
    onStartStop: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = "Initializing...",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else if (isActive) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "📹",
                        style = MaterialTheme.typography.displayMedium
                    )
                    Text(
                        text = "Camera Active",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Show your signs to the camera",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "📷",
                        style = MaterialTheme.typography.displayMedium
                    )
                    Text(
                        text = "Camera Inactive",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Tap start to begin sign detection",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun DetectionResultCard(
    detection: com.accessicomm.app.ml.sign_language.SignLanguageResult,
    onClear: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Translation:",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = detection.sign,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Confidence indicator
            val confidenceColor = when (detection.confidenceLevel) {
                com.accessicomm.app.ml.sign_language.ConfidenceLevel.HIGH -> MaterialTheme.colorScheme.primary
                com.accessicomm.app.ml.sign_language.ConfidenceLevel.MEDIUM -> MaterialTheme.colorScheme.secondary
                com.accessicomm.app.ml.sign_language.ConfidenceLevel.LOW -> MaterialTheme.colorScheme.error
                com.accessicomm.app.ml.sign_language.ConfidenceLevel.VERY_LOW -> MaterialTheme.colorScheme.error
            }
            
            Text(
                text = "Confidence: ${(detection.confidence * 100).toInt()}%",
                style = MaterialTheme.typography.bodyMedium,
                color = confidenceColor
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            TextButton(onClick = onClear) {
                Text("Clear")
            }
        }
    }
}

@Composable
private fun HandTrackingCard(
    hands: List<com.accessicomm.app.ml.hand_tracking.HandDetection>,
    gesture: com.accessicomm.app.ml.hand_tracking.GestureAnalysis?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Hand Tracking",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Detected hands: ${hands.size}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            
            if (gesture != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Gesture: ${gesture.gestureType.displayName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

@Composable
private fun DetectionStatsCard(
    stats: com.accessicomm.app.service.DetectionStats
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Detection Statistics",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Total detections:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stats.totalDetections.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Average confidence:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${(stats.averageConfidence * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            
            if (stats.mostDetectedSign != "None") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Most detected:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stats.mostDetectedSign,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickPhrasesCard(
    onPhraseSelected: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Quick Phrases",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Hello", "Thank you", "Help", "Yes", "No").forEach { phrase ->
                    OutlinedButton(
                        onClick = { onPhraseSelected(phrase) }
                    ) {
                        Text(phrase)
                    }
                }
            }
        }
    }
}

@Composable
private fun ControlButtonsCard(
    isActive: Boolean,
    isLoading: Boolean,
    onToggleDetection: () -> Unit,
    onTextToSign: () -> Unit,
    onSettings: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LoadingButton(
                    onClick = onToggleDetection,
                    isLoading = isLoading,
                    enabled = !isLoading,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isActive) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                ) {
                    Text(
                        text = if (isActive) "Stop" else "Start",
                        color = if (isActive) {
                            MaterialTheme.colorScheme.onError
                        } else {
                            MaterialTheme.colorScheme.onPrimary
                        }
                    )
                }
                
                OutlinedButton(
                    onClick = onTextToSign,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Text to Sign")
                }
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = onSettings,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Settings")
                }
                
                OutlinedButton(
                    onClick = { /* Export data */ },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Export")
                }
            }
        }
    }
}
