package com.zerlina.pawhealth.ui.screens.auth

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.zerlina.pawhealth.navigation.ROUT_REGISTER
import com.zerlina.pawhealth.ui.theme.*
import com.zerlina.pawhealth.viewmodels.AuthViewModel

@Composable
fun LoginScreen(navController: NavController, viewModel: AuthViewModel = viewModel()) {
    val context = LocalContext.current
    val isLoading by viewModel.isLoading.collectAsState()
    val preferences = remember { context.getSharedPreferences("PawHealthPreferences", Context.MODE_PRIVATE) }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(preferences.getBoolean("remember_me", false)) }

    // Forgot Password States
    var showForgotDialog by remember { mutableStateOf(false) }
    var resetEmail by remember { mutableStateOf("") }
    var isResetting by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "login_bg")
    val floatingScale by infiniteTransition.animateFloat(
        initialValue = 0.95f, targetValue = 1.05f,
        animationSpec = infiniteRepeatable(animation = tween(2500, easing = EaseInOut), repeatMode = RepeatMode.Reverse),
        label = "floating"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF4FBF8), Color(0xFFE5F3EE))))
    ) {
        // Decorative Shapes
        Box(modifier = Modifier.fillMaxSize()) {
            com.zerlina.pawhealth.ui.components.BubbleBackground()
        }
        Box(modifier = Modifier.size(190.dp).offset(x = (-80).dp, y = (-50).dp).scale(floatingScale).alpha(0.25f).background(PawLightGreen, CircleShape))
        Box(modifier = Modifier.size(140.dp).align(Alignment.BottomEnd).offset(x = 55.dp, y = 30.dp).alpha(0.20f).background(PawAmber, CircleShape))

        AnimatedVisibility(
            visible = true,
            enter = fadeIn(tween(700)) + slideInVertically(initialOffsetY = { 80 }, animationSpec = tween(700))
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(modifier = Modifier.size(72.dp).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(imageVector = Icons.Default.Pets, contentDescription = "Logo", tint = PawGreen, modifier = Modifier.size(38.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "Welcome back!", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                Text(text = "Let's take care of your\nlittle companions.", fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
                
                Spacer(modifier = Modifier.height(30.dp))

                OutlinedTextField(
                    value = email, onValueChange = { email = it; errorMessage = "" },
                    modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Email address") },
                    leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = null, tint = PawGreen) },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PawGreen, unfocusedBorderColor = PawLightGreen, focusedTextColor = MaterialTheme.colorScheme.onBackground, unfocusedTextColor = MaterialTheme.colorScheme.onBackground)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedTextField(
                    value = password, onValueChange = { password = it; errorMessage = "" },
                    modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Password") },
                    leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = PawGreen) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, contentDescription = null, tint = PawGreen)
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PawGreen, unfocusedBorderColor = PawLightGreen, focusedTextColor = MaterialTheme.colorScheme.onBackground, unfocusedTextColor = MaterialTheme.colorScheme.onBackground)
                )

                // Remember Me + Forgot Password
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Checkbox(checked = rememberMe, onCheckedChange = { rememberMe = it; preferences.edit().putBoolean("remember_me", it).apply() })
                        Text(text = "Remember me", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
                    }
                    TextButton(onClick = { showForgotDialog = true }) {
                        Text(text = "Forgot password?", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = PawGreen)
                    }
                }

                if (errorMessage.isNotEmpty()) {
                    Text(text = errorMessage, color = PawRed, fontSize = 12.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        if (email.isBlank() || password.isBlank()) {
                            errorMessage = "Please enter all fields."
                        } else {
                            viewModel.login(email, password, context, navController)
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(17.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PawDarkGreen)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text(text = "LOG IN  →", fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Don't have an account?", fontSize = 13.sp, color = PawMuted)
                    TextButton(onClick = { navController.navigate(ROUT_REGISTER) }) {
                        Text(text = "Create one", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PawGreen)
                    }
                }
            }
        }
        
        Text(
            text = "PAW HEALTH • PET CARE MANAGEMENT",
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp),
            fontSize = 8.sp, letterSpacing = 1.3.sp, fontWeight = FontWeight.SemiBold, color = PawGreen.copy(alpha = 0.55f)
        )
    }

    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { if (!isResetting) showForgotDialog = false },
            title = { Text(text = "Reset Password") },
            text = {
                Column {
                    Text(text = "Enter your email to receive a password reset link.", fontSize = 13.sp, color = PawMuted)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = resetEmail, onValueChange = { resetEmail = it },
                        modifier = Modifier.fillMaxWidth(), label = { Text("Email") },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PawGreen, unfocusedBorderColor = PawLightGreen)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (resetEmail.isNotBlank() && resetEmail.contains("@")) {
                            isResetting = true
                            com.google.firebase.auth.FirebaseAuth.getInstance().sendPasswordResetEmail(resetEmail)
                                .addOnCompleteListener {
                                    isResetting = false
                                    showForgotDialog = false
                                    android.widget.Toast.makeText(context, "Reset email sent!", android.widget.Toast.LENGTH_SHORT).show()
                                }
                        }
                    },
                    enabled = !isResetting
                ) {
                    Text("SEND RESET LINK", color = PawGreen, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotDialog = false }, enabled = !isResetting) {
                    Text("CANCEL", color = PawMuted)
                }
            },
            containerColor = Color.White, shape = RoundedCornerShape(24.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    LoginScreen(navController = rememberNavController())
}
