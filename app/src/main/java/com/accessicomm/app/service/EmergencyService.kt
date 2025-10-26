package com.accessicomm.app.service

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.telephony.SmsManager
import android.location.Location
import com.accessicomm.app.data.model.EmergencyContact
import com.accessicomm.app.data.model.MedicalInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Emergency Service
 * 
 * Handles emergency alerts, medical information, and emergency contacts
 * Provides SOS functionality with location sharing
 */
@Singleton
class EmergencyService @Inject constructor(
    private val context: Context
) {
    private val coroutineScope = CoroutineScope(Dispatchers.Main)
    
    private val _isEmergencyActive = MutableStateFlow(false)
    val isEmergencyActive: StateFlow<Boolean> = _isEmergencyActive.asStateFlow()
    
    private val _emergencyContacts = MutableStateFlow<List<EmergencyContact>>(emptyList())
    val emergencyContacts: StateFlow<List<EmergencyContact>> = _emergencyContacts.asStateFlow()
    
    private val _medicalInfo = MutableStateFlow<MedicalInfo?>(null)
    val medicalInfo: StateFlow<MedicalInfo?> = _medicalInfo.asStateFlow()
    
    private val _currentLocation = MutableStateFlow<Location?>(null)
    val currentLocation: StateFlow<Location?> = _currentLocation.asStateFlow()
    
    private val _emergencyHistory = MutableStateFlow<List<EmergencyAlert>>(emptyList())
    val emergencyHistory: StateFlow<List<EmergencyAlert>> = _emergencyHistory.asStateFlow()
    
    /**
     * Trigger emergency alert
     */
    suspend fun triggerEmergency(): Result<Unit> {
        return try {
            _isEmergencyActive.value = true
            
            val alert = EmergencyAlert(
                id = generateAlertId(),
                timestamp = System.currentTimeMillis(),
                location = _currentLocation.value,
                medicalInfo = _medicalInfo.value,
                contactsNotified = emptyList()
            )
            
            // Add to history
            addToHistory(alert)
            
            // Send emergency notifications
            sendEmergencyNotifications(alert)
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Cancel emergency alert
     */
    suspend fun cancelEmergency(): Result<Unit> {
        return try {
            _isEmergencyActive.value = false
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Add emergency contact
     */
    suspend fun addEmergencyContact(contact: EmergencyContact): Result<Unit> {
        return try {
            val currentContacts = _emergencyContacts.value.toMutableList()
            currentContacts.add(contact)
            _emergencyContacts.value = currentContacts
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Update emergency contact
     */
    suspend fun updateEmergencyContact(contact: EmergencyContact): Result<Unit> {
        return try {
            val currentContacts = _emergencyContacts.value.toMutableList()
            val index = currentContacts.indexOfFirst { it.phone == contact.phone }
            if (index != -1) {
                currentContacts[index] = contact
                _emergencyContacts.value = currentContacts
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Remove emergency contact
     */
    suspend fun removeEmergencyContact(phone: String): Result<Unit> {
        return try {
            val currentContacts = _emergencyContacts.value.toMutableList()
            currentContacts.removeAll { it.phone == phone }
            _emergencyContacts.value = currentContacts
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Update medical information
     */
    suspend fun updateMedicalInfo(medicalInfo: MedicalInfo): Result<Unit> {
        return try {
            _medicalInfo.value = medicalInfo
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Update current location
     */
    suspend fun updateLocation(location: Location): Result<Unit> {
        return try {
            _currentLocation.value = location
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Send emergency SMS to contacts
     */
    suspend fun sendEmergencySMS(message: String): Result<Unit> {
        return try {
            val contacts = _emergencyContacts.value
            val smsManager = SmsManager.getDefault()
            
            contacts.forEach { contact ->
                try {
                    smsManager.sendTextMessage(contact.phone, null, message, null, null)
                } catch (e: Exception) {
                    // Handle individual SMS failure
                }
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Make emergency call
     */
    suspend fun makeEmergencyCall(phoneNumber: String): Result<Unit> {
        return try {
            val intent = Intent(Intent.ACTION_CALL).apply {
                data = Uri.parse("tel:$phoneNumber")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get emergency message with location and medical info
     */
    fun getEmergencyMessage(): String {
        val location = _currentLocation.value
        val medical = _medicalInfo.value
        
        val message = StringBuilder()
        message.append("🚨 EMERGENCY ALERT 🚨\n")
        message.append("This is an automated emergency message from AccessiComm.\n\n")
        
        if (location != null) {
            message.append("📍 Location: ${location.latitude}, ${location.longitude}\n")
            message.append("🔗 Maps: https://maps.google.com/?q=${location.latitude},${location.longitude}\n\n")
        }
        
        if (medical != null) {
            message.append("🏥 Medical Information:\n")
            medical.bloodType?.let { message.append("Blood Type: $it\n") }
            if (medical.allergies.isNotEmpty()) {
                message.append("Allergies: ${medical.allergies.joinToString(", ")}\n")
            }
            if (medical.medications.isNotEmpty()) {
                message.append("Medications: ${medical.medications.joinToString(", ")}\n")
            }
            if (medical.conditions.isNotEmpty()) {
                message.append("Conditions: ${medical.conditions.joinToString(", ")}\n")
            }
            message.append("\n")
        }
        
        message.append("⏰ Time: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(java.util.Date())}\n")
        message.append("📱 App: AccessiComm - Accessibility Communication Platform")
        
        return message.toString()
    }
    
    /**
     * Get emergency statistics
     */
    fun getEmergencyStats(): EmergencyStats {
        val history = _emergencyHistory.value
        val totalAlerts = history.size
        val recentAlerts = history.count { 
            System.currentTimeMillis() - it.timestamp < 24 * 60 * 60 * 1000 // Last 24 hours
        }
        
        return EmergencyStats(
            totalAlerts = totalAlerts,
            recentAlerts = recentAlerts,
            isEmergencyActive = _isEmergencyActive.value,
            emergencyContactsCount = _emergencyContacts.value.size,
            hasMedicalInfo = _medicalInfo.value != null,
            hasLocation = _currentLocation.value != null
        )
    }
    
    /**
     * Clear emergency history
     */
    fun clearEmergencyHistory() {
        _emergencyHistory.value = emptyList()
    }
    
    // Private helper methods
    
    private fun generateAlertId(): String {
        return "emergency_${System.currentTimeMillis()}_${(1000..9999).random()}"
    }
    
    private fun addToHistory(alert: EmergencyAlert) {
        val currentHistory = _emergencyHistory.value.toMutableList()
        currentHistory.add(alert)
        
        // Keep only last 50 alerts
        if (currentHistory.size > 50) {
            currentHistory.removeAt(0)
        }
        
        _emergencyHistory.value = currentHistory
    }
    
    private suspend fun sendEmergencyNotifications(alert: EmergencyAlert) {
        coroutineScope.launch {
            try {
                // Send SMS to emergency contacts
                val message = getEmergencyMessage()
                sendEmergencySMS(message)
                
                // Make emergency call to first contact
                val firstContact = _emergencyContacts.value.firstOrNull()
                if (firstContact != null) {
                    makeEmergencyCall(firstContact.phone)
                }
            } catch (e: Exception) {
                // Handle notification failure
            }
        }
    }
}

/**
 * Emergency alert data
 */
data class EmergencyAlert(
    val id: String,
    val timestamp: Long,
    val location: Location?,
    val medicalInfo: MedicalInfo?,
    val contactsNotified: List<String>
)

/**
 * Emergency statistics
 */
data class EmergencyStats(
    val totalAlerts: Int,
    val recentAlerts: Int,
    val isEmergencyActive: Boolean,
    val emergencyContactsCount: Int,
    val hasMedicalInfo: Boolean,
    val hasLocation: Boolean
)
