package com.zerlina.pawhealth.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zerlina.pawhealth.ui.theme.PawGreen
import com.zerlina.pawhealth.ui.theme.PawBlue
import com.zerlina.pawhealth.ui.theme.PawAmber

@Composable
fun CollectiveLogo(size: Dp = 120.dp) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Main Circle
        Box(
            modifier = Modifier
                .size(size * 0.7f)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Pets,
                contentDescription = null,
                tint = PawGreen,
                modifier = Modifier.size(size * 0.35f)
            )
        }

        // Surrounding small icons representing variety
        Icon(
            imageVector = Icons.Outlined.Pets,
            contentDescription = null,
            tint = PawBlue,
            modifier = Modifier
                .size(size * 0.25f)
                .align(Alignment.TopEnd)
        )

        Icon(
            imageVector = Icons.Default.Pets,
            contentDescription = null,
            tint = PawAmber,
            modifier = Modifier
                .size(size * 0.2f)
                .align(Alignment.BottomStart)
        )
    }
}
