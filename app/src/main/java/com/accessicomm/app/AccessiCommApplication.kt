package com.accessicomm.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * AccessiComm Application class
 * 
 * This class initializes the app-wide dependencies and configurations
 * including Hilt for dependency injection, Firebase, and accessibility settings.
 */
@HiltAndroidApp
class AccessiCommApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize app-wide configurations
        initializeAccessibilitySettings()
        initializeFirebase()
        initializeMLModels()
    }
    
    /**
     * Initialize accessibility settings and preferences
     */
    private fun initializeAccessibilitySettings() {
        // Set up accessibility preferences
        // This will be handled by the AccessibilityManager
    }
    
    /**
     * Initialize Firebase services
     */
    private fun initializeFirebase() {
        // Firebase initialization will be handled by the Firebase module
    }
    
    /**
     * Initialize ML models for offline functionality
     */
    private fun initializeMLModels() {
        // ML model initialization will be handled by the ML module
    }
}
