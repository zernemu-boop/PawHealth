package com.zerlina.pawhealth.ui.screens.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.zerlina.pawhealth.navigation.ROUT_OWNERS
import com.zerlina.pawhealth.navigation.ROUT_PETS
import com.zerlina.pawhealth.navigation.ROUT_SETTINGS
import com.zerlina.pawhealth.ui.theme.*
import com.zerlina.pawhealth.viewmodels.*
import java.util.Calendar

@Composable
fun DashboardScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel(),
    petViewModel: PetViewModel = viewModel(),
    ownerViewModel: OwnerViewModel = viewModel(),
    appointmentViewModel: AppointmentViewModel = viewModel(),
    healthViewModel: HealthViewModel = viewModel()
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val pets by petViewModel.pets.collectAsState()
    val owners by ownerViewModel.owners.collectAsState()
    val appointments by appointmentViewModel.appointments.collectAsState()
    val vaccinations by healthViewModel.vaccinations.collectAsState()

    var showContent by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        petViewModel.fetchPets()
        ownerViewModel.fetchOwners()
        appointmentViewModel.fetchAppointments()
        healthViewModel.fetchAllVaccinations()
        showContent = true
    }

    val firstName = currentUser?.fullName?.split(" ")?.firstOrNull() ?: "Vet"
    val dueVaccinations = vaccinations.count {
        it.status.equals("Pending", ignoreCase = true) ||
        it.status.equals("Overdue", ignoreCase = true)
    }

    val greeting = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 5..11 -> "Good Morning"
        in 12..17 -> "Good Afternoon"
        else -> "Good Evening"
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "$greeting,", fontSize = 15.sp, color = PawMuted)
                        Text(text = firstName, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
                    }
                    IconButton(
                        onClick = { navController.navigate(ROUT_SETTINGS) },
                        modifier = Modifier.size(50.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant).shadow(2.dp, CircleShape)
                    ) {
                        Icon(imageVector = Icons.Default.Settings, contentDescription = null, tint = PawGreen)
                    }
                }
            }

            // CLINIC ACTIVITY GRAPH (Decorative Complexity)
            item {
                AnimatedVisibility(visible = showContent, enter = fadeIn(tween(800)) + slideInVertically(initialOffsetY = { 20 })) {
                    ClinicActivityCard()
                }
            }

            item { Text(text = "Clinic Statistics", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground) }

            // PREMIUM STATS GRID
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PremiumLayeredStatCard(title = "Total Patients", value = pets.size.toString(), icon = Icons.Default.Pets, color = PawGreen, modifier = Modifier.weight(1f)) { navController.navigate(ROUT_PETS) }
                        PremiumLayeredStatCard(title = "Total Owners", value = owners.size.toString(), icon = Icons.Default.Person, color = PawBlue, modifier = Modifier.weight(1f)) { navController.navigate(ROUT_OWNERS) }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PremiumLayeredStatCard(title = "Due Vaccinations", value = dueVaccinations.toString(), icon = Icons.Default.Vaccines, color = PawAmber, modifier = Modifier.weight(1f)) { navController.navigate(ROUT_PETS) }
                        PremiumLayeredStatCard(title = "Total Appointments", value = appointments.size.toString(), icon = Icons.Default.CalendarMonth, color = Color(0xFF7B4FA3), modifier = Modifier.weight(1f)) { navController.navigate("appointments") }
                    }
                }
            }

            item { Text(text = "Upcoming Schedule", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground) }

            if (appointments.isEmpty()) {
                item { PremiumEmptyState() }
            } else {
                items(appointments.take(3).size) { index ->
                    PremiumAppointmentItemRestored(appointments[index])
                }
            }

            item { Spacer(modifier = Modifier.height(30.dp)) }
        }
    }
}

@Composable
fun ClinicActivityCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(PawGreen))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Clinic Activity", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.weight(1f))
                Text(text = "Last 7 Days", fontSize = 11.sp, color = PawMuted)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // ACTIVITY GRAPH
            Canvas(modifier = Modifier.fillMaxWidth().height(80.dp)) {
                val path = Path().apply {
                    moveTo(0f, size.height * 0.8f)
                    quadraticBezierTo(size.width * 0.2f, size.height * 0.2f, size.width * 0.4f, size.height * 0.6f)
                    quadraticBezierTo(size.width * 0.6f, size.height * 0.9f, size.width * 0.8f, size.height * 0.3f)
                    lineTo(size.width, size.height * 0.5f)
                }
                drawPath(path = path, color = PawGreen, style = Stroke(width = 3.dp.toPx()))
                
                // Dots on the line
                drawCircle(color = PawGreen, radius = 4.dp.toPx(), center = Offset(size.width * 0.4f, size.height * 0.6f))
                drawCircle(color = PawGreen, radius = 4.dp.toPx(), center = Offset(size.width * 0.8f, size.height * 0.3f))
            }
        }
    }
}

@Composable
fun PremiumLayeredStatCard(title: String, value: String, icon: ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.height(150.dp).clickable { onClick() },
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.08f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // LAYERED BACKGROUND DECORATION
            Box(modifier = Modifier.size(80.dp).align(Alignment.BottomEnd).offset(x = 20.dp, y = 20.dp).alpha(0.1f).background(color, CircleShape))
            
            Column(modifier = Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.SpaceBetween) {
                Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(color.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
                }
                Column {
                    Text(text = value, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = color)
                    Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun PremiumAppointmentItemRestored(appt: com.zerlina.pawhealth.models.Appointment) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(52.dp).clip(CircleShape).background(PawLightGreen), contentAlignment = Alignment.Center) {
                Icon(imageVector = Icons.Default.AccessTime, contentDescription = null, tint = PawGreen)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = appt.petName, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = MaterialTheme.colorScheme.onSurface)
                Text(text = "${appt.date} at ${appt.time}", fontSize = 13.sp, color = PawMuted)
            }
            Box(modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(PawLightAmber).padding(horizontal = 10.dp, vertical = 6.dp)) {
                Text(text = appt.status, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PawAmber)
            }
        }
    }
}

@Composable
fun PremiumEmptyState() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(30.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = Icons.Default.EventBusy, contentDescription = null, tint = PawMuted, modifier = Modifier.size(45.dp).alpha(0.3f))
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "No appointments today", color = PawMuted, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        }
    }
}
