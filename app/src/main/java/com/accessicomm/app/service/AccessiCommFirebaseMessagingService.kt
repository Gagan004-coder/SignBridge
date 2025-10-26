package com.accessicomm.app.service

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Firebase Messaging Service for AccessiComm
 *
 * Handles incoming push notifications and messages from Firebase
 */
class AccessiCommFirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        private const val TAG = "AccessiCommFCM"
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        Log.d(TAG, "From: ${remoteMessage.from}")

        // Handle data payload
        if (remoteMessage.data.isNotEmpty()) {
            Log.d(TAG, "Message data payload: ${remoteMessage.data}")
            handleDataMessage(remoteMessage.data)
        }

        // Handle notification payload
        remoteMessage.notification?.let {
            Log.d(TAG, "Message Notification Body: ${it.body}")
            handleNotificationMessage(it.title, it.body)
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "Refreshed token: $token")

        // Send token to server
        sendTokenToServer(token)
    }

    /**
     * Handle data message payload
     */
    private fun handleDataMessage(data: Map<String, String>) {
        val messageType = data["type"]

        when (messageType) {
            "emergency_alert" -> handleEmergencyAlert(data)
            "message_notification" -> handleMessageNotification(data)
            "system_update" -> handleSystemUpdate(data)
            else -> Log.w(TAG, "Unknown message type: $messageType")
        }
    }

    /**
     * Handle notification message
     */
    private fun handleNotificationMessage(title: String?, body: String?) {
        // Create and show notification
        // This will be handled by the notification manager
        Log.d(TAG, "Notification - Title: $title, Body: $body")
    }

    /**
     * Handle emergency alert notification
     */
    private fun handleEmergencyAlert(data: Map<String, String>) {
        val alertId = data["alert_id"]
        val contactName = data["contact_name"]
        val message = data["message"]

        Log.d(TAG, "Emergency alert received: $alertId from $contactName")

        // Process emergency alert
        // This will be handled by the emergency service
    }

    /**
     * Handle message notification
     */
    private fun handleMessageNotification(data: Map<String, String>) {
        val conversationId = data["conversation_id"]
        val senderName = data["sender_name"]
        val messageText = data["message_text"]

        Log.d(TAG, "Message notification: $conversationId from $senderName")

        // Process message notification
        // This will be handled by the messaging service
    }

    /**
     * Handle system update notification
     */
    private fun handleSystemUpdate(data: Map<String, String>) {
        val updateType = data["update_type"]
        val description = data["description"]

        Log.d(TAG, "System update: $updateType - $description")

        // Process system update
        // This will be handled by the system service
    }

    /**
     * Send FCM token to server
     */
    private fun sendTokenToServer(token: String) {
        // Save token to SharedPreferences for now
        getSharedPreferences("app_prefs", MODE_PRIVATE)
            .edit()
            .putString("fcm_token", token)
            .apply()

        Log.d(TAG, "Token saved: $token")

        // TODO: Send to your backend server when ready
        // This will be handled by the auth repository
    }
}