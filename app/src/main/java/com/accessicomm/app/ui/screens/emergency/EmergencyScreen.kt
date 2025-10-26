package com.accessicomm.app.ui.screens.emergency

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.accessicomm.app.R
import com.accessicomm.app.ui.theme.AccessiCommTheme

/**
 * Emergency Screen
 * 
 * Features:
 * - SOS emergency alert
 * - Emergency contacts
 * - Medical information display
 * - Location sharing
 * - Quick emergency phrases
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var emergencyActive by remember { mutableStateOf(false) }
    var countdown by remember { mutableStateOf(0) }
    
    // Countdown effect
    LaunchedEffect(emergencyActive) {
        if (emergencyActive) {
            countdown = 5
            while (countdown > 0) {
                kotlinx.coroutines.delay(1000)
                countdown--
            }
            // Emergency would be triggered here
        }
    }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (emergencyActive) {
                    MaterialTheme.colorScheme.errorContainer
                } else {
                    MaterialTheme.colorScheme.background
                }
            )
    ) {
        // Top App Bar
        TopAppBar(
            title = {
                Text(stringResource(R.string.nav_emergency))
            },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack,
                        contentDescription = "Back"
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
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Emergency SOS button
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (emergencyActive) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    }
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🚨",
                        style = MaterialTheme.typography.displayLarge
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = if (emergencyActive) {
                            "Emergency Alert Active!"
                        } else {
                            stringResource(R.string.emergency_sos)
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (emergencyActive) {
                            MaterialTheme.colorScheme.onError
                        } else {
                            MaterialTheme.colorScheme.onErrorContainer
                        },
                        textAlign = TextAlign.Center
                    )
                    
                    if (emergencyActive && countdown > 0) {
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "Alerting emergency contacts in $countdown seconds",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onError,
                            textAlign = TextAlign.Center
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Button(
                        onClick = { 
                            emergencyActive = !emergencyActive
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (emergencyActive) {
                                MaterialTheme.colorScheme.onError
                            } else {
                                MaterialTheme.colorScheme.error
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (emergencyActive) {
                                "Cancel Emergency"
                            } else {
                                "Activate Emergency Alert"
                            },
                            color = if (emergencyActive) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onError
                            }
                        )
                    }
                }
            }
            
            // Emergency contacts
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.emergency_contacts),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    val contacts = listOf(
                        "Mom - +1 (555) 123-4567",
                        "Dad - +1 (555) 234-5678",
                        "Sister - +1 (555) 345-6789"
                    )
                    
                    contacts.forEach { contact ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            
                            Text(
                                text = contact,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
            
            // Quick emergency phrases
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Quick Emergency Phrases",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    val phrases = listOf(
                        "I need help",
                        "Call 911",
                        "I'm lost",
                        "I'm hurt",
                        "Emergency"
                    )
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        phrases.forEach { phrase ->
                            OutlinedButton(
                                onClick = { /* Send phrase */ }
                            ) {
                                Text(phrase)
                            }
                        }
                    }
                }
            }
            
            // Medical information
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Medical Information",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    val medicalInfo = listOf(
                        "Blood Type: O+",
                        "Allergies: None known",
                        "Medications: None",
                        "Conditions: None"
                    )
                    
                    medicalInfo.forEach { info ->
                        Text(
                            text = info,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EmergencyScreenPreview() {
    AccessiCommTheme {
        EmergencyScreen(
            onNavigateBack = {}
        )
    }
}
