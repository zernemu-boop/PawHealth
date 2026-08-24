package com.zerlina.pawhealth.ui.screens.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.zerlina.pawhealth.navigation.ROUT_LOGIN
import com.zerlina.pawhealth.navigation.ROUT_ONBOARDING1
import com.zerlina.pawhealth.ui.theme.*

@Composable
fun OnboardingScreen2(navController: NavController) {
    val infiniteTransition = rememberInfiniteTransition(label = "feature_animation")
    val floatingScale by infiniteTransition.animateFloat(
        initialValue = 0.97f, targetValue = 1.03f,
        animationSpec = infiniteRepeatable(animation = tween(2000, easing = EaseInOut), repeatMode = RepeatMode.Reverse),
        label = "feature_scale"
    )

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5))) {
        com.zerlina.pawhealth.ui.components.BubbleBackground()
        
        Box(modifier = Modifier.size(190.dp).offset(x = (-75).dp, y = (-65).dp).alpha(0.18f).background(color = PawLightBlue, shape = CircleShape))
        Box(modifier = Modifier.size(160.dp).align(Alignment.BottomEnd).offset(x = 65.dp, y = 50.dp).alpha(0.18f).background(color = PawLightAmber, shape = CircleShape))

        AnimatedVisibility(
            visible = true,
            enter = fadeIn(animationSpec = tween(700)) + slideInVertically(initialOffsetY = { 80 }, animationSpec = tween(700))
        ) {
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

                Box(
                    modifier = Modifier.size(210.dp).scale(floatingScale).background(brush = Brush.linearGradient(colors = listOf(Color(0xFFE8F5E9), Color(0xFFE3F2FD))), shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    com.zerlina.pawhealth.ui.components.CollectiveLogo(size = 110.dp)
                }

                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    FeatureRow(icon = Icons.Default.Vaccines, title = "Vaccinations", description = "Stay on top of every vaccine", iconBackground = PawLightAmber, iconColor = PawAmber)
                    FeatureRow(icon = Icons.AutoMirrored.Filled.Assignment, title = "Medical Records", description = "Keep health information organized", iconBackground = PawLightGreen, iconColor = PawGreen)
                    FeatureRow(icon = Icons.Default.CalendarMonth, title = "Appointments", description = "Never miss an important visit", iconBackground = PawLightBlue, iconColor = PawBlue)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "NEVER MISS\nIMPORTANT CARE", fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, color = PawText, textAlign = TextAlign.Center, lineHeight = 30.sp, letterSpacing = 0.8.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "Vaccinations, medical records and\nappointments — all in one place.", fontSize = 13.sp, color = PawMuted, textAlign = TextAlign.Center, lineHeight = 19.sp)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(7.dp).background(color = PawLightGreen, shape = CircleShape))
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(modifier = Modifier.size(width = 28.dp, height = 7.dp).background(color = PawGreen, shape = RoundedCornerShape(10.dp)))
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = { navController.navigate(ROUT_LOGIN) { popUpTo(ROUT_ONBOARDING1) { inclusive = true } } },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PawGreen)
                    ) {
                        Text(text = "GET STARTED  →", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun FeatureRow(icon: ImageVector, title: String, description: String, iconBackground: Color, iconColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().background(color = Color.White, shape = RoundedCornerShape(16.dp)).padding(horizontal = 13.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(42.dp).background(color = iconBackground, shape = CircleShape), contentAlignment = Alignment.Center) {
            Icon(imageVector = icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PawText)
            Text(text = description, fontSize = 11.sp, color = PawMuted)
        }
    }
}
