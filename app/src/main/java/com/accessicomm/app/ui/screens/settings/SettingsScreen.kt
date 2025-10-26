package com.accessicomm.app.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.accessicomm.app.R
import com.accessicomm.app.ui.theme.AccessiCommTheme

/**
 * Settings Screen
 * 
 * Features:
 * - Accessibility settings
 * - Communication preferences
 * - Privacy controls
 * - App configuration
 * - About information
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var highContrast by remember { mutableStateOf(false) }
    var largeText by remember { mutableStateOf(false) }
    var hapticFeedback by remember { mutableStateOf(true) }
    var voiceCommands by remember { mutableStateOf(false) }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top App Bar
        TopAppBar(
            title = {
                Text(stringResource(R.string.nav_settings))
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
        
        // Settings content
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Accessibility section
            item {
                SettingsSection(
                    title = stringResource(R.string.settings_accessibility),
                    items = listOf(
                        SettingsItem(
                            title = stringResource(R.string.accessibility_high_contrast),
                            subtitle = "Increase contrast for better visibility",
                            type = SettingsItemType.Switch(highContrast) { highContrast = it }
                        ),
                        SettingsItem(
                            title = stringResource(R.string.accessibility_large_text),
                            subtitle = "Make text larger and easier to read",
                            type = SettingsItemType.Switch(largeText) { largeText = it }
                        ),
                        SettingsItem(
                            title = stringResource(R.string.accessibility_screen_reader),
                            subtitle = "Enable screen reader support",
                            type = SettingsItemType.Switch(false) { }
                        ),
                        SettingsItem(
                            title = stringResource(R.string.accessibility_voice_commands),
                            subtitle = "Control app with voice commands",
                            type = SettingsItemType.Switch(voiceCommands) { voiceCommands = it }
                        ),
                        SettingsItem(
                            title = stringResource(R.string.accessibility_haptic_feedback),
                            subtitle = "Vibration feedback for interactions",
                            type = SettingsItemType.Switch(hapticFeedback) { hapticFeedback = it }
                        )
                    )
                )
            }
            
            // Communication section
            item {
                SettingsSection(
                    title = stringResource(R.string.settings_communication),
                    items = listOf(
                        SettingsItem(
                            title = "Preferred Language",
                            subtitle = "English",
                            type = SettingsItemType.Action { }
                        ),
                        SettingsItem(
                            title = "TTS Voice",
                            subtitle = "Default",
                            type = SettingsItemType.Action { }
                        ),
                        SettingsItem(
                            title = "Sign Language",
                            subtitle = "American Sign Language (ASL)",
                            type = SettingsItemType.Action { }
                        ),
                        SettingsItem(
                            title = "Message Notifications",
                            subtitle = "All messages",
                            type = SettingsItemType.Action { }
                        )
                    )
                )
            }
            
            // Privacy section
            item {
                SettingsSection(
                    title = stringResource(R.string.settings_privacy),
                    items = listOf(
                        SettingsItem(
                            title = "Data Collection",
                            subtitle = "Help improve the app",
                            type = SettingsItemType.Switch(true) { }
                        ),
                        SettingsItem(
                            title = "Analytics",
                            subtitle = "Anonymous usage data",
                            type = SettingsItemType.Switch(true) { }
                        ),
                        SettingsItem(
                            title = "Location Sharing",
                            subtitle = "Share location in emergencies",
                            type = SettingsItemType.Switch(true) { }
                        ),
                        SettingsItem(
                            title = "Privacy Policy",
                            subtitle = "View our privacy policy",
                            type = SettingsItemType.Action { }
                        )
                    )
                )
            }
            
            // About section
            item {
                SettingsSection(
                    title = stringResource(R.string.settings_about),
                    items = listOf(
                        SettingsItem(
                            title = "App Version",
                            subtitle = "1.0.0",
                            type = SettingsItemType.Info
                        ),
                        SettingsItem(
                            title = "Terms of Service",
                            subtitle = "View terms and conditions",
                            type = SettingsItemType.Action { }
                        ),
                        SettingsItem(
                            title = "Help & Support",
                            subtitle = "Get help and contact support",
                            type = SettingsItemType.Action { }
                        ),
                        SettingsItem(
                            title = "Rate App",
                            subtitle = "Rate us on Google Play",
                            type = SettingsItemType.Action { }
                        )
                    )
                )
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    items: List<SettingsItem>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            items.forEach { item ->
                SettingsItemRow(item = item)
                
                if (item != items.last()) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsItemRow(
    item: SettingsItem
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            if (item.subtitle.isNotEmpty()) {
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }
        
        when (item.type) {
            is SettingsItemType.Switch -> {
                Switch(
                    checked = item.type.checked,
                    onCheckedChange = item.type.onCheckedChange
                )
            }
            is SettingsItemType.Action -> {
                IconButton(onClick = item.type.onClick) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.ChevronRight,
                        contentDescription = "Navigate to ${item.title}",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
            is SettingsItemType.Info -> {
                // No action for info items
            }
        }
    }
}

data class SettingsItem(
    val title: String,
    val subtitle: String = "",
    val type: SettingsItemType
)

sealed class SettingsItemType {
    data class Switch(
        val checked: Boolean,
        val onCheckedChange: (Boolean) -> Unit
    ) : SettingsItemType()
    
    data class Action(
        val onClick: () -> Unit
    ) : SettingsItemType()
    
    object Info : SettingsItemType()
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    AccessiCommTheme {
        SettingsScreen(
            onNavigateBack = {}
        )
    }
}
