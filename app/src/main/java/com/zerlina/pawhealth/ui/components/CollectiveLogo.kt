package com.zerlina.pawhealth.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zerlina.pawhealth.ui.theme.PawGreen
import com.zerlina.pawhealth.ui.theme.PawDarkGreen
import com.zerlina.pawhealth.ui.theme.PawBlue
import com.zerlina.pawhealth.ui.theme.PawAmber

@Composable
fun CollectiveLogo(size: Dp = 120.dp) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Outer glow/background ring
        Box(
            modifier = Modifier
                .size(size * 0.95f)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            PawGreen.copy(alpha = 0.15f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Main colored surface
        Surface(
            modifier = Modifier
                .size(size * 0.75f)
                .clip(CircleShape),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 4.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(PawGreen, PawDarkGreen)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Pets,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.4f)
                )
            }
        }

        // Secondary decorative icons (Orbital effect)
        Box(
            modifier = Modifier
                .size(size * 0.35f)
                .align(Alignment.TopEnd)
                .offset(x = (-size * 0.05f), y = (size * 0.05f))
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Pets,
                contentDescription = null,
                tint = PawBlue,
                modifier = Modifier.size(size * 0.2f).rotate(15f)
            )
        }

        Box(
            modifier = Modifier
                .size(size * 0.28f)
                .align(Alignment.BottomStart)
                .offset(x = (size * 0.1f), y = (-size * 0.1f))
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Pets,
                contentDescription = null,
                tint = PawAmber,
                modifier = Modifier.size(size * 0.15f).rotate(-20f)
            )
        }
    }
}
