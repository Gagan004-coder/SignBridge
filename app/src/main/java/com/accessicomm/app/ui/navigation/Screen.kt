package com.accessicomm.app.ui.navigation

/**
 * Navigation routes for AccessiComm
 */
sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Profile : Screen("profile")
    object SignTranslator : Screen("sign_translator")
    object VisualAssistant : Screen("visual_assistant")
    object Messages : Screen("messages")
    object Emergency : Screen("emergency")
    object Settings : Screen("settings")
    
    // Nested routes for complex screens
    object MessagesDetail : Screen("messages/{conversationId}") {
        fun createRoute(conversationId: String) = "messages/$conversationId"
    }
    
    object SettingsAccessibility : Screen("settings/accessibility")
    object SettingsCommunication : Screen("settings/communication")
    object SettingsPrivacy : Screen("settings/privacy")
    object SettingsAbout : Screen("settings/about")
    
    // Auth related routes
    object ForgotPassword : Screen("forgot_password")
    object EmailVerification : Screen("email_verification")
    object PasswordReset : Screen("password_reset")
}
