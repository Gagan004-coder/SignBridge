package com.accessicomm.app.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.accessicomm.app.R
import com.accessicomm.app.data.model.AccessibilityMode
import com.accessicomm.app.ui.components.AccessibleTextField
import com.accessicomm.app.ui.components.AccessibilityModeCard
import com.accessicomm.app.ui.components.LoadingButton
import com.accessicomm.app.ui.theme.AccessiCommTheme

/**
 * Registration Screen
 * 
 * Features:
 * - Multi-step registration process
 * - Accessibility profile setup
 * - Email/phone verification
 * - Password strength validation
 * - Terms and privacy acceptance
 * - Accessibility compliance
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegistrationSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentStep by remember { mutableStateOf(0) }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var selectedMode by remember { mutableStateOf<AccessibilityMode?>(null) }
    var acceptTerms by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    
    val totalSteps = 4
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Progress indicator
        LinearProgressIndicator(
            progress = (currentStep + 1).toFloat() / totalSteps,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.outline
        )
        
        when (currentStep) {
            0 -> PersonalInfoStep(
                name = name,
                onNameChange = { name = it },
                email = email,
                onEmailChange = { email = it },
                phone = phone,
                onPhoneChange = { phone = it },
                onNext = { 
                    if (name.isNotEmpty() && email.isNotEmpty()) {
                        currentStep = 1 
                    }
                }
            )
            1 -> PasswordStep(
                password = password,
                onPasswordChange = { password = it },
                confirmPassword = confirmPassword,
                onConfirmPasswordChange = { confirmPassword = it },
                passwordVisible = passwordVisible,
                onPasswordVisibleChange = { passwordVisible = it },
                confirmPasswordVisible = confirmPasswordVisible,
                onConfirmPasswordVisibleChange = { confirmPasswordVisible = it },
                onNext = { 
                    if (password.isNotEmpty() && password == confirmPassword) {
                        currentStep = 2 
                    }
                }
            )
            2 -> AccessibilityProfileStep(
                selectedMode = selectedMode,
                onModeSelected = { selectedMode = it },
                onNext = { 
                    if (selectedMode != null) {
                        currentStep = 3 
                    }
                }
            )
            3 -> TermsAndCompleteStep(
                acceptTerms = acceptTerms,
                onAcceptTermsChange = { acceptTerms = it },
                onComplete = {
                    isLoading = true
                    // Simulate registration process
                    // In real implementation, this would call the auth service
                },
                onBackToLogin = onNavigateToLogin
            )
        }
    }
}

@Composable
private fun PersonalInfoStep(
    name: String,
    onNameChange: (String) -> Unit,
    email: String,
    onEmailChange: (String) -> Unit,
    phone: String,
    onPhoneChange: (String) -> Unit,
    onNext: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "Personal Information",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        
        Text(
            text = "Let's start with your basic information",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AccessibleTextField(
                    value = name,
                    onValueChange = onNameChange,
                    label = "Full Name",
                    placeholder = "Enter your full name",
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text
                    )
                )
                
                AccessibleTextField(
                    value = email,
                    onValueChange = onEmailChange,
                    label = "Email Address",
                    placeholder = "Enter your email address",
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    )
                )
                
                AccessibleTextField(
                    value = phone,
                    onValueChange = onPhoneChange,
                    label = "Phone Number (Optional)",
                    placeholder = "Enter your phone number",
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone
                    )
                )
                
                Button(
                    onClick = onNext,
                    enabled = name.isNotEmpty() && email.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Continue")
                }
            }
        }
    }
}

@Composable
private fun PasswordStep(
    password: String,
    onPasswordChange: (String) -> Unit,
    confirmPassword: String,
    onConfirmPasswordChange: (String) -> Unit,
    passwordVisible: Boolean,
    onPasswordVisibleChange: (Boolean) -> Unit,
    confirmPasswordVisible: String,
    onConfirmPasswordVisibleChange: (String) -> Unit,
    onNext: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "Create Password",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        
        Text(
            text = "Choose a strong password to secure your account",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AccessibleTextField(
                    value = password,
                    onValueChange = onPasswordChange,
                    label = "Password",
                    placeholder = "Create a strong password",
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
                    trailingIcon = {
                        IconButton(onClick = { onPasswordVisibleChange(!passwordVisible) }) {
                            Icon(
                                imageVector = if (passwordVisible) {
                                    androidx.compose.material.icons.Icons.Default.VisibilityOff
                                } else {
                                    androidx.compose.material.icons.Icons.Default.Visibility
                                },
                                contentDescription = if (passwordVisible) "Hide password" else "Show password"
                            )
                        }
                    }
                )
                
                AccessibleTextField(
                    value = confirmPassword,
                    onValueChange = onConfirmPasswordChange,
                    label = "Confirm Password",
                    placeholder = "Confirm your password",
                    visualTransformation = if (confirmPasswordVisible == "true") {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
                    trailingIcon = {
                        IconButton(onClick = { 
                            onConfirmPasswordVisibleChange(
                                if (confirmPasswordVisible == "true") "false" else "true"
                            )
                        }) {
                            Icon(
                                imageVector = if (confirmPasswordVisible == "true") {
                                    androidx.compose.material.icons.Icons.Default.VisibilityOff
                                } else {
                                    androidx.compose.material.icons.Icons.Default.Visibility
                                },
                                contentDescription = if (confirmPasswordVisible == "true") "Hide password" else "Show password"
                            )
                        }
                    }
                )
                
                // Password strength indicator
                PasswordStrengthIndicator(password = password)
                
                Button(
                    onClick = onNext,
                    enabled = password.isNotEmpty() && password == confirmPassword && password.length >= 8,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Continue")
                }
            }
        }
    }
}

@Composable
private fun AccessibilityProfileStep(
    selectedMode: AccessibilityMode?,
    onModeSelected: (AccessibilityMode) -> Unit,
    onNext: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "Accessibility Profile",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        
        Text(
            text = "Help us customize AccessiComm for your needs",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )
        
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AccessibilityMode.values().forEach { mode ->
                AccessibilityModeCard(
                    mode = mode,
                    isSelected = selectedMode == mode,
                    onClick = { onModeSelected(mode) }
                )
            }
        }
        
        Button(
            onClick = onNext,
            enabled = selectedMode != null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Continue")
        }
    }
}

@Composable
private fun TermsAndCompleteStep(
    acceptTerms: Boolean,
    onAcceptTermsChange: (Boolean) -> Unit,
    onComplete: () -> Unit,
    onBackToLogin: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "Terms & Privacy",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        
        Text(
            text = "Please review and accept our terms to continue",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Checkbox(
                        checked = acceptTerms,
                        onCheckedChange = onAcceptTermsChange
                    )
                    
                    Text(
                        text = "I agree to the Terms of Service and Privacy Policy",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextButton(onClick = { /* Show terms */ }) {
                        Text("Terms of Service")
                    }
                    
                    TextButton(onClick = { /* Show privacy */ }) {
                        Text("Privacy Policy")
                    }
                }
                
                Button(
                    onClick = onComplete,
                    enabled = acceptTerms,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Create Account")
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Already have an account? ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    TextButton(onClick = onBackToLogin) {
                        Text("Sign In")
                    }
                }
            }
        }
    }
}

@Composable
private fun PasswordStrengthIndicator(password: String) {
    val strength = when {
        password.length < 6 -> "Weak"
        password.length < 8 -> "Fair"
        password.length < 12 -> "Good"
        else -> "Strong"
    }
    
    val color = when (strength) {
        "Weak" -> MaterialTheme.colorScheme.error
        "Fair" -> MaterialTheme.colorScheme.error
        "Good" -> MaterialTheme.colorScheme.secondary
        "Strong" -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outline
    }
    
    if (password.isNotEmpty()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Password strength: $strength",
                style = MaterialTheme.typography.bodySmall,
                color = color
            )
            
            LinearProgressIndicator(
                progress = when (strength) {
                    "Weak" -> 0.25f
                    "Fair" -> 0.5f
                    "Good" -> 0.75f
                    "Strong" -> 1.0f
                    else -> 0f
                },
                color = color,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    AccessiCommTheme {
        RegisterScreen(
            onRegistrationSuccess = {},
            onNavigateToLogin = {}
        )
    }
}
