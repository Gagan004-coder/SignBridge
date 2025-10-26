package com.accessicomm.app.ui.screens.visual_assistant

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
import com.accessicomm.app.ui.viewmodel.VisualAssistanceViewModel

/**
 * Visual Assistant Screen
 * 
 * Features:
 * - Real-time object detection
 * - OCR text recognition
 * - Face recognition
 * - Scene description
 * - Accessibility-friendly descriptions
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisualAssistantScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: VisualAssistanceViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isActive by viewModel.isActive.collectAsStateWithLifecycle()
    val latestObjects by viewModel.latestObjects.collectAsStateWithLifecycle()
    val latestText by viewModel.latestText.collectAsStateWithLifecycle()
    val latestFaces by viewModel.latestFaces.collectAsStateWithLifecycle()
    val latestSceneDescription by viewModel.latestSceneDescription.collectAsStateWithLifecycle()
    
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
                Text(stringResource(R.string.nav_visual_assistant))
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
                onStartStop = { viewModel.toggleAssistance() }
            )
            
            // Scene description
            if (latestSceneDescription != null) {
                SceneDescriptionCard(
                    sceneDescription = latestSceneDescription!!,
                    onClear = { viewModel.clearHistory() }
                )
            }
            
            // Objects detected
            if (latestObjects.isNotEmpty()) {
                ObjectsDetectedCard(
                    objects = latestObjects
                )
            }
            
            // Text detected
            if (latestText != null && latestText!!.hasText) {
                TextDetectedCard(
                    text = latestText!!
                )
            }
            
            // Faces detected
            if (latestFaces.isNotEmpty()) {
                FacesDetectedCard(
                    faces = latestFaces
                )
            }
            
            // Analysis statistics
            AnalysisStatsCard(
                stats = viewModel.getAnalysisStats()
            )
            
            // Control buttons
            ControlButtonsCard(
                isActive = isActive,
                isLoading = uiState.isLoading,
                onToggleAssistance = { viewModel.toggleAssistance() },
                onAnalyzeImage = { /* Navigate to image analysis */ },
                onSettings = { /* Navigate to settings */ }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun VisualAssistantScreenPreview() {
    AccessiCommTheme {
        VisualAssistantScreen(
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
                        text = "👁️",
                        style = MaterialTheme.typography.displayMedium
                    )
                    Text(
                        text = "Analyzing Scene",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Detecting objects, text, and faces",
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
                        text = "Tap start to begin visual analysis",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun SceneDescriptionCard(
    sceneDescription: com.accessicomm.app.ml.scene_description.SceneDescription,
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
                text = "Scene Description:",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = sceneDescription.fullDescription,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Start
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            TextButton(onClick = onClear) {
                Text("Clear")
            }
        }
    }
}

@Composable
private fun ObjectsDetectedCard(
    objects: List<com.accessicomm.app.ml.object_detection.DetectedObject>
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
                text = "Objects Detected (${objects.size}):",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(objects) { obj ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = obj.className,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "${(obj.confidence * 100).toInt()}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TextDetectedCard(
    text: com.accessicomm.app.ml.ocr.OCRResult
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Text Detected:",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = text.fullText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = "${text.wordCount} words, ${text.lineCount} lines",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun FacesDetectedCard(
    faces: List<com.accessicomm.app.ml.face_recognition.RecognizedFace>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Faces Detected (${faces.size}):",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(faces) { face ->
                    val profile = face.profile
                    val description = if (profile != null) {
                        "Recognized: ${profile.name}"
                    } else {
                        "Unknown person"
                    }
                    
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun AnalysisStatsCard(
    stats: com.accessicomm.app.service.AnalysisStats
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Analysis Statistics",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Total analyses:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stats.totalAnalyses.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "With objects:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stats.analysesWithObjects.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "With text:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stats.analysesWithText.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "With faces:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stats.analysesWithFaces.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun ControlButtonsCard(
    isActive: Boolean,
    isLoading: Boolean,
    onToggleAssistance: () -> Unit,
    onAnalyzeImage: () -> Unit,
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
                    onClick = onToggleAssistance,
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
                    onClick = onAnalyzeImage,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Analyze Image")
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