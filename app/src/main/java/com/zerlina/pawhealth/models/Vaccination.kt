package com.zerlina.pawhealth.models

data class Vaccination(
    val id: String = "",
    val petId: String = "",
    val name: String = "",
    val dateAdministered: String = "",
    val dueDate: String = "",
    val status: String = "Pending", // "Administered", "Overdue", "Pending"
    val notes: String = ""
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "petId" to petId,
            "name" to name,
            "dateAdministered" to dateAdministered,
            "dueDate" to dueDate,
            "status" to status,
            "notes" to notes
        )
    }
}
