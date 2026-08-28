package com.zerlina.pawhealth.ui.screens.owner

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import android.net.Uri
import android.widget.Toast
import com.zerlina.pawhealth.models.Appointment
import com.zerlina.pawhealth.navigation.ROUT_PETS
import com.zerlina.pawhealth.navigation.ROUT_SETTINGS
import com.zerlina.pawhealth.ui.components.PawLoadingIndicator
import com.zerlina.pawhealth.ui.theme.*
import com.zerlina.pawhealth.viewmodels.*
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerDashboardScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel(),
    petViewModel: PetViewModel = viewModel(),
    appointmentViewModel: AppointmentViewModel = viewModel(),
    healthViewModel: HealthViewModel = viewModel(),
    notificationViewModel: NotificationViewModel = viewModel(),
    ownerViewModel: OwnerViewModel = viewModel()
) {
    val context = LocalContext.current
    val currentUser by authViewModel.currentUser.collectAsState()
    val pets by petViewModel.pets.collectAsState()
    val appointments by appointmentViewModel.appointments.collectAsState()
    val vaccinations by healthViewModel.vaccinations.collectAsState()
    val notifications by notificationViewModel.notifications.collectAsState()
    val vets by ownerViewModel.vets.collectAsState()

    val isPetLoading by petViewModel.isLoading.collectAsState()
    val isApptLoading by appointmentViewModel.isLoading.collectAsState()
    val isNotifLoading by notificationViewModel.isLoading.collectAsState()

    val isRefreshing = isPetLoading || isApptLoading || isNotifLoading

    var showContent by remember { mutableStateOf(false) }
    var showContactVetDialog by remember { mutableStateOf(false) }
    var showPetSelector by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    fun refreshData() {
        currentUser?.uid?.let { uid ->
            petViewModel.fetchPets(uid)
            appointmentViewModel.fetchAppointments(uid)
            healthViewModel.fetchAllVaccinations()
            notificationViewModel.fetchNotifications(uid)
            ownerViewModel.fetchVets()
        }
    }

    LaunchedEffect(currentUser) {
        refreshData()
        showContent = true
    }

    val firstName = currentUser?.fullName?.split(" ")?.firstOrNull() ?: "Pet Parent"
    val greeting = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY) ) {
        in 5..11 -> "Good Morning,"
        in 12..17 -> "Good Afternoon,"
        else -> "Good Evening,"
    }

    val petIds = pets.map { it.id }.toSet()
    val myVaccines = vaccinations.filter { it.petId in petIds && (it.status == "Pending" || it.status == "Overdue") }
    val unreadNotifications = notifications.count { !it.isRead }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        com.zerlina.pawhealth.ui.components.CollectiveLogo(size = 28.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(text = "Paw Health", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate("notifications") }) {
                        BadgedBox(badge = { if (unreadNotifications > 0) Badge() }) {
                            Icon(Icons.Default.Notifications, "Notifications", modifier = Modifier.size(20.dp))
                        }
                    }
                    IconButton(onClick = { navController.navigate(ROUT_SETTINGS) }) {
                        Box(
                            modifier = Modifier.size(28.dp).clip(CircleShape).background(PawLightGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, "Settings", tint = PawGreen, modifier = Modifier.size(18.dp))
                        }
                    }
                },
                windowInsets = WindowInsets(0, 0, 0, 0)
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { refreshData() },
                modifier = Modifier.fillMaxSize()
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    com.zerlina.pawhealth.ui.components.BubbleBackground()
                    
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            AnimatedVisibility(visible = showContent, enter = fadeIn() + slideInVertically()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = greeting, fontSize = 14.sp, color = PawMuted)
                                        Text(text = firstName, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }

                        item {
                            PremiumHeroBanner(petsCount = pets.size) { navController.navigate(ROUT_PETS) }
                        }

                        item {
                            Text(text = "My Care Center", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        }

                        item {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                StatActionCard(title = "Appointments", value = appointments.size.toString(), icon = Icons.Default.CalendarMonth, color = PawPurple, modifier = Modifier.weight(1f)) { navController.navigate("appointments") }
                                StatActionCard(title = "Vaccinations", value = myVaccines.size.toString(), icon = Icons.Default.Vaccines, color = PawAmber, modifier = Modifier.weight(1f)) { 
                                    if (pets.isNotEmpty()) showPetSelector = true
                                    else Toast.makeText(context, "Please register a pet first", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }

                        item {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "Upcoming Visits", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text(text = "View all", fontSize = 12.sp, color = PawGreen, modifier = Modifier.clickable { navController.navigate("appointments") })
                            }
                        }

                        if (appointments.isEmpty()) {
                        item { DashboardEmptyState("No upcoming visits. Stay healthy!") }
                    } else {
                        items(appointments.take(2)) { appt ->
                            OwnerApptCard(appt) { navController.navigate("appointments") }
                        }
                    }

                        item {
                            Text(text = "Vaccinations Due", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }

                        if (myVaccines.isEmpty()) {
                            item { DashboardEmptyState("All vaccinations are up to date.") }
                        } else {
                            items(myVaccines.take(2)) { vaccine ->
                                val pet = pets.find { it.id == vaccine.petId }
                                OwnerVaccineCard(vaccine, pet?.name ?: "Pet") {
                                    navController.navigate("vaccinations/${vaccine.petId}")
                                }
                            }
                        }

                        item {
                            Text(text = "Quick Actions", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }

                        item {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                QuickButton(title = "Register Pet", icon = Icons.Default.Add, color = PawGreen, modifier = Modifier.weight(1f)) { navController.navigate("add_pet") }
                                QuickButton(title = "Contact Vet", icon = Icons.Default.Phone, color = PawBlue, modifier = Modifier.weight(1f)) { 
                                    showContactVetDialog = true 
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(20.dp))
                            Text(
                                text = "PAW HEALTH • CARING BEYOND THE CLINIC",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center,
                                fontSize = 9.sp,
                                letterSpacing = 1.2.sp,
                                color = PawGreen.copy(alpha = 0.5f)
                            )
                        }

                        item {
                            Spacer(modifier = Modifier.height(60.dp))
                        }
                    }
                }
            }
            
            if (isRefreshing && !showContent) {
                PawLoadingIndicator(message = "Checking on your pets...")
            }
        }
    }

    if (showContactVetDialog) {
        AlertDialog(
            onDismissRequest = { showContactVetDialog = false },
            title = { Text("Available Veterinarians") },
            text = {
                if (vets.isEmpty()) {
                    Text("No veterinarians are currently listed. Please check back later.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        vets.forEach { vet ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(PawLightGreen), contentAlignment = Alignment.Center) {
                                        if (vet.profileImageUrl.isNotEmpty()) {
                                            AsyncImage(model = vet.profileImageUrl, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                        } else {
                                            Icon(Icons.Default.Person, null, tint = PawGreen)
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        val vetFirstName = vet.fullName.split(" ").firstOrNull() ?: "Doctor"
                                        Text("Dr. $vetFirstName", fontWeight = FontWeight.Bold)
                                        if (vet.specialization.isNotBlank()) {
                                            Text(vet.specialization, fontSize = 11.sp, color = PawGreen)
                                        }
                                    }
                                    IconButton(onClick = {
                                        if (vet.phoneNumber.isNotBlank()) {
                                            val intent = android.content.Intent(android.content.Intent.ACTION_DIAL, Uri.parse("tel:${vet.phoneNumber}"))
                                            context.startActivity(intent)
                                        } else {
                                            Toast.makeText(context, "Phone number not provided", Toast.LENGTH_SHORT).show()
                                        }
                                    }) {
                                        Icon(Icons.Default.Phone, "Call", tint = PawBlue)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showContactVetDialog = false }) { Text("CLOSE") } }
        )
    }

    if (showPetSelector) {
        ModalBottomSheet(
            onDismissRequest = { showPetSelector = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = "Select Pet",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PawGreen
                )
                Text(
                    text = "Choose a pet to view their vaccination plan",
                    fontSize = 13.sp,
                    color = PawMuted,
                    modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(pets) { pet ->
                        Card(
                            onClick = {
                                showPetSelector = false
                                navController.navigate("vaccinations/${pet.id}")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(PawLightGreen),
                                    contentAlignment = Alignment.Center
                                ) {
                                    com.zerlina.pawhealth.ui.components.SpeciesIcon(species = pet.species, size = 24.dp)
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = pet.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(text = pet.breed, fontSize = 12.sp, color = PawMuted)
                                }
                                Icon(Icons.Default.ChevronRight, null, tint = PawGreen)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PremiumHeroBanner(petsCount: Int, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(PawDarkGreen, PawGreen))).padding(24.dp)
        ) {
            Column {
                Text(text = "My Pet Family", fontSize = 16.sp, color = Color.White.copy(alpha = 0.8f))
                Text(text = "$petsCount Companions", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Text(text = "Tap to manage pet profiles", fontSize = 11.sp, color = Color.White.copy(alpha = 0.6f))
            }
            Icon(
                Icons.Default.ChevronRight, null, tint = Color.White,
                modifier = Modifier.align(Alignment.CenterEnd).size(32.dp)
            )
        }
    }
}

@Composable
fun StatActionCard(title: String, value: String, icon: ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.height(100.dp).clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.08f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.Center) {
            Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            Text(text = value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = color)
            Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun OwnerApptCard(appt: Appointment, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(PawLightPurple), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.CalendarToday, null, tint = PawPurple, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = appt.petName, fontWeight = FontWeight.Bold)
                Text(text = "${appt.date} • ${appt.time}", fontSize = 12.sp, color = PawMuted)
            }
            Icon(Icons.Default.ChevronRight, null, tint = PawMuted)
        }
    }
}

@Composable
fun OwnerVaccineCard(vaccine: com.zerlina.pawhealth.models.Vaccination, petName: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(PawLightAmber), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Vaccines, null, tint = PawAmber, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = petName, fontWeight = FontWeight.Bold)
                Text(text = vaccine.name, fontSize = 12.sp, color = PawMuted)
                Text(text = "Due: ${vaccine.dueDate}", fontSize = 11.sp, color = PawAmber, fontWeight = FontWeight.Bold)
            }
            Icon(Icons.Default.ChevronRight, null, tint = PawMuted)
        }
    }
}

@Composable
fun QuickButton(title: String, icon: ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color.copy(alpha = 0.15f), contentColor = color)
    ) {
        Icon(icon, null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
fun DashboardEmptyState(message: String) {
    Box(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(PawSoftBackground).padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = message, fontSize = 13.sp, color = PawMuted, textAlign = TextAlign.Center)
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
