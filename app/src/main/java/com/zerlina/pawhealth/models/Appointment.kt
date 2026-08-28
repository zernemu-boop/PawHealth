package com.zerlina.pawhealth.models

data class Appointment(
    val id: String = "",
    val petId: String = "",
    val petName: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val date: String = "",
    val time: String = "",
    val reason: String = "",
    val status: String = "Scheduled", // "Scheduled", "Confirmed", "Completed", "Cancelled", "Rescheduled"
    val vetName: String = "",
    val vetId: String = "",
    val notes: String = ""
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "petId" to petId,
            "petName" to petName,
            "ownerId" to ownerId,
            "ownerName" to ownerName,
            "date" to date,
            "time" to time,
            "reason" to reason,
            "status" to status,
            "vetName" to vetName,
            "vetId" to vetId,
            "notes" to notes
        )
    }
}
