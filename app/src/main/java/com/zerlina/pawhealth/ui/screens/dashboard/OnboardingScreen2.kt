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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.zerlina.pawhealth.ui.theme.*

@Composable
fun OnboardingScreen2(navController: NavController) {
    Box(modifier = Modifier.fillMaxSize()) {
        // BACKGROUND IMAGE
        Image(
            painter = painterResource(id = com.zerlina.pawhealth.R.drawable.onboarding2),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // DARK OVERLAY
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.4f),
                            Color.Black.copy(alpha = 0.75f)
                        )
                    )
                )
        )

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
                    Icon(imageVector = Icons.Default.Pets, contentDescription = null, tint = Color.White, modifier = Modifier.size(25.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "PAW HEALTH", fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, color = Color.White)
                }

                Spacer(modifier = Modifier.weight(0.5f))

                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FeatureRowOnboarding(icon = Icons.Default.Vaccines, title = "Vaccinations", description = "Stay on top of every vaccine", color = PawAmber)
                    FeatureRowOnboarding(icon = Icons.AutoMirrored.Filled.Assignment, title = "Medical Records", description = "Keep health information organized", color = PawGreen)
                    FeatureRowOnboarding(icon = Icons.Default.CalendarMonth, title = "Appointments", description = "Never miss an important visit", color = PawBlue)
                }

                Spacer(modifier = Modifier.weight(0.5f))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "NEVER MISS\nIMPORTANT CARE", 
                        fontSize = 28.sp, 
                        fontWeight = FontWeight.ExtraBold, 
                        color = Color.White, 
                        textAlign = TextAlign.Center, 
                        lineHeight = 34.sp, 
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Everything they need — in one place.", 
                        fontSize = 14.sp, 
                        color = Color.White.copy(alpha = 0.75f), 
                        textAlign = TextAlign.Center
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).background(color = Color.White.copy(alpha = 0.3f), shape = CircleShape))
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(modifier = Modifier.size(width = 32.dp, height = 8.dp).background(color = PawGreen, shape = RoundedCornerShape(10.dp)))
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { navController.navigate(ROUT_LOGIN) { popUpTo(ROUT_ONBOARDING1) { inclusive = true } } },
                        modifier = Modifier.fillMaxWidth().height(58.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PawGreen, contentColor = Color.White)
                    ) {
                        Text(text = "GET STARTED  →", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
fun FeatureRowOnboarding(icon: ImageVector, title: String, description: String, color: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.12f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(42.dp).clip(CircleShape).background(color.copy(alpha = 0.2f)), 
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(text = description, fontSize = 11.sp, color = Color.White.copy(alpha = 0.6f))
            }
        }
    }
}
