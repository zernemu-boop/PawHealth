package com.zerlina.pawhealth.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.zerlina.pawhealth.ui.theme.*
import com.zerlina.pawhealth.viewmodels.AuthViewModel
import com.zerlina.pawhealth.viewmodels.ThemeViewModel
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel(),
    themeViewModel: ThemeViewModel
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val isDarkMode by themeViewModel.isDarkMode.collectAsState()
    val isLoading by authViewModel.isLoading.collectAsState()
    val context = LocalContext.current
    
    var editingProfile by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf("") }
    var editUsername by remember { mutableStateOf("") }
    var editPhone by remember { mutableStateOf("") }
    var editAddress by remember { mutableStateOf("") }
    var editSpecialization by remember { mutableStateOf("") }
    
    var specializationExpanded by remember { mutableStateOf(false) }
    var availabilityExpanded by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val specialties = listOf(
        "General Practice", "Internal Medicine", "Surgery", "Dermatology", "Dentistry",
        "Cardiology", "Neurology", "Ophthalmology", "Emergency & Critical Care",
        "Exotic Animal Medicine", "Avian Medicine", "Reptile & Amphibian Medicine",
        "Small Mammal Medicine", "Wildlife & Zoological Medicine", "Anesthesiology",
        "Radiology", "Behavior"
    )

    LaunchedEffect(currentUser) {
        currentUser?.let {
            editName = it.fullName
            editUsername = it.username
            editPhone = it.phoneNumber
            editAddress = it.address
            editSpecialization = it.specialization
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(text = "Settings", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // User Profile Section
            SectionTitle("Profile")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(75.dp)
                                .clip(CircleShape)
                                .background(PawLightGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, null, tint = PawGreen, modifier = Modifier.size(32.dp))
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(currentUser?.fullName ?: "User Name", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
                            Text(currentUser?.username?.let { "@$it" } ?: "@username", fontSize = 13.sp, color = PawGreen)
                            Text(currentUser?.email ?: "user@example.com", fontSize = 12.sp, color = PawMuted)
                            Badge(containerColor = PawGreen.copy(alpha = 0.1f), contentColor = PawGreen, modifier = Modifier.padding(top = 4.dp)) {
                                Text(currentUser?.role?.uppercase() ?: "OWNER", modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        TextButton(
                            onClick = { editingProfile = !editingProfile }
                        ) {
                            Text(if (editingProfile) "CANCEL" else "EDIT", color = PawGreen, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (editingProfile) {
                        Spacer(Modifier.height(14.dp))
                        OutlinedTextField(editName, { editName = it }, label = { Text("Full name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(editUsername, { editUsername = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(editPhone, { editPhone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(editAddress, { editAddress = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                        
                        if (currentUser?.role == "vet") {
                            Spacer(Modifier.height(16.dp))
                            Text("Professional Status", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PawGreen)
                            
                            // Availability Selection
                            ExposedDropdownMenuBox(
                                expanded = availabilityExpanded,
                                onExpandedChange = { availabilityExpanded = !availabilityExpanded }
                            ) {
                                OutlinedTextField(
                                    value = currentUser?.availability ?: "Available",
                                    onValueChange = { },
                                    readOnly = true,
                                    label = { Text("My Current Status") },
                                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                                    shape = RoundedCornerShape(14.dp),
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = availabilityExpanded) },
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PawGreen, focusedLabelColor = PawGreen)
                                )
                                ExposedDropdownMenu(
                                    expanded = availabilityExpanded,
                                    onDismissRequest = { availabilityExpanded = false }
                                ) {
                                    listOf("Available", "Busy", "In Surgery", "On Break", "Away").forEach { status ->
                                        DropdownMenuItem(
                                            text = { 
                                                val color = when(status.lowercase()) {
                                                    "available" -> PawGreen
                                                    "busy" -> PawRed
                                                    "in surgery" -> PawBlue
                                                    "on break" -> PawAmber
                                                    else -> PawMuted
                                                }
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Box(Modifier.size(8.dp).clip(CircleShape).background(color))
                                                    Spacer(Modifier.width(8.dp))
                                                    Text(status)
                                                }
                                            },
                                            onClick = {
                                                authViewModel.updateAvailability(status, context)
                                                availabilityExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            ExposedDropdownMenuBox(
                                expanded = specializationExpanded,
                                onExpandedChange = { specializationExpanded = !specializationExpanded }
                            ) {
                                OutlinedTextField(
                                    value = editSpecialization,
                                    onValueChange = { },
                                    readOnly = true,
                                    label = { Text("Veterinary Specialization") },
                                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                                    shape = RoundedCornerShape(14.dp),
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = specializationExpanded) },
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PawGreen, focusedLabelColor = PawGreen)
                                )
                                ExposedDropdownMenu(
                                    expanded = specializationExpanded,
                                    onDismissRequest = { specializationExpanded = false }
                                ) {
                                    specialties.forEach { specialty ->
                                        DropdownMenuItem(
                                            text = { Text(specialty) },
                                            onClick = {
                                                editSpecialization = specialty
                                                specializationExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                authViewModel.updateProfile(editName, editUsername, editPhone, editAddress, editSpecialization, context)
                                editingProfile = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = PawGreen),
                            shape = RoundedCornerShape(14.dp),
                            enabled = !isLoading
                        ) { 
                            if (isLoading) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                            } else {
                                Text("SAVE PROFILE", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Appearance Section
            SectionTitle("Appearance")
            SettingsRow(
                icon = if (isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                title = "Dark Mode",
                subtitle = if (isDarkMode) "Sleek and easy on the eyes" else "Classic bright look",
                trailing = {
                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = { themeViewModel.toggleDarkMode(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = PawGreen, checkedTrackColor = PawLightGreen)
                    )
                }
            )

            // Notifications Section
            SectionTitle("Notifications")
            SettingsRow(
                icon = Icons.Default.Notifications,
                title = "Vaccination Reminders",
                subtitle = "Alerts for upcoming vaccines",
                trailing = {
                    var enabled by remember { mutableStateOf(true) }
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }
            )

            // About Section
            SectionTitle("More")
            SettingsRow(
                icon = Icons.Default.Info,
                title = "About Paw Health",
                subtitle = "App Version 1.0.0",
                onClick = { /* Navigate to About */ }
            )

            // Logout
            Button(
                onClick = { showLogoutDialog = true },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PawRed)
            ) {
                Icon(imageVector = Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "LOGOUT", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(text = "Logout Confirmation", fontWeight = FontWeight.Bold) },
            text = { Text(text = "Are you sure you want to log out of your Paw Health account?") },
            confirmButton = {
                Button(
                    onClick = { 
                        showLogoutDialog = false
                        authViewModel.logout(navController) 
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PawRed)
                ) { Text("LOGOUT", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("CANCEL", color = PawMuted)
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = PawGreen,
        modifier = Modifier.padding(start = 8.dp)
    )
}

@Composable
fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(PawLightBlue), contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = null, tint = PawBlue, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                Text(text = subtitle, fontSize = 12.sp, color = PawMuted)
            }
            trailing?.invoke()
        }
    }
}
