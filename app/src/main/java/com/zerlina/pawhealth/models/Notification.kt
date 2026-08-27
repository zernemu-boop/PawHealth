package com.zerlina.pawhealth.models

data class Notification(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val type: String = "System" // "Vaccine", "Appointment", "System"
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "userId" to userId,
            "title" to title,
            "message" to message,
            "timestamp" to timestamp,
            "isRead" to isRead,
            "type" to type
        )
    }
}
