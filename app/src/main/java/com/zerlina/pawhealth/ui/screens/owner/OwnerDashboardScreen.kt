package com.zerlina.pawhealth.ui.screens.owner

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.zerlina.pawhealth.navigation.ROUT_PETS
import com.zerlina.pawhealth.navigation.ROUT_SETTINGS
import com.zerlina.pawhealth.ui.theme.*
import com.zerlina.pawhealth.viewmodels.*
import java.util.Calendar

@Composable
fun OwnerDashboardScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel(),
    petViewModel: PetViewModel = viewModel(),
    appointmentViewModel: AppointmentViewModel = viewModel()
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val pets by petViewModel.pets.collectAsState()
    val appointments by appointmentViewModel.appointments.collectAsState()

    var showContent by remember { mutableStateOf(false) }
    var recordAction by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(currentUser) {
        currentUser?.uid?.let { uid ->
            if (currentUser?.role?.lowercase() == "owner") {
                petViewModel.fetchPets(uid)
                appointmentViewModel.fetchAppointments(uid)
            } else {
                petViewModel.fetchPets()
                appointmentViewModel.fetchAppointments()
            }
            showContent = true
        }
    }

    val firstName = currentUser?.fullName?.split(" ")?.firstOrNull() ?: "Pet Parent"
    val fullName = currentUser?.fullName ?: "Pet Parent"
    val greeting = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 5..11 -> "Good Morning"
        in 12..17 -> "Good Afternoon"
        else -> "Good Evening"
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        com.zerlina.pawhealth.ui.components.BubbleBackground()
        
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = greeting, fontSize = 14.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                        Text(text = firstName, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(
                        onClick = { navController.navigate(ROUT_SETTINGS) },
                        modifier = Modifier.size(50.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant).shadow(2.dp, CircleShape)
                    ) {
                        Icon(imageVector = Icons.Default.Settings, contentDescription = null, tint = PawGreen)
                    }
                }
            }

            // MY COMPANIONS BANNER
            item {
                AnimatedVisibility(visible = showContent, enter = fadeIn(tween(800)) + slideInVertically(initialOffsetY = { 20 })) {
                    PremiumOwnerBanner(ownerName = fullName, petsCount = pets.size) { navController.navigate(ROUT_PETS) }
                }
            }

            // SMALL MY PETS SUMMARY CARD
            item {
                MyPetsSummaryCard(ownerName = fullName, petsCount = pets.size) { navController.navigate(ROUT_PETS) }
            }

            item { Text(text = "My Care Center", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground) }
            
            // ... (rest of the content)

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PremiumActionCard(title = "Health Records", icon = Icons.Default.HealthAndSafety, color = PawGreen, modifier = Modifier.weight(1f)) { recordAction = "health" }
                    PremiumActionCard(title = "Vaccinations", icon = Icons.Default.Vaccines, color = PawAmber, modifier = Modifier.weight(1f)) { recordAction = "vaccinations" }
                }
            }

            item {
                OwnerPremiumCareCardRestored(
                    icon = Icons.Default.CalendarMonth,
                    color = PawBlue,
                    title = "Appointments",
                    subtitle = if (appointments.isEmpty()) "No upcoming visits" else "${appointments.size} scheduled visits",
                    actionText = "View Schedule",
                    onClick = { navController.navigate("appointments") }
                )
            }

            item {
                Text(text = "Quick Actions", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(top = 4.dp))
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PremiumQuickButton(title = "My Pets", icon = Icons.Default.Pets, color = PawGreen, modifier = Modifier.weight(1f)) { navController.navigate(ROUT_PETS) }
                    PremiumQuickButton(title = "Register Pet", icon = Icons.Default.Add, color = PawBlue, modifier = Modifier.weight(1f)) { navController.navigate("add_pet") }
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
                Text(text = "PAW HEALTH • CARING BEYOND THE CLINIC", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, fontSize = 9.sp, letterSpacing = 1.2.sp, color = PawGreen.copy(alpha = 0.5f))
            }
        }
    }

    if (recordAction != null) {
        AlertDialog(
            onDismissRequest = { recordAction = null },
            title = { Text(if (recordAction == "health") "Choose a pet's health records" else "Choose a pet's vaccinations") },
            text = {
                if (pets.isEmpty()) {
                    Text("You have no registered pets yet.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        pets.forEach { pet ->
                            Card(
                                onClick = {
                                    val route = if (recordAction == "health") "medical_records/${pet.id}" else "vaccinations/${pet.id}"
                                    recordAction = null
                                    navController.navigate(route)
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                            ) {
                                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    com.zerlina.pawhealth.ui.components.SpeciesIcon(pet.species, fontSize = 28.sp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(pet.name, fontWeight = FontWeight.Bold)
                                        Text("${pet.species} • ${pet.breed.ifBlank { "Breed not set" }}", fontSize = 10.sp, color = PawMuted)
                                    }
                                    Icon(Icons.Default.ChevronRight, null, tint = PawMuted)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { recordAction = null }) { Text("CLOSE") } }
        )
    }
}

@Composable
fun PremiumOwnerBanner(ownerName: String, petsCount: Int, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(modifier = Modifier.fillMaxWidth().background(brush = Brush.linearGradient(colors = listOf(PawDarkGreen, PawGreen)), shape = RoundedCornerShape(26.dp)).padding(24.dp)) {
            // LAYERED DECORATION
            Box(modifier = Modifier.size(100.dp).align(Alignment.BottomEnd).offset(x = 30.dp, y = 30.dp).alpha(0.15f).background(Color.White, CircleShape))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(64.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                    Icon(imageVector = Icons.Default.Pets, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
                }
                Spacer(modifier = Modifier.width(20.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = ownerName, fontSize = 14.sp, color = Color.White.copy(alpha = 0.85f))
                    Text(text = "$petsCount Companions", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text(text = "Tap to manage pet's profiles", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                }
                Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = Color.White)
            }
        }
    }
}

@Composable
fun PremiumActionCard(title: String, icon: ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.height(130.dp).clickable { onClick() },
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.08f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(46.dp).clip(CircleShape).background(color.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
private fun OwnerPremiumCareCardRestored(icon: ImageVector, color: Color, title: String, subtitle: String, actionText: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(52.dp).clip(CircleShape).background(color.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(26.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text(text = subtitle, fontSize = 12.sp, color = PawMuted)
                Text(text = actionText, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = color, modifier = Modifier.padding(top = 6.dp))
            }
            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = PawMuted.copy(alpha = 0.5f))
        }
    }
}

@Composable
fun MyPetsSummaryCard(ownerName: String, petsCount: Int, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(80.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).background(PawLightGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.Pets, contentDescription = null, tint = PawGreen)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = ownerName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = "$petsCount registered pets", fontSize = 12.sp, color = PawMuted)
            }
            TextButton(onClick = onClick) {
                Text(text = "VIEW ALL", fontWeight = FontWeight.ExtraBold, color = PawGreen, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun PremiumQuickButton(title: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier.height(60.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
