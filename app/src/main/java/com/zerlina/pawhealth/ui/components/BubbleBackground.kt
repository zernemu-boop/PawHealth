package com.zerlina.pawhealth.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.zerlina.pawhealth.ui.theme.PawGreen
import com.zerlina.pawhealth.ui.theme.PawBlue
import com.zerlina.pawhealth.ui.theme.PawAmber
import kotlin.random.Random

@Composable
fun BubbleBackground(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "bubbles")
    
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "progress"
    )

    val bubbleConfigs = remember {
        List(15) {
            BubbleData(
                xOffset = Random.nextFloat(),
                yOffset = Random.nextFloat(),
                speed = Random.nextFloat() * 0.5f + 0.5f,
                size = Random.nextFloat() * 60f + 20f,
                color = listOf(PawGreen, PawBlue, PawAmber).random().copy(alpha = 0.07f)
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        bubbleConfigs.forEach { bubble ->
            val yPos = ((bubble.yOffset - (progress * bubble.speed)) % 1f + 1f) % 1f
            drawCircle(
                color = bubble.color,
                radius = bubble.size.dp.toPx(),
                center = Offset(
                    x = bubble.xOffset * size.width,
                    y = yPos * size.height
                )
            )
        }
    }
}

private data class BubbleData(
    val xOffset: Float,
    val yOffset: Float,
    val speed: Float,
    val size: Float,
    val color: Color
)
