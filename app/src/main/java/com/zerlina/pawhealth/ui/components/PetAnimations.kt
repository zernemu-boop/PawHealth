package com.zerlina.pawhealth.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import kotlin.math.sin

@Composable
fun PetAnimation(
    species: String,
    breed: String = "",
    tint: androidx.compose.ui.graphics.Color = androidx.compose.ui.graphics.Color.Unspecified,
    size: Dp = 60.dp
) {
    val transition = rememberInfiniteTransition(label = "pet_species_animation")
    val phase by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pet_phase"
    )

    val lower = species.trim().lowercase()
    val modifier = when (lower) {
        "dog" -> Modifier.scale(1f + phase * 0.035f).rotate(phase * 3f)
        "cat" -> Modifier.scale(1f + phase * 0.025f)
        "bird" -> Modifier.offset(y = (phase * 4f).dp)
        "fish" -> Modifier.offset(x = (phase * 5f).dp)
        "horse" -> Modifier.scale(1f + phase * 0.02f)
        else -> Modifier.alpha(0.92f + phase * 0.08f)
    }

    SpeciesIcon(species = species, modifier = modifier, fontSize = size.value.sp)
}
