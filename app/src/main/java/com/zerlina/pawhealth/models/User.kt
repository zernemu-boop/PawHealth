package com.zerlina.pawhealth.models

data class User(
    val uid: String = "",
    val fullName: String = "",
    val username: String = "",
    val email: String = "",
    val role: String = "owner", // "vet" or "owner"
    val phoneNumber: String = "",
    val address: String = "",
    val specialization: String = "",
    val profileImageUrl: String = "",
    val availability: String = "Available"
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "uid" to uid,
            "fullName" to fullName,
            "username" to username,
            "email" to email,
            "role" to role,
            "phoneNumber" to phoneNumber,
            "address" to address,
            "specialization" to specialization,
            "profileImageUrl" to profileImageUrl,
            "availability" to availability
        )
    }
}
