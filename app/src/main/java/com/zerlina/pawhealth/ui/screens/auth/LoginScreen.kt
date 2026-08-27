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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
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

@OptIn(ExperimentalMaterial3Api::class)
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

    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
    ) {
        // BACKGROUND IMAGE PLACEHOLDER
        // Image(
        //     painter = painterResource(id = com.zerlina.pawhealth.R.drawable.your_image_name),
        //     contentDescription = null,
        //     modifier = Modifier.fillMaxSize(),
        //     contentScale = ContentScale.Crop,
        //     alpha = 0.4f
        // )

        // Decorative Shapes (Retained bubbles)
        com.zerlina.pawhealth.ui.components.BubbleBackground()

        AnimatedVisibility(
            visible = true,
            enter = fadeIn(tween(700)) + slideInVertically(initialOffsetY = { 80 }, animationSpec = tween(700))
        ) {
            Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = PawDarkGreen
                    ),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(modifier = Modifier.size(64.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                            Icon(imageVector = Icons.Default.Pets, contentDescription = "Logo", tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(text = "Welcome back!", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text(
                            text = "Log in to your Paw Health account", 
                            fontSize = 13.sp, 
                            color = Color.White.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(28.dp))

                        OutlinedTextField(
                            value = email, 
                            onValueChange = { email = it; errorMessage = "" },
                            modifier = Modifier.fillMaxWidth(), 
                            singleLine = true, 
                            label = { Text("Email address") },
                            leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = null, tint = Color.White) },
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.White,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                cursorColor = Color.White,
                                focusedLabelColor = Color.White,
                                unfocusedLabelColor = Color.White.copy(alpha = 0.7f)
                            )
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        OutlinedTextField(
                            value = password, 
                            onValueChange = { password = it; errorMessage = "" },
                            modifier = Modifier.fillMaxWidth(), 
                            singleLine = true, 
                            label = { Text("Password") },
                            leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = Color.White) },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, contentDescription = null, tint = Color.White.copy(alpha = 0.7f))
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.White,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                cursorColor = Color.White,
                                focusedLabelColor = Color.White,
                                unfocusedLabelColor = Color.White.copy(alpha = 0.7f)
                            )
                        )

                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Checkbox(
                                    checked = rememberMe, 
                                    onCheckedChange = { rememberMe = it; preferences.edit().putBoolean("remember_me", it).apply() },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = Color.White,
                                        checkmarkColor = PawDarkGreen,
                                        uncheckedColor = Color.White.copy(alpha = 0.6f)
                                    )
                                )
                                Text(text = "Remember me", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                            }
                            TextButton(onClick = { showForgotDialog = true }) {
                                Text(text = "Forgot password?", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }

                        if (errorMessage.isNotEmpty()) {
                            Text(text = errorMessage, color = Color(0xFFFFCDD2), fontSize = 12.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        Spacer(modifier = Modifier.height(12.dp))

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
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = PawDarkGreen
                            )
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = PawDarkGreen, strokeWidth = 2.dp)
                            } else {
                                Text(text = "SIGN IN", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "New to Paw Health?", fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f))
                            TextButton(onClick = { navController.navigate(ROUT_REGISTER) }) {
                                Text(text = "Join now", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
        
        Text(
            text = "PAW HEALTH • SECURE ACCESS",
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp),
            fontSize = 9.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold, color = PawMuted.copy(alpha = 0.6f)
        )
    }

    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { if (!isResetting) showForgotDialog = false },
            title = { Text(text = "Reset Password") },
            text = {
                Column {
                    Text(text = "We'll send a password reset link to your email address.", fontSize = 13.sp, color = PawMuted)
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
                    Text("SEND LINK", color = PawGreen, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotDialog = false }, enabled = !isResetting) {
                    Text("CANCEL", color = PawMuted)
                }
            },
            shape = RoundedCornerShape(28.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    LoginScreen(navController = rememberNavController())
}
