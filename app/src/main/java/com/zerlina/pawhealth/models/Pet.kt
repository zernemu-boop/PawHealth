package com.zerlina.pawhealth.models

data class Pet(
    val id: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val vetName: String = "",
    val vetId: String = "",
    val name: String = "",
    val species: String = "",
    val breed: String = "",
    val age: String = "",
    val gender: String = "",
    val weight: String = "",
    val imageUrl: String = "",
    val healthStatus: String = "Status pending",
    val notes: String = ""
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "ownerId" to ownerId,
            "ownerName" to ownerName,
            "vetName" to vetName,
            "vetId" to vetId,
            "name" to name,
            "species" to species,
            "breed" to breed,
            "age" to age,
            "gender" to gender,
            "weight" to weight,
            "imageUrl" to imageUrl,
            "healthStatus" to healthStatus,
            "notes" to notes
        )
    }
}
