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
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.zerlina.pawhealth.navigation.ROUT_LOGIN
import com.zerlina.pawhealth.navigation.ROUT_ONBOARDING1
import com.zerlina.pawhealth.navigation.ROUT_ONBOARDING2
import com.zerlina.pawhealth.ui.theme.*

@Composable
fun OnboardingScreen1(navController: NavController) {
    val infiniteTransition = rememberInfiniteTransition(label = "pet_float")
    val floatingOffset by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 12f,
        animationSpec = infiniteRepeatable(animation = tween(2200, easing = EaseInOut), repeatMode = RepeatMode.Reverse),
        label = "floating_offset"
    )
    val illustrationScale by infiniteTransition.animateFloat(
        initialValue = 0.97f, targetValue = 1.03f,
        animationSpec = infiniteRepeatable(animation = tween(1800, easing = EaseInOut), repeatMode = RepeatMode.Reverse),
        label = "illustration_scale"
    )

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5))) {
        com.zerlina.pawhealth.ui.components.BubbleBackground()
        
        Box(modifier = Modifier.size(210.dp).offset(x = (-90).dp, y = (-70).dp).alpha(0.20f).background(color = PawLightGreen, shape = CircleShape))
        Box(modifier = Modifier.size(130.dp).align(Alignment.TopEnd).offset(x = 55.dp, y = 70.dp).alpha(0.18f).background(color = PawLightBlue, shape = CircleShape))

        Column(
            modifier = Modifier.fillMaxSize().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Pets, contentDescription = null, tint = PawGreen, modifier = Modifier.size(25.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "PAW HEALTH", fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, color = PawText)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier.size(245.dp).scale(illustrationScale).background(brush = Brush.linearGradient(colors = listOf(Color(0xFFE8F5E9), Color(0xFFE3F2FD))), shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    com.zerlina.pawhealth.ui.components.CollectiveLogo(size = 140.dp)
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text(text = "A healthier life\nstarts with better care.", fontSize = 14.sp, color = PawMuted, textAlign = TextAlign.Center, lineHeight = 20.sp)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "EVERY PAW HAS\nA STORY", fontSize = 29.sp, fontWeight = FontWeight.ExtraBold, color = PawText, textAlign = TextAlign.Center, lineHeight = 34.sp, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(14.dp))
                Text(text = "Keep your pet's health journey\norganized, safe and easy to access.", fontSize = 14.sp, color = PawMuted, textAlign = TextAlign.Center, lineHeight = 21.sp)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(width = 28.dp, height = 7.dp).background(color = PawGreen, shape = RoundedCornerShape(10.dp)))
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(modifier = Modifier.size(7.dp).background(color = PawLightGreen, shape = CircleShape))
                }
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { navController.navigate(ROUT_ONBOARDING2) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(17.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PawGreen)
                ) {
                    Text(text = "NEXT  →", fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
                TextButton(onClick = { navController.navigate(ROUT_LOGIN) { popUpTo(ROUT_ONBOARDING1) { inclusive = true } } }) {
                    Text(text = "Skip for now", fontSize = 12.sp, color = PawMuted)
                }
            }
        }
    }
}
