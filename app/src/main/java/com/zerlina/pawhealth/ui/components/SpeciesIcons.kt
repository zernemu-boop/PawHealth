package com.zerlina.pawhealth.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/** A dependable species-specific visual that does not rely on a generic paw icon. */
fun speciesEmoji(species: String): String = when (species.trim().lowercase()) {
    "dog" -> "🐶"
    "cat" -> "🐱"
    "rabbit" -> "🐰"
    "bird" -> "🐦"
    "fish" -> "🐟"
    "reptile" -> "🦎"
    "horse" -> "🐴"
    "guinea pig" -> "🐹"
    "hamster" -> "🐹"
    "ferret" -> "🦦"
    "turtle" -> "🐢"
    "tortoise" -> "🐢"
    "chinchilla" -> "🐭"
    "exotic pet" -> "🦔"
    else -> "🐾"
}

@Composable
fun SpeciesIcon(
    species: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 34.sp
) {
    Text(
        text = speciesEmoji(species),
        modifier = modifier,
        fontSize = fontSize,
        fontWeight = FontWeight.Normal
    )
}
