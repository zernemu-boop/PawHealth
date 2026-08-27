package com.zerlina.pawhealth.ui.screens.dashboard

import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.zerlina.pawhealth.navigation.ROUT_LOGIN
import com.zerlina.pawhealth.navigation.ROUT_ONBOARDING1
import com.zerlina.pawhealth.navigation.ROUT_ONBOARDING2
import com.zerlina.pawhealth.ui.theme.*

@Composable
fun OnboardingScreen1(navController: NavController) {
    Box(modifier = Modifier.fillMaxSize()) {
        // BACKGROUND IMAGE
        Image(
            painter = painterResource(id = com.zerlina.pawhealth.R.drawable.onboarding1),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // DARK OVERLAY FOR LEGIBILITY
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.4f),
                            Color.Black.copy(alpha = 0.7f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier.fillMaxSize().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Pets, contentDescription = null, tint = Color.White, modifier = Modifier.size(25.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "PAW HEALTH", fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, color = Color.White)
            }

            Spacer(modifier = Modifier.weight(1f))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "EVERY PAW HAS\nA STORY", 
                    fontSize = 32.sp, 
                    fontWeight = FontWeight.ExtraBold, 
                    color = Color.White, 
                    textAlign = TextAlign.Center, 
                    lineHeight = 38.sp, 
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Keep your pet's health journey\norganized, safe and easy to access.", 
                    fontSize = 15.sp, 
                    color = Color.White.copy(alpha = 0.8f), 
                    textAlign = TextAlign.Center, 
                    lineHeight = 22.sp
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(width = 32.dp, height = 8.dp).background(color = PawGreen, shape = RoundedCornerShape(10.dp)))
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(modifier = Modifier.size(8.dp).background(color = Color.White.copy(alpha = 0.3f), shape = CircleShape))
                }
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { navController.navigate(ROUT_ONBOARDING2) },
                    modifier = Modifier.fillMaxWidth().height(58.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PawGreen, contentColor = Color.White)
                ) {
                    Text(text = "NEXT  →", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                }
                TextButton(onClick = { navController.navigate(ROUT_LOGIN) { popUpTo(ROUT_ONBOARDING1) { inclusive = true } } }) {
                    Text(text = "Skip for now", fontSize = 13.sp, color = Color.White.copy(alpha = 0.6f))
                }
            }
        }
    }
}
