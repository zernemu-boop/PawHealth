package com.zerlina.pawhealth.ui.screens.splash

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.zerlina.pawhealth.navigation.*
import com.zerlina.pawhealth.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SplashScreen(navController: NavController) {

    var showContent by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(300)
        showContent = true
        delay(2500)

        val preferences = navController.context.getSharedPreferences("PawHealthPreferences", Context.MODE_PRIVATE)
        val rememberMe = preferences.getBoolean("remember_me", false)
        val currentUser = FirebaseAuth.getInstance().currentUser

        if (rememberMe && currentUser != null) {
            FirebaseDatabase.getInstance().getReference("users").child(currentUser.uid).child("role").get()
                .addOnSuccessListener { snapshot ->
                    val role = snapshot.getValue(String::class.java)
                    val destination = if (role?.lowercase() == "vet") ROUT_VET_DASHBOARD else ROUT_OWNER_DASHBOARD
                    navController.navigate(destination) { popUpTo(ROUT_SPLASH) { inclusive = true } }
                }
                .addOnFailureListener {
                    navController.navigate(ROUT_LOGIN) { popUpTo(ROUT_SPLASH) { inclusive = true } }
                }
        } else {
            navController.navigate(ROUT_ONBOARDING1) { popUpTo(ROUT_SPLASH) { inclusive = true } }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "splash")

    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.96f, targetValue = 1.04f,
        animationSpec = infiniteRepeatable(animation = tween(1800, easing = EaseInOut), repeatMode = RepeatMode.Reverse),
        label = "logo_pulse"
    )

    val orbitRotation by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(9000, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "orbit"
    )

    val secondOrbitRotation by infiniteTransition.animateFloat(
        initialValue = 360f, targetValue = 0f,
        animationSpec = infiniteRepeatable(animation = tween(13000, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "second_orbit"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // BUBBLE BACKGROUND
        com.zerlina.pawhealth.ui.components.BubbleBackground()
        
        // BACKGROUND GLOW
        Box(modifier = Modifier.size(300.dp).alpha(0.1f).background(PawGreen, CircleShape))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AnimatedVisibility(visible = showContent, enter = fadeIn(tween(900)) + scaleIn(initialScale = 0.7f, animationSpec = tween(900))) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    
                    Box(modifier = Modifier.size(260.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val radius = size.width * 0.38f

                            // Orbits
                            drawCircle(color = PawGreen.copy(alpha = 0.15f), radius = radius, center = center, style = Stroke(width = 2.dp.toPx()))
                            drawCircle(color = PawBlue.copy(alpha = 0.15f), radius = radius - 20.dp.toPx(), center = center, style = Stroke(width = 1.dp.toPx()))

                            // Particles
                            val angle1 = Math.toRadians(orbitRotation.toDouble())
                            val p1 = Offset(center.x + radius * cos(angle1).toFloat(), center.y + radius * sin(angle1).toFloat())
                            drawCircle(color = PawGreen, radius = 6.dp.toPx(), center = p1)
                            drawCircle(color = PawGreen.copy(alpha = 0.2f), radius = 12.dp.toPx(), center = p1)

                            val angle2 = Math.toRadians(secondOrbitRotation.toDouble())
                            val radius2 = radius - 20.dp.toPx()
                            val p2 = Offset(center.x + radius2 * cos(angle2).toFloat(), center.y + radius2 * sin(angle2).toFloat())
                            drawCircle(color = PawBlue, radius = 4.dp.toPx(), center = p2)
                        }

                        // LOGO
                        Box(modifier = Modifier.size(130.dp).scale(pulse).shadow(15.dp, CircleShape).background(MaterialTheme.colorScheme.surface, CircleShape), contentAlignment = Alignment.Center) {
                            com.zerlina.pawhealth.ui.components.CollectiveLogo(size = 90.dp)
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "PAW HEALTH", 
                        fontSize = 32.sp, 
                        fontWeight = FontWeight.ExtraBold, 
                        letterSpacing = 4.sp, 
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Caring beyond the clinic", 
                        fontSize = 16.sp, 
                        color = PawGreen, 
                        letterSpacing = 1.sp
                    )
                    
                    Spacer(modifier = Modifier.height(40.dp))
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SplashLoadingDot(PawGreen, 0)
                        Spacer(modifier = Modifier.width(8.dp))
                        SplashLoadingDot(PawBlue, 150)
                        Spacer(modifier = Modifier.width(8.dp))
                        SplashLoadingDot(PawAmber, 300)
                    }
                }
            }
        }
        Text(
            text = "PAW HEALTH • PET CARE MANAGEMENT",
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 32.dp),
            fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
    }
}

@Composable
fun SplashLoadingDot(color: Color, delay: Int) {
    val infiniteTransition = rememberInfiniteTransition(label = "dot")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.65f, targetValue = 1.15f,
        animationSpec = infiniteRepeatable(animation = tween(700, delayMillis = delay, easing = EaseInOut), repeatMode = RepeatMode.Reverse),
        label = "dot_scale"
    )
    Box(modifier = Modifier.size(9.dp).scale(scale).background(color, CircleShape))
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    SplashScreen(navController = rememberNavController())
}
