package com.zerlina.pawhealth.ui.theme

import androidx.compose.ui.graphics.Color

data class PetSpeciesStyle(
    val accent: Color,
    val background: Color,
    val label: String
)

fun petSpeciesStyle(species: String): PetSpeciesStyle = when (species.trim().lowercase()) {
    "dog" -> PetSpeciesStyle(PawGreen, PawLightGreen, "DOG")
    "cat" -> PetSpeciesStyle(PawPurple, PawLightPurple, "CAT")
    "rabbit" -> PetSpeciesStyle(PawBlue, PawLightBlue, "RABBIT")
    "bird" -> PetSpeciesStyle(PawAmber, PawLightAmber, "BIRD")
    "fish" -> PetSpeciesStyle(PawCyan, PawLightCyan, "FISH")
    "reptile" -> PetSpeciesStyle(PawOrange, PawLightOrange, "REPTILE")
    "horse" -> PetSpeciesStyle(Color(0xFF8D6E63), Color(0xFFEFEBE9), "HORSE")
    "guinea pig" -> PetSpeciesStyle(Color(0xFF7E57C2), Color(0xFFEDE7F6), "GUINEA PIG")
    "hamster" -> PetSpeciesStyle(Color(0xFFEC407A), Color(0xFFFCE4EC), "HAMSTER")
    "ferret" -> PetSpeciesStyle(Color(0xFF546E7A), Color(0xFFECEFF1), "FERRET")
    "turtle", "tortoise" -> PetSpeciesStyle(Color(0xFF00897B), Color(0xFFE0F2F1), species.uppercase())
    "chinchilla" -> PetSpeciesStyle(Color(0xFF78909C), Color(0xFFECEFF1), "CHINCHILLA")
    "exotic pet" -> PetSpeciesStyle(PawOrange, PawLightOrange, "EXOTIC")
    else -> PetSpeciesStyle(PawGreen, PawSoftBackground, species.trim().ifBlank { "OTHER" }.uppercase())
}

data class PetHealthStyle(val label: String, val color: Color)

fun petHealthStyle(status: String): PetHealthStyle {
    return when {
        status.equals("Healthy", true) -> PetHealthStyle("Healthy", PawGreen)
        status.equals("Recovering", true) -> PetHealthStyle("Recovering", Color(0xFFFF9800))
        status.equals("Needs attention", true) || status.equals("Critical", true) -> PetHealthStyle(status, PawRed)
        status.equals("Pending", true) || status.equals("Status pending", true) -> PetHealthStyle("Status pending", PawAmber)
        else -> PetHealthStyle(status.ifBlank { "Status pending" }, PawMuted)
    }
}
