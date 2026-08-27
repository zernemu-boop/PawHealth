package com.zerlina.pawhealth.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zerlina.pawhealth.ui.theme.petSpeciesStyle

/** A professional species-specific visual mapping. */
fun speciesIcon(species: String): ImageVector = when (species.trim().lowercase()) {
    "dog", "cat", "rabbit", "guinea pig", "hamster", "ferret", "chinchilla" -> Icons.Default.Pets
    "bird" -> Icons.Default.FlutterDash
    "fish" -> Icons.Default.SetMeal
    "reptile", "turtle", "tortoise" -> Icons.Default.PestControlRodent
    "horse" -> Icons.Default.BedroomBaby
    "exotic pet" -> Icons.Default.BugReport
    else -> Icons.Default.Pets
}

@Composable
fun SpeciesIcon(
    species: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    val style = petSpeciesStyle(species)
    
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(style.background),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = speciesIcon(species),
            contentDescription = species,
            tint = style.accent,
            modifier = Modifier.size(size * 0.6f)
        )
    }
}
