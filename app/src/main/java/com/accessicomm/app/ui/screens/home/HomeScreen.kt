package com.accessicomm.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.accessicomm.app.R
import com.accessicomm.app.ui.components.FeatureCard
import com.accessicomm.app.ui.components.QuickActionCard
import com.accessicomm.app.ui.theme.AccessiCommTheme

/**
 * Home screen - Main dashboard for AccessiComm
 * 
 * Features:
 * - Quick access to all major features
 * - Emergency SOS button (prominent)
 * - Recent activity
 * - Accessibility shortcuts
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToSignTranslator: () -> Unit,
    onNavigateToVisualAssistant: () -> Unit,
    onNavigateToMessages: () -> Unit,
    onNavigateToEmergency: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome header
        item {
            WelcomeHeader(onNavigateToProfile = onNavigateToProfile)
        }
        
        // Emergency SOS section
        item {
            EmergencySection(
                onEmergencyClick = onNavigateToEmergency
            )
        }
        
        // Quick actions
        item {
            QuickActionsSection(
                onSignTranslatorClick = onNavigateToSignTranslator,
                onVisualAssistantClick = onNavigateToVisualAssistant,
                onMessagesClick = onNavigateToMessages
            )
        }
        
        // Main features
        item {
            MainFeaturesSection(
                onSignTranslatorClick = onNavigateToSignTranslator,
                onVisualAssistantClick = onNavigateToVisualAssistant,
                onMessagesClick = onNavigateToMessages,
                onSettingsClick = onNavigateToSettings
            )
        }
        
        // Recent activity
        item {
            RecentActivitySection()
        }
    }
}

@Composable
private fun WelcomeHeader(onNavigateToProfile: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Welcome to AccessiComm",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Start
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Your inclusive communication platform",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Start
                )
            }
            
            IconButton(onClick = onNavigateToProfile) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.Person,
                    contentDescription = "Profile",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun EmergencySection(
    onEmergencyClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🚨",
                style = MaterialTheme.typography.displayMedium
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = stringResource(R.string.emergency_sos),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Button(
                onClick = onEmergencyClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Activate Emergency Alert",
                    color = MaterialTheme.colorScheme.onError
                )
            }
        }
    }
}

@Composable
private fun QuickActionsSection(
    onSignTranslatorClick: () -> Unit,
    onVisualAssistantClick: () -> Unit,
    onMessagesClick: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Quick Actions",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                QuickActionCard(
                    title = "Sign Language",
                    icon = "👋",
                    onClick = onSignTranslatorClick
                )
            }
            
            item {
                QuickActionCard(
                    title = "Visual Assistant",
                    icon = "👁️",
                    onClick = onVisualAssistantClick
                )
            }
            
            item {
                QuickActionCard(
                    title = "Messages",
                    icon = "💬",
                    onClick = onMessagesClick
                )
            }
        }
    }
}

@Composable
private fun MainFeaturesSection(
    onSignTranslatorClick: () -> Unit,
    onVisualAssistantClick: () -> Unit,
    onMessagesClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Main Features",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FeatureCard(
                    title = stringResource(R.string.nav_sign_translator),
                    description = "Real-time sign language translation",
                    icon = "👋",
                    onClick = onSignTranslatorClick
                )
            }
            
            item {
                FeatureCard(
                    title = stringResource(R.string.nav_visual_assistant),
                    description = "Object detection, OCR, and scene description",
                    icon = "👁️",
                    onClick = onVisualAssistantClick
                )
            }
            
            item {
                FeatureCard(
                    title = stringResource(R.string.nav_messages),
                    description = "Multi-modal messaging platform",
                    icon = "💬",
                    onClick = onMessagesClick
                )
            }
            
            item {
                FeatureCard(
                    title = stringResource(R.string.nav_settings),
                    description = "Accessibility and app settings",
                    icon = "⚙️",
                    onClick = onSettingsClick
                )
            }
        }
    }
}

@Composable
private fun RecentActivitySection() {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Recent Activity",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "No recent activity",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                
                Text(
                    text = "Start using AccessiComm features to see your activity here",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    AccessiCommTheme {
        HomeScreen(
            onNavigateToSignTranslator = {},
            onNavigateToVisualAssistant = {},
            onNavigateToMessages = {},
            onNavigateToEmergency = {},
            onNavigateToSettings = {},
            onNavigateToProfile = {}
        )
    }
}
