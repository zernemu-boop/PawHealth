package com.zerlina.pawhealth.ui.screens.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import com.zerlina.pawhealth.ui.components.BubbleBackground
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
import com.zerlina.pawhealth.ui.theme.*
import com.zerlina.pawhealth.viewmodels.AuthViewModel

@Composable
fun RegisterScreen(navController: NavController, viewModel: AuthViewModel = viewModel()) {
    val context = LocalContext.current
    val isLoading by viewModel.isLoading.collectAsState()

    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val infiniteTransition = rememberInfiniteTransition(label = "register_bg")
    val floatingScale by infiniteTransition.animateFloat(
        initialValue = 0.95f, targetValue = 1.05f,
        animationSpec = infiniteRepeatable(animation = tween(2500, easing = EaseInOut), repeatMode = RepeatMode.Reverse),
        label = "floating"
    )

    Box(
        modifier = Modifier.fillMaxSize().background(
            brush = Brush.verticalGradient(colors = listOf(Color(0xFFF4FBF8), Color(0xFFE8F5E9)))
        )
    ) {
        // Decorative Shapes
        Box(modifier = Modifier.fillMaxSize()) {
            BubbleBackground()
        }
        Box(modifier = Modifier.size(190.dp).offset(x = (-80).dp, y = (-50).dp).scale(floatingScale).alpha(0.25f).background(color = PawLightGreen, shape = CircleShape))
        Box(modifier = Modifier.size(140.dp).align(Alignment.BottomEnd).offset(x = 55.dp, y = 30.dp).alpha(0.20f).background(color = PawAmber, shape = CircleShape))

        AnimatedVisibility(
            visible = true,
            enter = fadeIn(animationSpec = tween(700)) + slideInVertically(initialOffsetY = { 80 }, animationSpec = tween(700))
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 25.dp).verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                com.zerlina.pawhealth.ui.components.CollectiveLogo(size = 80.dp)
                
                Spacer(modifier = Modifier.height(13.dp))
                Text(text = "Create your account", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                Text(text = "Start taking better care\nof your little companions.", fontSize = 13.sp, lineHeight = 19.sp, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
                
                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = fullName, onValueChange = { fullName = it; errorMessage = "" },
                    modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Full name") },
                    leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = PawGreen) },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PawGreen, unfocusedBorderColor = PawLightGreen, focusedTextColor = MaterialTheme.colorScheme.onBackground, unfocusedTextColor = MaterialTheme.colorScheme.onBackground)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = username, onValueChange = { username = it; errorMessage = "" },
                    modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Username") },
                    leadingIcon = { Icon(imageVector = Icons.Default.AlternateEmail, contentDescription = null, tint = PawGreen) },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PawGreen, unfocusedBorderColor = PawLightGreen, focusedTextColor = MaterialTheme.colorScheme.onBackground, unfocusedTextColor = MaterialTheme.colorScheme.onBackground)
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = email, onValueChange = { email = it; errorMessage = "" },
                    modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Email address") },
                    leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = null, tint = PawGreen) },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PawGreen, unfocusedBorderColor = PawLightGreen, focusedTextColor = MaterialTheme.colorScheme.onBackground, unfocusedTextColor = MaterialTheme.colorScheme.onBackground)
                )

                Spacer(modifier = Modifier.height(12.dp))
                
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
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = confirmPassword, onValueChange = { confirmPassword = it; errorMessage = "" },
                    modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Confirm password") },
                    leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = PawGreen) },
                    trailingIcon = {
                        IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                            Icon(imageVector = if (confirmPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, contentDescription = null, tint = PawGreen)
                        }
                    },
                    visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PawGreen, unfocusedBorderColor = PawLightGreen, focusedTextColor = MaterialTheme.colorScheme.onBackground, unfocusedTextColor = MaterialTheme.colorScheme.onBackground)
                )

                if (errorMessage.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = errorMessage, color = PawRed, fontSize = 12.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
                }
                
                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        when {
                            fullName.isBlank() -> errorMessage = "Please enter your full name."
                            username.isBlank() -> errorMessage = "Please enter a username."
                            email.isBlank() -> errorMessage = "Please enter your email address."
                            password.length < 6 -> errorMessage = "Password must be at least 6 characters."
                            password != confirmPassword -> errorMessage = "Passwords do not match."
                            else -> {
                                viewModel.register(fullName, username, email, "", "", password, context, navController)
                            }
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
                        Text(text = "CREATE ACCOUNT  →", fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                    }
                }
                
                Spacer(modifier = Modifier.height(14.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Already have an account?", fontSize = 12.sp, color = PawMuted)
                    TextButton(onClick = { navController.popBackStack() }) {
                        Text(text = "Log in", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PawGreen)
                    }
                }
            }
        }
        
        Text(
            text = "PAW HEALTH • PET CARE MANAGEMENT",
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
            fontSize = 8.sp, letterSpacing = 1.3.sp, fontWeight = FontWeight.SemiBold, color = PawGreen.copy(alpha = 0.55f)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    RegisterScreen(navController = rememberNavController())
}
