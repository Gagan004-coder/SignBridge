package com.accessicomm.app.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.accessicomm.app.R
import com.accessicomm.app.data.model.User
import com.accessicomm.app.data.model.AccessibilityMode
import com.accessicomm.app.data.model.HapticIntensity
import com.accessicomm.app.data.model.FontSize
import com.accessicomm.app.ui.components.AccessibleTextField
import com.accessicomm.app.ui.components.AccessibilityModeCard
import com.accessicomm.app.ui.components.LoadingButton
import com.accessicomm.app.ui.theme.AccessiCommTheme

/**
 * Profile Management Screen
 * 
 * Features:
 * - User profile editing
 * - Accessibility settings
 * - Emergency contacts management
 * - Medical information
 * - Account settings
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    user: User,
    onUpdateProfile: (User) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf(user.name) }
    var email by remember { mutableStateOf(user.email) }
    var phone by remember { mutableStateOf(user.phone ?: "") }
    var selectedMode by remember { mutableStateOf(user.accessibilityProfile.primaryMode) }
    var hapticIntensity by remember { mutableStateOf(user.accessibilityProfile.hapticIntensity) }
    var fontSize by remember { mutableStateOf(user.accessibilityProfile.fontSize) }
    var highContrast by remember { mutableStateOf(user.accessibilityProfile.highContrast) }
    var screenReaderEnabled by remember { mutableStateOf(user.accessibilityProfile.screenReaderEnabled) }
    var voiceCommandsEnabled by remember { mutableStateOf(user.accessibilityProfile.voiceCommandsEnabled) }
    var reduceMotion by remember { mutableStateOf(user.accessibilityProfile.reduceMotion) }
    var isLoading by remember { mutableStateOf(false) }
    var showSuccess by remember { mutableStateOf(false) }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top App Bar
        TopAppBar(
            title = {
                Text("Profile Settings")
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
                LoadingButton(
                    onClick = {
                        isLoading = true
                        val updatedUser = user.copy(
                            name = name,
                            email = email,
                            phone = phone.takeIf { it.isNotEmpty() },
                            accessibilityProfile = user.accessibilityProfile.copy(
                                primaryMode = selectedMode,
                                hapticIntensity = hapticIntensity,
                                fontSize = fontSize,
                                highContrast = highContrast,
                                screenReaderEnabled = screenReaderEnabled,
                                voiceCommandsEnabled = voiceCommandsEnabled,
                                reduceMotion = reduceMotion
                            )
                        )
                        onUpdateProfile(updatedUser)
                        isLoading = false
                        showSuccess = true
                    },
                    isLoading = isLoading,
                    enabled = !isLoading
                ) {
                    Text("Save")
                }
            }
        )
        
        // Success message
        if (showSuccess) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Text(
                    text = "Profile updated successfully!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
        
        // Profile content
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Personal Information
            item {
                ProfileSection(
                    title = "Personal Information",
                    content = {
                        AccessibleTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = "Full Name",
                            placeholder = "Enter your full name"
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        AccessibleTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = "Email Address",
                            placeholder = "Enter your email address"
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        AccessibleTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = "Phone Number",
                            placeholder = "Enter your phone number"
                        )
                    }
                )
            }
            
            // Accessibility Settings
            item {
                ProfileSection(
                    title = "Accessibility Settings",
                    content = {
                        Text(
                            text = "Primary Accessibility Mode",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AccessibilityMode.values().forEach { mode ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    RadioButton(
                                        selected = selectedMode == mode,
                                        onClick = { selectedMode = mode }
                                    )
                                    Text(
                                        text = mode.displayName,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Haptic Intensity
                        Text(
                            text = "Haptic Feedback Intensity",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HapticIntensity.values().forEach { intensity ->
                                FilterChip(
                                    onClick = { hapticIntensity = intensity },
                                    label = { Text(intensity.displayName) },
                                    selected = hapticIntensity == intensity
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Font Size
                        Text(
                            text = "Font Size",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FontSize.values().forEach { size ->
                                FilterChip(
                                    onClick = { fontSize = size },
                                    label = { Text(size.displayName) },
                                    selected = fontSize == size
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Accessibility Options
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "High Contrast Mode",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Switch(
                                    checked = highContrast,
                                    onCheckedChange = { highContrast = it }
                                )
                            }
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Screen Reader Support",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Switch(
                                    checked = screenReaderEnabled,
                                    onCheckedChange = { screenReaderEnabled = it }
                                )
                            }
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Voice Commands",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Switch(
                                    checked = voiceCommandsEnabled,
                                    onCheckedChange = { voiceCommandsEnabled = it }
                                )
                            }
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Reduce Motion",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Switch(
                                    checked = reduceMotion,
                                    onCheckedChange = { reduceMotion = it }
                                )
                            }
                        }
                    }
                )
            }
            
            // Emergency Contacts
            item {
                ProfileSection(
                    title = "Emergency Contacts",
                    content = {
                        Text(
                            text = "Manage your emergency contacts",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Button(
                            onClick = { /* Navigate to emergency contacts */ },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Manage Emergency Contacts")
                        }
                    }
                )
            }
            
            // Medical Information
            item {
                ProfileSection(
                    title = "Medical Information",
                    content = {
                        Text(
                            text = "Keep your medical information up to date for emergency situations",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Button(
                            onClick = { /* Navigate to medical info */ },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Update Medical Information")
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun ProfileSection(
    title: String,
    content: @Composable () -> Unit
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
            
            content()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    AccessiCommTheme {
        val mockUser = User(
            id = "1",
            email = "user@example.com",
            name = "John Doe",
            phone = "+1 (555) 123-4567",
            accessibilityProfile = com.accessicomm.app.data.model.AccessibilityProfile(
                primaryMode = AccessibilityMode.DEAF,
                preferredLanguage = "en",
                hapticIntensity = HapticIntensity.MEDIUM,
                fontSize = FontSize.MEDIUM,
                highContrast = false,
                screenReaderEnabled = false,
                voiceCommandsEnabled = false,
                reduceMotion = false
            ),
            createdAt = java.util.Date(),
            updatedAt = java.util.Date()
        )
        
        ProfileScreen(
            user = mockUser,
            onUpdateProfile = {},
            onNavigateBack = {}
        )
    }
}
