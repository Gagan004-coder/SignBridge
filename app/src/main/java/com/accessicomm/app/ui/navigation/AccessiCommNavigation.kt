package com.accessicomm.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.accessicomm.app.ui.screens.auth.LoginScreen
import com.accessicomm.app.ui.screens.auth.RegisterScreen
import com.accessicomm.app.ui.screens.home.HomeScreen
import com.accessicomm.app.ui.screens.onboarding.OnboardingScreen
import com.accessicomm.app.ui.screens.profile.ProfileScreen
import com.accessicomm.app.ui.screens.sign_translator.SignTranslatorScreen
import com.accessicomm.app.ui.screens.visual_assistant.VisualAssistantScreen
import com.accessicomm.app.ui.screens.messages.MessagesScreen
import com.accessicomm.app.ui.screens.emergency.EmergencyScreen
import com.accessicomm.app.ui.screens.settings.SettingsScreen

/**
 * Main navigation component for AccessiComm
 */
@Composable
fun AccessiCommNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    isLoggedIn: Boolean = false
) {
    NavHost(
        navController = navController,
        startDestination = if (isLoggedIn) Screen.Home.route else Screen.Onboarding.route,
        modifier = modifier
    ) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route)
                }
            )
        }
        
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                },
                onNavigateToForgotPassword = {
                    // Navigate to forgot password screen
                }
            )
        }
        
        composable(Screen.Register.route) {
            RegisterScreen(
                onRegistrationSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToSignTranslator = {
                    navController.navigate(Screen.SignTranslator.route)
                },
                onNavigateToVisualAssistant = {
                    navController.navigate(Screen.VisualAssistant.route)
                },
                onNavigateToMessages = {
                    navController.navigate(Screen.Messages.route)
                },
                onNavigateToEmergency = {
                    navController.navigate(Screen.Emergency.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route)
                }
            )
        }
        
        composable(Screen.SignTranslator.route) {
            SignTranslatorScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.VisualAssistant.route) {
            VisualAssistantScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.Messages.route) {
            MessagesScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.Emergency.route) {
            EmergencyScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.Profile.route) {
            ProfileScreen(
                user = com.accessicomm.app.data.model.User(
                    id = "1",
                    email = "user@example.com",
                    name = "John Doe",
                    accessibilityProfile = com.accessicomm.app.data.model.AccessibilityProfile(
                        primaryMode = com.accessicomm.app.data.model.AccessibilityMode.BLIND
                    ),
                    createdAt = java.util.Date(),
                    updatedAt = java.util.Date()
                ),
                onUpdateProfile = { /* Update user */ },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
