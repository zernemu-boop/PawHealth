package com.zerlina.pawhealth.models

data class MedicalRecord(
    val id: String = "",
    val petId: String = "",
    val date: String = "",
    val symptoms: String = "",
    val diagnosis: String = "",
    val medication: String = "",
    val treatment: String = "",
    val vetName: String = "",
    val notes: String = ""
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "petId" to petId,
            "date" to date,
            "symptoms" to symptoms,
            "diagnosis" to diagnosis,
            "medication" to medication,
            "treatment" to treatment,
            "vetName" to vetName,
            "notes" to notes
        )
    }
}
